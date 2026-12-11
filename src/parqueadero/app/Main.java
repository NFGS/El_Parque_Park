package parqueadero.app;

import java.time.LocalDateTime;
import java.util.List;

import parqueadero.caja.Caja;
import parqueadero.impresion.ImpresoraConsola;
import parqueadero.impresion.ImpresoraTiquetes;
import parqueadero.modelo.Bicicleta;
import parqueadero.modelo.Camioneta;
import parqueadero.modelo.Carro;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.ClienteEstandar;
import parqueadero.modelo.ClienteEstudiante;
import parqueadero.modelo.ClienteMensualidad;
import parqueadero.modelo.Moto;
import parqueadero.modelo.Vehiculo;
import parqueadero.notificacion.Notificador;
import parqueadero.notificacion.NotificadorCorreo;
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

public class Main {

    public static void main(String[] args) {
        Carro carroAna = new Carro("ABC123");
        Moto motoLuis = new Moto("XYZ98F");
        Bicicleta bicicletaLuis = new Bicicleta("B-07");
        Carro carroMarta = new Carro("DEF456");
        Carro carroJorge = new Carro("GHI789");
        Camioneta camionetaJorge = new Camioneta("JKL321");

        // Un representante de cada tipo soportado. El reporte solo usa su tipo y su etiqueta,
        // y muestra los tipos en el orden de esta lista: los tipos nuevos van al final.
        List<Vehiculo> catalogoTipos = List.of(carroAna, motoLuis, bicicletaLuis, camionetaJorge);

        Efectivo efectivo = new Efectivo();
        Tarjeta tarjeta = new Tarjeta();
        Nequi nequi = new Nequi();
        Daviplata daviplata = new Daviplata();
        // El orden de esta lista define el orden de las líneas del cierre de caja.
        CatalogoMedios catalogoMedios =
                new CatalogoMedios(List.of(efectivo, tarjeta, nequi, daviplata));

        // Punto de ensamblaje: las piezas se crean aquí y se entregan al servicio ya construidas.
        RepositorioRegistros repositorio = new RepositorioMemoria();
        Notificador notificador = new NotificadorCorreo();
        Promociones promociones = new Promociones(notificador);
        ImpresoraTiquetes impresora = new ImpresoraConsola();
        ReporteMensual reporte = new ReporteMensual();
        Caja caja = new Caja(catalogoMedios);

        ParqueaderoService servicio = new ParqueaderoService(catalogoTipos, catalogoMedios,
                repositorio, notificador, promociones, impresora, reporte, caja);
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

        taquillero.registrarEntrada(camionetaJorge, jorge, LocalDateTime.of(2026, 11, 27, 13, 0));
        taquillero.registrarSalida("JKL321", LocalDateTime.of(2026, 11, 27, 15, 30), daviplata);

        administrador.cerrarCaja();
        administrador.generarReporteMensual();
        administrador.enviarCorreoPromocional("Este fin de semana la primera hora es gratis.");
    }
}
