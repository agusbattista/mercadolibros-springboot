package io.github.agusbattista.mercadolibros_springboot.shared.exception;

public class InvalidPageRequestException extends RuntimeException {
  public InvalidPageRequestException(String message) {
    super(message);
  }
}
