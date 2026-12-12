package modelo.excepciones;

public class ArchivoCorruptoException extends PersistenciaException {
    public ArchivoCorruptoException(String mensaje) {
        super(mensaje);
    }

    public ArchivoCorruptoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}