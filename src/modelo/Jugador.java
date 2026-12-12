package modelo;
import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Deque;
import modelo.pokemones.Pokemon;


public class Jugador {

    private String nombre;
    private int puntos;
    private Deque<Carta> mazo = new ArrayDeque<>();
    private ArrayList<Carta> mano = new ArrayList<>();
    private Pokemon pokemonActivo;
    private TipoElementos tipoEnergia;

    private int energy;
    private Pokemon Banco[] = new Pokemon[2];
    public Jugador(String nombre, int puntos, Deque<Carta> mazo, ArrayList<Carta> mano, int energy) {
        this.nombre = nombre;
        this.puntos = puntos;
        this.mazo = mazo;
        this.mano = mano;
        this.energy = energy;
    }
        public TipoElementos getTipoEnergia() {
        return tipoEnergia;
    }
    public void setTipoEnergia(TipoElementos tipoEnergia) {
        this.tipoEnergia = tipoEnergia;
    }
    public Pokemon[] getBanco() {
        return Banco;
    }
    public void setBanco(Pokemon pokemon, int i) {
        Banco[i]=pokemon;
    }
    public int getEnergy() {
        return energy;
    }
    public void setEnergy(int energy) {
        this.energy = energy;
    }
    public Pokemon getPokemonActivo() {
        return pokemonActivo;
    }
    public void setPokemonActivo(Pokemon nuevo) {
    if (this.pokemonActivo != null) {
        this.pokemonActivo.setActive(false);
    }
    this.pokemonActivo = nuevo;
    if (nuevo != null) {
        nuevo.setActive(true);
    }
}
    
    public String getNombre() {
        return nombre;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    public int getPuntos() {
        return puntos;
    }
    public void setPuntos(int puntos) {
        this.puntos = puntos;
    }
    public Deque<Carta> getMazo() {
    return mazo;
    }
    public void setMazo(Deque<Carta> mazo) {
    this.mazo = mazo;
    }
    public ArrayList<Carta> getMano() {
        return mano;
    }
    public void setMano(ArrayList<Carta> mano) {
        this.mano = mano;
    }
}
