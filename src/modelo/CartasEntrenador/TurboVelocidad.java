package modelo.CartasEntrenador;
import modelo.pokemones.Pokemon;
import modelo.Jugador;


public class TurboVelocidad extends CartaEntrenador {

    public TurboVelocidad() {
        super("TurboVelocidad");
        this.isSupport = false;
    }

    // Reduce en 1 el costo de retirada del Pokémon activo este turno.
    @Override
    public boolean ActivarCarta(Jugador jugador, Pokemon objetivo) {
        Pokemon activo = jugador.getPokemonActivo();
        if (activo == null) {
            mensaje = "No tienes Pokémon activo.";
            return false;
        }
        activo.setTurboVelocidadUsada(true);
        this.isActivated = true;
         mensaje = "Turbo Velocidad usada: " + activo.getNombreCarta() + " tiene retirada reducida este turno.";
        return true;
    }
  
}
