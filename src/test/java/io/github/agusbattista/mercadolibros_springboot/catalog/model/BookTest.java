package io.github.agusbattista.mercadolibros_springboot.catalog.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class BookTest {

  @Test
  void markAsDeleted_WhenBookIsActive_ShouldMarkAsDeleted() {
    Book book = new Book();

    book.markAsDeleted();

    assertThat(book.isDeleted()).isTrue();
  }

  @Test
  void restore_WhenBookIsDeleted_ShouldMarkAsNotDeleted() {
    Book book = new Book();
    book.markAsDeleted();

    book.restore();

    assertThat(book.isDeleted()).isFalse();
  }
}
