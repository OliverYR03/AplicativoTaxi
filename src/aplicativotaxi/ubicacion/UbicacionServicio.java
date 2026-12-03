package aplicativotaxi.ubicacion;

import aplicativotaxi.conexion.ConexionBD;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.StandardCopyOption;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Comparator;
import java.util.Objects;

public class UbicacionServicio implements IUbicacionServicio {
    private static final String ENCABEZADO = "id_ubicacion;direccion;referencia";

    private final UbicacionDAO dao = new UbicacionDAO();
    private final Path archivo = Path.of("datos", "ubicaciones.txt");

    public UbicacionServicio() {
        try {
            importarTxtUnaVez();
            guardarTxt(dao.listar());
        } catch (SQLException | IOException ex) {
            throw new IllegalStateException(
                    "No se pudieron sincronizar las ubicaciones: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Ubicacion> listar() {
        try {
            return dao.listar();
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudieron listar las ubicaciones.", ex);
        }
    }

    private void importarTxtUnaVez() throws SQLException, IOException {
        if (Files.notExists(archivo) || Files.size(archivo) == 0) {
            return;
        }

        try (Connection cn = ConexionBD.obtener()) {
            cn.setAutoCommit(false);
            try {
                boolean completada;
                try (var consulta = cn.prepareStatement("""
                        SELECT completada FROM control_importacion_tabla_ubicacion
                        WHERE id = 1 FOR UPDATE
                        """); var resultado = consulta.executeQuery()) {
                    if (!resultado.next()) {
                        throw new SQLException("Inicializa el control de importación de ubicaciones.");
                    }
                    completada = resultado.getBoolean("completada");
                }

                if (!completada && importarTxt(cn)) {
                    try (var actualizar = cn.prepareStatement("""
                            UPDATE control_importacion_tabla_ubicacion
                            SET completada = TRUE WHERE id = 1
                            """)) {
                        actualizar.executeUpdate();
                    }
                }
                cn.commit();
            } catch (SQLException | IOException | RuntimeException ex) {
                try {
                    cn.rollback();
                } catch (SQLException errorRollback) {
                    ex.addSuppressed(errorRollback);
                }
                throw ex;
            }
        }
    }

    private boolean importarTxt(Connection cn) throws SQLException, IOException {
        try (var lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8);
             var insertar = cn.prepareStatement("""
                     INSERT INTO ubicacion (id_ubicacion, direccion, referencia)
                     VALUES (?, ?, ?)
                     ON DUPLICATE KEY UPDATE id_ubicacion = id_ubicacion
                     """)) {
            String encabezado = lector.readLine();
            if (encabezado == null
                    || !ENCABEZADO.equals(encabezado.replaceFirst("^\uFEFF", ""))) {
                throw new IOException("Encabezado incorrecto en " + archivo);
            }

            boolean hayFilas = false;
            int numero = 1;
            String linea;
            while ((linea = lector.readLine()) != null) {
                numero++;
                if (linea.isBlank()) {
                    continue;
                }
                String[] campos = linea.split(";", -1);
                try {
                    if (campos.length != 3 || campos[1].isBlank()) {
                        throw new IllegalArgumentException("Se esperaba ID, dirección y referencia.");
                    }
                    int id = Integer.parseInt(campos[0].strip());
                    if (id <= 0) {
                        throw new IllegalArgumentException("El ID debe ser positivo.");
                    }
                    insertar.setInt(1, id);
                    insertar.setString(2, campos[1]);
                    insertar.setString(3, campos[2].isBlank() ? null : campos[2]);
                    insertar.executeUpdate();
                    hayFilas = true;
                } catch (SQLException | RuntimeException ex) {
                    throw new IOException(archivo + ", línea " + numero + ": " + ex.getMessage(), ex);
                }
            }
            return hayFilas;
        }
    }

    private void guardarTxt(List<Ubicacion> ubicaciones) throws IOException {
        Path carpeta = archivo.getParent();
        Files.createDirectories(carpeta);
        Path temporal = Files.createTempFile(carpeta, "ubicaciones-", ".tmp");
        try {
            try (var salida = Files.newBufferedWriter(temporal, StandardCharsets.UTF_8)) {
                salida.write(ENCABEZADO);
                salida.newLine();
                for (Ubicacion ubicacion : ubicaciones.stream()
                        .sorted(Comparator.comparingInt(Ubicacion::getIdUbicacion))
                        .toList()) {
                    salida.write(String.join(";",
                            Integer.toString(ubicacion.getIdUbicacion()),
                            campoTxt(ubicacion.getDireccion()),
                            campoTxt(ubicacion.getReferencia())));
                    salida.newLine();
                }
            }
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

    private String campoTxt(String valor) throws IOException {
        String campo = Objects.toString(valor, "");
        if (campo.contains(";") || campo.contains("\n") || campo.contains("\r")) {
            throw new IOException("Una ubicación contiene separadores incompatibles con el TXT.");
        }
        return campo;
    }
}
