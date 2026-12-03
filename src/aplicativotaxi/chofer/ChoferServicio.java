package aplicativotaxi.chofer;

import aplicativotaxi.conexion.ConexionBD;
import aplicativotaxi.enums.TipoVehiculo;
import java.util.Arrays;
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

/**
 *
 * @author Jordan Arroyop
 */
public class ChoferServicio implements IChoferServicio {

    private final ArrayList<Chofer> choferes = new ArrayList<>();
    private final ChoferDAO dao = new ChoferDAO();
    private final Path archivo = Path.of("datos", "choferes.txt");

    public ChoferServicio() {
        try {
            importarTxtUnaVez();
            sincronizarDesdeMySQL();
        } catch (SQLException | IOException ex) {
            throw new IllegalStateException("No se pudo iniciar el servicio de choferes: "
                    + ex.getMessage(), ex);
        }
    }

    private void importarTxtUnaVez() throws SQLException, IOException {
        try (Connection cn = ConexionBD.obtener()) {
            cn.setAutoCommit(false);
            try {
                boolean completada;
                try (PreparedStatement ps = cn.prepareStatement("""
                        SELECT completada FROM control_importacion_usuario_chofer
                        WHERE id = 1 FOR UPDATE
                        """); ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Ejecute choferes_mysql.sql para preparar la importación");
                    }
                    completada = rs.getBoolean("completada");
                }

                if (!completada && Files.exists(archivo) && Files.size(archivo) > 0) {
                    importarTxt(cn);
                    try (PreparedStatement ps = cn.prepareStatement("""
                            UPDATE control_importacion_usuario_chofer SET completada = TRUE WHERE id = 1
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
        String insertarDetalle = """
                INSERT INTO chofer (codigo, disponible, calificacion)
                SELECT u.codigo, ?, ?
                FROM usuario u WHERE u.codigo = ? AND u.rol = 'CHOFER'
                ON DUPLICATE KEY UPDATE codigo = chofer.codigo
                """;

        String insertarVehiculo = """
                INSERT INTO vehiculo (placa, chofer_codigo, marca, modelo, color, tipo)
                SELECT ?, ?, ?, ?, ?, ?
                WHERE NOT EXISTS (SELECT 1 FROM vehiculo WHERE chofer_codigo = ?)
                """;

        try (PreparedStatement usuario = cn.prepareStatement(
                     ChoferDAO.INSERTAR + " ON DUPLICATE KEY UPDATE codigo = codigo");
             PreparedStatement detalle = cn.prepareStatement(insertarDetalle);
             PreparedStatement vehiculo = cn.prepareStatement(insertarVehiculo)) {
            int numero = 0;
            for (String linea : Files.readAllLines(archivo, StandardCharsets.UTF_8)) {
                numero++;
                if (linea.isBlank()) {
                    continue;
                }

                String[] datos = linea.split(";", -1);
                if ((datos.length != 7 && datos.length != 12) || datos[0].isBlank() || datos[1].isBlank()
                        || datos[2].isBlank() || datos[3].isBlank() || datos[4].isBlank()) {
                    throw new IOException("Formato de chofer inválido en la línea " + numero);
                }

                String textoDisponible = datos[5].strip();
                if (!textoDisponible.equalsIgnoreCase("true")
                        && !textoDisponible.equalsIgnoreCase("false")) {
                    throw new IOException("Disponibilidad inválida en la línea " + numero);
                }

                Double calificacion;
                try {
                    calificacion = datos[6].isBlank() ? null : Double.valueOf(datos[6].strip());
                } catch (NumberFormatException ex) {
                    throw new IOException("Calificación inválida en la línea " + numero, ex);
                }
                if (calificacion != null && !Double.isFinite(calificacion)) {
                    throw new IOException("Calificación inválida en la línea " + numero);
                }

                String codigo = datos[0].strip();
                usuario.setString(1, codigo);
                for (int campo = 1; campo <= 4; campo++) {
                    usuario.setString(campo + 1, datos[campo]);
                }
                usuario.setString(6, "");
                usuario.executeUpdate();

                detalle.setBoolean(1, Boolean.parseBoolean(textoDisponible));
                detalle.setObject(2, calificacion, java.sql.Types.DOUBLE);
                detalle.setString(3, codigo);
                detalle.executeUpdate();

                if (datos.length == 12 && Arrays.stream(datos, 7, 12).anyMatch(campo -> !campo.isBlank())) {
                    if (Arrays.stream(datos, 7, 12).anyMatch(String::isBlank)) {
                        throw new IOException("Vehículo incompleto en la línea " + numero);
                    }
                    try {
                        vehiculo.setString(1, datos[7].strip());
                        vehiculo.setString(2, codigo);
                        vehiculo.setString(3, datos[8].strip());
                        vehiculo.setString(4, datos[9].strip());
                        vehiculo.setString(5, datos[10].strip());
                        vehiculo.setString(6, TipoVehiculo.valueOf(datos[11].strip()).name());
                        vehiculo.setString(7, codigo);
                        vehiculo.executeUpdate();
                    } catch (SQLException | IllegalArgumentException ex) {
                        throw new IOException("No se pudo importar el vehículo en la línea "
                                + numero + ": " + ex.getMessage(), ex);
                    }
                }
            }
        }
    }

    private void sincronizarDesdeMySQL() throws SQLException, IOException {
        List<Chofer> lista = dao.listar();

        choferes.clear();
        choferes.addAll(lista);
        guardarTxt(lista);
    }

    private void guardarTxt(List<Chofer> lista) throws IOException {
        Path respaldo = archivo.resolveSibling("choferes.txt");
        Files.createDirectories(respaldo.getParent());
        Path temporal = Files.createTempFile(archivo.getParent(), "choferes-", ".tmp");
        try {
            List<String> lineas = new ArrayList<>();
            for (Chofer c : lista) {
                Double calificacion = c.getCalificacion();

                Vehiculo vehiculo = c.getVehiculo();
                String[] campos = {
                    c.getCodigo(),
                    c.getNombres(),
                    c.getApellidos(),
                    c.getTelefono(),
                    c.getCorreo(),
                    Boolean.toString(c.isDisponible()),
                    calificacion == null ? "" : calificacion.toString(),
                    vehiculo == null ? "" : vehiculo.getPlaca(),
                    vehiculo == null ? "" : vehiculo.getMarca(),
                    vehiculo == null ? "" : vehiculo.getModelo(),
                    vehiculo == null ? "" : vehiculo.getColor(),
                    vehiculo == null ? "" : vehiculo.getTipo().name()
                };
                for (String campo : campos) {
                    if (campo.contains(";") || campo.contains("\n") || campo.contains("\r")) {
                        throw new IOException("Dato con separadores en el chofer " + c.getCodigo());
                    }
                }
                lineas.add(String.join(";", campos));
            }
            Files.write(temporal, lineas, StandardCharsets.UTF_8);
            try {
                Files.move(temporal, respaldo, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temporal, respaldo, StandardCopyOption.REPLACE_EXISTING);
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
    public boolean registrar(Chofer c) {
        try {
            if (!dao.registrar(c)) {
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
    public Chofer buscar(String codigo) {
        for (Chofer c : choferes) {
            if (c.getCodigo().equalsIgnoreCase(codigo)) {
                return c;
            }
        }
        return null;
    }

    @Override
    public boolean actualizar(Chofer c) {
        int filas;
        try {
            filas = dao.actualizar(c);
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo actualizar el chofer", ex);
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
            throw new IllegalStateException("No se pudo eliminar el chofer", ex);
        }
        if (filas > 0) {
            refrescarTrasCambio();
        }
        return filas > 0;
    }

    @Override
    public List<Chofer> listar() {
        return new ArrayList<>(choferes);
    }

    @Override
    public List<Chofer> recorrerConIterator() {
        List<Chofer> resultado = new ArrayList<>();
        Iterator<Chofer> it = choferes.iterator();
        while (it.hasNext()) {
            resultado.add(it.next());
        }
        return resultado;
    }

    @Override
    public List<Chofer> buscarPorNombres(String texto) {
        String filtro = texto == null ? ""
                : texto.trim().toLowerCase(Locale.ROOT);
        List<Chofer> resultado = new ArrayList<>();
        for (Chofer c : choferes) {
            if (c.getNombres().toLowerCase(Locale.ROOT).contains(filtro)) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    @Override
    public List<Chofer> ordenarPorApellidos(boolean ascendente) {
        List<Chofer> resultado = listar();
        resultado.sort(Comparator.comparing(
                p -> p.getApellidos(),
                String.CASE_INSENSITIVE_ORDER));
        return resultado;
    }

    @Override
    public List<Chofer> ordenarPorNombre() {
        List<Chofer> resultado = listar();
        resultado.sort(Comparator.comparing(
                p -> p.getNombres(),
                String.CASE_INSENSITIVE_ORDER));
        return resultado;
    }

    @Override
    public Chofer obtenerPrimero() {
        SequencedCollection<Chofer> secuencia = choferes;
        return secuencia.isEmpty() ? null : secuencia.getFirst();
    }

    @Override
    public Chofer obtenerUltimo() {
        SequencedCollection<Chofer> secuencia = choferes;
        return secuencia.isEmpty() ? null : secuencia.getLast();
    }

    @Override
    public List<Chofer> obtenerInvertidos() {
        SequencedCollection<Chofer> secuencia = choferes;
        return new ArrayList<>(secuencia.reversed());
    }

    @Override
    public List<Chofer> buscarPorEstado(boolean disponible) {
        try {
            return dao.listar().stream()
                    .filter(chofer -> chofer.isDisponible() == disponible)
                    .toList();
        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "No se pudieron consultar los choferes por disponibilidad.", ex);
        }
    }
    @Override
    public List<Chofer> ordenarPorEstado(boolean disponible) {
        try {
            return dao.listar().stream()
                    .sorted(Comparator.comparing(
                            (Chofer chofer) -> chofer.isDisponible() != disponible))
                    .toList();
        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "No se pudieron ordenar los choferes por disponibilidad.", ex);
        }
    }
}
