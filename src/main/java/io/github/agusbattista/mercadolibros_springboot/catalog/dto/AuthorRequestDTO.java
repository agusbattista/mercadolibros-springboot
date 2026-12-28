package io.github.agusbattista.mercadolibros_springboot.catalog.dto;

import io.github.agusbattista.mercadolibros_springboot.catalog.model.Author;
import io.github.agusbattista.mercadolibros_springboot.catalog.utils.StringFormatter;
import io.github.agusbattista.mercadolibros_springboot.shared.validation.ContainsLetter;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AuthorRequestDTO(
    @NotBlank(message = "El nombre del autor es obligatorio")
        @ContainsLetter(message = "El nombre del autor debe contener al menos una letra")
        @Size(
            max = Author.MAX_FULL_NAME_LENGTH,
            message = "El nombre del autor no puede superar los {max} caracteres")
        String fullName,
    @NotBlank(message = "Se requiere una breve biografía del autor")
        @Size(
            min = Author.MIN_BIOGRAPHY_LENGTH,
            max = Author.MAX_BIOGRAPHY_LENGTH,
            message = "La biografía debe tener entre {min} y {max} caracteres")
        String biography) {

  /*
   * Se ejecuta antes de la validación, para validar los mismos textos que después guarda Author.
   * Los null se conservan para que los informe @NotBlank.
   */
  public AuthorRequestDTO {
    if (fullName != null) fullName = StringFormatter.normalizeSpaces(fullName);
    if (biography != null) biography = biography.strip();
  }
}
