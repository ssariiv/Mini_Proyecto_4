package modelo;

public class Resultado {

    private final String mensaje;

    private Resultado(String mensaje) {
        this.mensaje = mensaje;
    }

    public static Resultado ok(String mensaje) {
        return new Resultado(mensaje);
    }

    public String getMensaje() {
        return mensaje;
    }
}