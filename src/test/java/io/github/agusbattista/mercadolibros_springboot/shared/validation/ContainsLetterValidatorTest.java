package io.github.agusbattista.mercadolibros_springboot.shared.validation;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ContainsLetterValidatorTest {

  private final ContainsLetterValidator validator = new ContainsLetterValidator();

  @Test
  void isValid_WhenStringIsNull_ShouldReturnTrue() {
    assertThat(validator.isValid(null, null)).isTrue();
  }

  @Test
  void isValid_WhenStringIsEmpty_ShouldReturnTrue() {
    assertThat(validator.isValid("", null)).isTrue();
  }

  @Test
  void isValid_WhenStringHasOnlySpaces_ShouldReturnTrue() {
    assertThat(validator.isValid("   ", null)).isTrue();
  }

  @Test
  void isValid_WhenStringHasOnlyDigits_ShouldReturnFalse() {
    assertThat(validator.isValid("  123  ", null)).isFalse();
  }

  @Test
  void isValid_WhenStringHasOnlySymbols_ShouldReturnFalse() {
    assertThat(validator.isValid("!!!", null)).isFalse();
  }

  @Test
  void isValid_WhenStringHasDigitsAndSymbols_ShouldReturnFalse() {
    assertThat(validator.isValid("1.984", null)).isFalse();
  }

  @Test
  void isValid_WhenStringHasLettersAndSymbols_ShouldReturnTrue() {
    assertThat(validator.isValid("J. R. R. Tolkien", null)).isTrue();
  }

  @Test
  void isValid_WhenStringHasLettersAndDigits_ShouldReturnTrue() {
    assertThat(validator.isValid("Bolaño 2666", null)).isTrue();
  }

  @Test
  void isValid_WhenOnlyLetterIsAccented_ShouldReturnTrue() {
    assertThat(validator.isValid("1 á 2", null)).isTrue();
  }

  @Test
  void isValid_WhenLetterIsAfterLineBreak_ShouldReturnTrue() {
    assertThat(validator.isValid("123\nabc", null)).isTrue();
  }
}
