package parqueadero.pruebas;

/**
 * Pruebas de las aserciones: cada una debe fallar cuando su condición no se cumple. Si una no
 * fallara, las pruebas que dependen de ella podrían pasar en falso.
 */
public final class PruebaAfirmar {

    private PruebaAfirmar() {
    }

    public static void main(String[] args) {
        igualNoFallaSiLosValoresSonIguales();
        System.out.println("OK: igual no falla cuando el valor obtenido es el esperado");
        igualFallaSiLosValoresDifieren();
        System.out.println("OK: igual falla cuando el valor obtenido no es el esperado");
        verdaderoFallaSiLaCondicionEsFalsa();
        System.out.println("OK: verdadero falla cuando la condición es falsa");
        contieneFallaSiElFragmentoNoAparece();
        System.out.println("OK: contiene falla cuando el fragmento no aparece en el texto");
        noContieneFallaSiElFragmentoAparece();
        System.out.println("OK: noContiene falla cuando el fragmento aparece en el texto");
        contieneLineaNoAceptaUnMontoMayor();
        System.out.println("OK: contieneLinea no acepta un monto que solo empieza igual");
        noContieneLineaFallaSiLaLineaAparece();
        System.out.println("OK: noContieneLinea falla cuando la línea aparece en el texto");
        lanzaFallaSiNoSeLanzaLaExcepcion();
        System.out.println("OK: lanza falla cuando la acción no lanza la excepción esperada");
        lanzaFallaSiLanzaOtraExcepcion();
        System.out.println("OK: lanza falla cuando lanza otra excepción");
        lanzaAceptaSubtipos();
        System.out.println("OK: lanza acepta la excepción indicada y sus subtipos");
    }

    private static void igualNoFallaSiLosValoresSonIguales() {
        Afirmar.igual("esperado", "esperado", "caso");
    }

    private static void igualFallaSiLosValoresDifieren() {
        try {
            Afirmar.igual("esperado", "obtenido", "caso");
        } catch (AssertionError fallo) {
            return;
        }
        throw new AssertionError("Afirmar.igual debió fallar y no falló");
    }

    private static void verdaderoFallaSiLaCondicionEsFalsa() {
        try {
            Afirmar.verdadero(false, "caso");
        } catch (AssertionError fallo) {
            return;
        }
        throw new AssertionError("Afirmar.verdadero debió fallar y no falló");
    }

    private static void contieneFallaSiElFragmentoNoAparece() {
        try {
            Afirmar.contiene("salida del tiquete", "Total", "caso");
        } catch (AssertionError fallo) {
            return;
        }
        throw new AssertionError("Afirmar.contiene debió fallar y no falló");
    }

    private static void noContieneFallaSiElFragmentoAparece() {
        try {
            Afirmar.noContiene("salida del tiquete", "tiquete", "caso");
        } catch (AssertionError fallo) {
            return;
        }
        throw new AssertionError("Afirmar.noContiene debió fallar y no falló");
    }

    private static void contieneLineaNoAceptaUnMontoMayor() {
        try {
            Afirmar.contieneLinea("Ingresos:   $8.000.000", "Ingresos:   $8.000", "caso");
        } catch (AssertionError fallo) {
            return;
        }
        throw new AssertionError("Afirmar.contieneLinea debió fallar y no falló");
    }

    private static void noContieneLineaFallaSiLaLineaAparece() {
        try {
            Afirmar.noContieneLinea("Total:    $0\nOtra linea", "Total:    $0", "caso");
        } catch (AssertionError fallo) {
            return;
        }
        throw new AssertionError("Afirmar.noContieneLinea debió fallar y no falló");
    }

    private static void lanzaFallaSiNoSeLanzaLaExcepcion() {
        try {
            Afirmar.lanza(IllegalArgumentException.class, () -> { }, "caso");
        } catch (AssertionError fallo) {
            return;
        }
        throw new AssertionError("Afirmar.lanza debió fallar y no falló");
    }

    private static void lanzaFallaSiLanzaOtraExcepcion() {
        try {
            Afirmar.lanza(IllegalArgumentException.class, () -> {
                throw new NullPointerException();
            }, "caso");
        } catch (AssertionError fallo) {
            return;
        }
        throw new AssertionError("Afirmar.lanza debió fallar con otra excepción y no falló");
    }

    private static void lanzaAceptaSubtipos() {
        Afirmar.lanza(IllegalArgumentException.class, () -> {
            throw new IllegalArgumentException();
        }, "caso");
        Afirmar.lanza(RuntimeException.class, () -> {
            throw new IllegalArgumentException();
        }, "caso");
    }
}
