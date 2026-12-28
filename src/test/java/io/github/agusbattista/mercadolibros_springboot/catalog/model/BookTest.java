package io.github.agusbattista.mercadolibros_springboot.catalog.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class BookTest {

  private static final String ISBN = "9788466357562";
  private static final String TITLE = "Rayuela";
  private static final BigDecimal PRICE = new BigDecimal("33.99");
  private static final String DESCRIPTION = "Novela que se puede leer en distintos órdenes.";
  private static final String PUBLISHER = "Editorial Sudamericana";
  private static final String IMAGE_URL = "https://example.com/rayuela.jpg";

  private final Author author1 = new Author("Julio Cortázar", "Escritor argentino del siglo XX.");
  private final Author author2 = new Author("Ana Pérez", "Autora del prólogo de esta edición.");
  private final Genre genre = new Genre("Novela");

  @Test
  void build_WhenDataIsValid_ShouldCreateActiveBook() {
    Book book = this.validBook().build();

    assertThat(book.getIsbn()).isEqualTo(ISBN);
    assertThat(book.getTitle()).isEqualTo(TITLE);
    assertThat(book.getAuthors()).containsExactly(author1);
    assertThat(book.getPrice()).isEqualTo(PRICE);
    assertThat(book.getDescription()).isEqualTo(DESCRIPTION);
    assertThat(book.getPublisher()).isEqualTo(PUBLISHER);
    assertThat(book.getGenre()).isEqualTo(genre);
    assertThat(book.getImageUrl()).isEqualTo(IMAGE_URL);
    assertThat(book.isDeleted()).isFalse();
  }

  @Test
  void build_WhenTextsHaveExtraSpaces_ShouldRemoveThem() {
    Book book =
        this.validBook()
            .isbn(" " + ISBN + " ")
            .title("  Cien   años de soledad ")
            .description("  " + DESCRIPTION + " \n")
            .publisher(" Editorial   Sudamericana ")
            .imageUrl(" " + IMAGE_URL + " ")
            .build();

    assertThat(book.getIsbn()).isEqualTo(ISBN);
    assertThat(book.getTitle()).isEqualTo("Cien años de soledad");
    assertThat(book.getDescription()).isEqualTo(DESCRIPTION);
    assertThat(book.getPublisher()).isEqualTo(PUBLISHER);
    assertThat(book.getImageUrl()).isEqualTo(IMAGE_URL);
  }

  @Test
  void build_WhenDescriptionHasLineBreaks_ShouldKeepThem() {
    String description = "Primer párrafo del libro.\n\nSegundo párrafo.";

    Book book = this.validBook().description(description).build();

    assertThat(book.getDescription()).isEqualTo(description);
  }

  @Test
  void build_WhenTitleHasNoLetters_ShouldCreateBook() {
    Book book = this.validBook().title("1984").build();

    assertThat(book.getTitle()).isEqualTo("1984");
  }

  @Test
  void build_WhenDataHasMaxLength_ShouldCreateBook() {
    Book book =
        this.validBook()
            .title("a".repeat(255))
            .description("b".repeat(5000))
            .publisher("c".repeat(255))
            .imageUrl("d".repeat(500))
            .build();

    assertThat(book.getTitle()).hasSize(255);
    assertThat(book.getDescription()).hasSize(5000);
    assertThat(book.getPublisher()).hasSize(255);
    assertThat(book.getImageUrl()).hasSize(500);
  }

  @Test
  void build_WhenDescriptionHasMinLength_ShouldCreateBook() {
    Book book = this.validBook().description("b".repeat(20)).build();

    assertThat(book.getDescription()).hasSize(20);
  }

  @ParameterizedTest
  @ValueSource(strings = {"0", "0.00", "10.5", "1E+3", "99999999.99"})
  void build_WhenPriceIsValid_ShouldCreateBook(BigDecimal price) {
    Book book = this.validBook().price(price).build();

    assertThat(book.getPrice()).isEqualTo(price);
  }

  @Test
  void build_WhenRequiredDataIsMissing_ShouldThrowIllegalArgumentException() {
    this.assertBuildIsRejected(Book.builder());
    this.assertBuildIsRejected(this.validBook().isbn(null));
    this.assertBuildIsRejected(this.validBook().title(null));
    this.assertBuildIsRejected(this.validBook().authors(null));
    this.assertBuildIsRejected(this.validBook().price(null));
    this.assertBuildIsRejected(this.validBook().description(null));
    this.assertBuildIsRejected(this.validBook().publisher(null));
    this.assertBuildIsRejected(this.validBook().genre(null));
    this.assertBuildIsRejected(this.validBook().imageUrl(null));
  }

  @Test
  void changeMethods_WhenDataIsValid_ShouldUpdateBook() {
    Book book = this.validBook().build();
    Genre newGenre = new Genre("Cuentos");

    book.changeIsbn("9780321247148");
    book.changeTitle("  Final   del juego ");
    book.changePrice(new BigDecimal("10.00"));
    book.changeDescription(" Libro de cuentos de Julio Cortázar. ");
    book.changePublisher(" Alfaguara ");
    book.changeGenre(newGenre);
    book.changeImageUrl("https://example.com/final.jpg");

    assertThat(book.getIsbn()).isEqualTo("9780321247148");
    assertThat(book.getTitle()).isEqualTo("Final del juego");
    assertThat(book.getPrice()).isEqualTo("10.00");
    assertThat(book.getDescription()).isEqualTo("Libro de cuentos de Julio Cortázar.");
    assertThat(book.getPublisher()).isEqualTo("Alfaguara");
    assertThat(book.getGenre()).isEqualTo(newGenre);
    assertThat(book.getImageUrl()).isEqualTo("https://example.com/final.jpg");
  }

  @ParameterizedTest
  @ValueSource(strings = {"978-0-321-24714-8", "978 0321247148", "9780321247148"})
  void changeIsbn_WhenIsbnHasSeparators_ShouldRemoveThem(String isbn) {
    Book book = this.validBook().build();

    book.changeIsbn(isbn);

    assertThat(book.getIsbn()).isEqualTo("9780321247148");
  }

  @ParameterizedTest
  @ValueSource(strings = {"9780321247148", "9791090636071", "0201633612", "080442957X"})
  void changeIsbn_WhenIsbnIsValid_ShouldUpdateIsbn(String isbn) {
    Book book = this.validBook().build();

    book.changeIsbn(isbn);

    assertThat(book.getIsbn()).isEqualTo(isbn);
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(
      strings = {
        "   ",
        "---",
        "abc9780321247148",
        "978032124714",
        "97803212471480",
        "978032124714X",
        "08044X9570",
        "978_0321247148"
      })
  void changeIsbn_WhenIsbnIsInvalid_ShouldThrowAndKeepPreviousIsbn(String isbn) {
    Book book = this.validBook().build();

    this.assertIsRejected(() -> book.changeIsbn(isbn));

    assertThat(book.getIsbn()).isEqualTo(ISBN);
  }

  @ParameterizedTest
  @ValueSource(strings = {"9770321247149", "0000000000000"})
  void changeIsbn_WhenPrefixIsInvalid_ShouldThrowAndKeepPreviousIsbn(String isbn) {
    Book book = this.validBook().build();

    this.assertIsRejected(() -> book.changeIsbn(isbn));

    assertThat(book.getIsbn()).isEqualTo(ISBN);
  }

  @ParameterizedTest
  @ValueSource(strings = {"9780321247149", "9791090636072", "0201633613", "0804429570"})
  void changeIsbn_WhenCheckDigitIsWrong_ShouldThrowAndKeepPreviousIsbn(String isbn) {
    Book book = this.validBook().build();

    this.assertIsRejected(() -> book.changeIsbn(isbn));

    assertThat(book.getIsbn()).isEqualTo(ISBN);
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 256})
  void changeTitle_WhenLengthIsInvalid_ShouldThrowAndKeepPreviousTitle(int length) {
    Book book = this.validBook().build();
    String title = "a".repeat(length);

    this.assertIsRejected(() -> book.changeTitle(title));

    assertThat(book.getTitle()).isEqualTo(TITLE);
  }

  @ParameterizedTest
  @ValueSource(strings = {"   ", "\u00A0", " \u00A0 "})
  void changeTitle_WhenTitleHasOnlySpaces_ShouldThrowAndKeepPreviousTitle(String title) {
    Book book = this.validBook().build();

    this.assertIsRejected(() -> book.changeTitle(title));

    assertThat(book.getTitle()).isEqualTo(TITLE);
  }

  @ParameterizedTest
  @NullSource
  @ValueSource(strings = {"-0.01", "10.555", "100000000", "1E+8"})
  void changePrice_WhenPriceIsInvalid_ShouldThrowAndKeepPreviousPrice(BigDecimal price) {
    Book book = this.validBook().build();

    this.assertIsRejected(() -> book.changePrice(price));

    assertThat(book.getPrice()).isEqualTo(PRICE);
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 19, 5001})
  void changeDescription_WhenLengthIsInvalid_ShouldThrowAndKeepPreviousDescription(int length) {
    Book book = this.validBook().build();
    String description = "b".repeat(length);

    this.assertIsRejected(() -> book.changeDescription(description));

    assertThat(book.getDescription()).isEqualTo(DESCRIPTION);
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 256})
  void changePublisher_WhenLengthIsInvalid_ShouldThrowAndKeepPreviousPublisher(int length) {
    Book book = this.validBook().build();
    String publisher = "c".repeat(length);

    this.assertIsRejected(() -> book.changePublisher(publisher));

    assertThat(book.getPublisher()).isEqualTo(PUBLISHER);
  }

  @Test
  void changeGenre_WhenGenreIsNull_ShouldThrowAndKeepPreviousGenre() {
    Book book = this.validBook().build();

    this.assertIsRejected(() -> book.changeGenre(null));

    assertThat(book.getGenre()).isEqualTo(genre);
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 501})
  void changeImageUrl_WhenLengthIsInvalid_ShouldThrowAndKeepPreviousImageUrl(int length) {
    Book book = this.validBook().build();
    String imageUrl = "d".repeat(length);

    this.assertIsRejected(() -> book.changeImageUrl(imageUrl));

    assertThat(book.getImageUrl()).isEqualTo(IMAGE_URL);
  }

  @Test
  void replaceAuthors_WhenAuthorsAreValid_ShouldKeepTheGivenOrder() {
    Book book = this.validBook().build();

    book.replaceAuthors(List.of(author2, author1));

    assertThat(book.getAuthors()).containsExactly(author2, author1);
  }

  @Test
  void replaceAuthors_WhenAuthorsAreInvalid_ShouldThrowAndKeepPreviousAuthors() {
    Book book = this.validBook().build();

    this.assertIsRejected(() -> book.replaceAuthors(null));
    this.assertIsRejected(() -> book.replaceAuthors(List.of()));
    this.assertIsRejected(() -> book.replaceAuthors(Arrays.asList(author2, null)));
    this.assertIsRejected(() -> book.replaceAuthors(List.of(author2, author2)));

    assertThat(book.getAuthors()).containsExactly(author1);
  }

  @Test
  void getAuthors_ShouldNotAllowModifyingTheBook() {
    List<Author> originalList = new ArrayList<>(List.of(author1));
    Book book = this.validBook().authors(originalList).build();
    List<Author> authors = book.getAuthors();

    originalList.add(author2);

    assertThatThrownBy(authors::clear).isInstanceOf(UnsupportedOperationException.class);
    assertThat(book.getAuthors()).containsExactly(author1);
  }

  @Test
  void markAsDeleted_WhenBookIsActive_ShouldMarkAsDeleted() {
    Book book = this.validBook().build();

    book.markAsDeleted();

    assertThat(book.isDeleted()).isTrue();
  }

  @Test
  void restore_WhenBookIsDeleted_ShouldMarkAsNotDeleted() {
    Book book = this.validBook().build();
    book.markAsDeleted();

    book.restore();

    assertThat(book.isDeleted()).isFalse();
  }

  private Book.BookBuilder validBook() {
    return Book.builder()
        .isbn(ISBN)
        .title(TITLE)
        .authors(List.of(author1))
        .price(PRICE)
        .description(DESCRIPTION)
        .publisher(PUBLISHER)
        .genre(genre)
        .imageUrl(IMAGE_URL);
  }

  private void assertBuildIsRejected(Book.BookBuilder builder) {
    this.assertIsRejected(builder::build);
  }

  private void assertIsRejected(ThrowingCallable action) {
    assertThatThrownBy(action).isInstanceOf(IllegalArgumentException.class).message().isNotBlank();
  }
}
