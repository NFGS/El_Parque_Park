package parqueadero.modelo;

/**
 * Cliente del parqueadero con un contrato de pago uniforme para todas sus variantes.
 */
public abstract class Cliente {

    private final String nombre;
    private final String correo;
    private double totalPagado;

    protected Cliente(String nombre, String correo) {
        this.nombre = nombre;
        this.correo = correo == null || correo.isBlank() ? null : correo;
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
     * Devuelve el correo del cliente, o {@code null} si no tiene correo. Un correo vacío o en
     * blanco cuenta como ausencia de correo.
     *
     * @return correo del cliente, o {@code null} si no tiene correo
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
}
