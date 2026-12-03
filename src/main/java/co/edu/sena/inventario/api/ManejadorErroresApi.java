package co.edu.sena.inventario.api;

import co.edu.sena.inventario.servicio.CodigoDuplicadoException;
import co.edu.sena.inventario.servicio.ProductoNoEncontradoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Convierte los errores de la API REST en respuestas JSON claras para el cliente
 * móvil, con el código HTTP adecuado.
 *
 * @author YAZIRETH LLERENA
 */
@RestControllerAdvice(assignableTypes = ProductoApiControlador.class)
public class ManejadorErroresApi {

    /** 400: datos que no cumplen las validaciones. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> manejarValidacion(MethodArgumentNotValidException e) {
        Map<String, String> errores = new LinkedHashMap<>();
        for (FieldError error : e.getBindingResult().getFieldErrors()) {
            errores.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        return construir(HttpStatus.BAD_REQUEST, "Datos inválidos", errores);
    }

    /** 400: JSON mal formado o con tipos incorrectos (por ejemplo, texto en el precio). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> manejarJsonInvalido(HttpMessageNotReadableException e) {
        return construir(HttpStatus.BAD_REQUEST,
                "El cuerpo de la petición no es un JSON válido o tiene tipos de dato incorrectos", null);
    }

    /** 404: el producto no existe. */
    @ExceptionHandler(ProductoNoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> manejarNoEncontrado(ProductoNoEncontradoException e) {
        return construir(HttpStatus.NOT_FOUND, e.getMessage(), null);
    }

    /** 409: código repetido. */
    @ExceptionHandler(CodigoDuplicadoException.class)
    public ResponseEntity<Map<String, Object>> manejarDuplicado(CodigoDuplicadoException e) {
        return construir(HttpStatus.CONFLICT, e.getMessage(), null);
    }

    private ResponseEntity<Map<String, Object>> construir(HttpStatus estado, String mensaje,
                                                          Map<String, String> errores) {
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("fecha", LocalDateTime.now().toString());
        cuerpo.put("estado", estado.value());
        cuerpo.put("mensaje", mensaje);
        if (errores != null) {
            cuerpo.put("errores", errores);
        }
        return ResponseEntity.status(estado).body(cuerpo);
    }
}
