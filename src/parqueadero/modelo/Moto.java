package parqueadero.modelo;

public class Moto extends Vehiculo {

    private static final String TIPO = "MOTO";
    private static final double TARIFA_POR_HORA = 2000;
    private static final int CUPO_MAXIMO = 3;
    private static final String ETIQUETA_REPORTE = "Motos";

    private final String placa;

    public Moto(String placa) {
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
