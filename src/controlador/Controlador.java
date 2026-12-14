package controlador;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import modelo.Ataque;
import modelo.Carta;
import modelo.CatalogoCartas;
import modelo.CreadorMazosPDefecto;
import modelo.DefinicionMazo;
import modelo.Juego;
import modelo.Jugador;
import modelo.Resultado;
import modelo.TipoElementos;
import modelo.excepciones.AccionNoPermitidaException;
import modelo.excepciones.ArchivoCorruptoException;
import modelo.excepciones.ArchivoNoEncontradoException;
import modelo.excepciones.CartaDesconocidaException;
import modelo.excepciones.EntradaInvalidaException;
import modelo.excepciones.MazoInvalidoException;
import modelo.excepciones.PersistenciaException;
import modelo.persistencia.RepositorioMazos;
import modelo.persistencia.RepositorioPartidas;
import modelo.pokemones.Pokemon;
import vista.VistaJuego;

public class Controlador {

    private final VistaJuego vista;
    private final RepositorioMazos repoMazos;
    private final RepositorioPartidas repoPartidas;
    private Juego juego;

    public Controlador(VistaJuego vista) {
        this.vista = vista;
        this.repoMazos = new RepositorioMazos(Paths.get("datos", "mazos"));
        this.repoPartidas = new RepositorioPartidas(Paths.get("datos", "partidas"));
        vista.setControlador(this);
    }

    public void iniciar() {
        vista.iniciar();
    }

    public List<String> getMazosDisponibles() {
        List<String> lista = new ArrayList<>(List.of("Mazo Agua", "Mazo Fuego", "Mazo Rayo"));
        try {
            TreeSet<String> guardados = repoMazos.listar();
            for (String nombre : guardados) {
                if (!CreadorMazosPDefecto.esPredefinido(nombre)) {
                    lista.add(nombre);
                }
            }
        } catch (PersistenciaException e) {
            vista.mostrarError("No se pudieron listar los mazos guardados: " + e.getMessage());
        }
        return lista;
    }

    public List<String> getPartidasGuardadas() {
        try {
            return new ArrayList<>(repoPartidas.listar());
        } catch (PersistenciaException e) {
            vista.mostrarError("No se pudieron listar las partidas guardadas: " + e.getMessage());
            return List.of();
        }
    }

    public List<String> getCatalogoNombres() {
        return new ArrayList<>(CatalogoCartas.nombresDisponibles());
    }

    public String describirMazos() {
        StringBuilder sb = new StringBuilder(CreadorMazosPDefecto.describirTodos());
        try {
            TreeSet<String> guardados = repoMazos.listar();
            for (String nombre : guardados) {
                if (!CreadorMazosPDefecto.esPredefinido(nombre)) {
                    try {
                        DefinicionMazo def = repoMazos.cargar(nombre);
                        sb.append("\nMAZO PERSONALIZADO: ").append(nombre)
                        .append(" (Energía: ").append(def.tipoEnergia()).append(")\n");
                        for (Carta c : def.cartas()) {
                            sb.append(c.getNombreCarta()).append('\n');
                        }
                    } catch (EntradaInvalidaException | PersistenciaException e) {
                        sb.append("\nMAZO PERSONALIZADO: ").append(nombre)
                        .append(" [Archivo con errores: ").append(e.getMessage()).append("]\n");
                    }
                }
            }
        } catch (PersistenciaException e) {
            vista.mostrarError(e.getMessage());
        }
        return sb.toString();
    }

    public boolean guardarMazoPersonalizado(String nombreArchivo, TipoElementos energia, Map<String, Integer> seleccion) {
        try {
            if (nombreArchivo == null || CreadorMazosPDefecto.esPredefinido(nombreArchivo.trim())) {
                throw new EntradaInvalidaException("El nombre del mazo no puede estar vacío ni sobrescribir un mazo predefinido.");
            }
            if (energia == null) {
                throw new EntradaInvalidaException("Debes seleccionar un tipo de energía para el mazo.");
            }
            ArrayList<Carta> cartas = new ArrayList<>();
            for (Map.Entry<String, Integer> entry : seleccion.entrySet()) {
                int cantidad = entry.getValue() == null ? 0 : entry.getValue();
                for (int i = 0; i < cantidad; i++) {
                    cartas.add(CatalogoCartas.crear(entry.getKey()));
                }
            }
            Juego.validarMazo(cartas);
            DefinicionMazo definicion = new DefinicionMazo(nombreArchivo.trim(), energia, cartas);
            repoMazos.guardar(nombreArchivo.trim(), definicion);
            vista.mostrarMensaje("Mazo \"" + nombreArchivo.trim() + "\" guardado correctamente.");
            return true;
        } catch (EntradaInvalidaException | CartaDesconocidaException | MazoInvalidoException | PersistenciaException e) {
            vista.mostrarError(e.getMessage());
            return false;
        }
    }

    public boolean validarNombre(String nombre) {
        try {
            Juego.validarNombre(nombre);
            return true;
        } catch (EntradaInvalidaException e) {
            vista.mostrarError(e.getMessage());
            return false;
        }
    }

    private DefinicionMazo resolverMazo(String nombreMazo)
            throws MazoInvalidoException, EntradaInvalidaException, PersistenciaException {
        if (nombreMazo == null || nombreMazo.isBlank()) {
            throw new MazoInvalidoException("Debes seleccionar un mazo.");
        }
        if (CreadorMazosPDefecto.esPredefinido(nombreMazo)) {
            return CreadorMazosPDefecto.obtenerDefinicion(nombreMazo);
        }
        DefinicionMazo cargado = repoMazos.cargar(nombreMazo);
        Juego.validarMazo(cargado.cartas());
        return cargado;
    }

    public boolean iniciarPartida(String nombre1, String mazo1, String nombre2, String mazo2) {
        try {
            Juego.validarNombre(nombre1);
            Juego.validarNombre(nombre2);
            String n1 = nombre1.trim();
            String n2 = nombre2.trim();
            DefinicionMazo definicion1 = resolverMazo(mazo1);
            DefinicionMazo definicion2 = resolverMazo(mazo2);
            Juego.validarMazo(definicion1.cartas());
            Juego.validarMazo(definicion2.cartas());
            juego = new Juego(Juego.crearJugador(definicion1, n1), Juego.crearJugador(definicion2, n2));
        } catch (EntradaInvalidaException | MazoInvalidoException | ArchivoNoEncontradoException | ArchivoCorruptoException e) {
            vista.mostrarError(e.getMessage());
            return false;
        } catch (PersistenciaException e) {
            vista.mostrarError("Error al leer el mazo: " + e.getMessage());
            return false;
        }
        vista.comenzarPartida(juego);
        return true;
    }

    public boolean guardarPartida(String nombreArchivo) {
        if (juego == null) {
            vista.mostrarError("No hay una partida en curso para guardar.");
            return false;
        }
        try {
            repoPartidas.guardar(nombreArchivo, juego);
            vista.mostrarMensaje("Partida guardada en \"" + nombreArchivo.trim() + ".txt\".");
            return true;
        } catch (EntradaInvalidaException | AccionNoPermitidaException | PersistenciaException e) {
            vista.mostrarError(e.getMessage());
            return false;
        }
    }

    public boolean cargarPartida(String nombreArchivo) {
        try {
            Juego cargada = repoPartidas.cargar(nombreArchivo);
            this.juego = cargada;
            vista.comenzarPartida(juego);
            vista.mostrarMensaje("Partida \"" + nombreArchivo.trim() + "\" cargada en el turno " + juego.getTurnoNumero() + ".");
            return true;
        } catch (EntradaInvalidaException | ArchivoNoEncontradoException | ArchivoCorruptoException e) {
            vista.mostrarError(e.getMessage());
            return false;
        } catch (PersistenciaException e) {
            vista.mostrarError("No se pudo cargar la partida: " + e.getMessage());
            return false;
        }
    }

    public void procesarAccion(Accion accion) {
        try {
            Resultado r = switch (accion) {
                case ADJUNTAR_ENERGIA -> ejecutarAdjuntarEnergia();
                case PONER_BANCO -> ejecutarPonerEnBanco();
                case RETIRAR -> ejecutarRetirarActivo();
                case EVOLUCIONAR -> ejecutarEvolucionar();
                case ENTRENADOR -> ejecutarJugarEntrenador();
                case ATACAR -> ejecutarAtacar();
                case PASAR_TURNO -> juego.pasarTurno();
                case GUARDAR_PARTIDA -> null;
            };

            if (r == null) {
                return;
            }
            if (accion == Accion.PASAR_TURNO && !juego.isTerminada()) {
                vista.mostrarCambioTurno(juego.getJugadorActual());
            }
            notificar(r);

            if (accion == Accion.ATACAR && !juego.isTerminada() && juego.rivalDebeReemplazarActivo()) {
                reemplazarActivoRival();
            }
        } catch (AccionNoPermitidaException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    private Resultado ejecutarAdjuntarEnergia() throws AccionNoPermitidaException {
        juego.verificarAdjuntarEnergia();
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

    private Resultado ejecutarPonerEnBanco() throws AccionNoPermitidaException {
        Carta carta = vista.elegirCartaDeMano(juego.getJugadorActual());
        if (carta == null && !vista.requiereSeleccionPrevia()) {
            return null;
        }
        return juego.ponerEnBanco(carta);
    }

    private Resultado ejecutarRetirarActivo() throws AccionNoPermitidaException {
        juego.verificarRetirada();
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

    private Resultado ejecutarEvolucionar() throws AccionNoPermitidaException {
        Carta carta = vista.elegirCartaDeMano(juego.getJugadorActual());
        if (carta == null && !vista.requiereSeleccionPrevia()) {
            return null;
        }
        juego.verificarEvolucion(carta);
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

    private Resultado ejecutarJugarEntrenador() throws AccionNoPermitidaException {
        Carta carta = vista.elegirCartaDeMano(juego.getJugadorActual());
        if (carta == null && !vista.requiereSeleccionPrevia()) {
            return null;
        }
        juego.verificarEntrenador(carta);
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

    private Resultado ejecutarAtacar() throws AccionNoPermitidaException {
        juego.verificarAtaque();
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

    private void reemplazarActivoRival() throws AccionNoPermitidaException {
        Jugador rival = juego.getJugadorRival();
        List<Pokemon> banco = pokemonDelBanco(rival);
        if (banco.isEmpty()) {
            return;
        }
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
        vista.mostrarMensaje(r.getMensaje());
        vista.mostrarEstado(juego);
        if (juego.isTerminada()) {
            vista.anunciarGanador(juego.getGanador(), juego.getMotivoFin());
        }
    }
}