package aplicativotaxi.chofer;

import aplicativotaxi.genericas.IUsuarioServicio;
import java.util.List;

/**
 *
 * @author Jordan Arroyop
 */
public interface IChoferServicio extends IUsuarioServicio<Chofer> {

    List<Chofer> buscarPorEstado(boolean valor);

    List<Chofer> ordenarPorEstado(boolean valor);

}
