package parqueadero.caja;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import parqueadero.formato.FormatoMoneda;
import parqueadero.pago.MedioPago;

/**
 * Acumula los ingresos por medio de pago y los imprime al cerrar la caja.
 * Los valores recibidos ya incluyen los descuentos y recargos aplicados en el cobro.
 */
public class Caja {

    private static final String SEPARADOR = "==============================";
    private static final int ANCHO_ROTULO = 10;

    private final List<MedioPago> mediosPago;
    private final Map<String, Double> totalesPorCodigo = new HashMap<>();

    /**
     * Crea la caja para los medios de pago aceptados por el parqueadero.
     *
     * @param mediosPago medios de pago; su orden define el orden de las líneas del cierre
     * @throws IllegalArgumentException si el catálogo repite un código
     */
    public Caja(List<MedioPago> mediosPago) {
        this.mediosPago = List.copyOf(mediosPago);
        Set<String> codigosVistos = new HashSet<>();
        for (MedioPago medio : this.mediosPago) {
            if (!codigosVistos.add(medio.getCodigo())) {
                throw new IllegalArgumentException(
                        "Medio de pago duplicado en la caja: " + medio.getCodigo());
            }
        }
    }

    /**
     * Suma un cobro al total de su medio de pago.
     *
     * @param medioPago medio con el que se cobró; debe pertenecer al catálogo de la caja
     * @param valor     monto cobrado, con los recargos del medio ya aplicados
     * @throws IllegalArgumentException si el medio no pertenece al catálogo de la caja
     */
    public void acumular(MedioPago medioPago, double valor) {
        String codigo = medioPago.getCodigo();
        if (!perteneceAlCatalogo(codigo)) {
            throw new IllegalArgumentException("Medio de pago fuera del catalogo de caja: " + codigo);
        }
        totalesPorCodigo.merge(codigo, valor, Double::sum);
    }

    /**
     * Imprime el corte por medio de pago y reinicia los totales acumulados.
     * Solo aparecen los medios con cobros desde el cierre anterior, en el orden de la lista.
     */
    public void cerrar() {
        System.out.println("======= CIERRE DE CAJA =======");
        double total = 0;
        // Se recorre la lista y no el mapa: el orden del cierre y la suma no dependen
        // del orden interno de HashMap.
        for (MedioPago medioPago : mediosPago) {
            Double totalMedio = totalesPorCodigo.get(medioPago.getCodigo());
            if (totalMedio != null) {
                imprimirLinea(medioPago.getEtiquetaCierre(), totalMedio);
                total += totalMedio;
            }
        }
        imprimirLinea("Total", total);
        System.out.println(SEPARADOR);
        System.out.println();
        totalesPorCodigo.clear();
    }

    private boolean perteneceAlCatalogo(String codigo) {
        for (MedioPago medio : mediosPago) {
            if (medio.getCodigo().equals(codigo)) {
                return true;
            }
        }
        return false;
    }

    private void imprimirLinea(String etiqueta, double valor) {
        String rotulo = etiqueta + ":";
        // Siempre deja al menos un espacio: "Daviplata:" ocupa las 10 columnas del rótulo.
        String relleno = " ".repeat(Math.max(1, ANCHO_ROTULO - rotulo.length()));
        System.out.println(rotulo + relleno + FormatoMoneda.pesos(valor));
    }
}
