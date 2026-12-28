package io.github.agusbattista.mercadolibros_springboot.catalog.validation;

import io.github.agusbattista.mercadolibros_springboot.catalog.model.Book;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.ReportAsSingleViolation;
import jakarta.validation.constraints.Pattern;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.hibernate.validator.constraints.ISBN;

/*
 * ISBN-10 o ISBN-13 ya normalizado, con las mismas reglas que Book.
 * @ISBN verifica el último dígito, pero ignora los caracteres inválidos y no revisa el prefijo. De
 * eso se ocupa @Pattern.
 * Los valores nulos se consideran válidos: para rechazarlos, combinar con @NotNull.
 */
@Documented
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = {})
@ISBN(type = ISBN.Type.ANY)
@Pattern(regexp = Book.ISBN_REGEX)
@ReportAsSingleViolation
public @interface ValidIsbn {

  String message() default "El formato del ISBN no es válido";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
