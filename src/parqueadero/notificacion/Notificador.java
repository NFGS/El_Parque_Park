package parqueadero.notificacion;

/**
 * Canal por el que el parqueadero envía avisos a los clientes. El servicio y las
 * promociones dependen de este contrato, no del medio concreto.
 */
public interface Notificador {

    /**
     * Envía un mensaje a un destinatario. Es un aviso de mejor esfuerzo: un fallo de envío no
     * puede impedir ni deshacer la operación que lo originó, como una salida ya cobrada. Si la
     * implementación lanza una excepción de tiempo de ejecución, el servicio y las promociones
     * imprimen un aviso y siguen; un envío fallido a un cliente no corta los envíos siguientes.
     *
     * @param destino destino del mensaje, por ejemplo el correo del cliente; no nulo
     * @param asunto  asunto del mensaje
     * @param mensaje cuerpo del mensaje
     */
    void enviar(String destino, String asunto, String mensaje);
}
