package parqueadero.pruebas;

import parqueadero.modelo.Bicicleta;
import parqueadero.modelo.Camioneta;
import parqueadero.modelo.Carro;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.ClienteEstandar;
import parqueadero.modelo.ClienteEstudiante;
import parqueadero.modelo.ClienteMensualidad;
import parqueadero.modelo.Moto;
import parqueadero.modelo.Vehiculo;
import parqueadero.pago.ResultadoPago;
import parqueadero.pruebas.MontajePrueba.Montaje;

/**
 * Pruebas del cobro: descuento de estudiante, mensualidad, tarifa por hora o fracción de cada
 * tipo de vehículo, y redondeo a pesos enteros.
 */
public final class PruebaCobros {

    private PruebaCobros() {
    }

    public static void main(String[] args) {
        estudianteTieneDescuentoDelDiez();
        System.out.println(
                "OK: el estudiante paga $1.800 por la moto de 1 hora, con descuento del 10 %");
        mensualidadNoPagaPorEventoYCierraEnCeroEnEfectivo();
        System.out.println("OK: el cliente con mensualidad no paga por evento y el cierre "
                + "muestra Efectivo: $0");
        tarifaPorHoraOFraccion();
        System.out.println(
                "OK: el carro de 2 h 20 min se cobra como 3 h y paga $12.000 en efectivo");
        permanenciaDeMasDeUnaHoraCuentaLaSiguiente();
        System.out.println(
                "OK: 1 h 01 min se liquidan como 2 h y cobran $8.000 en efectivo");
        cadaTipoCobraSuTarifaPorHora();
        System.out.println(
                "OK: una hora cuesta $2.000 en moto, $500 en bicicleta y $5.000 en camioneta");
        cobroConMedioPesoSeRedondeaHaciaArriba();
        System.out.println(
                "OK: un cobro de 463,5 pesos se redondea a 464, y uno de 463,4 a 463");
        valorNoFiniteONegativoSeRechaza();
        System.out.println(
                "OK: un valor NaN, infinito o negativo no se acepta como cobro");
        pagoConValorInvalidoSeRechaza();
        System.out.println(
                "OK: un pago negativo o no finito se rechaza sin cambiar el total");
        dosBicicletasDeEstudianteConTarjetaCuadranElCierre();
        System.out.println(
                "OK: dos bicicletas de estudiante con tarjeta cuadran el cierre en $928");
    }

    private static void estudianteTieneDescuentoDelDiez() {
        Montaje montaje = MontajePrueba.crear();
        Cliente luis = new ClienteEstudiante("Luis Rios", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Moto("XYZ98F"), luis, MontajePrueba.hora(8, 0)));

        String salida = Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "XYZ98F", MontajePrueba.hora(9, 0), montaje.efectivo()));

        Afirmar.contieneLinea(salida, "Valor:    $1.800",
                "La moto de 1 hora de un estudiante debe cobrar $1.800");
    }

    private static void mensualidadNoPagaPorEventoYCierraEnCeroEnEfectivo() {
        Montaje montaje = MontajePrueba.crear();
        Cliente marta = new ClienteMensualidad("Marta Lopez", "marta@correo.com");
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("DEF456"), marta, MontajePrueba.hora(9, 0)));

        String salida = Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "DEF456", MontajePrueba.hora(17, 0), montaje.efectivo()));
        String cierre = Afirmar.capturar(() -> montaje.administrador().cerrarCaja());

        Afirmar.contieneLinea(salida, "Valor:    Mensualidad",
                "El tiquete de un cliente con mensualidad debe mostrar Mensualidad");
        Afirmar.contieneLinea(cierre, "Efectivo: $0",
                "El cobro de $0 debe aparecer en el cierre cuando es el único cobro en efectivo");
    }

    private static void tarifaPorHoraOFraccion() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", "ana@correo.com");
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(8, 0)));

        String salida = Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "ABC123", MontajePrueba.hora(10, 20), montaje.efectivo()));

        Afirmar.contieneLinea(salida, "Tiempo:   3 h",
                "2 h 20 min deben liquidarse como 3 h");
        Afirmar.contieneLinea(salida, "Valor:    $12.000",
                "3 h de carro deben cobrar $12.000");
        Afirmar.contieneLinea(salida, "Pago:     EFECTIVO",
                "El tiquete debe indicar el pago en efectivo");
    }

    private static void permanenciaDeMasDeUnaHoraCuentaLaSiguiente() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(8, 0)));

        String salida = Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "ABC123", MontajePrueba.hora(9, 1), montaje.efectivo()));

        Afirmar.contieneLinea(salida, "Tiempo:   2 h",
                "1 h 01 min deben liquidarse como 2 h, porque sobran minutos");
        Afirmar.contieneLinea(salida, "Valor:    $8.000",
                "2 h de carro deben cobrar $8.000");
    }

    private static void cadaTipoCobraSuTarifaPorHora() {
        Afirmar.contieneLinea(salidaTrasUnaHora(new Moto("MOT001")), "Valor:    $2.000",
                "La moto debe cobrar $2.000 por una hora");
        Afirmar.contieneLinea(salidaTrasUnaHora(new Bicicleta("B-01")), "Valor:    $500",
                "La bicicleta debe cobrar $500 por una hora");
        Afirmar.contieneLinea(salidaTrasUnaHora(new Camioneta("JKL321")), "Valor:    $5.000",
                "La camioneta debe cobrar $5.000 por una hora");
    }

    private static String salidaTrasUnaHora(Vehiculo vehiculo) {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                vehiculo, ana, MontajePrueba.hora(8, 0)));
        return Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                vehiculo.getIdentificador(), MontajePrueba.hora(9, 0), montaje.efectivo()));
    }

    private static void cobroConMedioPesoSeRedondeaHaciaArriba() {
        Afirmar.igual(464.0, new ResultadoPago(463.5, "").valor(),
                "El medio peso se redondea hacia arriba");
        Afirmar.igual(463.0, new ResultadoPago(463.4, "").valor(),
                "Menos de medio peso se redondea hacia abajo");
        Afirmar.igual(1.0, new ResultadoPago(0.5, "").valor(),
                "Un medio peso sin parte entera sube a 1, no se redondea al par a 0");
        Afirmar.igual(1391.0, new ResultadoPago(1390.5, "").valor(),
                "Un medio peso con parte impar sube a 1391, no se redondea al par a 1390");
        Afirmar.igual(465.0, new ResultadoPago(464.5, "").valor(),
                "El medio peso sube a 465 aunque el entero de abajo sea par");
    }

    private static void valorNoFiniteONegativoSeRechaza() {
        Afirmar.lanza(IllegalArgumentException.class, () -> new ResultadoPago(Double.NaN, ""),
                "Un valor NaN no es un cobro: el resultado debe rechazarlo");
        Afirmar.lanza(IllegalArgumentException.class,
                () -> new ResultadoPago(Double.POSITIVE_INFINITY, ""),
                "Un valor infinito no es un cobro: el resultado debe rechazarlo");
        Afirmar.lanza(IllegalArgumentException.class, () -> new ResultadoPago(-1.0, ""),
                "Un cobro negativo no existe: el resultado debe rechazarlo");
    }

    private static void pagoConValorInvalidoSeRechaza() {
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        Afirmar.lanza(IllegalArgumentException.class, () -> ana.pagar(-1),
                "Un pago negativo no debe sumarse al total del cliente");
        Afirmar.lanza(IllegalArgumentException.class, () -> ana.pagar(Double.NaN),
                "Un pago no finito no debe sumarse al total del cliente");
        Afirmar.igual(0.0, ana.getTotalPagado(),
                "Un pago rechazado no debe cambiar el total del cliente");
    }

    private static void dosBicicletasDeEstudianteConTarjetaCuadranElCierre() {
        Montaje montaje = MontajePrueba.crear();
        Cliente luis = new ClienteEstudiante("Luis Rios", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Bicicleta("B-01"), luis, MontajePrueba.hora(8, 0)));
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Bicicleta("B-02"), luis, MontajePrueba.hora(8, 0)));

        String primeraSalida = Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "B-01", MontajePrueba.hora(9, 0), montaje.tarjeta()));
        String segundaSalida = Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "B-02", MontajePrueba.hora(9, 0), montaje.tarjeta()));
        String cierre = Afirmar.capturar(() -> montaje.administrador().cerrarCaja());

        Afirmar.contieneLinea(primeraSalida, "Valor:    $464",
                "Cada bicicleta de estudiante con tarjeta debe imprimir $464");
        Afirmar.contieneLinea(segundaSalida, "Valor:    $464",
                "Cada bicicleta de estudiante con tarjeta debe imprimir $464");
        Afirmar.contieneLinea(cierre, "Tarjeta:  $928",
                "El cierre debe sumar los cobros ya redondeados: 464 + 464");
        String reporte = Afirmar.capturar(() -> montaje.administrador().generarReporteMensual());
        Afirmar.contieneLinea(reporte, "Ingresos:   $928",
                "El reporte debe sumar los cobros ya redondeados: 464 + 464");
        Afirmar.igual(928.0, luis.getTotalPagado(),
                "El cliente debe acumular los cobros ya redondeados: 464 + 464");
    }
}
