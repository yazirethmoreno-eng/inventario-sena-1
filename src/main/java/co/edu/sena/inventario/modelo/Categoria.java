package co.edu.sena.inventario.modelo;

/**
 * Categorías permitidas para clasificar los productos del inventario.
 *
 * @author YAZIRETH LLERENA
 */
public enum Categoria {

    ALIMENTOS("Alimentos"),
    BEBIDAS("Bebidas"),
    ASEO("Aseo"),
    PAPELERIA("Papelería"),
    TECNOLOGIA("Tecnología"),
    OTROS("Otros");

    /** Nombre legible que se muestra en las vistas. */
    private final String nombreVisible;

    Categoria(String nombreVisible) {
        this.nombreVisible = nombreVisible;
    }

    public String getNombreVisible() {
        return nombreVisible;
    }
}
