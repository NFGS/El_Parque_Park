package parqueadero.servicio;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import parqueadero.caja.Caja;
import parqueadero.impresion.ImpresoraConsola;
import parqueadero.impresion.ImpresoraTiquetes;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.Registro;
import parqueadero.modelo.Vehiculo;
import parqueadero.notificacion.Notificador;
import parqueadero.notificacion.NotificadorCorreo;
import parqueadero.pago.MedioPago;
import parqueadero.pago.ResultadoPago;
import parqueadero.promocion.Promociones;
import parqueadero.reporte.ReporteMensual;
import parqueadero.repositorio.RepositorioMemoria;
import parqueadero.repositorio.RepositorioRegistros;
import parqueadero.tiempo.CalculadoraPermanencia;

public class ParqueaderoService {

    private RepositorioRegistros repositorio = new RepositorioMemoria();
    private Notificador notificador = new NotificadorCorreo();
    private Promociones promociones = new Promociones(notificador);
    private ImpresoraTiquetes impresora = new ImpresoraConsola();
    private ReporteMensual reporte = new ReporteMensual();

    private final List<Vehiculo> tipos;
    private final List<MedioPago> mediosPago;
    private final Caja caja;

    /**
     * Crea el servicio con los catálogos de tipos de vehículo y de medios de pago soportados.
     *
     * @param tipos      tipos de vehículo del parqueadero
     * @param mediosPago medios de pago aceptados en la salida; su orden define el cierre de caja
     */
    public ParqueaderoService(List<Vehiculo> tipos, List<MedioPago> mediosPago) {
        this.tipos = List.copyOf(tipos);
        Set<String> tiposVistos = new HashSet<>();
        for (Vehiculo tipo : this.tipos) {
            if (!tiposVistos.add(tipo.getTipo())) {
                throw new IllegalArgumentException("Tipo duplicado en el catalogo: " + tipo.getTipo());
            }
        }
        this.mediosPago = List.copyOf(mediosPago);
        Set<String> codigosVistos = new HashSet<>();
        for (MedioPago medio : this.mediosPago) {
            if (!codigosVistos.add(medio.getCodigo())) {
                throw new IllegalArgumentException(
                        "Medio de pago duplicado en el catalogo: " + medio.getCodigo());
            }
        }
        this.caja = new Caja(this.mediosPago);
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

    public void registrarSalida(String identificador, LocalDateTime hora, MedioPago medioPago) {
        Registro registro = repositorio.buscarActivo(identificador);
        if (registro == null) {
            System.out.println("No se encontro el vehiculo " + identificador);
            System.out.println();
            return;
        }

        long horas = CalculadoraPermanencia.calcularHoras(registro.horaEntrada, hora);

        double valorBase = horas * registro.tarifaPorHora;

        double valor = registro.cliente.calcularValor(valorBase);

        Objects.requireNonNull(medioPago, "El medio de pago es obligatorio");
        MedioPago medioCatalogo = buscarMedioEnCatalogo(medioPago.getCodigo());
        if (medioCatalogo == null) {
            System.out.println("Medio de pago no valido: " + medioPago.getCodigo());
            System.out.println();
            return;
        }

        ResultadoPago pago = medioCatalogo.cobrar(valor);
        caja.acumular(medioCatalogo, pago.valor());

        registro.cliente.pagar(pago.valor());

        registro.horaSalida = hora;
        registro.valor = pago.valor();
        registro.medioPago = medioCatalogo.getCodigo();
        registro.activo = false;
        // Guardar de nuevo persiste la salida en cualquier implementación.
        // En memoria no cambia nada: el repositorio ya contiene ese mismo objeto.
        repositorio.guardar(registro);

        impresora.imprimirSalida(registro, horas, pago.referencia());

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

    private MedioPago buscarMedioEnCatalogo(String codigo) {
        for (MedioPago medio : mediosPago) {
            if (medio.getCodigo().equals(codigo)) {
                return medio;
            }
        }
        return null;
    }
}
