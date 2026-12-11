package parqueadero.roles;

/**
 * Capacidad de enviar correos promocionales a los clientes.
 */
public interface OperacionesNotificacion {

    void enviarCorreoPromocional(String mensaje);
}
