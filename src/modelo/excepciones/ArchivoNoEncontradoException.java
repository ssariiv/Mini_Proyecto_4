package modelo.excepciones;

public class ArchivoNoEncontradoException extends PersistenciaException {
    public ArchivoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}