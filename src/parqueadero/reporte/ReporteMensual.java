package parqueadero.reporte;

import java.util.List;

import parqueadero.formato.FormatoMoneda;
import parqueadero.modelo.Registro;

/**
 * Cuenta los registros por tipo, suma los ingresos de los cerrados
 * e imprime el reporte en consola.
 */
public class ReporteMensual {

    private static final String SEPARADOR = "==============================";

    /**
     * Genera e imprime en consola el reporte mensual a partir de todos los registros
     * del parqueadero.
     *
     * @param registros registros activos e inactivos
     */
    public void generar(List<Registro> registros) {
        int carros = 0;
        int motos = 0;
        int bicicletas = 0;
        double ingresos = 0;
        for (Registro r : registros) {
            if (r.tipo.equals("CARRO")) {
                carros++;
            } else if (r.tipo.equals("MOTO")) {
                motos++;
            } else if (r.tipo.equals("BICICLETA")) {
                bicicletas++;
            }
            if (!r.activo) {
                ingresos = ingresos + r.valor;
            }
        }
        System.out.println("====== REPORTE MENSUAL =======");
        System.out.println("Carros:     " + carros);
        System.out.println("Motos:      " + motos);
        System.out.println("Bicicletas: " + bicicletas);
        System.out.println("Ingresos:   " + FormatoMoneda.pesos(ingresos));
        System.out.println(SEPARADOR);
        System.out.println();
    }
}
