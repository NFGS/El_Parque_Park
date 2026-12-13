package parqueadero.pago;

/**
 * Medio de pago que el parqueadero acepta al registrar la salida de un vehículo.
 * Cada medio decide cómo cobra y si genera una referencia; el servicio solo usa este contrato.
 */
public interface MedioPago {

    /**
     * Clave estable del medio de pago. Se imprime en el tiquete, se guarda en el registro
     * y agrupa los cobros de la caja. El catálogo de medios lo usa para buscar el medio.
     *
     * @return código en mayúsculas, por ejemplo {@code EFECTIVO}
     */
    String getCodigo();

    /**
     * Etiqueta del medio en la línea del cierre de caja.
     *
     * @return etiqueta de la línea, por ejemplo {@code Efectivo}
     */
    String getEtiquetaCierre();

    /**
     * Cobra el valor del servicio, ya con descuentos, y aplica los recargos del medio.
     * Cada llamada es un cobro real y puede avanzar el consecutivo del medio.
     *
     * @param valor valor del servicio antes de los recargos del medio
     * @return resultado del cobro; su valor ya está en pesos enteros. La referencia es cadena
     *         vacía si el medio no genera una
     */
    ResultadoPago cobrar(double valor);
}
