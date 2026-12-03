package aplicativotaxi.viajes;

import aplicativotaxi.enums.EstadoViaje;
import aplicativotaxi.genericas.IUsuarioServicio;
import java.util.List;

/**
 *
 * @author Oliver Cavsa
 */
public interface IViajeServicio {
    boolean registrar(Viajes viaje);
    Viajes buscar(int id);
    boolean actualizar(Viajes viaje);
    boolean eliminarId(int id);
    List<Viajes> listar();
    List<Viajes> recorrerConIterator();
    List<Viajes> buscarPorNombres(String texto);
    List<Viajes> ordenarPorOrigen();
    List<Viajes> ordenarPorDestino(boolean ascendente);
    Viajes obtenerPrimero();
    Viajes obtenerUltimo();
    List<Viajes> obtenerInvertidos();
    void recargar();
    void cambiarEstado(int idViaje, EstadoViaje nuevoEstado);
}
