package aplicativotaxi.viajes;

import aplicativotaxi.chofer.Chofer;
import aplicativotaxi.conexion.ConexionBD;
import aplicativotaxi.enums.EstadoOferta;
import aplicativotaxi.enums.EstadoViaje;
import aplicativotaxi.pasajero.Pasajero;
import aplicativotaxi.ubicacion.Ubicacion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author Oliver Cavsa
 */
public class ViajesDAO {

    static final String INSERTAR = """
       INSERT INTO viajes (
            origen_id, destino_id, pasajero_codigo, chofer_codigo,
            tarifa, comision_app, distancia_km
        )
        VALUES (?, ?, ?, ?, ?, ?, ?)
        """;

    public List<Viajes> listar() throws SQLException {
    List<Viajes> lista = new ArrayList<>();

    try (Connection cn = ConexionBD.obtener();
         PreparedStatement ps = cn.prepareStatement("""
                 SELECT v.id, v.estado, v.fecha_hora, v.tarifa,
                        v.comision_app, v.distancia_km,
                        v.origen_id, v.destino_id,
                        o.direccion AS origen_direccion,
                        o.referencia AS origen_referencia,
                        d.direccion AS destino_direccion,
                        d.referencia AS destino_referencia,
                        p.codigo AS pasajero_codigo,
                        p.nombres AS pasajero_nombres,
                        p.apellidos AS pasajero_apellidos,
                        p.telefono AS pasajero_telefono,
                        p.correo AS pasajero_correo,
                        c.codigo AS chofer_codigo,
                        u.nombres AS chofer_nombres,
                        u.apellidos AS chofer_apellidos,
                        u.telefono AS chofer_telefono,
                        u.correo AS chofer_correo,
                        c.disponible, c.calificacion
                 FROM viajes v
                 INNER JOIN ubicacion o ON o.id_ubicacion = v.origen_id
                 INNER JOIN ubicacion d ON d.id_ubicacion = v.destino_id
                 INNER JOIN usuario p ON p.codigo = v.pasajero_codigo
                 LEFT JOIN chofer c ON c.codigo = v.chofer_codigo
                 LEFT JOIN usuario u ON u.codigo = c.codigo
                 ORDER BY v.id
                 """);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            Ubicacion origen = new Ubicacion(
                    rs.getInt("origen_id"),
                    rs.getString("origen_direccion"),
                    rs.getString("origen_referencia"));

            Ubicacion destino = new Ubicacion(
                    rs.getInt("destino_id"),
                    rs.getString("destino_direccion"),
                    rs.getString("destino_referencia"));

            Pasajero pasajero = new Pasajero(
                    rs.getString("pasajero_codigo"),
                    rs.getString("pasajero_nombres"),
                    rs.getString("pasajero_apellidos"),
                    rs.getString("pasajero_telefono"),
                    rs.getString("pasajero_correo"),
                    "");

            Chofer chofer = null;
            String codigoChofer = rs.getString("chofer_codigo");

            if (codigoChofer != null) {
                chofer = new Chofer(
                        codigoChofer,
                        rs.getString("chofer_nombres"),
                        rs.getString("chofer_apellidos"),
                        rs.getString("chofer_telefono"),
                        rs.getString("chofer_correo"),
                        "",
                        rs.getBoolean("disponible"),
                        rs.getObject("calificacion", Double.class));
            }

            Viajes viaje = new Viajes(
                    pasajero,
                    chofer,
                    origen,
                    destino,
                    rs.getBigDecimal("tarifa"),
                    rs.getBigDecimal("comision_app"),
                    rs.getDouble("distancia_km"));
            
            viaje.setId(rs.getInt("id"));
            viaje.setEstado(EstadoViaje.valueOf(rs.getString("estado")));
            viaje.setFechaHora(rs.getObject("fecha_hora", LocalDateTime.class));

            lista.add(viaje);
        }
    }

    return lista;
}

    public boolean registrar(Viajes viaje) throws SQLException {
    try (Connection cn = ConexionBD.obtener();
         PreparedStatement ps = cn.prepareStatement(INSERTAR)) {
        ps.setLong(1, viaje.getOrigen().getIdUbicacion());
        ps.setLong(2, viaje.getDestino().getIdUbicacion());
        ps.setString(3, viaje.getPasajero().getCodigo());
        Chofer chofer = viaje.getChofer();
        if (chofer == null) {
            ps.setNull(4, java.sql.Types.VARCHAR);
        } else {
            ps.setString(4, chofer.getCodigo());
        }
        ps.setBigDecimal(5, viaje.getTarifa());
        ps.setBigDecimal(6, viaje.getComisionApp());
        ps.setDouble(7, viaje.getDistanciaKm());

        return ps.executeUpdate() == 1;
    }
}

    public int actualizar(Viajes viaje) throws SQLException {
    String sql = """
            UPDATE viajes
            SET origen_id = ?,
                destino_id = ?,
                pasajero_codigo = ?,
                distancia_km = ?
            WHERE id = ?
            """;

    try (Connection cn = ConexionBD.obtener();
         PreparedStatement ps = cn.prepareStatement(sql)) {

        ps.setInt(1, viaje.getOrigen().getIdUbicacion());
        ps.setInt(2, viaje.getDestino().getIdUbicacion());
        ps.setString(3, viaje.getPasajero().getCodigo());
        ps.setDouble(4, viaje.getDistanciaKm());
        ps.setInt(5, viaje.getId());

        return ps.executeUpdate();
    }
}

    public int eliminar(int id) throws SQLException {
    String sql = "DELETE FROM viajes WHERE id = ?";

    try (Connection cn = ConexionBD.obtener();
         PreparedStatement ps = cn.prepareStatement(sql)) {

        ps.setInt(1, id);
        return ps.executeUpdate();
    }
}

    public void cambiarEstado(int id, EstadoViaje destino) throws SQLException {
        try (Connection cn = ConexionBD.obtener()) {
            cn.setAutoCommit(false);
            try {
                EstadoViaje actual;
                String codigoChofer;

                try (PreparedStatement ps = cn.prepareStatement(
                        "SELECT estado, chofer_codigo FROM viajes WHERE id = ? FOR UPDATE")) {
                    ps.setInt(1, id);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("El viaje ya no existe.");
                        }

                        actual = EstadoViaje.valueOf(rs.getString("estado"));
                        codigoChofer = rs.getString("chofer_codigo");
                    }
                }

                if (!actual.puedePasarA(destino)) {
                    throw new IllegalStateException(
                            "No se puede pasar de " + actual + " a " + destino + ".");
                }

                try (PreparedStatement ps = cn.prepareStatement(
                        "UPDATE viajes SET estado = ? WHERE id = ?")) {
                    ps.setString(1, destino.name());
                    ps.setInt(2, id);
                    ps.executeUpdate();
                }

                boolean liberaChofer = destino == EstadoViaje.FINALIZADO
                        || destino == EstadoViaje.CANCELADO;
                if (liberaChofer && codigoChofer != null) {
                    try (PreparedStatement ps = cn.prepareStatement(
                            "UPDATE chofer SET disponible = TRUE WHERE codigo = ?")) {
                        ps.setString(1, codigoChofer);
                        ps.executeUpdate();
                    }
                }

                if (destino == EstadoViaje.CANCELADO) {
                    try (PreparedStatement ps = cn.prepareStatement("""
                            UPDATE oferta SET estado = ?
                            WHERE viaje_id = ? AND estado = ?
                            """)) {
                        ps.setString(1, EstadoOferta.IGNORADA.name());
                        ps.setInt(2, id);
                        ps.setString(3, EstadoOferta.PENDIENTE.name());
                        ps.executeUpdate();
                    }
                }

                cn.commit();
            } catch (SQLException | RuntimeException ex) {
                cn.rollback();
                throw ex;
            }
        }
    }
}