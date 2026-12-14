import controlador.Controlador;
import java.util.Scanner;
import javax.swing.SwingUtilities;
import vista.VistaConsola;
import vista.VistaGUI;

public class Main {
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        int opcion = 0;
        while (opcion == 0) {
            System.out.println("Selecciona modo de vista: [1] Interfaz Gráfica  [2] Consola");
            if (!sc.hasNextLine()) {
                return;
            }
            String entrada = sc.nextLine().trim();
            int n = esNumeroValido(entrada) ? Integer.parseInt(entrada) : 0;
            opcion = (n == 1 || n == 2) ? n : 0;
        }

        if (opcion == 2) {
            new Controlador(new VistaConsola()).iniciar();
        } else {
            SwingUtilities.invokeLater(() -> new Controlador(new VistaGUI()).iniciar());
        }
    }

    private static boolean esNumeroValido(String texto) {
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