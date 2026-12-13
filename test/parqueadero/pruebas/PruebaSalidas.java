package parqueadero.pruebas;

import java.time.LocalDateTime;

import parqueadero.modelo.Carro;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.ClienteEstandar;
import parqueadero.modelo.Vehiculo;
import parqueadero.pago.MedioPago;
import parqueadero.pago.ResultadoPago;
import parqueadero.pruebas.MontajePrueba.Montaje;

/**
 * Pruebas de las entradas y salidas fuera del caso normal: un reingreso cobra la nueva entrada,
 * una salida sin vehículo no cobra, un tipo o un medio de pago no válidos se rechazan, y una
 * salida anterior a la entrada se rechaza antes de cobrar.
 */
public final class PruebaSalidas {

    private PruebaSalidas() {
    }

    public static void main(String[] args) {
        reingresoDeUnaPlacaCobraLaNuevaEntrada();
        System.out.println("OK: el reingreso de ABC123 cobra la nueva entrada: 1 h y $4.000");
        salidaDeVehiculoAusenteAvisaYNoCobra();
        System.out.println("OK: la salida de un vehículo ausente avisa y no cobra");
        tipoNoSoportadoSeRechaza();
        System.out.println("OK: un tipo de vehículo fuera del catálogo no queda registrado");
        medioNoValidoSeRechaza();
        System.out.println("OK: un medio de pago fuera del catálogo no cobra y el vehículo "
                + "sigue activo");
        salidaAnteriorALaEntradaSeRechazaAntesDeCobrar();
        System.out.println("OK: una salida anterior a la entrada se rechaza antes de cobrar y "
                + "el vehículo sigue activo");
        salidaAnteriorNoConsumeReferencia();
        System.out.println("OK: una salida anterior a la entrada no consume la referencia "
                + "de Nequi");
        salidaUnSegundoAntesDeLaEntradaSeRechaza();
        System.out.println("OK: una salida un segundo antes de la entrada avisa, no imprime "
                + "tiquete y el vehículo sigue activo");
        salidaIgualALaEntradaCobraCero();
        System.out.println("OK: una salida igual a la entrada cobra 0 horas y $0");
        salidaAnteriorNoCobraNiAvisaAlCliente();
        System.out.println("OK: una salida anterior a la entrada no suma al total del cliente "
                + "ni avisa a su correo");
        salidaAnteriorNoConsumeReferenciaDaviplata();
        System.out.println("OK: una salida anterior a la entrada no consume la referencia "
                + "de Daviplata");
    }

    private static void reingresoDeUnaPlacaCobraLaNuevaEntrada() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(8, 0)));
        Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "ABC123", MontajePrueba.hora(9, 0), montaje.efectivo()));
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(10, 0)));

        String segundaSalida = Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "ABC123", MontajePrueba.hora(11, 0), montaje.efectivo()));
        String cierre = Afirmar.capturar(() -> montaje.administrador().cerrarCaja());

        Afirmar.contieneLinea(segundaSalida, "Entrada:  10:00",
                "La segunda salida debe cobrar la entrada de las 10:00");
        Afirmar.contieneLinea(segundaSalida, "Tiempo:   1 h",
                "La segunda permanencia de ABC123 debe ser de 1 h");
        Afirmar.contieneLinea(segundaSalida, "Valor:    $4.000",
                "La segunda permanencia de ABC123 debe cobrar $4.000");
        Afirmar.contieneLinea(cierre, "Efectivo: $8.000",
                "El cierre debe sumar los dos cobros en efectivo");
        Afirmar.contieneLinea(cierre, "Total:    $8.000",
                "El total del cierre debe ser la suma de los dos cobros");
    }

    private static void salidaDeVehiculoAusenteAvisaYNoCobra() {
        Montaje montaje = MontajePrueba.crear();

        String aviso = Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "ZZZ000", MontajePrueba.hora(17, 5), montaje.efectivo()));
        String cierre = Afirmar.capturar(() -> montaje.administrador().cerrarCaja());

        Afirmar.contieneLinea(aviso, "No se encontro el vehiculo ZZZ000",
                "La salida de un vehículo que no está debe avisarlo");
        Afirmar.contieneLinea(cierre, "Total:    $0",
                "Una salida sin vehículo no debe generar cobros");
    }

    private static void tipoNoSoportadoSeRechaza() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        Vehiculo barco = new Vehiculo("BARCO") {
            @Override
            public String getIdentificador() {
                return "BRC001";
            }

            @Override
            public double getTarifaPorHora() {
                return 1000;
            }

            @Override
            public int getCupoMaximo() {
                return 1;
            }

            @Override
            public String getEtiquetaReporte() {
                return "Barcos";
            }
        };

        String aviso = Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                barco, ana, MontajePrueba.hora(8, 0)));

        Afirmar.contieneLinea(aviso, "Tipo de vehiculo no soportado: BARCO",
                "Un tipo fuera del catálogo debe rechazarse y nombrarse en el aviso");
        Afirmar.igual(0, montaje.repositorio().listar().size(),
                "El barco rechazado no debe quedar registrado");
    }

    private static void medioNoValidoSeRechaza() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        MedioPago bitcoin = new MedioPago() {
            @Override
            public String getCodigo() {
                return "BITCOIN";
            }

            @Override
            public String getEtiquetaCierre() {
                return "Bitcoin";
            }

            @Override
            public ResultadoPago cobrar(double valor) {
                return new ResultadoPago(valor, "");
            }
        };
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(8, 0)));

        String salida = Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "ABC123", MontajePrueba.hora(9, 0), bitcoin));
        String cierre = Afirmar.capturar(() -> montaje.administrador().cerrarCaja());

        Afirmar.contieneLinea(salida, "Medio de pago no valido: BITCOIN",
                "Un medio fuera del catálogo debe rechazarse y nombrarse en el aviso");
        Afirmar.verdadero(montaje.repositorio().buscarActivo("ABC123") != null,
                "El vehículo debe seguir activo cuando el medio de pago no es válido");
        Afirmar.contieneLinea(cierre, "Total:    $0",
                "Un medio rechazado no debe generar cobros en el cierre");
    }

    private static void salidaAnteriorALaEntradaSeRechazaAntesDeCobrar() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(10, 0)));

        String salida = Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "ABC123", MontajePrueba.hora(9, 30), montaje.efectivo()));
        String cierre = Afirmar.capturar(() -> montaje.administrador().cerrarCaja());

        Afirmar.contieneLinea(salida, "La salida de ABC123 es anterior a su entrada",
                "Una salida anterior a la entrada debe avisarlo");
        Afirmar.noContiene(salida, "TIQUETE DE SALIDA",
                "Una salida anterior a la entrada no debe imprimir tiquete");
        Afirmar.verdadero(montaje.repositorio().buscarActivo("ABC123") != null,
                "El vehículo debe seguir activo cuando la salida es anterior a la entrada");
        Afirmar.contieneLinea(cierre, "Total:    $0",
                "Una salida anterior a la entrada no debe generar cobros en el cierre");
        Afirmar.noContiene(cierre, "Efectivo:",
                "Una salida anterior a la entrada no registra cobros en efectivo: "
                        + "el cierre no muestra la línea Efectivo");
    }

    private static void salidaAnteriorNoConsumeReferencia() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(10, 0)));

        String rechazo = Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "ABC123", MontajePrueba.hora(9, 0), montaje.nequi()));
        String salida = Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "ABC123", MontajePrueba.hora(11, 0), montaje.nequi()));

        Afirmar.contieneLinea(rechazo, "La salida de ABC123 es anterior a su entrada",
                "La salida anterior a la entrada debe rechazarse antes de cobrar con Nequi");
        Afirmar.contieneLinea(salida, "Ref.:     NEQUI-1001",
                "La primera salida válida con Nequi debe usar NEQUI-1001: la rechazada no "
                        + "consume referencia");
        Afirmar.contieneLinea(salida, "Valor:    $4.000",
                "La salida de 1 hora con Nequi debe cobrar $4.000");
    }

    private static void salidaUnSegundoAntesDeLaEntradaSeRechaza() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, LocalDateTime.of(2026, 11, 27, 10, 0, 0)));

        String salida = Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "ABC123", LocalDateTime.of(2026, 11, 27, 9, 59, 59), montaje.efectivo()));
        String cierre = Afirmar.capturar(() -> montaje.administrador().cerrarCaja());

        Afirmar.contieneLinea(salida, "La salida de ABC123 es anterior a su entrada",
                "Una salida un segundo antes de la entrada debe avisarlo");
        Afirmar.noContiene(salida, "TIQUETE DE SALIDA",
                "Una salida un segundo antes de la entrada no debe imprimir tiquete");
        Afirmar.verdadero(montaje.repositorio().buscarActivo("ABC123") != null,
                "El vehículo debe seguir activo cuando la salida es un segundo antes de la "
                        + "entrada");
        Afirmar.noContiene(cierre, "Efectivo:",
                "Una salida un segundo antes de la entrada no registra cobros en efectivo");
    }

    private static void salidaIgualALaEntradaCobraCero() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(10, 0)));

        String salida = Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "ABC123", MontajePrueba.hora(10, 0), montaje.efectivo()));

        Afirmar.contieneLinea(salida, "Tiempo:   0 h",
                "Una salida igual a la entrada debe cobrar 0 horas");
        Afirmar.contieneLinea(salida, "Valor:    $0",
                "Una salida igual a la entrada debe cobrar $0");
    }

    private static void salidaAnteriorNoCobraNiAvisaAlCliente() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", "ana@correo.com");
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(10, 0)));

        Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "ABC123", MontajePrueba.hora(9, 30), montaje.efectivo()));

        Afirmar.igual(0.0, ana.getTotalPagado(),
                "Una salida anterior a la entrada no debe sumar cobros al total del cliente");
        Afirmar.igual(0, montaje.notificador().enviados().size(),
                "Una salida anterior a la entrada no debe enviar aviso al correo del cliente");
    }

    private static void salidaAnteriorNoConsumeReferenciaDaviplata() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(10, 0)));

        String rechazo = Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "ABC123", MontajePrueba.hora(9, 0), montaje.daviplata()));
        String salida = Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "ABC123", MontajePrueba.hora(11, 0), montaje.daviplata()));

        Afirmar.contieneLinea(rechazo, "La salida de ABC123 es anterior a su entrada",
                "La salida anterior a la entrada debe rechazarse antes de cobrar con Daviplata");
        Afirmar.contieneLinea(salida, "Ref.:     DAVIPLATA-2001",
                "La primera salida válida con Daviplata debe usar DAVIPLATA-2001: la rechazada "
                        + "no consume referencia");
    }
}
