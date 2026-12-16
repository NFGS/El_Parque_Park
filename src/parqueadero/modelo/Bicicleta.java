package parqueadero.modelo;

/**
 * Bicicleta del parqueadero: se identifica por código de ficha, con tarifa de
 * $500 por hora o fracción y cupo de 5.
 */
public class Bicicleta extends Vehiculo {

    private static final String TIPO = "BICICLETA";
    private static final double TARIFA_POR_HORA = 500;
    private static final int CUPO_MAXIMO = 5;
    private static final String ETIQUETA_REPORTE = "Bicicletas";

    private final String codigoFicha;

    public Bicicleta(String codigoFicha) {
        super(TIPO);
        this.codigoFicha = codigoFicha;
    }

    @Override
    public String getIdentificador() {
        return codigoFicha;
    }

    @Override
    public double getTarifaPorHora() {
        return TARIFA_POR_HORA;
    }

    @Override
    public int getCupoMaximo() {
        return CUPO_MAXIMO;
    }

    @Override
    public String getEtiquetaReporte() {
        return ETIQUETA_REPORTE;
    }
}
