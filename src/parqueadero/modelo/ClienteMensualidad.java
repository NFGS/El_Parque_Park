package parqueadero.modelo;

/**
 * Cliente con mensualidad: no paga valor por evento.
 */
public class ClienteMensualidad extends Cliente {

    public ClienteMensualidad(String nombre, String correo) {
        super(nombre, correo);
    }

    @Override
    public double calcularValor(double valorBase) {
        return 0;
    }

    @Override
    public boolean esMensualidad() {
        return true;
    }
}
