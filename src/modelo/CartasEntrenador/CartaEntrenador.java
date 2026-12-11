package modelo.CartasEntrenador;
import modelo.Jugador;
import modelo.Carta;
import modelo.TipoCarta;
import modelo.pokemones.Pokemon;

public abstract class CartaEntrenador extends Carta {
    protected boolean isSupport = true;
    protected boolean isActivated;
    protected String mensaje = "";

    public CartaEntrenador(String nombre) {
        super(nombre, TipoCarta.ENTRENADOR);
    }

    public void setActivated(boolean isActivated) { this.isActivated = isActivated; }
    public boolean isActivated() { return isActivated; }
    public boolean isSupport() { return isSupport; }
    public String getMensaje() { return mensaje; }

    
    public boolean requiereObjetivo() { return false; }

    
    public String getAvisoObjetivo() { return ""; }

    public abstract boolean ActivarCarta(Jugador jugador, Pokemon objetivo);
}