package parqueadero.pruebas;

import parqueadero.modelo.Carro;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.ClienteEstandar;
import parqueadero.modelo.Vehiculo;
import parqueadero.pruebas.MontajePrueba.Montaje;

/**
 * Pruebas del catálogo de tipos de vehículo: el cupo y la tarifa de una entrada salen del
 * representante del tipo en el catálogo, no del vehículo que llega.
 */
public final class PruebaCatalogo {

    private PruebaCatalogo() {
    }

    public static void main(String[] args) {
        cupoYTarifaSalenDelCatalogo();
        System.out.println("OK: cupo y tarifa salen del representante del tipo en el catálogo");
    }

    private static void cupoYTarifaSalenDelCatalogo() {
        Montaje montaje = MontajePrueba.crear();
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                carroRaro("ZZZ999"), ana, MontajePrueba.hora(8, 0)));
        Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                new Carro("ABC123"), ana, MontajePrueba.hora(8, 10)));

        String aviso = Afirmar.capturar(() -> montaje.taquillero().registrarEntrada(
                carroRaro("YYY888"), ana, MontajePrueba.hora(8, 20)));

        Afirmar.contieneLinea(aviso, "No hay cupo para CARRO (YYY888)",
                "El cupo debe salir del catálogo (2 carros), no del vehículo que llega (9)");
        Afirmar.igual(2, montaje.repositorio().contarActivosPorTipo("CARRO"),
                "Solo dos carros deben ocupar el cupo del catálogo");

        String salida = Afirmar.capturar(() -> montaje.taquillero().registrarSalida(
                "ZZZ999", MontajePrueba.hora(9, 0), montaje.efectivo()));

        Afirmar.contieneLinea(salida, "Valor:    $4.000",
                "La tarifa debe salir del catálogo ($4.000 por hora), no del vehículo ($9.999)");
    }

    /**
     * Vehículo de tipo CARRO con cupo y tarifa distintos a los del catálogo: el servicio debe
     * ignorar esos valores y usar los del representante.
     */
    private static Vehiculo carroRaro(String placa) {
        return new Vehiculo("CARRO") {
            @Override
            public String getIdentificador() {
                return placa;
            }

            @Override
            public double getTarifaPorHora() {
                return 9999;
            }

            @Override
            public int getCupoMaximo() {
                return 9;
            }

            @Override
            public String getEtiquetaReporte() {
                return "Raros";
            }
        };
    }
}
