package vista;

import controlador.Accion;
import controlador.Controlador;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.net.URL;
import java.text.Normalizer;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import modelo.Ataque;
import modelo.Carta;
import modelo.Juego;
import modelo.Jugador;
import modelo.pokemones.Pokemon;

public class VistaGUI extends JFrame implements VistaJuego {

    private Controlador controlador;
    private Juego juego;
    private Carta cartaSeleccionada = null;

    private JLabel lblPuntos;
    private JLabel puntosActual;
    private JLabel puntosRival;
    private JLabel lblTurno;
    private JLabel lblJugadorActual;

    private JLabel activoActual;
    private JLabel banco1Actual;
    private JLabel banco2Actual;
    private JLabel activoRival;
    private JLabel banco1Rival;
    private JLabel banco2Rival;

    private JLabel energiaActivoActual;
    private JLabel psActivoActual;
    private JProgressBar barPsActivoActual;
    private JLabel energiaActivoRival;
    private JLabel psActivoRival;
    private JProgressBar barPsActivoRival;

    private JLabel lblRegistro;
    private JTextArea txtRegistro;

    private JButton btnEnergia;
    private JButton btnEntrenador;
    private JButton btnBanco;
    private JButton btnActivo;
    private JButton btnEvolucionar;
    private JButton btnAtacar;
    private JButton btnTurno;
    private JButton btnGuardar;

    private JPanel panelCartasMano;
    private final Map<String, ImageIcon> cacheIconos = new HashMap<>();

    private static class EtiquetaTranslucida extends JLabel {

        EtiquetaTranslucida() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(java.awt.Graphics g) {
            g.setColor(getBackground());
            g.fillRect(0, 0, getWidth(), getHeight());
            super.paintComponent(g);
        }
    }

    public VistaGUI() {
    }

    @Override
    public void setControlador(Controlador controlador) {
        this.controlador = controlador;
    }

    @Override
    public void iniciar() {
        new VentanaInicioPokemon(controlador).setVisible(true);
    }

    @Override
    public void comenzarPartida(Juego juego) {
        this.juego = juego;
        this.cartaSeleccionada = null;
        construirInterfaz();
        aplicarEstiloPokemonTCG();
        actualizarTablero();
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    @Override
    public boolean requiereSeleccionPrevia() {
        return true;
    }

    @Override
    public void mostrarEstado(Juego juego) {
        this.juego = juego;
        actualizarTablero();
    }

    @Override
    public void mostrarMensaje(String texto) {
        registrar(texto);
    }

    @Override
    public void mostrarError(String texto) {
        avisar(texto);
    }

    @Override
    public void mostrarCambioTurno(Jugador siguiente) {
        cartaSeleccionada = null;
        panelCartasMano.removeAll();
        panelCartasMano.revalidate();
        panelCartasMano.repaint();
        Object[] continuar = {"Continuar"};
        JOptionPane.showOptionDialog(this,
                "Turno de " + siguiente.getNombre() + "\nPresiona Continuar cuando estés listo.",
                "Cambio de turno", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
                null, continuar, continuar[0]);
    }

    @Override
    public void anunciarGanador(Jugador ganador, String motivo) {
        Object[] opciones = {"Jugar otra partida", "Salir"};
        int eleccion = JOptionPane.showOptionDialog(this,
                motivo,
                "¡Victoria de " + ganador.getNombre() + "!",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
                null, opciones, opciones[0]);
        dispose();
        if (eleccion == 0) {
            iniciar();
        } else {
            System.exit(0);
        }
    }

    @Override
    public Carta elegirCartaDeMano(Jugador jugador) {
        return cartaSeleccionada;
    }

    @Override
    public Pokemon elegirPokemon(Jugador dueno, String mensaje, List<Pokemon> candidatos) {
        return elegirPokemon(dueno, mensaje, "Seleccionar Pokémon", candidatos,
                p -> " (PS: " + p.getPs() + ", Energía: " + p.getEnergiaAcumulada() + ")");
    }

    @Override
    public int elegirAtaque(Pokemon atacante, List<Ataque> ataques) {
        String[] opciones = new String[ataques.size()];
        for (int i = 0; i < opciones.length; i++) {
            opciones[i] = (i + 1) + ". " + ataques.get(i).getNombre()
                    + " (Costo: " + ataques.get(i).getCosto() + ")";
        }
        int eleccion = JOptionPane.showOptionDialog(this,
                "¿Qué ataque deseas usar con " + atacante.getNombreCarta() + "?",
                "Elegir Ataque", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, opciones, opciones[0]);
        return eleccion == JOptionPane.CLOSED_OPTION ? -1 : eleccion;
    }

    private void construirInterfaz() {
        setTitle("Pokémon TCG - Univalle");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        PanelConFondo fondo = new PanelConFondo("/Imagenes/fondo.jpg");
        fondo.setLayout(new BorderLayout(0, 8));
        fondo.setBorder(new EmptyBorder(10, 16, 12, 16));
        fondo.add(crearBarraSuperior(), BorderLayout.NORTH);
        fondo.add(crearTablero(), BorderLayout.CENTER);
        fondo.add(crearZonaInferior(), BorderLayout.SOUTH);
        setContentPane(fondo);
    }

    private JPanel crearBarraSuperior() {
        lblPuntos = new JLabel("PUNTOS:");
        puntosActual = new EtiquetaTranslucida();
        puntosRival = new EtiquetaTranslucida();
        lblTurno = new EtiquetaTranslucida();
        lblJugadorActual = new EtiquetaTranslucida();

        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        izquierda.setOpaque(false);
        izquierda.add(lblPuntos);
        izquierda.add(puntosActual);
        izquierda.add(puntosRival);

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        derecha.setOpaque(false);
        derecha.add(lblTurno);
        derecha.add(lblJugadorActual);

        JPanel barra = new JPanel(new BorderLayout());
        barra.setOpaque(false);
        barra.add(izquierda, BorderLayout.WEST);
        barra.add(derecha, BorderLayout.EAST);
        return barra;
    }

    private JPanel crearTablero() {
        lblRegistro = new JLabel("REGISTRO DE EVENTOS");
        txtRegistro = new JTextArea(12, 28);
        JScrollPane scroll = new JScrollPane(txtRegistro);

        JPanel panelRegistro = new JPanel(new BorderLayout(0, 6));
        panelRegistro.setOpaque(false);
        panelRegistro.add(lblRegistro, BorderLayout.NORTH);
        panelRegistro.add(scroll, BorderLayout.CENTER);

        banco1Rival = crearSlot();
        activoRival = crearSlot();
        banco2Rival = crearSlot();
        banco1Actual = crearSlot();
        activoActual = crearSlot();
        banco2Actual = crearSlot();

        energiaActivoRival = new EtiquetaTranslucida();
        psActivoRival = new EtiquetaTranslucida();
        barPsActivoRival = new JProgressBar();
        energiaActivoActual = new EtiquetaTranslucida();
        psActivoActual = new EtiquetaTranslucida();
        barPsActivoActual = new JProgressBar();

        JPanel filaRival = crearFila(banco1Rival, activoRival, banco2Rival,
                energiaActivoRival, psActivoRival, barPsActivoRival);
        JPanel filaActual = crearFila(banco1Actual, activoActual, banco2Actual,
                energiaActivoActual, psActivoActual, barPsActivoActual);

        JPanel tablero = new JPanel(new GridBagLayout());
        tablero.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();

        c.gridx = 0;
        c.gridy = 0;
        c.gridheight = 2;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(4, 4, 4, 30);
        tablero.add(panelRegistro, c);

        c.gridx = 1;
        c.gridheight = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.CENTER;
        c.insets = new Insets(4, 0, 8, 0);
        c.gridy = 0;
        tablero.add(filaRival, c);
        c.gridy = 1;
        tablero.add(filaActual, c);
        return tablero;
    }

    private JLabel crearSlot() {
        return new EtiquetaTranslucida();
    }

    private JPanel envolverSlot(JLabel slot, int ancho, int alto) {
        Dimension d = new Dimension(ancho, alto);
        slot.setPreferredSize(d);
        slot.setMinimumSize(d);
        slot.setMaximumSize(d);
        slot.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel marco = new JPanel(new BorderLayout());
        marco.setOpaque(false);
        marco.setBorder(new LineBorder(Color.BLACK, 2, true));
        marco.add(slot, BorderLayout.CENTER);
        return marco;
    }

    private JPanel crearFila(JLabel banco1, JLabel activo, JLabel banco2,
            JLabel energia, JLabel ps, JProgressBar barra) {
        JPanel estadisticas = new JPanel();
        estadisticas.setOpaque(false);
        estadisticas.setLayout(new BoxLayout(estadisticas, BoxLayout.Y_AXIS));
        energia.setAlignmentX(LEFT_ALIGNMENT);
        ps.setAlignmentX(LEFT_ALIGNMENT);
        barra.setAlignmentX(LEFT_ALIGNMENT);
        barra.setMaximumSize(new Dimension(170, 16));
        barra.setPreferredSize(new Dimension(170, 16));
        estadisticas.add(energia);
        estadisticas.add(javax.swing.Box.createVerticalStrut(8));
        estadisticas.add(ps);
        estadisticas.add(javax.swing.Box.createVerticalStrut(10));
        estadisticas.add(barra);

        JPanel fila = new JPanel(new FlowLayout(FlowLayout.CENTER, 36, 0));
        fila.setOpaque(false);
        fila.add(envolverSlot(banco1, 130, 160));
        fila.add(envolverSlot(activo, 140, 190));
        fila.add(envolverSlot(banco2, 130, 160));
        fila.add(estadisticas);
        return fila;
    }

    private JPanel crearZonaInferior() {
        btnEnergia = new JButton("ADJUNTAR ENERGIA");
        btnEntrenador = new JButton("JUGAR ENTRENADOR");
        btnBanco = new JButton("PONER EN BANCO");
        btnActivo = new JButton("RETIRAR ACTIVO");
        btnEvolucionar = new JButton("EVOLUCIONAR");
        btnAtacar = new JButton("ATACAR");
        btnTurno = new JButton("PASAR TURNO");
        btnGuardar = new JButton("GUARDAR PARTIDA");

        btnEnergia.addActionListener(e -> accionAdjuntarEnergia());
        btnEntrenador.addActionListener(e -> accionJugarEntrenador());
        btnBanco.addActionListener(e -> accionPonerEnBanco());
        btnActivo.addActionListener(e -> accionRetirarActivo());
        btnEvolucionar.addActionListener(e -> accionEvolucionar());
        btnAtacar.addActionListener(e -> accionAtacar());
        btnTurno.addActionListener(e -> accionPasarTurno());
        btnGuardar.addActionListener(e -> accionGuardarPartida());

        JPanel botones = new JPanel(new GridBagLayout());
        botones.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 7, 6, 7);
        c.ipadx = 6;
        c.ipady = 6;
        c.weightx = 1;

        c.gridy = 0;
        c.gridx = 0;
        botones.add(btnEnergia, c);
        c.gridx = 1;
        botones.add(btnEntrenador, c);
        c.gridy = 1;
        c.gridx = 0;
        botones.add(btnBanco, c);
        c.gridx = 1;
        botones.add(btnActivo, c);
        c.gridy = 2;
        c.gridx = 0;
        botones.add(btnEvolucionar, c);
        c.gridx = 1;
        botones.add(btnAtacar, c);
        c.gridy = 3;
        c.gridx = 0;
        botones.add(btnTurno, c);
        c.gridx = 1;
        botones.add(btnGuardar, c);

        panelCartasMano = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        JScrollPane scrollMano = new JScrollPane(panelCartasMano,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollMano.setBorder(null);
        scrollMano.setPreferredSize(new Dimension(860, 200));

        JPanel zona = new JPanel(new BorderLayout(24, 0));
        zona.setOpaque(false);
        zona.add(botones, BorderLayout.WEST);
        zona.add(scrollMano, BorderLayout.CENTER);
        return zona;
    }

    private void aplicarEstiloPokemonTCG() {
        Font fuenteTitulo = new Font("Segoe UI", Font.BOLD, 15);
        Font fuenteBadge = new Font("Segoe UI", Font.BOLD, 13);
        Font fuenteBoton = new Font("Segoe UI", Font.BOLD, 12);

        lblPuntos.setFont(fuenteBadge);
        lblPuntos.setForeground(Color.WHITE);
        lblRegistro.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblRegistro.setForeground(Color.WHITE);

        estilizarBadge(lblTurno, new Color(20, 25, 40, 220), new Color(255, 215, 0), fuenteTitulo);
        estilizarBadge(lblJugadorActual, new Color(20, 25, 40, 220), Color.WHITE, fuenteTitulo);
        estilizarBadge(puntosActual, new Color(16, 85, 45, 230), new Color(120, 255, 170), fuenteBadge);
        estilizarBadge(puntosRival, new Color(120, 25, 35, 230), new Color(255, 150, 150), fuenteBadge);

        estilizarBadge(psActivoActual, new Color(22, 110, 50, 230), Color.WHITE, fuenteBadge);
        estilizarBadge(psActivoRival, new Color(150, 30, 40, 230), Color.WHITE, fuenteBadge);
        estilizarBadge(energiaActivoActual, new Color(20, 90, 160, 230), new Color(180, 235, 255), fuenteBadge);
        estilizarBadge(energiaActivoRival, new Color(20, 90, 160, 230), new Color(180, 235, 255), fuenteBadge);

        JLabel[] slots = {activoActual, activoRival, banco1Actual, banco2Actual, banco1Rival, banco2Rival};
        for (JLabel slot : slots) {
            slot.setBackground(new Color(15, 20, 35, 145));
            slot.setForeground(new Color(210, 225, 245));
            slot.setFont(new Font("Segoe UI", Font.BOLD, 12));
            slot.setHorizontalAlignment(SwingConstants.CENTER);
            slot.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(255, 215, 0, 180), 2, true),
                    BorderFactory.createEmptyBorder(2, 2, 2, 2)));
        }

        estilizarBoton(btnAtacar, new Color(211, 47, 47), Color.WHITE, fuenteBoton);
        estilizarBoton(btnEnergia, new Color(2, 136, 209), Color.WHITE, fuenteBoton);
        estilizarBoton(btnBanco, new Color(56, 142, 60), Color.WHITE, fuenteBoton);
        estilizarBoton(btnEvolucionar, new Color(0, 150, 136), Color.WHITE, fuenteBoton);
        estilizarBoton(btnActivo, new Color(245, 124, 0), Color.WHITE, fuenteBoton);
        estilizarBoton(btnEntrenador, new Color(123, 31, 162), Color.WHITE, fuenteBoton);
        estilizarBoton(btnTurno, new Color(255, 193, 7), new Color(25, 25, 25), fuenteBoton);
        estilizarBoton(btnGuardar, new Color(55, 71, 79), Color.WHITE, fuenteBoton);

        panelCartasMano.setOpaque(true);
        panelCartasMano.setBackground(new Color(12, 16, 28));
        panelCartasMano.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(100, 181, 246), 2),
                " TU MANO (Haz clic en una carta para seleccionarla) ",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12),
                new Color(144, 202, 249)));

        txtRegistro.setBackground(new Color(15, 20, 32));
        txtRegistro.setForeground(new Color(230, 240, 255));
        txtRegistro.setFont(new Font("Consolas", Font.PLAIN, 12));
        txtRegistro.setEditable(false);
        txtRegistro.setLineWrap(true);
        txtRegistro.setWrapStyleWord(true);
    }

    private void estilizarBadge(JLabel lbl, Color fondo, Color texto, Font fuente) {
        lbl.setBackground(fondo);
        lbl.setForeground(texto);
        lbl.setFont(fuente);
        lbl.setHorizontalAlignment(SwingConstants.CENTER);
        lbl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 255, 255, 90), 1, true),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
    }

    private void estilizarBoton(JButton btn, Color fondo, Color texto, Font fuente) {
        btn.setBackground(fondo);
        btn.setForeground(texto);
        btn.setFont(fuente);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 255, 255, 140), 1, true),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)));
    }

    private void mostrarImagen(JLabel label, String nombreCarta, int ancho, int alto) {
        ImageIcon icono = cargarIcono(nombreCarta, ancho, alto);
        if (icono == null) {
            label.setIcon(null);
            label.setText(nombreCarta);
            return;
        }
        label.setIcon(icono);
        label.setText("");
    }

    private ImageIcon cargarIcono(String nombreCarta, int ancho, int alto) {
        String clave = nombreCarta + "_" + ancho + "x" + alto;
        if (cacheIconos.containsKey(clave)) {
            return cacheIconos.get(clave);
        }
        String base = normalizarNombreArchivo(nombreCarta);
        URL url = getClass().getResource("/Imagenes/" + base + ".jpg");
        if (url == null) {
            url = getClass().getResource("/Imagenes/" + base.toLowerCase() + ".jpg");
        }
        if (url == null) {
            return null;
        }
        Image img = new ImageIcon(url).getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
        ImageIcon icono = new ImageIcon(img);
        cacheIconos.put(clave, icono);
        return icono;
    }

    private String normalizarNombreArchivo(String nombreCarta) {
        return Normalizer.normalize(nombreCarta, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replace(" ", "");
    }

    private void actualizarTablero() {
        Jugador actual = juego.getJugadorActual();
        Jugador rival = juego.getJugadorRival();

        lblTurno.setText("TURNO: " + juego.getTurnoNumero());
        lblJugadorActual.setText("JUEGA " + actual.getNombre().toUpperCase());
        puntosActual.setText(actual.getNombre() + " " + actual.getPuntos() + "/" + Juego.PUNTOS_VICTORIA);
        puntosRival.setText(rival.getNombre() + " " + rival.getPuntos() + "/" + Juego.PUNTOS_VICTORIA);

        mostrarActivo(activoActual, psActivoActual, energiaActivoActual, barPsActivoActual, actual.getPokemonActivo());
        mostrarActivo(activoRival, psActivoRival, energiaActivoRival, barPsActivoRival, rival.getPokemonActivo());

        mostrarEspacioBanco(banco1Actual, actual.getBanco()[0], "BANCO 1");
        mostrarEspacioBanco(banco2Actual, actual.getBanco()[1], "BANCO 2");
        mostrarEspacioBanco(banco1Rival, rival.getBanco()[0], "BANCO 1");
        mostrarEspacioBanco(banco2Rival, rival.getBanco()[1], "BANCO 2");

        cargarMano();
    }

    private void mostrarActivo(JLabel imagen, JLabel ps, JLabel energia, JProgressBar barPs, Pokemon activo) {
        if (activo != null) {
            mostrarImagen(imagen, activo.getNombreCarta(), 140, 190);
            ps.setText("PS " + activo.getPs());
            barPs.setMaximum(Math.max(1, activo.getPs() + activo.getDanioAcumulado()));
            barPs.setValue(Math.max(0, activo.getPs()));
            energia.setText("ENERGIA: " + activo.getEnergiaAcumulada());
        } else {
            imagen.setIcon(null);
            imagen.setText("SIN ACTIVO");
            ps.setText("PS 0");
            barPs.setValue(0);
            energia.setText("ENERGIA: 0");
        }
    }

    private void mostrarEspacioBanco(JLabel label, Pokemon pokemon, String textoVacio) {
        if (pokemon != null) {
            mostrarImagen(label, pokemon.getNombreCarta(), 130, 160);
        } else {
            label.setIcon(null);
            label.setText(textoVacio);
        }
    }

    private void cargarMano() {
        panelCartasMano.removeAll();
        cartaSeleccionada = null;
        for (Carta carta : juego.getJugadorActual().getMano()) {
            JButton boton = new JButton();
            boton.setPreferredSize(new Dimension(96, 132));
            boton.setIcon(cargarIcono(carta.getNombreCarta(), 90, 126));
            if (boton.getIcon() == null) {
                boton.setText(carta.getNombreCarta());
            }
            boton.addActionListener(e -> seleccionarCarta(carta, boton));
            panelCartasMano.add(boton);
        }
        panelCartasMano.revalidate();
        panelCartasMano.repaint();
    }

    private void seleccionarCarta(Carta carta, JButton boton) {
        for (java.awt.Component c : panelCartasMano.getComponents()) {
            ((JButton) c).setBorder(UIManager.getBorder("Button.border"));
        }
        cartaSeleccionada = carta;
        boton.setBorder(BorderFactory.createLineBorder(Color.RED, 3));
    }

    private void avisar(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    private void registrar(String mensaje) {
        if (mensaje != null && !mensaje.isEmpty()) {
            txtRegistro.append(mensaje + "\n");
            txtRegistro.setCaretPosition(txtRegistro.getDocument().getLength());
        }
    }

    private String etiquetaPosicion(Jugador dueno, Pokemon p) {
        int pos = Juego.posicionEn(dueno, p);
        return pos == Juego.ACTIVO ? "Activo" : "Banco " + (pos + 1);
    }

    private Pokemon elegirPokemon(Jugador dueno, String mensaje, String titulo,
            List<Pokemon> candidatos, Function<Pokemon, String> detalle) {
        if (candidatos == null || candidatos.isEmpty()) {
            return null;
        }
        String[] etiquetas = new String[candidatos.size()];
        for (int i = 0; i < candidatos.size(); i++) {
            Pokemon p = candidatos.get(i);
            etiquetas[i] = etiquetaPosicion(dueno, p) + ": " + p.getNombreCarta() + detalle.apply(p);
        }
        Object seleccion = JOptionPane.showInputDialog(this, mensaje, titulo,
                JOptionPane.QUESTION_MESSAGE, null, etiquetas, etiquetas[0]);
        if (seleccion == null) {
            return null;
        }
        for (int i = 0; i < etiquetas.length; i++) {
            if (etiquetas[i].equals(seleccion.toString())) {
                return candidatos.get(i);
            }
        }
        return null;
    }

    private void accionAdjuntarEnergia() {
        controlador.procesarAccion(Accion.ADJUNTAR_ENERGIA);
    }

    private void accionPonerEnBanco() {
        controlador.procesarAccion(Accion.PONER_BANCO);
    }

    private void accionRetirarActivo() {
        controlador.procesarAccion(Accion.RETIRAR);
    }

    private void accionEvolucionar() {
        controlador.procesarAccion(Accion.EVOLUCIONAR);
    }

    private void accionJugarEntrenador() {
        controlador.procesarAccion(Accion.ENTRENADOR);
    }

    private void accionAtacar() {
        controlador.procesarAccion(Accion.ATACAR);
    }

    private void accionPasarTurno() {
        controlador.procesarAccion(Accion.PASAR_TURNO);
    }

    private void accionGuardarPartida() {
        String nombre = JOptionPane.showInputDialog(
                this,
                "Nombre del archivo para guardar la partida:",
                "Guardar Partida",
                JOptionPane.QUESTION_MESSAGE);
        if (nombre != null) {
            controlador.guardarPartida(nombre);
        }
    }
}