package io.github.agusbattista.mercadolibros_springboot.catalog.validation;

import io.github.agusbattista.mercadolibros_springboot.catalog.model.Genre;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ValidGenreNameValidator implements ConstraintValidator<ValidGenreName, String> {

  @Override
  public boolean isValid(String value, ConstraintValidatorContext context) {
    if (value == null || value.isBlank()) return true;
    return Genre.hasLatinLetter(value);
  }
}
