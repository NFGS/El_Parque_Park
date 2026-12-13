package parqueadero.pago;

import java.util.Objects;

/**
 * Resultado de cobrar con un medio de pago: el valor final y la referencia del pago.
 *
 * @param valor      valor cobrado, con los recargos del medio ya aplicados; el constructor lo
 *                   redondea a pesos enteros con medio peso hacia arriba
 * @param referencia referencia del pago; cadena vacía, nunca {@code null}, si el medio no
 *                   genera una
 */
public record ResultadoPago(double valor, String referencia) {

    /**
     * Valida el resultado y redondea el valor a pesos enteros.
     *
     * @throws NullPointerException     si la referencia es null
     * @throws IllegalArgumentException si el valor es negativo o no es un número finito
     */
    public ResultadoPago {
        Objects.requireNonNull(referencia, "La referencia no puede ser null");
        if (!Double.isFinite(valor) || valor < 0) {
            throw new IllegalArgumentException(
                    "El valor cobrado debe ser finito y no negativo: " + valor);
        }
        // Todo cobro pasa por este constructor: redondear aquí cubre también los medios nuevos.
        valor = Math.round(valor);
    }
}
