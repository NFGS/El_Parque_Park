package parqueadero.pago;

/**
 * Pago con Daviplata: sin recargo y con referencia {@code DAVIPLATA-} seguida de un
 * consecutivo que inicia en 2001. Cada instancia lleva su propio consecutivo, así que las
 * referencias no se repiten mientras el servicio cobre con la instancia del catálogo, que
 * admite una sola por código.
 */
public class Daviplata implements MedioPago {

    private static final int ULTIMO_NUMERO_USADO = 2000;

    private int ultimoNumeroUsado = ULTIMO_NUMERO_USADO;

    @Override
    public String getCodigo() {
        return "DAVIPLATA";
    }

    @Override
    public String getEtiquetaCierre() {
        return "Daviplata";
    }

    @Override
    public ResultadoPago cobrar(double valor) {
        ultimoNumeroUsado++;
        return new ResultadoPago(valor, "DAVIPLATA-" + ultimoNumeroUsado);
    }
}
