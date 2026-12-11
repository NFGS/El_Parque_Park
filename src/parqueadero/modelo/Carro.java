package parqueadero.modelo;

public class Carro extends Vehiculo {

    private final String placa;

    public Carro(String placa) {
        super("CARRO");
        this.placa = placa;
    }

    @Override
    public String getIdentificador() {
        return placa;
    }
}
