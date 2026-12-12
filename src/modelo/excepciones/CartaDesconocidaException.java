package modelo.excepciones;

public class CartaDesconocidaException extends Exception {
    public CartaDesconocidaException(String mensaje) {
        super(mensaje);
    }
}