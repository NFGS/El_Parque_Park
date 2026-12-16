package parqueadero.pruebas;

import java.time.LocalDateTime;

import parqueadero.modelo.Cliente;
import parqueadero.modelo.ClienteEstandar;
import parqueadero.modelo.Registro;

/**
 * Pruebas de Registro: nace activo con los datos de la entrada, se cierra una sola vez con
 * registrarSalida y rechaza datos nulos o inválidos.
 */
public final class PruebaRegistro {

    private PruebaRegistro() {
    }

    public static void main(String[] args) {
        registroNuevoEstaActivoYSinCobro();
        System.out.println("OK: un registro nuevo está activo y sin cobro");
        registrarSalidaCierraYCopiaLosDatos();
        System.out.println("OK: registrarSalida cierra el registro con hora, valor y medio");
        cerrarDosVecesLanzaExcepcion();
        System.out.println("OK: cerrar dos veces un registro lanza excepción");
        salidaConDatosInvalidosSeRechaza();
        System.out.println("OK: registrarSalida rechaza hora nula, medio nulo o valor inválido");
        constructorConDatosNulosSeRechaza();
        System.out.println("OK: el constructor rechaza identificador, tipo, cliente o hora nulos");
        constructorRechazaBlancosYTarifaInvalida();
        System.out.println("OK: el constructor rechaza blancos y tarifa inválida");
        salidaAnteriorALaEntradaSeRechaza();
        System.out.println("OK: registrarSalida rechaza una salida anterior a la entrada");
    }

    private static Registro nuevo() {
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        return new Registro("ABC123", "CARRO", ana, MontajePrueba.hora(8, 0), 4000);
    }

    private static void registroNuevoEstaActivoYSinCobro() {
        Registro registro = nuevo();
        Afirmar.verdadero(registro.estaActivo(), "El registro debe nacer activo");
        Afirmar.igual(0.0, registro.getValor(), "Sin salida, el valor debe ser 0");
        Afirmar.igual(null, registro.getHoraSalida(), "Sin salida no debe haber hora de salida");
        Afirmar.igual(null, registro.getMedioPago(), "Sin salida, el medio de pago debe ser null");
    }

    private static void registrarSalidaCierraYCopiaLosDatos() {
        Registro registro = nuevo();
        registro.registrarSalida(MontajePrueba.hora(10, 0), 8000, "EFECTIVO");
        Afirmar.verdadero(!registro.estaActivo(), "El registro debe quedar cerrado");
        Afirmar.igual(MontajePrueba.hora(10, 0), registro.getHoraSalida(),
                "La hora de salida debe quedar guardada");
        Afirmar.igual(8000.0, registro.getValor(), "El valor cobrado debe quedar guardado");
        Afirmar.igual("EFECTIVO", registro.getMedioPago(), "El medio de pago debe quedar guardado");
        Afirmar.igual(MontajePrueba.hora(8, 0), registro.getHoraEntrada(),
                "La hora de entrada no debe cambiar");
        Afirmar.igual(4000.0, registro.getTarifaPorHora(), "La tarifa pactada no debe cambiar");
    }

    private static void cerrarDosVecesLanzaExcepcion() {
        Registro registro = nuevo();
        registro.registrarSalida(MontajePrueba.hora(10, 0), 8000, "EFECTIVO");
        Afirmar.lanza(IllegalStateException.class,
                () -> registro.registrarSalida(MontajePrueba.hora(11, 0), 9000, "TARJETA"),
                "Un registro ya cerrado no se puede cerrar otra vez");
        Afirmar.igual(8000.0, registro.getValor(), "El segundo cierre no debe cambiar el valor");
        Afirmar.igual("EFECTIVO", registro.getMedioPago(),
                "El segundo cierre no debe cambiar el medio de pago");
    }

    private static void salidaConDatosInvalidosSeRechaza() {
        Registro registro = nuevo();
        Afirmar.lanza(NullPointerException.class,
                () -> registro.registrarSalida(null, 100, "EFECTIVO"),
                "La hora de salida nula debe rechazarse");
        Afirmar.lanza(NullPointerException.class,
                () -> registro.registrarSalida(MontajePrueba.hora(9, 0), 100, null),
                "El medio de pago nulo debe rechazarse");
        Afirmar.lanza(IllegalArgumentException.class,
                () -> registro.registrarSalida(MontajePrueba.hora(9, 0), -1, "EFECTIVO"),
                "Un valor negativo debe rechazarse");
        Afirmar.lanza(IllegalArgumentException.class,
                () -> registro.registrarSalida(MontajePrueba.hora(9, 0), Double.NaN, "EFECTIVO"),
                "Un valor no finito debe rechazarse");
        Afirmar.verdadero(registro.estaActivo(), "Tras datos inválidos el registro sigue activo");
        Afirmar.igual(null, registro.getHoraSalida(),
                "Tras datos inválidos no debe quedar hora de salida");
    }

    private static void constructorRechazaBlancosYTarifaInvalida() {
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        LocalDateTime hora = MontajePrueba.hora(8, 0);
        Afirmar.lanza(IllegalArgumentException.class,
                () -> new Registro("   ", "CARRO", ana, hora, 4000),
                "El identificador en blanco debe rechazarse");
        Afirmar.lanza(IllegalArgumentException.class,
                () -> new Registro("ABC123", "  ", ana, hora, 4000),
                "El tipo en blanco debe rechazarse");
        Afirmar.lanza(IllegalArgumentException.class,
                () -> new Registro("ABC123", "CARRO", ana, hora, -1),
                "La tarifa negativa debe rechazarse");
        Afirmar.lanza(IllegalArgumentException.class,
                () -> new Registro("ABC123", "CARRO", ana, hora, Double.NaN),
                "La tarifa no finita debe rechazarse");
    }

    private static void salidaAnteriorALaEntradaSeRechaza() {
        Registro registro = nuevo();
        Afirmar.lanza(IllegalArgumentException.class,
                () -> registro.registrarSalida(MontajePrueba.hora(7, 59), 100, "EFECTIVO"),
                "La salida anterior a la entrada debe rechazarse");
        Afirmar.verdadero(registro.estaActivo(),
                "Tras una salida rechazada el registro debe seguir activo");
    }

    private static void constructorConDatosNulosSeRechaza() {
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        LocalDateTime hora = MontajePrueba.hora(8, 0);
        Afirmar.lanza(NullPointerException.class,
                () -> new Registro(null, "CARRO", ana, hora, 4000),
                "El identificador nulo debe rechazarse");
        Afirmar.lanza(NullPointerException.class,
                () -> new Registro("ABC123", null, ana, hora, 4000),
                "El tipo nulo debe rechazarse");
        Afirmar.lanza(NullPointerException.class,
                () -> new Registro("ABC123", "CARRO", null, hora, 4000),
                "El cliente nulo debe rechazarse");
        Afirmar.lanza(NullPointerException.class,
                () -> new Registro("ABC123", "CARRO", ana, null, 4000),
                "La hora de entrada nula debe rechazarse");
    }
}
