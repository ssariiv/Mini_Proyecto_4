package modelo.CartasEntrenador;
import java.util.Iterator;
import modelo.Carta;
import modelo.TipoCarta;
import modelo.pokemones.Pokemon;
import modelo.Jugador;
import modelo.pokemones.Evo.PokemonEvo;



public class Pokebola extends CartaEntrenador {

    public Pokebola() {
        super("Pokebola");
        this.isSupport = false;
    }

    @Override
    public boolean ActivarCarta(Jugador jugador, Pokemon objetivo) {
        if (jugador.getMano().size() >= 10) {
            mensaje = "No se puede robar más cartas, la mano está llena.";
            return false;
        }
        
        Iterator<Carta> recorrido = jugador.getMazo().iterator();
        while (recorrido.hasNext()) {
            Carta c = recorrido.next();
            if (c.getTipoCarta() == TipoCarta.POKEMON && !((Pokemon) c).isEX() && !(c instanceof PokemonEvo)) {
                recorrido.remove();
                jugador.getMano().add(c);
                this.isActivated = true;
                mensaje = "Se ha robado un Pokémon del mazo.";
                return true;
            }
        }
        mensaje = "No quedan Pokémon (que no sean EX ni evoluciones) en el mazo.";
        return false;
    }
}
