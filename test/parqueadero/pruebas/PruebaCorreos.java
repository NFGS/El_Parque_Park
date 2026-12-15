package parqueadero.pruebas;

import java.util.List;

import parqueadero.modelo.ClienteEstandar;

/**
 * Pruebas del correo del cliente: se recorta en los bordes, se comprueba su formato y su
 * longitud, y un valor que solo tiene caracteres ignorables equivale a no tener correo.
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
        formatoValidoConGuionEnDominio();
        System.out.println("OK: un correo con guiones en el dominio se acepta");
        bordesInvisiblesSeRecortan();
        System.out.println("OK: los caracteres invisibles al inicio y al final se recortan");
        espacioNoSeparableAlFinalSeRecorta();
        System.out.println("OK: un espacio no separable al final se recorta");
        bordesSoloIgnorablesEquivaleASinCorreo();
        System.out.println("OK: un correo con solo caracteres ignorables no tiene correo");
        correoVacioOEnBlancoSigueSinCorreo();
        System.out.println("OK: un correo vacío o en blanco sigue sin correo");
        correoLargoSeRechaza();
        System.out.println("OK: un correo de más de 254 caracteres se rechaza");
    }

    private static void correoSeRecortaAlInicioYAlFinal() {
        Afirmar.igual("ana@correo.com",
                new ClienteEstandar("Ana Gomez", "  ana@correo.com  ").getCorreo(),
                "El correo debe guardarse sin espacios al inicio y al final");
    }

    private static void formatoInvalidoSeRechazaAlCrearElCliente() {
        for (String valor : List.of("ana@", "ana@correo", "ana correo@x.com", "@correo.com",
                "ana@correo.c", "ana..gomez@correo.com", ".ana@correo.com", "ana.@correo.com",
                "ana@correo..com", "ana@.correo.com", "ana@-correo.com", "ana@correo-.com")) {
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

    private static void formatoValidoConGuionEnDominio() {
        Afirmar.igual("ana-b@sub.correo-x.com",
                new ClienteEstandar("Ana Gomez", "ana-b@sub.correo-x.com").getCorreo(),
                "Un guion entre letras del dominio es parte de un correo válido");
    }

    private static void bordesInvisiblesSeRecortan() {
        Afirmar.igual("ana@correo.com",
                new ClienteEstandar("Ana Gomez", "\u200Bana@correo.com\uFEFF").getCorreo(),
                "Un carácter invisible al inicio o al final no debe impedir el correo");
        Afirmar.igual("ana@correo.com",
                new ClienteEstandar("Ana Gomez", "\u0007ana@correo.com").getCorreo(),
                "Un carácter de control al inicio debe recortarse como un espacio");
    }

    private static void espacioNoSeparableAlFinalSeRecorta() {
        Afirmar.igual("ana@correo.com",
                new ClienteEstandar("Ana Gomez", "ana@correo.com\u00A0").getCorreo(),
                "Un espacio no separable al final también se recorta");
    }

    private static void bordesSoloIgnorablesEquivaleASinCorreo() {
        for (String valor : List.of("\u200B", "\u00A0", "   ")) {
            Afirmar.igual(null, new ClienteEstandar("Ana Gomez", valor).getCorreo(),
                    "Un correo con solo caracteres ignorables no tiene correo: <" + valor + ">");
        }
    }

    private static void correoVacioOEnBlancoSigueSinCorreo() {
        Afirmar.igual(null, new ClienteEstandar("Ana Gomez", "").getCorreo(),
                "Un correo vacío debe tratarse como ausencia de correo");
        Afirmar.igual(null, new ClienteEstandar("Ana Gomez", "   ").getCorreo(),
                "Un correo en blanco debe tratarse como ausencia de correo");
    }

    private static void correoLargoSeRechaza() {
        String largo = "a".repeat(245) + "@correo.com";
        Afirmar.lanza(IllegalArgumentException.class,
                () -> new ClienteEstandar("Ana Gomez", largo),
                "Un correo de 256 caracteres supera el límite y debe rechazarse");
    }
}
