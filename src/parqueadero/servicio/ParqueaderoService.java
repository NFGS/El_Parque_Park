package parqueadero.servicio;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import parqueadero.caja.Caja;
import parqueadero.impresion.ImpresoraTiquetes;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.Registro;
import parqueadero.modelo.Vehiculo;
import parqueadero.notificacion.Notificador;
import parqueadero.pago.CatalogoMedios;
import parqueadero.pago.MedioPago;
import parqueadero.pago.ResultadoPago;
import parqueadero.promocion.Promociones;
import parqueadero.reporte.ReporteMensual;
import parqueadero.repositorio.RepositorioRegistros;
import parqueadero.tiempo.CalculadoraPermanencia;

public class ParqueaderoService {

    private final List<Vehiculo> tipos;
    private final CatalogoMedios catalogoMedios;
    private final RepositorioRegistros repositorio;
    private final Notificador notificador;
    private final Promociones promociones;
    private final ImpresoraTiquetes impresora;
    private final ReporteMensual reporte;
    private final Caja caja;

    /**
     * Crea el servicio con sus dependencias ya construidas; el ensamblaje ocurre en Main.
     * Caja, Promociones, ReporteMensual y CatalogoMedios son clases concretas: no tienen
     * una segunda implementación prevista.
     *
     * @param tipos          tipos de vehículo aceptados, sin tipos repetidos; de cada uno se
     *                       usan el tipo, el cupo, la tarifa y la etiqueta del reporte
     * @param catalogoMedios medios de pago aceptados en la salida
     * @param repositorio    almacén de los registros de entrada y salida
     * @param notificador    canal para avisar a los clientes
     * @param promociones    envío de la promoción a los clientes
     * @param impresora      impresora de los tiquetes de entrada y salida
     * @param reporte        generador del reporte mensual
     * @param caja           caja que acumula y cierra los cobros; debe construirse con el
     *                       mismo catálogo de medios que recibe el servicio
     * @throws IllegalArgumentException si el catálogo de tipos repite un tipo o si la caja usa
     *                                  otro catálogo de medios
     * @throws NullPointerException     si alguna dependencia es null
     */
    public ParqueaderoService(List<Vehiculo> tipos, CatalogoMedios catalogoMedios,
            RepositorioRegistros repositorio, Notificador notificador, Promociones promociones,
            ImpresoraTiquetes impresora, ReporteMensual reporte, Caja caja) {
        this.tipos = List.copyOf(tipos);
        Set<String> tiposVistos = new HashSet<>();
        for (Vehiculo tipo : this.tipos) {
            if (!tiposVistos.add(tipo.getTipo())) {
                throw new IllegalArgumentException(
                        "Tipo duplicado en el catalogo: " + tipo.getTipo());
            }
        }
        this.catalogoMedios = Objects.requireNonNull(catalogoMedios,
                "El catalogo de medios es obligatorio");
        this.repositorio = Objects.requireNonNull(repositorio, "El repositorio es obligatorio");
        this.notificador = Objects.requireNonNull(notificador, "El notificador es obligatorio");
        this.promociones = Objects.requireNonNull(promociones, "Las promociones son obligatorias");
        this.impresora = Objects.requireNonNull(impresora, "La impresora es obligatoria");
        this.reporte = Objects.requireNonNull(reporte, "El reporte es obligatorio");
        this.caja = Objects.requireNonNull(caja, "La caja es obligatoria");
        if (!this.caja.usaElCatalogo(this.catalogoMedios)) {
            throw new IllegalArgumentException(
                    "La caja y el servicio deben usar el mismo catalogo de medios");
        }
    }

    /**
     * Registra la entrada de un vehículo. Primero se comprueba que el vehículo, el cliente y la
     * hora no sean null. El identificador se normaliza antes de validarlo y guardarlo. Un
     * identificador nulo o en blanco también se rechaza con excepción, antes de las comprobaciones
     * de tipo, placa activa y cupo. Con datos inválidos se lanza la excepción aunque otro motivo
     * (tipo fuera de catálogo, placa activa o cupo lleno) también rechazaría la entrada. Con datos
     * válidos, un tipo fuera de catálogo, una placa activa o un cupo lleno imprimen el aviso y no
     * guardan nada.
     *
     * @param vehiculo vehículo que entra
     * @param cliente  cliente que paga la permanencia
     * @param hora     momento de la entrada
     * @throws NullPointerException     si el vehículo, el cliente o la hora son null
     * @throws IllegalArgumentException si el identificador del vehículo es null o está en blanco
     */
    public void registrarEntrada(Vehiculo vehiculo, Cliente cliente, LocalDateTime hora) {
        Objects.requireNonNull(vehiculo, "El vehiculo es obligatorio");
        Objects.requireNonNull(cliente, "El cliente es obligatorio");
        Objects.requireNonNull(hora, "La hora de entrada es obligatoria");
        String identificador = Vehiculo.normalizarIdentificador(vehiculo.getIdentificador());
        if (identificador == null || identificador.isBlank()) {
            throw new IllegalArgumentException("El identificador del vehiculo es obligatorio");
        }

        Vehiculo tipoCatalogo = buscarTipo(vehiculo.getTipo());
        if (tipoCatalogo == null) {
            System.out.println("Tipo de vehiculo no soportado: " + vehiculo.getTipo());
            return;
        }

        if (repositorio.buscarActivo(identificador) != null) {
            System.out.println("El vehiculo " + identificador + " ya esta en el parqueadero");
            System.out.println();
            return;
        }

        // El catálogo de tipos define el cupo y la tarifa; el vehículo que llega solo aporta
        // su tipo y su identificador.
        if (repositorio.contarActivosPorTipo(tipoCatalogo.getTipo())
                >= tipoCatalogo.getCupoMaximo()) {
            System.out.println("No hay cupo para " + tipoCatalogo.getTipo() + " ("
                    + identificador + ")");
            System.out.println();
            return;
        }

        Registro registro = new Registro(identificador, tipoCatalogo.getTipo(), cliente, hora,
                tipoCatalogo.getTarifaPorHora());
        repositorio.guardar(registro);

        impresora.imprimirEntrada(registro);
        System.out.println();
    }

    /**
     * Registra la salida de un vehículo y cobra su permanencia. Si la hora de salida es anterior
     * a la de entrada, el servicio avisa antes de calcular, cobrar, consumir una referencia o
     * tocar la caja, y el vehículo sigue activo. Una salida igual a la entrada cobra 0 horas.
     * El identificador se normaliza igual que en la entrada: se quitan los espacios y se pasa a
     * mayúsculas.
     *
     * @param identificador placa o código de ficha del vehículo que sale
     * @param hora          momento de la salida
     * @param medioPago     medio de pago con el que se cobra la permanencia
     * @throws NullPointerException si la hora o el medio de pago son null
     * @throws IllegalArgumentException si el identificador es null o está en blanco
     */
    public void registrarSalida(String identificador, LocalDateTime hora, MedioPago medioPago) {
        Objects.requireNonNull(hora, "La hora de salida es obligatoria");
        Objects.requireNonNull(medioPago, "El medio de pago es obligatorio");
        String clave = Vehiculo.normalizarIdentificador(identificador);
        if (clave == null || clave.isBlank()) {
            throw new IllegalArgumentException("El identificador del vehiculo es obligatorio");
        }
        Registro registro = repositorio.buscarActivo(clave);
        if (registro == null) {
            System.out.println("No se encontro el vehiculo " + clave);
            System.out.println();
            return;
        }

        if (hora.isBefore(registro.getHoraEntrada())) {
            System.out.println("La salida de " + clave + " es anterior a su entrada");
            System.out.println();
            return;
        }

        long horas = CalculadoraPermanencia.calcularHoras(registro.getHoraEntrada(), hora);

        double valorBase = horas * registro.getTarifaPorHora();

        double valor = registro.getCliente().calcularValor(valorBase);

        MedioPago medioCatalogo = catalogoMedios.buscarPorCodigo(medioPago.getCodigo());
        if (medioCatalogo == null) {
            System.out.println("Medio de pago no valido: " + medioPago.getCodigo());
            System.out.println();
            return;
        }

        ResultadoPago pago = medioCatalogo.cobrar(valor);
        caja.acumular(medioCatalogo, pago.valor());

        registro.getCliente().pagar(pago.valor());

        registro.registrarSalida(hora, pago.valor(), medioCatalogo.getCodigo());
        // Guardar de nuevo persiste la salida en cualquier implementación.
        // En memoria no cambia nada: el repositorio ya contiene ese mismo objeto.
        repositorio.guardar(registro);

        impresora.imprimirSalida(registro, horas, pago.referencia());

        if (registro.getCliente().getCorreo() != null) {
            try {
                notificador.enviar(registro.getCliente().getCorreo(), "Salida registrada",
                        "Su vehiculo " + registro.getIdentificador() + " salio a las "
                                + hora.toLocalTime() + ".");
            } catch (RuntimeException e) {
                // El aviso es de mejor esfuerzo: la salida ya está cobrada y guardada.
                System.out.println("No se pudo enviar el aviso de salida a "
                        + registro.getCliente().getCorreo());
            }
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

    private Vehiculo buscarTipo(String tipo) {
        for (Vehiculo tipoCatalogo : tipos) {
            if (tipoCatalogo.getTipo().equals(tipo)) {
                return tipoCatalogo;
            }
        }
        return null;
    }
}
