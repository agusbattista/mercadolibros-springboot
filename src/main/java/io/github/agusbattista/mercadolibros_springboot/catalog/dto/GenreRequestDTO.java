package io.github.agusbattista.mercadolibros_springboot.catalog.dto;

import io.github.agusbattista.mercadolibros_springboot.catalog.model.Genre;
import io.github.agusbattista.mercadolibros_springboot.catalog.utils.StringFormatter;
import io.github.agusbattista.mercadolibros_springboot.catalog.validation.ValidGenreName;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GenreRequestDTO(
    @NotBlank(message = "El nombre del género es obligatorio")
        @ValidGenreName
        @Size(
            max = Genre.MAX_NAME_LENGTH,
            message = "El nombre del género no puede superar los {max} caracteres")
        String name) {

  /*
   * Se ejecuta antes de la validación, para validar el mismo nombre que después guarda Genre.
   * El null se conserva para que lo informe @NotBlank.
   */
  public GenreRequestDTO {
    if (name != null) name = StringFormatter.formatName(name);
  }
}
