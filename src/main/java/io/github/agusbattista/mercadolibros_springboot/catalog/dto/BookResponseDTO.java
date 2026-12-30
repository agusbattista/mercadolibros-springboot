package io.github.agusbattista.mercadolibros_springboot.catalog.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record BookResponseDTO(
    UUID uuid,
    String isbn,
    String title,
    List<AuthorSummaryDTO> authors,
    BigDecimal price,
    String description,
    String publisher,
    GenreResponseDTO genre,
    String imageUrl) {}
