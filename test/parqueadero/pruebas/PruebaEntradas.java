package parqueadero.pruebas;

import parqueadero.modelo.Camioneta;
import parqueadero.modelo.Carro;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.ClienteEstandar;
import parqueadero.pruebas.MontajePrueba.Montaje;

/**
 * Pruebas de la entrada de un vehículo cuya placa ya está activa: la segunda entrada se rechaza,
 * aunque sea de otro tipo, y una placa que ya salió puede volver a entrar.
 */
public final class PruebaEntradas {

    private PruebaEntradas() {
    }

    public static void main(String[] args) {
        segundaEntradaDeLaMismaPlacaSeRechaza();
        System.out.println("OK: la segunda entrada de ABC123 recibe el aviso y no ocupa otro cupo");
        placaActivaNoEntraConOtroTipo();
        System.out.println("OK: una camioneta con la placa de un carro activo no entra");
        placaActivaSeRechazaAunqueElCupoEsteLleno();
        System.out.println("OK: con cupo lleno, una placa activa recibe el aviso de placa");
        placaQueYaSalioPuedeVolverAEntrar();
        System.out.println("OK: ABC123 puede volver a entrar después de salir");
    }

    private static void segundaEntradaDeLaMismaPlacaSeRechaza() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(8, 0)));

        String segunda = Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(8, 30)));

        Afirmar.contieneLinea(segunda, "El vehiculo ABC123 ya esta en el parqueadero",
                "La segunda entrada de una placa activa debe recibir el aviso");
        Afirmar.noContiene(segunda, "TIQUETE DE ENTRADA",
                "La entrada rechazada no debe imprimir tiquete de entrada");
        Afirmar.igual(1, montaje.repositorio().contarActivosPorTipo("CARRO"),
                "La segunda entrada rechazada no debe ocupar otro cupo");
        Afirmar.igual(1, montaje.repositorio().listar().size(),
                "La segunda entrada rechazada no debe guardarse");
    }

    private static void placaActivaNoEntraConOtroTipo() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(8, 0)));

        String aviso = Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Camioneta("ABC123"), ana, MontajePrueba.hora(13, 0)));

        Afirmar.contieneLinea(aviso, "El vehiculo ABC123 ya esta en el parqueadero",
                "Una camioneta con la placa de un carro activo debe recibir el aviso");
        Afirmar.igual(0, montaje.repositorio().contarActivosPorTipo("CAMIONETA"),
                "La camioneta rechazada no debe ocupar el cupo de camionetas");
        Afirmar.igual(1, montaje.repositorio().listar().size(),
                "La camioneta rechazada no debe guardarse");
    }

    private static void placaActivaSeRechazaAunqueElCupoEsteLleno() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(8, 0)));
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("DEF456"), ana, MontajePrueba.hora(8, 10)));

        String aviso = Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(9, 0)));

        Afirmar.contieneLinea(aviso, "El vehiculo ABC123 ya esta en el parqueadero",
                "Con el cupo de carros lleno, una placa activa debe recibir el aviso de placa");
        Afirmar.noContieneLinea(aviso, "No hay cupo para CARRO (ABC123)",
                "Con una placa activa, el aviso no debe ser el de cupo");
    }

    private static void placaQueYaSalioPuedeVolverAEntrar() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(8, 0)));
        Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "ABC123", MontajePrueba.hora(9, 0), montaje.efectivo()));

        String entrada = Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(10, 0)));

        Afirmar.noContieneLinea(entrada, "El vehiculo ABC123 ya esta en el parqueadero",
                "Una placa que ya salió no debe recibir el aviso de placa activa");
        Afirmar.verdadero(montaje.repositorio().buscarActivo("ABC123") != null,
                "La placa que ya salió debe quedar activa tras su nueva entrada");
    }
}
