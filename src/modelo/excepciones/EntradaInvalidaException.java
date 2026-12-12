package modelo.excepciones;

public class EntradaInvalidaException extends Exception {
    public EntradaInvalidaException(String mensaje) {
        super(mensaje);
    }
}