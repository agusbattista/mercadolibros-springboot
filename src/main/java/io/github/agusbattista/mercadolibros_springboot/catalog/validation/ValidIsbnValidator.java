package io.github.agusbattista.mercadolibros_springboot.catalog.validation;

import io.github.agusbattista.mercadolibros_springboot.catalog.model.Isbn;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ValidIsbnValidator implements ConstraintValidator<ValidIsbn, String> {

  @Override
  public boolean isValid(String value, ConstraintValidatorContext context) {
    if (value == null) return true;
    return Isbn.isValid(value);
  }
}
