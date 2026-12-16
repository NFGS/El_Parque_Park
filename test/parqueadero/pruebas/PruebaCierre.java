package parqueadero.pruebas;

import java.util.List;

import parqueadero.caja.Caja;
import parqueadero.modelo.Camioneta;
import parqueadero.modelo.Carro;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.ClienteEstandar;
import parqueadero.pago.CatalogoMedios;
import parqueadero.pago.Efectivo;
import parqueadero.pruebas.MontajePrueba.Montaje;

/**
 * Pruebas del cierre de caja: el cierre imprime los cobros y reinicia los totales.
 */
public final class PruebaCierre {

    private PruebaCierre() {
    }

    public static void main(String[] args) {
        cierreReiniciaLosTotales();
        System.out.println(
                "OK: el cierre muestra el cobro en efectivo y el siguiente empieza en cero");
        cierreMuestraDaviplataSoloConCobros();
        System.out.println(
                "OK: el cierre muestra Daviplata solo cuando hay cobros con ese medio");
        cajaRechazaValoresInvalidos();
        System.out.println(
                "OK: la caja rechaza un medio nulo y un valor negativo o no finito");
    }

    private static void cierreReiniciaLosTotales() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(8, 0)));
        Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "ABC123", MontajePrueba.hora(9, 0), montaje.efectivo()));

        String primerCierre = Afirmar.capturar(() -> montaje.administrador().cerrarCaja());
        String segundoCierre = Afirmar.capturar(() -> montaje.administrador().cerrarCaja());

        Afirmar.contieneLinea(primerCierre, "Efectivo: $4.000",
                "El primer cierre debe mostrar el cobro de $4.000 en efectivo");
        Afirmar.contieneLinea(segundoCierre, "Total:    $0",
                "El segundo cierre, sin cobros nuevos, debe mostrar total de $0");
        Afirmar.noContiene(segundoCierre, "Efectivo:",
                "El segundo cierre no debe repetir la línea de Efectivo");
    }

    private static void cajaRechazaValoresInvalidos() {
        Caja caja = new Caja(new CatalogoMedios(List.of(new Efectivo())));
        Afirmar.lanza(NullPointerException.class, () -> caja.acumular(null, 100),
                "Un medio nulo no debe acumularse en la caja");
        Afirmar.lanza(IllegalArgumentException.class, () -> caja.acumular(new Efectivo(), -1),
                "Un valor negativo no debe acumularse en la caja");
        Afirmar.lanza(IllegalArgumentException.class,
                () -> caja.acumular(new Efectivo(), Double.NaN),
                "Un valor no finito no debe acumularse en la caja");
    }

    private static void cierreMuestraDaviplataSoloConCobros() {
        Montaje montaje = MontajePrueba.crear();
        Cliente jorge = new ClienteEstandar("Jorge Perez", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Camioneta("JKL321"), jorge, MontajePrueba.hora(13, 0)));
        Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "JKL321", MontajePrueba.hora(15, 30), montaje.daviplata()));

        String cierre = Afirmar.capturar(() -> montaje.administrador().cerrarCaja());

        Afirmar.contieneLinea(cierre, "Daviplata: $15.000",
                "El cierre debe mostrar el cobro de $15.000 con Daviplata");
        Afirmar.contieneLinea(cierre, "Total:    $15.000",
                "El total del cierre debe ser de $15.000");
        Afirmar.noContiene(cierre, "Efectivo:",
                "El cierre no debe mostrar Efectivo si no hubo cobros en efectivo");
        Afirmar.noContiene(cierre, "Tarjeta:",
                "El cierre no debe mostrar Tarjeta si no hubo cobros con tarjeta");
        Afirmar.noContiene(cierre, "Nequi:",
                "El cierre no debe mostrar Nequi si no hubo cobros con Nequi");
    }
}
