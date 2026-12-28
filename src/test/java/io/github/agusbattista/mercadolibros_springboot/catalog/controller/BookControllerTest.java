package io.github.agusbattista.mercadolibros_springboot.catalog.controller;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.agusbattista.mercadolibros_springboot.catalog.dto.AuthorSummaryDTO;
import io.github.agusbattista.mercadolibros_springboot.catalog.dto.BookRequestDTO;
import io.github.agusbattista.mercadolibros_springboot.catalog.dto.BookResponseDTO;
import io.github.agusbattista.mercadolibros_springboot.catalog.dto.GenreResponseDTO;
import io.github.agusbattista.mercadolibros_springboot.catalog.service.BookService;
import io.github.agusbattista.mercadolibros_springboot.shared.exception.DuplicateResourceException;
import io.github.agusbattista.mercadolibros_springboot.shared.exception.InvalidPageRequestException;
import io.github.agusbattista.mercadolibros_springboot.shared.exception.ResourceNotFoundException;
import io.github.agusbattista.mercadolibros_springboot.shared.pagination.PagedResponse;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.exception.ConstraintViolationException.ConstraintKind;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(BookController.class)
class BookControllerTest {

  @Autowired private MockMvc mockMvc;
  @MockitoBean private BookService bookService;
  @Autowired private ObjectMapper objectMapper;
  private BookRequestDTO bookRequest;
  private BookResponseDTO bookResponse;
  private PagedResponse<BookResponseDTO> pagedResponse;

  private static final UUID AUTHOR_ID = UUID.randomUUID();
  private static final String BASE_URL = "/api/books";
  private static final String UUID_PATH_VARIABLE = "/{uuid}";

  @BeforeEach
  void setUp() {
    bookRequest =
        new BookRequestDTO(
            "9786073155731",
            "Canción de Hielo y Fuego (Colección)",
            List.of(AUTHOR_ID),
            new BigDecimal("33.99"),
            "La saga completa de Canción de Hielo y Fuego, la obra maestra de la fantasía moderna.",
            "Plaza & Janés",
            1L,
            "https://books.google.com/books/publisher/content?id=krMsDwAAQBAJ&printsec=frontcover&img=1&zoom=4&edge=curl&source=gbs_api");

    GenreResponseDTO genreResponse = new GenreResponseDTO(1L, "FANTASIA", "Fantasía");

    bookResponse =
        new BookResponseDTO(
            UUID.randomUUID(),
            "9786073155731",
            "Canción de Hielo y Fuego (Colección)",
            List.of(new AuthorSummaryDTO(AUTHOR_ID, "George R. R. Martin")),
            new BigDecimal("33.99"),
            "La saga completa de Canción de Hielo y Fuego, la obra maestra de la fantasía moderna.",
            "Plaza & Janés",
            genreResponse,
            "https://books.google.com/books/publisher/content?id=krMsDwAAQBAJ&printsec=frontcover&img=1&zoom=4&edge=curl&source=gbs_api");

    pagedResponse =
        new PagedResponse<>(
            List.of(bookResponse), // content
            0, // page
            5, // size
            1, // totalElements
            1, // totalPages
            true, // last
            Map.of("sorted", "NONE"));
  }

  @Test
  void findAll_ShouldReturnPagedResponse() throws Exception {
    when(bookService.findAll(any(Pageable.class))).thenReturn(pagedResponse);

    mockMvc
        .perform(get(BASE_URL).param("page", "0").param("size", "5"))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.content").isArray())
        .andExpect(jsonPath("$.content.length()").value(1))
        .andExpect(jsonPath("$.content[0].uuid").value(bookResponse.uuid().toString()))
        .andExpect(jsonPath("$.content[0].isbn").value(bookResponse.isbn()))
        .andExpect(jsonPath("$.content[0].genre.id").value(1))
        .andExpect(jsonPath("$.page").value(0))
        .andExpect(jsonPath("$.size").value(5))
        .andExpect(jsonPath("$.totalElements").value(1))
        .andExpect(jsonPath("$.last").value(true));

    verify(bookService).findAll(any(Pageable.class));
  }

  @Test
  void findAll_WhenNoBooksExist_ShouldReturnEmptyPagedResponse() throws Exception {
    PagedResponse<BookResponseDTO> emptyPagedResponse =
        new PagedResponse<>(List.of(), 0, 5, 0, 0, true, Map.of("sorted", "NONE"));
    when(bookService.findAll(any(Pageable.class))).thenReturn(emptyPagedResponse);

    mockMvc
        .perform(get(BASE_URL))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.content").isArray())
        .andExpect(jsonPath("$.content.length()").value(0))
        .andExpect(jsonPath("$.totalElements").value(0))
        .andExpect(jsonPath("$.last").value(true));

    verify(bookService).findAll(any(Pageable.class));
  }

  @Test
  void findAll_WhenUnexpectedErrorOccurs_ShouldReturnInternalServerError() throws Exception {
    when(bookService.findAll(any(Pageable.class)))
        .thenThrow(new RuntimeException("Ocurrió un error interno. Contacte al soporte"));

    mockMvc
        .perform(get(BASE_URL))
        .andExpect(status().isInternalServerError())
        .andExpect(jsonPath("$.status").value(500))
        .andExpect(jsonPath("$.message").exists());

    verify(bookService).findAll(any(Pageable.class));
  }

  @Test
  void findByUuid_WhenUuidExists_ShouldReturnBook() throws Exception {
    UUID uuid = bookResponse.uuid();
    String url = BASE_URL + UUID_PATH_VARIABLE;
    when(bookService.findByUuid(uuid)).thenReturn(Optional.of(bookResponse));

    mockMvc
        .perform(get(url, uuid))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.uuid").value(uuid.toString()))
        .andExpect(jsonPath("$.isbn").value(bookResponse.isbn()))
        .andExpect(jsonPath("$.genre.id").value(1))
        .andExpect(jsonPath("$.authors[0].uuid").value(AUTHOR_ID.toString()))
        .andExpect(jsonPath("$.authors[0].fullName").value("George R. R. Martin"));

    verify(bookService).findByUuid(uuid);
  }

  @Test
  void findByUuid_WhenUuidDoesNotExists_ShouldThrowResourceNotFoundException() throws Exception {
    UUID uuid = UUID.randomUUID();
    String url = BASE_URL + UUID_PATH_VARIABLE;
    when(bookService.findByUuid(uuid)).thenReturn(Optional.empty());

    mockMvc
        .perform(get(url, uuid))
        .andExpect(status().isNotFound())
        .andExpect(result ->
            assertInstanceOf(ResourceNotFoundException.class, result.getResolvedException()))
        .andExpect(jsonPath("$.status").value(404));

    verify(bookService).findByUuid(uuid);
  }

  @Test
  void findByIsbn_WhenIsbnExists_ShouldReturnBook() throws Exception {
    String isbn = bookRequest.isbn();
    UUID uuid = bookResponse.uuid();
    String url = BASE_URL + "/isbn/" + isbn;
    when(bookService.findByIsbn(isbn)).thenReturn(Optional.of(bookResponse));

    mockMvc
        .perform(get(url))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.uuid").value(uuid.toString()))
        .andExpect(jsonPath("$.isbn").value(bookResponse.isbn()))
        .andExpect(jsonPath("$.genre.id").value(1));

    verify(bookService).findByIsbn(isbn);
  }

  @Test
  void findByIsbn_WhenIsbnDoesNotExist_ShouldThrowResourceNotFoundException() throws Exception {
    String isbn = "0000000000000";
    String url = BASE_URL + "/isbn/" + isbn;
    when(bookService.findByIsbn(isbn)).thenReturn(Optional.empty());

    mockMvc
        .perform(get(url))
        .andExpect(status().isNotFound())
        .andExpect(result ->
            assertInstanceOf(ResourceNotFoundException.class, result.getResolvedException()));

    verify(bookService).findByIsbn(isbn);
  }

  @Test
  void findBooksByCriteria_WhenParamsProvided_ShouldReturnFilteredPagedResponse() throws Exception {
    String isbn = bookResponse.isbn();
    UUID uuid = bookResponse.uuid();
    String title = "Fuego";
    String genre = "Fantasía";
    String url = BASE_URL + "/search";
    when(bookService.findBooksByCriteria(
            eq(title), isNull(), eq(genre), isNull(), any(Pageable.class)))
        .thenReturn(pagedResponse);

    mockMvc
        .perform(
            get(url)
                .param("title", title)
                .param("genre", genre)
                .param("page", "0")
                .param("size", "5"))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.content").isArray())
        .andExpect(jsonPath("$.content.length()").value(1))
        .andExpect(jsonPath("$.content[0].uuid").value(uuid.toString()))
        .andExpect(jsonPath("$.content[0].isbn").value(isbn))
        .andExpect(jsonPath("$.content[0].genre.name").value(genre))
        .andExpect(jsonPath("$.page").value(0))
        .andExpect(jsonPath("$.size").value(5))
        .andExpect(jsonPath("$.totalElements").value(1))
        .andExpect(jsonPath("$.last").value(true));

    verify(bookService)
        .findBooksByCriteria(eq(title), isNull(), eq(genre), isNull(), any(Pageable.class));
  }

  @Test
  void create_WhenValidInput_ShouldReturnCreatedAndBook() throws Exception {
    when(bookService.create(any(BookRequestDTO.class))).thenReturn(bookResponse);
    String requestBody = objectMapper.writeValueAsString(bookRequest);
    UUID uuid = bookResponse.uuid();

    mockMvc
        .perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(requestBody))
        .andExpect(status().isCreated())
        .andExpect(header().exists("Location"))
        .andExpect(header().string("Location", org.hamcrest.Matchers.endsWith(uuid.toString())))
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.uuid").value(uuid.toString()))
        .andExpect(jsonPath("$.genre.id").value(1));

    verify(bookService).create(any(BookRequestDTO.class));
  }

  @Test
  void create_WhenInvalidInput_ShouldReturnBadRequest() throws Exception {
    BookRequestDTO invalidRequest =
        new BookRequestDTO(null, null, null, null, null, null, null, null);
    String requestBody = objectMapper.writeValueAsString(invalidRequest);

    mockMvc
        .perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(requestBody))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors").exists());

    verify(bookService, never()).create(any());
  }

  @Test
  void create_WhenIsbnEndsWithLowercaseX_ShouldAcceptAndNormalizeIt() throws Exception {
    String requestBody =
        objectMapper.writeValueAsString(bookRequest).replace(bookRequest.isbn(), "0-8044-2957-x");
    when(bookService.create(any(BookRequestDTO.class))).thenReturn(bookResponse);

    mockMvc
        .perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(requestBody))
        .andExpect(status().isCreated());

    verify(bookService).create(argThat(request -> "080442957X".equals(request.isbn())));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "",
        "978607315573",
        "9786073155732",
        "9770321247149",
        "abc9786073155731",
        "978_6073155731"
      })
  void create_WhenIsbnIsInvalid_ShouldReturnBadRequestWithField(String isbn) throws Exception {
    this.assertInvalidFormat(bookRequest.isbn(), isbn, "isbn");
  }

  @ParameterizedTest
  @ValueSource(strings = {"   ", "\u00A0"})
  void create_WhenTitleHasOnlySpaces_ShouldReturnBadRequestWithField(String title)
      throws Exception {
    this.assertInvalidFormat(bookRequest.title(), title, "title");
  }

  @Test
  void create_WhenDescriptionIsTooShortWithoutSpaces_ShouldReturnBadRequestWithField()
      throws Exception {
    this.assertInvalidFormat(
        bookRequest.description(), "Muy corta" + " ".repeat(20), "description");
  }

  @Test
  void create_WhenTextsHaveExtraSpaces_ShouldNormalizeThem() throws Exception {
    // El JSON se escribe a mano porque el constructor de BookRequestDTO ya quitaría los espacios
    String requestBody =
        """
        {
          "isbn": "9788437604947",
          "title": "  Cien   años de soledad ",
          "authorIds": ["%s"],
          "price": 33.99,
          "description": "  La historia de la familia Buendía en Macondo.  ",
          "publisher": " Editorial   Sudamericana ",
          "genreId": 1,
          "imageUrl": " https://example.com/cien.jpg "
        }
        """
            .formatted(AUTHOR_ID);
    BookRequestDTO expectedRequest =
        new BookRequestDTO(
            "9788437604947",
            "Cien años de soledad",
            List.of(AUTHOR_ID),
            new BigDecimal("33.99"),
            "La historia de la familia Buendía en Macondo.",
            "Editorial Sudamericana",
            1L,
            "https://example.com/cien.jpg");
    when(bookService.create(any(BookRequestDTO.class))).thenReturn(bookResponse);

    mockMvc
        .perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(requestBody))
        .andExpect(status().isCreated());

    verify(bookService).create(expectedRequest);
  }

  @Test
  void create_WhenTitleExceedsMaxLengthOnlyBySpaces_ShouldAcceptIt() throws Exception {
    String longestTitle = "a".repeat(255);
    String requestBody =
        objectMapper
            .writeValueAsString(bookRequest)
            .replace(bookRequest.title(), longestTitle + "  ");
    when(bookService.create(any(BookRequestDTO.class))).thenReturn(bookResponse);

    mockMvc
        .perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(requestBody))
        .andExpect(status().isCreated());

    verify(bookService).create(argThat(request -> longestTitle.equals(request.title())));
  }

  @Test
  void create_WhenAuthorsAreEmpty_ShouldReturnBadRequest() throws Exception {
    this.assertInvalidAuthorIds(List.of(), "authorIds");
  }

  @Test
  void create_WhenAuthorsAreRepeated_ShouldReturnBadRequest() throws Exception {
    this.assertInvalidAuthorIds(List.of(AUTHOR_ID, AUTHOR_ID), "authorIds");
  }

  @Test
  void create_WhenAuthorIsNull_ShouldReturnBadRequest() throws Exception {
    this.assertInvalidAuthorIds(Collections.singletonList(null), "authorIds[0]");
  }

  @Test
  void create_WhenAuthorUuidHasInvalidFormat_ShouldReturnBadRequestWithField() throws Exception {
    this.assertInvalidFormat(AUTHOR_ID.toString(), "uuid-invalido", "authorIds[0]");
  }

  @Test
  void create_WhenPriceIsNotANumber_ShouldReturnBadRequestWithField() throws Exception {
    this.assertInvalidFormat("33.99", "\"abc\"", "price");
  }

  private void assertInvalidFormat(String validValue, String invalidValue, String field)
      throws Exception {
    String requestBody =
        objectMapper.writeValueAsString(bookRequest).replace(validValue, invalidValue);

    mockMvc
        .perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(requestBody))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors.length()").value(1))
        .andExpect(jsonPath("$.errors['" + field + "'].length()").value(1));

    verify(bookService, never()).create(any());
  }

  private void assertInvalidAuthorIds(List<UUID> authorIds, String field) throws Exception {
    BookRequestDTO invalidRequest =
        new BookRequestDTO(
            bookRequest.isbn(),
            bookRequest.title(),
            authorIds,
            bookRequest.price(),
            bookRequest.description(),
            bookRequest.publisher(),
            bookRequest.genreId(),
            bookRequest.imageUrl());

    mockMvc
        .perform(
            post(BASE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors.length()").value(1))
        .andExpect(jsonPath("$.errors['" + field + "']").exists());

    verify(bookService, never()).create(any());
  }

  @Test
  void create_WhenBookAlreadyExists_ShouldReturnConflict() throws Exception {
    String requestBody = objectMapper.writeValueAsString(bookRequest);
    when(bookService.create(any(BookRequestDTO.class)))
        .thenThrow(new DuplicateResourceException("Libro duplicado"));

    mockMvc
        .perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(requestBody))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.status").value(409))
        .andExpect(jsonPath("$.message").exists());

    verify(bookService).create(any(BookRequestDTO.class));
  }

  @Test
  void create_WhenAnAuthorDoesNotExist_ShouldReturnNotFound() throws Exception {
    String requestBody = objectMapper.writeValueAsString(bookRequest);
    when(bookService.create(any(BookRequestDTO.class)))
        .thenThrow(new ResourceNotFoundException("Autor no encontrado"));

    mockMvc
        .perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(requestBody))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404))
        .andExpect(jsonPath("$.message").exists());

    verify(bookService).create(any(BookRequestDTO.class));
  }

  @Test
  void create_WhenMalformedJson_ShouldReturnBadRequest() throws Exception {
    String invalidJson = "{ isbn: ";

    mockMvc
        .perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(invalidJson))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.message").exists());

    verify(bookService, never()).create(any());
  }

  @Test
  void create_WhenBodyIsNotAnObject_ShouldReturnBadRequestWithoutFieldErrors() throws Exception {
    mockMvc
        .perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content("[]"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.message").exists())
        .andExpect(jsonPath("$.errors").doesNotExist());

    verify(bookService, never()).create(any());
  }

  @Test
  void update_WhenValidInput_ShouldReturnOkStatusAndUpdatedBook() throws Exception {
    String url = BASE_URL + UUID_PATH_VARIABLE;
    UUID uuid = bookResponse.uuid();
    String requestBody = objectMapper.writeValueAsString(bookRequest);
    when(bookService.update(eq(uuid), any(BookRequestDTO.class))).thenReturn(bookResponse);

    mockMvc
        .perform(put(url, uuid).contentType(MediaType.APPLICATION_JSON).content(requestBody))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.uuid").value(uuid.toString()))
        .andExpect(jsonPath("$.genre.id").value(1));

    verify(bookService).update(eq(uuid), any(BookRequestDTO.class));
  }

  @Test
  void update_WhenInvalidInput_ShouldReturnBadRequest() throws Exception {
    String url = BASE_URL + UUID_PATH_VARIABLE;
    UUID uuid = bookResponse.uuid();
    BookRequestDTO invalidRequest =
        new BookRequestDTO(null, null, null, null, null, null, null, null);
    String requestBody = objectMapper.writeValueAsString(invalidRequest);

    mockMvc
        .perform(put(url, uuid).contentType(MediaType.APPLICATION_JSON).content(requestBody))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.message").exists());

    verify(bookService, never()).update(any(), any());
  }

  @Test
  void delete_WhenUuidExists_ShouldReturnNoContentStatus() throws Exception {
    String url = BASE_URL + UUID_PATH_VARIABLE;
    UUID uuid = bookResponse.uuid();

    mockMvc.perform(delete(url, uuid)).andExpect(status().isNoContent());

    verify(bookService).deleteByUuid(uuid);
  }

  @Test
  void delete_WhenUuidDoesNotExist_ShouldReturnNotFound() throws Exception {
    String url = BASE_URL + UUID_PATH_VARIABLE;
    UUID uuid = UUID.randomUUID();
    doThrow(new ResourceNotFoundException("Libro no encontrado"))
        .when(bookService)
        .deleteByUuid(uuid);

    mockMvc
        .perform(delete(url, uuid))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404));

    verify(bookService).deleteByUuid(uuid);
  }

  @Test
  void request_WhenRouteDoesNotExist_ShouldReturnNotFound() throws Exception {
    mockMvc
        .perform(get("/api/unknown"))
        .andExpect(status().isNotFound())
        .andExpect(result ->
            assertInstanceOf(NoResourceFoundException.class, result.getResolvedException()))
        .andExpect(jsonPath("$.status").value(404))
        .andExpect(jsonPath("$.message").exists());
  }

  @Test
  void request_WhenMethodIsNotSupported_ShouldReturnMethodNotAllowed() throws Exception {
    mockMvc
        .perform(patch(BASE_URL))
        .andExpect(status().isMethodNotAllowed())
        .andExpect(header().exists("Allow"))
        .andExpect(jsonPath("$.status").value(405))
        .andExpect(jsonPath("$.message").exists());
  }

  @Test
  void findAll_WhenPageRequestIsInvalid_ShouldReturnBadRequest() throws Exception {
    when(bookService.findAll(any(Pageable.class)))
        .thenThrow(new InvalidPageRequestException("Ordenamiento inválido"));

    mockMvc
        .perform(get(BASE_URL).param("sort", "foo"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.message").exists());

    verify(bookService).findAll(any(Pageable.class));
  }

  @Test
  void create_WhenUniqueConstraintIsViolated_ShouldReturnConflict() throws Exception {
    String requestBody = objectMapper.writeValueAsString(bookRequest);
    when(bookService.create(any(BookRequestDTO.class)))
        .thenThrow(this.createIntegrityViolation(ConstraintKind.UNIQUE));

    mockMvc
        .perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(requestBody))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.status").value(409))
        .andExpect(jsonPath("$.message").exists());

    verify(bookService).create(any(BookRequestDTO.class));
  }

  @Test
  void create_WhenOtherConstraintIsViolated_ShouldReturnInternalServerError() throws Exception {
    String requestBody = objectMapper.writeValueAsString(bookRequest);
    when(bookService.create(any(BookRequestDTO.class)))
        .thenThrow(this.createIntegrityViolation(ConstraintKind.NOT_NULL));

    mockMvc
        .perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(requestBody))
        .andExpect(status().isInternalServerError())
        .andExpect(jsonPath("$.status").value(500))
        .andExpect(jsonPath("$.message").exists());

    verify(bookService).create(any(BookRequestDTO.class));
  }

  private DataIntegrityViolationException createIntegrityViolation(ConstraintKind kind) {
    return new DataIntegrityViolationException(
        "Error de integridad",
        new ConstraintViolationException(
            "Restricción violada", new SQLException(), kind, "restriccion"));
  }
}
