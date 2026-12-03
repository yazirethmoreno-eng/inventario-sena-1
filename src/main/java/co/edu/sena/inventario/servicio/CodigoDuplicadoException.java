package co.edu.sena.inventario.servicio;

/**
 * Se lanza cuando se intenta registrar o actualizar un producto con un código
 * que ya pertenece a otro producto.
 *
 * @author YAZIRETH LLERENA
 */
public class CodigoDuplicadoException extends RuntimeException {

    public CodigoDuplicadoException(String codigo) {
        super("Ya existe un producto con el código " + codigo);
    }
}
