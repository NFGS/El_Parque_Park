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
import parqueadero.pruebas.MontajePrueba.Montaje;

/**
 * Pruebas del cobro: descuento de estudiante, mensualidad y tarifa por hora o fracción de cada
 * tipo de vehículo.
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
}
