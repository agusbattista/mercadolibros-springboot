package io.github.agusbattista.mercadolibros_springboot.catalog.dto;

import io.github.agusbattista.mercadolibros_springboot.catalog.model.Genre;
import io.github.agusbattista.mercadolibros_springboot.shared.validation.ContainsLetter;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GenreRequestDTO(
    @NotBlank(message = "El nombre del género es obligatorio")
        @ContainsLetter(message = "El nombre del género debe contener al menos una letra")
        @Size(
            max = Genre.MAX_NAME_LENGTH,
            message = "El nombre del género no puede superar los {max} caracteres")
        String name) {}
