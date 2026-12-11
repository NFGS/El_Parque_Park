package parqueadero.roles;

import java.time.LocalDateTime;

import parqueadero.modelo.Cliente;
import parqueadero.modelo.Vehiculo;
import parqueadero.pago.MedioPago;
import parqueadero.servicio.ParqueaderoService;

/**
 * Rol de taquilla: registra entradas y salidas de vehículos.
 */
public class Taquillero implements OperacionesEntrada, OperacionesSalida {

    private final ParqueaderoService servicio;

    public Taquillero(ParqueaderoService servicio) {
        this.servicio = servicio;
    }

    @Override
    public void registrarEntrada(Vehiculo vehiculo, Cliente cliente, LocalDateTime hora) {
        servicio.registrarEntrada(vehiculo, cliente, hora);
    }

    @Override
    public void registrarSalida(String identificador, LocalDateTime hora, MedioPago medioPago) {
        servicio.registrarSalida(identificador, hora, medioPago);
    }
}
