package vista;

import controlador.Accion;
import controlador.Controlador;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import modelo.Ataque;
import modelo.Carta;
import modelo.Juego;
import modelo.Jugador;
import modelo.TipoElementos;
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

        while (true) {
            System.out.println("\n--- MENÚ PRINCIPAL ---");
            System.out.println("1. Nueva partida");
            System.out.println("2. Cargar partida guardada");
            System.out.println("3. Crear y guardar mazo personalizado");
            System.out.println("4. Ver mazos disponibles");
            System.out.println("0. Salir");

            int opcion = leerEntero("Selecciona una opción: ", 0, 4);
            if (opcion <= 0) {
                return;
            }
            switch (opcion) {
                case 1 -> {
                    if (flujoNuevaPartida()) {
                        return;
                    }
                }
                case 2 -> {
                    if (flujoCargarPartida()) {
                        return;
                    }
                }
                case 3 -> flujoCrearMazo();
                case 4 -> System.out.println("\n" + controlador.describirMazos());
            }
        }
    }

    private boolean flujoNuevaPartida() {
        List<String> mazos = controlador.getMazosDisponibles();
        String n1 = leerNombre("Nombre Jugador 1: ");
        if (n1 == null) {
            return true;
        }
        String m1 = elegirMazo(n1, mazos);
        if (m1 == null) {
            return true;
        }

        String n2 = leerNombre("Nombre Jugador 2: ");
        if (n2 == null) {
            return true;
        }
        String m2 = elegirMazo(n2, mazos);
        if (m2 == null) {
            return true;
        }

        return controlador.iniciarPartida(n1, m1, n2, m2);
    }

    private boolean flujoCargarPartida() {
        List<String> partidas = controlador.getPartidasGuardadas();
        if (partidas.isEmpty()) {
            System.out.println("No hay partidas guardadas en datos/partidas.");
            System.out.print("Escribe el nombre del archivo si deseas intentar cargarlo (o vacío para volver): ");
            if (!sc.hasNextLine()) {
                return true;
            }
            String manual = sc.nextLine().trim();
            return !manual.isEmpty() && controlador.cargarPartida(manual);
        }

        System.out.println("\nPartidas guardadas (0 para volver):");
        for (int i = 0; i < partidas.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + partidas.get(i));
        }
        int op = leerEntero("Elige una partida: ", 0, partidas.size());
        if (op <= 0) {
            return false;
        }
        return controlador.cargarPartida(partidas.get(op - 1));
    }

    private void flujoCrearMazo() {
        System.out.println("\n--- CREAR MAZO PERSONALIZADO (20 cartas, máx 2 copias, mín 6 básicos) ---");
        System.out.print("Nombre para guardar el mazo: ");
        if (!sc.hasNextLine()) {
            return;
        }
        String nombreMazo = sc.nextLine().trim();

        TipoElementos[] tipos = TipoElementos.values();
        System.out.println("Tipo de energía del mazo:");
        for (int i = 0; i < tipos.length; i++) {
            System.out.println("  " + (i + 1) + ". " + tipos[i]);
        }
        int idxTipo = leerEntero("Elige energía (1-" + tipos.length + "): ", 1, tipos.length);
        if (idxTipo < 0) {
            return;
        }
        TipoElementos energia = tipos[idxTipo - 1];

        List<String> catalogo = controlador.getCatalogoNombres();
        Map<String, Integer> seleccion = new LinkedHashMap<>();
        int total = 0;

        while (true) {
            System.out.println("\nCartas actuales en el mazo: " + total + "/20");
            for (int i = 0; i < catalogo.size(); i++) {
                String c = catalogo.get(i);
                int cant = seleccion.getOrDefault(c, 0);
                System.out.printf("  %2d. %-26s [%d/2]%n", (i + 1), c, cant);
            }
            System.out.println("  99. Guardar mazo ahora");
            System.out.println("   0. Cancelar y volver");

            System.out.print("Elige número de carta (o 99 para guardar, 0 para cancelar): ");
            if (!sc.hasNextLine()) {
                return;
            }
            String entrada = sc.nextLine().trim();
            if (!esNumeroValido(entrada)) {
                System.out.println("Ingresa un número válido.");
                continue;
            }
            int op = Integer.parseInt(entrada);
            if (op == 0) {
                return;
            }
            if (op == 99) {
                if (controlador.guardarMazoPersonalizado(nombreMazo, energia, seleccion)) {
                    return;
                }
                continue;
            }
            if (op < 1 || op > catalogo.size()) {
                System.out.println("Opción fuera de rango.");
                continue;
            }
            String elegida = catalogo.get(op - 1);
            int nuevasCopias = leerEntero("Cantidad para " + elegida + " (0, 1 o 2): ", 0, 2);
            if (nuevasCopias < 0) {
                return;
            }
            int previas = seleccion.getOrDefault(elegida, 0);
            if (nuevasCopias == 0) {
                seleccion.remove(elegida);
            } else {
                seleccion.put(elegida, nuevasCopias);
            }
            total += (nuevasCopias - previas);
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
        ejecutando = true;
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
            Accion seleccionada = opciones[op - 1];
            if (seleccionada == Accion.GUARDAR_PARTIDA) {
                System.out.print("Nombre del archivo para guardar la partida: ");
                if (sc.hasNextLine()) {
                    controlador.guardarPartida(sc.nextLine());
                }
            } else {
                controlador.procesarAccion(seleccionada);
            }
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
        System.out.println("Mazo restante -> " + actual.getNombre() + ": " + actual.getMazo().size()
                + " | " + rival.getNombre() + ": " + rival.getMazo().size());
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
                    + " (Costo: " + ataques.get(i).getCosto() + ", Daño: " + ataques.get(i).getDanio() + ")");
        }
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
    }
}