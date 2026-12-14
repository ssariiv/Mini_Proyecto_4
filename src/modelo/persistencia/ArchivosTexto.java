package modelo.persistencia;

import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryIteratorException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import java.util.TreeSet;
import modelo.excepciones.ArchivoCorruptoException;
import modelo.excepciones.ArchivoNoEncontradoException;
import modelo.excepciones.EntradaInvalidaException;
import modelo.excepciones.PersistenciaException;
final class ArchivosTexto {

    private static final String EXTENSION = ".txt";
    private static final int MAX_NOMBRE = 40;

    private ArchivosTexto() {
    }
    static Path ruta(Path carpeta, String nombre) throws EntradaInvalidaException {
        if (nombre == null || !esNombreValido(nombre.trim())) {
            throw new EntradaInvalidaException("Nombre de archivo inválido. Usa de 1 a " + MAX_NOMBRE
                    + " letras, números, espacios, '-' o '_'.");
        }
        return carpeta.resolve(nombre.trim() + EXTENSION);
    }

    private static boolean esNombreValido(String nombre) {
        return !nombre.isEmpty() && nombre.length() <= MAX_NOMBRE
                && nombre.chars().allMatch(c -> Character.isLetterOrDigit(c) || c == ' ' || c == '-' || c == '_');
    }

    static List<String> leer(Path ruta) throws PersistenciaException {
        try {
            return Files.readAllLines(ruta, StandardCharsets.UTF_8);
        } catch (NoSuchFileException e) {
            throw new ArchivoNoEncontradoException("No existe el archivo: " + ruta.getFileName());
        } catch (MalformedInputException e) {
            throw new ArchivoCorruptoException("El archivo no está en UTF-8 válido: " + ruta.getFileName(), e);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer el archivo: " + ruta.getFileName(), e);
        }
    }

    static void escribir(Path ruta, String texto) throws PersistenciaException {
        try {
            Files.createDirectories(ruta.getParent());
            Files.writeString(ruta, texto, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar el archivo: " + ruta.getFileName(), e);
        }
    }
    static TreeSet<String> listar(Path carpeta) throws PersistenciaException {
        TreeSet<String> nombres = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        if (!Files.isDirectory(carpeta)) {
            return nombres;
        }
        try (DirectoryStream<Path> archivos = Files.newDirectoryStream(carpeta, "*" + EXTENSION)) {
            for (Path archivo : archivos) {
                String completo = archivo.getFileName().toString();
                String nombre = completo.substring(0, completo.length() - EXTENSION.length());
                if (esNombreValido(nombre)) {
                    nombres.add(nombre);
                }
            }
        } catch (IOException | DirectoryIteratorException e) {
            throw new PersistenciaException("No se pudo listar la carpeta: " + carpeta, e);
        }
        return nombres;
    }
}