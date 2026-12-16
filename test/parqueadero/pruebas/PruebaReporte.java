package parqueadero.pruebas;

import java.util.List;

import parqueadero.modelo.Camioneta;
import parqueadero.modelo.Carro;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.ClienteEstandar;
import parqueadero.modelo.Registro;
import parqueadero.pruebas.MontajePrueba.Montaje;
import parqueadero.reporte.ReporteMensual;

/**
 * Pruebas del reporte mensual: el reporte cuenta los registros de cada tipo, activos y cerrados,
 * y suma solo los cerrados.
 */
public final class PruebaReporte {

    private PruebaReporte() {
    }

    public static void main(String[] args) {
        reporteCuentaActivosYSumaSoloCerrados();
        System.out.println("OK: el reporte cuenta el carro activo y suma solo los cobros cerrados");
        reporteSumaSoloRegistrosCerrados();
        System.out.println("OK: el reporte suma solo los registros cerrados, no los activos");
        reporteOmiteTiposSinRegistros();
        System.out.println("OK: el reporte omite los tipos de vehículo que no tienen registros");
        reporteIncluyeLaCamionetaDeLaExtension();
        System.out.println("OK: el reporte muestra la camioneta JKL321 con $15.000 de ingresos");
    }

    private static void reporteCuentaActivosYSumaSoloCerrados() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(8, 0)));

        String conActivo = Afirmar.capturar(() -> montaje.administrador().generarReporteMensual());

        Afirmar.contieneLinea(conActivo, "Carros:     1",
                "El carro activo debe contarse en el reporte");
        Afirmar.contieneLinea(conActivo, "Ingresos:   $0",
                "Un registro activo no debe sumar ingresos");

        Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "ABC123", MontajePrueba.hora(10, 0), montaje.efectivo()));

        String conCerrado = Afirmar.capturar(
                () -> montaje.administrador().generarReporteMensual());

        Afirmar.contieneLinea(conCerrado, "Carros:     1",
                "El registro cerrado también debe contarse en el reporte");
        Afirmar.contieneLinea(conCerrado, "Ingresos:   $8.000",
                "El registro cerrado debe sumar sus $8.000 a los ingresos");
    }

    private static void reporteSumaSoloRegistrosCerrados() {
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        // Un registro activo real siempre vale 0. Se simula uno con valor para comprobar que
        // el reporte filtra por estado y no confía solo en que el activo no tenga cobro.
        Registro activo = new Registro("ZZZ999", "CARRO", ana,
                MontajePrueba.hora(8, 0), 4000) {
            @Override
            public double getValor() {
                return 5000;
            }
        };
        Registro cerrado = new Registro("ABC123", "CARRO", ana,
                MontajePrueba.hora(8, 0), 4000);
        cerrado.registrarSalida(MontajePrueba.hora(10, 0), 8000, "EFECTIVO");

        String reporte = Afirmar.capturar(() -> new ReporteMensual().generar(
                List.of(activo, cerrado), List.of(new Carro(""))));

        Afirmar.contieneLinea(reporte, "Ingresos:   $8.000",
                "El reporte debe sumar solo el registro cerrado de $8.000");
    }

    private static void reporteOmiteTiposSinRegistros() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(8, 0)));

        String reporte = Afirmar.capturar(() -> montaje.administrador().generarReporteMensual());

        Afirmar.contieneLinea(reporte, "Carros:     1",
                "El carro activo debe aparecer en el reporte");
        Afirmar.noContiene(reporte, "Motos:",
                "El reporte no debe mostrar motos cuando no hay registros de motos");
        Afirmar.noContiene(reporte, "Bicicletas:",
                "El reporte no debe mostrar bicicletas cuando no hay registros de bicicletas");
        Afirmar.noContiene(reporte, "Camionetas:",
                "El reporte no debe mostrar camionetas cuando no hay registros de camionetas");
    }

    private static void reporteIncluyeLaCamionetaDeLaExtension() {
        Montaje montaje = MontajePrueba.crear();
        Cliente jorge = new ClienteEstandar("Jorge Perez", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Camioneta("JKL321"), jorge, MontajePrueba.hora(13, 0)));
        Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "JKL321", MontajePrueba.hora(15, 30), montaje.daviplata()));

        String reporte = Afirmar.capturar(() -> montaje.administrador().generarReporteMensual());

        Afirmar.contieneLinea(reporte, "Camionetas: 1",
                "La camioneta JKL321 debe aparecer en el reporte");
        Afirmar.contieneLinea(reporte, "Ingresos:   $15.000",
                "La camioneta JKL321 debe sumar $15.000 a los ingresos");
    }
}
