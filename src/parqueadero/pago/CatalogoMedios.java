package parqueadero.pago;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Medios de pago que acepta el parqueadero. Cada código aparece una sola vez, y el orden de
 * la lista define el orden de las líneas del cierre de caja.
 */
public final class CatalogoMedios {

    private final List<MedioPago> medios;

    /**
     * Crea el catálogo con los medios aceptados.
     *
     * @param medios medios de pago en el orden del cierre de caja
     * @throws IllegalArgumentException si dos medios comparten código
     * @throws NullPointerException si la lista o alguno de sus medios es null
     */
    public CatalogoMedios(List<MedioPago> medios) {
        this.medios = List.copyOf(medios);
        Set<String> codigosVistos = new HashSet<>();
        for (MedioPago medio : this.medios) {
            if (!codigosVistos.add(medio.getCodigo())) {
                throw new IllegalArgumentException(
                        "Medio de pago duplicado en el catalogo: " + medio.getCodigo());
            }
        }
    }

    /**
     * Busca en el catálogo el medio que tiene ese código.
     *
     * @param codigo código del medio, por ejemplo {@code NEQUI}
     * @return el medio del catálogo, o {@code null} si el código no pertenece a él
     */
    public MedioPago buscarPorCodigo(String codigo) {
        for (MedioPago medio : medios) {
            if (medio.getCodigo().equals(codigo)) {
                return medio;
            }
        }
        return null;
    }

    /**
     * Devuelve los medios en el orden del cierre de caja.
     *
     * @return lista inmutable de medios
     */
    public List<MedioPago> listar() {
        return medios;
    }
}
