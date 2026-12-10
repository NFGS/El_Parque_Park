package parqueadero.roles;

import java.time.LocalDateTime;

import parqueadero.modelo.Cliente;
import parqueadero.modelo.Vehiculo;
import parqueadero.servicio.ParqueaderoService;

public class Administrador implements OperacionesParqueadero {

    private String nombre;
    private ParqueaderoService servicio;

    public Administrador(String nombre, ParqueaderoService servicio) {
        this.nombre = nombre;
        this.servicio = servicio;
    }

    @Override
    public void registrarEntrada(Vehiculo vehiculo, Cliente cliente, LocalDateTime hora) {
        throw new UnsupportedOperationException("El administrador " + nombre + " no registra entradas");
    }

    @Override
    public void registrarSalida(String identificador, LocalDateTime hora, String medioPago) {
        throw new UnsupportedOperationException("El administrador " + nombre + " no registra salidas");
    }

    @Override
    public void cerrarCaja() {
        servicio.cerrarCaja();
    }

    @Override
    public void generarReporteMensual() {
        servicio.generarReporteMensual();
    }

    @Override
    public void enviarCorreoPromocional(String mensaje) {
        servicio.enviarCorreoPromocional(mensaje);
    }
}
