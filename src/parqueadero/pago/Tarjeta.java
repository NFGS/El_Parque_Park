package parqueadero.pago;

/**
 * Pago con tarjeta: suma un recargo del 3 % al valor cobrado; sin referencia.
 */
public class Tarjeta implements MedioPago {

    private static final double RECARGO = 0.03;

    @Override
    public String getCodigo() {
        return "TARJETA";
    }

    @Override
    public String getEtiquetaCierre() {
        return "Tarjeta";
    }

    @Override
    public ResultadoPago cobrar(double valor) {
        // El recargo se suma antes de registrar el cobro: el tiquete, la caja y el total
        // del cliente muestran el mismo valor.
        double valorConRecargo = valor + (valor * RECARGO);
        return new ResultadoPago(valorConRecargo, "");
    }
}
