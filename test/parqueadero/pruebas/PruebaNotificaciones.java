package parqueadero.pruebas;

import java.util.List;

import parqueadero.modelo.Carro;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.ClienteEstandar;
import parqueadero.modelo.Moto;
import parqueadero.pruebas.MontajePrueba.Montaje;

/**
 * Pruebas de los avisos por correo: la salida y la promoción solo llegan a clientes con correo.
 */
public final class PruebaNotificaciones {

    private PruebaNotificaciones() {
    }

    public static void main(String[] args) {
        salidaAvisaSoloACuentasConCorreo();
        System.out.println("OK: la salida avisa solo a los clientes que tienen correo");
        promocionSoloAClientesConCorreo();
        System.out.println("OK: la promoción llega solo a los clientes que tienen correo");
    }

    private static void salidaAvisaSoloACuentasConCorreo() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", "ana@correo.com");
        Cliente luis = new ClienteEstandar("Luis Rios", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(8, 0)));
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("DEF456"), luis, MontajePrueba.hora(8, 0)));

        Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "ABC123", MontajePrueba.hora(9, 0), montaje.efectivo()));
        Afirmar.igual(1, montaje.notificador().enviados().size(),
                "La salida de un cliente con correo debe generar un aviso");
        Afirmar.contiene(montaje.notificador().enviados().get(0), "ana@correo.com",
                "El aviso de salida debe ir al correo del cliente");

        Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "DEF456", MontajePrueba.hora(9, 0), montaje.efectivo()));
        Afirmar.igual(1, montaje.notificador().enviados().size(),
                "La salida de un cliente sin correo no debe generar aviso");
    }

    private static void promocionSoloAClientesConCorreo() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", "ana@correo.com");
        Cliente luis = new ClienteEstandar("Luis Rios", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(8, 0)));
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Moto("XYZ98F"), luis, MontajePrueba.hora(8, 0)));

        Afirmar.capturar(() -> montaje.administrador().enviarCorreoPromocional(
                "Mensaje de prueba"));

        List<String> enviados = montaje.notificador().enviados();
        Afirmar.igual(1, enviados.size(),
                "La promoción debe enviarse solo al cliente con correo");
        Afirmar.contieneLinea(enviados.get(0), "ana@correo.com | Promocion | Mensaje de prueba",
                "La promoción debe ir dirigida al correo del cliente");
    }
}
