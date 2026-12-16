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
     * Calcula las horas cobrables redondeando hacia arriba la fracción de hora. La tarifa se
     * cobra por hora o fracción: 2 h 20 min se liquidan como 3 h, y un segundo de más ya cuenta
     * como una hora completa.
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
        Duration duracion = Duration.between(entrada, salida);
        if (duracion.isZero()) {
            return 0;
        }
        long segundos = duracion.getSeconds();
        long horas = segundos / 3600;
        if (segundos % 3600 != 0 || duracion.getNano() != 0) {
            horas++;
        }
        return horas;
    }
}
