package io.github.agusbattista.mercadolibros_springboot.catalog.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import io.github.agusbattista.mercadolibros_springboot.catalog.dto.GenreRequestDTO;
import io.github.agusbattista.mercadolibros_springboot.catalog.dto.GenreResponseDTO;
import io.github.agusbattista.mercadolibros_springboot.catalog.mapper.GenreMapper;
import io.github.agusbattista.mercadolibros_springboot.catalog.mapper.GenreMapperImpl;
import io.github.agusbattista.mercadolibros_springboot.catalog.model.Genre;
import io.github.agusbattista.mercadolibros_springboot.catalog.repository.BookRepository;
import io.github.agusbattista.mercadolibros_springboot.catalog.repository.GenreRepository;
import io.github.agusbattista.mercadolibros_springboot.shared.exception.DuplicateResourceException;
import io.github.agusbattista.mercadolibros_springboot.shared.exception.InvalidPageRequestException;
import io.github.agusbattista.mercadolibros_springboot.shared.exception.ResourceInUseException;
import io.github.agusbattista.mercadolibros_springboot.shared.exception.ResourceNotFoundException;
import io.github.agusbattista.mercadolibros_springboot.shared.pagination.PagedResponse;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class GenreServiceImplTest {

  @Mock private GenreRepository genreRepository;
  @Mock private BookRepository bookRepository;

  private final GenreMapper genreMapper = new GenreMapperImpl();

  private GenreService genreService;

  private Genre genre;
  private Genre genre2;

  @BeforeEach
  void setUp() {
    genreService = new GenreServiceImpl(genreRepository, bookRepository, genreMapper);

    genre = new Genre("Fantasía");
    ReflectionTestUtils.setField(genre, "id", 1L);

    genre2 = new Genre("Ciencia Ficción");
    ReflectionTestUtils.setField(genre2, "id", 2L);
  }

  @Test
  void findById_WhenIdIsNull_ShouldThrowNullPointerException() {
    assertThatThrownBy(() -> genreService.findById(null)).isInstanceOf(NullPointerException.class);
  }

  @Test
  void findByCode_WhenCodeIsNull_ShouldThrowNullPointerException() {
    assertThatThrownBy(() -> genreService.findByCode(null))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  void findByCode_WhenCodeExists_ShouldReturnGenre() {
    String code = "FANTASIA";
    when(genreRepository.findByCode(code)).thenReturn(Optional.of(genre));

    Optional<GenreResponseDTO> result = genreService.findByCode(code);

    assertThat(result).isPresent();
    assertThat(result.get().code()).isEqualTo(code);
    verify(genreRepository).findByCode(code);
  }

  @Test
  void findByCode_WhenCodeDoesNotExist_ShouldReturnEmptyOptional() {
    String code = "INEXISTENTE";
    when(genreRepository.findByCode(code)).thenReturn(Optional.empty());

    Optional<GenreResponseDTO> result = genreService.findByCode(code);

    assertThat(result).isNotPresent();
    verify(genreRepository).findByCode(code);
  }

  @Test
  void findByCode_WhenCodeRequiresFormatting_ShouldReturnGenre() {
    String code = "  fAntaSíA  ";
    when(genreRepository.findByCode("FANTASIA")).thenReturn(Optional.of(genre));

    Optional<GenreResponseDTO> result = genreService.findByCode(code);

    assertThat(result).isPresent();
    assertThat(result.get().code()).isEqualTo(genre.getCode());
    verify(genreRepository).findByCode("FANTASIA");
  }

  @Test
  void findByName_WhenNameIsNull_ShouldThrowNullPointerException() {
    assertThatThrownBy(() -> genreService.findByName(null))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  void findByName_WhenNameIsBlank_ShouldThrowIllegalArgumentException() {
    assertThatThrownBy(() -> genreService.findByName("   "))
        .isInstanceOf(IllegalArgumentException.class)
        .message()
        .isNotBlank();
    verify(genreRepository, never()).findByCode(any());
  }

  @Test
  void findByName_WhenNameExists_ShouldReturnGenre() {
    String name = "Fantasía";
    when(genreRepository.findByCode("FANTASIA")).thenReturn(Optional.of(genre));

    Optional<GenreResponseDTO> result = genreService.findByName(name);

    assertThat(result).isPresent();
    assertThat(result.get().name()).isEqualTo(name);
    verify(genreRepository).findByCode("FANTASIA");
  }

  @Test
  void findByName_WhenNameDoesNotExist_ShouldReturnEmptyOptional() {
    String name = "Inexistente";
    when(genreRepository.findByCode("INEXISTENTE")).thenReturn(Optional.empty());

    Optional<GenreResponseDTO> result = genreService.findByName(name);

    assertThat(result).isNotPresent();
    verify(genreRepository).findByCode("INEXISTENTE");
  }

  @Test
  void findByName_WhenNameRequiresFormatting_ShouldReturnGenre() {
    String name = "  ciencia  ficcion  ";
    when(genreRepository.findByCode("CIENCIA_FICCION")).thenReturn(Optional.of(genre2));

    Optional<GenreResponseDTO> result = genreService.findByName(name);

    assertThat(result).isPresent();
    assertThat(result.get().name()).isEqualTo(genre2.getName());
    verify(genreRepository).findByCode("CIENCIA_FICCION");
  }

  @Test
  void create_WhenGenreIsNull_ShouldThrowNullPointerException() {
    assertThatThrownBy(() -> genreService.create(null)).isInstanceOf(NullPointerException.class);
  }

  @Test
  void create_WhenGenreDoesNotExist_ShouldReturnSavedGenre() {
    GenreRequestDTO genreRequest = new GenreRequestDTO("aventura");
    Genre genre3 = new Genre("Aventura");
    ReflectionTestUtils.setField(genre3, "id", 3L);
    when(genreRepository.findByCodeIncludingDeleted("AVENTURA")).thenReturn(Optional.empty());
    when(genreRepository.save(any(Genre.class))).thenReturn(genre3);

    GenreResponseDTO result = genreService.create(genreRequest);

    assertThat(result).isNotNull();
    assertThat(result.id()).isEqualTo(3L);
    assertThat(result.name()).isEqualTo("Aventura");
    assertThat(result.code()).isEqualTo("AVENTURA");
    verify(genreRepository).findByCodeIncludingDeleted("AVENTURA");
    verify(genreRepository).save(any(Genre.class));
  }

  @Test
  void create_WhenDeletedGenreExists_ShouldReturnGenre() {
    ReflectionTestUtils.setField(genre, "deleted", true);
    GenreRequestDTO genreRequest = new GenreRequestDTO("Fantasía");
    when(genreRepository.findByCodeIncludingDeleted(genre.getCode()))
        .thenReturn(Optional.of(genre));
    when(genreRepository.save(genre)).thenReturn(genre);

    GenreResponseDTO result = genreService.create(genreRequest);

    assertThat(result).isNotNull();
    assertThat(result.id()).isEqualTo(genre.getId());
    assertThat(result.name()).isEqualTo(genre.getName());
    assertThat(result.code()).isEqualTo(genre.getCode());
    assertThat(genre.isDeleted()).isFalse();
    verify(genreRepository).findByCodeIncludingDeleted(genre.getCode());
    verify(genreRepository).save(genre);
  }

  @Test
  void create_WhenActiveGenreExists_ShouldThrowDuplicateResourceException() {
    GenreRequestDTO genreRequest = new GenreRequestDTO("Fantasía");
    when(genreRepository.findByCodeIncludingDeleted(genre.getCode()))
        .thenReturn(Optional.of(genre));

    assertThatThrownBy(() -> genreService.create(genreRequest))
        .isInstanceOf(DuplicateResourceException.class);

    verify(genreRepository).findByCodeIncludingDeleted(genre.getCode());
    verify(genreRepository, never()).save(genre);
  }

  @Test
  void deleteById_WhenIdIsNull_ShouldThrowNullPointerException() {
    assertThatThrownBy(() -> genreService.deleteById(null))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  void deleteById_WhenGenreExistsAndHasNoAssociatedBooks_ShouldDeleteGenre() {
    when(genreRepository.findById(genre.getId())).thenReturn(Optional.of(genre));
    when(bookRepository.countByGenreIdIncludingDeleted(genre.getId())).thenReturn(0L);

    genreService.deleteById(genre.getId());

    verify(genreRepository).findById(genre.getId());
    verify(bookRepository).countByGenreIdIncludingDeleted(genre.getId());
    verify(genreRepository).delete(genre);
  }

  @Test
  void deleteById_WhenGenreExistsAndHasAssociatedBooks_ShouldThrowResourceInUseException() {
    Long genreId = genre.getId();
    when(genreRepository.findById(genreId)).thenReturn(Optional.of(genre));
    when(bookRepository.countByGenreIdIncludingDeleted(genreId)).thenReturn(1L);

    assertThatThrownBy(() -> genreService.deleteById(genreId))
        .isInstanceOf(ResourceInUseException.class);

    verify(genreRepository).findById(genreId);
    verify(bookRepository).countByGenreIdIncludingDeleted(genreId);
    verify(genreRepository, never()).delete(genre);
  }

  @Test
  void deleteById_WhenGenreDoesNotExist_ShouldThrowResourceNotFoundException() {
    Long inexistentId = 999L;
    when(genreRepository.findById(inexistentId)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> genreService.deleteById(inexistentId))
        .isInstanceOf(ResourceNotFoundException.class);

    verify(genreRepository).findById(inexistentId);
    verify(genreRepository, never()).delete(any(Genre.class));
  }

  @Test
  void update_WhenIdIsNull_ShouldThrowNullPointerException() {
    GenreRequestDTO genreRequest = new GenreRequestDTO("Fantasía");
    assertThatThrownBy(() -> genreService.update(null, genreRequest))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  void update_WhenGenreIsNull_ShouldThrowNullPointerException() {
    Long id = genre.getId();
    assertThatThrownBy(() -> genreService.update(id, null))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  void update_WhenGenreExists_ShouldReturnUpdatedGenre() {
    Long id = genre.getId();
    // Se utiliza el mismo nombre pero sin tilde para comprobar que se puede actualizar exitosamente
    GenreRequestDTO genreRequest = new GenreRequestDTO("Fantasia");
    Genre updatedGenre = new Genre(genreRequest.name());
    ReflectionTestUtils.setField(updatedGenre, "id", id);
    when(genreRepository.findById(id)).thenReturn(Optional.of(genre));
    when(genreRepository.save(genre)).thenReturn(updatedGenre);

    GenreResponseDTO result = genreService.update(id, genreRequest);

    assertThat(result).isNotNull();
    assertThat(result.id()).isEqualTo(id);
    assertThat(result.name()).isEqualTo(genreRequest.name());
    assertThat(result.code()).isEqualTo(genre.getCode());
    assertThat(genre.getName()).isEqualTo(genreRequest.name());
    verify(genreRepository).findById(id);
    verify(genreRepository, never()).findByCodeIncludingDeleted(any());
    verify(genreRepository).save(genre);
  }

  @Test
  void update_WhenCodeChangesAndIsAvailable_ShouldUpdateNameAndCode() {
    Long id = genre.getId();
    GenreRequestDTO genreRequest = new GenreRequestDTO("  aventura ");
    when(genreRepository.findById(id)).thenReturn(Optional.of(genre));
    when(genreRepository.findByCodeIncludingDeleted("AVENTURA")).thenReturn(Optional.empty());
    when(genreRepository.save(genre)).thenReturn(genre);

    GenreResponseDTO result = genreService.update(id, genreRequest);

    assertThat(result.id()).isEqualTo(id);
    assertThat(result.name()).isEqualTo("Aventura");
    assertThat(result.code()).isEqualTo("AVENTURA");
    verify(genreRepository).findById(id);
    verify(genreRepository).findByCodeIncludingDeleted("AVENTURA");
    verify(genreRepository).save(genre);
  }

  // Al formatear el nombre, "ẞ" pasa a "ß" y su código es "SS". Sin formatear, se descartaría
  @Test
  void update_WhenFormattingAffectsCode_ShouldCheckDuplicatesWithFinalCode() {
    Long id = genre.getId();
    GenreRequestDTO genreRequest = new GenreRequestDTO("GROẞSTADT");
    when(genreRepository.findById(id)).thenReturn(Optional.of(genre));
    when(genreRepository.findByCodeIncludingDeleted("GROSSSTADT")).thenReturn(Optional.of(genre2));

    assertThatThrownBy(() -> genreService.update(id, genreRequest))
        .isInstanceOf(DuplicateResourceException.class);

    verify(genreRepository).findByCodeIncludingDeleted("GROSSSTADT");
    verify(genreRepository, never()).save(any(Genre.class));
  }

  @Test
  void update_WhenGenreDoesNotExist_ShouldThrowResourceNotFoundException() {
    Long inexistentId = 999L;
    GenreRequestDTO genreRequest = new GenreRequestDTO("Fantasía");
    when(genreRepository.findById(inexistentId)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> genreService.update(inexistentId, genreRequest))
        .isInstanceOf(ResourceNotFoundException.class);

    verify(genreRepository).findById(inexistentId);
    verify(genreRepository, never()).save(any(Genre.class));
  }

  @Test
  void update_WhenNameExists_ShouldThrowDuplicateResourceException() {
    Long id = genre.getId();
    GenreRequestDTO genreRequest = new GenreRequestDTO("Ciencia Ficción");
    when(genreRepository.findById(id)).thenReturn(Optional.of(genre));
    when(genreRepository.findByCodeIncludingDeleted("CIENCIA_FICCION"))
        .thenReturn(Optional.of(genre2));

    assertThatThrownBy(() -> genreService.update(id, genreRequest))
        .isInstanceOf(DuplicateResourceException.class);

    verify(genreRepository).findById(id);
    verify(genreRepository).findByCodeIncludingDeleted("CIENCIA_FICCION");
    verify(genreRepository, never()).save(any(Genre.class));
  }

  @Test
  void findAll_WhenPageIsOutOfRange_ShouldThrowInvalidPageRequestException() {
    Pageable pageable = PageRequest.of(Integer.MAX_VALUE, 50);

    assertThatThrownBy(() -> genreService.findAll(pageable))
        .isInstanceOf(InvalidPageRequestException.class)
        .message()
        .isNotBlank();

    verifyNoInteractions(genreRepository);
  }

  @Test
  void findAll_WhenUnsorted_ShouldSortByIdAndReportNoSort() {
    Pageable pageable = PageRequest.of(0, 5);
    Pageable pageableWithId = PageRequest.of(0, 5, Sort.by("id"));
    when(genreRepository.findAll(pageableWithId)).thenReturn(Page.empty(pageableWithId));

    PagedResponse<GenreResponseDTO> response = genreService.findAll(pageable);

    assertThat(response.sort()).containsExactly(entry("sorted", "NONE"));
    verify(genreRepository).findAll(pageableWithId);
  }

  @Test
  void findAll_WhenSorted_ShouldBreakTiesByIdAndReportRequestedSort() {
    Pageable requested = PageRequest.of(0, 5, Sort.by(Sort.Order.desc("name")));
    Pageable withTieBreaker =
        PageRequest.of(0, 5, Sort.by(Sort.Order.desc("name"), Sort.Order.asc("id")));
    when(genreRepository.findAll(withTieBreaker)).thenReturn(Page.empty(withTieBreaker));

    PagedResponse<GenreResponseDTO> response = genreService.findAll(requested);

    assertThat(response.sort()).containsExactly(entry("name", "DESC"));
    verify(genreRepository).findAll(withTieBreaker);
  }

  @ParameterizedTest
  @ValueSource(strings = {"foo", "id", "deleted"})
  void findAll_WhenSortFieldIsNotAllowed_ShouldThrowInvalidPageRequestException(String field) {
    Pageable pageable = PageRequest.of(0, 5, Sort.by(field));

    assertThatThrownBy(() -> genreService.findAll(pageable))
        .isInstanceOf(InvalidPageRequestException.class)
        .message()
        .isNotBlank();

    verifyNoInteractions(genreRepository);
  }

  @ParameterizedTest
  @ValueSource(strings = {"name", "code"})
  void findAll_WhenSortFieldIsAllowed_ShouldQueryRepository(String field) {
    Pageable pageable = PageRequest.of(0, 5, Sort.by(field));
    when(genreRepository.findAll(any(Pageable.class))).thenReturn(Page.empty(pageable));

    genreService.findAll(pageable);

    verify(genreRepository).findAll(any(Pageable.class));
  }
}
