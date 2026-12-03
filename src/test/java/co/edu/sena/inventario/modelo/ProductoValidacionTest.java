package co.edu.sena.inventario.modelo;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pruebas unitarias de las validaciones de la entidad Producto:
 * textos, longitudes, caracteres especiales, números y fechas.
 *
 * @author YAZIRETH LLERENA
 */
@DisplayName("Validaciones de la entidad Producto")
class ProductoValidacionTest {

    private static ValidatorFactory fabrica;
    private static Validator validador;

    @BeforeAll
    static void iniciar() {
        fabrica = Validation.buildDefaultValidatorFactory();
        validador = fabrica.getValidator();
    }

    @AfterAll
    static void cerrar() {
        fabrica.close();
    }

    /** Crea un producto con datos correctos; cada prueba cambia solo un campo. */
    private Producto productoValido() {
        return new Producto("PRD-0001", "Arroz Diana 1 kg", Categoria.ALIMENTOS,
                new BigDecimal("4800.50"), 10, LocalDate.now().minusDays(1),
                LocalDate.now().plusMonths(6), "Descripción de prueba");
    }

    /** Devuelve los campos que tienen error. */
    private Set<String> camposConError(Producto producto) {
        Set<ConstraintViolation<Producto>> errores = validador.validate(producto);
        return errores.stream().map(e -> e.getPropertyPath().toString())
                .collect(java.util.stream.Collectors.toSet());
    }

    @Test
    @DisplayName("Un producto con todos los datos correctos no tiene errores")
    void productoValidoNoTieneErrores() {
        assertThat(camposConError(productoValido())).isEmpty();
    }

    // ------------------------------ Código ------------------------------

    @ParameterizedTest(name = "Código inválido: \"{0}\"")
    @ValueSource(strings = {"", "PRD0001", "prd-0001", "PR-0001", "PRD-001", "PRD-00012", "P@D-0001", "123-ABCD"})
    void rechazaCodigosConFormatoIncorrecto(String codigo) {
        Producto producto = productoValido();
        producto.setCodigo(codigo);
        assertThat(camposConError(producto)).contains("codigo");
    }

    // ------------------------------ Nombre (textos, longitud, especiales) ------------------------------

    @Test
    @DisplayName("Nombre vacío es rechazado")
    void rechazaNombreVacio() {
        Producto producto = productoValido();
        producto.setNombre("   ");
        assertThat(camposConError(producto)).contains("nombre");
    }

    @Test
    @DisplayName("Nombre con menos de 3 caracteres es rechazado")
    void rechazaNombreCorto() {
        Producto producto = productoValido();
        producto.setNombre("Ab");
        assertThat(camposConError(producto)).contains("nombre");
    }

    @Test
    @DisplayName("Nombre con más de 60 caracteres es rechazado")
    void rechazaNombreLargo() {
        Producto producto = productoValido();
        producto.setNombre("A".repeat(61));
        assertThat(camposConError(producto)).contains("nombre");
    }

    @Test
    @DisplayName("Nombre de exactamente 60 caracteres es aceptado (valor límite)")
    void aceptaNombreDe60Caracteres() {
        Producto producto = productoValido();
        producto.setNombre("A".repeat(60));
        assertThat(camposConError(producto)).doesNotContain("nombre");
    }

    @ParameterizedTest(name = "Nombre con caracteres especiales: \"{0}\"")
    @ValueSource(strings = {"Arroz#1", "Leche $", "<script>", "Café @ casa", "Pan & queso", "Jugo%", "Agua*"})
    void rechazaNombresConCaracteresEspeciales(String nombre) {
        Producto producto = productoValido();
        producto.setNombre(nombre);
        assertThat(camposConError(producto)).contains("nombre");
    }

    @Test
    @DisplayName("Nombre con tildes, ñ, punto, coma y guion es aceptado")
    void aceptaNombreConTildesYEnie() {
        Producto producto = productoValido();
        producto.setNombre("Piñata Ñandú, edición 2.0 - azúl");
        assertThat(camposConError(producto)).doesNotContain("nombre");
    }

    // ------------------------------ Números ------------------------------

    @Test
    @DisplayName("Precio cero o negativo es rechazado")
    void rechazaPrecioCeroONegativo() {
        Producto producto = productoValido();
        producto.setPrecio(BigDecimal.ZERO);
        assertThat(camposConError(producto)).contains("precio");
        producto.setPrecio(new BigDecimal("-100"));
        assertThat(camposConError(producto)).contains("precio");
    }

    @Test
    @DisplayName("Precio con más de 2 decimales es rechazado")
    void rechazaPrecioConTresDecimales() {
        Producto producto = productoValido();
        producto.setPrecio(new BigDecimal("1000.555"));
        assertThat(camposConError(producto)).contains("precio");
    }

    @Test
    @DisplayName("Precio mayor a 99.999.999,99 es rechazado")
    void rechazaPrecioMuyAlto() {
        Producto producto = productoValido();
        producto.setPrecio(new BigDecimal("100000000"));
        assertThat(camposConError(producto)).contains("precio");
    }

    @Test
    @DisplayName("Precio nulo es rechazado")
    void rechazaPrecioNulo() {
        Producto producto = productoValido();
        producto.setPrecio(null);
        assertThat(camposConError(producto)).contains("precio");
    }

    @Test
    @DisplayName("Cantidad negativa o mayor a 10.000 es rechazada")
    void rechazaCantidadFueraDeRango() {
        Producto producto = productoValido();
        producto.setCantidad(-1);
        assertThat(camposConError(producto)).contains("cantidad");
        producto.setCantidad(10001);
        assertThat(camposConError(producto)).contains("cantidad");
    }

    @Test
    @DisplayName("Cantidad 0 y 10.000 son aceptadas (valores límite)")
    void aceptaCantidadEnLimites() {
        Producto producto = productoValido();
        producto.setCantidad(0);
        assertThat(camposConError(producto)).doesNotContain("cantidad");
        producto.setCantidad(10000);
        assertThat(camposConError(producto)).doesNotContain("cantidad");
    }

    // ------------------------------ Fechas ------------------------------

    @Test
    @DisplayName("Fecha de ingreso futura es rechazada")
    void rechazaFechaIngresoFutura() {
        Producto producto = productoValido();
        producto.setFechaIngreso(LocalDate.now().plusDays(1));
        assertThat(camposConError(producto)).contains("fechaIngreso");
    }

    @Test
    @DisplayName("Fecha de ingreso de hoy es aceptada")
    void aceptaFechaIngresoHoy() {
        Producto producto = productoValido();
        producto.setFechaIngreso(LocalDate.now());
        assertThat(camposConError(producto)).doesNotContain("fechaIngreso");
    }

    @Test
    @DisplayName("Fecha de vencimiento anterior o igual al ingreso es rechazada")
    void rechazaVencimientoAnteriorAlIngreso() {
        Producto producto = productoValido();
        producto.setFechaIngreso(LocalDate.now().minusDays(5));
        producto.setFechaVencimiento(LocalDate.now().minusDays(10));
        assertThat(camposConError(producto)).contains("fechaVencimiento");
        producto.setFechaVencimiento(producto.getFechaIngreso());
        assertThat(camposConError(producto)).contains("fechaVencimiento");
    }

    @Test
    @DisplayName("Fecha de vencimiento vacía es aceptada (campo opcional)")
    void aceptaSinFechaVencimiento() {
        Producto producto = productoValido();
        producto.setFechaVencimiento(null);
        assertThat(camposConError(producto)).isEmpty();
    }

    // ------------------------------ Otros ------------------------------

    @Test
    @DisplayName("Categoría obligatoria")
    void rechazaSinCategoria() {
        Producto producto = productoValido();
        producto.setCategoria(null);
        assertThat(camposConError(producto)).contains("categoria");
    }

    @Test
    @DisplayName("Descripción de más de 255 caracteres es rechazada")
    void rechazaDescripcionLarga() {
        Producto producto = productoValido();
        producto.setDescripcion("x".repeat(256));
        assertThat(camposConError(producto)).contains("descripcion");
    }

    @Test
    @DisplayName("Stock bajo cuando la cantidad es menor o igual a 5")
    void calculaStockBajo() {
        Producto producto = productoValido();
        producto.setCantidad(5);
        assertThat(producto.isStockBajo()).isTrue();
        producto.setCantidad(6);
        assertThat(producto.isStockBajo()).isFalse();
    }

    @Test
    @DisplayName("Valor total = precio x cantidad")
    void calculaValorTotal() {
        Producto producto = productoValido();
        producto.setPrecio(new BigDecimal("2500"));
        producto.setCantidad(4);
        assertThat(producto.getValorTotal()).isEqualByComparingTo("10000");
    }
}
