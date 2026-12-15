package parqueadero.modelo;

import java.time.LocalDateTime;

/**
 * Datos de la entrada y la salida de un vehículo. Se crea activo al entrar y se cierra con
 * {@link #registrarSalida(LocalDateTime, double, String)}.
 */
public class Registro {

    private final String identificador;
    private final String tipo;
    private final Cliente cliente;
    private final LocalDateTime horaEntrada;
    private final double tarifaPorHora;
    private LocalDateTime horaSalida;
    private double valor;
    private String medioPago;
    private boolean activo;

    /**
     * Crea un registro activo con los datos de la entrada.
     *
     * @param identificador placa o código de ficha del vehículo
     * @param tipo          clave del tipo de vehículo
     * @param cliente       cliente que paga la permanencia
     * @param horaEntrada   momento de la entrada
     * @param tarifaPorHora tarifa pactada al ingreso
     */
    public Registro(String identificador, String tipo, Cliente cliente,
            LocalDateTime horaEntrada, double tarifaPorHora) {
        this.identificador = identificador;
        this.tipo = tipo;
        this.cliente = cliente;
        this.horaEntrada = horaEntrada;
        this.tarifaPorHora = tarifaPorHora;
        this.activo = true;
    }

    /**
     * Registra la salida: guarda la hora, el valor cobrado y el medio de pago, y cierra el
     * registro.
     *
     * @param horaSalida momento de la salida
     * @param valor      valor cobrado, ya redondeado a pesos
     * @param medioPago  código del medio de pago
     */
    public void registrarSalida(LocalDateTime horaSalida, double valor, String medioPago) {
        this.horaSalida = horaSalida;
        this.valor = valor;
        this.medioPago = medioPago;
        this.activo = false;
    }

    public String getIdentificador() {
        return identificador;
    }

    public String getTipo() {
        return tipo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public LocalDateTime getHoraEntrada() {
        return horaEntrada;
    }

    public double getTarifaPorHora() {
        return tarifaPorHora;
    }

    public LocalDateTime getHoraSalida() {
        return horaSalida;
    }

    public double getValor() {
        return valor;
    }

    public String getMedioPago() {
        return medioPago;
    }

    public boolean estaActivo() {
        return activo;
    }
}
