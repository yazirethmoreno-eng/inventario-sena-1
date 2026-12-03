package co.edu.sena.inventario.modelo;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Validación personalizada a nivel de clase: la fecha de vencimiento de un
 * producto debe ser posterior a su fecha de ingreso.
 *
 * @author YAZIRETH LLERENA
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = FechasCoherentesValidador.class)
public @interface FechasCoherentes {

    String message() default "La fecha de vencimiento debe ser posterior a la fecha de ingreso";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
