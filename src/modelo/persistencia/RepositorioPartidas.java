package modelo.persistencia;

import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.StringJoiner;
import java.util.TreeSet;
import modelo.Carta;
import modelo.CatalogoCartas;
import modelo.Juego;
import modelo.Jugador;
import modelo.excepciones.AccionNoPermitidaException;
import modelo.excepciones.ArchivoCorruptoException;
import modelo.excepciones.CartaDesconocidaException;
import modelo.excepciones.EntradaInvalidaException;
import modelo.excepciones.PersistenciaException;
import modelo.pokemones.Pokemon;

public class RepositorioPartidas {

    private static final String ACTUAL = "jugadorActual";
    private static final String RIVAL = "jugadorRival";
    private static final String VACIO = "-";

    private final Path carpeta;

    public RepositorioPartidas(Path carpeta) {
        this.carpeta = carpeta;
    }

    public TreeSet<String> listar() throws PersistenciaException {
        return ArchivosTexto.listar(carpeta);
    }

    public void guardar(String nombreArchivo, Juego juego)
            throws EntradaInvalidaException, AccionNoPermitidaException, PersistenciaException {
        juego.verificarGuardado();
        Path ruta = ArchivosTexto.ruta(carpeta, nombreArchivo);
        StringBuilder texto = new StringBuilder("[partida]\nversion=1\n");
        texto.append("turno=").append(juego.getTurnoNumero()).append('\n');
        texto.append("soporteUsado=").append(juego.isSoporteUsadoEsteTurno()).append('\n');
        texto.append("yaAtaco=").append(juego.isYaAtacoEsteTurno()).append('\n');
        escribirJugador(texto, ACTUAL, juego.getJugadorActual());
        escribirJugador(texto, RIVAL, juego.getJugadorRival());
        ArchivosTexto.escribir(ruta, texto.toString());
    }

    private static void escribirJugador(StringBuilder texto, String seccion, Jugador jugador) {
        texto.append('[').append(seccion).append("]\n");
        texto.append("nombre=").append(jugador.getNombre()).append('\n');
        texto.append("puntos=").append(jugador.getPuntos()).append('\n');
        texto.append("energia=").append(jugador.getEnergy()).append('\n');
        texto.append("tipoEnergia=").append(jugador.getTipoEnergia()).append('\n');
        texto.append("activo=").append(describir(jugador.getPokemonActivo())).append('\n');
        texto.append("banco1=").append(describir(jugador.getBanco()[0])).append('\n');
        texto.append("banco2=").append(describir(jugador.getBanco()[1])).append('\n');
        texto.append("mano=").append(nombres(jugador.getMano())).append('\n');
        texto.append("mazo=").append(nombres(jugador.getMazo())).append('\n');
    }
    private static String describir(Pokemon p) {
        if (p == null) {
            return VACIO;
        }
        return String.join("|", p.getNombreCarta(), String.valueOf(p.getDanioAcumulado()),
                String.valueOf(p.getEnergiaAcumulada()), String.valueOf(p.isTurboVelocidadUsada()),
                String.valueOf(p.isEvolucionBloqueada()));
    }

    private static String nombres(Collection<Carta> cartas) {
        StringJoiner union = new StringJoiner(";");
        for (Carta carta : cartas) {
            union.add(carta.getNombreCarta());
        }
        return union.toString();
    }
    public Juego cargar(String nombreArchivo) throws EntradaInvalidaException, PersistenciaException {
        Path ruta = ArchivosTexto.ruta(carpeta, nombreArchivo);
        LectorSecciones lector = new LectorSecciones(ArchivosTexto.leer(ruta));
        lector.verificarVersion("partida");
        Jugador actual = leerJugador(lector, ACTUAL);
        Jugador rival = leerJugador(lector, RIVAL);
        return Juego.restaurar(actual, rival, lector.entero("partida", "turno"),
                lector.booleano("partida", "soporteUsado"), lector.booleano("partida", "yaAtaco"));
    }

    private static Jugador leerJugador(LectorSecciones lector, String seccion) throws ArchivoCorruptoException {
        ArrayList<Carta> mano = leerCartas(lector.texto(seccion, "mano"));
        ArrayDeque<Carta> mazo = new ArrayDeque<>(leerCartas(lector.texto(seccion, "mazo")));
        Jugador jugador = new Jugador(lector.texto(seccion, "nombre"), lector.entero(seccion, "puntos"),
                mazo, mano, lector.entero(seccion, "energia"));
        jugador.setTipoEnergia(lector.tipo(seccion, "tipoEnergia"));
        jugador.setPokemonActivo(leerPokemon(lector.texto(seccion, "activo")));
        jugador.setBanco(leerPokemon(lector.texto(seccion, "banco1")), 0);
        jugador.setBanco(leerPokemon(lector.texto(seccion, "banco2")), 1);
        return jugador;
    }

    private static ArrayList<Carta> leerCartas(String lista) throws ArchivoCorruptoException {
        ArrayList<Carta> cartas = new ArrayList<>();
        if (!lista.isEmpty()) {
            for (String nombre : lista.split(";", -1)) {
                cartas.add(crearCarta(nombre));
            }
        }
        return cartas;
    }

    private static Carta crearCarta(String nombre) throws ArchivoCorruptoException {
        try {
            return CatalogoCartas.crear(nombre);
        } catch (CartaDesconocidaException e) {
            throw new ArchivoCorruptoException(e.getMessage(), e);
        }
    }

    private static Pokemon leerPokemon(String valor) throws ArchivoCorruptoException {
        if (valor.equals(VACIO)) {
            return null;
        }
        String[] partes = valor.split("\\|", -1);
        if (partes.length != 5) {
            throw new ArchivoCorruptoException("Pokémon mal descrito: " + valor);
        }
        if (!(crearCarta(partes[0]) instanceof Pokemon pokemon)) {
            throw new ArchivoCorruptoException(partes[0] + " no es un Pokémon y no puede estar en el campo.");
        }
        int danio = LectorSecciones.aEntero(partes[1], "daño");
        int energia = LectorSecciones.aEntero(partes[2], "energía");
        if (danio < 0 || danio >= pokemon.getPs() || energia < 0) {
            throw new ArchivoCorruptoException("Daño o energía inválidos para " + partes[0]);
        }
        pokemon.setPs(pokemon.getPs() - danio);
        pokemon.setDanioAcumulado(danio);
        pokemon.setEnergiaAcumulada(energia);
        pokemon.setTurboVelocidadUsada(LectorSecciones.aBooleano(partes[3], "turbo"));
        pokemon.setEvolucionBloqueada(LectorSecciones.aBooleano(partes[4], "bloqueada"));
        return pokemon;
    }
}
