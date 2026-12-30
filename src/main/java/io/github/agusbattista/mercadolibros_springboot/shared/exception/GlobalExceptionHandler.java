package io.github.agusbattista.mercadolibros_springboot.shared.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.exception.ConstraintViolationException.ConstraintKind;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.exc.MismatchedInputException;

/*
 * ResponseEntityExceptionHandler resuelve las excepciones propias de Spring MVC con su código de
 * estado (405, 415, etc.). Para personalizar una de ellas hay que sobrescribir su método: declararla
 * en un @ExceptionHandler genera un mapeo ambiguo y la aplicación no inicia.
 */
@RestControllerAdvice
@Slf4j
@NullMarked
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

  private static final String INTERNAL_SERVER_ERROR_MESSAGE =
      "Ocurrió un error interno inesperado. Por favor contacte al soporte";

  // Recurso no encontrado (404)
  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<Map<String, Object>> handleResourceNotFound(ResourceNotFoundException ex) {
    log.warn("Recurso no encontrado: {}", ex.getMessage());
    return this.buildResponse(HttpStatus.NOT_FOUND, ex.getMessage());
  }

  // Ruta inexistente (404). Sin un controller que coincida, Spring la busca como recurso estático
  @Override
  protected @Nullable ResponseEntity<Object> handleNoResourceFoundException(
      NoResourceFoundException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
    log.warn("Ruta no encontrada: {}", ex.getMessage());
    return super.handleExceptionInternal(
        ex, this.buildBody(status, "La ruta solicitada no existe"), headers, status, request);
  }

  // Método HTTP no soportado (405). Los headers incluyen "Allow" con los métodos permitidos
  @Override
  protected @Nullable ResponseEntity<Object> handleHttpRequestMethodNotSupported(
      HttpRequestMethodNotSupportedException ex,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    log.warn("Método HTTP no soportado: {}", ex.getMessage());
    String message = "El método %s no está permitido para este recurso".formatted(ex.getMethod());
    return super.handleExceptionInternal(
        ex, this.buildBody(status, message), headers, status, request);
  }

  // Content-Type ausente o no soportado (415)
  @Override
  protected @Nullable ResponseEntity<Object> handleHttpMediaTypeNotSupported(
      HttpMediaTypeNotSupportedException ex,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    log.warn("Content-Type no soportado: {}", ex.getMessage());
    return super.handleExceptionInternal(
        ex,
        this.buildBody(status, "El Content-Type de la petición está ausente o no está soportado"),
        headers,
        status,
        request);
  }

  // Bad Request (400) - Falta un parámetro obligatorio en la URL
  @Override
  protected @Nullable ResponseEntity<Object> handleMissingServletRequestParameter(
      MissingServletRequestParameterException ex,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    log.warn("Parámetro obligatorio ausente: {}", ex.getMessage());
    String message = "El parámetro '%s' es obligatorio".formatted(ex.getParameterName());
    return super.handleExceptionInternal(
        ex, this.buildBody(status, message), headers, status, request);
  }

  // Duplicado (409)
  @ExceptionHandler(DuplicateResourceException.class)
  public ResponseEntity<Map<String, Object>> handleDuplicateResource(
      DuplicateResourceException ex) {
    log.warn("Recurso duplicado: {}", ex.getMessage());
    return this.buildResponse(HttpStatus.CONFLICT, ex.getMessage());
  }

  // Recurso en uso (409)
  @ExceptionHandler(ResourceInUseException.class)
  public ResponseEntity<Map<String, Object>> handleResourceInUse(ResourceInUseException ex) {
    log.warn("Recurso en uso: {}", ex.getMessage());
    return this.buildResponse(HttpStatus.CONFLICT, ex.getMessage());
  }

  /*
   * Conflicto de unicidad (409) - Dos peticiones simultáneas pueden superar la verificación previa
   * del service, y la restricción de la base rechaza la segunda.
   * Las demás violaciones de integridad son errores internos (500).
   */
  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<Map<String, Object>> handleDataIntegrityViolation(
      DataIntegrityViolationException ex) {
    if (this.isUniqueViolation(ex)) {
      log.warn("Conflicto de unicidad: {}", ex.getMessage());
      return this.buildResponse(
          HttpStatus.CONFLICT, "Ya existe un recurso con alguno de los datos ingresados");
    }
    log.error("Violación de integridad de datos:", ex);
    return this.buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, INTERNAL_SERVER_ERROR_MESSAGE);
  }

  // Es la excepción de Hibernate, distinta de la de Jakarta Validation que usa esta clase
  private boolean isUniqueViolation(DataIntegrityViolationException ex) {
    return ex.getCause() instanceof org.hibernate.exception.ConstraintViolationException cause
        && cause.getKind() == ConstraintKind.UNIQUE;
  }

  // Paginación u ordenamiento inválido (400)
  @ExceptionHandler(InvalidPageRequestException.class)
  public ResponseEntity<Map<String, Object>> handleInvalidPageRequest(
      InvalidPageRequestException ex) {
    log.warn("Paginación u ordenamiento inválido: {}", ex.getMessage());
    return this.buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
  }

  // Argumentos ilegales (400)
  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
    log.warn("Argumento/s ilegal/es: {}", ex.getMessage());
    return this.buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
  }

  // Bad Request (400) - Parámetro con tipo inválido (ej: UUID mal formado en la URL)
  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ResponseEntity<Map<String, Object>> handleArgumentTypeMismatch(
      MethodArgumentTypeMismatchException ex) {
    log.warn("Parámetro con tipo inválido: {}", ex.getMessage());
    Class<?> requiredType = ex.getRequiredType();
    String typeName = requiredType != null ? requiredType.getSimpleName() : "esperado";
    String message =
        "El valor '%s' no es válido para el parámetro '%s' (tipo %s)"
            .formatted(ex.getValue(), ex.getName(), typeName);
    return this.buildResponse(HttpStatus.BAD_REQUEST, message);
  }

  /*
   * Bad Request (400) - Cuerpo de la petición vacío o inválido.
   * Si el JSON es correcto pero un campo no se puede convertir a su tipo (ej: UUID mal formado),
   * se informa el campo con el mismo formato que los errores de validación.
   */
  @Override
  protected @Nullable ResponseEntity<Object> handleHttpMessageNotReadable(
      HttpMessageNotReadableException ex,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    log.warn("JSON inválido recibido: {}", ex.getMessage());
    if (ex.getCause() instanceof MismatchedInputException cause && !cause.getPath().isEmpty()) {
      Map<String, List<String>> fieldErrors =
          Map.of(this.buildFieldPath(cause.getPath()), List.of("El formato no es válido"));
      return super.handleExceptionInternal(
          ex, this.buildValidationBody(fieldErrors), headers, status, request);
    }
    return super.handleExceptionInternal(
        ex,
        this.buildBody(status, "El cuerpo de la petición está vacío o es inválido"),
        headers,
        status,
        request);
  }

  // Ejemplo: "authorIds[0]". Los elementos de una lista no tienen nombre, solo índice
  private String buildFieldPath(List<JacksonException.Reference> path) {
    StringBuilder fieldPath = new StringBuilder();
    for (JacksonException.Reference reference : path) {
      if (reference.getPropertyName() == null) {
        fieldPath.append('[').append(reference.getIndex()).append(']');
      } else {
        if (!fieldPath.isEmpty()) fieldPath.append('.');
        fieldPath.append(reference.getPropertyName());
      }
    }
    return fieldPath.toString();
  }

  /*
   * Error de validación (400) - @Valid en el controller.
   * Extrae campo por campo que falló.
   * Ejemplo: "price: debe ser mayor o igual a cero".
   * Los fallos de cada campo se agrupan en un array.
   */
  @Override
  protected @Nullable ResponseEntity<Object> handleMethodArgumentNotValid(
      MethodArgumentNotValidException ex,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    Map<String, List<String>> fieldErrors =
        ex.getBindingResult().getFieldErrors().stream()
            .collect(
                Collectors.groupingBy(
                    FieldError::getField,
                    Collectors.mapping(
                        error ->
                            Objects.requireNonNullElse(
                                error.getDefaultMessage(), "El valor no es válido"),
                        Collectors.toList())));
    return super.handleExceptionInternal(
        ex, this.buildValidationBody(fieldErrors), headers, status, request);
  }

  // Bad Request (400) para errores de validación al querer persistir o Error interno (500)
  @ExceptionHandler(TransactionSystemException.class)
  public ResponseEntity<Map<String, Object>> handleTransactionException(
      TransactionSystemException ex) {
    Throwable rootCause = ex.getRootCause();
    if (rootCause instanceof ConstraintViolationException constraintViolationException) {
      Map<String, List<String>> fieldErrors =
          this.extractConstraintViolations(constraintViolationException);
      return ResponseEntity.badRequest().body(this.buildValidationBody(fieldErrors));
    }
    log.error("Error interno de transacción:", rootCause != null ? rootCause : ex);
    return this.buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, INTERNAL_SERVER_ERROR_MESSAGE);
  }

  private Map<String, List<String>> extractConstraintViolations(ConstraintViolationException ex) {
    return ex.getConstraintViolations().stream()
        .collect(
            Collectors.groupingBy(
                violation -> violation.getPropertyPath().toString(),
                Collectors.mapping(ConstraintViolation::getMessage, Collectors.toList())));
  }

  /*
   * Resto de las excepciones de Spring MVC, sin un método propio en esta clase.
   * Reemplaza el cuerpo por defecto (ProblemDetail) para mantener el formato de la API.
   */
  @Override
  protected @Nullable ResponseEntity<Object> handleExceptionInternal(
      Exception ex,
      @Nullable Object body,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    String message = "La petición no es válida";
    if (status.is5xxServerError()) {
      log.error("Error interno de Spring MVC:", ex);
      message = INTERNAL_SERVER_ERROR_MESSAGE;
    } else {
      log.warn("Petición rechazada por Spring MVC: {}", ex.getMessage());
    }
    return super.handleExceptionInternal(
        ex, this.buildBody(status, message), headers, status, request);
  }

  // Error global (500)
  @ExceptionHandler(Exception.class)
  public ResponseEntity<Map<String, Object>> handleGlobalException(Exception ex) {
    log.error("Ocurrió un error interno inesperado:", ex);
    return this.buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, INTERNAL_SERVER_ERROR_MESSAGE);
  }

  private ResponseEntity<Map<String, Object>> buildResponse(HttpStatus status, String message) {
    return ResponseEntity.status(status).body(this.buildBody(status, message));
  }

  private Map<String, Object> buildBody(HttpStatusCode status, String message) {
    return Map.of(
        "timestamp", LocalDateTime.now(),
        "status", status.value(),
        "error", HttpStatus.valueOf(status.value()).getReasonPhrase(),
        "message", message);
  }

  private Map<String, Object> buildValidationBody(Map<String, List<String>> fieldErrors) {
    return Map.of(
        "timestamp",
        LocalDateTime.now(),
        "status",
        HttpStatus.BAD_REQUEST.value(),
        "error",
        "Validation error",
        "message",
        "La validación de datos falló",
        "errors",
        fieldErrors);
  }
}
