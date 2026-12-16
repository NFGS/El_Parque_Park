package parqueadero.modelo;

import java.time.LocalDateTime;
import java.util.Objects;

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
     * @throws NullPointerException     si el identificador, el tipo, el cliente o la hora son null
     * @throws IllegalArgumentException si el identificador o el tipo están en blanco, o si la
     *                                  tarifa es negativa o no es finita
     */
    public Registro(String identificador, String tipo, Cliente cliente,
            LocalDateTime horaEntrada, double tarifaPorHora) {
        this.identificador = Objects.requireNonNull(identificador,
                "El identificador es obligatorio");
        if (identificador.isBlank()) {
            throw new IllegalArgumentException("El identificador no puede estar en blanco");
        }
        this.tipo = Objects.requireNonNull(tipo, "El tipo es obligatorio");
        if (tipo.isBlank()) {
            throw new IllegalArgumentException("El tipo no puede estar en blanco");
        }
        this.cliente = Objects.requireNonNull(cliente, "El cliente es obligatorio");
        this.horaEntrada = Objects.requireNonNull(horaEntrada, "La hora de entrada es obligatoria");
        if (!Double.isFinite(tarifaPorHora) || tarifaPorHora < 0) {
            throw new IllegalArgumentException("La tarifa debe ser finita y no negativa");
        }
        this.tarifaPorHora = tarifaPorHora;
        this.activo = true;
    }

    /**
     * Registra la salida: guarda la hora, el valor cobrado y el medio de pago, y cierra el
     * registro. Un registro cerrado no se puede cerrar otra vez.
     *
     * @param horaSalida momento de la salida
     * @param valor      valor cobrado, ya redondeado a pesos
     * @param medioPago  código del medio de pago
     * @throws IllegalStateException    si el registro ya está cerrado
     * @throws NullPointerException     si la hora de salida o el medio de pago son null
     * @throws IllegalArgumentException si la salida es anterior a la entrada, o si el valor es
     *                                  negativo o no es finito
     */
    public void registrarSalida(LocalDateTime horaSalida, double valor, String medioPago) {
        if (!activo) {
            throw new IllegalStateException("El registro ya esta cerrado");
        }
        Objects.requireNonNull(horaSalida, "La hora de salida es obligatoria");
        Objects.requireNonNull(medioPago, "El medio de pago es obligatorio");
        if (horaSalida.isBefore(horaEntrada)) {
            throw new IllegalArgumentException("La salida no puede ser anterior a la entrada");
        }
        if (!Double.isFinite(valor) || valor < 0) {
            throw new IllegalArgumentException("El valor cobrado debe ser finito y no negativo");
        }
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
