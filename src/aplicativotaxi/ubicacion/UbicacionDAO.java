package aplicativotaxi.ubicacion;

import aplicativotaxi.conexion.ConexionBD;
import aplicativotaxi.pasajero.Pasajero;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UbicacionDAO {
    
    List<Ubicacion> listar() throws SQLException {
        List<Ubicacion> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement("""
                     SELECT id_ubicacion, direccion, referencia
                     FROM ubicacion
                     """);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Ubicacion(rs.getInt("id_ubicacion"),rs.getString("direccion"), rs.getString("referencia")));
            }
        }

        return lista;
    }
    
}
