package io.github.agusbattista.mercadolibros_springboot.catalog.service;

import io.github.agusbattista.mercadolibros_springboot.catalog.dto.BookRequestDTO;
import io.github.agusbattista.mercadolibros_springboot.catalog.dto.BookResponseDTO;
import io.github.agusbattista.mercadolibros_springboot.catalog.mapper.BookMapper;
import io.github.agusbattista.mercadolibros_springboot.catalog.model.Author;
import io.github.agusbattista.mercadolibros_springboot.catalog.model.Book;
import io.github.agusbattista.mercadolibros_springboot.catalog.model.Genre;
import io.github.agusbattista.mercadolibros_springboot.catalog.model.Isbn;
import io.github.agusbattista.mercadolibros_springboot.catalog.repository.AuthorRepository;
import io.github.agusbattista.mercadolibros_springboot.catalog.repository.BookRepository;
import io.github.agusbattista.mercadolibros_springboot.catalog.repository.GenreRepository;
import io.github.agusbattista.mercadolibros_springboot.catalog.utils.StringFormatter;
import io.github.agusbattista.mercadolibros_springboot.shared.exception.DuplicateResourceException;
import io.github.agusbattista.mercadolibros_springboot.shared.exception.ResourceNotFoundException;
import io.github.agusbattista.mercadolibros_springboot.shared.pagination.PageableValidator;
import io.github.agusbattista.mercadolibros_springboot.shared.pagination.PagedResponse;
import io.github.agusbattista.mercadolibros_springboot.shared.pagination.SortTieBreaker;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

  private static final String NOT_FOUND_MESSAGE = " no encontrado";
  private static final String AUTHORS_SORT = "authors";
  private static final String MAIN_AUTHOR_SORT = "mainAuthorName";
  private static final List<String> ALLOWED_SORT_FIELDS =
      List.of("title", "isbn", "price", "publisher", AUTHORS_SORT, "genre.name");
  private final BookRepository bookRepository;
  private final BookMapper bookMapper;
  private final GenreRepository genreRepository;
  private final AuthorRepository authorRepository;

  @Override
  public PagedResponse<BookResponseDTO> findAll(Pageable pageable) {
    PageableValidator.validate(pageable, ALLOWED_SORT_FIELDS);
    Pageable pageableWithId = SortTieBreaker.addId(this.toEntitySort(pageable));
    return this.toPagedResponse(bookRepository.findAll(pageableWithId), pageable);
  }

  @Override
  public Optional<BookResponseDTO> findByUuid(UUID uuid) {
    Objects.requireNonNull(uuid, "El UUID no puede ser nulo para realizar la búsqueda");
    return bookRepository.findByUuid(uuid).map(bookMapper::toResponse);
  }

  @Override
  public Optional<BookResponseDTO> findByIsbn(String isbn) {
    Objects.requireNonNull(isbn, "El ISBN no puede ser nulo para realizar la búsqueda");
    return bookRepository.findByIsbn(new Isbn(isbn)).map(bookMapper::toResponse);
  }

  @Override
  public PagedResponse<BookResponseDTO> findBooksByCriteria(
      String title, String authors, String genre, String publisher, Pageable pageable) {
    PageableValidator.validate(pageable, ALLOWED_SORT_FIELDS);
    String formattedGenre =
        (genre != null && !genre.isBlank()) ? StringFormatter.formatName(genre) : null;
    Pageable pageableWithId = SortTieBreaker.addId(this.toEntitySort(pageable));
    return this.toPagedResponse(
        bookRepository.findBooksByCriteria(
            this.normalizeFilter(title),
            this.normalizeFilter(authors),
            formattedGenre,
            this.normalizeFilter(publisher),
            pageableWithId),
        pageable);
  }

  @Override
  @Transactional
  public BookResponseDTO create(BookRequestDTO requestBook) {
    Objects.requireNonNull(requestBook, "El libro que quiere guardar no puede ser nulo");
    Genre genre = this.getGenreOrThrow(requestBook.genreId(), "No se puede crear el libro");
    List<Author> authors =
        this.getAuthorsOrThrow(requestBook.authorIds(), "No se puede crear el libro");
    Isbn isbn = new Isbn(requestBook.isbn());
    Optional<Book> optionalBook = bookRepository.findByIsbnIncludingDeleted(isbn.value());
    if (optionalBook.isPresent()) {
      Book existingBook = optionalBook.get();
      return this.restoreAndUpdateBookOrThrow(requestBook, existingBook, genre, authors);
    }
    Book newBook =
        Book.builder()
            .isbn(isbn)
            .title(requestBook.title())
            .authors(authors)
            .price(requestBook.price())
            .description(requestBook.description())
            .publisher(requestBook.publisher())
            .genre(genre)
            .imageUrl(requestBook.imageUrl())
            .build();
    return bookMapper.toResponse(bookRepository.save(newBook));
  }

  @Transactional
  @Override
  public BookResponseDTO update(UUID uuid, BookRequestDTO requestBook) {
    Objects.requireNonNull(uuid, "El UUID no puede ser nulo");
    Objects.requireNonNull(
        requestBook, "Los datos del libro que quiere actualizar no pueden ser nulos");
    Genre genre = this.getGenreOrThrow(requestBook.genreId(), "No se puede actualizar el libro");
    List<Author> authors =
        this.getAuthorsOrThrow(requestBook.authorIds(), "No se puede actualizar el libro");
    Book existingBook = this.getBookByUuidOrThrow(uuid, "No se puede actualizar el libro");
    Isbn requestedIsbn = new Isbn(requestBook.isbn());
    if (!existingBook.getIsbn().equals(requestedIsbn)) {
      this.checkIsbnIsUniqueOrThrow(requestedIsbn);
    }
    this.updateBookFromRequest(requestBook, existingBook, genre, authors);
    return bookMapper.toResponse(bookRepository.save(existingBook));
  }

  @Override
  @Transactional
  public void deleteByUuid(UUID uuid) {
    Objects.requireNonNull(uuid, "El UUID no puede ser nulo para intentar la eliminación");
    Book book = this.getBookByUuidOrThrow(uuid, "No se puede eliminar");
    book.markAsDeleted();
    bookRepository.save(book);
  }

  private String normalizeFilter(String filter) {
    return (filter != null && !filter.isBlank()) ? StringFormatter.normalizeSpaces(filter) : null;
  }

  private Genre getGenreOrThrow(Long genreId, String errorMessagePrefix) {
    return genreRepository
        .findById(genreId)
        .orElseThrow(() ->
            new ResourceNotFoundException(
                errorMessagePrefix + ". Género con ID: " + genreId + NOT_FOUND_MESSAGE));
  }

  private List<Author> getAuthorsOrThrow(List<UUID> authorIds, String errorMessagePrefix) {
    Map<UUID, Author> authorsByUuid =
        authorRepository.findAllByUuidIn(authorIds).stream()
            .collect(Collectors.toMap(Author::getUuid, Function.identity()));
    List<UUID> missingIds =
        authorIds.stream().filter(uuid -> !authorsByUuid.containsKey(uuid)).toList();
    if (!missingIds.isEmpty()) {
      throw new ResourceNotFoundException(
          errorMessagePrefix + ". No se encontraron los autores con UUID: " + missingIds);
    }
    return authorIds.stream().map(authorsByUuid::get).toList();
  }

  private BookResponseDTO restoreAndUpdateBookOrThrow(
      BookRequestDTO requestBook, Book existingBook, Genre genre, List<Author> authors) {
    if (!existingBook.isDeleted()) {
      throw new DuplicateResourceException(
          "Ya existe un libro activo con el ISBN: " + existingBook.getIsbn());
    } else {
      existingBook.restore();
      this.updateBookFromRequest(requestBook, existingBook, genre, authors);
      return bookMapper.toResponse(bookRepository.save(existingBook));
    }
  }

  private Book getBookByUuidOrThrow(UUID uuid, String errorMessagePrefix) {
    return bookRepository
        .findByUuid(uuid)
        .orElseThrow(() ->
            new ResourceNotFoundException(
                errorMessagePrefix + ". " + this.buildUuidNotFoundMessage(uuid)));
  }

  private void updateBookFromRequest(
      BookRequestDTO requestBook, Book existingBook, Genre genre, List<Author> authors) {
    existingBook.changeIsbn(new Isbn(requestBook.isbn()));
    existingBook.changeTitle(requestBook.title());
    existingBook.replaceAuthors(authors);
    existingBook.changePrice(requestBook.price());
    existingBook.changeDescription(requestBook.description());
    existingBook.changePublisher(requestBook.publisher());
    existingBook.changeGenre(genre);
    existingBook.changeImageUrl(requestBook.imageUrl());
  }

  private void checkIsbnIsUniqueOrThrow(Isbn isbn) {
    Optional<Book> duplicateCandidate = bookRepository.findByIsbnIncludingDeleted(isbn.value());
    if (duplicateCandidate.isPresent()) {
      throw new DuplicateResourceException(
          "No se puede actualizar. El ISBN: " + isbn + " ya pertenece a otro libro");
    }
  }

  private String buildUuidNotFoundMessage(UUID uuid) {
    return "Libro con UUID: " + uuid + NOT_FOUND_MESSAGE;
  }

  // "authors" es una lista y no se puede usar en un ORDER BY. Se ordena por el autor principal
  private Pageable toEntitySort(Pageable pageable) {
    if (pageable.isUnpaged() || pageable.getSort().getOrderFor(AUTHORS_SORT) == null) {
      return pageable;
    }
    List<Sort.Order> orders =
        pageable.getSort().stream()
            .<Sort.Order>map(order ->
                AUTHORS_SORT.equals(order.getProperty())
                    ? order.withProperty(MAIN_AUTHOR_SORT)
                    : order)
            .toList();
    return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(orders));
  }

  // Usa el pageable original para informar el ordenamiento tal como lo pidió el cliente
  private PagedResponse<BookResponseDTO> toPagedResponse(Page<Book> booksPage, Pageable pageable) {
    List<BookResponseDTO> content =
        booksPage.getContent().stream().map(bookMapper::toResponse).toList();
    return PagedResponse.from(new PageImpl<>(content, pageable, booksPage.getTotalElements()));
  }
}
