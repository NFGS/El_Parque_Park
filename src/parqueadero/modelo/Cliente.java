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

    private static final Pattern IGNORABLE = Pattern.compile("[\\p{IsWhite_Space}\\p{Cc}\\p{Cf}]");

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
     */
    public final void pagar(double valor) {
        totalPagado = totalPagado + valor;
    }

    /**
     * Calcula el valor a cobrar según las condiciones del cliente.
     * Invariante: toda variante que devuelva 0 debe reportar
     * {@code esMensualidad() == true}.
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
     * mismos que la placa trata como espacio. No toca el interior. Recorre los extremos una vez,
     * sin expresiones regulares, para que un texto muy largo no dispare el tiempo.
     */
    private static String recortarIgnorables(String texto) {
        int inicio = 0;
        int fin = texto.length();
        while (inicio < fin && esIgnorable(texto.charAt(inicio))) {
            inicio++;
        }
        while (fin > inicio && esIgnorable(texto.charAt(fin - 1))) {
            fin--;
        }
        return texto.substring(inicio, fin);
    }

    private static boolean esIgnorable(char caracter) {
        return IGNORABLE.matcher(String.valueOf(caracter)).matches();
    }
}
