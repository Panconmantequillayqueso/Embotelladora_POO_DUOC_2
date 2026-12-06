package cl.duoc.embotelladora.exception;

public class ProductoDuplicadoException extends Exception {
    public ProductoDuplicadoException(String codigo) {
        super("Ya existe un producto con el código " + codigo + ".");
    }
}
