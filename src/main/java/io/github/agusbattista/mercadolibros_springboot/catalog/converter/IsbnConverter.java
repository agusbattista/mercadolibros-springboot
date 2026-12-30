package io.github.agusbattista.mercadolibros_springboot.catalog.converter;

import io.github.agusbattista.mercadolibros_springboot.catalog.model.Isbn;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

// Guarda el ISBN como texto. No se aplica a los parámetros de las consultas nativas
@Converter(autoApply = true)
public class IsbnConverter implements AttributeConverter<Isbn, String> {

  @Override
  public String convertToDatabaseColumn(Isbn isbn) {
    return isbn == null ? null : isbn.value();
  }

  @Override
  public Isbn convertToEntityAttribute(String value) {
    return value == null ? null : new Isbn(value);
  }
}
