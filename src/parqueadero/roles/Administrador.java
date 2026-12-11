package parqueadero.roles;

import parqueadero.servicio.ParqueaderoService;

/**
 * Rol administrativo: cierra la caja, genera el reporte mensual
 * y envía promociones a los clientes.
 */
public class Administrador implements OperacionesCaja, OperacionesReporte, OperacionesNotificacion {

    private final ParqueaderoService servicio;

    public Administrador(ParqueaderoService servicio) {
        this.servicio = servicio;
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
