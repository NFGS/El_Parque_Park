package parqueadero.modelo;

/**
 * Camioneta del parqueadero: se identifica por placa, con tarifa de $5.000 por
 * hora o fracción y cupo de 1.
 */
public class Camioneta extends Vehiculo {

    private static final String TIPO = "CAMIONETA";
    private static final double TARIFA_POR_HORA = 5000;
    private static final int CUPO_MAXIMO = 1;
    private static final String ETIQUETA_REPORTE = "Camionetas";

    private final String placa;

    public Camioneta(String placa) {
        super(TIPO);
        this.placa = placa;
    }

    @Override
    public String getIdentificador() {
        return placa;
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
