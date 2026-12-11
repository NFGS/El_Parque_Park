package parqueadero.impresion;

import parqueadero.modelo.Registro;

/**
 * Contrato para emitir los tiquetes de entrada y salida del parqueadero.
 */
public interface ImpresoraTiquetes {

    /**
     * Imprime el tiquete de entrada de un registro.
     *
     * @param registro registro con vehiculo, cliente y hora de entrada
     */
    void imprimirEntrada(Registro registro);

    /**
     * Imprime el tiquete de salida de un registro.
     *
     * @param registro   registro que se cierra
     * @param horas      horas cobradas, redondeadas hacia arriba
     * @param referencia referencia del medio de pago; cadena vacia si no aplica
     */
    void imprimirSalida(Registro registro, long horas, String referencia);
}
