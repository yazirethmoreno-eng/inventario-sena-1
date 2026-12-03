package co.edu.sena.inventario.repositorio;

import co.edu.sena.inventario.modelo.Categoria;
import co.edu.sena.inventario.modelo.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Acceso a datos de la tabla productos mediante Spring Data JPA.
 *
 * <p>Las operaciones básicas (guardar, buscar por id, listar, eliminar) las
 * hereda de {@link JpaRepository}.</p>
 *
 * @author YAZIRETH LLERENA
 */
@Repository
public interface ProductoRepositorio extends JpaRepository<Producto, Long> {

    /**
     * Verifica si ya existe un producto con el código dado (sin importar mayúsculas).
     */
    boolean existsByCodigoIgnoreCase(String codigo);

    /**
     * Verifica si otro producto distinto al indicado ya usa el código.
     * Se usa al actualizar para permitir conservar el mismo código.
     */
    boolean existsByCodigoIgnoreCaseAndIdNot(String codigo, Long id);

    /**
     * Busca productos cuyo nombre o código contengan el texto y, opcionalmente,
     * que pertenezcan a una categoría.
     *
     * @param texto     texto a buscar (puede ser vacío)
     * @param categoria categoría a filtrar (puede ser null)
     * @return productos ordenados por nombre
     */
    @Query("""
            SELECT p FROM Producto p
            WHERE (LOWER(p.nombre) LIKE LOWER(CONCAT('%', :texto, '%'))
                   OR LOWER(p.codigo) LIKE LOWER(CONCAT('%', :texto, '%')))
              AND (:categoria IS NULL OR p.categoria = :categoria)
            ORDER BY p.nombre
            """)
    List<Producto> buscar(@Param("texto") String texto, @Param("categoria") Categoria categoria);

    /**
     * Lista los productos con cantidad menor o igual al límite indicado.
     */
    List<Producto> findByCantidadLessThanEqualOrderByCantidadAsc(Integer limite);
}
