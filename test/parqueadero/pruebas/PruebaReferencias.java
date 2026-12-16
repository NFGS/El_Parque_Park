package parqueadero.pruebas;

import parqueadero.modelo.Carro;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.ClienteEstandar;
import parqueadero.modelo.Moto;
import parqueadero.pago.MedioPago;
import parqueadero.pago.Nequi;
import parqueadero.pruebas.MontajePrueba.Montaje;

/**
 * Pruebas de los medios de pago: consecutivos de Nequi y Daviplata, recargo de la tarjeta y
 * ausencia de recargo en Nequi y Daviplata.
 */
public final class PruebaReferencias {

    private PruebaReferencias() {
    }

    public static void main(String[] args) {
        pagosNequiGeneranConsecutivo();
        System.out.println("OK: los pagos seguidos con Nequi generan NEQUI-1001 y NEQUI-1002");
        pagosDaviplataGeneranConsecutivo();
        System.out.println(
                "OK: los pagos seguidos con Daviplata generan DAVIPLATA-2001 y DAVIPLATA-2002");
        pagoConTarjetaTieneRecargoYSinReferencia();
        System.out.println(
                "OK: el pago con tarjeta cobra el recargo del 3 % y no genera referencia");
        nequiYDaviplataNoTienenRecargo();
        System.out.println(
                "OK: un carro de 1 hora cuesta $4.000 con Nequi y con Daviplata, sin recargo");
        elServicioCobraConLaInstanciaDelCatalogo();
        System.out.println(
                "OK: el servicio cobra con la instancia del catálogo y no con la recibida");
    }

    private static void pagosNequiGeneranConsecutivo() {
        Montaje montaje = MontajePrueba.crear();
        Cliente luis = new ClienteEstandar("Luis Rios", null);
        Cliente ana = new ClienteEstandar("Ana Gomez", "ana@correo.com");
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Moto("XYZ98F"), luis, MontajePrueba.hora(8, 15)));
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(8, 0)));

        String primera = Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "XYZ98F", MontajePrueba.hora(9, 0), montaje.nequi()));
        String segunda = Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "ABC123", MontajePrueba.hora(10, 20), montaje.nequi()));

        Afirmar.contieneLinea(primera, "Ref.:     NEQUI-1001",
                "El primer pago con Nequi debe generar NEQUI-1001");
        Afirmar.contieneLinea(segunda, "Ref.:     NEQUI-1002",
                "El segundo pago con Nequi debe generar NEQUI-1002");
    }

    private static void pagosDaviplataGeneranConsecutivo() {
        Montaje montaje = MontajePrueba.crear();
        Cliente luis = new ClienteEstandar("Luis Rios", null);
        Cliente ana = new ClienteEstandar("Ana Gomez", "ana@correo.com");
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Moto("XYZ98F"), luis, MontajePrueba.hora(8, 15)));
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(8, 0)));

        String primera = Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "XYZ98F", MontajePrueba.hora(9, 0), montaje.daviplata()));
        String segunda = Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "ABC123", MontajePrueba.hora(10, 20), montaje.daviplata()));

        Afirmar.contieneLinea(primera, "Ref.:     DAVIPLATA-2001",
                "El primer pago con Daviplata debe generar DAVIPLATA-2001");
        Afirmar.contieneLinea(segunda, "Ref.:     DAVIPLATA-2002",
                "El segundo pago con Daviplata debe generar DAVIPLATA-2002");
    }

    private static void pagoConTarjetaTieneRecargoYSinReferencia() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", "ana@correo.com");
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(8, 0)));

        String salida = Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "ABC123", MontajePrueba.hora(9, 0), montaje.tarjeta()));

        Afirmar.contieneLinea(salida, "Valor:    $4.120",
                "Un carro de 1 hora pagado con tarjeta debe cobrar $4.120");
        Afirmar.contieneLinea(salida, "Pago:     TARJETA",
                "El tiquete debe indicar el pago con tarjeta");
        Afirmar.noContiene(salida, "Ref.:",
                "El pago con tarjeta no debe imprimir referencia");
    }

    private static void nequiYDaviplataNoTienenRecargo() {
        Montaje montajeNequi = MontajePrueba.crear();
        String conNequi = salidaTrasUnaHora(montajeNequi, montajeNequi.nequi());
        Montaje montajeDaviplata = MontajePrueba.crear();
        String conDaviplata = salidaTrasUnaHora(montajeDaviplata, montajeDaviplata.daviplata());

        Afirmar.contieneLinea(conNequi, "Valor:    $4.000",
                "Un carro de 1 hora pagado con Nequi no debe tener recargo");
        Afirmar.contieneLinea(conDaviplata, "Valor:    $4.000",
                "Un carro de 1 hora pagado con Daviplata no debe tener recargo");
    }

    private static void elServicioCobraConLaInstanciaDelCatalogo() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        Cliente luis = new ClienteEstandar("Luis Rios", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(8, 0)));
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Moto("XYZ98F"), luis, MontajePrueba.hora(8, 0)));

        String primera = Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "ABC123", MontajePrueba.hora(9, 0), new Nequi()));
        String segunda = Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "XYZ98F", MontajePrueba.hora(9, 0), new Nequi()));

        Afirmar.contieneLinea(primera, "Ref.:     NEQUI-1001",
                "El primer cobro debe salir de la instancia Nequi del catálogo");
        Afirmar.contieneLinea(segunda, "Ref.:     NEQUI-1002",
                "El segundo cobro debe continuar el consecutivo del catálogo");
    }

    private static String salidaTrasUnaHora(Montaje montaje, MedioPago medio) {
        Cliente ana = new ClienteEstandar("Ana Gomez", "ana@correo.com");
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(8, 0)));
        return Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "ABC123", MontajePrueba.hora(9, 0), medio));
    }
}
