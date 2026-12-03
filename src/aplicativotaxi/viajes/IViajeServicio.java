package aplicativotaxi.viajes;

import aplicativotaxi.enums.EstadoViaje;
import aplicativotaxi.genericas.IUsuarioServicio;
import aplicativotaxi.records.ResumenViajes;
import java.util.List;
import java.util.Map;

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
    
    
    List<Viajes> listarFinalizados();

    List<Viajes> topPorTarifa(int cantidad);

    ResumenViajes resumenFinalizados();

    Map<EstadoViaje, Long> contarPorEstado();
}
