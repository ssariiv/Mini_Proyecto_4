package vista;

import controlador.Accion;
import controlador.Controlador;
import java.util.List;
import java.util.Scanner;
import modelo.Ataque;
import modelo.Carta;
import modelo.Juego;
import modelo.Jugador;
import modelo.pokemones.Pokemon;

public class VistaConsola implements VistaJuego {

    private Controlador controlador;
    private final Scanner sc = new Scanner(System.in);
    private boolean ejecutando = true;

    @Override
    public void setControlador(Controlador controlador) {
        this.controlador = controlador;
    }

    @Override
    public void iniciar() {
        System.out.println("=== POKÉMON TCG - UNIVALLE (MODO CONSOLA) ===");
        List<String> mazos = controlador.getMazosDisponibles();

        while (true) {
            String n1 = leerNombre("Nombre Jugador 1: ");
            if (n1 == null) {
                return;
            }
            String m1 = elegirMazo(n1, mazos);
            if (m1 == null) {
                return;
            }

            String n2 = leerNombre("Nombre Jugador 2: ");
            if (n2 == null) {
                return;
            }
            String m2 = elegirMazo(n2, mazos);
            if (m2 == null) {
                return;
            }

            if (controlador.iniciarPartida(n1, m1, n2, m2)) {
                break;
            }
        }
    }

    private String leerNombre(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!sc.hasNextLine()) {
                ejecutando = false;
                return null;
            }
            String nombre = sc.nextLine();
            if (controlador.validarNombre(nombre)) {
                return nombre.trim();
            }
        }
    }

    private String elegirMazo(String jugador, List<String> mazos) {
        System.out.println("Mazos disponibles para " + jugador + ":");
        for (int i = 0; i < mazos.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + mazos.get(i));
        }
        int op = leerEntero("Elige mazo (1-" + mazos.size() + "): ", 1, mazos.size());
        return op < 0 ? null : mazos.get(op - 1);
    }

    @Override
    public void comenzarPartida(Juego juego) {
        mostrarEstado(juego);
        bucleJuego();
    }

    private void bucleJuego() {
        Accion[] opciones = Accion.values();
        while (ejecutando) {
            System.out.println("\n--- ACCIONES ---");
            for (int i = 0; i < opciones.length; i++) {
                System.out.println((i + 1) + ". " + opciones[i]);
            }
            int op = leerEntero("Selecciona una acción: ", 1, opciones.length);
            if (op < 0) {
                ejecutando = false;
                break;
            }
            controlador.procesarAccion(opciones[op - 1]);
        }
    }

    @Override
    public void mostrarEstado(Juego juego) {
        Jugador actual = juego.getJugadorActual();
        Jugador rival = juego.getJugadorRival();

        System.out.println("\n==========================================");
        System.out.println("TURNO " + juego.getTurnoNumero() + " | JUEGA: " + actual.getNombre().toUpperCase());
        System.out.println("Puntos -> " + actual.getNombre() + ": " + actual.getPuntos() + "/" + Juego.PUNTOS_VICTORIA
                + " | " + rival.getNombre() + ": " + rival.getPuntos() + "/" + Juego.PUNTOS_VICTORIA);
        System.out.println("------------------------------------------");
        System.out.println("RIVAL Activo: " + resumenPokemon(rival.getPokemonActivo()));
        System.out.println("RIVAL Banco:  [1] " + resumenPokemon(rival.getBanco()[0])
                + " | [2] " + resumenPokemon(rival.getBanco()[1]));
        System.out.println("TU Activo:    " + resumenPokemon(actual.getPokemonActivo()));
        System.out.println("TU Banco:     [1] " + resumenPokemon(actual.getBanco()[0])
                + " | [2] " + resumenPokemon(actual.getBanco()[1]));
        System.out.println("TU Mano (" + actual.getMano().size() + " cartas):");
        for (int i = 0; i < actual.getMano().size(); i++) {
            System.out.println("  " + (i + 1) + ". " + actual.getMano().get(i).getNombreCarta());
        }
        System.out.println("==========================================");
    }

    private String resumenPokemon(Pokemon p) {
        if (p == null) {
            return "Vacío";
        }
        return p.getNombreCarta() + " (PS: " + p.getPs() + ", Energía: " + p.getEnergiaAcumulada() + ")";
    }

    @Override
    public void mostrarMensaje(String texto) {
        if (texto != null && !texto.isEmpty()) {
            System.out.println("[EVENTO] " + texto);
        }
    }

    @Override
    public void mostrarError(String texto) {
        System.out.println("[ERROR] " + texto);
    }

    @Override
    public void mostrarCambioTurno(Jugador siguiente) {
        System.out.println("\n>>> Cambio de turno: ahora juega " + siguiente.getNombre() + ". Presiona ENTER...");
        if (sc.hasNextLine()) {
            sc.nextLine();
        } else {
            ejecutando = false;
        }
    }

    @Override
    public void anunciarGanador(Jugador ganador, String motivo) {
        System.out.println("\n¡VICTORIA DE " + ganador.getNombre().toUpperCase() + "!");
        System.out.println(motivo);
        ejecutando = false;
    }

    @Override
    public Carta elegirCartaDeMano(Jugador jugador) {
        List<Carta> mano = jugador.getMano();
        if (mano.isEmpty()) {
            System.out.println("Tu mano está vacía.");
            return null;
        }
        System.out.println("Elige una carta de tu mano (0 para cancelar):");
        for (int i = 0; i < mano.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + mano.get(i).getNombreCarta());
        }
        int op = leerEntero("Opción: ", 0, mano.size());
        return op <= 0 ? null : mano.get(op - 1);
    }

    @Override
    public Pokemon elegirPokemon(Jugador dueno, String mensaje, List<Pokemon> candidatos) {
        if (candidatos == null || candidatos.isEmpty()) {
            return null;
        }
        System.out.println(mensaje + " (0 para cancelar):");
        for (int i = 0; i < candidatos.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + resumenPokemon(candidatos.get(i)));
        }
        int op = leerEntero("Opción: ", 0, candidatos.size());
        return op <= 0 ? null : candidatos.get(op - 1);
    }

    @Override
    public int elegirAtaque(Pokemon atacante, List<Ataque> ataques) {
        if (ataques == null || ataques.isEmpty()) {
            return -1;
        }
        System.out.println("Elige ataque para " + atacante.getNombreCarta() + " (0 para cancelar):");
        for (int i = 0; i < ataques.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + ataques.get(i).getNombre()
            + " (Costo: " + ataques.get(i).getCosto() + ", Daño: " + ataques.get(i).getDanio() + ")");        }
        int op = leerEntero("Opción: ", 0, ataques.size());
        return op <= 0 ? -1 : op - 1;
    }

private int leerEntero(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            if (!sc.hasNextLine()) {
                return -1;
            }
            String entrada = sc.nextLine().trim();
            if (esNumeroValido(entrada)) {
                int val = Integer.parseInt(entrada);
                if (val >= min && val <= max) {
                    return val;
                }
            }
            System.out.println("Ingresa un número válido entre " + min + " y " + max + ".");
        }
    }

    private boolean esNumeroValido(String texto) {
        if (texto == null || texto.isEmpty() || texto.length() > 9) {
            return false;
        }
        for (int i = 0; i < texto.length(); i++) {
            if (!Character.isDigit(texto.charAt(i))) {
                return false;
            }
        }
        return true;
    }}