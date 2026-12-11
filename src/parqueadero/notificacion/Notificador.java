package parqueadero.notificacion;

/**
 * Canal por el que el parqueadero envía avisos a los clientes. El servicio y las
 * promociones dependen de este contrato, no del medio concreto.
 */
public interface Notificador {

    /**
     * Envía un mensaje a un destinatario. Es un aviso de mejor esfuerzo: el adaptador registra
     * y absorbe sus fallos de entrega, de modo que un fallo no impida ni deshaga la operación
     * que lo originó, como una salida ya cobrada.
     *
     * @param destino destino del mensaje, por ejemplo el correo del cliente; no nulo
     * @param asunto  asunto del mensaje
     * @param mensaje cuerpo del mensaje
     */
    void enviar(String destino, String asunto, String mensaje);
}
