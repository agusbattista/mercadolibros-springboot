package io.github.agusbattista.mercadolibros_springboot.catalog.mapper;

import io.github.agusbattista.mercadolibros_springboot.catalog.dto.GenreResponseDTO;
import io.github.agusbattista.mercadolibros_springboot.catalog.model.Genre;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface GenreMapper {
  GenreResponseDTO toResponse(Genre genre);
}
