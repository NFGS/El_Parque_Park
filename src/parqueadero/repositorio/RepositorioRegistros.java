package parqueadero.repositorio;

import java.util.List;

import parqueadero.modelo.Registro;

/**
 * Almacén de los registros de entrada y salida del parqueadero. El servicio depende de
 * este contrato para poder cambiar la forma de guardar sin tocar la lógica de negocio.
 */
public interface RepositorioRegistros {

    /**
     * Persiste un registro nuevo o modificado. Si ese mismo registro ya está guardado, no lo
     * duplica. Cada implementación decide cómo reconocerlo; en memoria es por identidad de
     * objeto. No admite null. El identificador debe venir normalizado con
     * {@code Vehiculo.normalizarIdentificador}; el repositorio compara tal cual.
     *
     * @param registro registro de entrada, o registro con su salida ya registrada
     */
    void guardar(Registro registro);

    /**
     * Busca el registro activo de un vehículo. Si hubiera más de uno, devuelve el primero
     * guardado. El identificador debe venir normalizado con
     * {@code Vehiculo.normalizarIdentificador}; el repositorio compara tal cual.
     *
     * @param identificador placa o código de ficha del vehículo
     * @return el registro activo, o {@code null} si el vehículo no está en el parqueadero
     */
    Registro buscarActivo(String identificador);

    /**
     * Cuenta los registros activos de un tipo; se usa para validar los cupos.
     *
     * @param tipo clave del tipo de vehículo
     * @return número de registros activos de ese tipo
     */
    int contarActivosPorTipo(String tipo);

    /**
     * Devuelve una lista nueva con los mismos registros (las mismas instancias guardadas),
     * activos e inactivos, en orden de guardado. Cambiar la lista no altera el repositorio.
     *
     * @return registros del parqueadero
     */
    List<Registro> listar();
}
