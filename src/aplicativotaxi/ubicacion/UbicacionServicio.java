package aplicativotaxi.ubicacion;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.sql.SQLException;

/**
 *
 * @author Oliver Cavsa
 */
public class UbicacionServicio implements IUbicacionServicio {
    private final ArrayList<Ubicacion> ubicaciones = new ArrayList<>();        
    private final UbicacionDAO dao = new UbicacionDAO();
    private final Path archivo = Path.of("datos", "ubicaciones.txt");
    
      @Override
    public List<Ubicacion> listar() {
        try {
            return dao.listar();
        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "No se pudieron listar las ubicaciones.", ex);
        }
    }

}
