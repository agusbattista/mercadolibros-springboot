package io.github.agusbattista.mercadolibros_springboot.catalog.dto;

import io.github.agusbattista.mercadolibros_springboot.catalog.model.Book;
import io.github.agusbattista.mercadolibros_springboot.catalog.utils.StringFormatter;
import io.github.agusbattista.mercadolibros_springboot.catalog.validation.ValidIsbn;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.hibernate.validator.constraints.URL;
import org.hibernate.validator.constraints.UniqueElements;

public record BookRequestDTO(
    @NotNull(message = "El ISBN es obligatorio") @ValidIsbn String isbn,
    @NotBlank(message = "El título es obligatorio")
        @Size(
            max = Book.MAX_TITLE_LENGTH,
            message = "El título no puede superar los {max} caracteres")
        String title,
    @NotEmpty(message = "El libro debe tener al menos un autor")
        @UniqueElements(message = "No se puede repetir un autor en el mismo libro")
        List<@NotNull(message = "El UUID del autor no puede ser nulo") UUID> authorIds,
    @NotNull(message = "El precio es obligatorio")
        @PositiveOrZero(message = "El precio debe ser mayor o igual a cero")
        @Digits(
            integer = Book.MAX_PRICE_INTEGER_DIGITS,
            fraction = Book.MAX_PRICE_DECIMAL_DIGITS,
            message = "El precio debe tener formato monetario correcto. Ejemplo: 100.00")
        BigDecimal price,
    @NotBlank(message = "La descripción es obligatoria")
        @Size(
            min = Book.MIN_DESCRIPTION_LENGTH,
            max = Book.MAX_DESCRIPTION_LENGTH,
            message = "La descripción debe tener entre {min} y {max} caracteres")
        String description,
    @NotBlank(message = "La editorial es obligatoria")
        @Size(
            max = Book.MAX_PUBLISHER_LENGTH,
            message = "La editorial no puede superar los {max} caracteres")
        String publisher,
    @NotNull(message = "El género es obligatorio")
        @Positive(message = "El ID del género debe ser mayor a cero")
        Long genreId,
    @NotBlank(message = "La URL de la imagen es obligatoria")
        @URL(message = "La URL de la imagen debe ser válida")
        @Size(
            max = Book.MAX_IMAGE_URL_LENGTH,
            message = "La URL de la imagen no puede superar los {max} caracteres")
        String imageUrl) {

  /*
   * Se ejecuta antes de la validación, para validar los mismos textos que después guarda Book.
   * Los null se conservan para que los informen @NotNull y @NotBlank.
   */
  public BookRequestDTO {
    if (isbn != null) isbn = StringFormatter.normalizeIsbn(isbn);
    if (title != null) title = StringFormatter.normalizeSpaces(title);
    if (description != null) description = description.strip();
    if (publisher != null) publisher = StringFormatter.normalizeSpaces(publisher);
    if (imageUrl != null) imageUrl = imageUrl.strip();
  }
}
