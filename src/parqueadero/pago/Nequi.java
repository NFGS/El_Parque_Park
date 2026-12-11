package parqueadero.pago;

/**
 * Pago con Nequi: sin recargo y con referencia {@code NEQUI-} seguida de un consecutivo.
 * Cada instancia lleva su propio consecutivo. El servicio cobra siempre con la instancia
 * del catálogo, que admite una sola por código, así que las referencias no se repiten.
 */
public class Nequi implements MedioPago {

    private static final int CONSECUTIVO_INICIAL = 1000;

    private int consecutivo = CONSECUTIVO_INICIAL;

    @Override
    public String getCodigo() {
        return "NEQUI";
    }

    @Override
    public String getEtiquetaCierre() {
        return "Nequi";
    }

    @Override
    public ResultadoPago cobrar(double valor) {
        // Se incrementa antes de armar la referencia para que el primer cobro sea NEQUI-1001,
        // como en el escenario base.
        consecutivo++;
        return new ResultadoPago(valor, "NEQUI-" + consecutivo);
    }
}
