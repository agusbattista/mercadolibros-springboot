package io.github.agusbattista.mercadolibros_springboot.catalog.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.util.ReflectionTestUtils;

class AuthorTest {

  private static final String FULL_NAME = "Julio Cortázar";
  private static final String BIOGRAPHY = "Escritor argentino, autor de Rayuela.";

  @Test
  void constructor_WhenDataHasExtraSpaces_ShouldRemoveThem() {
    Author author = new Author("  Julio   Cortázar ", "  " + BIOGRAPHY + " \n");

    assertThat(author.getFullName()).isEqualTo(FULL_NAME);
    assertThat(author.getBiography()).isEqualTo(BIOGRAPHY);
    assertThat(author.isDeleted()).isFalse();
  }

  @ParameterizedTest
  @ValueSource(strings = {"J.R.R. Tolkien", "Antoine de Saint-Exupéry", "Cormac McCarthy", "村上春樹"})
  void constructor_WhenNameIsValid_ShouldKeepItAsWritten(String fullName) {
    Author author = new Author(fullName, BIOGRAPHY);

    assertThat(author.getFullName()).isEqualTo(fullName);
  }

  @Test
  void constructor_WhenBiographyHasLineBreaks_ShouldKeepThem() {
    String biography = "Escritor argentino.\n\nAutor de Rayuela.";

    Author author = new Author(FULL_NAME, biography);

    assertThat(author.getBiography()).isEqualTo(biography);
  }

  @Test
  void constructor_WhenDataHasMaxLength_ShouldCreateAuthor() {
    Author author = new Author("a".repeat(255), "b".repeat(5000));

    assertThat(author.getFullName()).hasSize(255);
    assertThat(author.getBiography()).hasSize(5000);
  }

  @Test
  void constructor_WhenBiographyHasMinLength_ShouldCreateAuthor() {
    Author author = new Author(FULL_NAME, "b".repeat(20));

    assertThat(author.getBiography()).hasSize(20);
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   ", "123", "!?"})
  void constructor_WhenNameIsInvalid_ShouldThrowIllegalArgumentException(String fullName) {
    assertThatThrownBy(() -> new Author(fullName, BIOGRAPHY))
        .isInstanceOf(IllegalArgumentException.class)
        .message()
        .isNotBlank();
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   ", "Muy corta", "        Muy corta        "})
  void constructor_WhenBiographyIsInvalid_ShouldThrowIllegalArgumentException(String biography) {
    assertThatThrownBy(() -> new Author(FULL_NAME, biography))
        .isInstanceOf(IllegalArgumentException.class)
        .message()
        .isNotBlank();
  }

  @Test
  void rename_WhenNameIsValid_ShouldUpdateOnlyName() {
    Author author = new Author(FULL_NAME, BIOGRAPHY);

    author.rename("  Antoine de   Saint-Exupéry ");

    assertThat(author.getFullName()).isEqualTo("Antoine de Saint-Exupéry");
    assertThat(author.getBiography()).isEqualTo(BIOGRAPHY);
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   ", "123", "!?"})
  void rename_WhenNameIsInvalid_ShouldThrowAndKeepPreviousName(String fullName) {
    Author author = new Author(FULL_NAME, BIOGRAPHY);

    assertThatThrownBy(() -> author.rename(fullName))
        .isInstanceOf(IllegalArgumentException.class)
        .message()
        .isNotBlank();

    assertThat(author.getFullName()).isEqualTo(FULL_NAME);
  }

  @Test
  void rename_WhenNameIsTooLong_ShouldThrowAndKeepPreviousName() {
    Author author = new Author(FULL_NAME, BIOGRAPHY);
    String fullName = "a".repeat(256);

    assertThatThrownBy(() -> author.rename(fullName))
        .isInstanceOf(IllegalArgumentException.class)
        .message()
        .isNotBlank();

    assertThat(author.getFullName()).isEqualTo(FULL_NAME);
  }

  @Test
  void changeBiography_WhenBiographyIsValid_ShouldUpdateOnlyBiography() {
    Author author = new Author(FULL_NAME, BIOGRAPHY);

    author.changeBiography("  Escritor, traductor y docente argentino. ");

    assertThat(author.getBiography()).isEqualTo("Escritor, traductor y docente argentino.");
    assertThat(author.getFullName()).isEqualTo(FULL_NAME);
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 19, 5001})
  void changeBiography_WhenLengthIsInvalid_ShouldThrowAndKeepPreviousBiography(int length) {
    Author author = new Author(FULL_NAME, BIOGRAPHY);
    String biography = "b".repeat(length);

    assertThatThrownBy(() -> author.changeBiography(biography))
        .isInstanceOf(IllegalArgumentException.class)
        .message()
        .isNotBlank();

    assertThat(author.getBiography()).isEqualTo(BIOGRAPHY);
  }

  @Test
  void restore_WhenAuthorIsDeleted_ShouldMarkAsNotDeleted() {
    Author author = new Author(FULL_NAME, BIOGRAPHY);
    ReflectionTestUtils.setField(author, "deleted", true);

    author.restore();

    assertThat(author.isDeleted()).isFalse();
  }
}
