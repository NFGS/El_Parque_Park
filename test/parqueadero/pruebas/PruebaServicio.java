package parqueadero.pruebas;

import java.util.List;

import parqueadero.caja.Caja;
import parqueadero.impresion.ImpresoraConsola;
import parqueadero.impresion.ImpresoraTiquetes;
import parqueadero.modelo.Carro;
import parqueadero.modelo.Vehiculo;
import parqueadero.notificacion.Notificador;
import parqueadero.pago.CatalogoMedios;
import parqueadero.pago.Efectivo;
import parqueadero.promocion.Promociones;
import parqueadero.reporte.ReporteMensual;
import parqueadero.repositorio.RepositorioMemoria;
import parqueadero.repositorio.RepositorioRegistros;
import parqueadero.servicio.ParqueaderoService;

/**
 * Pruebas del ensamblaje del servicio: rechaza tipos de vehículo repetidos y dependencias nulas.
 */
public final class PruebaServicio {

    private PruebaServicio() {
    }

    public static void main(String[] args) {
        rechazaTiposRepetidos();
        System.out.println("OK: el servicio rechaza dos tipos de vehículo repetidos");
        rechazaDependenciaNula();
        System.out.println("OK: el servicio rechaza una dependencia nula");
    }

    private static ParqueaderoService servicio(List<Vehiculo> tipos, CatalogoMedios medios,
            RepositorioRegistros repositorio) {
        Notificador notificador = new MontajePrueba.NotificadorPrueba();
        Promociones promociones = new Promociones(notificador);
        ImpresoraTiquetes impresora = new ImpresoraConsola();
        ReporteMensual reporte = new ReporteMensual();
        Caja caja = new Caja(medios);
        return new ParqueaderoService(tipos, medios, repositorio, notificador, promociones,
                impresora, reporte, caja);
    }

    private static void rechazaTiposRepetidos() {
        CatalogoMedios medios = new CatalogoMedios(List.of(new Efectivo()));
        List<Vehiculo> repetidos = List.of(new Carro("AAA111"), new Carro("BBB222"));
        Afirmar.lanza(IllegalArgumentException.class,
                () -> servicio(repetidos, medios, new RepositorioMemoria()),
                "Dos tipos CARRO en el catálogo deben rechazarse");
    }

    private static void rechazaDependenciaNula() {
        CatalogoMedios medios = new CatalogoMedios(List.of(new Efectivo()));
        Afirmar.lanza(NullPointerException.class,
                () -> servicio(List.of(new Carro("AAA111")), medios, null),
                "Un repositorio nulo debe rechazarse al construir el servicio");
    }
}
