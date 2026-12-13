package modelo;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import modelo.excepciones.AccionNoPermitidaException;
import modelo.excepciones.EntradaInvalidaException;
import modelo.excepciones.MazoInvalidoException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import modelo.CartasEntrenador.CartaEntrenador;
import modelo.pokemones.Pokemon;
import modelo.pokemones.Evo.PokemonEvo;

public class Juego {
    public static final int PUNTOS_VICTORIA = 3;

    public static final int ACTIVO = -1;

    public static final int NO_EN_JUEGO = -2;

    private Jugador jugadorActual;
    private Jugador jugadorRival;
    private int turnoNumero = 1;
    private boolean soporteUsadoEsteTurno = false;
    private boolean yaAtacoEsteTurno = false;

    private boolean terminada = false;
    private Jugador ganador = null;
    private String motivoFin = "";

    public Juego(Jugador jugador1, Jugador jugador2) {
        this.jugadorActual = jugador1;
        this.jugadorRival = jugador2;
        if (jugadorActual.getEnergy() < 1) {
            jugadorActual.setEnergy(1);
        }
    }

    public Jugador getJugadorActual() {
        return jugadorActual;
    }

    public Jugador getJugadorRival() {
        return jugadorRival;
    }

    public int getTurnoNumero() {
        return turnoNumero;
    }

    public boolean isTerminada() {
        return terminada;
    }

    public Jugador getGanador() {
        return ganador;
    }

    public String getMotivoFin() {
        return motivoFin;
    }

        public boolean isSoporteUsadoEsteTurno() {
        return soporteUsadoEsteTurno;
    }

    public boolean isYaAtacoEsteTurno() {
        return yaAtacoEsteTurno;
    }

    // Arma una partida con el estado que se leyó de un archivo.
    public static Juego restaurar(Jugador actual, Jugador rival, int turno, boolean soporteUsado, boolean yaAtaco) {
        int energiaGuardada = actual.getEnergy();
        Juego juego = new Juego(actual, rival);   // el constructor le pone 1 de energía si tenía 0 así que le devolvemos la que tenía guardada
        actual.setEnergy(energiaGuardada);        
        juego.turnoNumero = turno;
        juego.soporteUsadoEsteTurno = soporteUsado;
        juego.yaAtacoEsteTurno = yaAtaco;
        return juego;
    }

    public List<Pokemon> pokemonEnJuego() {
        return pokemonEnJuego(jugadorActual);
    }

    public static List<Pokemon> pokemonEnJuego(Jugador jugador) {
        List<Pokemon> lista = new ArrayList<>();
        if (jugador.getPokemonActivo() != null) {
            lista.add(jugador.getPokemonActivo());
        }
        for (Pokemon p : jugador.getBanco()) {
            if (p != null) {
                lista.add(p);
            }
        }
        return lista;
    }

    public int posicionDe(Pokemon pokemon) {
        return posicionEn(jugadorActual, pokemon);
    }

    public static int posicionEn(Jugador jugador, Pokemon pokemon) {
        if (pokemon == null) {
            return NO_EN_JUEGO;
        }
        if (pokemon == jugador.getPokemonActivo()) {
            return ACTIVO;
        }
        for (int i = 0; i < jugador.getBanco().length; i++) {
            if (jugador.getBanco()[i] == pokemon) {
                return i;
            }
        }
        return NO_EN_JUEGO;
    }

    private static boolean hayBanco(Jugador jugador) {
        for (Pokemon p : jugador.getBanco()) {
            if (p != null) {
                return true;
            }
        }
        return false;
    }

    public void verificarAdjuntarEnergia() throws AccionNoPermitidaException {
        if (jugadorActual.getEnergy() < 1) {
            throw new AccionNoPermitidaException("Ya usaste tu energía de este turno.");
        }
        if (pokemonEnJuego().isEmpty()) {
            throw new AccionNoPermitidaException("No tienes Pokémon en el campo para adjuntar energía.");
        }
        
    }

    public Resultado adjuntarEnergia(Pokemon destino) throws AccionNoPermitidaException {

        verificarAdjuntarEnergia();
        
        if (posicionDe(destino) == NO_EN_JUEGO) {
            throw new AccionNoPermitidaException("Ese Pokémon no está en tu campo.");
        }
        destino.setEnergiaAcumulada(destino.getEnergiaAcumulada() + 1);
        jugadorActual.setEnergy(jugadorActual.getEnergy() - 1);
        return Resultado.ok(jugadorActual.getNombre() + " adjuntó 1 energía a " + destino.getNombreCarta() + ".");
    }

    public boolean requiereObjetivo(Carta carta) {
        return carta instanceof CartaEntrenador && ((CartaEntrenador) carta).requiereObjetivo();
    }

    public String getAvisoObjetivo(Carta carta) {
        return carta instanceof CartaEntrenador ? ((CartaEntrenador) carta).getAvisoObjetivo() : "";
    }

    public void verificarEntrenador(Carta carta) throws AccionNoPermitidaException {
        if (carta == null) {
            throw new AccionNoPermitidaException("Primero selecciona una carta de Entrenador de tu mano.");
        }
        if (!(carta instanceof CartaEntrenador)) {
            throw new AccionNoPermitidaException("La carta seleccionada no es una carta de Entrenador.");
        }
        CartaEntrenador entrenador = (CartaEntrenador) carta;
        if (entrenador.isSupport() && soporteUsadoEsteTurno) {
            throw new AccionNoPermitidaException("Ya jugaste una carta de Partidario en este turno.");
        }
        if (entrenador.requiereObjetivo() && pokemonEnJuego().isEmpty()) {
            throw new AccionNoPermitidaException("No tienes Pokémon en juego para aplicar esta carta.");
        }
        
    }

    public Resultado jugarEntrenador(Carta carta, Pokemon objetivo) throws AccionNoPermitidaException {

        verificarEntrenador(carta);
        
        if (!jugadorActual.getMano().contains(carta)) {
            throw new AccionNoPermitidaException("Esa carta no está en tu mano.");
        }
        CartaEntrenador entrenador = (CartaEntrenador) carta;
        if (entrenador.requiereObjetivo() && posicionDe(objetivo) == NO_EN_JUEGO) {
            throw new AccionNoPermitidaException("Debes elegir un Pokémon de tu campo como objetivo.");
        }

        if (!entrenador.ActivarCarta(jugadorActual, objetivo)) {
            throw new AccionNoPermitidaException(entrenador.getMensaje().isEmpty()
                    ? "No se pudo activar la carta en este momento." : entrenador.getMensaje());
        }
        if (entrenador.isSupport()) {
            soporteUsadoEsteTurno = true;
        }
        jugadorActual.getMano().remove(carta);
        return Resultado.ok(jugadorActual.getNombre() + " jugó " + entrenador.getNombreCarta()
                + (objetivo != null ? " en " + objetivo.getNombreCarta() : "") + "."
                + (entrenador.getMensaje().isEmpty() ? "" : "\n" + entrenador.getMensaje()));
    }

    public Resultado ponerEnBanco(Carta carta) throws AccionNoPermitidaException {
        if (carta == null) {
            throw new AccionNoPermitidaException("Primero selecciona una carta de tu mano.");
        }
        if (!(carta instanceof Pokemon) || (carta instanceof PokemonEvo)) {
            throw new AccionNoPermitidaException("Solo puedes bajar Pokémon básicos al campo.");
        }
        if (!jugadorActual.getMano().contains(carta)) {
            throw new AccionNoPermitidaException("Esa carta no está en tu mano.");
        }
        Pokemon pokemon = (Pokemon) carta;

        if (jugadorActual.getPokemonActivo() == null) {
            return colocarComoActivo(pokemon);
        }
        return colocarEnBanco(pokemon);
    }

    private Resultado colocarComoActivo(Pokemon pokemon) {
        jugadorActual.setPokemonActivo(pokemon);
        jugadorActual.getMano().remove(pokemon);
        pokemon.setEvolucionBloqueada(true);
        return Resultado.ok(jugadorActual.getNombre() + " colocó a " + pokemon.getNombreCarta() + " como Activo.");
    }

    private Resultado colocarEnBanco(Pokemon pokemon) throws AccionNoPermitidaException {
        for (int i = 0; i < jugadorActual.getBanco().length; i++) {
            if (jugadorActual.getBanco()[i] == null) {
                jugadorActual.setBanco(pokemon, i);
                jugadorActual.getMano().remove(pokemon);
                pokemon.setEvolucionBloqueada(true);
                return Resultado.ok(jugadorActual.getNombre() + " puso a " + pokemon.getNombreCarta()
                        + " en Banco " + (i + 1) + ".");
            }
        }
        throw new AccionNoPermitidaException("Tu banco ya está lleno (máximo 2 Pokémon).");
    }

    public void verificarRetirada() throws AccionNoPermitidaException {
        Pokemon activo = jugadorActual.getPokemonActivo();
        if (activo == null) {
            throw new AccionNoPermitidaException("No tienes un Pokémon Activo para retirar.");
        }
        if (!hayBanco(jugadorActual)) {
            throw new AccionNoPermitidaException("No tienes Pokémon en el banco para reemplazar al Activo.");
        }
        int costo = activo.getCostoRetirada();
        if (activo.getEnergiaAcumulada() < costo) {
            throw new AccionNoPermitidaException("Energía insuficiente para retirar a " + activo.getNombreCarta()
                    + " (requiere " + costo + " de energía).");
        }
        
    }

    public Resultado retirarActivo(int posicionBanco) throws AccionNoPermitidaException {

        verificarRetirada();
        
        if (posicionBanco < 0 || posicionBanco >= jugadorActual.getBanco().length
                || jugadorActual.getBanco()[posicionBanco] == null) {
            throw new AccionNoPermitidaException("Ese lugar del banco está vacío.");
        }
        Pokemon activo = jugadorActual.getPokemonActivo();
        if (!activo.PuedeRetirada()) {
            throw new AccionNoPermitidaException("No tienes energía suficiente para retirar a " + activo.getNombreCarta() + ".");
        }
        Pokemon nuevoActivo = activo.retirar(jugadorActual, posicionBanco + 1, activo);
        jugadorActual.setPokemonActivo(nuevoActivo);
        return Resultado.ok(jugadorActual.getNombre() + " retiró a " + activo.getNombreCarta()
                + " y envió a " + nuevoActivo.getNombreCarta() + " como Activo.");
    }

    public void verificarAtaque() throws AccionNoPermitidaException {
        if (terminada) {
            throw new AccionNoPermitidaException("La partida ya terminó.");
        }
        if (turnoNumero == 1) {
            throw new AccionNoPermitidaException("El primer jugador no puede atacar en su primer turno.");
        }
        Pokemon pokemonAtacante = jugadorActual.getPokemonActivo();
        Pokemon pokemonDefensor = jugadorRival.getPokemonActivo();
        if (pokemonAtacante == null) {
            throw new AccionNoPermitidaException("No tienes un Pokémon Activo para atacar.");
        }
        if (pokemonDefensor == null) {
            throw new AccionNoPermitidaException("El rival no tiene un Pokémon Activo.");
        }
        if (yaAtacoEsteTurno) {
            throw new AccionNoPermitidaException("Ya atacaste en este turno. Pasa el turno.");
        }
        Ataque primero = pokemonAtacante.getAtaques().get(0);
        if (pokemonAtacante.getEnergiaAcumulada() < primero.getCosto()) {
            throw new AccionNoPermitidaException("No tienes suficiente energía para atacar (necesitas " + primero.getCosto() + ").");
        }
        
    }

    public List<Ataque> ataquesDisponibles() {
        List<Ataque> disponibles = new ArrayList<>();
        Pokemon pokemonAtacante = jugadorActual.getPokemonActivo();
        if (pokemonAtacante == null) {
            return disponibles;
        }
        ArrayList<Ataque> ataques = pokemonAtacante.getAtaques();
        if (!ataques.isEmpty() && ataques.get(0).getCosto() <= pokemonAtacante.getEnergiaAcumulada()) {
            disponibles.add(ataques.get(0));
            if (pokemonAtacante.isEX() && ataques.size() > 1
                    && ataques.get(1).getCosto() <= pokemonAtacante.getEnergiaAcumulada()) {
                disponibles.add(ataques.get(1));
            }
        }
        return disponibles;
    }

    public Resultado atacar(int indiceAtaque) throws AccionNoPermitidaException {

    verificarAtaque();
    
    if (indiceAtaque < 0 || indiceAtaque >= ataquesDisponibles().size()) {
        throw new AccionNoPermitidaException("Ese ataque no está disponible.");
    }
    Pokemon pokemonAtacante = jugadorActual.getPokemonActivo();
    Pokemon pokemonDefensor = jugadorRival.getPokemonActivo();
    Ataque ataque = pokemonAtacante.getAtaques().get(indiceAtaque);
    int psAntes = pokemonDefensor.getPs();

    pokemonAtacante.atacar(indiceAtaque, pokemonDefensor);
    yaAtacoEsteTurno = true;

    int danio = psAntes - pokemonDefensor.getPs();
    int bono = danio - ataque.getDanio();

    String mensaje = pokemonAtacante.getNombreCarta() + " usó " + ataque.getNombre()
            + " contra " + pokemonDefensor.getNombreCarta() + " e hizo " + danio + " de daño";
    if (bono > 0) {
        mensaje += " (+" + bono + " por debilidad)";
    }
    mensaje += ".";

    if (pokemonDefensor.getPs() > 0) {
        mensaje += " A " + pokemonDefensor.getNombreCarta() + " le quedan " + pokemonDefensor.getPs() + " PS.";
    } else {
        mensaje += VerificarPuntos(jugadorActual, jugadorRival);
        VerificarGanador(jugadorActual, jugadorRival);
    }
    return Resultado.ok(mensaje);
}

    private String VerificarPuntos(Jugador atacante, Jugador defensor) {
        Pokemon pokemonDefensor = defensor.getPokemonActivo();
        String mensaje = "\n¡" + pokemonDefensor.getNombreCarta() + " ha sido derrotado!";
        if (pokemonDefensor.isEX()) {
            atacante.setPuntos(atacante.getPuntos() + 2);
            mensaje += "\n" + atacante.getNombre() + " gana 2 puntos por derrotar a un Pokémon EX.";
        } else {
            atacante.setPuntos(atacante.getPuntos() + 1);
            mensaje += "\n" + atacante.getNombre() + " gana 1 punto.";
        }

        defensor.setPokemonActivo(null);
        return mensaje;
    }

    private void VerificarGanador(Jugador atacante, Jugador defensor) {
        if (atacante.getPuntos() >= PUNTOS_VICTORIA) {
            terminar(atacante, "¡" + atacante.getNombre() + " gana el juego con "
                    + atacante.getPuntos() + " puntos!");
        } else if (!hayBanco(defensor)) {
            terminar(atacante, defensor.getNombre() + " se quedó sin Pokémon en juego.\n¡"
                    + atacante.getNombre() + " gana la partida!");
        }
    }

    public boolean rivalDebeReemplazarActivo() {
        return !terminada && jugadorRival.getPokemonActivo() == null && hayBanco(jugadorRival);
    }

public Resultado reemplazarActivoRival(int posicionBanco) throws AccionNoPermitidaException { 
        if (!rivalDebeReemplazarActivo()) {
            throw new AccionNoPermitidaException("El rival no necesita reemplazar a su Pokémon Activo.");
        }
        if (posicionBanco < 0 || posicionBanco >= jugadorRival.getBanco().length
                || jugadorRival.getBanco()[posicionBanco] == null) {
            throw new AccionNoPermitidaException("Ese lugar del banco está vacío.");
        }
        Pokemon nuevoActivo = jugadorRival.getBanco()[posicionBanco];
        jugadorRival.setBanco(null, posicionBanco);
        jugadorRival.setPokemonActivo(nuevoActivo);
        return Resultado.ok(nuevoActivo.getNombreCarta() + " pasa a ser el Activo de " + jugadorRival.getNombre() + ".");
    }

        public static void validarNombre(String nombre) throws EntradaInvalidaException {
        if (nombre == null || nombre.isBlank()) {
            throw new EntradaInvalidaException("El nombre del entrenador no puede estar vacío.");
        }
    }
    public Resultado pasarTurno() throws AccionNoPermitidaException {
        if (terminada) {
            throw new AccionNoPermitidaException("La partida ya terminó.");
        }
        if (jugadorActual.getPokemonActivo() == null) {
            throw new AccionNoPermitidaException("Debes colocar un Pokémon Activo antes de pasar el turno.");
        }

        soporteUsadoEsteTurno = false;
        yaAtacoEsteTurno = false;
        resetearTurbo(jugadorActual);

        Jugador temp = jugadorActual;
        jugadorActual = jugadorRival;
        jugadorRival = temp;
        turnoNumero++;

        String mensaje = "----------------------------------\n"
                + "Turno " + turnoNumero + ": juega " + jugadorActual.getNombre();

        if (turnoNumero >= 3) {
            if (!jugadorActual.getMazo().isEmpty()) {
                Carta robada = jugadorActual.getMazo().pop();
                jugadorActual.getMano().add(robada);
                mensaje += "\n" + jugadorActual.getNombre() + " robó: " + robada.getNombreCarta();
            } else {
                terminar(jugadorRival, jugadorActual.getNombre() + " se quedó sin cartas en el mazo.\n¡"
                        + jugadorRival.getNombre() + " gana la partida!");
                return Resultado.ok(mensaje);
            }
        }

        if (jugadorActual.getEnergy() < 1) {
            jugadorActual.setEnergy(1);
        }
        return Resultado.ok(mensaje);
    }

    private void terminar(Jugador vencedor, String motivo) {
        terminada = true;
        ganador = vencedor;
        motivoFin = motivo;
    }

    private static void resetearTurbo(Jugador jugador) {
        if (jugador.getPokemonActivo() != null) {
            jugador.getPokemonActivo().setTurboVelocidadUsada(false);
            jugador.getPokemonActivo().setEvolucionBloqueada(false);
        }
        for (Pokemon p : jugador.getBanco()) {
            if (p != null) {
                p.setTurboVelocidadUsada(false);
                p.setEvolucionBloqueada(false);
            }
        }
    }

    public List<Pokemon> objetivosDeEvolucion(Carta carta) {
        List<Pokemon> objetivos = new ArrayList<>();
        if (carta instanceof PokemonEvo) {
            PokemonEvo evo = (PokemonEvo) carta;
            for (Pokemon p : pokemonEnJuego()) {
                if (evo.puedeEvolucionarSobre(p)) {
                    objetivos.add(p);
                }
            }
        }
        return objetivos;
    }

    public void verificarEvolucion(Carta carta) throws AccionNoPermitidaException {
        if (carta == null) {
            throw new AccionNoPermitidaException("Primero selecciona una carta de Evolución de tu mano.");
        }
        if (!(carta instanceof PokemonEvo)) {
            throw new AccionNoPermitidaException("La carta seleccionada no es una Evolución.");
        }
        if (turnoNumero <= 2) {
            throw new AccionNoPermitidaException("No puedes evolucionar en tu primer turno.");
        }
        PokemonEvo evo = (PokemonEvo) carta;
        if (objetivosDeEvolucion(carta).isEmpty()) {
            throw new AccionNoPermitidaException("No tienes a " + evo.getEvolucionaDe() + " en el campo para evolucionarlo a "
                    + evo.getNombreCarta() + ".");
        }
        
    }

    public Resultado evolucionar(Carta carta, Pokemon objetivo) throws AccionNoPermitidaException {
        
        verificarEvolucion(carta);
        
        if (!jugadorActual.getMano().contains(carta)) {
            throw new AccionNoPermitidaException("Esa carta no está en tu mano.");
        }
        PokemonEvo evo = (PokemonEvo) carta;
        int posicion = posicionDe(objetivo);
        if (posicion == NO_EN_JUEGO) {
            throw new AccionNoPermitidaException("Ese Pokémon no está en tu campo.");
        }
        if (!evo.puedeEvolucionarSobre(objetivo)) {
            throw new AccionNoPermitidaException(evo.getNombreCarta() + " no puede evolucionar a partir de "
                    + objetivo.getNombreCarta() + ".");
        }
        if (objetivo.isEvolucionBloqueada()) {
            throw new AccionNoPermitidaException(objetivo.getNombreCarta() + " no puede evolucionar en este turno "
                    + "(entró en juego o ya evolucionó este turno).");
        }

        evo.heredarEstadoDe(objetivo);

        if (posicion == ACTIVO) {
            jugadorActual.setPokemonActivo(evo);
        } else {
            jugadorActual.setBanco(evo, posicion);
        }
        jugadorActual.getMano().remove(carta);
        return Resultado.ok(jugadorActual.getNombre() + " evolucionó a " + objetivo.getNombreCarta()
                + " en " + evo.getNombreCarta() + ".");
    }

    public static int valorRandom(ArrayList<Carta> mazo) {
        Random rand = new Random();
        int num = rand.nextInt(mazo.size());
        return num;
    }

    public static Jugador crearJugador(DefinicionMazo definicion, String nombre) {
        ArrayList<Carta> cartas = definicion.cartas();
        ArrayList<Carta> mano = CrearManoInicial(cartas);
        Collections.shuffle(cartas);
        // Lo que queda del mazo después de repartir la mano se guarda como pila (Deque).
        Jugador jugador = new Jugador(nombre, 0, new ArrayDeque<>(cartas), mano, 0);
        jugador.setTipoEnergia(definicion.tipoEnergia());
        return jugador;
    }

    public static void validarMazo(ArrayList<Carta> mazo) throws MazoInvalidoException {
        if (mazo.size() != 20) {
            throw new MazoInvalidoException("El mazo debe tener exactamente 20 cartas (tiene " + mazo.size() + ").");
        }
        Map<String, Integer> copias = new HashMap<>();
        int basicos = 0;
        for (Carta carta : mazo) {
            int n = copias.getOrDefault(carta.getNombreCarta(), 0) + 1;
            copias.put(carta.getNombreCarta(), n);
            if (n > 2) {
                throw new MazoInvalidoException("El mazo tiene más de 2 copias de " + carta.getNombreCarta() + ".");
            }
            if (carta.getTipoCarta() == TipoCarta.POKEMON && !(carta instanceof PokemonEvo)) {
                basicos++;
            }
        }
        if (basicos < 6) {
            throw new MazoInvalidoException("El mazo debe tener al menos 6 Pokémon básicos (tiene " + basicos + ").");
        }
    }

    public static ArrayList<Carta> CrearManoInicial(ArrayList<Carta> mazo) {
        ArrayList<Carta> mano;
        do {
            mano = new ArrayList<>();
            for (int i = 0; i < 5; i++) {
                int num = valorRandom(mazo);
                Carta c = mazo.get(num);
                mano.add(c);
                mazo.remove(num);
            }
            if (!tienePokemon(mano)) {
                mazo.addAll(mano);
            }
        } while (!tienePokemon(mano));
        return mano;
    }

    private static boolean tienePokemon(ArrayList<Carta> mano) {
        for (Carta c : mano) {
            if (c.getTipoCarta() == TipoCarta.POKEMON && !(c instanceof PokemonEvo)) {
                return true;
            }
        }
        return false;
    }
}