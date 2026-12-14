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
    int robadas = 0;
    for (int i = 0; i < 2 && !jugador.getMazo().isEmpty(); i++) {
        Carta robada = jugador.getMazo().pop();
        jugador.getMano().add(robada);
        robadas++;
    }
    mensaje = robadas == 0
            ? "Descartaste tu mano, pero no quedaban cartas en el mazo."
            : "Has robado " + robadas + (robadas == 1 ? " carta" : " cartas") + " del mazo.";
    return true;
}
}


