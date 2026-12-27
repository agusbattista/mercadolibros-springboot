package io.github.agusbattista.mercadolibros_springboot.catalog.dto;

import io.github.agusbattista.mercadolibros_springboot.shared.validation.ContainsLetter;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AuthorRequestDTO(
    @NotBlank(message = "El nombre del autor es obligatorio")
        @ContainsLetter(message = "El nombre del autor debe contener al menos una letra")
        @Size(max = 255, message = "El nombre del autor no puede exceder los 255 caracteres")
        String fullName,
    @NotBlank(message = "Se requiere una breve biografía del autor")
        @Size(min = 20, max = 5000, message = "La biografía debe tener entre 20 y 5000 caracteres")
        String biography) {}
