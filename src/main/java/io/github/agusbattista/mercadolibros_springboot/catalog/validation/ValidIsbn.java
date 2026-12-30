package io.github.agusbattista.mercadolibros_springboot.catalog.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/*
 * El texto debe ser un ISBN-10 o ISBN-13 correcto, con las mismas reglas que Isbn.
 * Los valores nulos se consideran válidos: para rechazarlos, combinar con @NotNull.
 */
@Documented
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidIsbnValidator.class)
public @interface ValidIsbn {

  String message() default "El formato del ISBN no es válido";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
