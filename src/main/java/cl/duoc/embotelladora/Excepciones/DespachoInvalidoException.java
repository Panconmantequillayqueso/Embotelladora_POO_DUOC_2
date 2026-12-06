package cl.duoc.embotelladora.Excepciones;

public class DespachoInvalidoException extends RuntimeException {
    public DespachoInvalidoException(String message) {
        super(message);
    }
}
