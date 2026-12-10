package parqueadero.modelo;

public class ClienteMensualidad extends Cliente {

    public ClienteMensualidad(String nombre, String correo) {
        super(nombre, correo, false);
    }

    @Override
    public void pagar(double valor) {
        throw new UnsupportedOperationException("Los clientes con mensualidad no pagan por evento");
    }
}
