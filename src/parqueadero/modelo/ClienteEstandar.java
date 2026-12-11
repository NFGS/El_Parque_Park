package parqueadero.modelo;

/**
 * Cliente sin condiciones especiales: paga el valor base del parqueadero.
 */
public class ClienteEstandar extends Cliente {

    public ClienteEstandar(String nombre, String correo) {
        super(nombre, correo);
    }

    @Override
    public double calcularValor(double valorBase) {
        return valorBase;
    }

    @Override
    public boolean esMensualidad() {
        return false;
    }
}
