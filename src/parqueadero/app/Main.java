package parqueadero.app;

import java.time.LocalDateTime;
import java.util.List;

import parqueadero.modelo.Bicicleta;
import parqueadero.modelo.Carro;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.ClienteEstandar;
import parqueadero.modelo.ClienteEstudiante;
import parqueadero.modelo.ClienteMensualidad;
import parqueadero.modelo.Moto;
import parqueadero.modelo.Vehiculo;
import parqueadero.pago.Efectivo;
import parqueadero.pago.MedioPago;
import parqueadero.pago.Nequi;
import parqueadero.pago.Tarjeta;
import parqueadero.roles.Administrador;
import parqueadero.roles.Taquillero;
import parqueadero.servicio.ParqueaderoService;

public class Main {

    public static void main(String[] args) {
        Carro carroAna = new Carro("ABC123");
        Moto motoLuis = new Moto("XYZ98F");
        Bicicleta bicicletaLuis = new Bicicleta("B-07");
        Carro carroMarta = new Carro("DEF456");
        Carro carroJorge = new Carro("GHI789");

        // Un representante de cada tipo soportado: el reporte solo usa su tipo y su etiqueta.
        List<Vehiculo> catalogoTipos = List.of(carroAna, motoLuis, bicicletaLuis);

        Efectivo efectivo = new Efectivo();
        Tarjeta tarjeta = new Tarjeta();
        Nequi nequi = new Nequi();
        // El orden de esta lista define el orden de las líneas del cierre de caja.
        List<MedioPago> mediosPago = List.of(efectivo, tarjeta, nequi);

        ParqueaderoService servicio = new ParqueaderoService(catalogoTipos, mediosPago);
        Taquillero taquillero = new Taquillero(servicio);
        Administrador administrador = new Administrador(servicio);

        Cliente ana = new ClienteEstandar("Ana Gomez", "ana@correo.com");
        Cliente luis = new ClienteEstudiante("Luis Rios", null);
        Cliente marta = new ClienteMensualidad("Marta Lopez", "marta@correo.com");
        Cliente jorge = new ClienteEstandar("Jorge Perez", null);

        taquillero.registrarEntrada(carroAna, ana, LocalDateTime.of(2026, 11, 27, 8, 0));
        taquillero.registrarEntrada(motoLuis, luis, LocalDateTime.of(2026, 11, 27, 8, 15));
        taquillero.registrarEntrada(bicicletaLuis, luis, LocalDateTime.of(2026, 11, 27, 8, 30));
        taquillero.registrarEntrada(carroMarta, marta, LocalDateTime.of(2026, 11, 27, 9, 0));
        taquillero.registrarEntrada(carroJorge, jorge, LocalDateTime.of(2026, 11, 27, 9, 10));

        taquillero.registrarSalida("ABC123", LocalDateTime.of(2026, 11, 27, 10, 20), efectivo);
        taquillero.registrarSalida("XYZ98F", LocalDateTime.of(2026, 11, 27, 9, 0), nequi);
        taquillero.registrarSalida("B-07", LocalDateTime.of(2026, 11, 27, 12, 0), tarjeta);
        taquillero.registrarSalida("DEF456", LocalDateTime.of(2026, 11, 27, 17, 0), efectivo);
        taquillero.registrarSalida("ZZZ000", LocalDateTime.of(2026, 11, 27, 17, 5), efectivo);

        administrador.cerrarCaja();
        administrador.generarReporteMensual();
        administrador.enviarCorreoPromocional("Este fin de semana la primera hora es gratis.");
    }
}
