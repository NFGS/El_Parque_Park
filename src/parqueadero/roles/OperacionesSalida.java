package parqueadero.roles;

import java.time.LocalDateTime;

import parqueadero.pago.MedioPago;

/**
 * Capacidad de registrar la salida de un vehículo y el pago asociado.
 */
public interface OperacionesSalida {

    void registrarSalida(String identificador, LocalDateTime hora, MedioPago medioPago);
}
