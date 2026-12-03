package co.edu.sena.inventario.servicio;

import co.edu.sena.inventario.modelo.Categoria;
import co.edu.sena.inventario.modelo.Producto;
import co.edu.sena.inventario.repositorio.ProductoRepositorio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias de la lógica de negocio (ProductoServicio) usando Mockito
 * para simular el repositorio.
 *
 * @author YAZIRETH LLERENA
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Lógica de negocio de productos")
class ProductoServicioTest {

    @Mock
    private ProductoRepositorio repositorio;

    @InjectMocks
    private ProductoServicio servicio;

    private Producto producto;

    @BeforeEach
    void preparar() {
        producto = new Producto(" prd-0001 ", "  Arroz   Diana  ", Categoria.ALIMENTOS,
                new BigDecimal("4800"), 10, LocalDate.now(), null, "  ");
    }

    @Test
    @DisplayName("HU-01: registra un producto normalizando código, nombre y descripción")
    void registraProductoNormalizado() {
        when(repositorio.existsByCodigoIgnoreCase("PRD-0001")).thenReturn(false);
        when(repositorio.save(any(Producto.class))).thenAnswer(i -> i.getArgument(0));

        Producto guardado = servicio.registrar(producto);

        assertThat(guardado.getCodigo()).isEqualTo("PRD-0001");
        assertThat(guardado.getNombre()).isEqualTo("Arroz Diana");
        assertThat(guardado.getDescripcion()).isNull();
        verify(repositorio).save(producto);
    }

    @Test
    @DisplayName("HU-01: no permite registrar un código repetido")
    void noRegistraCodigoDuplicado() {
        when(repositorio.existsByCodigoIgnoreCase("PRD-0001")).thenReturn(true);

        assertThatThrownBy(() -> servicio.registrar(producto))
                .isInstanceOf(CodigoDuplicadoException.class)
                .hasMessageContaining("PRD-0001");
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("HU-03: actualiza los datos de un producto existente")
    void actualizaProducto() {
        Producto existente = new Producto("PRD-0001", "Viejo", Categoria.OTROS,
                BigDecimal.ONE, 1, LocalDate.now(), null, null);
        existente.setId(1L);
        when(repositorio.findById(1L)).thenReturn(Optional.of(existente));
        when(repositorio.existsByCodigoIgnoreCaseAndIdNot("PRD-0001", 1L)).thenReturn(false);
        when(repositorio.save(any(Producto.class))).thenAnswer(i -> i.getArgument(0));

        Producto actualizado = servicio.actualizar(1L, producto);

        assertThat(actualizado.getId()).isEqualTo(1L);
        assertThat(actualizado.getNombre()).isEqualTo("Arroz Diana");
        assertThat(actualizado.getCategoria()).isEqualTo(Categoria.ALIMENTOS);
        assertThat(actualizado.getCantidad()).isEqualTo(10);
    }

    @Test
    @DisplayName("HU-03: no permite cambiar el código por uno de otro producto")
    void noActualizaConCodigoDeOtroProducto() {
        Producto existente = new Producto();
        existente.setId(1L);
        when(repositorio.findById(1L)).thenReturn(Optional.of(existente));
        when(repositorio.existsByCodigoIgnoreCaseAndIdNot("PRD-0001", 1L)).thenReturn(true);

        assertThatThrownBy(() -> servicio.actualizar(1L, producto))
                .isInstanceOf(CodigoDuplicadoException.class);
    }

    @Test
    @DisplayName("HU-03 / HU-04: falla si el producto no existe")
    void fallaSiNoExiste() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.buscarPorId(99L))
                .isInstanceOf(ProductoNoEncontradoException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("HU-04: elimina un producto existente")
    void eliminaProducto() {
        Producto existente = new Producto();
        existente.setId(1L);
        when(repositorio.findById(1L)).thenReturn(Optional.of(existente));

        servicio.eliminar(1L);

        verify(repositorio).delete(existente);
    }

    @Test
    @DisplayName("HU-02: la búsqueda limpia espacios y trata null como texto vacío")
    void buscaConTextoLimpio() {
        when(repositorio.buscar("", null)).thenReturn(List.of(producto));

        assertThat(servicio.buscar(null, null)).hasSize(1);
        servicio.buscar("  arroz ", Categoria.ALIMENTOS);
        verify(repositorio).buscar("arroz", Categoria.ALIMENTOS);
    }

    @Test
    @DisplayName("HU-05: calcula el valor total del inventario")
    void calculaValorInventario() {
        Producto otro = new Producto("PRD-0002", "Leche", Categoria.BEBIDAS,
                new BigDecimal("3000"), 2, LocalDate.now(), null, null);
        when(repositorio.findAll()).thenReturn(List.of(producto, otro));

        // 4800 x 10 + 3000 x 2 = 54000
        assertThat(servicio.calcularValorInventario()).isEqualByComparingTo("54000");
    }
}
