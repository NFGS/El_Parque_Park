package parqueadero.modelo;

public class Bicicleta extends Vehiculo {

    private String codigoFicha;

    public Bicicleta(String codigoFicha) {
        super(null, "BICICLETA");
        this.codigoFicha = codigoFicha;
    }

    @Override
    public String getPlaca() {
        throw new UnsupportedOperationException("Las bicicletas no tienen placa");
    }

    public String getCodigoFicha() {
        return codigoFicha;
    }
}
