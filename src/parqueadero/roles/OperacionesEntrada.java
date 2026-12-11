package parqueadero.roles;

import java.time.LocalDateTime;

import parqueadero.modelo.Cliente;
import parqueadero.modelo.Vehiculo;

/**
 * Capacidad de registrar la entrada de un vehículo al parqueadero.
 */
public interface OperacionesEntrada {

    void registrarEntrada(Vehiculo vehiculo, Cliente cliente, LocalDateTime hora);
}
