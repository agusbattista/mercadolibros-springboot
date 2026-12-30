package io.github.agusbattista.mercadolibros_springboot.catalog.utils;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.stream.Collectors;

public class StringFormatter {

  private StringFormatter() {}

  public static String formatName(String text) {
    String normalizedText = normalizeSpaces(text);
    if (normalizedText.isEmpty()) return "";
    return Arrays.stream(normalizedText.toLowerCase().split(" "))
        .map(word -> word.substring(0, 1).toUpperCase() + word.substring(1))
        .collect(Collectors.joining(" "));
  }

  // \s no incluye los espacios Unicode, como el espacio duro (U+00A0). De eso se ocupa \p{Z}
  public static String normalizeSpaces(String text) {
    if (text == null || text.isBlank()) return "";
    return text.replaceAll("[\\s\\p{Z}]+", " ").strip();
  }

  public static String normalizeIsbn(String isbn) {
    if (isbn == null || isbn.isBlank()) return "";
    return isbn.replaceAll("[\\s\\p{Z}\\p{Pd}]+", "").toUpperCase();
  }

  public static String generateCode(String text) {
    if (text == null || text.isBlank()) return "";
    String uppercaseAndTrimmed = text.trim().toUpperCase();
    String normalized = Normalizer.normalize(uppercaseAndTrimmed, Normalizer.Form.NFD);
    String withoutAccents = normalized.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
    String snakeCase = withoutAccents.replaceAll("[^A-Z0-9]+", "_");
    return snakeCase.replaceAll("(^_+)|(_+$)", "");
  }
}
