package aplicativotaxi.oferta;

import aplicativotaxi.conexion.ConexionBD;
import aplicativotaxi.enums.EstadoOferta;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.Objects;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;


public class OfertaServicio implements IOfertaServicio {

    private static final BigDecimal PORCENTAJE_COMISION = new BigDecimal("0.10");

    private final ArrayList<Oferta> ofertas = new ArrayList<>();
    private final OfertaDAO dao = new OfertaDAO();
    private final Path archivo = Path.of("datos", "ofertas.txt");
    private static final String ENCABEZADO = "id;viaje_id;chofer_codigo;monto;estado;fecha";

    public OfertaServicio() {
        try {
            importarTxtUnaVez();
            sincronizarDesdeMySQL();
        } catch (SQLException | IOException ex) {
            throw new IllegalStateException(
                    "No se pudieron cargar las ofertas: " + ex.getMessage(), ex);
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
                        SELECT completada FROM control_importacion_tabla_oferta
                        WHERE id = 1 FOR UPDATE
                        """); var resultado = consulta.executeQuery()) {
                    if (!resultado.next()) {
                        throw new SQLException("Inicializa el control de importación de ofertas.");
                    }
                    completada = resultado.getBoolean("completada");
                }

                if (!completada && importarTxt(cn)) {
                    try (var actualizar = cn.prepareStatement("""
                            UPDATE control_importacion_tabla_oferta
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
             var buscar = cn.prepareStatement("SELECT id FROM oferta WHERE id = ?");
             var insertar = cn.prepareStatement("""
                     INSERT INTO oferta (id, viaje_id, chofer_codigo, monto, estado, fecha)
                     VALUES (?, ?, ?, ?, ?, ?)
                     """)) {
            String encabezado = lector.readLine();
            if (encabezado == null || !ENCABEZADO.equals(encabezado.replaceFirst("^\uFEFF", ""))) {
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
                    if (campos.length != 6) {
                        throw new IllegalArgumentException("Se esperaban seis columnas.");
                    }
                    int id = Integer.parseInt(campos[0].strip());
                    int viajeId = Integer.parseInt(campos[1].strip());
                    BigDecimal monto = new BigDecimal(campos[3].strip());
                    if (id <= 0 || viajeId <= 0 || monto.signum() <= 0 || campos[2].isBlank()) {
                        throw new IllegalArgumentException("Verifica los IDs, el chofer y el monto.");
                    }
                    hayFilas = true;
                    buscar.setInt(1, id);
                    try (var resultado = buscar.executeQuery()) {
                        if (resultado.next()) {
                            continue;
                        }
                    }

                    insertar.setInt(1, id);
                    insertar.setInt(2, viajeId);
                    insertar.setString(3, campos[2].strip());
                    insertar.setBigDecimal(4, monto);
                    insertar.setString(5, EstadoOferta.valueOf(campos[4].strip()).name());
                    LocalDateTime fecha = campos[5].isBlank() ? null
                            : LocalDateTime.parse(campos[5].strip().replace(' ', 'T'));
                    insertar.setObject(6, fecha);
                    insertar.executeUpdate();
                } catch (SQLException | RuntimeException ex) {
                    throw new IOException(archivo + ", línea " + numero + ": " + ex.getMessage(), ex);
                }
            }
            return hayFilas;
        }
    }

    private void guardarTxt(List<Oferta> datos) throws IOException {
        Files.createDirectories(archivo.getParent());
        Path temporal = Files.createTempFile(archivo.getParent(), "ofertas-", ".tmp");
        try {
            try (var salida = Files.newBufferedWriter(temporal, StandardCharsets.UTF_8)) {
                salida.write(ENCABEZADO);
                salida.newLine();

                for (Oferta oferta : datos) {
                    salida.write(String.join(";",
                            Integer.toString(oferta.getId()),
                            Integer.toString(oferta.getViajeId()),
                            oferta.getChofer().getCodigo(),
                            oferta.getMonto().toPlainString(),
                            oferta.getEstado().name(),
                            Objects.toString(oferta.getFecha(), "")));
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

    private void sincronizarDesdeMySQL() throws SQLException, IOException {
        List<Oferta> datos = dao.listar();
        ofertas.clear();
        ofertas.addAll(datos);
        guardarTxt(datos);
    }

    private void refrescarTrasCambio() {
        try {
            sincronizarDesdeMySQL();
        } catch (SQLException | IOException ex) {
            throw new IllegalStateException(
                    "El cambio se guardó en MySQL, pero falló la sincronización del TXT.", ex);
        }
    }

    @Override
    public boolean registrar(Oferta oferta) {
        try {
            if (!dao.registrar(oferta)) {
                return false;
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo registrar la oferta", ex);
        }
        refrescarTrasCambio();
        return true;
    }

    @Override
    public void aceptar(int idOferta) {
        Oferta oferta = buscar(idOferta);
        if (oferta == null) {
            throw new IllegalArgumentException("La oferta no existe.");
        }

        BigDecimal tarifa = oferta.getMonto().setScale(2, RoundingMode.HALF_UP);
        BigDecimal comision = tarifa.multiply(PORCENTAJE_COMISION)
                .setScale(2, RoundingMode.HALF_UP);

        try {
            dao.aceptar(idOferta, tarifa, comision);
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo aceptar la oferta", ex);
        }
        refrescarTrasCambio();
    }

    @Override
    public Oferta buscar(int id) {
        for (Oferta o : ofertas) {
            if (o.getId() == id) {
                return o;
            }
        }
        return null;
    }

    @Override
    public List<Oferta> listar() {
        return new ArrayList<>(ofertas);
    }

    @Override
    public List<Oferta> listarPorViaje(int viajeId) {
        try {
            return dao.listar().stream()
                    .filter(oferta -> oferta.getViajeId() == viajeId)
                    .sorted(Comparator.comparing(Oferta::getMonto))
                    .toList();
        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "No se pudieron cargar las ofertas del viaje #" + viajeId, ex);
        }
    }
}
