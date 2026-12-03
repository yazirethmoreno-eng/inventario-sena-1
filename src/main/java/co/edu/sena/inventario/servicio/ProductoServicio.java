package co.edu.sena.inventario.servicio;

import co.edu.sena.inventario.modelo.Categoria;
import co.edu.sena.inventario.modelo.Producto;
import co.edu.sena.inventario.repositorio.ProductoRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Lógica de negocio del módulo de productos.
 *
 * <p>Centraliza las reglas que no se pueden expresar con anotaciones, como la
 * unicidad del código, y la usan tanto el controlador web como la API REST.</p>
 *
 * @author YAZIRETH LLERENA
 */
@Service
@Transactional
public class ProductoServicio {

    private final ProductoRepositorio productoRepositorio;

    /**
     * Inyección de dependencias por constructor.
     */
    public ProductoServicio(ProductoRepositorio productoRepositorio) {
        this.productoRepositorio = productoRepositorio;
    }

    /**
     * Lista los productos aplicando un filtro opcional por texto y categoría.
     *
     * @param texto     parte del nombre o del código (null o vacío = todos)
     * @param categoria categoría a filtrar (null = todas)
     * @return lista de productos ordenada por nombre
     */
    @Transactional(readOnly = true)
    public List<Producto> buscar(String texto, Categoria categoria) {
        String textoLimpio = texto == null ? "" : texto.trim();
        return productoRepositorio.buscar(textoLimpio, categoria);
    }

    /**
     * Busca un producto por su identificador.
     *
     * @throws ProductoNoEncontradoException si no existe
     */
    @Transactional(readOnly = true)
    public Producto buscarPorId(Long id) {
        return productoRepositorio.findById(id)
                .orElseThrow(() -> new ProductoNoEncontradoException(id));
    }

    /**
     * Registra un producto nuevo.
     *
     * @throws CodigoDuplicadoException si el código ya está registrado
     */
    public Producto registrar(Producto producto) {
        normalizar(producto);
        if (productoRepositorio.existsByCodigoIgnoreCase(producto.getCodigo())) {
            throw new CodigoDuplicadoException(producto.getCodigo());
        }
        producto.setId(null); // garantiza que se cree un registro nuevo
        return productoRepositorio.save(producto);
    }

    /**
     * Actualiza los datos de un producto existente.
     *
     * @throws ProductoNoEncontradoException si el producto no existe
     * @throws CodigoDuplicadoException      si el nuevo código pertenece a otro producto
     */
    public Producto actualizar(Long id, Producto datos) {
        Producto existente = buscarPorId(id);
        normalizar(datos);
        if (productoRepositorio.existsByCodigoIgnoreCaseAndIdNot(datos.getCodigo(), id)) {
            throw new CodigoDuplicadoException(datos.getCodigo());
        }
        existente.setCodigo(datos.getCodigo());
        existente.setNombre(datos.getNombre());
        existente.setCategoria(datos.getCategoria());
        existente.setPrecio(datos.getPrecio());
        existente.setCantidad(datos.getCantidad());
        existente.setFechaIngreso(datos.getFechaIngreso());
        existente.setFechaVencimiento(datos.getFechaVencimiento());
        existente.setDescripcion(datos.getDescripcion());
        return productoRepositorio.save(existente);
    }

    /**
     * Elimina un producto por su identificador.
     *
     * @throws ProductoNoEncontradoException si el producto no existe
     */
    public void eliminar(Long id) {
        Producto producto = buscarPorId(id);
        productoRepositorio.delete(producto);
    }

    /**
     * Lista los productos con stock bajo (cantidad menor o igual a {@link Producto#STOCK_MINIMO}).
     */
    @Transactional(readOnly = true)
    public List<Producto> listarStockBajo() {
        return productoRepositorio.findByCantidadLessThanEqualOrderByCantidadAsc(Producto.STOCK_MINIMO);
    }

    /**
     * Calcula el valor total del inventario (suma de precio x cantidad).
     */
    @Transactional(readOnly = true)
    public BigDecimal calcularValorInventario() {
        return productoRepositorio.findAll().stream()
                .map(Producto::getValorTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Limpia espacios sobrantes y pasa el código a mayúsculas antes de guardar.
     */
    private void normalizar(Producto producto) {
        if (producto.getCodigo() != null) {
            producto.setCodigo(producto.getCodigo().trim().toUpperCase());
        }
        if (producto.getNombre() != null) {
            producto.setNombre(producto.getNombre().trim().replaceAll("\\s+", " "));
        }
        if (producto.getDescripcion() != null) {
            String descripcion = producto.getDescripcion().trim();
            producto.setDescripcion(descripcion.isEmpty() ? null : descripcion);
        }
    }
}
