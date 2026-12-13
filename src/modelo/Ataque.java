package modelo;

import java.util.EnumMap;
import java.util.Map;

public class Ataque {
    private String nombre;
    private int costo;
    private int danio;
    private final Map<TipoElementos, Integer> bonos = new EnumMap<>(TipoElementos.class);

    public Ataque(String nombre, int costo, int danio) {
        this.nombre = nombre;
        this.costo = costo;
        this.danio = danio;
    }

    public Ataque(String nombre, int costo, int danio, TipoElementos tipoBono, int bono) {
        this(nombre, costo, danio);
        bonos.put(tipoBono, bono);
    }

    public String getNombre() {
        return nombre;
    }

    public int getCosto() {
        return costo;
    }

    public int getDanio() {
        return danio;
    }

    public int bonoContra(TipoElementos tipo) {
        return bonos.getOrDefault(tipo, 0);
    }
}