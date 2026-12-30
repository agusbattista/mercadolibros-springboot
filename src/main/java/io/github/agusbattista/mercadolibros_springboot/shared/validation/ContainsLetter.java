package io.github.agusbattista.mercadolibros_springboot.shared.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/*
 * El texto debe contener al menos una letra de cualquier alfabeto.
 * Los valores nulos o en blanco se consideran válidos: para rechazarlos, combinar con @NotBlank.
 */
@Documented
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ContainsLetterValidator.class)
public @interface ContainsLetter {

  String message() default "Debe contener al menos una letra";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
