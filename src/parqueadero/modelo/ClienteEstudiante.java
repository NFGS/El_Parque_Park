package parqueadero.modelo;

/**
 * Cliente que paga el valor base del parqueadero con un descuento del 10 %.
 */
public class ClienteEstudiante extends Cliente {

    private static final double DESCUENTO_ESTUDIANTE = 0.10;

    public ClienteEstudiante(String nombre, String correo) {
        super(nombre, correo);
    }

    @Override
    public double calcularValor(double valorBase) {
        return valorBase - valorBase * DESCUENTO_ESTUDIANTE;
    }

    @Override
    public boolean esMensualidad() {
        return false;
    }
}
