package io.github.agusbattista.mercadolibros_springboot.catalog.service;

import io.github.agusbattista.mercadolibros_springboot.catalog.dto.AuthorRequestDTO;
import io.github.agusbattista.mercadolibros_springboot.catalog.dto.AuthorResponseDTO;
import io.github.agusbattista.mercadolibros_springboot.catalog.mapper.AuthorMapper;
import io.github.agusbattista.mercadolibros_springboot.catalog.model.Author;
import io.github.agusbattista.mercadolibros_springboot.catalog.repository.AuthorRepository;
import io.github.agusbattista.mercadolibros_springboot.catalog.repository.BookRepository;
import io.github.agusbattista.mercadolibros_springboot.catalog.utils.StringFormatter;
import io.github.agusbattista.mercadolibros_springboot.shared.exception.ResourceInUseException;
import io.github.agusbattista.mercadolibros_springboot.shared.exception.ResourceNotFoundException;
import io.github.agusbattista.mercadolibros_springboot.shared.pagination.PageableValidator;
import io.github.agusbattista.mercadolibros_springboot.shared.pagination.PagedResponse;
import io.github.agusbattista.mercadolibros_springboot.shared.pagination.SortTieBreaker;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class AuthorServiceImpl implements AuthorService {

  private static final List<String> ALLOWED_SORT_FIELDS = List.of("fullName");
  private final AuthorRepository authorRepository;
  private final BookRepository bookRepository;
  private final AuthorMapper authorMapper;

  @Override
  public PagedResponse<AuthorResponseDTO> findAll(Pageable pageable) {
    PageableValidator.validate(pageable, ALLOWED_SORT_FIELDS);
    Pageable pageableWithId = SortTieBreaker.addId(pageable);
    return this.toPagedResponse(authorRepository.findAll(pageableWithId), pageable);
  }

  @Override
  public Optional<AuthorResponseDTO> findByUuid(UUID uuid) {
    Objects.requireNonNull(uuid, "El UUID no puede ser nulo para realizar la búsqueda");
    return authorRepository.findByUuid(uuid).map(authorMapper::toResponse);
  }

  @Override
  public PagedResponse<AuthorResponseDTO> findByName(String name, Pageable pageable) {
    Objects.requireNonNull(name, "El nombre no puede ser nulo para realizar la búsqueda");
    if (name.isBlank()) {
      return this.findAll(pageable);
    }
    PageableValidator.validate(pageable, ALLOWED_SORT_FIELDS);
    String normalizedName = StringFormatter.normalizeSpaces(name);
    Pageable pageableWithId = SortTieBreaker.addId(pageable);
    return this.toPagedResponse(
        authorRepository.findByFullNameContainingIgnoreCase(normalizedName, pageableWithId),
        pageable);
  }

  @Transactional
  @Override
  public AuthorResponseDTO create(AuthorRequestDTO requestAuthor) {
    Objects.requireNonNull(requestAuthor, "El autor que quiere guardar no puede ser nulo");
    Author newAuthor = authorMapper.toEntity(requestAuthor);
    newAuthor.setFullName(StringFormatter.normalizeSpaces(newAuthor.getFullName()));
    return authorMapper.toResponse(authorRepository.save(newAuthor));
  }

  @Transactional
  @Override
  public AuthorResponseDTO update(UUID uuid, AuthorRequestDTO author) {
    Objects.requireNonNull(uuid, "El UUID no puede ser nulo para realizar la actualización");
    Objects.requireNonNull(author, "El autor no puede ser nulo para realizar la actualización");
    Author existingAuthor = this.getAuthorByUuidOrThrow(uuid, "No se puede actualizar");
    authorMapper.updateEntityFromRequest(author, existingAuthor);
    existingAuthor.setFullName(StringFormatter.normalizeSpaces(existingAuthor.getFullName()));
    return authorMapper.toResponse(authorRepository.save(existingAuthor));
  }

  @Transactional
  @Override
  public void deleteByUuid(UUID uuid) {
    Objects.requireNonNull(uuid, "El UUID no puede ser nulo para realizar la eliminación");
    Author author = this.getAuthorByUuidOrThrow(uuid, "No se puede eliminar");
    this.checkNoBooksAssociatedOrThrow(author);
    authorRepository.delete(author);
  }

  @Transactional
  @Override
  public AuthorResponseDTO restore(UUID uuid) {
    Objects.requireNonNull(uuid, "El UUID no puede ser nulo para realizar la restauración");
    Optional<Author> optionalAuthor = authorRepository.findByUuidIncludingDeleted(uuid.toString());
    if (optionalAuthor.isPresent()) {
      Author author = optionalAuthor.get();
      return processRestore(author);
    } else {
      throw new ResourceNotFoundException(
          "No se puede restaurar. " + this.buildUuidNotFoundMessage(uuid));
    }
  }

  private AuthorResponseDTO processRestore(Author author) {
    if (!author.isDeleted()) {
      return authorMapper.toResponse(author);
    }
    author.setDeleted(false);
    return authorMapper.toResponse(authorRepository.save(author));
  }

  private PagedResponse<AuthorResponseDTO> toPagedResponse(
      Page<Author> authorPage, Pageable pageable) {
    List<AuthorResponseDTO> content =
        authorPage.getContent().stream().map(authorMapper::toResponse).toList();
    return PagedResponse.from(new PageImpl<>(content, pageable, authorPage.getTotalElements()));
  }

  private Author getAuthorByUuidOrThrow(UUID uuid, String errorMessagePrefix) {
    String prefix =
        (errorMessagePrefix != null && !errorMessagePrefix.isBlank())
            ? errorMessagePrefix + ". "
            : "";
    return authorRepository
        .findByUuid(uuid)
        .orElseThrow(
            () -> new ResourceNotFoundException(prefix + this.buildUuidNotFoundMessage(uuid)));
  }

  private void checkNoBooksAssociatedOrThrow(Author author) {
    if (bookRepository.countByAuthorIdIncludingDeleted(author.getId()) > 0) {
      throw new ResourceInUseException(
          "No se puede eliminar el autor: "
              + author.getFullName()
              + " porque existen libros asociados a él en el catálogo actual o en el registro"
              + " histórico");
    }
  }

  private String buildUuidNotFoundMessage(UUID uuid) {
    return "Autor con UUID: " + uuid + " no encontrado";
  }
}
