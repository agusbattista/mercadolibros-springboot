package io.github.agusbattista.mercadolibros_springboot.catalog.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/*
 * El nombre debe tener al menos una letra latina, con la misma regla que Genre.
 * Los valores nulos o en blanco se consideran válidos: para rechazarlos, combinar con @NotBlank.
 */
@Documented
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidGenreNameValidator.class)
public @interface ValidGenreName {

  String message() default
      "El nombre del género debe contener al menos una letra del alfabeto latino";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
