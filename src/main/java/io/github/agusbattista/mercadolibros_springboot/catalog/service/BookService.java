package io.github.agusbattista.mercadolibros_springboot.catalog.service;

import io.github.agusbattista.mercadolibros_springboot.catalog.dto.BookRequestDTO;
import io.github.agusbattista.mercadolibros_springboot.catalog.dto.BookResponseDTO;
import io.github.agusbattista.mercadolibros_springboot.shared.pagination.PagedResponse;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;

public interface BookService {

  PagedResponse<BookResponseDTO> findAll(Pageable pageable);

  Optional<BookResponseDTO> findByUuid(UUID uuid);

  Optional<BookResponseDTO> findByIsbn(String isbn);

  PagedResponse<BookResponseDTO> findBooksByCriteria(
      String title, String authors, String genre, String publisher, Pageable pageable);

  BookResponseDTO create(BookRequestDTO book);

  void deleteByUuid(UUID uuid);

  BookResponseDTO update(UUID uuid, BookRequestDTO book);
}
