package io.github.agusbattista.mercadolibros_springboot.shared.exception;

public class DuplicateResourceException extends RuntimeException {
  public DuplicateResourceException(String message) {
    super(message);
  }
}
