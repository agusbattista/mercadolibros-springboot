package io.github.agusbattista.mercadolibros_springboot.catalog.mapper;

import io.github.agusbattista.mercadolibros_springboot.catalog.dto.BookResponseDTO;
import io.github.agusbattista.mercadolibros_springboot.catalog.model.Book;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
    componentModel = "spring",
    injectionStrategy = InjectionStrategy.CONSTRUCTOR,
    uses = {GenreMapper.class, AuthorMapper.class})
public interface BookMapper {

  @Mapping(target = "isbn", source = "isbn.value")
  BookResponseDTO toResponse(Book book);
}
