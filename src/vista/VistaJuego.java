package vista;

import java.util.List;
import controlador.Controlador;
import modelo.Ataque;
import modelo.Carta;
import modelo.Juego;
import modelo.Jugador;
import modelo.pokemones.Pokemon;

public interface VistaJuego {
    void setControlador(Controlador controlador);

    void iniciar();
    void comenzarPartida(Juego juego);

    void mostrarEstado(Juego juego);
    void mostrarMensaje(String texto);
    void mostrarError(String texto);
    void mostrarCambioTurno(Jugador siguiente);
    void anunciarGanador(Jugador ganador, String motivo);

    Carta elegirCartaDeMano(Jugador jugador);
    Pokemon elegirPokemon(Jugador dueno, String mensaje, List<Pokemon> candidatos);
    int elegirAtaque(Pokemon atacante, List<Ataque> ataques);

    default boolean requiereSeleccionPrevia() {
        return false;
    }
}
