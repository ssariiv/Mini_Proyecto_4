package modelo.CartasEntrenador;
import modelo.pokemones.Pokemon;
import modelo.Jugador;


public class Pocion extends CartaEntrenador {

    public Pocion() {
        super("Pocion");
        this.isSupport = false;
    }

    @Override
    public boolean requiereObjetivo() { return true; }

    @Override
    public boolean ActivarCarta(Jugador jugador, Pokemon objetivo) {
        if (objetivo == null) {
            return false;
        }int cura = Math.min(20, objetivo.getDanioAcumulado());
        if (cura <= 0) {
            mensaje = objetivo.getNombreCarta() + " ya tiene todos sus PS.";
            return false;
        }
        objetivo.setPs(objetivo.getPs() + cura);
        objetivo.setDanioAcumulado(-cura);
        this.isActivated = true;
        mensaje = "Se ha usado una poción en " + objetivo.getNombreCarta()
                + " y recuperó " + cura + " PS; ahora tiene " + objetivo.getPs() + " puntos de salud";
        return true;
    }
}
