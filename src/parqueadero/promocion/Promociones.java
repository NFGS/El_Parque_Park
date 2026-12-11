package parqueadero.promocion;

import java.util.List;

import parqueadero.modelo.Registro;
import parqueadero.notificacion.NotificadorCorreo;

/**
 * Envía la promoción por cada registro cuyo cliente tenga correo registrado.
 * Considera registros activos y cerrados; un cliente con varios registros
 * recibe un correo por cada uno.
 */
public class Promociones {

    private static final String ASUNTO = "Promocion";

    private final NotificadorCorreo notificador;

    public Promociones(NotificadorCorreo notificador) {
        this.notificador = notificador;
    }

    /**
     * Envía el mensaje promocional por cada registro cuyo cliente tenga correo.
     * Incluye registros activos y cerrados y no deduplica por cliente: quien
     * tenga varios registros recibe un correo por cada uno.
     *
     * @param registros registros de los que se toma el correo del cliente
     * @param mensaje   texto de la promoción
     */
    public void enviar(List<Registro> registros, String mensaje) {
        for (Registro registro : registros) {
            String correo = registro.cliente.getCorreo();
            if (correo != null) {
                notificador.enviar(correo, ASUNTO, mensaje);
            }
        }
    }
}
