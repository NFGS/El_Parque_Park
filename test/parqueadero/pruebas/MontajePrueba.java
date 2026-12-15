package parqueadero.pruebas;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Objects;

import parqueadero.caja.Caja;
import parqueadero.impresion.ImpresoraConsola;
import parqueadero.impresion.ImpresoraTiquetes;
import parqueadero.modelo.Bicicleta;
import parqueadero.modelo.Camioneta;
import parqueadero.modelo.Carro;
import parqueadero.modelo.Moto;
import parqueadero.modelo.Vehiculo;
import parqueadero.notificacion.Notificador;
import parqueadero.pago.CatalogoMedios;
import parqueadero.pago.Daviplata;
import parqueadero.pago.Efectivo;
import parqueadero.pago.Nequi;
import parqueadero.pago.Tarjeta;
import parqueadero.promocion.Promociones;
import parqueadero.reporte.ReporteMensual;
import parqueadero.repositorio.RepositorioMemoria;
import parqueadero.repositorio.RepositorioRegistros;
import parqueadero.roles.Administrador;
import parqueadero.roles.Taquillero;
import parqueadero.servicio.ParqueaderoService;

/**
 * Arma un parqueadero nuevo con las mismas clases que {@code Main}. El notificador es la única
 * pieza que cambia el comportamiento: guarda los correos en memoria en lugar de imprimirlos.
 */
final class MontajePrueba {

    private MontajePrueba() {
    }

    /**
     * Crea un parqueadero limpio. Cada caso llama a este método, así que los consecutivos de los
     * medios y los registros empiezan desde cero.
     *
     * @return el parqueadero y los puntos de acceso que usan los casos
     */
    static Montaje crear() {
        // Un representante por tipo, como en Main. La lista aporta tipo y etiqueta del reporte;
        // cupo y tarifa salen del vehículo que llega; el identificador del representante no se usa.
        List<Vehiculo> tipos = List.of(new Carro(""), new Moto(""), new Bicicleta(""),
                new Camioneta(""));

        Efectivo efectivo = new Efectivo();
        Tarjeta tarjeta = new Tarjeta();
        Nequi nequi = new Nequi();
        Daviplata daviplata = new Daviplata();
        CatalogoMedios catalogoMedios =
                new CatalogoMedios(List.of(efectivo, tarjeta, nequi, daviplata));

        RepositorioRegistros repositorio = new RepositorioMemoria();
        NotificadorPrueba notificador = new NotificadorPrueba();
        Promociones promociones = new Promociones(notificador);
        ImpresoraTiquetes impresora = new ImpresoraConsola();
        ReporteMensual reporte = new ReporteMensual();
        Caja caja = new Caja(catalogoMedios);

        ParqueaderoService servicio = new ParqueaderoService(tipos, catalogoMedios,
                repositorio, notificador, promociones, impresora, reporte, caja);

        return new Montaje(new Taquillero(servicio), new Administrador(servicio), repositorio,
                notificador, efectivo, tarjeta, nequi, daviplata);
    }

    /**
     * Hora de las pruebas. Todas caen el mismo día, como en el escenario de {@code Main}.
     *
     * @param hora   hora del día
     * @param minuto minuto de la hora
     * @return fecha y hora de la prueba
     */
    static LocalDateTime hora(int hora, int minuto) {
        return LocalDateTime.of(2026, 11, 27, hora, minuto);
    }

    /**
     * Piezas de un parqueadero armado para una prueba.
     */
    record Montaje(Taquillero taquillero, Administrador administrador,
            RepositorioRegistros repositorio, NotificadorPrueba notificador,
            Efectivo efectivo, Tarjeta tarjeta, Nequi nequi, Daviplata daviplata) {
    }

    /**
     * Notificador de prueba: guarda cada envío en memoria en lugar de imprimirlo. Puede fallar
     * para un destino, para probar que un fallo de envío no deshace la operación.
     */
    static final class NotificadorPrueba implements Notificador {

        private final List<String> enviados = new ArrayList<>();
        private final Set<String> destinosQueFallan = new HashSet<>();

        void fallarPara(String destino) {
            destinosQueFallan.add(destino);
        }

        @Override
        public void enviar(String destino, String asunto, String mensaje) {
            Objects.requireNonNull(destino, "El destino es obligatorio");
            if (destinosQueFallan.contains(destino)) {
                throw new IllegalStateException("Fallo simulado al enviar a " + destino);
            }
            enviados.add(destino + " | " + asunto + " | " + mensaje);
        }

        List<String> enviados() {
            return List.copyOf(enviados);
        }
    }
}
