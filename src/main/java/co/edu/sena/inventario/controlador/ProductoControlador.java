package co.edu.sena.inventario.controlador;

import co.edu.sena.inventario.modelo.Categoria;
import co.edu.sena.inventario.modelo.Producto;
import co.edu.sena.inventario.servicio.CodigoDuplicadoException;
import co.edu.sena.inventario.servicio.ProductoNoEncontradoException;
import co.edu.sena.inventario.servicio.ProductoServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

/**
 * Controlador web (vistas HTML) del módulo de productos.
 *
 * <p>Atiende las historias de usuario HU-01 a HU-05: registrar, consultar,
 * actualizar, eliminar productos y alertar el stock bajo.</p>
 *
 * @author YAZIRETH LLERENA
 */
@Controller
@RequestMapping("/productos")
public class ProductoControlador {

    private static final String VISTA_FORMULARIO = "productos/formulario";
    private static final String REDIRECCION_LISTA = "redirect:/productos";

    private final ProductoServicio productoServicio;

    public ProductoControlador(ProductoServicio productoServicio) {
        this.productoServicio = productoServicio;
    }

    /**
     * Agrega la lista de categorías a todas las vistas de este controlador.
     */
    @ModelAttribute("categorias")
    public Categoria[] categorias() {
        return Categoria.values();
    }

    /**
     * HU-02: lista los productos con búsqueda por texto y filtro por categoría.
     */
    @GetMapping
    public String listar(@RequestParam(required = false) String texto,
                         @RequestParam(required = false) Categoria categoria,
                         Model modelo) {
        modelo.addAttribute("productos", productoServicio.buscar(texto, categoria));
        modelo.addAttribute("stockBajo", productoServicio.listarStockBajo());
        modelo.addAttribute("valorInventario", productoServicio.calcularValorInventario());
        modelo.addAttribute("texto", texto);
        modelo.addAttribute("categoriaSeleccionada", categoria);
        return "productos/lista";
    }

    /**
     * HU-01: muestra el formulario vacío para registrar un producto.
     */
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model modelo) {
        Producto producto = new Producto();
        producto.setFechaIngreso(LocalDate.now());
        modelo.addAttribute("producto", producto);
        modelo.addAttribute("titulo", "Registrar producto");
        return VISTA_FORMULARIO;
    }

    /**
     * HU-01: recibe el formulario, valida los datos y registra el producto.
     */
    @PostMapping("/nuevo")
    public String registrar(@Valid @ModelAttribute("producto") Producto producto,
                            BindingResult resultado,
                            Model modelo,
                            RedirectAttributes redireccion) {
        if (resultado.hasErrors()) {
            modelo.addAttribute("titulo", "Registrar producto");
            return VISTA_FORMULARIO;
        }
        try {
            productoServicio.registrar(producto);
        } catch (CodigoDuplicadoException e) {
            resultado.rejectValue("codigo", "duplicado", e.getMessage());
            modelo.addAttribute("titulo", "Registrar producto");
            return VISTA_FORMULARIO;
        }
        redireccion.addFlashAttribute("mensajeExito",
                "Producto \"" + producto.getNombre() + "\" registrado correctamente");
        return REDIRECCION_LISTA;
    }

    /**
     * HU-03: muestra el formulario con los datos actuales del producto.
     */
    @GetMapping("/{id}/editar")
    public String mostrarFormularioEditar(@PathVariable Long id, Model modelo) {
        modelo.addAttribute("producto", productoServicio.buscarPorId(id));
        modelo.addAttribute("titulo", "Editar producto");
        return VISTA_FORMULARIO;
    }

    /**
     * HU-03: valida y guarda los cambios de un producto.
     */
    @PostMapping("/{id}/editar")
    public String actualizar(@PathVariable Long id,
                             @Valid @ModelAttribute("producto") Producto producto,
                             BindingResult resultado,
                             Model modelo,
                             RedirectAttributes redireccion) {
        producto.setId(id);
        if (resultado.hasErrors()) {
            modelo.addAttribute("titulo", "Editar producto");
            return VISTA_FORMULARIO;
        }
        try {
            productoServicio.actualizar(id, producto);
        } catch (CodigoDuplicadoException e) {
            resultado.rejectValue("codigo", "duplicado", e.getMessage());
            modelo.addAttribute("titulo", "Editar producto");
            return VISTA_FORMULARIO;
        }
        redireccion.addFlashAttribute("mensajeExito",
                "Producto \"" + producto.getNombre() + "\" actualizado correctamente");
        return REDIRECCION_LISTA;
    }

    /**
     * HU-04: muestra la pantalla de confirmación antes de eliminar.
     */
    @GetMapping("/{id}/eliminar")
    public String confirmarEliminacion(@PathVariable Long id, Model modelo) {
        modelo.addAttribute("producto", productoServicio.buscarPorId(id));
        return "productos/eliminar";
    }

    /**
     * HU-04: elimina el producto confirmado por el usuario.
     */
    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redireccion) {
        Producto producto = productoServicio.buscarPorId(id);
        productoServicio.eliminar(id);
        redireccion.addFlashAttribute("mensajeExito",
                "Producto \"" + producto.getNombre() + "\" eliminado correctamente");
        return REDIRECCION_LISTA;
    }

    /**
     * Muestra una página amigable cuando el producto solicitado no existe.
     */
    @ExceptionHandler(ProductoNoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String manejarNoEncontrado(ProductoNoEncontradoException e, Model modelo) {
        modelo.addAttribute("mensaje", e.getMessage());
        return "error-producto";
    }
}
