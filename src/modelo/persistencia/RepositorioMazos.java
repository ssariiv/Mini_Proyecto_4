package modelo.persistencia;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeSet;
import modelo.Carta;
import modelo.CatalogoCartas;
import modelo.DefinicionMazo;
import modelo.TipoElementos;
import modelo.excepciones.ArchivoCorruptoException;
import modelo.excepciones.CartaDesconocidaException;
import modelo.excepciones.EntradaInvalidaException;
import modelo.excepciones.PersistenciaException;

public class RepositorioMazos {

    private final Path carpeta;

    public RepositorioMazos(Path carpeta) {
        this.carpeta = carpeta;
    }

    public void guardar(String nombreArchivo, DefinicionMazo mazo)
            throws EntradaInvalidaException, PersistenciaException {
        Path ruta = ArchivosTexto.ruta(carpeta, nombreArchivo);
        Map<String, Integer> copias = new LinkedHashMap<>();
        for (Carta carta : mazo.cartas()) {
            copias.merge(carta.getNombreCarta(), 1, Integer::sum);
        }
        StringBuilder texto = new StringBuilder("[mazo]\nversion=1\n");
        texto.append("energia=").append(mazo.tipoEnergia()).append('\n');
        texto.append("[cartas]\n");
        copias.forEach((nombre, n) -> texto.append(nombre).append('=').append(n).append('\n'));
        ArchivosTexto.escribir(ruta, texto.toString());
    }
    public DefinicionMazo cargar(String nombreArchivo)
            throws EntradaInvalidaException, PersistenciaException {
        Path ruta = ArchivosTexto.ruta(carpeta, nombreArchivo);
        LectorSecciones lector = new LectorSecciones(ArchivosTexto.leer(ruta));
        lector.verificarVersion("mazo");
        TipoElementos energia = lector.tipo("mazo", "energia");

        ArrayList<Carta> cartas = new ArrayList<>();
        for (Map.Entry<String, String> linea : lector.seccion("cartas").entrySet()) {
            int copias = LectorSecciones.aEntero(linea.getValue(), linea.getKey());
            if (copias < 1 || copias > 20) {
                throw new ArchivoCorruptoException("Cantidad de copias inválida para " + linea.getKey());
            }
            for (int i = 0; i < copias; i++) {
                try {
                    cartas.add(CatalogoCartas.crear(linea.getKey()));
                } catch (CartaDesconocidaException e) {
                    throw new ArchivoCorruptoException(e.getMessage(), e);
                }
            }
        }
        return new DefinicionMazo(nombreArchivo.trim(), energia, cartas);
    }

    public TreeSet<String> listar() throws PersistenciaException {
        return ArchivosTexto.listar(carpeta);
    }
}