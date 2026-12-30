package io.github.agusbattista.mercadolibros_springboot.catalog.controller;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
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

import io.github.agusbattista.mercadolibros_springboot.catalog.dto.AuthorRequestDTO;
import io.github.agusbattista.mercadolibros_springboot.catalog.dto.AuthorResponseDTO;
import io.github.agusbattista.mercadolibros_springboot.catalog.service.AuthorService;
import io.github.agusbattista.mercadolibros_springboot.shared.exception.ResourceNotFoundException;
import io.github.agusbattista.mercadolibros_springboot.shared.pagination.PagedResponse;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(AuthorController.class)
class AuthorControllerTest {

  @Autowired private MockMvc mockMvc;
  @MockitoBean private AuthorService authorService;
  @Autowired private ObjectMapper objectMapper;
  private AuthorRequestDTO authorRequest;
  private AuthorResponseDTO authorResponse;
  private PagedResponse<AuthorResponseDTO> pagedResponse;
  private UUID uuid;

  private static final String BASE_URL = "/api/authors";
  private static final String UUID_PATH_VARIABLE = "/{uuid}";

  @BeforeEach
  void setUp() {
    uuid = UUID.randomUUID();
    authorRequest =
        new AuthorRequestDTO("Gabriel García Márquez", "Premio Nobel de Literatura 1982.");
    authorResponse =
        new AuthorResponseDTO(uuid, "Gabriel García Márquez", "Premio Nobel de Literatura 1982.");

    pagedResponse =
        new PagedResponse<>(List.of(authorResponse), 0, 5, 1, 1, true, Map.of("sorted", "NONE"));
  }

  @Test
  void findAll_ShouldReturnPagedResponse() throws Exception {
    when(authorService.findAll(any(Pageable.class))).thenReturn(pagedResponse);

    mockMvc
        .perform(get(BASE_URL).param("page", "0").param("size", "5"))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.content").isArray())
        .andExpect(jsonPath("$.content.length()").value(1))
        .andExpect(jsonPath("$.content[0].uuid").value(uuid.toString()))
        .andExpect(jsonPath("$.page").value(0))
        .andExpect(jsonPath("$.size").value(5))
        .andExpect(jsonPath("$.totalElements").value(1))
        .andExpect(jsonPath("$.last").value(true));

    verify(authorService).findAll(any(Pageable.class));
  }

  @Test
  void findByUuid_WhenUuidExists_ShouldReturnAuthor() throws Exception {
    String url = BASE_URL + UUID_PATH_VARIABLE;
    when(authorService.findByUuid(uuid)).thenReturn(Optional.of(authorResponse));

    mockMvc
        .perform(get(url, uuid.toString()))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.uuid").value(uuid.toString()))
        .andExpect(jsonPath("$.fullName").value(authorResponse.fullName()));

    verify(authorService).findByUuid(uuid);
  }

  @Test
  void findByUuid_WhenUuidDoesNotExists_ShouldThrowResourceNotFoundException() throws Exception {
    UUID inexistentUuid = UUID.randomUUID();
    String url = BASE_URL + UUID_PATH_VARIABLE;
    when(authorService.findByUuid(inexistentUuid)).thenReturn(Optional.empty());

    mockMvc
        .perform(get(url, inexistentUuid.toString()))
        .andExpect(status().isNotFound())
        .andExpect(result ->
            assertInstanceOf(ResourceNotFoundException.class, result.getResolvedException()))
        .andExpect(jsonPath("$.status").value(404));

    verify(authorService).findByUuid(inexistentUuid);
  }

  @Test
  void findByUuid_WhenUuidHasInvalidFormat_ShouldReturnBadRequest() throws Exception {
    String url = BASE_URL + UUID_PATH_VARIABLE;

    mockMvc
        .perform(get(url, "no-es-un-uuid"))
        .andExpect(status().isBadRequest())
        .andExpect(result ->
            assertInstanceOf(
                MethodArgumentTypeMismatchException.class, result.getResolvedException()))
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.error").value("Bad Request"))
        .andExpect(jsonPath("$.message").isNotEmpty())
        .andExpect(jsonPath("$.timestamp").exists());

    verify(authorService, never()).findByUuid(any(UUID.class));
  }

  @Test
  void findByName_WhenNameExists_ShouldReturnPagedResponse() throws Exception {
    String name = "García";
    String url = BASE_URL + "/search?name=" + name;
    when(authorService.findByName(any(String.class), any(Pageable.class)))
        .thenReturn(pagedResponse);

    mockMvc
        .perform(get(url))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.content[0].uuid").value(uuid.toString()))
        .andExpect(jsonPath("$.content[0].fullName").value(authorResponse.fullName()));

    verify(authorService).findByName(any(String.class), any(Pageable.class));
  }

  @Test
  void findByName_WhenNameIsEmpty_ShouldReturnAllAuthors() throws Exception {
    String url = BASE_URL + "/search";
    when(authorService.findByName(eq(""), any(Pageable.class))).thenReturn(pagedResponse);

    mockMvc
        .perform(get(url))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.content[0].uuid").value(uuid.toString()))
        .andExpect(jsonPath("$.content[0].fullName").value(authorResponse.fullName()));

    verify(authorService).findByName(eq(""), any(Pageable.class));
  }

  @Test
  void findByName_WhenNameDoesNotExist_ShouldReturnEmptyPagedResponse() throws Exception {
    String name = "Pepe";
    String url = BASE_URL + "/search?name=" + name;
    PagedResponse<AuthorResponseDTO> emptyPagedResponse =
        new PagedResponse<>(List.of(), 0, 5, 0, 0, true, Map.of("sorted", "NONE"));
    when(authorService.findByName(eq(name), any(Pageable.class))).thenReturn(emptyPagedResponse);

    mockMvc
        .perform(get(url))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.content").isArray())
        .andExpect(jsonPath("$.content").isEmpty())
        .andExpect(jsonPath("$.totalElements").value(0))
        .andExpect(jsonPath("$.last").value(true));

    verify(authorService).findByName(eq(name), any(Pageable.class));
  }

  @Test
  void create_WhenValidInput_ShouldReturnCreatedStatus() throws Exception {
    String requestBody = objectMapper.writeValueAsString(authorRequest);
    when(authorService.create(any(AuthorRequestDTO.class))).thenReturn(authorResponse);

    mockMvc
        .perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(requestBody))
        .andExpect(status().isCreated())
        .andExpect(header().exists("Location"))
        .andExpect(jsonPath("$.uuid").value(uuid.toString()))
        .andExpect(jsonPath("$.fullName").value(authorResponse.fullName()));

    verify(authorService).create(any(AuthorRequestDTO.class));
  }

  @Test
  void create_WhenInvalidInput_ShouldReturnBadRequest() throws Exception {
    AuthorRequestDTO invalidRequest = new AuthorRequestDTO("", "muy corta");
    String requestBody = objectMapper.writeValueAsString(invalidRequest);

    mockMvc
        .perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(requestBody))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors").exists());

    verify(authorService, never()).create(any());
  }

  @Test
  void create_WhenFullNameHasNoLetters_ShouldReturnBadRequest() throws Exception {
    AuthorRequestDTO invalidRequest = new AuthorRequestDTO("123", authorRequest.biography());
    String requestBody = objectMapper.writeValueAsString(invalidRequest);

    mockMvc
        .perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(requestBody))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors.fullName").exists());

    verify(authorService, never()).create(any());
  }

  @Test
  void create_WhenBiographyIsTooShortWithoutSpaces_ShouldReturnBadRequestWithField()
      throws Exception {
    String requestBody =
        objectMapper
            .writeValueAsString(authorRequest)
            .replace(authorRequest.biography(), "Muy corta" + " ".repeat(20));

    mockMvc
        .perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(requestBody))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors.length()").value(1))
        .andExpect(jsonPath("$.errors.biography.length()").value(1));

    verify(authorService, never()).create(any());
  }

  @Test
  void create_WhenTextsHaveExtraSpaces_ShouldNormalizeThem() throws Exception {
    // El JSON se escribe a mano porque el constructor de AuthorRequestDTO ya quitaría los espacios
    String requestBody =
        """
        {
          "fullName": "  Gabriel   García Márquez ",
          "biography": "  Premio Nobel de Literatura 1982.  "
        }
        """;
    AuthorRequestDTO expectedRequest =
        new AuthorRequestDTO("Gabriel García Márquez", "Premio Nobel de Literatura 1982.");
    when(authorService.create(any(AuthorRequestDTO.class))).thenReturn(authorResponse);

    mockMvc
        .perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(requestBody))
        .andExpect(status().isCreated());

    verify(authorService).create(expectedRequest);
  }

  @Test
  void create_WhenFullNameExceedsMaxLengthOnlyBySpaces_ShouldAcceptIt() throws Exception {
    String longestFullName = "a".repeat(255);
    String requestBody =
        objectMapper
            .writeValueAsString(authorRequest)
            .replace(authorRequest.fullName(), longestFullName + "  ");
    when(authorService.create(any(AuthorRequestDTO.class))).thenReturn(authorResponse);

    mockMvc
        .perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(requestBody))
        .andExpect(status().isCreated());

    verify(authorService).create(argThat(request -> longestFullName.equals(request.fullName())));
  }

  @Test
  void create_WhenFullNameIsJsonNumber_ShouldReturnBadRequest() throws Exception {
    String requestBody =
        objectMapper.writeValueAsString(
            Map.of("fullName", 123, "biography", authorRequest.biography()));

    mockMvc
        .perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(requestBody))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors.fullName").exists());

    verify(authorService, never()).create(any());
  }

  @Test
  void create_WhenEmptyBodyRequest_ShouldReturnBadRequest() throws Exception {
    String invalidRequestBody = "";

    mockMvc
        .perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(invalidRequestBody))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.message").exists());

    verify(authorService, never()).create(any());
  }

  @Test
  void update_WhenValidInput_ShouldReturnOkStatusAndUpdateAuthor() throws Exception {
    String url = BASE_URL + UUID_PATH_VARIABLE;
    AuthorRequestDTO updatedRequest =
        new AuthorRequestDTO("Gabo Márquez", "Premio Nobel de Literatura 1982.");
    AuthorResponseDTO updatedResponse =
        new AuthorResponseDTO(uuid, "Gabo Márquez", "Premio Nobel de Literatura 1982.");
    String requestBody = objectMapper.writeValueAsString(updatedRequest);
    when(authorService.update(uuid, updatedRequest)).thenReturn(updatedResponse);

    mockMvc
        .perform(
            put(url, uuid.toString()).contentType(MediaType.APPLICATION_JSON).content(requestBody))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.uuid").value(uuid.toString()))
        .andExpect(jsonPath("$.fullName").value(updatedResponse.fullName()));

    verify(authorService).update(uuid, updatedRequest);
  }

  @Test
  void update_WhenInvalidInput_ShouldReturnBadRequest() throws Exception {
    String url = BASE_URL + UUID_PATH_VARIABLE;
    AuthorRequestDTO invalidRequest = new AuthorRequestDTO("", "muy corta");
    String requestBody = objectMapper.writeValueAsString(invalidRequest);

    mockMvc
        .perform(
            put(url, uuid.toString()).contentType(MediaType.APPLICATION_JSON).content(requestBody))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.message").exists());

    verify(authorService, never()).update(any(), any());
  }

  @Test
  void update_WhenFullNameHasNoLetters_ShouldReturnBadRequest() throws Exception {
    String url = BASE_URL + UUID_PATH_VARIABLE;
    AuthorRequestDTO invalidRequest = new AuthorRequestDTO("123", authorRequest.biography());
    String requestBody = objectMapper.writeValueAsString(invalidRequest);

    mockMvc
        .perform(
            put(url, uuid.toString()).contentType(MediaType.APPLICATION_JSON).content(requestBody))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors.fullName").exists());

    verify(authorService, never()).update(any(), any());
  }

  @Test
  void delete_WhenUuidExists_ShouldReturnNoContentStatus() throws Exception {
    String url = BASE_URL + UUID_PATH_VARIABLE;

    mockMvc.perform(delete(url, uuid.toString())).andExpect(status().isNoContent());

    verify(authorService).deleteByUuid(uuid);
  }

  @Test
  void delete_WhenUuidDoesNotExist_ShouldReturnNotFound() throws Exception {
    String url = BASE_URL + UUID_PATH_VARIABLE;
    UUID inexistentUuid = UUID.randomUUID();
    doThrow(new ResourceNotFoundException("Autor no encontrado"))
        .when(authorService)
        .deleteByUuid(inexistentUuid);

    mockMvc
        .perform(delete(url, inexistentUuid.toString()))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404));

    verify(authorService).deleteByUuid(inexistentUuid);
  }

  @Test
  void restore_WhenUuidExists_ShouldReturnOkStatusAndRestoredAuthor() throws Exception {
    String url = BASE_URL + UUID_PATH_VARIABLE + "/restore";
    when(authorService.restore(uuid)).thenReturn(authorResponse);

    mockMvc
        .perform(patch(url, uuid.toString()))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.uuid").value(uuid.toString()))
        .andExpect(jsonPath("$.fullName").value(authorResponse.fullName()));

    verify(authorService).restore(uuid);
  }

  @Test
  void restore_WhenUuidDoesNotExist_ShouldReturnNotFound() throws Exception {
    String url = BASE_URL + UUID_PATH_VARIABLE + "/restore";
    UUID inexistentUuid = UUID.randomUUID();
    when(authorService.restore(inexistentUuid))
        .thenThrow(new ResourceNotFoundException("Autor no encontrado"));

    mockMvc
        .perform(patch(url, inexistentUuid.toString()))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404));

    verify(authorService).restore(inexistentUuid);
  }
}
