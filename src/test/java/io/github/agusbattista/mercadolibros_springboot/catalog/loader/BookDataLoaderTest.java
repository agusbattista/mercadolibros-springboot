package io.github.agusbattista.mercadolibros_springboot.catalog.loader;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import io.github.agusbattista.mercadolibros_springboot.catalog.model.Author;
import io.github.agusbattista.mercadolibros_springboot.catalog.model.Book;
import io.github.agusbattista.mercadolibros_springboot.catalog.model.Genre;
import io.github.agusbattista.mercadolibros_springboot.catalog.repository.AuthorRepository;
import io.github.agusbattista.mercadolibros_springboot.catalog.repository.BookRepository;
import io.github.agusbattista.mercadolibros_springboot.catalog.repository.GenreRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
class BookDataLoaderTest {

  @Mock private BookRepository bookRepository;
  @Mock private GenreRepository genreRepository;
  @Mock private AuthorRepository authorRepository;
  @Captor private ArgumentCaptor<List<Book>> listCaptor;
  private final ObjectMapper objectMapper = new ObjectMapper();
  private BookDataLoader bookDataLoader;

  @BeforeEach
  void setUp() {
    bookDataLoader =
        new BookDataLoader(bookRepository, genreRepository, authorRepository, objectMapper);
  }

  @Test
  void run_WhenDatabaseIsEmpty_ShouldLoadBooks() throws Exception {
    when(bookRepository.countAllIncludingDeleted()).thenReturn(0L);
    when(genreRepository.save(any(Genre.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));
    when(authorRepository.save(any(Author.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    bookDataLoader.run();

    verify(bookRepository).saveAll(listCaptor.capture());
    List<Book> savedBooks = listCaptor.getValue();

    assertThat(savedBooks).isNotEmpty();
    assertThat(savedBooks.getFirst().getTitle()).isNotBlank();
    assertThat(savedBooks.getFirst().getGenre()).isNotNull();
    assertThat(savedBooks)
        .allSatisfy(book -> assertThat(book.getAuthors()).isNotEmpty().doesNotContainNull());
    assertThat(savedBooks)
        .filteredOn(book -> book.getTitle().equals("Design Patterns"))
        .singleElement()
        .satisfies(book ->
            assertThat(book.getAuthors())
                .extracting(Author::getFullName)
                .containsExactly("Erich Gamma", "Richard Helm", "Ralph Johnson", "John Vlissides"));
    verify(bookRepository).countAllIncludingDeleted();
  }

  @Test
  void run_WhenDatabaseHasData_ShouldNotLoadBooks() throws Exception {
    when(bookRepository.countAllIncludingDeleted()).thenReturn(1L);

    bookDataLoader.run();

    verify(bookRepository).countAllIncludingDeleted();
    verify(bookRepository, never()).saveAll(anyList());
    verifyNoInteractions(genreRepository, authorRepository);
  }
}
