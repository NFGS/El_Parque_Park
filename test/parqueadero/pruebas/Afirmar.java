package parqueadero.pruebas;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * Aserciones y captura de la consola para las pruebas planas. Un fallo lanza
 * {@link AssertionError} con el texto del caso. {@code igual} añade lo esperado y lo obtenido;
 * {@code contiene} y {@code noContiene} añaden el texto impreso. {@code contieneLinea} y
 * {@code noContieneLinea} comparan líneas completas. {@code lanza} comprueba que una acción
 * lance la excepción indicada.
 */
final class Afirmar {

    private Afirmar() {
    }

    /**
     * Comprueba que el valor obtenido sea igual al esperado, según {@link Objects#equals}.
     *
     * @param esperado valor que debe obtenerse
     * @param real     valor obtenido
     * @param mensaje  descripción del caso que se verifica
     */
    static void igual(Object esperado, Object real, String mensaje) {
        if (!Objects.equals(esperado, real)) {
            throw new AssertionError(
                    mensaje + ": se esperaba <" + esperado + "> pero fue <" + real + ">");
        }
    }

    /**
     * Comprueba que la condición sea verdadera.
     *
     * @param condicion condición que debe cumplirse
     * @param mensaje   descripción del caso que se verifica
     */
    static void verdadero(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }

    /**
     * Comprueba que la acción lance una excepción del tipo indicado o de un subtipo. Si no lanza
     * ninguna, o lanza otra, falla con el texto del caso y el tipo esperado. Si la lanza, devuelve
     * la excepción capturada, para que el llamador pueda revisar su mensaje.
     *
     * @param tipo    clase de la excepción que debe lanzarse
     * @param accion  acción que debe fallar con esa excepción
     * @param mensaje descripción del caso que se verifica
     * @return la excepción lanzada por la acción
     */
    static RuntimeException lanza(Class<? extends RuntimeException> tipo, Runnable accion,
            String mensaje) {
        try {
            accion.run();
        } catch (RuntimeException excepcion) {
            if (tipo.isInstance(excepcion)) {
                return excepcion;
            }
            throw new AssertionError(mensaje + ": se esperaba <" + tipo.getName()
                    + "> pero se lanzó <" + excepcion.getClass().getName() + ">", excepcion);
        }
        throw new AssertionError(mensaje + ": se esperaba <" + tipo.getName()
                + "> pero no se lanzó ninguna excepción");
    }

    /**
     * Comprueba que el texto contenga el fragmento, aunque esté dentro de una línea más larga.
     * Para comparar una línea completa, usa {@code contieneLinea}. El mensaje de error incluye
     * el texto completo para ver qué se imprimió.
     *
     * @param texto     texto en el que se busca
     * @param fragmento texto que debe aparecer
     * @param mensaje   descripción del caso que se verifica
     */
    static void contiene(String texto, String fragmento, String mensaje) {
        if (!texto.contains(fragmento)) {
            throw new AssertionError(
                    mensaje + ": no aparece <" + fragmento + "> en la salida:\n" + texto);
        }
    }

    /**
     * Comprueba que el texto no contenga el fragmento. El mensaje de error incluye el texto
     * completo para ver qué se imprimió.
     *
     * @param texto     texto en el que se busca
     * @param fragmento texto que no debe aparecer
     * @param mensaje   descripción del caso que se verifica
     */
    static void noContiene(String texto, String fragmento, String mensaje) {
        if (texto.contains(fragmento)) {
            throw new AssertionError(
                    mensaje + ": aparece <" + fragmento + "> en la salida:\n" + texto);
        }
    }

    /**
     * Comprueba que alguna línea del texto sea igual al fragmento, sin contar los espacios al
     * final de la línea. A diferencia de {@code contiene}, no acepta el fragmento dentro de una
     * línea más larga: {@code $8.000} no coincide con {@code $8.000.000}.
     *
     * @param texto   texto en el que se busca
     * @param linea   línea completa que debe aparecer
     * @param mensaje descripción del caso que se verifica
     */
    static void contieneLinea(String texto, String linea, String mensaje) {
        if (!tieneLinea(texto, linea)) {
            throw new AssertionError(
                    mensaje + ": no aparece la línea <" + linea + "> en la salida:\n" + texto);
        }
    }

    /**
     * Comprueba que ninguna línea del texto sea igual al fragmento, sin contar los espacios al
     * final de la línea. El mensaje de error incluye el texto completo para ver qué se imprimió.
     *
     * @param texto   texto en el que se busca
     * @param linea   línea completa que no debe aparecer
     * @param mensaje descripción del caso que se verifica
     */
    static void noContieneLinea(String texto, String linea, String mensaje) {
        if (tieneLinea(texto, linea)) {
            throw new AssertionError(
                    mensaje + ": aparece la línea <" + linea + "> en la salida:\n" + texto);
        }
    }

    private static boolean tieneLinea(String texto, String linea) {
        for (String candidata : texto.split("\\R", -1)) {
            if (candidata.stripTrailing().equals(linea)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Ejecuta la acción redirigiendo {@code System.out} y devuelve lo que imprimió. La salida
     * original se restaura aunque la acción lance una excepción.
     *
     * @param accion acción que imprime en la consola
     * @return texto impreso durante la acción
     */
    static String capturar(Runnable accion) {
        PrintStream consolaOriginal = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (PrintStream captura = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            System.setOut(captura);
            accion.run();
        } finally {
            System.setOut(consolaOriginal);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }
}
