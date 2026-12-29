package io.github.agusbattista.mercadolibros_springboot.catalog.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import io.github.agusbattista.mercadolibros_springboot.catalog.dto.AuthorSummaryDTO;
import io.github.agusbattista.mercadolibros_springboot.catalog.dto.BookRequestDTO;
import io.github.agusbattista.mercadolibros_springboot.catalog.dto.BookResponseDTO;
import io.github.agusbattista.mercadolibros_springboot.catalog.mapper.AuthorMapperImpl;
import io.github.agusbattista.mercadolibros_springboot.catalog.mapper.BookMapper;
import io.github.agusbattista.mercadolibros_springboot.catalog.mapper.BookMapperImpl;
import io.github.agusbattista.mercadolibros_springboot.catalog.mapper.GenreMapper;
import io.github.agusbattista.mercadolibros_springboot.catalog.mapper.GenreMapperImpl;
import io.github.agusbattista.mercadolibros_springboot.catalog.model.Author;
import io.github.agusbattista.mercadolibros_springboot.catalog.model.Book;
import io.github.agusbattista.mercadolibros_springboot.catalog.model.Genre;
import io.github.agusbattista.mercadolibros_springboot.catalog.model.Isbn;
import io.github.agusbattista.mercadolibros_springboot.catalog.repository.AuthorRepository;
import io.github.agusbattista.mercadolibros_springboot.catalog.repository.BookRepository;
import io.github.agusbattista.mercadolibros_springboot.catalog.repository.GenreRepository;
import io.github.agusbattista.mercadolibros_springboot.shared.exception.DuplicateResourceException;
import io.github.agusbattista.mercadolibros_springboot.shared.exception.InvalidPageRequestException;
import io.github.agusbattista.mercadolibros_springboot.shared.exception.ResourceNotFoundException;
import io.github.agusbattista.mercadolibros_springboot.shared.pagination.PagedResponse;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class BookServiceImplTest {

  // Mismo ISBN que bookRequest
  private static final String ISBN_WITH_HYPHENS = "978-607-31-5573-1";

  @Mock private BookRepository bookRepository;
  @Mock private GenreRepository genreRepository;
  @Mock private AuthorRepository authorRepository;

  private final GenreMapper genreMapper = new GenreMapperImpl();
  private final BookMapper bookMapper = new BookMapperImpl(genreMapper, new AuthorMapperImpl());

  private BookService bookService;

  private BookRequestDTO bookRequest;

  private Genre genre;
  private Author author1;
  private Author author2;

  @BeforeEach
  void setUp() {
    bookService =
        new BookServiceImpl(bookRepository, bookMapper, genreRepository, authorRepository);

    genre = new Genre("Fantasía");
    ReflectionTestUtils.setField(genre, "id", 1L);

    author1 = this.createAuthor(1L, "George R. R. Martin");
    author2 = this.createAuthor(2L, "Elio M. García");

    bookRequest =
        new BookRequestDTO(
            "9786073155731",
            "Canción de Hielo y Fuego (Colección)",
            List.of(author1.getUuid(), author2.getUuid()),
            new BigDecimal("33.99"),
            "La saga completa de Canción de Hielo y Fuego, la obra maestra de la fantasía moderna.",
            "Plaza & Janés",
            1L,
            "https://books.google.com/books/publisher/content?id=krMsDwAAQBAJ&printsec=frontcover&img=1&zoom=4&edge=curl&source=gbs_api");
  }

  @Test
  void findByIsbn_WhenIsbnIsNull_ShouldThrowNullPointerException() {
    assertThatThrownBy(() -> bookService.findByIsbn(null)).isInstanceOf(NullPointerException.class);
  }

  @Test
  void findByIsbn_WhenIsbnExists_ShouldReturnBook() {
    String isbn = bookRequest.isbn();
    Book book = this.createBook();
    when(bookRepository.findByIsbn(new Isbn(isbn))).thenReturn(Optional.of(book));

    Optional<BookResponseDTO> result = bookService.findByIsbn(isbn);

    assertThat(result).isPresent();
    assertThat(result.get().isbn()).isEqualTo(isbn);
    verify(bookRepository).findByIsbn(new Isbn(isbn));
  }

  @Test
  void findByIsbn_WhenIsbnHasHyphens_ShouldSearchWithoutThem() {
    when(bookRepository.findByIsbn(new Isbn(bookRequest.isbn())))
        .thenReturn(Optional.of(this.createBook()));

    Optional<BookResponseDTO> result = bookService.findByIsbn(ISBN_WITH_HYPHENS);

    assertThat(result).isPresent();
    assertThat(result.get().isbn()).isEqualTo(bookRequest.isbn());
  }

  @Test
  void findByIsbn_WhenIsbnDoesNotExist_ShouldReturnEmptyOptional() {
    String isbn = "9780321247148";
    when(bookRepository.findByIsbn(new Isbn(isbn))).thenReturn(Optional.empty());

    Optional<BookResponseDTO> result = bookService.findByIsbn(isbn);

    assertThat(result).isEmpty();
    verify(bookRepository).findByIsbn(new Isbn(isbn));
  }

  @Test
  void findByIsbn_WhenIsbnIsInvalid_ShouldThrowIllegalArgumentException() {
    assertThatThrownBy(() -> bookService.findByIsbn("0000000000000"))
        .isInstanceOf(IllegalArgumentException.class);

    verifyNoInteractions(bookRepository);
  }

  @Test
  void create_WhenBookIsNull_ShouldThrowNullPointerException() {
    assertThatThrownBy(() -> bookService.create(null)).isInstanceOf(NullPointerException.class);
  }

  @Test
  void create_WhenGenreDoesNotExist_ShouldThrowResourceNotFoundException() {
    when(genreRepository.findById(bookRequest.genreId())).thenReturn(Optional.empty());

    assertThatThrownBy(() -> bookService.create(bookRequest))
        .isInstanceOf(ResourceNotFoundException.class);

    verify(genreRepository).findById(bookRequest.genreId());
    verifyNoInteractions(bookRepository);
  }

  @Test
  void create_WhenAnAuthorDoesNotExist_ShouldThrowResourceNotFoundException() {
    when(genreRepository.findById(bookRequest.genreId())).thenReturn(Optional.of(genre));
    when(authorRepository.findAllByUuidIn(bookRequest.authorIds())).thenReturn(List.of(author1));

    assertThatThrownBy(() -> bookService.create(bookRequest))
        .isInstanceOf(ResourceNotFoundException.class);

    verifyNoInteractions(bookRepository);
  }

  @Test
  void update_WhenAnAuthorDoesNotExist_ShouldThrowResourceNotFoundException() {
    UUID uuid = UUID.randomUUID();
    when(genreRepository.findById(bookRequest.genreId())).thenReturn(Optional.of(genre));
    when(authorRepository.findAllByUuidIn(bookRequest.authorIds())).thenReturn(List.of(author1));

    assertThatThrownBy(() -> bookService.update(uuid, bookRequest))
        .isInstanceOf(ResourceNotFoundException.class);

    verifyNoInteractions(bookRepository);
  }

  @Test
  void create_WhenBookDoesNotExist_ShouldReturnSavedBook() {
    when(genreRepository.findById(bookRequest.genreId())).thenReturn(Optional.of(genre));
    when(authorRepository.findAllByUuidIn(bookRequest.authorIds()))
        .thenReturn(List.of(author2, author1));
    when(bookRepository.findByIsbnIncludingDeleted(bookRequest.isbn()))
        .thenReturn(Optional.empty());
    when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));

    BookResponseDTO result = bookService.create(bookRequest);

    this.assertMatchesRequest(result, bookRequest);
    verify(genreRepository).findById(bookRequest.genreId());
    verify(bookRepository).findByIsbnIncludingDeleted(bookRequest.isbn());
    verify(bookRepository).save(any(Book.class));
  }

  @Test
  void create_WhenBookExists_ShouldThrowDuplicateResourceException() {
    when(genreRepository.findById(bookRequest.genreId())).thenReturn(Optional.of(genre));
    when(authorRepository.findAllByUuidIn(bookRequest.authorIds()))
        .thenReturn(List.of(author2, author1));
    Book book = this.createBook();
    when(bookRepository.findByIsbnIncludingDeleted(bookRequest.isbn()))
        .thenReturn(Optional.of(book));

    assertThatThrownBy(() -> bookService.create(bookRequest))
        .isInstanceOf(DuplicateResourceException.class);

    verify(genreRepository).findById(bookRequest.genreId());
    verify(bookRepository).findByIsbnIncludingDeleted(bookRequest.isbn());
    verify(bookRepository, never()).save(any(Book.class));
  }

  @Test
  void create_WhenIsbnHasHyphens_ShouldSaveItWithoutThem() {
    BookRequestDTO request = this.createNewBookRequestWithIsbn(ISBN_WITH_HYPHENS);
    when(genreRepository.findById(request.genreId())).thenReturn(Optional.of(genre));
    when(authorRepository.findAllByUuidIn(request.authorIds()))
        .thenReturn(List.of(author2, author1));
    when(bookRepository.findByIsbnIncludingDeleted(bookRequest.isbn()))
        .thenReturn(Optional.empty());
    when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));

    BookResponseDTO result = bookService.create(request);

    assertThat(result.isbn()).isEqualTo(bookRequest.isbn());
  }

  @Test
  void create_WhenSameIsbnExistsWithoutHyphens_ShouldThrowDuplicateResourceException() {
    BookRequestDTO request = this.createNewBookRequestWithIsbn(ISBN_WITH_HYPHENS);
    when(genreRepository.findById(request.genreId())).thenReturn(Optional.of(genre));
    when(authorRepository.findAllByUuidIn(request.authorIds()))
        .thenReturn(List.of(author2, author1));
    when(bookRepository.findByIsbnIncludingDeleted(bookRequest.isbn()))
        .thenReturn(Optional.of(this.createBook()));

    assertThatThrownBy(() -> bookService.create(request))
        .isInstanceOf(DuplicateResourceException.class);

    verify(bookRepository, never()).save(any(Book.class));
  }

  @Test
  void create_WhenDeletedBookExists_ShouldReturnBook() {
    when(genreRepository.findById(bookRequest.genreId())).thenReturn(Optional.of(genre));
    when(authorRepository.findAllByUuidIn(bookRequest.authorIds()))
        .thenReturn(List.of(author2, author1));
    Book book = this.createBook();
    book.markAsDeleted();
    when(bookRepository.findByIsbnIncludingDeleted(bookRequest.isbn()))
        .thenReturn(Optional.of(book));
    when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));

    BookResponseDTO result = bookService.create(bookRequest);

    this.assertMatchesRequest(result, bookRequest);
    verify(genreRepository).findById(bookRequest.genreId());
    verify(bookRepository).findByIsbnIncludingDeleted(bookRequest.isbn());
    verify(bookRepository).save(argThat(savedBook -> !savedBook.isDeleted()));
  }

  @Test
  void deleteByUuid_WhenUuidIsNull_ShouldThrowNullPointerException() {
    assertThatThrownBy(() -> bookService.deleteByUuid(null))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  void deleteByUuid_WhenUuidExists_ShouldDeleteBook() {
    UUID uuid = UUID.randomUUID();
    Book book = this.createBook();
    when(bookRepository.findByUuid(uuid)).thenReturn(Optional.of(book));

    bookService.deleteByUuid(uuid);

    verify(bookRepository).findByUuid(uuid);
    verify(bookRepository).save(book);
    verify(bookRepository, never()).delete(any(Book.class));
    assertThat(book.isDeleted()).isTrue();
  }

  @Test
  void deleteByUuid_WhenUuidDoesNotExist_ShouldThrowResourceNotFoundException() {
    UUID uuid = UUID.randomUUID();
    when(bookRepository.findByUuid(uuid)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> bookService.deleteByUuid(uuid))
        .isInstanceOf(ResourceNotFoundException.class);

    verify(bookRepository).findByUuid(uuid);
  }

  @Test
  void update_WhenUuidIsNull_ShouldThrowNullPointerException() {
    assertThatThrownBy(() -> bookService.update(null, bookRequest))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  void update_WhenRequestBookIsNull_ShouldThrowNullPointerException() {
    UUID uuid = UUID.randomUUID();
    assertThatThrownBy(() -> bookService.update(uuid, null))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  void update_WhenBookDoesNotExist_ShouldThrowResourceNotFoundException() {
    UUID uuid = UUID.randomUUID();
    when(genreRepository.findById(bookRequest.genreId())).thenReturn(Optional.of(genre));
    when(authorRepository.findAllByUuidIn(bookRequest.authorIds()))
        .thenReturn(List.of(author2, author1));
    when(bookRepository.findByUuid(uuid)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> bookService.update(uuid, bookRequest))
        .isInstanceOf(ResourceNotFoundException.class);
    verify(genreRepository).findById(bookRequest.genreId());
    verify(bookRepository).findByUuid(uuid);
    verify(bookRepository, never()).save(any(Book.class));
  }

  @Test
  void update_WhenGenreDoesNotExist_ShouldThrowResourceNotFoundException() {
    UUID uuid = UUID.randomUUID();
    when(genreRepository.findById(bookRequest.genreId())).thenReturn(Optional.empty());

    assertThatThrownBy(() -> bookService.update(uuid, bookRequest))
        .isInstanceOf(ResourceNotFoundException.class);

    verify(genreRepository).findById(bookRequest.genreId());
    verifyNoInteractions(bookRepository);
  }

  @Test
  void update_WhenBookExists_ShouldUpdateAllFields() {
    UUID uuid = UUID.randomUUID();
    Book book =
        Book.builder()
            .isbn(new Isbn(bookRequest.isbn()))
            .title("Título anterior")
            .authors(List.of(author2))
            .price(new BigDecimal("1.00"))
            .description("Descripción anterior del libro.")
            .publisher("Editorial anterior")
            .genre(new Genre("Tecnología"))
            .imageUrl("https://example.com/anterior.jpg")
            .build();
    ReflectionTestUtils.setField(book, "uuid", uuid);
    when(genreRepository.findById(bookRequest.genreId())).thenReturn(Optional.of(genre));
    when(authorRepository.findAllByUuidIn(bookRequest.authorIds()))
        .thenReturn(List.of(author2, author1));
    when(bookRepository.findByUuid(uuid)).thenReturn(Optional.of(book));
    when(bookRepository.save(book)).thenReturn(book);

    BookResponseDTO result = bookService.update(uuid, bookRequest);

    assertThat(result.uuid()).isEqualTo(uuid);
    this.assertMatchesRequest(result, bookRequest);
    verify(genreRepository).findById(bookRequest.genreId());
    verify(bookRepository).findByUuid(uuid);
    verify(bookRepository).save(book);
  }

  @Test
  void update_WhenSameIsbnHasHyphens_ShouldNotTreatItAsNewIsbn() {
    UUID uuid = UUID.randomUUID();
    Book book = this.createBook();
    BookRequestDTO request = this.createNewBookRequestWithIsbn(ISBN_WITH_HYPHENS);
    when(genreRepository.findById(request.genreId())).thenReturn(Optional.of(genre));
    when(authorRepository.findAllByUuidIn(request.authorIds()))
        .thenReturn(List.of(author2, author1));
    when(bookRepository.findByUuid(uuid)).thenReturn(Optional.of(book));
    when(bookRepository.save(book)).thenReturn(book);

    BookResponseDTO result = bookService.update(uuid, request);

    assertThat(result.isbn()).isEqualTo(bookRequest.isbn());
    verify(bookRepository, never()).findByIsbnIncludingDeleted(any());
  }

  @Test
  void update_WhenNewIsbnDoesNotExist_ShouldUpdateBook() {
    UUID uuid = UUID.randomUUID();
    Book book = this.createBook();
    ReflectionTestUtils.setField(book, "uuid", uuid);
    String newIsbn = "9780321247148";
    BookRequestDTO newBookRequest = this.createNewBookRequestWithIsbn(newIsbn);
    when(genreRepository.findById(newBookRequest.genreId())).thenReturn(Optional.of(genre));
    when(authorRepository.findAllByUuidIn(newBookRequest.authorIds()))
        .thenReturn(List.of(author2, author1));
    when(bookRepository.findByUuid(uuid)).thenReturn(Optional.of(book));
    when(bookRepository.findByIsbnIncludingDeleted(newIsbn)).thenReturn(Optional.empty());
    when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));

    BookResponseDTO result = bookService.update(uuid, newBookRequest);

    assertThat(result.uuid()).isEqualTo(uuid);
    assertThat(result.isbn()).isEqualTo(newIsbn);
    assertThat(result.genre().id()).isEqualTo(genre.getId());
    verify(genreRepository).findById(bookRequest.genreId());
    verify(bookRepository).findByUuid(uuid);
    verify(bookRepository).findByIsbnIncludingDeleted(newIsbn);
    verify(bookRepository).save(any(Book.class));
  }

  @Test
  void update_WhenNewIsbnExists_ShouldThrowDuplicateResourceException() {
    UUID uuid = UUID.randomUUID();
    Book book = this.createBook();
    ReflectionTestUtils.setField(book, "uuid", uuid);
    String newIsbn = "9780321247148";
    BookRequestDTO newBookRequest = createNewBookRequestWithIsbn(newIsbn);
    Book otherBook = this.createBook();
    otherBook.changeIsbn(new Isbn(newIsbn));
    otherBook.markAsDeleted();
    Genre techGenre = new Genre("Tecnología");
    ReflectionTestUtils.setField(techGenre, "id", 2L);
    when(genreRepository.findById(newBookRequest.genreId())).thenReturn(Optional.of(techGenre));
    when(authorRepository.findAllByUuidIn(newBookRequest.authorIds()))
        .thenReturn(List.of(author2, author1));
    when(bookRepository.findByUuid(uuid)).thenReturn(Optional.of(book));
    when(bookRepository.findByIsbnIncludingDeleted(newIsbn)).thenReturn(Optional.of(otherBook));

    assertThatThrownBy(() -> bookService.update(uuid, newBookRequest))
        .isInstanceOf(DuplicateResourceException.class);

    verify(genreRepository).findById(newBookRequest.genreId());
    verify(bookRepository).findByUuid(uuid);
    verify(bookRepository).findByIsbnIncludingDeleted(newIsbn);
    verify(bookRepository, never()).save(any(Book.class));
  }

  @Test
  void findAll_Paged_ShouldReturnPagedResponse() {
    Pageable pageable = PageRequest.of(0, 10);
    Pageable pageableWithId = PageRequest.of(0, 10, Sort.by("id"));
    Book book = this.createBook();
    Page<Book> booksPage = new PageImpl<>(List.of(book), pageableWithId, 1);
    when(bookRepository.findAll(pageableWithId)).thenReturn(booksPage);

    PagedResponse<BookResponseDTO> response = bookService.findAll(pageable);

    assertThat(response).isNotNull();
    assertThat(response.content()).hasSize(1);
    assertThat(response.content().getFirst().isbn()).isEqualTo(bookRequest.isbn());
    assertThat(response.content().getFirst().genre().id()).isEqualTo(bookRequest.genreId());
    assertThat(response.page()).isZero();
    assertThat(response.totalElements()).isEqualTo(1);
    assertThat(response.totalPages()).isEqualTo(1);
    verify(bookRepository).findAll(pageableWithId);
  }

  @Test
  void findBooksByCriteria_Paged_ShouldReturnPagedResponse() {
    String title = "Hielo";
    Pageable pageable = PageRequest.of(0, 5);
    Pageable pageableWithId = PageRequest.of(0, 5, Sort.by("id"));
    Book book = this.createBook();
    Page<Book> booksPage = new PageImpl<>(List.of(book), pageableWithId, 1);
    when(bookRepository.findBooksByCriteria(title, null, null, null, pageableWithId))
        .thenReturn(booksPage);

    PagedResponse<BookResponseDTO> response =
        bookService.findBooksByCriteria(title, null, null, null, pageable);

    assertThat(response).isNotNull();
    assertThat(response.content()).hasSize(1);
    assertThat(response.page()).isZero();
    assertThat(response.totalElements()).isEqualTo(1);
    assertThat(response.totalPages()).isEqualTo(1);
    assertThat(response.content().getFirst().title()).isEqualTo(bookRequest.title());
    assertThat(response.content().getFirst().genre().id()).isEqualTo(bookRequest.genreId());
    verify(bookRepository).findBooksByCriteria(title, null, null, null, pageableWithId);
  }

  @Test
  void findBooksByCriteria_WhenFiltersHaveExtraSpaces_ShouldRemoveThem() {
    Pageable pageable = PageRequest.of(0, 5);
    Pageable pageableWithId = PageRequest.of(0, 5, Sort.by("id"));
    when(bookRepository.findBooksByCriteria(
            "el hobbit", "J.R.R. Tolkien", "Ciencia Ficción", "Plaza & Janés", pageableWithId))
        .thenReturn(new PageImpl<>(List.of(this.createBook()), pageableWithId, 1));

    PagedResponse<BookResponseDTO> response =
        bookService.findBooksByCriteria(
            " el   hobbit ",
            "J.R.R.  Tolkien ",
            " ciencia  ficción",
            "\tPlaza & \t Janés",
            pageable);

    assertThat(response.content()).hasSize(1);
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "   ", "\t \n"})
  void findBooksByCriteria_WhenFiltersAreBlank_ShouldNotFilter(String filter) {
    Pageable pageable = PageRequest.of(0, 5);
    Pageable pageableWithId = PageRequest.of(0, 5, Sort.by("id"));
    when(bookRepository.findBooksByCriteria(null, null, null, null, pageableWithId))
        .thenReturn(new PageImpl<>(List.of(this.createBook()), pageableWithId, 1));

    PagedResponse<BookResponseDTO> response =
        bookService.findBooksByCriteria(filter, filter, filter, filter, pageable);

    assertThat(response.content()).hasSize(1);
  }

  @Test
  void findAll_SortedByAuthors_ShouldSortByMainAuthorAndReportRequestedSort() {
    Pageable requested =
        PageRequest.of(1, 5, Sort.by(Sort.Order.desc("authors"), Sort.Order.asc("price")));
    Pageable translated =
        PageRequest.of(
            1,
            5,
            Sort.by(
                Sort.Order.desc("mainAuthorName"), Sort.Order.asc("price"), Sort.Order.asc("id")));
    when(bookRepository.findAll(translated)).thenReturn(Page.empty(translated));

    PagedResponse<BookResponseDTO> response = bookService.findAll(requested);

    assertThat(response.page()).isEqualTo(1);
    assertThat(response.sort()).containsExactly(entry("authors", "DESC"), entry("price", "ASC"));
    verify(bookRepository).findAll(translated);
  }

  @Test
  void findBooksByCriteria_SortedByAuthors_ShouldFilterByAuthorsAndSortByMainAuthor() {
    String authors = "Martin";
    Pageable requested = PageRequest.of(0, 5, Sort.by("authors"));
    Pageable translated = PageRequest.of(0, 5, Sort.by("mainAuthorName", "id"));
    when(bookRepository.findBooksByCriteria(null, authors, null, null, translated))
        .thenReturn(Page.empty(translated));

    PagedResponse<BookResponseDTO> response =
        bookService.findBooksByCriteria(null, authors, null, null, requested);

    assertThat(response.sort()).containsExactly(entry("authors", "ASC"));
    verify(bookRepository).findBooksByCriteria(null, authors, null, null, translated);
  }

  @Test
  void findAll_WhenPageIsOutOfRange_ShouldThrowInvalidPageRequestException() {
    Pageable pageable = PageRequest.of(Integer.MAX_VALUE, 50);

    assertThatThrownBy(() -> bookService.findAll(pageable))
        .isInstanceOf(InvalidPageRequestException.class)
        .message()
        .isNotBlank();

    verifyNoInteractions(bookRepository);
  }

  @Test
  void findBooksByCriteria_WhenPageIsOutOfRange_ShouldThrowInvalidPageRequestException() {
    Pageable pageable = PageRequest.of(Integer.MAX_VALUE, 50);

    assertThatThrownBy(() -> bookService.findBooksByCriteria(null, null, null, null, pageable))
        .isInstanceOf(InvalidPageRequestException.class)
        .message()
        .isNotBlank();

    verifyNoInteractions(bookRepository);
  }

  @Test
  void findAll_WhenUnsorted_ShouldSortByIdAndReportNoSort() {
    Pageable pageable = PageRequest.of(0, 5);
    Pageable pageableWithId = PageRequest.of(0, 5, Sort.by("id"));
    when(bookRepository.findAll(pageableWithId)).thenReturn(Page.empty(pageableWithId));

    PagedResponse<BookResponseDTO> response = bookService.findAll(pageable);

    assertThat(response.sort()).containsExactly(entry("sorted", "NONE"));
    verify(bookRepository).findAll(pageableWithId);
  }

  @Test
  void findBooksByCriteria_WhenUnsorted_ShouldSortByIdAndReportNoSort() {
    Pageable pageable = PageRequest.of(0, 5);
    Pageable pageableWithId = PageRequest.of(0, 5, Sort.by("id"));
    when(bookRepository.findBooksByCriteria("Dune", null, null, null, pageableWithId))
        .thenReturn(Page.empty(pageableWithId));

    PagedResponse<BookResponseDTO> response =
        bookService.findBooksByCriteria("Dune", null, null, null, pageable);

    assertThat(response.sort()).containsExactly(entry("sorted", "NONE"));
    verify(bookRepository).findBooksByCriteria("Dune", null, null, null, pageableWithId);
  }

  @Test
  void findAll_WhenSorted_ShouldBreakTiesByIdAndReportRequestedSort() {
    Pageable requested = PageRequest.of(0, 5, Sort.by(Sort.Order.desc("price")));
    Pageable withTieBreaker =
        PageRequest.of(0, 5, Sort.by(Sort.Order.desc("price"), Sort.Order.asc("id")));
    when(bookRepository.findAll(withTieBreaker)).thenReturn(Page.empty(withTieBreaker));

    PagedResponse<BookResponseDTO> response = bookService.findAll(requested);

    assertThat(response.sort()).containsExactly(entry("price", "DESC"));
    verify(bookRepository).findAll(withTieBreaker);
  }

  @Test
  void findBooksByCriteria_WhenSorted_ShouldBreakTiesByIdAndReportRequestedSort() {
    Pageable requested = PageRequest.of(0, 5, Sort.by(Sort.Order.desc("price")));
    Pageable withTieBreaker =
        PageRequest.of(0, 5, Sort.by(Sort.Order.desc("price"), Sort.Order.asc("id")));
    when(bookRepository.findBooksByCriteria("Dune", null, null, null, withTieBreaker))
        .thenReturn(Page.empty(withTieBreaker));

    PagedResponse<BookResponseDTO> response =
        bookService.findBooksByCriteria("Dune", null, null, null, requested);

    assertThat(response.sort()).containsExactly(entry("price", "DESC"));
    verify(bookRepository).findBooksByCriteria("Dune", null, null, null, withTieBreaker);
  }

  @Test
  void findAll_Paged_WhenEmpty_ShouldReturnEmptyPagedResponse() {
    Pageable pageable = PageRequest.of(0, 10);
    Pageable pageableWithId = PageRequest.of(0, 10, Sort.by("id"));
    Page<Book> emptyPage = Page.empty(pageableWithId);
    when(bookRepository.findAll(pageableWithId)).thenReturn(emptyPage);

    PagedResponse<BookResponseDTO> response = bookService.findAll(pageable);

    assertThat(response.content()).isEmpty();
    assertThat(response.totalElements()).isZero();
    assertThat(response.totalPages()).isZero();
    verify(bookRepository).findAll(pageableWithId);
  }

  private Author createAuthor(Long id, String fullName) {
    Author author = new Author(fullName, "Biografía de prueba de " + fullName);
    ReflectionTestUtils.setField(author, "id", id);
    ReflectionTestUtils.setField(author, "uuid", UUID.randomUUID());
    return author;
  }

  private Book createBook() {
    return Book.builder()
        .isbn(new Isbn(bookRequest.isbn()))
        .title(bookRequest.title())
        .authors(List.of(author1, author2))
        .price(bookRequest.price())
        .description(bookRequest.description())
        .publisher(bookRequest.publisher())
        .genre(genre)
        .imageUrl(bookRequest.imageUrl())
        .build();
  }

  private void assertMatchesRequest(BookResponseDTO response, BookRequestDTO request) {
    assertThat(response.isbn()).isEqualTo(request.isbn());
    assertThat(response.title()).isEqualTo(request.title());
    assertThat(response.authors())
        .extracting(AuthorSummaryDTO::uuid)
        .containsExactlyElementsOf(request.authorIds());
    assertThat(response.price()).isEqualTo(request.price());
    assertThat(response.description()).isEqualTo(request.description());
    assertThat(response.publisher()).isEqualTo(request.publisher());
    assertThat(response.genre().id()).isEqualTo(request.genreId());
    assertThat(response.imageUrl()).isEqualTo(request.imageUrl());
  }

  private BookRequestDTO createNewBookRequestWithIsbn(String newIsbn) {
    return new BookRequestDTO(
        newIsbn,
        bookRequest.title(),
        bookRequest.authorIds(),
        bookRequest.price(),
        bookRequest.description(),
        bookRequest.publisher(),
        bookRequest.genreId(),
        bookRequest.imageUrl());
  }

  @ParameterizedTest
  @ValueSource(strings = {"foo", "id", "deleted", "genre", "authors.fullName", "mainAuthorName"})
  void findAll_WhenSortFieldIsNotAllowed_ShouldThrowInvalidPageRequestException(String field) {
    Pageable pageable = PageRequest.of(0, 5, Sort.by(field));

    assertThatThrownBy(() -> bookService.findAll(pageable))
        .isInstanceOf(InvalidPageRequestException.class)
        .message()
        .isNotBlank();

    verifyNoInteractions(bookRepository);
  }

  @ParameterizedTest
  @ValueSource(strings = {"foo", "id", "deleted", "genre", "authors.fullName", "mainAuthorName"})
  void findBooksByCriteria_WhenSortFieldIsNotAllowed_ShouldThrowInvalidPageRequestException(
      String field) {
    Pageable pageable = PageRequest.of(0, 5, Sort.by(field));

    assertThatThrownBy(() -> bookService.findBooksByCriteria(null, null, null, null, pageable))
        .isInstanceOf(InvalidPageRequestException.class)
        .message()
        .isNotBlank();

    verifyNoInteractions(bookRepository);
  }

  @ParameterizedTest
  @ValueSource(strings = {"title", "isbn", "price", "publisher", "authors", "genre.name"})
  void findAll_WhenSortFieldIsAllowed_ShouldQueryRepository(String field) {
    Pageable pageable = PageRequest.of(0, 5, Sort.by(field));
    when(bookRepository.findAll(any(Pageable.class))).thenReturn(Page.empty(pageable));

    bookService.findAll(pageable);

    verify(bookRepository).findAll(any(Pageable.class));
  }
}
