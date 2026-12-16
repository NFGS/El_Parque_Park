package parqueadero.pruebas;

import java.util.List;

import parqueadero.modelo.Cliente;
import parqueadero.modelo.ClienteEstandar;
import parqueadero.modelo.Registro;
import parqueadero.repositorio.RepositorioMemoria;
import parqueadero.repositorio.RepositorioRegistros;

/**
 * Pruebas del repositorio en memoria: guarda por identidad, no duplica el mismo objeto y
 * listar devuelve una copia.
 */
public final class PruebaRepositorio {

    private PruebaRepositorio() {
    }

    public static void main(String[] args) {
        listarDevuelveUnaCopia();
        System.out.println("OK: listar devuelve una copia de la lista de registros");
        guardarDosVecesElMismoRegistroNoDuplica();
        System.out.println("OK: guardar dos veces el mismo registro no lo duplica");
        guardarDosRegistrosIgualesLosConservaPorIdentidad();
        System.out.println("OK: dos registros distintos con los mismos datos se guardan aparte");
        buscarActivoIgnoraCerrados();
        System.out.println("OK: buscarActivo no devuelve registros cerrados");
    }

    private static void listarDevuelveUnaCopia() {
        RepositorioRegistros repositorio = new RepositorioMemoria();
        repositorio.guardar(registro("ABC123"));
        List<Registro> lista = repositorio.listar();
        lista.clear();
        Afirmar.igual(1, repositorio.listar().size(),
                "Modificar la lista devuelta no debe afectar al repositorio");
    }

    private static void guardarDosVecesElMismoRegistroNoDuplica() {
        RepositorioRegistros repositorio = new RepositorioMemoria();
        Registro registro = registro("ABC123");
        repositorio.guardar(registro);
        repositorio.guardar(registro);
        Afirmar.igual(1, repositorio.listar().size(),
                "El mismo registro no debe guardarse dos veces");
    }

    private static void guardarDosRegistrosIgualesLosConservaPorIdentidad() {
        RepositorioRegistros repositorio = new RepositorioMemoria();
        repositorio.guardar(registro("ABC123"));
        repositorio.guardar(registro("ABC123"));
        Afirmar.igual(2, repositorio.listar().size(),
                "Dos objetos distintos se guardan por identidad aunque tengan los mismos datos");
    }

    private static void buscarActivoIgnoraCerrados() {
        RepositorioRegistros repositorio = new RepositorioMemoria();
        Registro registro = registro("ABC123");
        repositorio.guardar(registro);
        registro.registrarSalida(MontajePrueba.hora(10, 0), 4000, "EFECTIVO");
        Afirmar.igual(null, repositorio.buscarActivo("ABC123"),
                "Un registro cerrado no debe encontrarse como activo");
    }

    private static Registro registro(String identificador) {
        Cliente ana = new ClienteEstandar("Ana Gomez", null);
        return new Registro(identificador, "CARRO", ana, MontajePrueba.hora(8, 0), 4000);
    }
}
