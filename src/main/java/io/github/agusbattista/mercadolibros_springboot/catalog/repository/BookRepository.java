package io.github.agusbattista.mercadolibros_springboot.catalog.repository;

import io.github.agusbattista.mercadolibros_springboot.catalog.model.Book;
import io.github.agusbattista.mercadolibros_springboot.catalog.model.Isbn;
import java.util.Optional;
import java.util.UUID;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Long> {

  @Override
  @NonNull
  @EntityGraph(attributePaths = {"genre"})
  Page<Book> findAll(@NonNull Pageable pageable);

  @EntityGraph(attributePaths = {"genre"})
  Optional<Book> findByUuid(UUID uuid);

  @EntityGraph(attributePaths = {"genre"})
  Optional<Book> findByIsbn(Isbn isbn);

  @EntityGraph(attributePaths = {"genre"})
  @Query(
      """
      SELECT b FROM Book b WHERE
      (:title IS NULL OR LOWER(b.title)
        LIKE LOWER(CONCAT('%', :#{escape(#title ?: '')}, '%')) ESCAPE :#{escapeCharacter()}) AND
      (:authors IS NULL OR EXISTS (
        SELECT 1 FROM b.authors a WHERE LOWER(a.fullName)
          LIKE LOWER(CONCAT('%', :#{escape(#authors ?: '')}, '%')) ESCAPE :#{escapeCharacter()})) AND
      (:genre IS NULL OR (b.genre.name) = (:genre)) AND
      (:publisher IS NULL OR LOWER(b.publisher)
        LIKE LOWER(CONCAT('%', :#{escape(#publisher ?: '')}, '%')) ESCAPE :#{escapeCharacter()})
      """)
  Page<Book> findBooksByCriteria(
      @Param("title") String title,
      @Param("authors") String authors,
      @Param("genre") String genre,
      @Param("publisher") String publisher,
      Pageable pageable);

  /*  mainAuthorName es un @Formula y SELECT * no lo incluye. Va en NULL porque solo sirve para
  ordenar */
  @Query(
      value = "SELECT b.*, NULL AS mainAuthorName FROM books b WHERE b.isbn = :isbn",
      nativeQuery = true)
  Optional<Book> findByIsbnIncludingDeleted(@Param("isbn") String isbn);

  @Query(value = "SELECT COUNT(*) FROM books", nativeQuery = true)
  long countAllIncludingDeleted();

  @Query(value = "SELECT COUNT(*) FROM books WHERE genre_id = :genreId", nativeQuery = true)
  long countByGenreIdIncludingDeleted(@Param("genreId") Long genreId);

  @Query(
      value = "SELECT COUNT(*) FROM book_authors WHERE author_id = :authorId",
      nativeQuery = true)
  long countByAuthorIdIncludingDeleted(@Param("authorId") Long authorId);
}
