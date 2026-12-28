package io.github.agusbattista.mercadolibros_springboot.catalog.model;

import io.github.agusbattista.mercadolibros_springboot.catalog.utils.StringFormatter;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.PreRemove;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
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
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Book {

  public static final int MAX_TITLE_LENGTH = 255;
  public static final int MAX_PRICE_INTEGER_DIGITS = 8;
  public static final int MAX_PRICE_DECIMAL_DIGITS = 2;
  public static final int MIN_DESCRIPTION_LENGTH = 20;
  public static final int MAX_DESCRIPTION_LENGTH = 5000;
  public static final int MAX_PUBLISHER_LENGTH = 255;
  public static final int MAX_IMAGE_URL_LENGTH = 500;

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
  private boolean deleted = false;

  @Column(nullable = false, length = MAX_TITLE_LENGTH)
  private String title;

  // Autores ordenados por importancia: el primero es el principal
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
  private List<Author> authors;

  /*
   * Nombre del autor principal. No es una columna: se calcula al consultar.
   * Existe para poder ordenar libros por autor sin duplicar filas.
   */
  @Formula(
      """
      (SELECT a.full_name FROM book_authors ba JOIN authors a ON a.id = ba.author_id
       WHERE ba.book_id = id AND ba.author_order = 1)
      """)
  private String mainAuthorName;

  @Column(
      nullable = false,
      precision = MAX_PRICE_INTEGER_DIGITS + MAX_PRICE_DECIMAL_DIGITS,
      scale = MAX_PRICE_DECIMAL_DIGITS)
  private BigDecimal price;

  @Column(nullable = false, columnDefinition = "TEXT")
  private String description;

  @Column(nullable = false, length = MAX_PUBLISHER_LENGTH)
  private String publisher;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "genre_id", nullable = false)
  private Genre genre;

  @Column(nullable = false, length = MAX_IMAGE_URL_LENGTH)
  private String imageUrl;

  @Builder
  private Book(
      String isbn,
      String title,
      List<Author> authors,
      BigDecimal price,
      String description,
      String publisher,
      Genre genre,
      String imageUrl) {
    this.assignIsbn(isbn);
    this.assignTitle(title);
    this.assignAuthors(authors);
    this.assignPrice(price);
    this.assignDescription(description);
    this.assignPublisher(publisher);
    this.assignGenre(genre);
    this.assignImageUrl(imageUrl);
  }

  public List<Author> getAuthors() {
    return Collections.unmodifiableList(this.authors);
  }

  public void changeIsbn(String newIsbn) {
    this.assignIsbn(newIsbn);
  }

  public void changeTitle(String newTitle) {
    this.assignTitle(newTitle);
  }

  public void replaceAuthors(List<Author> newAuthors) {
    if (!this.authors.equals(newAuthors)) {
      this.assignAuthors(newAuthors);
    }
  }

  public void changePrice(BigDecimal newPrice) {
    this.assignPrice(newPrice);
  }

  public void changeDescription(String newDescription) {
    this.assignDescription(newDescription);
  }

  public void changePublisher(String newPublisher) {
    this.assignPublisher(newPublisher);
  }

  public void changeGenre(Genre newGenre) {
    this.assignGenre(newGenre);
  }

  public void changeImageUrl(String newImageUrl) {
    this.assignImageUrl(newImageUrl);
  }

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

  private void assignIsbn(String rawIsbn) {
    String strippedIsbn = this.stripOrEmpty(rawIsbn);
    if (strippedIsbn.isEmpty()) {
      throw new IllegalArgumentException("El ISBN es obligatorio");
    }
    this.isbn = strippedIsbn;
  }

  private void assignTitle(String rawTitle) {
    String normalizedTitle = StringFormatter.normalizeSpaces(rawTitle);
    this.validateTitle(normalizedTitle);
    this.title = normalizedTitle;
  }

  private void assignAuthors(List<Author> newAuthors) {
    this.validateAuthors(newAuthors);
    this.authors = new ArrayList<>(newAuthors);
  }

  private void assignPrice(BigDecimal newPrice) {
    this.validatePrice(newPrice);
    this.price = newPrice;
  }

  private void assignDescription(String rawDescription) {
    String strippedDescription = this.stripOrEmpty(rawDescription);
    this.validateDescription(strippedDescription);
    this.description = strippedDescription;
  }

  private void assignPublisher(String rawPublisher) {
    String normalizedPublisher = StringFormatter.normalizeSpaces(rawPublisher);
    this.validatePublisher(normalizedPublisher);
    this.publisher = normalizedPublisher;
  }

  private void assignGenre(Genre newGenre) {
    if (newGenre == null) {
      throw new IllegalArgumentException("El género es obligatorio");
    }
    this.genre = newGenre;
  }

  private void assignImageUrl(String rawImageUrl) {
    String strippedImageUrl = this.stripOrEmpty(rawImageUrl);
    this.validateImageUrl(strippedImageUrl);
    this.imageUrl = strippedImageUrl;
  }

  private String stripOrEmpty(String text) {
    return text == null ? "" : text.strip();
  }

  private void validateTitle(String title) {
    if (title.isBlank()) {
      throw new IllegalArgumentException("El título es obligatorio");
    }
    if (title.length() > MAX_TITLE_LENGTH) {
      throw new IllegalArgumentException(
          "El título no puede superar los " + MAX_TITLE_LENGTH + " caracteres");
    }
  }

  private void validateAuthors(List<Author> authors) {
    if (authors == null || authors.isEmpty()) {
      throw new IllegalArgumentException("El libro debe tener al menos un autor");
    }
    if (authors.stream().anyMatch(Objects::isNull)) {
      throw new IllegalArgumentException("Los autores del libro no pueden ser nulos");
    }
    if (authors.stream().distinct().count() < authors.size()) {
      throw new IllegalArgumentException("No se puede repetir un autor en el mismo libro");
    }
  }

  private void validatePrice(BigDecimal price) {
    if (price == null) {
      throw new IllegalArgumentException("El precio es obligatorio");
    }
    if (price.signum() < 0) {
      throw new IllegalArgumentException("El precio debe ser mayor o igual a cero");
    }
    int integerDigits = price.precision() - price.scale();
    if (integerDigits > MAX_PRICE_INTEGER_DIGITS || price.scale() > MAX_PRICE_DECIMAL_DIGITS) {
      throw new IllegalArgumentException(
          "El precio admite hasta "
              + MAX_PRICE_INTEGER_DIGITS
              + " dígitos enteros y "
              + MAX_PRICE_DECIMAL_DIGITS
              + " decimales");
    }
  }

  private void validateDescription(String description) {
    if (description.isBlank()) {
      throw new IllegalArgumentException("La descripción es obligatoria");
    }
    if (description.length() < MIN_DESCRIPTION_LENGTH
        || description.length() > MAX_DESCRIPTION_LENGTH) {
      throw new IllegalArgumentException(
          "La descripción debe tener entre "
              + MIN_DESCRIPTION_LENGTH
              + " y "
              + MAX_DESCRIPTION_LENGTH
              + " caracteres");
    }
  }

  private void validatePublisher(String publisher) {
    if (publisher.isBlank()) {
      throw new IllegalArgumentException("La editorial es obligatoria");
    }
    if (publisher.length() > MAX_PUBLISHER_LENGTH) {
      throw new IllegalArgumentException(
          "La editorial no puede superar los " + MAX_PUBLISHER_LENGTH + " caracteres");
    }
  }

  private void validateImageUrl(String imageUrl) {
    if (imageUrl.isBlank()) {
      throw new IllegalArgumentException("La URL de la imagen es obligatoria");
    }
    if (imageUrl.length() > MAX_IMAGE_URL_LENGTH) {
      throw new IllegalArgumentException(
          "La URL de la imagen no puede superar los " + MAX_IMAGE_URL_LENGTH + " caracteres");
    }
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
