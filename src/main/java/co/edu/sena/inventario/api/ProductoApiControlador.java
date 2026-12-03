package co.edu.sena.inventario.api;

import co.edu.sena.inventario.modelo.Categoria;
import co.edu.sena.inventario.modelo.Producto;
import co.edu.sena.inventario.servicio.ProductoServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * API REST del módulo de productos (HU-06).
 *
 * <p>Expone las mismas operaciones de la aplicación web en formato JSON para que
 * una aplicación móvil (Android, iOS, Flutter, etc.) u otro sistema las consuma.</p>
 *
 * <ul>
 *   <li>GET    /api/productos             - listar / buscar</li>
 *   <li>GET    /api/productos/{id}        - consultar uno</li>
 *   <li>GET    /api/productos/stock-bajo  - productos con stock bajo</li>
 *   <li>POST   /api/productos             - registrar</li>
 *   <li>PUT    /api/productos/{id}        - actualizar</li>
 *   <li>DELETE /api/productos/{id}        - eliminar</li>
 * </ul>
 *
 * @author YAZIRETH LLERENA
 */
@RestController
@RequestMapping("/api/productos")
@CrossOrigin // permite el consumo desde aplicaciones móviles o front-end en otro origen
public class ProductoApiControlador {

    private final ProductoServicio productoServicio;

    public ProductoApiControlador(ProductoServicio productoServicio) {
        this.productoServicio = productoServicio;
    }

    @GetMapping
    public List<Producto> listar(@RequestParam(required = false) String texto,
                                 @RequestParam(required = false) Categoria categoria) {
        return productoServicio.buscar(texto, categoria);
    }

    @GetMapping("/{id}")
    public Producto consultar(@PathVariable Long id) {
        return productoServicio.buscarPorId(id);
    }

    @GetMapping("/stock-bajo")
    public List<Producto> listarStockBajo() {
        return productoServicio.listarStockBajo();
    }

    @PostMapping
    public ResponseEntity<Producto> registrar(@Valid @RequestBody Producto producto) {
        Producto creado = productoServicio.registrar(producto);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creado.getId()).toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    @PutMapping("/{id}")
    public Producto actualizar(@PathVariable Long id, @Valid @RequestBody Producto producto) {
        return productoServicio.actualizar(id, producto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productoServicio.eliminar(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
