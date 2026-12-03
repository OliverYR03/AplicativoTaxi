package aplicativotaxi.viajes;

import aplicativotaxi.chofer.Chofer;
import aplicativotaxi.conexion.ConexionBD;
import aplicativotaxi.enums.EstadoViaje;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.sql.SQLException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Locale;
import java.util.Objects;
import java.util.SequencedCollection;

/**
 *
 * @author Oliver Cavsa
 */
public class ViajesServicio implements IViajeServicio{
    
    private final ArrayList<Viajes> viajes = new ArrayList<>();
    private final ViajesDAO dao = new ViajesDAO();
    private final Path archivo = Path.of("datos",  "viajes.txt");

    public ViajesServicio() {
    try {
        viajes.addAll(dao.listar());
    } catch (SQLException ex) {
        throw new IllegalStateException(
                "No se pudieron cargar los viajes desde MySQL.", ex);
    }
}
    private void sincronizarDesdeMySQL() throws SQLException, IOException {
        List<Viajes> lista = dao.listar();

        viajes.clear();
        viajes.addAll(lista);
        guardarTxt(lista);
    }
    
    private void guardarTxt(List<Viajes> lista) throws IOException {
    Path carpeta = archivo.getParent();
    Files.createDirectories(carpeta);
    Path temporal = Files.createTempFile(carpeta, "viajes-", ".tmp");

    try {
        List<String> lineas = new ArrayList<>();

        lineas.add("id;origen_id;destino_id;pasajero_codigo;chofer_codigo;"
                + "estado;fecha_hora;tarifa;comision_app;distancia_km");

        for (Viajes viaje : lista) {
            Chofer chofer = viaje.getChofer();

            lineas.add(String.join(";",
                    Integer.toString(viaje.getId()),
                    Integer.toString(viaje.getOrigen().getIdUbicacion()),
                    Integer.toString(viaje.getDestino().getIdUbicacion()),
                    viaje.getPasajero().getCodigo(),
                    chofer == null ? "" : chofer.getCodigo(),
                    viaje.getEstado().name(),
                    viaje.getFechaHora().toString(),
                    Objects.toString(viaje.getTarifa(), ""),
                    Objects.toString(viaje.getComisionApp(), ""),
                    Double.toString(viaje.getDistanciaKm())
            ));
        }

        Files.write(temporal, lineas, StandardCharsets.UTF_8);

        try {
            Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException ex) {
            Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING);
        }
    } finally {
        Files.deleteIfExists(temporal);
    }
}
    
    
    private void importarTxtUnaVez() throws SQLException, IOException {
        try (Connection cn = ConexionBD.obtener()) {
            cn.setAutoCommit(false);
            try {
                boolean completada;
                try (PreparedStatement ps = cn.prepareStatement("""
                        SELECT completada FROM control_importacion_tabla_viajes
                        WHERE id = 1 FOR UPDATE
                        """);
                     ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Ejecute viajes_mysql.sql para preparar la importación");
                    }
                    completada = rs.getBoolean("completada");
                }

                if (!completada) {
                    importarTxt(cn);
                    try (PreparedStatement ps = cn.prepareStatement("""
                            UPDATE control_importacion_usuario_pasajero SET completada = TRUE WHERE id = 1
                            """)) {
                        ps.executeUpdate();
                    }
                }
                cn.commit();
            } catch (SQLException | IOException ex) {
                try {
                    cn.rollback();
                } catch (SQLException errorRollback) {
                    ex.addSuppressed(errorRollback);
                }
                throw ex;
            }
        }
    }
    
    private void importarTxt(Connection cn) throws SQLException, IOException {
        if (Files.notExists(archivo)) {
            return;
        }

        try (PreparedStatement ps = cn.prepareStatement(
                ViajesDAO.INSERTAR + " ON DUPLICATE KEY UPDATE codigo = codigo")) {
            int numero = 0;
            for (String linea : Files.readAllLines(archivo, StandardCharsets.UTF_8)) {
                numero++;
                if (linea.isBlank()) {
                    continue;
                }

                String[] datos = linea.split(";", -1);
                if ((datos.length != 5 && datos.length != 6)
                        || datos[0].isBlank() || datos[1].isBlank() || datos[2].isBlank()
                        || datos[3].isBlank() || datos[4].isBlank()) {
                    throw new IOException("Formato de pasajero inválido en la línea " + numero);
                }

                ps.setString(1, datos[0].strip());
                ps.setString(2, datos[1]);
                ps.setString(3, datos[2]);
                ps.setString(4, datos[3]);
                ps.setString(5, datos[4]);
                ps.setString(6, datos.length == 6 ? datos[5] : "");
                ps.executeUpdate();
            }
        }
    }
    
    
    private void refrescarTrasCambio() {
        try {
            sincronizarDesdeMySQL();
        } catch (SQLException | IOException ex) {
            throw new IllegalStateException("El cambio se guardó en MySQL, pero falló la sincronización", ex);
        }
    }
    
    private void validarEditable(int id) {
        Viajes actual = buscar(id);
        if (actual == null) {
            throw new IllegalStateException("El viaje no existe.");
        }
        EstadoViaje estado = actual.getEstado();
        if (estado != EstadoViaje.PENDIENTE && estado != EstadoViaje.OFERTADO) {
            throw new IllegalStateException(
                    "Solo se puede modificar o eliminar un viaje PENDIENTE u OFERTADO.");
        }
    }

    @Override
    public void cambiarEstado(int idViaje, EstadoViaje nuevoEstado) {
        try {
            dao.cambiarEstado(idViaje, nuevoEstado);
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo cambiar el estado del viaje", ex);
        }
        refrescarTrasCambio();
    }
    
    @Override
    public boolean registrar(Viajes viaje) {
        try {
            if (!dao.registrar(viaje)) {
                return false;
            }
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                return false;
            }
            throw new IllegalStateException("No se pudo registrar el pasajero", ex);
        }
        refrescarTrasCambio();
        return true;
    }

    @Override
    public Viajes buscar(int id) {
        for (Viajes p : viajes) {
            if (p.getId() == (id)) {
                return p;
            }
        }
        return null;
    }

    @Override
    public boolean actualizar(Viajes viaje) {
       int filas;
        try {
            filas = dao.actualizar(viaje);
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo actualizar el viaje", ex);
        }
        if (filas > 0) {
            refrescarTrasCambio();
        }
        return filas > 0;
    }

    @Override
    public boolean eliminarId(int id) {
         int filas;
        try {
            filas = dao.eliminar(id);
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo eliminar el viaje", ex);
        }
        if (filas > 0) {
            refrescarTrasCambio();
        }
        return filas > 0;
    }

    @Override
    public List<Viajes> listar() {
        return new ArrayList<>(viajes);
    }

    @Override
    public List<Viajes> recorrerConIterator() {
         List<Viajes> resultado = new ArrayList<>();
        Iterator<Viajes> it = viajes.iterator();
        while (it.hasNext()) {
            resultado.add(it.next());
        }
        return resultado;
    }

    @Override
    public List<Viajes> buscarPorNombres(String texto) {
        String filtro = texto == null ? ""
                : texto.trim().toLowerCase(Locale.ROOT);
        List<Viajes> resultado = new ArrayList<>();
        for (Viajes p : viajes) {
            if (p.getOrigen().getDireccion().toLowerCase(Locale.ROOT).contains(filtro)) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    @Override
    public List<Viajes> ordenarPorDestino(boolean ascendente) {
       List<Viajes> resultado = listar();
         resultado.sort(Comparator.comparing(
                p -> p.getDestino().getDireccion(),
                String.CASE_INSENSITIVE_ORDER));
        return resultado;
    }

    @Override
    public List<Viajes> ordenarPorOrigen() {
         List<Viajes> resultado = listar();
        resultado.sort(Comparator.comparing(
                p -> p.getOrigen().getDireccion(),
                String.CASE_INSENSITIVE_ORDER));
        return resultado;
    }

    @Override
    public Viajes obtenerPrimero() {
        SequencedCollection<Viajes> secuencia = viajes;
        return secuencia.isEmpty() ? null : secuencia.getFirst();
    }

    @Override
    public Viajes obtenerUltimo() {
         SequencedCollection<Viajes> secuencia = viajes;
        return secuencia.isEmpty() ? null : secuencia.getLast();
    }

    @Override
    public List<Viajes> obtenerInvertidos() {
        SequencedCollection<Viajes> secuencia = viajes;
        return new ArrayList<>(secuencia.reversed());
    }

    @Override
    public void recargar() {
        try {
            sincronizarDesdeMySQL();
        } catch (SQLException | IOException ex) {
            throw new IllegalStateException("No se pudieron recargar los viajes", ex);
        }
    }

    
}
