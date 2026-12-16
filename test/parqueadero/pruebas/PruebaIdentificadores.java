package parqueadero.pruebas;

import parqueadero.modelo.Bicicleta;
import parqueadero.modelo.Carro;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.ClienteEstandar;
import parqueadero.modelo.Vehiculo;
import parqueadero.pruebas.MontajePrueba.Montaje;

/**
 * Pruebas del identificador normalizado: quitar los espacios y pasar a mayúsculas hace que una
 * misma placa sea siempre la misma, al entrar, al salir y en el tiquete. Un identificador con
 * solo espacios queda vacío y se rechaza.
 */
public final class PruebaIdentificadores {

    private PruebaIdentificadores() {
    }

    public static void main(String[] args) {
        mayusculasYEspaciosNoCreanPlacasDistintas();
        System.out.println("OK: abc123 y ' ABC 123 ' son la misma placa: la segunda entrada "
                + "recibe el aviso");
        salidaEncuentraLaPlacaSinImportarLaEscritura();
        System.out.println("OK: la salida con abc123 encuentra ABC123, cobra 1 h y $4.000");
        bicicletaConCodigoDeFichaSeNormaliza();
        System.out.println("OK: el código de ficha b-07 se registra y se cobra como B-07");
        normalizarIdentificadorAceptaNull();
        System.out.println("OK: normalizar un identificador null devuelve null");
        espacioUnicodeSeQuitaComoEspacioComun();
        System.out.println("OK: U+00A0 y U+2003 cuentan como espacio: la segunda entrada recibe "
                + "el aviso de placa activa");
        identificadorSoloConEspacioUnicodeSeRechaza();
        System.out.println("OK: un identificador con solo espacios Unicode se rechaza "
                + "y no guarda nada");
        salidaSinIdentificadorLanza();
        System.out.println("OK: una salida con identificador null o en blanco lanza excepción "
                + "y no cierra ningún registro");
        salidaConEspacioUnicodeEncuentraLaPlaca();
        System.out.println("OK: U+2028 cuenta como espacio: la salida con ABC U+2028 123 "
                + "encuentra ABC123");
        normalizarIdentificadorQuitaControlesEInvisibles();
        System.out.println("OK: normalizar quita controles e invisibles, incluso fuera del BMP");
    }

    private static void mayusculasYEspaciosNoCreanPlacasDistintas() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("abc123"), ana, MontajePrueba.hora(8, 0)));

        String segunda = Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro(" ABC 123 "), ana, MontajePrueba.hora(8, 30)));

        Afirmar.contieneLinea(segunda, "El vehiculo ABC123 ya esta en el parqueadero",
                "Otra escritura de la misma placa debe recibir el aviso de placa activa");
        Afirmar.igual(1, montaje.repositorio().contarActivosPorTipo("CARRO"),
                "Otra escritura de la misma placa no debe ocupar otro cupo de carros");
    }

    private static void salidaEncuentraLaPlacaSinImportarLaEscritura() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(8, 0)));

        String salida = Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "abc123", MontajePrueba.hora(9, 0), montaje.efectivo()));

        Afirmar.contieneLinea(salida, "Vehiculo: CARRO ABC123",
                "La salida con otra escritura debe imprimir la placa normalizada");
        Afirmar.contieneLinea(salida, "Tiempo:   1 h",
                "La salida con otra escritura debe cobrar 1 h");
        Afirmar.contieneLinea(salida, "Valor:    $4.000",
                "La salida con otra escritura debe cobrar $4.000");
        Afirmar.igual(null, montaje.repositorio().buscarActivo("ABC123"),
                "Después de la salida, la placa ABC123 ya no debe estar activa");
    }

    private static void bicicletaConCodigoDeFichaSeNormaliza() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        String entrada = Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Bicicleta("b-07"), ana, MontajePrueba.hora(8, 0)));
        String salida = Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "B-07", MontajePrueba.hora(9, 0), montaje.efectivo()));

        Afirmar.contieneLinea(entrada, "Vehiculo: BICICLETA B-07",
                "El tiquete de entrada debe mostrar el código de ficha en mayúsculas");
        Afirmar.contieneLinea(salida, "Vehiculo: BICICLETA B-07",
                "El tiquete de salida debe mostrar el código de ficha en mayúsculas");
        Afirmar.contieneLinea(salida, "Valor:    $500",
                "Una bicicleta de 1 h debe cobrar $500");
        Afirmar.igual(null, montaje.repositorio().buscarActivo("B-07"),
                "Después de la salida, el código de ficha B-07 ya no debe estar activo");
    }

    private static void normalizarIdentificadorAceptaNull() {
        Afirmar.igual(null, Vehiculo.normalizarIdentificador(null),
                "Normalizar un identificador null debe devolver null");
    }

    private static void espacioUnicodeSeQuitaComoEspacioComun() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC\u00A0123"), ana, MontajePrueba.hora(8, 0)));

        String segunda = Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC\u2003123"), ana, MontajePrueba.hora(8, 30)));

        Afirmar.contieneLinea(segunda, "El vehiculo ABC123 ya esta en el parqueadero",
                "Un espacio Unicode debe quitarse como un espacio común al comparar la placa");
        Afirmar.igual(1, montaje.repositorio().contarActivosPorTipo("CARRO"),
                "Un espacio Unicode no debe ocupar otro cupo de carros");
    }

    private static void identificadorSoloConEspacioUnicodeSeRechaza() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);

        Afirmar.lanza(IllegalArgumentException.class,
                () -> montaje.taquillero().registrarEntrada(
                        new Carro("\u00A0\u2003"), ana, MontajePrueba.hora(8, 0)),
                "Un identificador con solo espacios Unicode debe rechazarse al entrar");
        Afirmar.igual(0, montaje.repositorio().listar().size(),
                "Un identificador con solo espacios Unicode no debe guardarse");
    }

    private static void salidaSinIdentificadorLanza() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(8, 0)));

        Afirmar.lanza(IllegalArgumentException.class,
                () -> montaje.taquillero().registrarSalida(
                        null, MontajePrueba.hora(9, 0), montaje.efectivo()),
                "Una salida con identificador null debe rechazarse");
        Afirmar.lanza(IllegalArgumentException.class,
                () -> montaje.taquillero().registrarSalida(
                        "   ", MontajePrueba.hora(9, 0), montaje.efectivo()),
                "Una salida con identificador en blanco debe rechazarse");
        Afirmar.verdadero(montaje.repositorio().buscarActivo("ABC123") != null,
                "Una salida rechazada no debe cerrar el registro activo");
    }

    private static void normalizarIdentificadorQuitaControlesEInvisibles() {
        String invisible = new String(Character.toChars(0xE0001));
        Afirmar.igual("ABC123", Vehiculo.normalizarIdentificador(
                "a\u200B b\u001F c\u00A0123" + invisible),
                "Los espacios, controles e invisibles deben quitarse antes de pasar a mayúsculas");
    }

    private static void salidaConEspacioUnicodeEncuentraLaPlaca() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(8, 0)));

        String salida = Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "ABC\u2028123", MontajePrueba.hora(9, 0), montaje.efectivo()));

        Afirmar.contieneLinea(salida, "Vehiculo: CARRO ABC123",
                "Un separador de línea (U+2028) debe quitarse al buscar la placa");
        Afirmar.igual(null, montaje.repositorio().buscarActivo("ABC123"),
                "La salida con U+2028 debe cerrar el registro de ABC123");
    }
}
