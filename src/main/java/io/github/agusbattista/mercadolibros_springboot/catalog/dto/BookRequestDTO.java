package io.github.agusbattista.mercadolibros_springboot.catalog.dto;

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
import org.hibernate.validator.constraints.ISBN;
import org.hibernate.validator.constraints.URL;
import org.hibernate.validator.constraints.UniqueElements;

public record BookRequestDTO(
    @NotNull(message = "El ISBN es obligatorio")
        @ISBN(type = ISBN.Type.ANY, message = "El formato del ISBN no es válido")
        String isbn,
    @NotBlank(message = "El título es obligatorio")
        @Size(max = 255, message = "El título no puede exceder los 255 caracteres")
        String title,
    @NotEmpty(message = "El libro debe tener al menos un autor")
        @UniqueElements(message = "No se puede repetir un autor en el mismo libro")
        List<@NotNull(message = "El UUID del autor no puede ser nulo") UUID> authorIds,
    @NotNull(message = "El precio es obligatorio")
        @PositiveOrZero(message = "El precio debe ser mayor o igual a cero")
        @Digits(
            integer = 8,
            fraction = 2,
            message = "El precio debe tener formato monetario correcto. Ejemplo: 100.00")
        BigDecimal price,
    @NotBlank(message = "La descripción es obligatoria")
        @Size(
            min = 20,
            max = 5000,
            message = "La descripción debe tener entre 20 y 5000 caracteres")
        String description,
    @NotBlank(message = "La editorial es obligatoria")
        @Size(max = 255, message = "La editorial no puede superar los 255 caracteres")
        String publisher,
    @NotNull(message = "El género es obligatorio")
        @Positive(message = "El ID del género debe ser mayor a cero")
        Long genreId,
    @NotBlank(message = "La URL de la imagen es obligatoria")
        @URL(message = "La URL de la imagen debe ser válida")
        @Size(max = 500, message = "La URL de la imagen no puede superar los 500 caracteres")
        String imageUrl) {}
