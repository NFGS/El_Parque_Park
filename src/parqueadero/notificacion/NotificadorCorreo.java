package parqueadero.notificacion;

public class NotificadorCorreo {

    public void enviar(String destino, String asunto, String mensaje) {
        System.out.println("[CORREO] Para: " + destino + " | Asunto: " + asunto);
        System.out.println("         " + mensaje);
    }
}
