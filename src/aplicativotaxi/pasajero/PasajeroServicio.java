package aplicativotaxi.pasajero;

import aplicativotaxi.conexion.ConexionBD;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.SequencedCollection;

public class PasajeroServicio implements IPasajeroServicio {


    private final ArrayList<Pasajero> pasajeros = new ArrayList<>();
    private final PasajeroDAO dao = new PasajeroDAO();
    private final Path archivo = Path.of("datos", "pasajeros.txt");

    public PasajeroServicio() {
        try {
            importarTxtUnaVez();
            sincronizarDesdeMySQL();
        } catch (SQLException | IOException ex) {
            throw new IllegalStateException("No se pudo iniciar el servicio de pasajeros: "
                    + ex.getMessage(), ex);
        }
    }

    private void importarTxtUnaVez() throws SQLException, IOException {
        try (Connection cn = ConexionBD.obtener()) {
            cn.setAutoCommit(false);
            try {
                boolean completada;
                try (PreparedStatement ps = cn.prepareStatement("""
                        SELECT completada FROM control_importacion_usuario_pasajero
                        WHERE id = 1 FOR UPDATE
                        """);
                     ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Ejecute pasajeros_mysql.sql para preparar la importación");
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
                PasajeroDAO.INSERTAR + " ON DUPLICATE KEY UPDATE codigo = codigo")) {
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

    private void sincronizarDesdeMySQL() throws SQLException, IOException {
        List<Pasajero> lista = dao.listar();

        pasajeros.clear();
        pasajeros.addAll(lista);
        guardarTxt(lista);
    }

    private void guardarTxt(List<Pasajero> lista) throws IOException {
        Files.createDirectories(archivo.getParent());
        Path temporal = Files.createTempFile(archivo.getParent(), "pasajeros-", ".tmp");
        try {
            List<String> lineas = new ArrayList<>();
            for (Pasajero p : lista) {
                lineas.add(String.join(";", p.getCodigo(), p.getNombres(), p.getApellidos(),
                        p.getTelefono(), p.getCorreo()));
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

    private void refrescarTrasCambio() {
        try {
            sincronizarDesdeMySQL();
        } catch (SQLException | IOException ex) {
            throw new IllegalStateException("El cambio se guardó en MySQL, pero falló la sincronización", ex);
        }
    }

    @Override
    public boolean registrar(Pasajero p) {
        try {
            if (!dao.registrar(p)) {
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
    public Pasajero buscar(String codigo) {
        for (Pasajero p : pasajeros) {
            if (p.getCodigo().equalsIgnoreCase(codigo)) {
                return p;
            }
        }
        return null;
    }

    @Override
    public boolean actualizar(Pasajero p) {
        int filas;
        try {
            filas = dao.actualizar(p);
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo actualizar el pasajero", ex);
        }
        if (filas > 0) {
            refrescarTrasCambio();
        }
        return filas > 0;
    }

    @Override
    public boolean eliminar(String codigo) {
        int filas;
        try {
            filas = dao.eliminar(codigo);
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo eliminar el pasajero", ex);
        }
        if (filas > 0) {
            refrescarTrasCambio();
        }
        return filas > 0;
    }

        @Override
    public List<Pasajero> listar() {
        return new ArrayList<>(pasajeros);
    }

    @Override
    public List<Pasajero> recorrerConIterator() {
        List<Pasajero> resultado = new ArrayList<>();
        Iterator<Pasajero> it = pasajeros.iterator();
        while (it.hasNext()) {
            resultado.add(it.next());
        }
        return resultado;
    }

    @Override
    public List<Pasajero> buscarPorNombres(String texto) {
        String filtro = texto == null ? ""
                : texto.trim().toLowerCase(Locale.ROOT);
        List<Pasajero> resultado = new ArrayList<>();
        for (Pasajero p : pasajeros) {
            if (p.getNombres().toLowerCase(Locale.ROOT).contains(filtro)) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    @Override
    public List<Pasajero> ordenarPorApellidos(boolean ascendente) {
        List<Pasajero> resultado = listar();
         resultado.sort(Comparator.comparing(
                p -> p.getApellidos(),
                String.CASE_INSENSITIVE_ORDER));
        return resultado;
    }

    @Override
    public List<Pasajero> ordenarPorNombre() {
        List<Pasajero> resultado = listar();
        resultado.sort(Comparator.comparing(
                p -> p.getNombres(),
                String.CASE_INSENSITIVE_ORDER));
        return resultado;
    }

    
    
    
    @Override
    public Pasajero obtenerPrimero() {
        SequencedCollection<Pasajero> secuencia = pasajeros;
        return secuencia.isEmpty() ? null : secuencia.getFirst();
    }

    @Override
    public Pasajero obtenerUltimo() {
        SequencedCollection<Pasajero> secuencia = pasajeros;
        return secuencia.isEmpty() ? null : secuencia.getLast();
    }

    @Override
    public List<Pasajero> obtenerInvertidos() {
        SequencedCollection<Pasajero> secuencia = pasajeros;
        return new ArrayList<>(secuencia.reversed());
    }
    
}
