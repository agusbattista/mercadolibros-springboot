package io.github.agusbattista.mercadolibros_springboot.catalog.mapper;

import io.github.agusbattista.mercadolibros_springboot.catalog.dto.AuthorResponseDTO;
import io.github.agusbattista.mercadolibros_springboot.catalog.dto.AuthorSummaryDTO;
import io.github.agusbattista.mercadolibros_springboot.catalog.model.Author;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AuthorMapper {

  AuthorResponseDTO toResponse(Author author);

  AuthorSummaryDTO toSummary(Author author);
}
