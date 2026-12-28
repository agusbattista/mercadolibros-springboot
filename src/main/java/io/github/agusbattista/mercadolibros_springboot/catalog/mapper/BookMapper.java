package io.github.agusbattista.mercadolibros_springboot.catalog.mapper;

import io.github.agusbattista.mercadolibros_springboot.catalog.dto.BookResponseDTO;
import io.github.agusbattista.mercadolibros_springboot.catalog.model.Book;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;

@Mapper(
    componentModel = "spring",
    injectionStrategy = InjectionStrategy.CONSTRUCTOR,
    uses = {GenreMapper.class, AuthorMapper.class})
public interface BookMapper {

  BookResponseDTO toResponse(Book book);
}
