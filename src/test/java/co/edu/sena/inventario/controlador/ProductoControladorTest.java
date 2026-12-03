package co.edu.sena.inventario.controlador;

import co.edu.sena.inventario.modelo.Categoria;
import co.edu.sena.inventario.modelo.Producto;
import co.edu.sena.inventario.repositorio.ProductoRepositorio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Pruebas de integración de la aplicación web (formularios HTML) con MockMvc
 * y base de datos H2 en memoria. Simulan lo que hace el usuario en el navegador.
 *
 * @author YAZIRETH LLERENA
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Aplicación web de productos")
class ProductoControladorTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ProductoRepositorio repositorio;

    private Producto existente;

    @BeforeEach
    void preparar() {
        repositorio.deleteAll();
        existente = repositorio.save(new Producto("ALI-0001", "Arroz Diana", Categoria.ALIMENTOS,
                new BigDecimal("4800"), 40, LocalDate.now().minusDays(3), null, null));
        repositorio.save(new Producto("BEB-0001", "Gaseosa", Categoria.BEBIDAS,
                new BigDecimal("5200"), 3, LocalDate.now().minusDays(1), null, null));
    }

    @Test
    @DisplayName("HU-02: el listado muestra los productos y la alerta de stock bajo")
    void listaProductos() throws Exception {
        mvc.perform(get("/productos"))
                .andExpect(status().isOk())
                .andExpect(view().name("productos/lista"))
                .andExpect(content().string(containsString("Arroz Diana")))
                .andExpect(content().string(containsString("Stock bajo")))
                .andExpect(content().string(containsString("Gaseosa (3)")));
    }

    @Test
    @DisplayName("HU-02: la búsqueda por texto filtra los resultados")
    void buscaPorTexto() throws Exception {
        mvc.perform(get("/productos").param("texto", "arroz"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("productos",
                        org.hamcrest.Matchers.hasSize(1)));
    }

    @Test
    @DisplayName("HU-02: el filtro por categoría funciona")
    void filtraPorCategoria() throws Exception {
        mvc.perform(get("/productos").param("categoria", "BEBIDAS"))
                .andExpect(model().attribute("productos", org.hamcrest.Matchers.hasSize(1)));
    }

    @Test
    @DisplayName("HU-01: registra un producto válido y redirige con mensaje de éxito")
    void registraProductoValido() throws Exception {
        mvc.perform(post("/productos/nuevo")
                        .param("codigo", "ASE-0001")
                        .param("nombre", "Jabón líquido")
                        .param("categoria", "ASEO")
                        .param("precio", "9900")
                        .param("cantidad", "18")
                        .param("fechaIngreso", LocalDate.now().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/productos"))
                .andExpect(flash().attribute("mensajeExito", containsString("registrado correctamente")));

        assertThat(repositorio.existsByCodigoIgnoreCase("ASE-0001")).isTrue();
    }

    @Test
    @DisplayName("HU-01: con datos inválidos vuelve al formulario con los errores")
    void rechazaProductoInvalido() throws Exception {
        mvc.perform(post("/productos/nuevo")
                        .param("codigo", "abc")
                        .param("nombre", "<script>")
                        .param("categoria", "")
                        .param("precio", "-5")
                        .param("cantidad", "dos")
                        .param("fechaIngreso", LocalDate.now().plusDays(2).toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("productos/formulario"))
                .andExpect(model().attributeHasFieldErrors("producto",
                        "codigo", "nombre", "categoria", "precio", "cantidad", "fechaIngreso"))
                .andExpect(content().string(containsString("La cantidad debe ser un número entero")));

        assertThat(repositorio.count()).isEqualTo(2);
    }

    @Test
    @DisplayName("HU-01: rechaza un código que ya existe")
    void rechazaCodigoDuplicado() throws Exception {
        mvc.perform(post("/productos/nuevo")
                        .param("codigo", "ALI-0001")
                        .param("nombre", "Otro arroz")
                        .param("categoria", "ALIMENTOS")
                        .param("precio", "5000")
                        .param("cantidad", "5")
                        .param("fechaIngreso", LocalDate.now().toString()))
                .andExpect(view().name("productos/formulario"))
                .andExpect(model().attributeHasFieldErrorCode("producto", "codigo", "duplicado"));
    }

    @Test
    @DisplayName("HU-03: el formulario de edición carga los datos actuales")
    void muestraFormularioEdicion() throws Exception {
        mvc.perform(get("/productos/{id}/editar", existente.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"ALI-0001\"")));
    }

    @Test
    @DisplayName("HU-03: actualiza el producto")
    void actualizaProducto() throws Exception {
        mvc.perform(post("/productos/{id}/editar", existente.getId())
                        .param("codigo", "ALI-0001")
                        .param("nombre", "Arroz Diana 5 kg")
                        .param("categoria", "ALIMENTOS")
                        .param("precio", "21000")
                        .param("cantidad", "12")
                        .param("fechaIngreso", LocalDate.now().toString()))
                .andExpect(redirectedUrl("/productos"));

        Producto actualizado = repositorio.findById(existente.getId()).orElseThrow();
        assertThat(actualizado.getNombre()).isEqualTo("Arroz Diana 5 kg");
        assertThat(actualizado.getCantidad()).isEqualTo(12);
    }

    @Test
    @DisplayName("HU-04: pide confirmación y luego elimina el producto")
    void eliminaProducto() throws Exception {
        mvc.perform(get("/productos/{id}/eliminar", existente.getId()))
                .andExpect(view().name("productos/eliminar"))
                .andExpect(content().string(containsString("¿Está seguro")));

        mvc.perform(post("/productos/{id}/eliminar", existente.getId()))
                .andExpect(redirectedUrl("/productos"))
                .andExpect(flash().attribute("mensajeExito", containsString("eliminado")));

        assertThat(repositorio.findById(existente.getId())).isEmpty();
    }

    @Test
    @DisplayName("Un producto inexistente muestra página 404 amigable")
    void productoInexistente() throws Exception {
        mvc.perform(get("/productos/{id}/editar", 9999))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error-producto"));
    }
}
