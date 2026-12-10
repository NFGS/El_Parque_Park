package parqueadero.servicio;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Locale;

import parqueadero.modelo.Bicicleta;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.ClienteMensualidad;
import parqueadero.modelo.Registro;
import parqueadero.modelo.Vehiculo;
import parqueadero.notificacion.NotificadorCorreo;
import parqueadero.repositorio.RepositorioMemoria;

public class ParqueaderoService {

    private RepositorioMemoria repositorio = new RepositorioMemoria();
    private NotificadorCorreo notificador = new NotificadorCorreo();

    private double totalEfectivo = 0;
    private double totalTarjeta = 0;
    private double totalNequi = 0;
    private int consecutivoNequi = 1000;

    public void registrarEntrada(Vehiculo vehiculo, Cliente cliente, LocalDateTime hora) {
        String identificador;
        if (vehiculo instanceof Bicicleta) {
            identificador = ((Bicicleta) vehiculo).getCodigoFicha();
        } else {
            identificador = vehiculo.getPlaca();
        }

        int cupos;
        switch (vehiculo.getTipo()) {
            case "CARRO":
                cupos = 2;
                break;
            case "MOTO":
                cupos = 3;
                break;
            case "BICICLETA":
                cupos = 5;
                break;
            default:
                System.out.println("Tipo de vehiculo no soportado: " + vehiculo.getTipo());
                return;
        }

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
        registro.activo = true;
        repositorio.guardar(registro);

        System.out.println("==============================");
        System.out.println("     PARQUEADERO EL PARQUE");
        System.out.println("      TIQUETE DE ENTRADA");
        System.out.println("==============================");
        System.out.println("Vehiculo: " + vehiculo.getTipo() + " " + identificador);
        System.out.println("Cliente:  " + cliente.getNombre());
        System.out.println("Entrada:  " + hora.toLocalTime());
        System.out.println("==============================");
        System.out.println();
    }

    public void registrarSalida(String identificador, LocalDateTime hora, String medioPago) {
        Registro registro = repositorio.buscarActivo(identificador);
        if (registro == null) {
            System.out.println("No se encontro el vehiculo " + identificador);
            System.out.println();
            return;
        }

        long minutos = Duration.between(registro.horaEntrada, hora).toMinutes();
        long horas = minutos / 60;
        if (minutos % 60 != 0) {
            horas = horas + 1;
        }

        double valor;
        if (registro.tipo.equals("CARRO")) {
            valor = horas * 4000;
        } else if (registro.tipo.equals("MOTO")) {
            valor = horas * 2000;
        } else if (registro.tipo.equals("BICICLETA")) {
            valor = horas * 500;
        } else {
            valor = 0;
        }

        if (registro.cliente.isEstudiante()) {
            valor = valor - (valor * 0.10);
        }

        if (registro.cliente instanceof ClienteMensualidad) {
            valor = 0;
        }

        String referencia = "";
        switch (medioPago) {
            case "EFECTIVO":
                totalEfectivo = totalEfectivo + valor;
                break;
            case "TARJETA":
                valor = valor + (valor * 0.03);
                totalTarjeta = totalTarjeta + valor;
                break;
            case "NEQUI":
                consecutivoNequi++;
                referencia = "NEQUI-" + consecutivoNequi;
                totalNequi = totalNequi + valor;
                break;
            default:
                System.out.println("Medio de pago no valido: " + medioPago);
                System.out.println();
                return;
        }

        if (!(registro.cliente instanceof ClienteMensualidad)) {
            registro.cliente.pagar(valor);
        }

        registro.horaSalida = hora;
        registro.valor = valor;
        registro.medioPago = medioPago;
        registro.activo = false;

        System.out.println("==============================");
        System.out.println("     PARQUEADERO EL PARQUE");
        System.out.println("      TIQUETE DE SALIDA");
        System.out.println("==============================");
        System.out.println("Vehiculo: " + registro.tipo + " " + registro.identificador);
        System.out.println("Cliente:  " + registro.cliente.getNombre());
        System.out.println("Entrada:  " + registro.horaEntrada.toLocalTime());
        System.out.println("Salida:   " + hora.toLocalTime());
        System.out.println("Tiempo:   " + horas + " h");
        if (registro.cliente instanceof ClienteMensualidad) {
            System.out.println("Valor:    Mensualidad");
        } else {
            System.out.println("Valor:    " + String.format(Locale.ROOT, "$%,.0f", valor).replace(',', '.'));
        }
        System.out.println("Pago:     " + medioPago);
        if (!referencia.equals("")) {
            System.out.println("Ref.:     " + referencia);
        }
        System.out.println("==============================");

        if (registro.cliente.getCorreo() != null) {
            notificador.enviar(registro.cliente.getCorreo(), "Salida registrada",
                    "Su vehiculo " + registro.identificador + " salio a las " + hora.toLocalTime() + ".");
        }
        System.out.println();
    }

    public void cerrarCaja() {
        double total = totalEfectivo + totalTarjeta + totalNequi;
        System.out.println("======= CIERRE DE CAJA =======");
        System.out.println("Efectivo: " + String.format(Locale.ROOT, "$%,.0f", totalEfectivo).replace(',', '.'));
        System.out.println("Tarjeta:  " + String.format(Locale.ROOT, "$%,.0f", totalTarjeta).replace(',', '.'));
        System.out.println("Nequi:    " + String.format(Locale.ROOT, "$%,.0f", totalNequi).replace(',', '.'));
        System.out.println("Total:    " + String.format(Locale.ROOT, "$%,.0f", total).replace(',', '.'));
        System.out.println("==============================");
        System.out.println();
        totalEfectivo = 0;
        totalTarjeta = 0;
        totalNequi = 0;
    }

    public void generarReporteMensual() {
        int carros = 0;
        int motos = 0;
        int bicicletas = 0;
        double ingresos = 0;
        for (Registro r : repositorio.listar()) {
            if (r.tipo.equals("CARRO")) {
                carros++;
            } else if (r.tipo.equals("MOTO")) {
                motos++;
            } else if (r.tipo.equals("BICICLETA")) {
                bicicletas++;
            }
            if (!r.activo) {
                ingresos = ingresos + r.valor;
            }
        }
        System.out.println("====== REPORTE MENSUAL =======");
        System.out.println("Carros:     " + carros);
        System.out.println("Motos:      " + motos);
        System.out.println("Bicicletas: " + bicicletas);
        System.out.println("Ingresos:   " + String.format(Locale.ROOT, "$%,.0f", ingresos).replace(',', '.'));
        System.out.println("==============================");
        System.out.println();
    }

    public void enviarCorreoPromocional(String mensaje) {
        for (Registro r : repositorio.listar()) {
            if (r.cliente.getCorreo() != null) {
                notificador.enviar(r.cliente.getCorreo(), "Promocion", mensaje);
            }
        }
        System.out.println();
    }
}
