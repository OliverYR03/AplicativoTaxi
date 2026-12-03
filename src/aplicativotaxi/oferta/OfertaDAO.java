package aplicativotaxi.oferta;

import aplicativotaxi.chofer.Chofer;
import aplicativotaxi.conexion.ConexionBD;
import aplicativotaxi.enums.EstadoOferta;
import aplicativotaxi.enums.EstadoViaje;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Jordan Arroyop
 */
public class OfertaDAO {

    static final String INSERTAR = """
            INSERT INTO oferta (viaje_id, chofer_codigo, monto)
            VALUES (?, ?, ?)
            """;

    static final String BLOQUEAR_VIAJE
            = "SELECT estado FROM viajes WHERE id = ? FOR UPDATE";

    static final String BLOQUEAR_CHOFER
            = "SELECT disponible FROM chofer WHERE codigo = ? FOR UPDATE";

    static final String BLOQUEAR_OFERTA = """
            SELECT viaje_id, chofer_codigo, estado
            FROM oferta WHERE id = ? FOR UPDATE
            """;

    static final String ESTADO_VIAJE
            = "UPDATE viajes SET estado = ? WHERE id = ?";

    static final String ESTADO_OFERTA
            = "UPDATE oferta SET estado = ? WHERE id = ?";

    static final String RECHAZAR_OTRAS = """
            UPDATE oferta SET estado = ?
            WHERE viaje_id = ? AND id <> ? AND estado = ?
            """;

    static final String ASIGNAR_CHOFER = """
            UPDATE viajes
            SET chofer_codigo = ?, estado = ?, tarifa = ?, comision_app = ?
            WHERE id = ?
            """;

    static final String OCUPAR_CHOFER
            = "UPDATE chofer SET disponible = FALSE WHERE codigo = ?";

    public List<Oferta> listar() throws SQLException {
        List<Oferta> lista = new ArrayList<>();

        try (Connection cn = ConexionBD.obtener();
                PreparedStatement ps = cn.prepareStatement("""
                     SELECT o.id, o.viaje_id, o.monto, o.estado, o.fecha,
                            c.codigo AS chofer_codigo,
                            u.nombres, u.apellidos, u.telefono, u.correo,
                            c.disponible, c.calificacion
                     FROM oferta o
                     INNER JOIN chofer c ON c.codigo = o.chofer_codigo
                     INNER JOIN usuario u ON u.codigo = c.codigo
                     ORDER BY o.id
                     """);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Chofer chofer = new Chofer(
                        rs.getString("chofer_codigo"),
                        rs.getString("nombres"),
                        rs.getString("apellidos"),
                        rs.getString("telefono"),
                        rs.getString("correo"),
                        "",
                        rs.getBoolean("disponible"),
                        rs.getObject("calificacion", Double.class));

                lista.add(new Oferta(
                    rs.getInt("id"),
                    rs.getInt("viaje_id"),
                    chofer,
                    rs.getBigDecimal("monto"),
                    EstadoOferta.valueOf(rs.getString("estado")),
                    rs.getObject("fecha", LocalDateTime.class)
                 ));
            }
        }
        return lista;
    }

    // Crear oferta: inserta la oferta y deja el viaje en OFERTADO (una sola transacción)
    public boolean registrar(Oferta oferta) throws SQLException {
        try (Connection cn = ConexionBD.obtener()) {
            cn.setAutoCommit(false);
            try {
                EstadoViaje estado = estadoViaje(cn, oferta.getViajeId());
                if (estado != EstadoViaje.PENDIENTE && estado != EstadoViaje.OFERTADO) {
                    throw new IllegalArgumentException(
                            "Solo se puede ofertar a un viaje PENDIENTE u OFERTADO.");
                }
                if (!choferDisponible(cn, oferta.getChofer().getCodigo())) {
                    throw new IllegalArgumentException("El chofer no está disponible.");
                }

                try (PreparedStatement ps = cn.prepareStatement(INSERTAR)) {
                    ps.setInt(1, oferta.getViajeId());
                    ps.setString(2, oferta.getChofer().getCodigo());
                    ps.setBigDecimal(3, oferta.getMonto());
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = cn.prepareStatement(ESTADO_VIAJE)) {
                    ps.setString(1, EstadoViaje.OFERTADO.name());
                    ps.setInt(2, oferta.getViajeId());
                    ps.executeUpdate();
                }

                cn.commit();
                return true;
            } catch (SQLException ex) {
                cn.rollback();
                if (ex.getErrorCode() == 1062) {
                    return false;
                }
                throw ex;
            } catch (RuntimeException ex) {
                cn.rollback();
                throw ex;
            }
        }
    }

    // Asignar chofer: acepta la oferta, rechaza las demás del viaje,
    // pasa el viaje a ACEPTADO y deja al chofer no disponible (una sola transacción)
    public void aceptar(int ofertaId, BigDecimal tarifa, BigDecimal comision)
            throws SQLException {
        try (Connection cn = ConexionBD.obtener()) {
            cn.setAutoCommit(false);
            try {
                int viajeId;
                String codigoChofer;

                try (PreparedStatement ps = cn.prepareStatement(BLOQUEAR_OFERTA)) {
                    ps.setInt(1, ofertaId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("La oferta ya no existe.");
                        }
                        if (EstadoOferta.valueOf(rs.getString("estado"))
                                != EstadoOferta.PENDIENTE) {
                            throw new IllegalArgumentException(
                                    "Solo se puede aceptar una oferta PENDIENTE.");
                        }
                        viajeId = rs.getInt("viaje_id");
                        codigoChofer = rs.getString("chofer_codigo");
                    }
                }

                if (estadoViaje(cn, viajeId) != EstadoViaje.OFERTADO) {
                    throw new IllegalArgumentException(
                            "El viaje ya no está en estado OFERTADO.");
                }
                if (!choferDisponible(cn, codigoChofer)) {
                    throw new IllegalArgumentException(
                            "El chofer ya no está disponible.");
                }

                try (PreparedStatement ps = cn.prepareStatement(ESTADO_OFERTA)) {
                    ps.setString(1, EstadoOferta.ACEPTADA.name());
                    ps.setInt(2, ofertaId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = cn.prepareStatement(RECHAZAR_OTRAS)) {
                    ps.setString(1, EstadoOferta.RECHAZADA.name());
                    ps.setInt(2, viajeId);
                    ps.setInt(3, ofertaId);
                    ps.setString(4, EstadoOferta.PENDIENTE.name());
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = cn.prepareStatement(ASIGNAR_CHOFER)) {
                    ps.setString(1, codigoChofer);
                    ps.setString(2, EstadoViaje.ACEPTADO.name());
                    ps.setBigDecimal(3, tarifa);
                    ps.setBigDecimal(4, comision);
                    ps.setInt(5, viajeId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = cn.prepareStatement(OCUPAR_CHOFER)) {
                    ps.setString(1, codigoChofer);
                    ps.executeUpdate();
                }

                cn.commit();
            } catch (SQLException | RuntimeException ex) {
                cn.rollback();
                throw ex;
            }
        }
    }

    private EstadoViaje estadoViaje(Connection cn, int viajeId) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(BLOQUEAR_VIAJE)) {
            ps.setInt(1, viajeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("El viaje ya no existe.");
                }
                return EstadoViaje.valueOf(rs.getString("estado"));
            }
        }
    }

    private boolean choferDisponible(Connection cn, String codigo) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(BLOQUEAR_CHOFER)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("El chofer no existe.");
                }
                return rs.getBoolean("disponible");
            }
        }
    }
}