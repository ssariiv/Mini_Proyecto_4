package modelo.persistencia;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import modelo.TipoElementos;
import modelo.excepciones.ArchivoCorruptoException;
final class LectorSecciones {
    private final Map<String, Map<String, String>> secciones = new LinkedHashMap<>();

    LectorSecciones(List<String> lineas) throws ArchivoCorruptoException {
        Map<String, String> actual = null;
        for (int i = 0; i < lineas.size(); i++) {
            String linea = lineas.get(i).replace("\uFEFF", "").trim();
            if (linea.isEmpty()) {
                continue;
            }
            if (linea.startsWith("[") && linea.endsWith("]")) {
                String nombre = linea.substring(1, linea.length() - 1);
                actual = new LinkedHashMap<>();
                if (secciones.put(nombre, actual) != null) {
                    throw new ArchivoCorruptoException("La sección [" + nombre + "] está repetida.");
                }
                continue;
            }
            int igual = linea.indexOf('=');
            if (actual == null || igual <= 0) {
                throw new ArchivoCorruptoException("Línea " + (i + 1) + " mal formada: " + linea);
            }
            if (actual.put(linea.substring(0, igual), linea.substring(igual + 1)) != null) {
                throw new ArchivoCorruptoException("Línea " + (i + 1) + ": dato repetido.");
            }
        }
    }

    Map<String, String> seccion(String nombre) throws ArchivoCorruptoException {
        Map<String, String> seccion = secciones.get(nombre);
        if (seccion == null) {
            throw new ArchivoCorruptoException("Falta la sección [" + nombre + "].");
        }
        return seccion;
    }

    String texto(String seccion, String clave) throws ArchivoCorruptoException {
        String valor = seccion(seccion).get(clave);
        if (valor == null) {
            throw new ArchivoCorruptoException("Falta el campo '" + clave + "' en [" + seccion + "].");
        }
        return valor;
    }

    int entero(String seccion, String clave) throws ArchivoCorruptoException {
        return aEntero(texto(seccion, clave), clave);
    }

    boolean booleano(String seccion, String clave) throws ArchivoCorruptoException {
        return aBooleano(texto(seccion, clave), clave);
    }

    TipoElementos tipo(String seccion, String clave) throws ArchivoCorruptoException {
        String valor = texto(seccion, clave);
        try {
            return TipoElementos.valueOf(valor);
        } catch (IllegalArgumentException e) {
            throw new ArchivoCorruptoException("Tipo de energía desconocido: " + valor, e);
        }
    }

    void verificarVersion(String seccion) throws ArchivoCorruptoException {
        if (!texto(seccion, "version").equals("1")) {
            throw new ArchivoCorruptoException("Versión de archivo no compatible.");
        }
    }

    static int aEntero(String valor, String campo) throws ArchivoCorruptoException {
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            throw new ArchivoCorruptoException("'" + campo + "' no es un número: " + valor, e);
        }
    }

    static boolean aBooleano(String valor, String campo) throws ArchivoCorruptoException {
        if (!valor.equals("true") && !valor.equals("false")) {
            throw new ArchivoCorruptoException("'" + campo + "' debe ser true o false: " + valor);
        }
        return valor.equals("true");
    }
}