package aplicativotaxi.chofer;
import aplicativotaxi.conexion.ConexionBD;
import aplicativotaxi.enums.RolUsuarios;
import aplicativotaxi.enums.TipoVehiculo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Jordan Arroyop
 */
public class ChoferDAO {
    
    static final String INSERTAR = """
        INSERT INTO usuario (codigo, nombres, apellidos, telefono, correo, clave, rol)
        VALUES (?, ?, ?, ?, ?, ?, 'CHOFER')
        """;

    public boolean registrar(Chofer chofer) throws SQLException {
        Vehiculo vehiculo = chofer.getVehiculo();
        if (vehiculo == null) {
            throw new IllegalArgumentException("Registra el vehículo del chofer.");
        }

        String codigo = chofer.getCodigo().strip();

        try (Connection cn = ConexionBD.obtener()) {
            cn.setAutoCommit(false);

            try (PreparedStatement usuario = cn.prepareStatement(INSERTAR);
                 PreparedStatement detalle = cn.prepareStatement("""
                         INSERT INTO chofer (codigo, disponible, calificacion)
                         VALUES (?, ?, ?)
                         """);
                 PreparedStatement auto = cn.prepareStatement("""
                         INSERT INTO vehiculo (placa, chofer_codigo, marca, modelo, color, tipo)
                         VALUES (?, ?, ?, ?, ?, ?)
                         """)) {

                usuario.setString(1, codigo);
                usuario.setString(2, chofer.getNombres());
                usuario.setString(3, chofer.getApellidos());
                usuario.setString(4, chofer.getTelefono());
                usuario.setString(5, chofer.getCorreo());
                usuario.setString(6, chofer.getClave());
                usuario.executeUpdate();

                detalle.setString(1, codigo);
                detalle.setBoolean(2, chofer.isDisponible());
                detalle.setObject(3, chofer.getCalificacion(), java.sql.Types.DOUBLE);
                detalle.executeUpdate();

                auto.setString(1, vehiculo.getPlaca());
                auto.setString(2, codigo);
                auto.setString(3, vehiculo.getMarca());
                auto.setString(4, vehiculo.getModelo());
                auto.setString(5, vehiculo.getColor());
                auto.setString(6, vehiculo.getTipo().name());
                auto.executeUpdate();

                cn.commit();
                return true;
            } catch (SQLException | RuntimeException ex) {
                cn.rollback();
                if (ex instanceof SQLException sqlEx && sqlEx.getErrorCode() == 1062) {
                    return false;
                }
                throw ex;
            }
        }
    }
    
     List<Chofer> listar() throws SQLException {
        List<Chofer> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement("""
                     SELECT u.codigo, u.nombres, u.apellidos, u.telefono, u.correo,
                            c.disponible, c.calificacion,
                            v.placa, v.marca, v.modelo, v.color, v.tipo
                     FROM usuario u
                     INNER JOIN chofer c ON c.codigo = u.codigo
                     LEFT JOIN vehiculo v ON v.chofer_codigo = c.codigo
                     WHERE u.rol = 'CHOFER'
                     ORDER BY u.codigo
                     """);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Chofer chofer = new Chofer(
                rs.getString("codigo"),
                rs.getString("nombres"),
                rs.getString("apellidos"),
                rs.getString("telefono"),
                rs.getString("correo"),
                "",
                rs.getBoolean("disponible"),
                rs.getObject("calificacion", Double.class)
        );

        String placa = rs.getString("placa");
            if (placa != null) {
                chofer.setVehiculo(new Vehiculo(
                    placa,
                    chofer.getCodigo(),
                    rs.getString("marca"),
                    rs.getString("modelo"),
                    rs.getString("color"),
                    TipoVehiculo.valueOf(rs.getString("tipo"))
            ));
            }

            lista.add(chofer);
        }
        }

        return lista;
    }
     
      int actualizar(Chofer chofer) throws SQLException {
    String sql = """
        UPDATE usuario u
        INNER JOIN chofer c ON c.codigo = u.codigo
        SET u.nombres = ?, u.apellidos = ?, u.telefono = ?, u.correo = ?,
            c.disponible = ?, c.calificacion = ?
        WHERE u.codigo = ? AND u.rol = 'CHOFER'
        """;

    try (Connection cn = ConexionBD.obtener();
         PreparedStatement ps = cn.prepareStatement(sql)) {
        ps.setString(1, chofer.getNombres());
        ps.setString(2, chofer.getApellidos());
        ps.setString(3, chofer.getTelefono());
        ps.setString(4, chofer.getCorreo());
        ps.setBoolean(5, chofer.isDisponible());
        ps.setObject(6, chofer.getCalificacion(), java.sql.Types.DOUBLE);
        ps.setString(7, chofer.getCodigo().strip());
        return ps.executeUpdate();
    }
}
      
       int eliminar(String codigo) throws SQLException {
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM usuario WHERE codigo = ? AND rol = 'CHOFER'")) {
            ps.setString(1, codigo);
            return ps.executeUpdate();
        }
    }
}

