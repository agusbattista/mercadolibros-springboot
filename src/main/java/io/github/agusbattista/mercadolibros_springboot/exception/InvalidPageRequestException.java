package io.github.agusbattista.mercadolibros_springboot.exception;

public class InvalidPageRequestException extends RuntimeException {
  public InvalidPageRequestException(String message) {
    super(message);
  }
}
