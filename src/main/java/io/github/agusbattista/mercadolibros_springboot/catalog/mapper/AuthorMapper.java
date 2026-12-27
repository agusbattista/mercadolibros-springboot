package io.github.agusbattista.mercadolibros_springboot.catalog.mapper;

import io.github.agusbattista.mercadolibros_springboot.catalog.dto.AuthorRequestDTO;
import io.github.agusbattista.mercadolibros_springboot.catalog.dto.AuthorResponseDTO;
import io.github.agusbattista.mercadolibros_springboot.catalog.dto.AuthorSummaryDTO;
import io.github.agusbattista.mercadolibros_springboot.catalog.model.Author;
import org.mapstruct.InheritConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface AuthorMapper {

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "uuid", ignore = true)
  @Mapping(target = "deleted", ignore = true)
  Author toEntity(AuthorRequestDTO request);

  AuthorResponseDTO toResponse(Author author);

  AuthorSummaryDTO toSummary(Author author);

  @InheritConfiguration
  void updateEntityFromRequest(AuthorRequestDTO request, @MappingTarget Author entity);
}
