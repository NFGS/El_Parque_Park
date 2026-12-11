package parqueadero.modelo;

/**
 * Vehículo que puede ingresar al parqueadero y registrarse con un identificador.
 */
public abstract class Vehiculo {

    private final String tipo;

    protected Vehiculo(String tipo) {
        this.tipo = tipo;
    }

    /**
     * Identificador con el que se registra y busca el vehículo: su placa
     * o su código de ficha, según el tipo.
     * <p>
     * Debe ser único entre los vehículos activos, porque la búsqueda de salida
     * se hace por identificador sin conocer el tipo.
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
}
