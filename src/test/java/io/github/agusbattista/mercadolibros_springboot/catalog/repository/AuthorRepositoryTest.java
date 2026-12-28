package io.github.agusbattista.mercadolibros_springboot.catalog.repository;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.agusbattista.mercadolibros_springboot.catalog.model.Author;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

@DataJpaTest
class AuthorRepositoryTest {

  @Autowired private AuthorRepository authorRepository;

  @Autowired private TestEntityManager entityManager;

  private Author author1;
  private Author author2;
  private Author author3;

  @BeforeEach
  void setUp() {
    author1 =
        entityManager.persist(
            new Author(
                "Gabriel García Márquez",
                "Premio Nobel de Literatura en 1982. Colombiano y escritor."));

    author2 =
        entityManager.persist(
            new Author(
                "Julio Cortázar",
                "Escritor argentino, uno de los autores más innovadores de su tiempo."));

    author3 =
        entityManager.persist(
            new Author("Jorge Luis Borges", "Escritor, poeta, ensayista y traductor argentino."));

    entityManager.flush();
  }

  @Test
  void findByUuidIncludingDeleted_WhenAuthorIsDeleted_ShouldReturnAuthor() {
    entityManager.remove(author1);
    entityManager.flush();

    Optional<Author> found =
        authorRepository.findByUuidIncludingDeleted(author1.getUuid().toString());

    assertThat(found).isPresent();
    assertThat(found.get().getUuid()).isEqualTo(author1.getUuid());
    assertThat(found.get().isDeleted()).isTrue();
  }

  @Test
  void findByUuidIncludingDeleted_WhenAuthorExistsAndNotDeleted_ShouldReturnAuthor() {
    Optional<Author> found =
        authorRepository.findByUuidIncludingDeleted(author1.getUuid().toString());

    assertThat(found).isPresent();
    assertThat(found.get().getUuid()).isEqualTo(author1.getUuid());
    assertThat(found.get().isDeleted()).isFalse();
  }

  @Test
  void findByUuidIncludingDeleted_WhenAuthorNotExists_ShouldReturnEmptyOptional() {
    Optional<Author> found =
        authorRepository.findByUuidIncludingDeleted(UUID.randomUUID().toString());
    assertThat(found).isEmpty();
  }

  @Test
  void countAllIncludingDeleted_WhenNotExistsDeletedAuthors_ShouldReturnThree() {
    long count = authorRepository.countAllIncludingDeleted();

    assertThat(count).isEqualTo(3);
  }

  @Test
  void countAllIncludingDeleted_WhenOneAuthorIsSoftDeleted_ShouldReturnThree() {
    entityManager.remove(author1);
    entityManager.flush();

    long count = authorRepository.countAllIncludingDeleted();

    assertThat(count).isEqualTo(3);
  }

  @Test
  void countAllIncludingDeleted_WhenNoAuthors_ShouldReturnZero() {
    entityManager.getEntityManager().createQuery("DELETE FROM Author").executeUpdate();
    entityManager.flush();

    long count = authorRepository.countAllIncludingDeleted();

    assertThat(count).isZero();
  }
}
