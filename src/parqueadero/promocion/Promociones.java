package parqueadero.promocion;

import java.util.List;

import parqueadero.modelo.Registro;
import parqueadero.notificacion.Notificador;

/**
 * Envía la promoción por cada registro cuyo cliente tenga correo registrado.
 * Considera registros activos y cerrados; un cliente con varios registros
 * recibe un correo por cada uno.
 */
public class Promociones {

    private static final String ASUNTO = "Promocion";

    private final Notificador notificador;

    public Promociones(Notificador notificador) {
        this.notificador = notificador;
    }

    /**
     * Envía el mensaje promocional por cada registro cuyo cliente tenga correo.
     * Incluye registros activos y cerrados y no deduplica por cliente: quien
     * tenga varios registros recibe un correo por cada uno. Si el envío a un cliente lanza una
     * excepción de tiempo de ejecución, imprime un aviso y sigue con los demás.
     *
     * @param registros registros de los que se toma el correo del cliente
     * @param mensaje   texto de la promoción
     */
    public void enviar(List<Registro> registros, String mensaje) {
        for (Registro registro : registros) {
            String correo = registro.getCliente().getCorreo();
            if (correo != null) {
                try {
                    notificador.enviar(correo, ASUNTO, mensaje);
                } catch (RuntimeException e) {
                    // El aviso es de mejor esfuerzo: un envío fallido no corta los siguientes.
                    System.out.println("No se pudo enviar la promocion a " + correo);
                }
            }
        }
    }
}
