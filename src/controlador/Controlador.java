package controlador;

import java.util.ArrayList;
import java.util.List;
import modelo.Ataque;
import modelo.Carta;
import modelo.CreadorMazosPDefecto;
import modelo.Juego;
import modelo.Jugador;
import modelo.Resultado;
import modelo.pokemones.Pokemon;
import vista.VistaJuego;

public class Controlador {

    private final VistaJuego vista;
    private Juego juego;

    public Controlador(VistaJuego vista) {
        this.vista = vista;
        vista.setControlador(this);
    }

    public void iniciar() {
        vista.iniciar();
    }

    public List<String> getMazosDisponibles() {
        return List.of("Mazo Agua", "Mazo Fuego", "Mazo Rayo");
    }

    public String describirMazos() {
        return CreadorMazosPDefecto.describirTodos();
    }

public boolean iniciarPartida(String nombre1, String mazo1, String nombre2, String mazo2) {
        if (nombreVacio(nombre1) || nombreVacio(nombre2)) {
            vista.mostrarError("Los dos entrenadores necesitan un nombre.");
            return false;
        }
        Resultado valido1 = Juego.validarMazo(CreadorMazosPDefecto.obtenerMazo(mazo1));
        Resultado valido2 = Juego.validarMazo(CreadorMazosPDefecto.obtenerMazo(mazo2));
        if (!valido1.isExito() || !valido2.isExito()) {
            vista.mostrarError(!valido1.isExito() ? valido1.getMensaje() : valido2.getMensaje());
            return false;
        }
        juego = new Juego(Juego.crearJugador(mazo1, nombre1), Juego.crearJugador(mazo2, nombre2));
        
        vista.comenzarPartida(juego);
        return true;
    }

        private boolean nombreVacio(String nombre) {
        if (nombre == null) {
            return true;
        }
        for (int i = 0; i < nombre.length(); i++) {
            if (nombre.charAt(i) != ' ') {
                return false;
            }
        }
        return true;
    }
    
    public void procesarAccion(Accion accion) {
        Resultado r = switch (accion) {
            case ADJUNTAR_ENERGIA -> ejecutarAdjuntarEnergia();
            case PONER_BANCO -> ejecutarPonerEnBanco();
            case RETIRAR -> ejecutarRetirarActivo();
            case EVOLUCIONAR -> ejecutarEvolucionar();
            case ENTRENADOR -> ejecutarJugarEntrenador();
            case ATACAR -> ejecutarAtacar();
            case PASAR_TURNO -> juego.pasarTurno();
        };
        if (r == null) {
            return;
        }
        if (accion == Accion.PASAR_TURNO && r.isExito() && !juego.isTerminada()) {
            vista.mostrarCambioTurno(juego.getJugadorActual());
        }
        notificar(r);

        if (accion == Accion.ATACAR && r.isExito() && !juego.isTerminada() && juego.rivalDebeReemplazarActivo()) {
            reemplazarActivoRival();
        }
    }

    private Resultado ejecutarAdjuntarEnergia() {
        Resultado v = juego.verificarAdjuntarEnergia();
        if (!v.isExito()) {
            return v;
        }
        Jugador actual = juego.getJugadorActual();
        Pokemon elegido = vista.elegirPokemon(
                actual,
                "¿A qué Pokémon deseas adjuntar energía (" + actual.getTipoEnergia() + ")?",
                juego.pokemonEnJuego()
        );
        if (elegido == null) {
            return null;
        }
        return juego.adjuntarEnergia(elegido);
    }

    private Resultado ejecutarPonerEnBanco() {
        Carta carta = vista.elegirCartaDeMano(juego.getJugadorActual());
        return juego.ponerEnBanco(carta);
    }

    private Resultado ejecutarRetirarActivo() {
        Resultado v = juego.verificarRetirada();
        if (!v.isExito()) {
            return v;
        }
        Jugador actual = juego.getJugadorActual();
        Pokemon activo = actual.getPokemonActivo();
        Pokemon nuevoActivo = vista.elegirPokemon(
                actual,
                "¿Qué Pokémon del banco pasará a ser el nuevo Activo?\n(Costo de retirada: "
                        + activo.getCostoRetirada() + " energía)",
                pokemonDelBanco(actual)
        );
        if (nuevoActivo == null) {
            return null;
        }
        return juego.retirarActivo(juego.posicionDe(nuevoActivo));
    }

    private Resultado ejecutarEvolucionar() {
        Carta carta = vista.elegirCartaDeMano(juego.getJugadorActual());
        Resultado v = juego.verificarEvolucion(carta);
        if (!v.isExito()) {
            return v;
        }
        List<Pokemon> objetivos = juego.objetivosDeEvolucion(carta);
        Pokemon base = objetivos.get(0);
        if (objetivos.size() > 1) {
            base = vista.elegirPokemon(
                    juego.getJugadorActual(),
                    "¿Cuál " + base.getNombreCarta() + " deseas evolucionar a " + carta.getNombreCarta() + "?",
                    objetivos
            );
            if (base == null) {
                return null;
            }
        }
        return juego.evolucionar(carta, base);
    }

    private Resultado ejecutarJugarEntrenador() {
        Carta carta = vista.elegirCartaDeMano(juego.getJugadorActual());
        Resultado v = juego.verificarEntrenador(carta);
        if (!v.isExito()) {
            return v;
        }
        Pokemon objetivo = null;
        if (juego.requiereObjetivo(carta)) {
            String aviso = juego.getAvisoObjetivo(carta);
            String mensaje = aviso.isEmpty()
                    ? "Elige el Pokémon objetivo para " + carta.getNombreCarta() + ":"
                    : aviso;
            objetivo = vista.elegirPokemon(juego.getJugadorActual(), mensaje, juego.pokemonEnJuego());
            if (objetivo == null) {
                return null;
            }
        }
        return juego.jugarEntrenador(carta, objetivo);
    }

    private Resultado ejecutarAtacar() {
        Resultado v = juego.verificarAtaque();
        if (!v.isExito()) {
            return v;
        }
        List<Ataque> disponibles = juego.ataquesDisponibles();
        int indiceAtaque = 0;
        if (disponibles.size() > 1) {
            indiceAtaque = vista.elegirAtaque(juego.getJugadorActual().getPokemonActivo(), disponibles);
            if (indiceAtaque < 0) {
                return null;
            }
        }
        return juego.atacar(indiceAtaque);
    }

    private void reemplazarActivoRival() {
        Jugador rival = juego.getJugadorRival();
        List<Pokemon> banco = pokemonDelBanco(rival);
        Pokemon nuevoActivo = vista.elegirPokemon(
                rival,
                rival.getNombre() + ", elige tu nuevo Pokémon Activo del banco:",
                banco
        );
        if (nuevoActivo == null) {
            nuevoActivo = banco.get(0);
        }
        Resultado reemplazo = juego.reemplazarActivoRival(Juego.posicionEn(rival, nuevoActivo));
        vista.mostrarMensaje(reemplazo.getMensaje());
        vista.mostrarEstado(juego);
    }

    private static List<Pokemon> pokemonDelBanco(Jugador jugador) {
        List<Pokemon> banco = new ArrayList<>();
        for (Pokemon p : jugador.getBanco()) {
            if (p != null) {
                banco.add(p);
            }
        }
        return banco;
    }

    private void notificar(Resultado r) {
        if (!r.isExito()) {
            vista.mostrarError(r.getMensaje());
            return;
        }
        vista.mostrarMensaje(r.getMensaje());
        vista.mostrarEstado(juego);
        if (juego.isTerminada()) {
            vista.anunciarGanador(juego.getGanador(), juego.getMotivoFin());
        }
    }
}