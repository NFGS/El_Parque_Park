package parqueadero.pago;

import java.util.Objects;

/**
 * Resultado de cobrar con un medio de pago: el valor final y la referencia del pago.
 *
 * @param valor      valor final cobrado, con los recargos del medio aplicados
 * @param referencia referencia del pago; cadena vacía, nunca {@code null}, si el medio no genera una
 */
public record ResultadoPago(double valor, String referencia) {

    public ResultadoPago {
        Objects.requireNonNull(referencia, "La referencia no puede ser null");
    }
}
