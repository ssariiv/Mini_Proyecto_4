package modelo.CartasEntrenador;
import modelo.Carta;
import modelo.Jugador;
import modelo.pokemones.Pokemon;

public class InvestProfe extends CartaEntrenador {

    public boolean isSupport() {
        return isSupport;
    }
    
    public InvestProfe() {
    super("InvestigacionDelProfesor");
    this.isSupport = true;
    this.isActivated = false;
}
@Override
public boolean ActivarCarta(Jugador jugador, Pokemon objetivo) {
    this.isActivated = true;
    jugador.getMano().clear();
    for (int i = 0; i < 2 && !jugador.getMazo().isEmpty(); i++) {
        Carta robada = jugador.getMazo().remove(0);
        jugador.getMano().add(robada);
    }
    mensaje = "Has robado 2 cartas del mazo.";
    return true;
}
}


