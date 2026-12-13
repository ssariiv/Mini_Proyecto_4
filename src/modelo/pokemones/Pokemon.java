package modelo.pokemones;

import java.util.ArrayList;
import modelo.Ataque;
import modelo.Carta;
import modelo.Jugador;
import modelo.TipoCarta;
import modelo.TipoElementos;

public abstract class Pokemon extends Carta{

    public Pokemon(String nombre, TipoCarta tipoCarta, TipoElementos tipo, int ps, boolean isEX, boolean isActive, boolean isEvo) {
        super(nombre, tipoCarta);
        this.tipo = tipo;
        this.ps = ps;
        this.isEX = isEX;
        this.isActive = isActive;
        this.isEvo = isEvo;
        this.costoRetirada = isEX ? 3 : 1;
    }

    protected int danioAcumulado = 0;
    protected boolean isEvo;
    protected  TipoElementos tipo;
    protected  int ps;
    protected boolean isEX;
    protected int EnergiaAcumulada;
    protected boolean isActive;
    protected boolean turboVelocidadUsada=false;
    protected ArrayList<Ataque> ataques = new ArrayList<>();
    protected boolean evolucionBloqueada = false;
    protected int costoRetirada;

    public ArrayList<Ataque> getAtaques() {
        return ataques;
    }

    public boolean isEvolucionBloqueada() {
        return evolucionBloqueada;
    }

    public void setEvolucionBloqueada(boolean evolucionBloqueada) {
        this.evolucionBloqueada = evolucionBloqueada;
    }

    public boolean isTurboVelocidadUsada() {
        return turboVelocidadUsada;
    }

    public void setTurboVelocidadUsada(boolean turboVelocidadUsada) {
        this.turboVelocidadUsada = turboVelocidadUsada;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        this.isActive = isActive;
    }

    public TipoElementos getTipoP() {
        return tipo;
    }
    public void setDanioAcumulado(int n) {
        this.danioAcumulado = Math.max(0, n);
    }

    public void agregarDanio(int n) {
        if (n > 0) {
            this.danioAcumulado += n;
        }
    }

    public void curarDanio(int n) {
        if (n > 0) {
            this.danioAcumulado = Math.max(0, this.danioAcumulado - n);
        }
    }
    public int getDanioAcumulado(){
        return danioAcumulado;
    }
    
    public void setEnergiaAcumulada(int x){
        this.EnergiaAcumulada= x;
    }

    public int getEnergiaAcumulada(){
        return EnergiaAcumulada;
    }

    public void setTipoElementos(TipoElementos tipo) {
        this.tipo = tipo;
    }

    public int getPs() {
        return ps;
    }
    public void setPs(int ps) {
        this.ps = ps;
    }

    public boolean isEX() {
        return isEX;
    }
    public void setEX(boolean isEX) {
        this.isEX = isEX;
    }


    public void atacar(int indice, Pokemon objetivo) {
        if (objetivo == null || indice < 0 || indice >= ataques.size()) {
            return;
        }
        Ataque ataque = ataques.get(indice);
        if (this.getEnergiaAcumulada() >= ataque.getCosto()) {
            int danio = ataque.getDanio() + ataque.bonoContra(objetivo.getTipoP());
            objetivo.agregarDanio(danio);
            objetivo.setPs(objetivo.getPs() - danio);
        }
    }


    public int getCostoRetirada(){
        return Math.max(0, this.turboVelocidadUsada ? costoRetirada - 1 : costoRetirada);
    }
    
    public boolean PuedeRetirada(){
        return this.getEnergiaAcumulada() >= getCostoRetirada();
    }

    public Pokemon retirar(Jugador jugador, int opc, Pokemon pokemon) {
        if (jugador == null || pokemon == null || opc < 1 || opc > jugador.getBanco().length) {
            return null;
        }
        int costo = pokemon.getCostoRetirada();
        pokemon.setEnergiaAcumulada(Math.max(0, pokemon.getEnergiaAcumulada() - costo));
        Pokemon nuevoActivo = jugador.getBanco()[opc - 1];
        jugador.setBanco(null, opc - 1);
        jugador.setBanco(pokemon, opc - 1);
        return nuevoActivo;
    }
}
