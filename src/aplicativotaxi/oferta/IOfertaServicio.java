package aplicativotaxi.oferta;

import java.util.List;

/**
 *
 * @author Jordan Arroyop
 */
public interface IOfertaServicio {

    boolean registrar(Oferta oferta);

    void aceptar(int idOferta);

    Oferta buscar(int id);

    List<Oferta> listar();

    List<Oferta> listarPorViaje(int viajeId);
}
