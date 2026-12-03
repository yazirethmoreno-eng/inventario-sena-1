package co.edu.sena.inventario.api;

import co.edu.sena.inventario.modelo.Categoria;
import co.edu.sena.inventario.modelo.Producto;
import co.edu.sena.inventario.repositorio.ProductoRepositorio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de integración de la API REST consumida por la aplicación móvil (HU-06).
 *
 * @author YAZIRETH LLERENA
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("API REST de productos (móvil)")
class ProductoApiControladorTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ProductoRepositorio repositorio;

    private Producto existente;

    @BeforeEach
    void preparar() {
        repositorio.deleteAll();
        existente = repositorio.save(new Producto("TEC-0001", "Mouse inalámbrico", Categoria.TECNOLOGIA,
                new BigDecimal("45000"), 2, LocalDate.now().minusDays(1), null, null));
    }

    private String json(String codigo, String nombre, String precio, String cantidad, String fecha) {
        return """
                {"codigo":"%s","nombre":"%s","categoria":"TECNOLOGIA","precio":%s,
                 "cantidad":%s,"fechaIngreso":"%s"}
                """.formatted(codigo, nombre, precio, cantidad, fecha);
    }

    @Test
    @DisplayName("GET /api/productos devuelve la lista en JSON")
    void listaEnJson() throws Exception {
        mvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].codigo").value("TEC-0001"))
                .andExpect(jsonPath("$[0].stockBajo").value(true));
    }

    @Test
    @DisplayName("GET /api/productos/{id} devuelve un producto")
    void consultaUno() throws Exception {
        mvc.perform(get("/api/productos/{id}", existente.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Mouse inalámbrico"));
    }

    @Test
    @DisplayName("GET /api/productos/stock-bajo devuelve productos con 5 o menos unidades")
    void listaStockBajo() throws Exception {
        mvc.perform(get("/api/productos/stock-bajo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    @DisplayName("POST registra y responde 201 con la ubicación del recurso")
    void registra() throws Exception {
        mvc.perform(post("/api/productos").contentType(MediaType.APPLICATION_JSON)
                        .content(json("TEC-0002", "Teclado USB", "60000", "7", LocalDate.now().toString())))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber());
    }

    @Test
    @DisplayName("POST con datos inválidos responde 400 con el detalle de los errores")
    void rechazaInvalido() throws Exception {
        mvc.perform(post("/api/productos").contentType(MediaType.APPLICATION_JSON)
                        .content(json("x", "T#", "0", "-3", LocalDate.now().plusDays(5).toString())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.codigo").exists())
                .andExpect(jsonPath("$.errores.nombre").exists())
                .andExpect(jsonPath("$.errores.precio").exists())
                .andExpect(jsonPath("$.errores.cantidad").exists())
                .andExpect(jsonPath("$.errores.fechaIngreso").exists());
    }

    @Test
    @DisplayName("POST con texto en un campo numérico responde 400")
    void rechazaTipoIncorrecto() throws Exception {
        mvc.perform(post("/api/productos").contentType(MediaType.APPLICATION_JSON)
                        .content(json("TEC-0003", "Parlante", "\"caro\"", "1", LocalDate.now().toString())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    @Test
    @DisplayName("POST con código repetido responde 409")
    void rechazaDuplicado() throws Exception {
        mvc.perform(post("/api/productos").contentType(MediaType.APPLICATION_JSON)
                        .content(json("TEC-0001", "Otro mouse", "1000", "1", LocalDate.now().toString())))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("PUT actualiza el producto")
    void actualiza() throws Exception {
        mvc.perform(put("/api/productos/{id}", existente.getId()).contentType(MediaType.APPLICATION_JSON)
                        .content(json("TEC-0001", "Mouse gamer", "80000", "9", LocalDate.now().toString())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Mouse gamer"))
                .andExpect(jsonPath("$.cantidad").value(9));
    }

    @Test
    @DisplayName("DELETE elimina y responde 204; luego GET responde 404")
    void elimina() throws Exception {
        mvc.perform(delete("/api/productos/{id}", existente.getId()))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/productos/{id}", existente.getId()))
                .andExpect(status().isNotFound());
    }
}
