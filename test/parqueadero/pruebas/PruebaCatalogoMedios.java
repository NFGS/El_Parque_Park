package parqueadero.pruebas;

import java.util.List;

import parqueadero.pago.CatalogoMedios;
import parqueadero.pago.Efectivo;
import parqueadero.pago.MedioPago;
import parqueadero.pago.Nequi;
import parqueadero.pago.ResultadoPago;
import parqueadero.pago.Tarjeta;

/**
 * Pruebas del catálogo de medios: rechaza la lista vacía y los códigos nulos, en blanco o
 * repetidos, y conserva el orden del cierre.
 */
public final class PruebaCatalogoMedios {

    private PruebaCatalogoMedios() {
    }

    public static void main(String[] args) {
        rechazaCatalogoVacio();
        System.out.println("OK: un catálogo de medios vacío se rechaza");
        rechazaCodigosRepetidos();
        System.out.println("OK: dos medios con el mismo código se rechazan en el catálogo");
        rechazaCodigoNulo();
        System.out.println("OK: un medio con código nulo se rechaza en el catálogo");
        rechazaCodigoEnBlanco();
        System.out.println("OK: un medio con código en blanco se rechaza en el catálogo");
        buscarDesconocidoDevuelveNull();
        System.out.println("OK: buscar un código que no está en el catálogo devuelve null");
        listarConservaElOrden();
        System.out.println("OK: el catálogo conserva el orden de sus medios");
    }

    private static void rechazaCatalogoVacio() {
        Afirmar.lanza(IllegalArgumentException.class,
                () -> new CatalogoMedios(List.of()),
                "Un catálogo de medios vacío debe rechazarse");
    }

    private static void rechazaCodigosRepetidos() {
        Afirmar.lanza(IllegalArgumentException.class,
                () -> new CatalogoMedios(List.of(new Nequi(), new Nequi())),
                "Dos medios con el mismo código no pueden estar en el catálogo");
    }

    private static void rechazaCodigoNulo() {
        Afirmar.lanza(NullPointerException.class,
                () -> new CatalogoMedios(List.of(medioConCodigo(null))),
                "Un medio con código nulo debe rechazarse");
    }

    private static void rechazaCodigoEnBlanco() {
        Afirmar.lanza(IllegalArgumentException.class,
                () -> new CatalogoMedios(List.of(medioConCodigo("   "))),
                "Un medio con código en blanco debe rechazarse");
    }

    private static void buscarDesconocidoDevuelveNull() {
        CatalogoMedios catalogo = new CatalogoMedios(List.of(new Efectivo(), new Tarjeta()));
        Afirmar.igual(null, catalogo.buscarPorCodigo("BITCOIN"),
                "Un código que no está en el catálogo debe devolver null");
    }

    private static void listarConservaElOrden() {
        CatalogoMedios catalogo = new CatalogoMedios(List.of(new Tarjeta(), new Efectivo()));
        List<MedioPago> medios = catalogo.listar();
        Afirmar.igual("TARJETA", medios.get(0).getCodigo(),
                "El primer medio debe ser el primero de la lista recibida");
        Afirmar.igual("EFECTIVO", medios.get(1).getCodigo(),
                "El segundo medio debe ser el segundo de la lista recibida");
    }

    private static MedioPago medioConCodigo(String codigo) {
        return new MedioPago() {
            @Override
            public String getCodigo() {
                return codigo;
            }

            @Override
            public String getEtiquetaCierre() {
                return "Prueba";
            }

            @Override
            public ResultadoPago cobrar(double valor) {
                return new ResultadoPago(valor, "");
            }
        };
    }
}
