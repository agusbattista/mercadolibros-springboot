package io.github.agusbattista.mercadolibros_springboot.catalog.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class IsbnTest {

  @ParameterizedTest
  @ValueSource(strings = {"9780321247148", "9791090636071", "0201633612", "080442957X"})
  void create_WhenValueIsValid_ShouldKeepIt(String value) {
    assertThat(new Isbn(value).value()).isEqualTo(value);
  }

  @ParameterizedTest
  @ValueSource(strings = {"978-0-321-24714-8", "978 0321247148", " 9780321247148 "})
  void create_WhenValueHasSeparators_ShouldRemoveThem(String value) {
    assertThat(new Isbn(value).value()).isEqualTo("9780321247148");
  }

  @Test
  void create_WhenValueEndsWithLowercaseX_ShouldConvertItToUppercase() {
    assertThat(new Isbn("0-8044-2957-x").value()).isEqualTo("080442957X");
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
  void create_WhenFormatIsInvalid_ShouldThrowIllegalArgumentException(String value) {
    this.assertIsRejected(value);
  }

  @ParameterizedTest
  @ValueSource(strings = {"9770321247149", "0000000000000"})
  void create_WhenPrefixIsInvalid_ShouldThrowIllegalArgumentException(String value) {
    this.assertIsRejected(value);
  }

  @ParameterizedTest
  @ValueSource(strings = {"9780321247149", "9791090636072", "0201633613", "0804429570"})
  void create_WhenCheckDigitIsWrong_ShouldThrowIllegalArgumentException(String value) {
    this.assertIsRejected(value);
  }

  @ParameterizedTest
  @ValueSource(strings = {"9780321247148", "978-0-321-24714-8", "080442957X", "080442957x"})
  void isValid_WhenTextIsAnIsbn_ShouldReturnTrue(String text) {
    assertThat(Isbn.isValid(text)).isTrue();
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   ", "abc9780321247148", "9770321247149", "9780321247149"})
  void isValid_WhenTextIsNotAnIsbn_ShouldReturnFalse(String text) {
    assertThat(Isbn.isValid(text)).isFalse();
  }

  @Test
  void equals_WhenOnlySeparatorsDiffer_ShouldBeEqual() {
    assertThat(new Isbn("978-0-321-24714-8")).isEqualTo(new Isbn("9780321247148"));
  }

  @Test
  void toString_ShouldReturnOnlyTheValue() {
    assertThat(new Isbn("978-0-321-24714-8")).hasToString("9780321247148");
  }

  private void assertIsRejected(String value) {
    assertThatThrownBy(() -> new Isbn(value))
        .isInstanceOf(IllegalArgumentException.class)
        .message()
        .isNotBlank();
  }
}
