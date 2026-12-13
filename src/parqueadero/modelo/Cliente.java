package parqueadero.modelo;

import java.util.regex.Pattern;

/**
 * Cliente del parqueadero con un contrato de pago uniforme para todas sus variantes.
 */
public abstract class Cliente {

    private static final Pattern FORMATO_CORREO =
            Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");

    private final String nombre;
    private final String correo;
    private double totalPagado;

    /**
     * Crea un cliente. El correo se recorta de espacios al inicio y al final, y un valor vacío
     * o en blanco equivale a no tener correo.
     *
     * @param nombre nombre del cliente
     * @param correo correo del cliente, o {@code null} si no tiene
     * @throws IllegalArgumentException si el correo tiene contenido y no tiene formato de correo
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
     * Devuelve el correo del cliente recortado de espacios al inicio y al final, o {@code null}
     * si no tiene correo. Un correo vacío o en blanco cuenta como ausencia de correo.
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
     * Recorta el correo de espacios al inicio y al final, y comprueba su formato. Un valor
     * null, vacío o en blanco no es un correo y devuelve null.
     *
     * @param correo correo tal como lo escribió quien registra el cliente
     * @return correo recortado, o {@code null} si no hay correo
     * @throws IllegalArgumentException si el correo tiene contenido y no tiene formato de correo
     */
    private static String normalizarCorreo(String correo) {
        if (correo == null) {
            return null;
        }
        String recortado = correo.replaceAll("^[\\p{IsWhite_Space}]+|[\\p{IsWhite_Space}]+$", "");
        if (recortado.isEmpty()) {
            return null;
        }
        if (!FORMATO_CORREO.matcher(recortado).matches()) {
            throw new IllegalArgumentException(
                    "El correo no tiene un formato valido: " + recortado);
        }
        return recortado;
    }
}
