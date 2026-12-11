package parqueadero.pago;

/**
 * Pago en efectivo: sin recargo y sin referencia.
 */
public class Efectivo implements MedioPago {

    @Override
    public String getCodigo() {
        return "EFECTIVO";
    }

    @Override
    public String getEtiquetaCierre() {
        return "Efectivo";
    }

    @Override
    public ResultadoPago cobrar(double valor) {
        return new ResultadoPago(valor, "");
    }
}
