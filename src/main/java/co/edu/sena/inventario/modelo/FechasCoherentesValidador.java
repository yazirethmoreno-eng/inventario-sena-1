package co.edu.sena.inventario.modelo;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Implementa la regla de {@link FechasCoherentes}: si el producto tiene fecha de
 * vencimiento, esta debe ser posterior a la fecha de ingreso.
 *
 * @author YAZIRETH LLERENA
 */
public class FechasCoherentesValidador implements ConstraintValidator<FechasCoherentes, Producto> {

    @Override
    public boolean isValid(Producto producto, ConstraintValidatorContext contexto) {
        if (producto == null
                || producto.getFechaIngreso() == null
                || producto.getFechaVencimiento() == null) {
            // Si falta alguna fecha, otras validaciones se encargan del error
            return true;
        }
        boolean valido = producto.getFechaVencimiento().isAfter(producto.getFechaIngreso());
        if (!valido) {
            // Asocia el error al campo fechaVencimiento para mostrarlo junto a ese campo
            contexto.disableDefaultConstraintViolation();
            contexto.buildConstraintViolationWithTemplate(contexto.getDefaultConstraintMessageTemplate())
                    .addPropertyNode("fechaVencimiento")
                    .addConstraintViolation();
        }
        return valido;
    }
}
