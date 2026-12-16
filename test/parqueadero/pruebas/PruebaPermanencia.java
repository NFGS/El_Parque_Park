package parqueadero.pruebas;

import java.time.LocalDateTime;

import parqueadero.tiempo.CalculadoraPermanencia;

/**
 * Pruebas del cálculo de horas cobrables: llaman a {@code CalculadoraPermanencia.calcularHoras}
 * directamente, sin pasar por el servicio ni por las impresoras. Cada fracción de hora cobra una
 * hora completa, y una salida anterior a la entrada lanza excepción en lugar de producir un cobro.
 */
public final class PruebaPermanencia {

    private PruebaPermanencia() {
    }

    public static void main(String[] args) {
        sesentaMinutosCuestanUnaHora();
        System.out.println("OK: 60 minutos cobran 1 hora");
        sesentaYUnMinutosCuestanDosHoras();
        System.out.println("OK: 61 minutos cobran 2 horas");
        ceroMinutosNoCuestanHoras();
        System.out.println("OK: 0 minutos cobran 0 horas");
        dosHorasYVeinteMinutosCuestanTresHoras();
        System.out.println("OK: 2 h 20 min cobran 3 horas");
        treintaSegundosCuestanUnaHora();
        System.out.println("OK: 30 segundos cobran 1 hora");
        unaHoraYMediaCuestaDosHoras();
        System.out.println("OK: 1 h 30 s cobran 2 horas");
        unNanosegundoDeMasCuestaUnaHora();
        System.out.println("OK: 1 h y 1 ns cobran 2 horas");
        salidaAnteriorALaEntradaLanza();
        System.out.println("OK: una salida anterior a la entrada lanza IllegalArgumentException");
        salidaUnSegundoAntesEsAnterior();
        System.out.println("OK: una salida un segundo antes de la entrada lanza "
                + "IllegalArgumentException");
    }

    private static void sesentaMinutosCuestanUnaHora() {
        Afirmar.igual(1L, CalculadoraPermanencia.calcularHoras(
                MontajePrueba.hora(8, 0), MontajePrueba.hora(9, 0)),
                "Exactamente 60 minutos deben cobrar 1 hora");
    }

    private static void sesentaYUnMinutosCuestanDosHoras() {
        Afirmar.igual(2L, CalculadoraPermanencia.calcularHoras(
                MontajePrueba.hora(8, 0), MontajePrueba.hora(9, 1)),
                "61 minutos deben cobrar 2 horas");
    }

    private static void ceroMinutosNoCuestanHoras() {
        Afirmar.igual(0L, CalculadoraPermanencia.calcularHoras(
                MontajePrueba.hora(8, 0), MontajePrueba.hora(8, 0)),
                "Una permanencia de 0 minutos no debe cobrar horas");
    }

    private static void dosHorasYVeinteMinutosCuestanTresHoras() {
        Afirmar.igual(3L, CalculadoraPermanencia.calcularHoras(
                MontajePrueba.hora(8, 0), MontajePrueba.hora(10, 20)),
                "2 h 20 min deben cobrar 3 horas");
    }

    private static void treintaSegundosCuestanUnaHora() {
        Afirmar.igual(1L, CalculadoraPermanencia.calcularHoras(
                LocalDateTime.of(2026, 11, 27, 8, 0, 0),
                LocalDateTime.of(2026, 11, 27, 8, 0, 30)),
                "30 segundos son fracción de hora y deben cobrar 1 hora");
    }

    private static void unaHoraYMediaCuestaDosHoras() {
        Afirmar.igual(2L, CalculadoraPermanencia.calcularHoras(
                LocalDateTime.of(2026, 11, 27, 8, 0, 0),
                LocalDateTime.of(2026, 11, 27, 9, 0, 30)),
                "1 h 30 s deben cobrar 2 horas");
    }

    private static void unNanosegundoDeMasCuestaUnaHora() {
        Afirmar.igual(2L, CalculadoraPermanencia.calcularHoras(
                LocalDateTime.of(2026, 11, 27, 8, 0, 0),
                LocalDateTime.of(2026, 11, 27, 9, 0, 0, 1)),
                "1 h y 1 ns deben cobrar 2 horas");
    }

    private static void salidaAnteriorALaEntradaLanza() {
        Afirmar.lanza(IllegalArgumentException.class,
                () -> CalculadoraPermanencia.calcularHoras(
                        MontajePrueba.hora(10, 0), MontajePrueba.hora(9, 0)),
                "Una salida anterior a la entrada debe lanzar IllegalArgumentException");
    }

    private static void salidaUnSegundoAntesEsAnterior() {
        Afirmar.lanza(IllegalArgumentException.class,
                () -> CalculadoraPermanencia.calcularHoras(
                        LocalDateTime.of(2026, 11, 27, 10, 0, 0),
                        LocalDateTime.of(2026, 11, 27, 9, 59, 59)),
                "Una salida un segundo antes de la entrada debe lanzar IllegalArgumentException");
    }
}
