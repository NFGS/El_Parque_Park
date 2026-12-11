package parqueadero.caja;

import parqueadero.formato.FormatoMoneda;

/**
 * Acumula los ingresos por medio de pago y los imprime al cerrar la caja.
 * Los valores recibidos ya incluyen los descuentos y recargos aplicados en el cobro.
 */
public class Caja {

    private static final String SEPARADOR = "==============================";

    private double totalEfectivo;
    private double totalTarjeta;
    private double totalNequi;

    public void acumularEfectivo(double valor) {
        totalEfectivo += valor;
    }

    /**
     * Acumula un pago con tarjeta; el recargo del 3 % ya viene incluido en {@code valor}.
     *
     * @param valor monto cobrado con el recargo aplicado
     */
    public void acumularTarjeta(double valor) {
        totalTarjeta += valor;
    }

    public void acumularNequi(double valor) {
        totalNequi += valor;
    }

    /**
     * Imprime el corte por medio de pago y reinicia los totales acumulados.
     */
    public void cerrar() {
        double total = totalEfectivo + totalTarjeta + totalNequi;
        System.out.println("======= CIERRE DE CAJA =======");
        System.out.println("Efectivo: " + FormatoMoneda.pesos(totalEfectivo));
        System.out.println("Tarjeta:  " + FormatoMoneda.pesos(totalTarjeta));
        System.out.println("Nequi:    " + FormatoMoneda.pesos(totalNequi));
        System.out.println("Total:    " + FormatoMoneda.pesos(total));
        System.out.println(SEPARADOR);
        System.out.println();
        totalEfectivo = 0;
        totalTarjeta = 0;
        totalNequi = 0;
    }
}
