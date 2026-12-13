package parqueadero.pruebas;

import java.util.List;

import parqueadero.modelo.ClienteEstandar;

/**
 * Pruebas del correo del cliente: se recorta de espacios al inicio y al final, y un formato
 * inválido se rechaza al crear el cliente.
 */
public final class PruebaCorreos {

    private PruebaCorreos() {
    }

    public static void main(String[] args) {
        correoSeRecortaAlInicioYAlFinal();
        System.out.println("OK: el correo se guarda sin los espacios al inicio y al final");
        formatoInvalidoSeRechazaAlCrearElCliente();
        System.out.println("OK: un correo con formato inválido se rechaza al crear el cliente");
        formatoValidoConSignosSeAcepta();
        System.out.println("OK: un correo con signos y subdominio se guarda tal cual");
        espacioNoSeparableSolaEquivaleASinCorreo();
        System.out.println("OK: un espacio no separable solo es vacío y al final se recorta");
        correoVacioOEnBlancoSigueSinCorreo();
        System.out.println("OK: un correo vacío o en blanco sigue sin correo");
    }

    private static void correoSeRecortaAlInicioYAlFinal() {
        Afirmar.igual("ana@correo.com",
                new ClienteEstandar("Ana Gomez", "  ana@correo.com  ").getCorreo(),
                "El correo debe guardarse sin espacios al inicio y al final");
    }

    private static void formatoInvalidoSeRechazaAlCrearElCliente() {
        for (String valor : List.of("ana@", "ana@correo", "ana correo@x.com", "@correo.com",
                "ana@correo.c")) {
            Afirmar.lanza(IllegalArgumentException.class,
                    () -> new ClienteEstandar("Ana Gomez", valor),
                    "Un correo con formato inválido debe rechazarse al crear el cliente: <"
                            + valor + ">");
        }
    }

    private static void formatoValidoConSignosSeAcepta() {
        Afirmar.igual("ana.gomez+x_1@mail.empresa.co",
                new ClienteEstandar("Ana Gomez", "ana.gomez+x_1@mail.empresa.co").getCorreo(),
                "Un correo con puntos, signos y subdominios debe guardarse tal cual");
    }

    private static void espacioNoSeparableSolaEquivaleASinCorreo() {
        Afirmar.igual(null, new ClienteEstandar("Ana Gomez", "\u00A0").getCorreo(),
                "Un correo con solo un espacio no separable no tiene correo");
        Afirmar.igual("ana@correo.com", new ClienteEstandar("Ana Gomez", "ana@correo.com\u00A0")
                .getCorreo(), "Un espacio no separable al final también se recorta");
    }

    private static void correoVacioOEnBlancoSigueSinCorreo() {
        Afirmar.igual(null, new ClienteEstandar("Ana Gomez", "").getCorreo(),
                "Un correo vacío debe tratarse como ausencia de correo");
        Afirmar.igual(null, new ClienteEstandar("Ana Gomez", "   ").getCorreo(),
                "Un correo en blanco debe tratarse como ausencia de correo");
    }
}
