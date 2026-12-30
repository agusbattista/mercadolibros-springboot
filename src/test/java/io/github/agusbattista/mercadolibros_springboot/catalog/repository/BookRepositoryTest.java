package io.github.agusbattista.mercadolibros_springboot.catalog.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.agusbattista.mercadolibros_springboot.catalog.model.Author;
import io.github.agusbattista.mercadolibros_springboot.catalog.model.Book;
import io.github.agusbattista.mercadolibros_springboot.catalog.model.Genre;
import io.github.agusbattista.mercadolibros_springboot.catalog.model.Isbn;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@DataJpaTest
class BookRepositoryTest {

  @Autowired private BookRepository bookRepository;

  @Autowired private TestEntityManager entityManager;

  private Book book1;
  private Book book2;
  private Book book3;

  @BeforeEach
  void setUp() {
    Genre genre1 = new Genre("Fantasía");
    entityManager.persist(genre1);

    book1 =
        Book.builder()
            .isbn(new Isbn("9786073155731"))
            .title("Canción de Hielo y Fuego (Colección)")
            .authors(this.persistAuthors("George R. R. Martin"))
            .price(new BigDecimal("33.99"))
            .description(
                "La saga completa de Canción de Hielo y Fuego, la obra maestra de la fantasía moderna.")
            .publisher("Plaza & Janés")
            .genre(genre1)
            .imageUrl(
                "https://books.google.com/books/publisher/content?id=krMsDwAAQBAJ&printsec=frontcover&img=1&zoom=4&edge=curl&source=gbs_api")
            .build();
    entityManager.persist(book1);

    book2 =
        Book.builder()
            .isbn(new Isbn("9788445073728"))
            .title("La Comunidad del Anillo")
            .authors(this.persistAuthors("J. R. R. Tolkien"))
            .price(new BigDecimal("12.99"))
            .description("La primera parte de la historia de la Guerra del Anillo.")
            .publisher("Minotauro")
            .genre(genre1)
            .imageUrl(
                "https://books.google.com/books/content?id=DYmUGGwZ8_oC&printsec=frontcover&img=1&zoom=4&edge=curl&source=gbs_api")
            .build();
    entityManager.persist(book2);

    book3 =
        Book.builder()
            .isbn(new Isbn("9788401337208"))
            .title("El nombre del viento")
            .authors(this.persistAuthors("Patrick Rothfuss"))
            .price(new BigDecimal("17.99"))
            .description(
                "La historia de Kvothe, músico, mendigo, ladrón, estudiante, mago, héroe y asesino.")
            .publisher("Plaza & Janés")
            .genre(genre1)
            .imageUrl(
                "https://books.google.com/books/publisher/content?id=IZWWDwAAQBAJ&printsec=frontcover&img=1&zoom=4&edge=curl&source=gbs_api")
            .build();
    entityManager.persist(book3);

    entityManager.flush();
  }

  @Test
  void findBooksByCriteria_ByTitle_ShouldReturnMatchingBooks() {
    Page<Book> found =
        bookRepository.findBooksByCriteria("hielo", null, null, null, Pageable.unpaged());
    assertThat(found.getContent())
        .hasSize(1)
        .extracting(Book::getTitle)
        .containsExactly("Canción de Hielo y Fuego (Colección)");
    Page<Book> otherFound =
        bookRepository.findBooksByCriteria("n", null, null, null, Pageable.unpaged());
    assertThat(otherFound.getContent()).hasSize(3);
  }

  @Test
  void findBooksByCriteria_ByTitle_ShouldNotReturnBooks() {
    Page<Book> found =
        bookRepository.findBooksByCriteria("Refactoring", null, null, null, Pageable.unpaged());
    assertThat(found.getContent()).isEmpty();
  }

  @Test
  void findBooksByCriteria_ByAuthors_ShouldReturnMatchingBooks() {
    Page<Book> found =
        bookRepository.findBooksByCriteria(null, "martin", null, null, Pageable.unpaged());
    assertThat(found.getContent())
        .hasSize(1)
        .flatExtracting(Book::getAuthors)
        .extracting(Author::getFullName)
        .containsExactly("George R. R. Martin");
  }

  @Test
  void findBooksByCriteria_ByAuthors_ShouldNotReturnBooks() {
    Page<Book> found =
        bookRepository.findBooksByCriteria(null, "martina", null, null, Pageable.unpaged());
    assertThat(found.getContent()).isEmpty();
  }

  @Test
  void findBooksByCriteria_ByGenre_ShouldReturnMatchingBooks() {
    Page<Book> found =
        bookRepository.findBooksByCriteria(null, null, "Fantasía", null, Pageable.unpaged());
    assertThat(found.getContent()).hasSize(3);
  }

  @Test
  void findBooksByCriteria_ByGenre_ShouldNotReturnBooks() {
    Page<Book> found =
        bookRepository.findBooksByCriteria(null, null, "FANTASY", null, Pageable.unpaged());
    assertThat(found.getContent()).isEmpty();
  }

  @Test
  void findBooksByCriteria_ByPublisher_ShouldReturnMatchingBooks() {
    Page<Book> found =
        bookRepository.findBooksByCriteria(null, null, null, "Janés", Pageable.unpaged());
    assertThat(found.getContent()).hasSize(2);
  }

  @Test
  void findBooksByCriteria_ByPublisher_ShouldNotReturnBooks() {
    Page<Book> found =
        bookRepository.findBooksByCriteria(null, null, null, "Debolsillo", Pageable.unpaged());
    assertThat(found.getContent()).isEmpty();
  }

  @Test
  void findBooksByCriteria_WithMultipleCriteria_ShouldFilterCorrectly() {
    Page<Book> found =
        bookRepository.findBooksByCriteria(null, null, "Fantasía", "Janés", Pageable.unpaged());
    assertThat(found.getContent())
        .hasSize(2)
        .extracting(Book::getTitle)
        .containsExactlyInAnyOrder("Canción de Hielo y Fuego (Colección)", "El nombre del viento");
    Page<Book> otherFound =
        bookRepository.findBooksByCriteria("viento", null, "Fantasía", "Janés", Pageable.unpaged());
    assertThat(otherFound.getContent()).hasSize(1);
    Page<Book> otherFound2 =
        bookRepository.findBooksByCriteria(
            "viento", "patricK", "Fantasía", "Janés", Pageable.unpaged());
    assertThat(otherFound2.getContent()).hasSize(1);
  }

  @Test
  void findBooksByCriteria_CaseInsensitiveSearch_ShouldReturnMatchingBooks() {
    Page<Book> foundByTitle =
        bookRepository.findBooksByCriteria("hIeLo", null, null, null, Pageable.unpaged());
    assertThat(foundByTitle.getContent()).hasSize(1);

    Page<Book> foundByAuthor =
        bookRepository.findBooksByCriteria(null, "tOLkiEn", null, null, Pageable.unpaged());
    assertThat(foundByAuthor.getContent()).hasSize(1);

    Page<Book> foundByPublisher =
        bookRepository.findBooksByCriteria(null, null, null, "jANés", Pageable.unpaged());
    assertThat(foundByPublisher.getContent()).hasSize(2);
  }

  @ParameterizedTest
  @ValueSource(strings = {"%", "_", "\\", "100% J", "a_2"})
  void findBooksByCriteria_WhenFilterHasSpecialCharacters_ShouldSearchThemAsText(String filter) {
    Book book = this.persistBookWithSpecialCharacters();
    Pageable pageable = PageRequest.of(0, 1);

    Page<Book> foundByTitle =
        bookRepository.findBooksByCriteria(filter, null, null, null, pageable);
    Page<Book> foundByAuthor =
        bookRepository.findBooksByCriteria(null, filter, null, null, pageable);
    Page<Book> foundByPublisher =
        bookRepository.findBooksByCriteria(null, null, null, filter, pageable);

    assertThat(List.of(foundByTitle, foundByAuthor, foundByPublisher))
        .allSatisfy(found -> {
          assertThat(found.getContent()).containsExactly(book);
          assertThat(found.getTotalElements()).isEqualTo(1);
        });
  }

  private Book persistBookWithSpecialCharacters() {
    String text = "100% Java_25 \\ Spring";
    Book book =
        Book.builder()
            .isbn(new Isbn("9780321247148"))
            .title(text)
            .authors(this.persistAuthors(text))
            .price(new BigDecimal("10.00"))
            .description("Libro con caracteres especiales en sus textos.")
            .publisher(text)
            .genre(book1.getGenre())
            .imageUrl("https://example.com/java.jpg")
            .build();
    entityManager.persist(book);
    entityManager.flush();
    return book;
  }

  @Test
  void findBooksByCriteria_WithNoCriteria_ShouldReturnAll() {
    Page<Book> found =
        bookRepository.findBooksByCriteria(null, null, null, null, Pageable.unpaged());
    assertThat(found.getContent()).hasSize(3);
  }

  @Test
  void findBooksByCriteria_Paged_ShouldLimitResults() {
    Pageable pageable = PageRequest.of(0, 1);

    Page<Book> found = bookRepository.findBooksByCriteria(null, null, null, null, pageable);

    assertThat(found.getContent()).hasSize(1);
    assertThat(found.getTotalElements()).isEqualTo(3);
    assertThat(found.getTotalPages()).isEqualTo(3);
    assertThat(found.isLast()).isFalse();
  }

  @Test
  void findBooksByCriteria_Paged_ShouldNavigateToLastPage() {
    Pageable pageable = PageRequest.of(2, 1);

    Page<Book> found = bookRepository.findBooksByCriteria(null, null, null, null, pageable);

    assertThat(found.getContent()).isNotEmpty();
    assertThat(found.getNumber()).isEqualTo(2);
    assertThat(found.isLast()).isTrue();
  }

  @Test
  void findBooksByCriteria_Paged_AndSorted_ShouldOrderResults() {
    Pageable pageable = PageRequest.of(0, 10, Sort.by("title").descending());

    Page<Book> found = bookRepository.findBooksByCriteria(null, null, null, null, pageable);

    assertThat(found.getContent())
        .extracting(Book::getTitle)
        .containsExactly(book2.getTitle(), book3.getTitle(), book1.getTitle());
  }

  @Test
  void findBooksByCriteria_Paged_WithFilters_ShouldCountOnlyMatchingBooks() {
    Genre genre2 = new Genre("Cocina");
    entityManager.persist(genre2);

    Book distractorBook =
        Book.builder()
            .isbn(new Isbn("9789878000978"))
            .title("Libro de Cocina")
            .authors(this.persistAuthors("Chef X"))
            .price(new BigDecimal("10.00"))
            .genre(genre2)
            .publisher("Editorial X")
            .description("Recetas de cocina para todos los días.")
            .imageUrl("http://image.url")
            .build();
    entityManager.persist(distractorBook);
    entityManager.flush();

    Pageable pageable = PageRequest.of(0, 2);
    Page<Book> found = bookRepository.findBooksByCriteria(null, null, "Fantasía", null, pageable);

    assertThat(found.getTotalElements()).isEqualTo(3);
    assertThat(found.getContent()).hasSize(2);
    assertThat(found.isLast()).isFalse();
    assertThat(found.getContent()).extracting(b -> b.getGenre().getName()).containsOnly("Fantasía");
  }

  private void persistNewBook() {
    Genre genre2 = new Genre("Ciencia Ficción");
    entityManager.persist(genre2);

    Book book4 =
        Book.builder()
            .isbn(new Isbn("9788466353779"))
            .title("Dune")
            .authors(this.persistAuthors("Frank Herbert"))
            .price(new BigDecimal("14.99"))
            .description(
                "La mayor epopeya de ciencia ficción de todos los tiempos ambientada en Arrakis.")
            .publisher("Debolsillo")
            .genre(genre2)
            .imageUrl(
                "https://books.google.com/books/publisher/content?id=uf5NEAAAQBAJ&printsec=frontcover&img=1&zoom=4&edge=curl&source=gbs_api")
            .build();
    entityManager.persist(book4);
    entityManager.flush();
  }

  @Test
  void findBooksByCriteria_Paged_AndSortedByGenreName_ShouldOrderResults() {
    this.persistNewBook();
    Pageable pageable = PageRequest.of(0, 5, Sort.by("genre.name").ascending());

    Page<Book> found = bookRepository.findAll(pageable);

    assertThat(found.getContent().getFirst().getGenre().getName()).isEqualTo("Ciencia Ficción");
  }

  @Test
  void findByIsbnIncludingDeleted_WhenBookIsDeleted_ShouldReturnBook() {
    book1.markAsDeleted();
    entityManager.merge(book1);
    entityManager.flush();
    Optional<Book> found = bookRepository.findByIsbnIncludingDeleted("9786073155731");
    assertThat(found).isPresent();
    assertThat(found.get().getTitle()).isEqualTo("Canción de Hielo y Fuego (Colección)");
    assertThat(found.get().isDeleted()).isTrue();
  }

  @Test
  void findByIsbnIncludingDeleted_WhenBookExistsAndNotDeleted_ShouldReturnBook() {
    Optional<Book> found = bookRepository.findByIsbnIncludingDeleted("9788445073728");
    assertThat(found).isPresent();
    assertThat(found.get().isDeleted()).isFalse();
  }

  @Test
  void findByIsbnIncludingDeleted_WhenBookNotExists_ShouldReturnEmptyOptional() {
    Optional<Book> found = bookRepository.findByIsbnIncludingDeleted("0000000000000");
    assertThat(found).isEmpty();
  }

  @Test
  void countAllIncludingDeleted_WhenNotExistsDeletedBooks_ShouldReturnThree() {
    assertThat(bookRepository.countAllIncludingDeleted()).isEqualTo(3);
  }

  @Test
  void countAllIncludingDeleted_WhenOneBookIsSoftDeleted_ShouldStillReturnThree() {
    book3.markAsDeleted();
    bookRepository.save(book3);
    entityManager.flush();

    assertThat(bookRepository.countAllIncludingDeleted()).isEqualTo(3);
  }

  @Test
  void count_WhenOneBookIsSoftDeleted_ShouldReturnTwo() {
    book3.markAsDeleted();
    bookRepository.save(book3);
    entityManager.flush();
    entityManager.clear();

    assertThat(bookRepository.count()).isEqualTo(2);
  }

  @Test
  void countAllIncludingDeleted_WhenDatabaseIsEmpty_ShouldReturnZero() {
    entityManager.getEntityManager().createQuery("DELETE FROM Book").executeUpdate();
    entityManager.flush();

    assertThat(bookRepository.countAllIncludingDeleted()).isZero();
  }

  private Book saveNewTechBook(Genre genre3) {
    Book book =
        Book.builder()
            .isbn(new Isbn("9780134757599"))
            .title("Refactoring")
            .authors(this.persistAuthors("Martin Fowler"))
            .price(new BigDecimal("57.99"))
            .genre(genre3)
            .publisher("Addison-Wesley Professional")
            .description(
                "Una guía definitiva sobre cómo mejorar el diseño del código existente sin cambiar su"
                    + " comportamiento externo.")
            .imageUrl(
                "https://books.google.com/books/publisher/content?id=2H1_DwAAQBAJ&printsec=frontcover&img=1&zoom=4&edge=curl&source=gbs_api")
            .build();
    Book savedBook = entityManager.persist(book);
    entityManager.flush();
    return savedBook;
  }

  @Test
  void countByGenreIdIncludingDeleted_WhenDatabaseIsEmpty_ShouldReturnZero() {
    entityManager.getEntityManager().createQuery("DELETE FROM Book").executeUpdate();
    entityManager.flush();

    assertThat(bookRepository.countByGenreIdIncludingDeleted(1L)).isZero();
  }

  @Test
  void countByGenreIdIncludingDeleted_WhenNoAssociatedBooksExist_ShouldReturnZero() {
    assertThat(bookRepository.countByGenreIdIncludingDeleted(999L)).isZero();
  }

  @Test
  void countByGenreIdIncludingDeleted_WhenOneBookIsAssociated_ShouldReturnOne() {
    Genre genreTech = new Genre("Tecnología");
    entityManager.persist(genreTech);
    this.saveNewTechBook(genreTech);

    assertThat(bookRepository.countByGenreIdIncludingDeleted(genreTech.getId())).isEqualTo(1);
  }

  @Test
  void countByGenreIdIncludingDeleted_WhenOneBookIsSoftDeletedAndAssociated_ShouldReturnOne() {
    Genre genreTech = new Genre("Tecnología");
    entityManager.persist(genreTech);
    Book techBook = this.saveNewTechBook(genreTech);
    techBook.markAsDeleted();
    entityManager.persist(techBook);
    entityManager.flush();

    assertThat(bookRepository.countByGenreIdIncludingDeleted(genreTech.getId())).isEqualTo(1);
  }

  private List<Author> persistAuthors(String... fullNames) {
    return Arrays.stream(fullNames)
        .map(fullName -> {
          Author author = new Author(fullName, "Biografía de prueba de " + fullName);
          return entityManager.persist(author);
        })
        .toList();
  }

  private Statistics resetStatistics() {
    Statistics statistics =
        entityManager
            .getEntityManager()
            .getEntityManagerFactory()
            .unwrap(SessionFactory.class)
            .getStatistics();
    statistics.setStatisticsEnabled(true);
    statistics.clear();
    return statistics;
  }

  private List<String> findAuthorNames(Book book) {
    entityManager.flush();
    entityManager.clear();
    return bookRepository.findByUuid(book.getUuid()).orElseThrow().getAuthors().stream()
        .map(Author::getFullName)
        .toList();
  }

  @Test
  void authors_ShouldKeepInsertionOrderStartingAtOne() {
    List<Author> authors = this.persistAuthors("Zeta", "Alfa", "Media");
    book1.replaceAuthors(List.of(authors.get(2), authors.get(0), authors.get(1)));

    assertThat(this.findAuthorNames(book1)).containsExactly("Media", "Zeta", "Alfa");
    List<?> positions =
        entityManager
            .getEntityManager()
            .createNativeQuery(
                "SELECT author_order FROM book_authors WHERE book_id = :id ORDER BY author_order",
                Integer.class)
            .setParameter("id", book1.getId())
            .getResultList();
    assertThat(positions).isEqualTo(List.of(1, 2, 3));
  }

  @Test
  void authors_WhenReplacedWithReversedList_ShouldUpdateOrder() {
    book1.replaceAuthors(this.persistAuthors("Primero", "Segundo", "Tercero"));
    entityManager.flush();

    book1.replaceAuthors(book1.getAuthors().reversed());

    assertThat(this.findAuthorNames(book1)).containsExactly("Tercero", "Segundo", "Primero");
  }

  @Test
  void authors_WhenReplacedWithSameList_ShouldNotRewriteThem() {
    List<Author> authors = this.persistAuthors("Primero", "Segundo");
    book1.replaceAuthors(authors);
    entityManager.flush();
    entityManager.clear();
    Statistics statistics = this.resetStatistics();

    Book found = bookRepository.findByUuid(book1.getUuid()).orElseThrow();
    found.replaceAuthors(authors);
    entityManager.flush();

    assertThat(statistics.getCollectionRecreateCount()).isZero();
    assertThat(statistics.getCollectionRemoveCount()).isZero();
  }

  @Test
  void authors_WhenSharedBetweenBooks_ShouldBeAllowed() {
    List<Author> shared = this.persistAuthors("Compartido");
    book1.replaceAuthors(shared);
    book2.replaceAuthors(shared);
    entityManager.flush();

    assertThat(bookRepository.countByAuthorIdIncludingDeleted(shared.getFirst().getId()))
        .isEqualTo(2);
  }

  @Test
  void countByAuthorIdIncludingDeleted_WhenBookIsSoftDeleted_ShouldStillCountIt() {
    Long authorId = book1.getAuthors().getFirst().getId();
    book1.markAsDeleted();
    bookRepository.save(book1);
    entityManager.flush();

    assertThat(bookRepository.countByAuthorIdIncludingDeleted(authorId)).isEqualTo(1);
  }

  @Test
  void softDelete_ShouldKeepAuthorsAndTheirOrder() {
    book1.replaceAuthors(this.persistAuthors("Zeta", "Alfa", "Media"));
    entityManager.flush();

    book1.markAsDeleted();
    bookRepository.save(book1);
    entityManager.flush();
    entityManager.clear();

    assertThat(bookRepository.findByUuid(book1.getUuid())).isEmpty();
    Book deleted = bookRepository.findByIsbnIncludingDeleted(book1.getIsbn().value()).orElseThrow();
    assertThat(deleted.getAuthors())
        .extracting(Author::getFullName)
        .containsExactly("Zeta", "Alfa", "Media");
  }

  @Test
  void delete_ShouldBeRejectedAndKeepBookWithItsAuthors() {
    assertThatThrownBy(() -> bookRepository.delete(book1))
        .isInstanceOf(UnsupportedOperationException.class);

    assertThat(this.findAuthorNames(book1)).containsExactly("George R. R. Martin");
  }

  @Test
  void findBooksByCriteria_WhenSeveralAuthorsMatch_ShouldNotDuplicateBook() {
    book1.replaceAuthors(this.persistAuthors("Ana Pérez", "Luis Pérez"));
    entityManager.flush();

    Page<Book> found =
        bookRepository.findBooksByCriteria(null, "pérez", null, null, PageRequest.of(0, 5));

    assertThat(found.getContent()).containsExactly(book1);
    assertThat(found.getTotalElements()).isEqualTo(1);
  }

  @Test
  void findBooksByCriteria_WhenOnlySecondaryAuthorMatches_ShouldReturnBook() {
    book1.replaceAuthors(this.persistAuthors("Ana Pérez", "Luis Gómez"));
    entityManager.flush();

    Page<Book> found =
        bookRepository.findBooksByCriteria(null, "gómez", null, null, PageRequest.of(0, 5));

    assertThat(found.getContent()).containsExactly(book1);
  }

  @Test
  void restore_WhenAuthorsAreReplaced_ShouldKeepOnlyNewAuthorsInOrder() {
    List<Author> authors = this.persistAuthors("Zeta", "Alfa", "Media");
    book1.replaceAuthors(List.of(authors.get(0), authors.get(1)));
    book1.markAsDeleted();
    entityManager.flush();
    entityManager.clear();

    Book deleted = bookRepository.findByIsbnIncludingDeleted(book1.getIsbn().value()).orElseThrow();
    deleted.restore();
    deleted.replaceAuthors(List.of(authors.get(1), authors.get(2)));
    bookRepository.save(deleted);

    assertThat(this.findAuthorNames(deleted)).containsExactly("Alfa", "Media");
  }

  @Test
  void sortByMainAuthorName_ShouldUseFirstAuthorWithoutDuplicatingBooks() {
    book1.replaceAuthors(this.persistAuthors("Marta", "Alfa"));
    book2.replaceAuthors(this.persistAuthors("Zeta", "Beta"));
    book3.replaceAuthors(this.persistAuthors("Carlos"));
    entityManager.flush();
    entityManager.clear();
    Pageable pageable = PageRequest.of(0, 2, Sort.by("mainAuthorName"));

    Page<Book> all = bookRepository.findAll(pageable);
    Page<Book> search = bookRepository.findBooksByCriteria(null, null, null, null, pageable);

    assertThat(all.getContent()).containsExactly(book3, book1);
    assertThat(all.getTotalElements()).isEqualTo(3);
    assertThat(search.getContent()).containsExactly(book3, book1);
    assertThat(search.getTotalElements()).isEqualTo(3);
  }

  @Test
  void findAll_ShouldLoadAuthorsOfAllBooksInOneExtraQuery() {
    entityManager.clear();
    Statistics statistics = this.resetStatistics();

    Page<Book> found = bookRepository.findAll(PageRequest.of(0, 5));
    found.forEach(book -> assertThat(book.getAuthors()).hasSize(1));

    // Una consulta para los 3 libros y otra para los autores de todos ellos
    assertThat(found.getContent()).hasSize(3);
    assertThat(statistics.getPrepareStatementCount()).isEqualTo(2);
  }
}
