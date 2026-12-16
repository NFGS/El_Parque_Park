package parqueadero.caja;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import parqueadero.formato.FormatoMoneda;
import parqueadero.pago.CatalogoMedios;
import parqueadero.pago.MedioPago;

/**
 * Acumula los ingresos por medio de pago y los imprime al cerrar la caja.
 * Los valores recibidos ya incluyen los descuentos y recargos aplicados en el cobro.
 */
public class Caja {

    private static final String SEPARADOR = "==============================";
    private static final int ANCHO_ROTULO = 10;

    private final CatalogoMedios catalogoMedios;
    private final Map<String, Double> totalesPorCodigo = new HashMap<>();

    /**
     * Crea la caja para los medios de pago aceptados por el parqueadero.
     *
     * @param catalogoMedios medios de pago; su orden define el orden de las líneas del cierre
     * @throws NullPointerException si el catálogo es null
     */
    public Caja(CatalogoMedios catalogoMedios) {
        this.catalogoMedios = Objects.requireNonNull(catalogoMedios,
                "El catalogo de medios es obligatorio");
    }

    /**
     * Indica si esta caja se construyó con el catálogo de medios indicado.
     *
     * @param catalogo catálogo de medios a comparar
     * @return {@code true} si es el mismo catálogo con el que se construyó la caja
     */
    public boolean usaElCatalogo(CatalogoMedios catalogo) {
        return catalogoMedios == catalogo;
    }

    /**
     * Suma un cobro al total de su medio de pago.
     *
     * @param medioPago medio con el que se cobró; debe pertenecer al catálogo de la caja
     * @param valor     monto cobrado en pesos enteros, tal como lo devuelve
     *                  {@code ResultadoPago.valor()}
     * @throws IllegalArgumentException si el medio no pertenece al catálogo de la caja o el
     *                                  valor es negativo o no es finito
     * @throws NullPointerException     si el medio de pago es null
     */
    public void acumular(MedioPago medioPago, double valor) {
        Objects.requireNonNull(medioPago, "El medio de pago es obligatorio");
        if (!Double.isFinite(valor) || valor < 0) {
            throw new IllegalArgumentException("El valor cobrado debe ser finito y no negativo");
        }
        String codigo = medioPago.getCodigo();
        if (catalogoMedios.buscarPorCodigo(codigo) == null) {
            throw new IllegalArgumentException(
                    "Medio de pago fuera del catalogo de caja: " + codigo);
        }
        totalesPorCodigo.merge(codigo, valor, Double::sum);
    }

    /**
     * Imprime el corte por medio de pago y reinicia los totales acumulados.
     * Solo aparecen los medios con cobros desde el cierre anterior, en el orden del catálogo.
     */
    public void cerrar() {
        System.out.println("======= CIERRE DE CAJA =======");
        double total = 0;
        // Se recorre el catálogo y no el mapa: el orden del cierre no depende del orden
        // interno de HashMap.
        for (MedioPago medioPago : catalogoMedios.listar()) {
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

    private void imprimirLinea(String etiqueta, double valor) {
        String rotulo = etiqueta + ":";
        // Siempre deja al menos un espacio: "Daviplata:" ocupa las 10 columnas del rótulo.
        String relleno = " ".repeat(Math.max(1, ANCHO_ROTULO - rotulo.length()));
        System.out.println(rotulo + relleno + FormatoMoneda.pesos(valor));
    }
}
