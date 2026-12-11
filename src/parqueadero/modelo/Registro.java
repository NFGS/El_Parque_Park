package parqueadero.modelo;

import java.time.LocalDateTime;

public class Registro {

    public String identificador;
    public String tipo;
    public Cliente cliente;
    public LocalDateTime horaEntrada;
    public double tarifaPorHora;
    public LocalDateTime horaSalida;
    public double valor;
    public String medioPago;
    public boolean activo;
}
