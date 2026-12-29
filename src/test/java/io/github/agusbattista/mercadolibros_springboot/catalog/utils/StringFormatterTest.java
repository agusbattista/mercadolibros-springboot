package io.github.agusbattista.mercadolibros_springboot.catalog.utils;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class StringFormatterTest {

  @Test
  void formatName_WhenStringIsNull_ShouldReturnEmptyString() {
    assertThat(StringFormatter.formatName(null)).isEmpty();
  }

  @Test
  void formatName_WhenStringIsEmpty_ShouldReturnEmptyString() {
    assertThat(StringFormatter.formatName("")).isEmpty();
  }

  @Test
  void formatName_WhenStringHasOnlySpaces_ShouldReturnEmptyString() {
    assertThat(StringFormatter.formatName("   ")).isEmpty();
  }

  @Test
  void formatName_WhenStringIsSingleWordWithSpaces_ShouldReturnFormattedWord() {
    assertThat(StringFormatter.formatName("  fantasía  ")).isEqualTo("Fantasía");
  }

  @Test
  void formatName_WhenStringIsAlreadyFormatted_ShouldReturnSameString() {
    assertThat(StringFormatter.formatName("Ciencia Ficción")).isEqualTo("Ciencia Ficción");
  }

  @Test
  void formatName_WhenStringHasTabs_ShouldReturnFormattedString() {
    assertThat(StringFormatter.formatName("\t ciencia \t ficción \t")).isEqualTo("Ciencia Ficción");
  }

  @Test
  void formatName_WhenStringHasMixedCase_ShouldReturnFormattedString() {
    assertThat(StringFormatter.formatName("  cienCIa       FICCIÓN  "))
        .isEqualTo("Ciencia Ficción");
  }

  @ParameterizedTest
  @ValueSource(strings = {"\u00A0", " \u00A0\u202F "})
  void formatName_WhenStringHasOnlyUnicodeSpaces_ShouldReturnEmptyString(String text) {
    assertThat(StringFormatter.formatName(text)).isEmpty();
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "ciencia\u00A0ficción", // espacio duro
        "ciencia\u202Fficción", // espacio duro angosto
        "ciencia \u00A0 ficción",
        "\u00A0ciencia ficción\u00A0"
      })
  void formatName_WhenStringHasUnicodeSpaces_ShouldReturnFormattedString(String text) {
    assertThat(StringFormatter.formatName(text)).isEqualTo("Ciencia Ficción");
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   ", "\t \n", "\u00A0", " \u00A0\u202F "})
  void normalizeSpaces_WhenStringHasNoText_ShouldReturnEmptyString(String text) {
    assertThat(StringFormatter.normalizeSpaces(text)).isEmpty();
  }

  @Test
  void normalizeSpaces_WhenStringHasExtraSpaces_ShouldRemoveThem() {
    assertThat(StringFormatter.normalizeSpaces(" \t Gabriel   García \t Márquez  "))
        .isEqualTo("Gabriel García Márquez");
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "Julio\u00A0Cortázar", // espacio duro
        "Julio\u202FCortázar", // espacio duro angosto
        "Julio \u00A0 Cortázar",
        "\u00A0Julio Cortázar\u00A0"
      })
  void normalizeSpaces_WhenStringHasUnicodeSpaces_ShouldReplaceThem(String text) {
    assertThat(StringFormatter.normalizeSpaces(text)).isEqualTo("Julio Cortázar");
  }

  @ParameterizedTest
  @ValueSource(
      strings = {"J.R.R. Tolkien", "Antoine de Saint-Exupéry", "Cormac McCarthy", "bell hooks"})
  void normalizeSpaces_WhenStringHasNoExtraSpaces_ShouldReturnSameString(String text) {
    assertThat(StringFormatter.normalizeSpaces(text)).isEqualTo(text);
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   ", "\t \n", " - ", "\u00A0", "\u2013"})
  void normalizeIsbn_WhenIsbnHasNoCharacters_ShouldReturnEmptyString(String isbn) {
    assertThat(StringFormatter.normalizeIsbn(isbn)).isEmpty();
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "9788466357562",
        "978-84-663-5756-2",
        "978 84 663 5756 2",
        " 978-8466357562\t",
        "978 - 8466357562",
        "978\u00A08466357562", // espacio duro
        "978\u202F8466357562", // espacio duro angosto
        "978\u20118466357562", // guion de no separación
        "978\u20138466357562", // guion medio (–)
        "978\u20148466357562", // guion largo (—)
        "978\u00A0\u2013\u00A08466357562" // guion medio entre espacios duros
      })
  void normalizeIsbn_WhenIsbnHasSeparators_ShouldRemoveThem(String isbn) {
    assertThat(StringFormatter.normalizeIsbn(isbn)).isEqualTo("9788466357562");
  }

  @ParameterizedTest
  @ValueSource(strings = {"080442957X", "0-8044-2957-X", "0-8044-2957-x"})
  void normalizeIsbn_WhenIsbnEndsWithX_ShouldReturnItInUppercase(String isbn) {
    assertThat(StringFormatter.normalizeIsbn(isbn)).isEqualTo("080442957X");
  }

  @Test
  void normalizeIsbn_WhenIsbnHasOtherCharacters_ShouldKeepThem() {
    assertThat(StringFormatter.normalizeIsbn("abc9788466357562")).isEqualTo("ABC9788466357562");
  }

  @Test
  void generateCode_WhenStringIsNull_ShouldReturnEmptyString() {
    assertThat(StringFormatter.generateCode(null)).isEmpty();
  }

  @Test
  void generateCode_WhenStringIsEmpty_ShouldReturnEmptyString() {
    assertThat(StringFormatter.generateCode("")).isEmpty();
  }

  @Test
  void generateCode_WhenStringHasOnlySpaces_ShouldReturnEmptyString() {
    assertThat(StringFormatter.generateCode("   ")).isEmpty();
  }

  @Test
  void generateCode_WhenStringIsSingleWordWithSpaces_ShouldReturnFormattedCode() {
    assertThat(StringFormatter.generateCode("  fantasía  ")).isEqualTo("FANTASIA");
  }

  @Test
  void generateCode_WhenStringIsAlreadyFormatted_ShouldReturnSameString() {
    assertThat(StringFormatter.generateCode("CIENCIA_FICCION")).isEqualTo("CIENCIA_FICCION");
  }

  @Test
  void generateCode_WhenStringHasTabs_ShouldReturnFormattedCode() {
    assertThat(StringFormatter.generateCode("\t ciencia \t ficción \t"))
        .isEqualTo("CIENCIA_FICCION");
  }

  @Test
  void generateCode_WhenStringHasMixedCase_ShouldReturnFormattedCode() {
    assertThat(StringFormatter.generateCode("  cienCIa       FICCIÓN  "))
        .isEqualTo("CIENCIA_FICCION");
  }

  @Test
  void generateCode_WhenStringHasSpecialCharacters_ShouldReplaceWithUnderscores() {
    assertThat(StringFormatter.generateCode("Auto-ayuda & Motivación!"))
        .isEqualTo("AUTO_AYUDA_MOTIVACION");
  }
}
