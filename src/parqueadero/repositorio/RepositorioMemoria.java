package parqueadero.repositorio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import parqueadero.modelo.Registro;

/**
 * Almacén en memoria de los registros. Guarda las referencias a los objetos, así que los
 * cambios hechos sobre un registro se reflejan aquí sin volver a guardarlo.
 */
public class RepositorioMemoria implements RepositorioRegistros {

    private final List<Registro> registros = new ArrayList<>();
    // Identidad a propósito: Registro no define equals, y un equals futuro no debe
    // alterar el guardado.
    private final Set<Registro> guardados = Collections.newSetFromMap(new IdentityHashMap<>());

    @Override
    public void guardar(Registro registro) {
        Objects.requireNonNull(registro, "El registro es obligatorio");
        if (guardados.add(registro)) {
            registros.add(registro);
        }
    }

    @Override
    public Registro buscarActivo(String identificador) {
        for (Registro r : registros) {
            if (r.getIdentificador().equals(identificador) && r.estaActivo()) {
                return r;
            }
        }
        return null;
    }

    @Override
    public int contarActivosPorTipo(String tipo) {
        int cantidad = 0;
        for (Registro r : registros) {
            if (r.getTipo().equals(tipo) && r.estaActivo()) {
                cantidad++;
            }
        }
        return cantidad;
    }

    @Override
    public List<Registro> listar() {
        return new ArrayList<>(registros);
    }
}
