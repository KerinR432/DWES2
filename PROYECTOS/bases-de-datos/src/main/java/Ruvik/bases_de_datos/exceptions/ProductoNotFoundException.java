package Ruvik.bases_de_datos.exceptions;

public class ProductoNotFoundException extends RuntimeException {
    public ProductoNotFoundException(Long id) {
        super("Producto no encontrado; " +id);
    }
}
