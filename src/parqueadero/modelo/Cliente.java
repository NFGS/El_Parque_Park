package parqueadero.modelo;

import java.util.regex.Pattern;

/**
 * Cliente del parqueadero con un contrato de pago uniforme para todas sus variantes.
 */
public abstract class Cliente {

    private static final int LONGITUD_MAXIMA_CORREO = 254;

    private static final Pattern FORMATO_CORREO = Pattern.compile(
            "[A-Za-z0-9_%+-]+(?:\\.[A-Za-z0-9_%+-]+)*"
                    + "@(?:[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?\\.)+[A-Za-z]{2,}");

    private final String nombre;
    private final String correo;
    private double totalPagado;

    /**
     * Crea un cliente. El correo se recorta de espacios, caracteres de control e invisibles al
     * inicio y al final, y un valor que solo tiene esos caracteres equivale a no tener correo.
     *
     * @param nombre nombre del cliente
     * @param correo correo del cliente, o {@code null} si no tiene
     * @throws IllegalArgumentException si el correo es demasiado largo o no tiene formato de correo
     */
    protected Cliente(String nombre, String correo) {
        this.nombre = nombre;
        this.correo = normalizarCorreo(correo);
    }

    /**
     * Registra el valor pagado por el cliente en su total pagado.
     *
     * @param valor valor pagado en el evento, en pesos enteros
     * @throws IllegalArgumentException si el valor es negativo o no es finito
     */
    public final void pagar(double valor) {
        if (!Double.isFinite(valor) || valor < 0) {
            throw new IllegalArgumentException("El valor pagado debe ser finito y no negativo");
        }
        totalPagado = totalPagado + valor;
    }

    /**
     * Calcula el valor a cobrar según las condiciones del cliente.
     * Invariante: una variante que cobre siempre 0, aun con un valor base positivo (como la
     * mensualidad), reporta {@code esMensualidad() == true}.
     *
     * @param valorBase valor calculado por el parqueadero antes de aplicar las
     *                 condiciones del cliente
     * @return valor a cobrar
     */
    public abstract double calcularValor(double valorBase);

    /**
     * Indica si el cliente paga con mensualidad; el tiquete muestra
     * "Mensualidad" en lugar del valor.
     *
     * @return {@code true} si el cliente paga con mensualidad
     */
    public abstract boolean esMensualidad();

    public String getNombre() {
        return nombre;
    }

    /**
     * Devuelve el correo del cliente recortado de espacios, caracteres de control e invisibles al
     * inicio y al final, o {@code null} si no tiene correo. Un valor que solo tiene esos
     * caracteres cuenta como ausencia de correo.
     *
     * @return correo recortado del cliente, o {@code null} si no tiene correo
     */
    public String getCorreo() {
        return correo;
    }

    /**
     * Total cobrado al cliente en los eventos registrados.
     *
     * @return suma de los valores pagados por el cliente
     */
    public double getTotalPagado() {
        return totalPagado;
    }

    /**
     * Recorta el correo al inicio y al final, y comprueba su longitud y su formato. Un valor null
     * o que solo tiene espacios, caracteres de control o invisibles no es un correo y devuelve
     * null.
     *
     * @param correo correo tal como lo escribió quien registra el cliente
     * @return correo recortado, o {@code null} si no hay correo
     * @throws IllegalArgumentException si el correo es demasiado largo o no tiene formato de correo
     */
    private static String normalizarCorreo(String correo) {
        if (correo == null) {
            return null;
        }
        String recortado = recortarIgnorables(correo);
        if (recortado.isEmpty()) {
            return null;
        }
        if (recortado.length() > LONGITUD_MAXIMA_CORREO) {
            throw new IllegalArgumentException("El correo es demasiado largo");
        }
        if (!FORMATO_CORREO.matcher(recortado).matches()) {
            throw new IllegalArgumentException("El correo no tiene un formato valido");
        }
        return recortado;
    }

    /**
     * Quita del inicio y del final los espacios, los caracteres de control y los invisibles, los
     * mismos que la placa trata como espacio. No toca el interior. Recorre los extremos una vez
     * por puntos de código, para que un texto muy largo no dispare el tiempo.
     */
    private static String recortarIgnorables(String texto) {
        int inicio = 0;
        int fin = texto.length();
        while (inicio < fin) {
            int punto = texto.codePointAt(inicio);
            if (!esIgnorable(punto)) {
                break;
            }
            inicio += Character.charCount(punto);
        }
        while (fin > inicio) {
            int punto = texto.codePointBefore(fin);
            if (!esIgnorable(punto)) {
                break;
            }
            fin -= Character.charCount(punto);
        }
        return texto.substring(inicio, fin);
    }

    private static boolean esIgnorable(int puntoCodigo) {
        int tipo = Character.getType(puntoCodigo);
        return Character.isWhitespace(puntoCodigo)
                || Character.isSpaceChar(puntoCodigo)
                || tipo == Character.CONTROL
                || tipo == Character.FORMAT;
    }
}
