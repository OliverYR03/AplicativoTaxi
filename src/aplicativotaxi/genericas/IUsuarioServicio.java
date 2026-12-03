package aplicativotaxi.genericas;

import aplicativotaxi.Usuario;
import java.util.List;

/**
 *
 * @author Jordan Arroyop
 */
public interface IUsuarioServicio<T> {
    boolean registrar(T usuario);
    T buscar(String codigo);
    boolean actualizar(T usuario);
    boolean eliminar(String codigo);
    List<T> listar();

    List<T> recorrerConIterator();
    List<T> buscarPorNombres(String texto);
    List<T> ordenarPorApellidos(boolean ascendente);
    List<T> ordenarPorNombre();
    T obtenerPrimero();
    T obtenerUltimo();
    List<T> obtenerInvertidos();
}
