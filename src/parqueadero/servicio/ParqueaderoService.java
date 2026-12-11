package parqueadero.servicio;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import parqueadero.caja.Caja;
import parqueadero.impresion.ImpresoraConsola;
import parqueadero.impresion.ImpresoraTiquetes;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.Registro;
import parqueadero.modelo.Vehiculo;
import parqueadero.notificacion.NotificadorCorreo;
import parqueadero.promocion.Promociones;
import parqueadero.reporte.ReporteMensual;
import parqueadero.repositorio.RepositorioMemoria;
import parqueadero.tiempo.CalculadoraPermanencia;

public class ParqueaderoService {

    private RepositorioMemoria repositorio = new RepositorioMemoria();
    private NotificadorCorreo notificador = new NotificadorCorreo();
    private Promociones promociones = new Promociones(notificador);
    private ImpresoraTiquetes impresora = new ImpresoraConsola();
    private Caja caja = new Caja();
    private ReporteMensual reporte = new ReporteMensual();

    private int consecutivoNequi = 1000;

    private final List<Vehiculo> tipos;

    /**
     * Crea el servicio con el catálogo de tipos de vehículo soportados.
     *
     * @param tipos tipos de vehículo del parqueadero
     */
    public ParqueaderoService(List<Vehiculo> tipos) {
        this.tipos = List.copyOf(tipos);
        Set<String> tiposVistos = new HashSet<>();
        for (Vehiculo tipo : this.tipos) {
            if (!tiposVistos.add(tipo.getTipo())) {
                throw new IllegalArgumentException("Tipo duplicado en el catalogo: " + tipo.getTipo());
            }
        }
    }

    public void registrarEntrada(Vehiculo vehiculo, Cliente cliente, LocalDateTime hora) {
        String identificador = vehiculo.getIdentificador();

        if (!esTipoSoportado(vehiculo.getTipo())) {
            System.out.println("Tipo de vehiculo no soportado: " + vehiculo.getTipo());
            return;
        }

        int cupos = vehiculo.getCupoMaximo();

        if (repositorio.contarActivosPorTipo(vehiculo.getTipo()) >= cupos) {
            System.out.println("No hay cupo para " + vehiculo.getTipo() + " (" + identificador + ")");
            System.out.println();
            return;
        }

        Registro registro = new Registro();
        registro.identificador = identificador;
        registro.tipo = vehiculo.getTipo();
        registro.cliente = cliente;
        registro.horaEntrada = hora;
        registro.tarifaPorHora = vehiculo.getTarifaPorHora();
        registro.activo = true;
        repositorio.guardar(registro);

        impresora.imprimirEntrada(registro);
        System.out.println();
    }

    public void registrarSalida(String identificador, LocalDateTime hora, String medioPago) {
        Registro registro = repositorio.buscarActivo(identificador);
        if (registro == null) {
            System.out.println("No se encontro el vehiculo " + identificador);
            System.out.println();
            return;
        }

        long horas = CalculadoraPermanencia.calcularHoras(registro.horaEntrada, hora);

        double valorBase = horas * registro.tarifaPorHora;

        double valor = registro.cliente.calcularValor(valorBase);

        String referencia = "";
        switch (medioPago) {
            case "EFECTIVO":
                caja.acumularEfectivo(valor);
                break;
            case "TARJETA":
                valor = valor + (valor * 0.03);
                caja.acumularTarjeta(valor);
                break;
            case "NEQUI":
                consecutivoNequi++;
                referencia = "NEQUI-" + consecutivoNequi;
                caja.acumularNequi(valor);
                break;
            default:
                System.out.println("Medio de pago no valido: " + medioPago);
                System.out.println();
                return;
        }

        registro.cliente.pagar(valor);

        registro.horaSalida = hora;
        registro.valor = valor;
        registro.medioPago = medioPago;
        registro.activo = false;

        impresora.imprimirSalida(registro, horas, referencia);

        if (registro.cliente.getCorreo() != null) {
            notificador.enviar(registro.cliente.getCorreo(), "Salida registrada",
                    "Su vehiculo " + registro.identificador + " salio a las " + hora.toLocalTime() + ".");
        }
        System.out.println();
    }

    public void cerrarCaja() {
        caja.cerrar();
    }

    public void generarReporteMensual() {
        reporte.generar(repositorio.listar(), tipos);
    }

    public void enviarCorreoPromocional(String mensaje) {
        promociones.enviar(repositorio.listar(), mensaje);
        System.out.println();
    }

    private boolean esTipoSoportado(String tipo) {
        for (Vehiculo tipoCatalogo : tipos) {
            if (tipoCatalogo.getTipo().equals(tipo)) {
                return true;
            }
        }
        return false;
    }
}
