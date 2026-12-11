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

    public final String getTipo() {
        return tipo;
    }
}
