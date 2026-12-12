package modelo.excepciones;

public class MazoInvalidoException extends Exception {
    public MazoInvalidoException(String mensaje) {
        super(mensaje);
    }
}