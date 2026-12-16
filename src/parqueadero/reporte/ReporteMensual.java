package parqueadero.reporte;

import java.util.List;
import java.util.Locale;

import parqueadero.formato.FormatoMoneda;
import parqueadero.modelo.Registro;
import parqueadero.modelo.Vehiculo;

/**
 * Cuenta los registros de cada tipo de vehículo soportado, suma los ingresos
 * de los cerrados e imprime el reporte en consola.
 */
public class ReporteMensual {

    private static final String SEPARADOR = "==============================";

    /**
     * Genera e imprime en consola el reporte mensual a partir de todos los registros
     * del parqueadero y del catálogo de tipos de vehículo soportados.
     *
     * @param registros registros activos e inactivos
     * @param tipos tipos de vehículo soportados, en el orden en que se muestran
     */
    public void generar(List<Registro> registros, List<Vehiculo> tipos) {
        double ingresos = 0;
        for (Registro r : registros) {
            if (!r.estaActivo()) {
                ingresos = ingresos + r.getValor();
            }
        }

        System.out.println("====== REPORTE MENSUAL =======");
        for (Vehiculo tipo : tipos) {
            int conteo = contarPorTipo(registros, tipo.getTipo());
            if (conteo > 0) {
                String linea = String.format(Locale.ROOT, "%-12s%s",
                        tipo.getEtiquetaReporte() + ":", conteo);
                System.out.println(linea);
            }
        }
        System.out.println("Ingresos:   " + FormatoMoneda.pesos(ingresos));
        System.out.println(SEPARADOR);
        System.out.println();
    }

    private int contarPorTipo(List<Registro> registros, String tipo) {
        int conteo = 0;
        for (Registro r : registros) {
            if (tipo.equals(r.getTipo())) {
                conteo++;
            }
        }
        return conteo;
    }
}
