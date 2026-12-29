package io.github.agusbattista.mercadolibros_springboot.catalog.model;

import io.github.agusbattista.mercadolibros_springboot.catalog.utils.StringFormatter;
import java.util.regex.Pattern;

/*
 * ISBN-10 o ISBN-13. Se normaliza y se valida al crearlo, así que toda instancia es correcta.
 * Dos ISBN son iguales si tienen el mismo valor, aunque se hayan escrito con distintos separadores.
 */
public record Isbn(String value) {

  // ISBN-13 (empieza con 978 o 979), o ISBN-10 (cuyo último dígito puede ser X)
  private static final Pattern FORMAT = Pattern.compile("97[89]\\d{10}|\\d{9}[\\dX]");

  public Isbn {
    value = StringFormatter.normalizeIsbn(value);
    if (value.isBlank()) {
      throw new IllegalArgumentException("El ISBN es obligatorio");
    }
    if (!isValid(value)) {
      throw new IllegalArgumentException("El formato del ISBN no es válido");
    }
  }

  // Permite saber si un texto es un ISBN correcto sin lanzar una excepción
  public static boolean isValid(String text) {
    String isbn = StringFormatter.normalizeIsbn(text);
    return FORMAT.matcher(isbn).matches() && hasValidCheckDigit(isbn);
  }

  /*
   * El último dígito del ISBN permite detectar errores de tipeo. Cada dígito se multiplica por su
   * peso y la suma debe ser múltiplo de 10 en ISBN-13 o de 11 en ISBN-10.
   */
  private static boolean hasValidCheckDigit(String isbn) {
    return isbn.length() == 13 ? hasValidIsbn13CheckDigit(isbn) : hasValidIsbn10CheckDigit(isbn);
  }

  // Pesos 1, 3, 1, 3...
  private static boolean hasValidIsbn13CheckDigit(String isbn) {
    int sum = 0;
    for (int i = 0; i < isbn.length(); i++) {
      int digit = isbn.charAt(i) - '0';
      int weight = i % 2 == 0 ? 1 : 3;
      sum += digit * weight;
    }
    return sum % 10 == 0;
  }

  // Pesos 10, 9, 8... 1. La X vale 10
  private static boolean hasValidIsbn10CheckDigit(String isbn) {
    int sum = 0;
    for (int i = 0; i < isbn.length(); i++) {
      int digit = isbn.charAt(i) == 'X' ? 10 : isbn.charAt(i) - '0';
      int weight = 10 - i;
      sum += digit * weight;
    }
    return sum % 11 == 0;
  }

  @Override
  public String toString() {
    return value;
  }
}
