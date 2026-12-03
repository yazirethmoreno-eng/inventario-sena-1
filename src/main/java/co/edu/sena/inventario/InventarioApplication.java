package co.edu.sena.inventario;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal del Sistema de Gestión de Inventario.
 *
 * <p>Arranca la aplicación con un servidor Tomcat embebido, por lo que el sistema
 * funciona como aplicación <b>stand-alone</b> (un solo JAR ejecutable), como
 * aplicación <b>web</b> (vistas Thymeleaf) y como backend para <b>móvil</b>
 * (API REST en formato JSON y vistas adaptables a pantallas pequeñas).</p>
 *
 * @author YAZIRETH LLERENA
 * @version 1.0.0
 */
@SpringBootApplication
public class InventarioApplication {

    /**
     * Punto de entrada de la aplicación.
     *
     * @param args argumentos de la línea de comandos
     */
    public static void main(String[] args) {
        SpringApplication.run(InventarioApplication.class, args);
    }
}
