package parqueadero.roles;

import java.time.LocalDateTime;

/**
 * Capacidad de registrar la salida de un vehículo y el pago asociado.
 */
public interface OperacionesSalida {

    void registrarSalida(String identificador, LocalDateTime hora, String medioPago);
}
