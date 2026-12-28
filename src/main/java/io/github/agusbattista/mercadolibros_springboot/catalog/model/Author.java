package io.github.agusbattista.mercadolibros_springboot.catalog.model;

import io.github.agusbattista.mercadolibros_springboot.catalog.utils.StringFormatter;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "authors")
@SQLDelete(sql = "UPDATE authors SET deleted = true WHERE id = ?")
@SQLRestriction("deleted = false")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Author {

  public static final int MAX_FULL_NAME_LENGTH = 255;
  public static final int MIN_BIOGRAPHY_LENGTH = 20;
  public static final int MAX_BIOGRAPHY_LENGTH = 5000;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @UuidGenerator(style = UuidGenerator.Style.RANDOM)
  @JdbcTypeCode(SqlTypes.VARCHAR)
  @Column(unique = true, nullable = false, updatable = false)
  private UUID uuid;

  /*
   * Indica si el autor ha sido eliminado lógicamente.
   * Los autores eliminados no aparecen en consultas normales.
   */
  @Column(nullable = false)
  private boolean deleted = false;

  @Column(nullable = false, length = MAX_FULL_NAME_LENGTH)
  private String fullName;

  @Column(nullable = false, columnDefinition = "TEXT")
  private String biography;

  public Author(String fullName, String biography) {
    this.assignFullName(fullName);
    this.assignBiography(biography);
  }

  public void rename(String newFullName) {
    this.assignFullName(newFullName);
  }

  public void changeBiography(String newBiography) {
    this.assignBiography(newBiography);
  }

  public void restore() {
    this.deleted = false;
  }

  private void assignFullName(String rawFullName) {
    String normalizedFullName = StringFormatter.normalizeSpaces(rawFullName);
    this.validateFullName(normalizedFullName);
    this.fullName = normalizedFullName;
  }

  private void assignBiography(String rawBiography) {
    String strippedBiography = rawBiography == null ? "" : rawBiography.strip();
    this.validateBiography(strippedBiography);
    this.biography = strippedBiography;
  }

  private void validateFullName(String fullName) {
    if (fullName.isBlank()) {
      throw new IllegalArgumentException("El nombre del autor es obligatorio");
    }
    if (fullName.codePoints().noneMatch(Character::isLetter)) {
      throw new IllegalArgumentException("El nombre del autor debe contener al menos una letra");
    }
    if (fullName.length() > MAX_FULL_NAME_LENGTH) {
      throw new IllegalArgumentException(
          "El nombre del autor no puede superar los " + MAX_FULL_NAME_LENGTH + " caracteres");
    }
  }

  private void validateBiography(String biography) {
    if (biography.isBlank()) {
      throw new IllegalArgumentException("Se requiere una breve biografía del autor");
    }
    if (biography.length() < MIN_BIOGRAPHY_LENGTH || biography.length() > MAX_BIOGRAPHY_LENGTH) {
      throw new IllegalArgumentException(
          "La biografía debe tener entre "
              + MIN_BIOGRAPHY_LENGTH
              + " y "
              + MAX_BIOGRAPHY_LENGTH
              + " caracteres");
    }
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof Author author)) return false;
    return this.getUuid() != null && this.getUuid().equals(author.getUuid());
  }

  @Override
  public int hashCode() {
    return getClass().hashCode();
  }
}
