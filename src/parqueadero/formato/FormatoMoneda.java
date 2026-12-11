package parqueadero.formato;

import java.util.Locale;

/**
 * Formato de moneda compartido por los tiquetes, la caja y los reportes.
 */
public final class FormatoMoneda {

    private FormatoMoneda() {
    }

    /**
     * Convierte un valor a pesos con separador de miles y sin decimales.
     *
     * @param valor cantidad a formatear
     * @return el valor con el formato {@code $0.000}
     */
    public static String pesos(double valor) {
        // Locale.ROOT evita separadores regionales y la coma se cambia por punto
        // para que los tiquetes se vean igual en cualquier sistema.
        return String.format(Locale.ROOT, "$%,.0f", valor).replace(',', '.');
    }
}
