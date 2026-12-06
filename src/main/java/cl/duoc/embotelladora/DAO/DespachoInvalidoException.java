package cl.duoc.embotelladora.DAO;

public class DespachoInvalidoException extends RuntimeException {
    public DespachoInvalidoException(String message) {
        super(message);
    }
}
