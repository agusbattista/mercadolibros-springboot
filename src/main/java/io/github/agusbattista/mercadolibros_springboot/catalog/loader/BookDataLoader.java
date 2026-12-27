package io.github.agusbattista.mercadolibros_springboot.catalog.loader;

import io.github.agusbattista.mercadolibros_springboot.catalog.model.Author;
import io.github.agusbattista.mercadolibros_springboot.catalog.model.Book;
import io.github.agusbattista.mercadolibros_springboot.catalog.model.Genre;
import io.github.agusbattista.mercadolibros_springboot.catalog.repository.AuthorRepository;
import io.github.agusbattista.mercadolibros_springboot.catalog.repository.BookRepository;
import io.github.agusbattista.mercadolibros_springboot.catalog.repository.GenreRepository;
import io.github.agusbattista.mercadolibros_springboot.catalog.utils.StringFormatter;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Component
@ConditionalOnBooleanProperty(name = "app.data-loader.enabled", matchIfMissing = true)
@RequiredArgsConstructor
@Slf4j
public class BookDataLoader implements CommandLineRunner {

  private final BookRepository bookRepository;
  private final GenreRepository genreRepository;
  private final AuthorRepository authorRepository;
  private final ObjectMapper objectMapper;

  private record AuthorSeedDTO(String fullName, String biography) {}

  private record BookSeedDTO(
      String isbn,
      String title,
      List<AuthorSeedDTO> authors,
      BigDecimal price,
      String description,
      String publisher,
      String genre,
      String imageUrl) {}

  @Override
  @Transactional
  public void run(String... args) throws Exception {
    if (bookRepository.countAllIncludingDeleted() == 0) {
      log.info("Iniciando la carga de datos de prueba desde /data/books.json...");
      this.loadBooksFromJson();
    } else {
      log.info("La base de datos ya contiene libros. Se omite la carga inicial");
    }
  }

  private void loadBooksFromJson() {
    InputStream inputStream = getClass().getResourceAsStream("/data/books.json");
    List<BookSeedDTO> seedBooks = objectMapper.readValue(inputStream, new TypeReference<>() {});
    Map<String, Genre> genreMap = this.saveGenres(seedBooks);
    Map<String, Author> authorMap = this.saveAuthors(seedBooks);
    List<Book> books = this.createBookList(seedBooks, genreMap, authorMap);
    bookRepository.saveAll(books);
    log.info(
        "Carga exitosa de {} géneros, {} autores y {} libros guardados en la base de datos",
        genreMap.size(),
        authorMap.size(),
        books.size());
  }

  @NonNull
  private Map<String, Genre> saveGenres(List<BookSeedDTO> seedBooks) {
    Map<String, Genre> genreMap = new HashMap<>();
    seedBooks.forEach(seed -> {
      if (!genreMap.containsKey(seed.genre())) {
        String formattedName = StringFormatter.formatName(seed.genre());
        String code = StringFormatter.generateCode(formattedName);
        Genre genre = this.getOrCreateGenre(code, formattedName);
        genreMap.put(seed.genre(), genre);
      }
    });
    return genreMap;
  }

  @NonNull
  private Genre getOrCreateGenre(String code, String formattedName) {
    return genreRepository
        .findByCode(code)
        .orElseGet(() -> {
          Genre newGenre = new Genre();
          newGenre.setName(formattedName);
          newGenre.setCode(code);
          return genreRepository.save(newGenre);
        });
  }

  @NonNull
  private Map<String, Author> saveAuthors(List<BookSeedDTO> seedBooks) {
    Map<String, Author> authorMap = new HashMap<>();
    seedBooks.stream()
        .flatMap(seed -> seed.authors().stream())
        .forEach(seed -> authorMap.computeIfAbsent(seed.fullName(), name -> this.saveAuthor(seed)));
    return authorMap;
  }

  @NonNull
  private Author saveAuthor(AuthorSeedDTO seed) {
    Author author = new Author();
    author.setFullName(seed.fullName());
    author.setBiography(seed.biography());
    return authorRepository.save(author);
  }

  @NonNull
  private List<Book> createBookList(
      List<BookSeedDTO> seedBooks, Map<String, Genre> genreMap, Map<String, Author> authorMap) {
    return seedBooks.stream()
        .map(seed -> {
          Book book = new Book();
          book.setIsbn(seed.isbn());
          book.setTitle(seed.title());
          book.setAuthors(
              seed.authors().stream()
                  .map(author -> authorMap.get(author.fullName()))
                  .collect(Collectors.toCollection(ArrayList::new)));
          book.setPrice(seed.price());
          book.setDescription(seed.description());
          book.setPublisher(seed.publisher());
          book.setImageUrl(seed.imageUrl());
          book.setGenre(genreMap.get(seed.genre()));
          return book;
        })
        .toList();
  }
}
