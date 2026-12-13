package parqueadero.pruebas;

import parqueadero.modelo.Carro;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.ClienteEstandar;
import parqueadero.modelo.Vehiculo;
import parqueadero.pruebas.MontajePrueba.Montaje;

/**
 * Pruebas de la validación de la entrada. Un vehículo, un cliente o una hora nulos, y un
 * identificador nulo o en blanco, hacen que la entrada se rechace con una excepción y no se guarde
 * nada. Una entrada válida sigue entrando, como caso de control.
 */
public final class PruebaValidacionEntrada {

    private PruebaValidacionEntrada() {
    }

    public static void main(String[] args) {
        identificadorEnBlancoSeRechaza();
        System.out.println("OK: identificador nulo o en blanco (solo espacios) "
                + "se rechaza y no guarda nada");
        identificadorVacioSeRechaza();
        System.out.println("OK: identificador nulo o en blanco (cadena sin caracteres) "
                + "se rechaza y no guarda nada");
        identificadorNuloSeRechaza();
        System.out.println("OK: identificador nulo o en blanco (placa nula) "
                + "se rechaza y no guarda nada");
        identificadorEnBlancoSeRechazaAntesDelCupo();
        System.out.println("OK: un identificador en blanco se rechaza antes de comprobar el cupo");
        identificadorEnBlancoSeRechazaAntesDelTipo();
        System.out.println("OK: un identificador en blanco se rechaza antes de comprobar el tipo");
        vehiculoNuloSeRechaza();
        System.out.println("OK: un vehículo nulo se rechaza y no guarda nada");
        clienteNuloSeRechaza();
        System.out.println("OK: un cliente nulo se rechaza y no guarda nada");
        horaNulaSeRechaza();
        System.out.println("OK: una hora nula se rechaza y no guarda nada");
        entradaValidaSigueFuncionando();
        System.out.println("OK: una entrada válida sigue entrando y queda activa");
    }

    private static void identificadorEnBlancoSeRechaza() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);

        Afirmar.lanza(IllegalArgumentException.class, () -> montaje.taquillero().registrarEntrada(
                new Carro("   "), ana, MontajePrueba.hora(8, 0)),
                "Un identificador nulo o en blanco debe rechazarse (placa con solo espacios)");
        Afirmar.igual(0, montaje.repositorio().listar().size(),
                "El identificador nulo o en blanco no debe guardarse (placa con solo espacios)");
    }

    private static void identificadorVacioSeRechaza() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);

        Afirmar.lanza(IllegalArgumentException.class, () -> montaje.taquillero().registrarEntrada(
                new Carro(""), ana, MontajePrueba.hora(8, 0)),
                "Un identificador nulo o en blanco debe rechazarse (cadena sin caracteres)");
        Afirmar.igual(0, montaje.repositorio().listar().size(),
                "El identificador nulo o en blanco no debe guardarse (cadena sin caracteres)");
    }

    private static void identificadorNuloSeRechaza() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);

        Afirmar.lanza(IllegalArgumentException.class, () -> montaje.taquillero().registrarEntrada(
                new Carro(null), ana, MontajePrueba.hora(8, 0)),
                "Un identificador nulo o en blanco debe rechazarse (placa nula)");
        Afirmar.igual(0, montaje.repositorio().listar().size(),
                "El identificador nulo o en blanco no debe guardarse (placa nula)");
    }

    private static void identificadorEnBlancoSeRechazaAntesDelCupo() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(8, 0)));
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("DEF456"), ana, MontajePrueba.hora(8, 30)));

        String salida = Afirmar.capturar(() -> Afirmar.lanza(IllegalArgumentException.class,
                () -> montaje.taquillero().registrarEntrada(
                        new Carro("   "), ana, MontajePrueba.hora(9, 0)),
                "Un identificador en blanco debe rechazarse aunque el cupo esté lleno"));

        Afirmar.noContiene(salida, "No hay cupo",
                "Un identificador en blanco debe rechazarse antes de comprobar el cupo");
        Afirmar.igual(2, montaje.repositorio().listar().size(),
                "Un identificador en blanco no debe guardarse con el cupo de carros lleno");
    }

    private static void identificadorEnBlancoSeRechazaAntesDelTipo() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        Vehiculo barco = new Vehiculo("BARCO") {
            @Override
            public String getIdentificador() {
                return "   ";
            }

            @Override
            public double getTarifaPorHora() {
                return 1000;
            }

            @Override
            public int getCupoMaximo() {
                return 1;
            }

            @Override
            public String getEtiquetaReporte() {
                return "Barcos";
            }
        };

        String salida = Afirmar.capturar(() -> Afirmar.lanza(IllegalArgumentException.class,
                () -> montaje.taquillero().registrarEntrada(barco, ana, MontajePrueba.hora(8, 0)),
                "Un identificador en blanco debe rechazarse aunque el tipo no exista"));

        Afirmar.noContiene(salida, "Tipo de vehiculo no soportado",
                "Un identificador en blanco debe rechazarse antes de comprobar el tipo");
    }

    private static void vehiculoNuloSeRechaza() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);

        RuntimeException error = Afirmar.lanza(NullPointerException.class,
                () -> montaje.taquillero().registrarEntrada(null, ana, MontajePrueba.hora(8, 0)),
                "Un vehículo nulo debe rechazarse");
        Afirmar.igual("El vehiculo es obligatorio", error.getMessage(),
                "Un vehículo nulo debe rechazarse con el mensaje de la validación");
        Afirmar.igual(0, montaje.repositorio().listar().size(),
                "El vehículo nulo no debe guardarse");
    }

    private static void clienteNuloSeRechaza() {
        Montaje montaje = MontajePrueba.crear();

        Afirmar.lanza(NullPointerException.class, () -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), null, MontajePrueba.hora(8, 0)),
                "Un cliente nulo debe rechazarse");
        Afirmar.igual(0, montaje.repositorio().listar().size(),
                "El cliente nulo no debe guardarse");
    }

    private static void horaNulaSeRechaza() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);

        Afirmar.lanza(NullPointerException.class, () -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, null),
                "Una hora nula debe rechazarse");
        Afirmar.igual(0, montaje.repositorio().listar().size(),
                "La hora nula no debe guardarse");
    }

    private static void entradaValidaSigueFuncionando() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);

        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(8, 0)));

        Afirmar.verdadero(montaje.repositorio().buscarActivo("ABC123") != null,
                "Una entrada válida debe quedar activa");
    }
}
