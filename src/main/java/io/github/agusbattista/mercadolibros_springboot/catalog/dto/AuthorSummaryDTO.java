package io.github.agusbattista.mercadolibros_springboot.catalog.dto;

import java.util.UUID;

public record AuthorSummaryDTO(UUID uuid, String fullName) {}
