package parqueadero.notificacion;

import java.util.Objects;

/**
 * Simula el envío de correos imprimiendo cada mensaje en la consola.
 */
public class NotificadorCorreo implements Notificador {

    @Override
    public void enviar(String destino, String asunto, String mensaje) {
        Objects.requireNonNull(destino, "El destino es obligatorio");
        System.out.println("[CORREO] Para: " + destino + " | Asunto: " + asunto);
        System.out.println("         " + mensaje);
    }
}
