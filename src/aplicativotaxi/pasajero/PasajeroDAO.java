package aplicativotaxi.pasajero;

import aplicativotaxi.conexion.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

final class PasajeroDAO {

    static final String INSERTAR = """
    INSERT INTO usuario (codigo, nombres, apellidos, telefono, correo, clave, rol)
    VALUES (?, ?, ?, ?, ?, ?, 'PASAJERO')
    """;

    List<Pasajero> listar() throws SQLException {
        List<Pasajero> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement("""
                     SELECT codigo, nombres, apellidos, telefono, correo
                     FROM usuario WHERE rol = 'PASAJERO' ORDER BY codigo
                     """);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Pasajero(rs.getString("codigo"), rs.getString("nombres"),
                        rs.getString("apellidos"), rs.getString("telefono"),
                        rs.getString("correo"), ""));
            }
        }

        return lista;
    }

    boolean registrar(Pasajero p) throws SQLException {
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(INSERTAR)) {
            ps.setString(1, p.getCodigo().strip());
            ps.setString(2, p.getNombres());
            ps.setString(3, p.getApellidos());
            ps.setString(4, p.getTelefono());
            ps.setString(5, p.getCorreo());
            ps.setString(6, p.getClave());
            return ps.executeUpdate() == 1;
        }
    }

    int actualizar(Pasajero p) throws SQLException {
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement("""
                     UPDATE usuario SET nombres = ?, apellidos = ?, telefono = ?, correo = ?
                     WHERE codigo = ? AND rol = 'PASAJERO'
                     """)) {
            ps.setString(1, p.getNombres());
            ps.setString(2, p.getApellidos());
            ps.setString(3, p.getTelefono());
            ps.setString(4, p.getCorreo());
            ps.setString(5, p.getCodigo().strip());

            return ps.executeUpdate();
        }
    }

    int eliminar(String codigo) throws SQLException {
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM usuario WHERE codigo = ? AND rol = 'PASAJERO'")) {
            ps.setString(1, codigo);
            return ps.executeUpdate();
        }
    }

}