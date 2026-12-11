package parqueadero.modelo;

public class Bicicleta extends Vehiculo {

    private final String codigoFicha;

    public Bicicleta(String codigoFicha) {
        super("BICICLETA");
        this.codigoFicha = codigoFicha;
    }

    @Override
    public String getIdentificador() {
        return codigoFicha;
    }
}
