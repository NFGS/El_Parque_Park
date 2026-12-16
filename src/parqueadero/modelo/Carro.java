package parqueadero.modelo;

/**
 * Carro del parqueadero: se identifica por placa, con tarifa de $4.000 por hora o
 * fracción y cupo de 2.
 */
public class Carro extends Vehiculo {

    private static final String TIPO = "CARRO";
    private static final double TARIFA_POR_HORA = 4000;
    private static final int CUPO_MAXIMO = 2;
    private static final String ETIQUETA_REPORTE = "Carros";

    private final String placa;

    public Carro(String placa) {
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
