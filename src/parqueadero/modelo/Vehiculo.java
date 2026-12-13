package parqueadero.modelo;

import java.util.Locale;

/**
 * Vehículo que puede ingresar al parqueadero y registrarse con un identificador.
 */
public abstract class Vehiculo {

    private final String tipo;

    protected Vehiculo(String tipo) {
        this.tipo = tipo;
    }

    /**
     * Identificador tal como se construyó el vehículo: su placa o su código de ficha, según el
     * tipo. El servicio lo normaliza con {@link #normalizarIdentificador(String)} antes de
     * registrarlo o buscarlo, así que la unicidad y la búsqueda aplican a esa forma normalizada.
     * <p>
     * Su forma normalizada debe ser única entre los vehículos activos, porque la búsqueda de
     * salida se hace por identificador sin conocer el tipo.
     *
     * @return identificador del vehículo
     */
    public abstract String getIdentificador();

    /**
     * Tarifa por hora o fracción que aplica al tipo de vehículo.
     *
     * @return valor de la tarifa por hora
     */
    public abstract double getTarifaPorHora();

    /**
     * Cantidad de vehículos de este tipo que pueden estar activos a la vez.
     *
     * @return cupo máximo del tipo de vehículo
     */
    public abstract int getCupoMaximo();

    /**
     * Etiqueta del tipo de vehículo en el reporte mensual.
     *
     * @return etiqueta del tipo, por ejemplo {@code Carros}
     */
    public abstract String getEtiquetaReporte();

    /**
     * Clave estable y única del tipo de vehículo, usada para agrupar los registros
     * y para calcular los cupos.
     *
     * @return clave del tipo de vehículo
     */
    public final String getTipo() {
        return tipo;
    }

    /**
     * Normaliza el identificador para compararlo: quita los espacios en blanco Unicode, los
     * caracteres de control y los invisibles de formato, y pasa a mayúsculas. Si solo quedaban
     * esos caracteres, devuelve cadena vacía; un valor null se devuelve como null.
     *
     * @param valor identificador tal como lo escribió quien lo registra o quien retira el vehículo
     * @return identificador normalizado, o {@code null} si el valor es {@code null}
     */
    public static String normalizarIdentificador(String valor) {
        if (valor == null) {
            return null;
        }
        return valor.replaceAll("[\\p{IsWhite_Space}\\p{Cc}\\p{Cf}]+", "").toUpperCase(Locale.ROOT);
    }
}
