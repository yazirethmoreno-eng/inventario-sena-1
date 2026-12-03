package co.edu.sena.inventario.modelo;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entidad que representa un producto del inventario.
 *
 * <p>Las anotaciones de validación implementan las reglas de negocio definidas en
 * las historias de usuario (longitudes, formatos, rangos numéricos y fechas).</p>
 *
 * @author YAZIRETH LLERENA
 */
@Entity
@Table(name = "productos")
@FechasCoherentes
public class Producto {

    /** Cantidad a partir de la cual se considera que el producto tiene stock bajo. */
    public static final int STOCK_MINIMO = 5;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Código único con formato AAA-0000, por ejemplo PRD-0001. */
    @NotBlank(message = "El código es obligatorio")
    @Pattern(regexp = "^[A-Z]{3}-\\d{4}$",
            message = "El código debe tener el formato AAA-0000 (3 letras mayúsculas, guion y 4 números)")
    @Column(nullable = false, unique = true, length = 8)
    private String codigo;

    /** Nombre del producto: solo letras, números, espacios y . , -  */
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 3, max = 60, message = "El nombre debe tener entre 3 y 60 caracteres")
    @Pattern(regexp = "^[A-Za-zÁÉÍÓÚáéíóúÑñÜü0-9 .,\\-]*$",
            message = "El nombre solo puede contener letras, números, espacios, punto, coma y guion")
    @Column(nullable = false, length = 60)
    private String nombre;

    @NotNull(message = "Debe seleccionar una categoría")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Categoria categoria;

    /** Precio unitario en pesos colombianos. */
    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor que cero")
    @DecimalMax(value = "99999999.99", message = "El precio no puede superar 99.999.999,99")
    @Digits(integer = 8, fraction = 2, message = "El precio admite máximo 8 enteros y 2 decimales")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    /** Unidades disponibles en bodega. */
    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 0, message = "La cantidad no puede ser negativa")
    @Max(value = 10000, message = "La cantidad no puede superar 10.000 unidades")
    @Column(nullable = false)
    private Integer cantidad;

    @NotNull(message = "La fecha de ingreso es obligatoria")
    @PastOrPresent(message = "La fecha de ingreso no puede ser una fecha futura")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Column(nullable = false)
    private LocalDate fechaIngreso;

    /** Opcional: solo aplica a productos perecederos. */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaVencimiento;

    @Size(max = 255, message = "La descripción no puede superar 255 caracteres")
    @Column(length = 255)
    private String descripcion;

    /** Constructor vacío requerido por JPA. */
    public Producto() {
    }

    /**
     * Constructor con los datos principales del producto.
     */
    public Producto(String codigo, String nombre, Categoria categoria, BigDecimal precio,
                    Integer cantidad, LocalDate fechaIngreso, LocalDate fechaVencimiento,
                    String descripcion) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
        this.cantidad = cantidad;
        this.fechaIngreso = fechaIngreso;
        this.fechaVencimiento = fechaVencimiento;
        this.descripcion = descripcion;
    }

    /**
     * Indica si el producto tiene pocas unidades disponibles.
     *
     * @return true si la cantidad es menor o igual a {@link #STOCK_MINIMO}
     */
    public boolean isStockBajo() {
        return cantidad != null && cantidad <= STOCK_MINIMO;
    }

    /**
     * Calcula el valor total del producto en inventario (precio x cantidad).
     *
     * @return valor total, o cero si faltan datos
     */
    public BigDecimal getValorTotal() {
        if (precio == null || cantidad == null) {
            return BigDecimal.ZERO;
        }
        return precio.multiply(BigDecimal.valueOf(cantidad));
    }

    // ----------------------------- Getters y setters -----------------------------

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}
