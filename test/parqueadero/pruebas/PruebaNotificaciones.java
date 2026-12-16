package parqueadero.pruebas;

import java.util.List;

import parqueadero.modelo.Bicicleta;
import parqueadero.modelo.Carro;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.ClienteEstandar;
import parqueadero.modelo.Moto;
import parqueadero.pruebas.MontajePrueba.Montaje;

/**
 * Pruebas de los avisos por correo: la salida y la promoción solo llegan a clientes con correo,
 * y un fallo de envío no deshace la salida ni corta la promoción.
 */
public final class PruebaNotificaciones {

    private PruebaNotificaciones() {
    }

    public static void main(String[] args) {
        salidaAvisaSoloACuentasConCorreo();
        System.out.println("OK: la salida avisa solo a los clientes que tienen correo");
        promocionSoloAClientesConCorreo();
        System.out.println("OK: la promoción llega solo a los clientes que tienen correo");
        correoVacioNoRecibeAvisoDeSalida();
        System.out.println("OK: un correo vacío no recibe aviso de salida");
        correoEnBlancoNoRecibePromocion();
        System.out.println("OK: un correo en blanco no recibe promoción");
        correoVacioSeTrataComoAusencia();
        System.out.println("OK: un correo vacío o en blanco se trata como ausencia de correo");
        salidaConAvisoFallidoCobraYSigue();
        System.out.println("OK: si el aviso de salida falla, la salida queda cobrada");
        promocionConFalloNoCortaLosDemas();
        System.out.println("OK: si la promoción falla para un cliente, los demás la reciben");
        clienteConVariosRegistrosRecibeVariasPromociones();
        System.out.println("OK: un cliente con dos registros recibe dos correos de promoción");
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

    private static void correoVacioNoRecibeAvisoDeSalida() {
        Montaje montaje = MontajePrueba.crear();
        Cliente correoVacio = new ClienteEstandar("Ana Gomez", "");
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), correoVacio, MontajePrueba.hora(8, 0)));
        Afirmar.verdadero(montaje.repositorio().buscarActivo("ABC123") != null,
                "La entrada del cliente con correo vacío debe quedar registrada");

        Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "ABC123", MontajePrueba.hora(10, 0), montaje.efectivo()));
        Afirmar.verdadero(montaje.repositorio().buscarActivo("ABC123") == null,
                "La salida del cliente con correo vacío debe cerrar el registro");
        Afirmar.igual(0, montaje.notificador().enviados().size(),
                "La salida de un cliente con correo vacío no debe generar aviso");
    }

    private static void correoEnBlancoNoRecibePromocion() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", "ana@correo.com");
        Cliente correoEnBlanco = new ClienteEstandar("Luis Rios", "   ");
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(8, 0)));
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Moto("XYZ98F"), correoEnBlanco, MontajePrueba.hora(8, 0)));
        Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "XYZ98F", MontajePrueba.hora(9, 0), montaje.efectivo()));
        Afirmar.igual(2, montaje.repositorio().listar().size(),
                "Los dos clientes deben tener registro antes de la promoción");

        Afirmar.capturar(() -> montaje.administrador().enviarCorreoPromocional(
                "Mensaje de prueba"));
        Afirmar.igual(1, montaje.notificador().enviados().size(),
                "La promoción debe enviarse solo al cliente con correo");
    }

    private static void correoVacioSeTrataComoAusencia() {
        Afirmar.igual(null, new ClienteEstandar("Ana Gomez", "").getCorreo(),
                "Un correo vacío debe tratarse como ausencia de correo");
        Afirmar.igual(null, new ClienteEstandar("Ana Gomez", "   ").getCorreo(),
                "Un correo en blanco debe tratarse como ausencia de correo");
    }

    private static void salidaConAvisoFallidoCobraYSigue() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", "ana@correo.com");
        montaje.notificador().fallarPara("ana@correo.com");
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(8, 0)));

        String salida = Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "ABC123", MontajePrueba.hora(9, 0), montaje.efectivo()));

        Afirmar.contieneLinea(salida, "No se pudo enviar el aviso de salida a ana@correo.com",
                "La salida debe registrar que el aviso no se pudo enviar");
        Afirmar.contiene(salida, "TIQUETE DE SALIDA",
                "El tiquete de salida debe imprimirse aunque falle el aviso");
        Afirmar.verdadero(montaje.repositorio().buscarActivo("ABC123") == null,
                "La salida debe quedar registrada aunque falle el aviso");
        Afirmar.igual(0, montaje.notificador().enviados().size(),
                "El aviso fallido no debe quedar en los enviados");

        String cierre = Afirmar.capturar(() -> montaje.administrador().cerrarCaja());
        Afirmar.contieneLinea(cierre, "Efectivo: $4.000",
                "El cobro de la salida debe llegar a la caja aunque falle el aviso");
    }

    private static void clienteConVariosRegistrosRecibeVariasPromociones() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", "ana@correo.com");
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(8, 0)));
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Moto("XYZ98F"), ana, MontajePrueba.hora(8, 5)));

        Afirmar.capturar(() -> montaje.administrador().enviarCorreoPromocional(
                "Mensaje de prueba"));

        Afirmar.igual(2, montaje.notificador().enviados().size(),
                "Un cliente con dos registros recibe un correo promocional por cada uno");
    }

    private static void promocionConFalloNoCortaLosDemas() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", "ana@correo.com");
        Cliente luis = new ClienteEstandar("Luis Rios", "luis@correo.com");
        Cliente marta = new ClienteEstandar("Marta Lopez", "marta@correo.com");
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(8, 0)));
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Moto("XYZ98F"), luis, MontajePrueba.hora(8, 0)));
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Bicicleta("B-07"), marta, MontajePrueba.hora(8, 0)));
        montaje.notificador().fallarPara("ana@correo.com");

        String salida = Afirmar.capturar(() -> montaje.administrador().enviarCorreoPromocional(
                "Mensaje de prueba"));

        Afirmar.contieneLinea(salida, "No se pudo enviar la promocion a ana@correo.com",
                "La promoción debe registrar el cliente al que no pudo enviar");
        List<String> enviados = montaje.notificador().enviados();
        Afirmar.igual(2, enviados.size(),
                "Los demás clientes deben recibir la promoción aunque uno falle");
        Afirmar.contiene(enviados.get(0), "luis@correo.com",
                "El segundo registro debe recibir la promoción");
        Afirmar.contiene(enviados.get(1), "marta@correo.com",
                "El tercer registro debe recibir la promoción");
    }
}
