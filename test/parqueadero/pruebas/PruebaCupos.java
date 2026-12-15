package parqueadero.pruebas;

import parqueadero.modelo.Bicicleta;
import parqueadero.modelo.Camioneta;
import parqueadero.modelo.Carro;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.ClienteEstandar;
import parqueadero.modelo.Moto;
import parqueadero.modelo.Registro;
import parqueadero.pruebas.MontajePrueba.Montaje;

/**
 * Pruebas de cupos por tipo de vehículo: dos carros, tres motos, cinco bicicletas y una
 * camioneta como máximo a la vez.
 */
public final class PruebaCupos {

    private PruebaCupos() {
    }

    public static void main(String[] args) {
        tercerCarroSinCupoNoQuedaRegistrado();
        System.out.println("OK: el tercer carro sin cupo recibe el aviso y no queda registrado");
        motoRechazadaConTresActivas();
        System.out.println("OK: la cuarta moto sin cupo recibe el aviso y no queda registrada");
        bicicletaRechazadaConCincoActivas();
        System.out.println(
                "OK: la sexta bicicleta sin cupo recibe el aviso y no queda registrada");
        camionetaEntraCuandoSaleLaAnterior();
        System.out.println(
                "OK: la camioneta sin cupo recibe el aviso y entra tras la salida anterior");
    }

    private static void tercerCarroSinCupoNoQuedaRegistrado() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", "ana@correo.com");
        Cliente luis = new ClienteEstandar("Luis Rios", null);
        Cliente jorge = new ClienteEstandar("Jorge Perez", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(8, 0)));
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("DEF456"), luis, MontajePrueba.hora(9, 0)));

        String aviso = Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("GHI789"), jorge, MontajePrueba.hora(9, 10)));

        Afirmar.contieneLinea(aviso, "No hay cupo para CARRO (GHI789)",
                "El tercer carro debe recibir el aviso de falta de cupo");
        Afirmar.igual(2, montaje.repositorio().contarActivosPorTipo("CARRO"),
                "Solo los dos primeros carros deben quedar activos");
        Afirmar.igual(null, montaje.repositorio().buscarActivo("GHI789"),
                "El tercer carro no debe quedar registrado");
        Afirmar.igual(2, montaje.repositorio().listar().size(),
                "El tercer carro rechazado no debe guardarse, ni siquiera inactivo");
    }

    private static void motoRechazadaConTresActivas() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", "ana@correo.com");
        Cliente luis = new ClienteEstandar("Luis Rios", null);
        Cliente marta = new ClienteEstandar("Marta Lopez", "marta@correo.com");
        Cliente jorge = new ClienteEstandar("Jorge Perez", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Moto("MOT001"), ana, MontajePrueba.hora(8, 0)));
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Moto("MOT002"), luis, MontajePrueba.hora(8, 10)));
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Moto("MOT003"), marta, MontajePrueba.hora(8, 20)));

        String aviso = Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Moto("MOT004"), jorge, MontajePrueba.hora(8, 30)));

        Afirmar.contieneLinea(aviso, "No hay cupo para MOTO (MOT004)",
                "La cuarta moto debe recibir el aviso de falta de cupo");
        Afirmar.igual(null, montaje.repositorio().buscarActivo("MOT004"),
                "La moto rechazada no debe quedar registrada");
        Afirmar.igual(3, montaje.repositorio().contarActivosPorTipo("MOTO"),
                "Solo las tres primeras motos deben quedar activas");
        Afirmar.igual(3, montaje.repositorio().listar().size(),
                "La cuarta moto rechazada no debe guardarse, ni siquiera inactiva");
    }

    private static void bicicletaRechazadaConCincoActivas() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Bicicleta("B-01"), ana, MontajePrueba.hora(8, 0)));
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Bicicleta("B-02"), ana, MontajePrueba.hora(8, 5)));
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Bicicleta("B-03"), ana, MontajePrueba.hora(8, 10)));
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Bicicleta("B-04"), ana, MontajePrueba.hora(8, 15)));
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Bicicleta("B-05"), ana, MontajePrueba.hora(8, 20)));

        String aviso = Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Bicicleta("B-06"), ana, MontajePrueba.hora(8, 25)));

        Afirmar.contieneLinea(aviso, "No hay cupo para BICICLETA (B-06)",
                "La sexta bicicleta debe recibir el aviso de falta de cupo");
        Afirmar.igual(null, montaje.repositorio().buscarActivo("B-06"),
                "La bicicleta rechazada no debe quedar registrada");
        Afirmar.igual(5, montaje.repositorio().contarActivosPorTipo("BICICLETA"),
                "Solo las cinco primeras bicicletas deben quedar activas");
        Afirmar.igual(5, montaje.repositorio().listar().size(),
                "La sexta bicicleta rechazada no debe guardarse, ni siquiera inactiva");
    }

    private static void camionetaEntraCuandoSaleLaAnterior() {
        Montaje montaje = MontajePrueba.crear();
        Cliente jorge = new ClienteEstandar("Jorge Perez", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Camioneta("JKL321"), jorge, MontajePrueba.hora(13, 0)));

        String aviso = Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Camioneta("MNO654"), jorge, MontajePrueba.hora(13, 10)));

        Afirmar.contieneLinea(aviso, "No hay cupo para CAMIONETA (MNO654)",
                "La segunda camioneta debe recibir el aviso de falta de cupo");
        Afirmar.igual(null, montaje.repositorio().buscarActivo("MNO654"),
                "La camioneta rechazada no debe quedar registrada");
        Afirmar.igual(1, montaje.repositorio().listar().size(),
                "La segunda camioneta rechazada no debe guardarse, ni siquiera inactiva");
        Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "JKL321", MontajePrueba.hora(15, 30), montaje.efectivo()));
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Camioneta("MNO654"), jorge, MontajePrueba.hora(15, 40)));

        Registro activa = montaje.repositorio().buscarActivo("MNO654");
        Afirmar.verdadero(activa != null,
                "MNO654 debe quedar activa después de la salida de JKL321");
        Afirmar.igual(MontajePrueba.hora(15, 40), activa.getHoraEntrada(),
                "La camioneta activa debe ser la que entró a las 15:40");
        Afirmar.igual(1, montaje.repositorio().contarActivosPorTipo("CAMIONETA"),
                "Solo una camioneta debe ocupar el cupo");
    }
}
