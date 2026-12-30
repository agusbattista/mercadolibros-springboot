package io.github.agusbattista.mercadolibros_springboot.catalog.dto;

import java.util.UUID;

public record AuthorResponseDTO(UUID uuid, String fullName, String biography) {}
