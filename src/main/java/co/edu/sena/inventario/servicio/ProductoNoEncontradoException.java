package co.edu.sena.inventario.servicio;

/**
 * Se lanza cuando se busca un producto por id y no existe.
 *
 * @author YAZIRETH LLERENA
 */
public class ProductoNoEncontradoException extends RuntimeException {

    public ProductoNoEncontradoException(Long id) {
        super("No existe un producto con id " + id);
    }
}
