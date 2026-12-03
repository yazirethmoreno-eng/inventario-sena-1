package co.edu.sena.inventario.controlador;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Redirige la raíz del sitio al listado de productos.
 *
 * @author YAZIRETH LLERENA
 */
@Controller
public class InicioControlador {

    @GetMapping("/")
    public String inicio() {
        return "redirect:/productos";
    }
}
