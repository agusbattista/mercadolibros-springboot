package io.github.agusbattista.mercadolibros_springboot.catalog.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Formula;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.ListIndexBase;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "books")
@SQLDelete(sql = "UPDATE books SET deleted = true WHERE id = ?")
@SQLRestriction("deleted = false")
@Getter
@Setter
@NoArgsConstructor
public class Book {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @UuidGenerator(style = UuidGenerator.Style.RANDOM)
  @JdbcTypeCode(SqlTypes.VARCHAR)
  @Column(unique = true, nullable = false, updatable = false)
  private UUID uuid;

  @Column(unique = true, nullable = false)
  private String isbn;

  /*
   * Indica si el libro ha sido eliminado lógicamente.
   * Los libros eliminados no aparecen en consultas normales.
   */
  @Column(nullable = false)
  @Setter(AccessLevel.NONE)
  private boolean deleted = false;

  @Column(nullable = false)
  private String title;

  /*
   * Autores ordenados por importancia: el primero es el principal.
   * Para modificarlos, asignar una lista nueva con setAuthors(). Reordenar la lista
   * existente puede violar la restricción única (book_id, author_id).
   */
  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(
      name = "book_authors",
      joinColumns = @JoinColumn(name = "book_id", nullable = false),
      inverseJoinColumns = @JoinColumn(name = "author_id", nullable = false),
      uniqueConstraints =
          @UniqueConstraint(
              name = "uk_book_authors_book_author",
              columnNames = {"book_id", "author_id"}))
  @OrderColumn(name = "author_order", nullable = false)
  @ListIndexBase(1)
  @BatchSize(size = 50)
  private List<Author> authors = new ArrayList<>();

  /*
   * Nombre del autor principal. No es una columna: se calcula al consultar.
   * Existe para poder ordenar libros por autor sin duplicar filas.
   */
  @Formula(
      """
      (SELECT a.full_name FROM book_authors ba JOIN authors a ON a.id = ba.author_id
       WHERE ba.book_id = id AND ba.author_order = 1)
      """)
  @Setter(AccessLevel.NONE)
  private String mainAuthorName;

  @Column(nullable = false, precision = 10, scale = 2)
  private BigDecimal price;

  @Column(nullable = false, columnDefinition = "TEXT")
  private String description;

  @Column(nullable = false)
  private String publisher;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "genre_id", nullable = false)
  private Genre genre;

  @Column(nullable = false, length = 500)
  private String imageUrl;

  public void markAsDeleted() {
    this.deleted = true;
  }

  public void restore() {
    this.deleted = false;
  }

  /*
   * Bloquea delete() y deleteById(): aunque @SQLDelete evita borrar el libro, Hibernate borra
   * físicamente las filas de book_authors y el libro eliminado perdería sus autores.
   */
  @PreRemove
  private void preventRemoval() {
    throw new UnsupportedOperationException("Para eliminar un libro, usar markAsDeleted()");
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof Book book)) return false;
    return this.getUuid() != null && this.getUuid().equals(book.getUuid());
  }

  @Override
  public int hashCode() {
    return getClass().hashCode();
  }
}
