package parqueadero.tiempo;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Calcula las horas cobrables de una permanencia en el parqueadero.
 */
public final class CalculadoraPermanencia {

    private CalculadoraPermanencia() {
    }

    /**
     * Calcula las horas cobrables redondeando hacia arriba la fracción de hora.
     * Duration.toMinutes() descarta los segundos. La tarifa se cobra por hora o fracción:
     * 2 h 20 min se liquidan como 3 h.
     *
     * @param entrada momento de entrada del vehículo
     * @param salida  momento de salida del vehículo; no debe ser anterior a
     *                la entrada
     * @return cantidad de horas cobrables
     * @throws IllegalArgumentException si la salida es anterior a la entrada
     */
    public static long calcularHoras(LocalDateTime entrada, LocalDateTime salida) {
        if (salida.isBefore(entrada)) {
            throw new IllegalArgumentException("La salida no puede ser anterior a la entrada");
        }
        long minutos = Duration.between(entrada, salida).toMinutes();
        long horas = minutos / 60;
        if (minutos % 60 != 0) {
            horas++;
        }
        return horas;
    }
}
