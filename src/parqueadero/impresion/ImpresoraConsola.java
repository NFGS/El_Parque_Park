package parqueadero.impresion;

import java.util.Locale;

import parqueadero.modelo.ClienteMensualidad;
import parqueadero.modelo.Registro;

/**
 * Impresora de tiquetes que escribe en la consola con el formato del parqueadero.
 */
public class ImpresoraConsola implements ImpresoraTiquetes {

    private static final String SEPARADOR = "==============================";

    @Override
    public void imprimirEntrada(Registro registro) {
        imprimirEncabezado("TIQUETE DE ENTRADA");
        System.out.println("Vehiculo: " + registro.tipo + " " + registro.identificador);
        System.out.println("Cliente:  " + registro.cliente.getNombre());
        System.out.println("Entrada:  " + registro.horaEntrada.toLocalTime());
        System.out.println(SEPARADOR);
    }

    @Override
    public void imprimirSalida(Registro registro, long horas, String referencia) {
        imprimirEncabezado("TIQUETE DE SALIDA");
        System.out.println("Vehiculo: " + registro.tipo + " " + registro.identificador);
        System.out.println("Cliente:  " + registro.cliente.getNombre());
        System.out.println("Entrada:  " + registro.horaEntrada.toLocalTime());
        System.out.println("Salida:   " + registro.horaSalida.toLocalTime());
        System.out.println("Tiempo:   " + horas + " h");
        if (registro.cliente instanceof ClienteMensualidad) {
            System.out.println("Valor:    Mensualidad");
        } else {
            System.out.println("Valor:    " + String.format(Locale.ROOT, "$%,.0f", registro.valor).replace(',', '.'));
        }
        System.out.println("Pago:     " + registro.medioPago);
        if (referencia != null && !referencia.isEmpty()) {
            System.out.println("Ref.:     " + referencia);
        }
        System.out.println(SEPARADOR);
    }

    private void imprimirEncabezado(String titulo) {
        System.out.println(SEPARADOR);
        System.out.println("     PARQUEADERO EL PARQUE");
        System.out.println("      " + titulo);
        System.out.println(SEPARADOR);
    }
}
