package parqueadero.app;

import java.time.LocalDateTime;

import parqueadero.modelo.Bicicleta;
import parqueadero.modelo.Carro;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.ClienteEstandar;
import parqueadero.modelo.ClienteEstudiante;
import parqueadero.modelo.ClienteMensualidad;
import parqueadero.modelo.Moto;
import parqueadero.roles.Administrador;
import parqueadero.roles.Taquillero;
import parqueadero.servicio.ParqueaderoService;

public class Main {

    public static void main(String[] args) {
        ParqueaderoService servicio = new ParqueaderoService();
        Taquillero taquillero = new Taquillero(servicio);
        Administrador administrador = new Administrador(servicio);

        Cliente ana = new ClienteEstandar("Ana Gomez", "ana@correo.com");
        Cliente luis = new ClienteEstudiante("Luis Rios", null);
        Cliente marta = new ClienteMensualidad("Marta Lopez", "marta@correo.com");
        Cliente jorge = new ClienteEstandar("Jorge Perez", null);

        taquillero.registrarEntrada(new Carro("ABC123"), ana, LocalDateTime.of(2026, 11, 27, 8, 0));
        taquillero.registrarEntrada(new Moto("XYZ98F"), luis, LocalDateTime.of(2026, 11, 27, 8, 15));
        taquillero.registrarEntrada(new Bicicleta("B-07"), luis, LocalDateTime.of(2026, 11, 27, 8, 30));
        taquillero.registrarEntrada(new Carro("DEF456"), marta, LocalDateTime.of(2026, 11, 27, 9, 0));
        taquillero.registrarEntrada(new Carro("GHI789"), jorge, LocalDateTime.of(2026, 11, 27, 9, 10));

        taquillero.registrarSalida("ABC123", LocalDateTime.of(2026, 11, 27, 10, 20), "EFECTIVO");
        taquillero.registrarSalida("XYZ98F", LocalDateTime.of(2026, 11, 27, 9, 0), "NEQUI");
        taquillero.registrarSalida("B-07", LocalDateTime.of(2026, 11, 27, 12, 0), "TARJETA");
        taquillero.registrarSalida("DEF456", LocalDateTime.of(2026, 11, 27, 17, 0), "EFECTIVO");
        taquillero.registrarSalida("ZZZ000", LocalDateTime.of(2026, 11, 27, 17, 5), "EFECTIVO");

        administrador.cerrarCaja();
        administrador.generarReporteMensual();
        administrador.enviarCorreoPromocional("Este fin de semana la primera hora es gratis.");
    }
}
