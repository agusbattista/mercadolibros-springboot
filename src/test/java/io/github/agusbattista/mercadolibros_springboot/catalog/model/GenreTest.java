package io.github.agusbattista.mercadolibros_springboot.catalog.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.util.ReflectionTestUtils;

class GenreTest {

  @Test
  void constructor_WhenNameRequiresFormatting_ShouldFormatNameAndGenerateCode() {
    Genre genre = new Genre("  cienCIa   FICCIÓN ");

    assertThat(genre.getName()).isEqualTo("Ciencia Ficción");
    assertThat(genre.getCode()).isEqualTo("CIENCIA_FICCION");
  }

  @Test
  void constructor_WhenNameHasMaxLength_ShouldCreateGenre() {
    Genre genre = new Genre("a".repeat(100));

    assertThat(genre.getName()).hasSize(100);
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   ", "123", "!?", "日本", "Фантастика", "Фантастика 2"})
  void constructor_WhenNameIsInvalid_ShouldThrowIllegalArgumentException(String name) {
    assertThatThrownBy(() -> new Genre(name))
        .isInstanceOf(IllegalArgumentException.class)
        .message()
        .isNotBlank();
  }

  @Test
  void constructor_WhenNameIsTooLong_ShouldThrowIllegalArgumentException() {
    String name = "a".repeat(101);

    assertThatThrownBy(() -> new Genre(name))
        .isInstanceOf(IllegalArgumentException.class)
        .message()
        .isNotBlank();
  }

  @Test
  void constructor_WhenCodeHasMaxLength_ShouldCreateGenre() {
    Genre genre = new Genre("a".repeat(98) + "ß");

    assertThat(genre.getName()).hasSize(99);
    assertThat(genre.getCode()).hasSize(100);
  }

  @Test
  void constructor_WhenOnlyCodeIsTooLong_ShouldThrowIllegalArgumentException() {
    String name = "a".repeat(99) + "ß";

    assertThatThrownBy(() -> new Genre(name))
        .isInstanceOf(IllegalArgumentException.class)
        .message()
        .isNotBlank();
  }

  @ParameterizedTest
  @ValueSource(strings = {"Fantasía", "  cienCIa   FICCIÓN ", "GROẞSTADT"})
  void codeFor_WhenNameIsValid_ShouldReturnSameCodeAsGenre(String name) {
    assertThat(Genre.codeFor(name)).isEqualTo(new Genre(name).getCode());
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   ", "日本"})
  void codeFor_WhenNameHasNoLatinLettersOrDigits_ShouldReturnEmptyString(String name) {
    assertThat(Genre.codeFor(name)).isEmpty();
  }

  @Test
  void rename_WhenNameIsValid_ShouldUpdateNameAndCode() {
    Genre genre = new Genre("Fantasía");

    genre.rename("  novela   histórica ");

    assertThat(genre.getName()).isEqualTo("Novela Histórica");
    assertThat(genre.getCode()).isEqualTo("NOVELA_HISTORICA");
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   ", "123", "!?", "日本", "Фантастика", "Фантастика 2"})
  void rename_WhenNameIsInvalid_ShouldThrowAndKeepPreviousState(String name) {
    Genre genre = new Genre("Fantasía");

    assertThatThrownBy(() -> genre.rename(name))
        .isInstanceOf(IllegalArgumentException.class)
        .message()
        .isNotBlank();

    assertThat(genre.getName()).isEqualTo("Fantasía");
    assertThat(genre.getCode()).isEqualTo("FANTASIA");
  }

  @Test
  void rename_WhenNameHasMaxLength_ShouldUpdateName() {
    Genre genre = new Genre("Fantasía");

    genre.rename("a".repeat(100));

    assertThat(genre.getName()).hasSize(100);
  }

  @Test
  void rename_WhenNameIsTooLong_ShouldThrowAndKeepPreviousState() {
    Genre genre = new Genre("Fantasía");
    String name = "a".repeat(101);

    assertThatThrownBy(() -> genre.rename(name))
        .isInstanceOf(IllegalArgumentException.class)
        .message()
        .isNotBlank();

    assertThat(genre.getName()).isEqualTo("Fantasía");
    assertThat(genre.getCode()).isEqualTo("FANTASIA");
  }

  @Test
  void rename_WhenOnlyCodeIsTooLong_ShouldThrowAndKeepPreviousState() {
    Genre genre = new Genre("Fantasía");
    String name = "a".repeat(99) + "ß";

    assertThatThrownBy(() -> genre.rename(name))
        .isInstanceOf(IllegalArgumentException.class)
        .message()
        .isNotBlank();

    assertThat(genre.getName()).isEqualTo("Fantasía");
    assertThat(genre.getCode()).isEqualTo("FANTASIA");
  }

  @Test
  void restore_WhenGenreIsDeleted_ShouldMarkAsNotDeleted() {
    Genre genre = new Genre("Fantasía");
    ReflectionTestUtils.setField(genre, "deleted", true);

    genre.restore();

    assertThat(genre.isDeleted()).isFalse();
  }
}
