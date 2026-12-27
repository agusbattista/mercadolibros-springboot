package io.github.agusbattista.mercadolibros_springboot.catalog.model;

import io.github.agusbattista.mercadolibros_springboot.catalog.utils.StringFormatter;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "genres")
@SQLDelete(sql = "UPDATE genres SET deleted = true WHERE id = ?")
@SQLRestriction("deleted = false")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Genre {

  public static final int MAX_NAME_LENGTH = 100;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // Se genera a partir del nombre. Solo cambia junto con él, mediante rename()
  @Column(unique = true, nullable = false, length = MAX_NAME_LENGTH)
  private String code;

  @Column(unique = true, nullable = false, length = MAX_NAME_LENGTH)
  private String name;

  /*
   * Indica si el género ha sido eliminado lógicamente.
   * Los géneros eliminados no aparecen en consultas normales.
   */
  @Column(nullable = false)
  @Setter
  private boolean deleted = false;

  public Genre(String name) {
    this.assignNameAndCode(name);
  }

  public void rename(String newName) {
    this.assignNameAndCode(newName);
  }

  private void assignNameAndCode(String rawName) {
    String formattedName = StringFormatter.formatName(rawName);
    this.validateName(formattedName);
    String generatedCode = StringFormatter.generateCode(formattedName);
    // El código solo conserva letras latinas y números: un nombre en otro alfabeto lo deja vacío
    if (generatedCode.isEmpty()) {
      throw new IllegalArgumentException(
          "El nombre del género debe contener letras del alfabeto latino");
    }
    this.name = formattedName;
    this.code = generatedCode;
  }

  private void validateName(String name) {
    if (name.isBlank()) {
      throw new IllegalArgumentException("El nombre del género es obligatorio");
    }
    if (name.codePoints().noneMatch(Character::isLetter)) {
      throw new IllegalArgumentException("El nombre del género debe contener al menos una letra");
    }
    if (name.length() > MAX_NAME_LENGTH) {
      throw new IllegalArgumentException(
          "El nombre del género no puede superar los " + MAX_NAME_LENGTH + " caracteres");
    }
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof Genre genre)) return false;
    return this.getCode() != null && this.getCode().equals(genre.getCode());
  }

  @Override
  public int hashCode() {
    return getClass().hashCode();
  }
}
