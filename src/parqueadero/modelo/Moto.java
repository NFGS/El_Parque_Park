package parqueadero.modelo;

public class Moto extends Vehiculo {

    private final String placa;

    public Moto(String placa) {
        super("MOTO");
        this.placa = placa;
    }

    @Override
    public String getIdentificador() {
        return placa;
    }
}
