package co.edu.sena.inventario.config;

import co.edu.sena.inventario.modelo.Categoria;
import co.edu.sena.inventario.modelo.Producto;
import co.edu.sena.inventario.repositorio.ProductoRepositorio;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Carga productos de ejemplo la primera vez que se ejecuta la aplicación,
 * para poder probarla de inmediato. No se ejecuta en las pruebas automáticas.
 *
 * @author YAZIRETH LLERENA
 */
@Configuration
@Profile("!test")
public class DatosIniciales {

    @Bean
    CommandLineRunner cargarDatos(ProductoRepositorio repositorio) {
        return args -> {
            if (repositorio.count() > 0) {
                return; // ya hay datos, no se duplica nada
            }
            LocalDate hoy = LocalDate.now();
            repositorio.saveAll(List.of(
                    new Producto("ALI-0001", "Arroz Diana 1 kg", Categoria.ALIMENTOS,
                            new BigDecimal("4800"), 40, hoy.minusDays(10), hoy.plusMonths(8),
                            "Arroz blanco de grano largo"),
                    new Producto("BEB-0001", "Gaseosa 1.5 L", Categoria.BEBIDAS,
                            new BigDecimal("5200"), 3, hoy.minusDays(4), hoy.plusMonths(3),
                            "Bebida gaseosa sabor cola"),
                    new Producto("ASE-0001", "Jabón líquido 500 ml", Categoria.ASEO,
                            new BigDecimal("9900"), 18, hoy.minusDays(20), null,
                            "Jabón antibacterial para manos"),
                    new Producto("PAP-0001", "Cuaderno cuadriculado 100 hojas", Categoria.PAPELERIA,
                            new BigDecimal("6500"), 25, hoy.minusDays(30), null, null),
                    new Producto("TEC-0001", "Mouse inalámbrico", Categoria.TECNOLOGIA,
                            new BigDecimal("45000"), 2, hoy.minusDays(2), null,
                            "Mouse óptico con receptor USB")
            ));
        };
    }
}
