package aplicativotaxi.viajes;

import aplicativotaxi.chofer.Chofer;
import aplicativotaxi.conexion.ConexionBD;
import aplicativotaxi.enums.EstadoViaje;
import aplicativotaxi.records.ResumenViajes;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.sql.SQLException;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.SequencedCollection;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 *
 * @author Oliver Cavsa
 */
public class ViajesServicio implements IViajeServicio{
    
    private final ArrayList<Viajes> viajes = new ArrayList<>();
    private final ViajesDAO dao = new ViajesDAO();
    private final Path archivo = Path.of("datos",  "viajes.txt");
    private static final Predicate<Viajes> ES_FINALIZADO
        = viaje -> viaje.getEstado() == EstadoViaje.FINALIZADO;

    public ViajesServicio() {
        try {
            importarTxtUnaVez();
            viajes.addAll(dao.listar());
        } catch (SQLException | IOException ex) {
            throw new IllegalStateException(
                    "No se pudieron cargar los viajes: " + ex.getMessage(), ex);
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

                if (!completada && Files.exists(archivo) && Files.size(archivo) > 0) {
                    importarTxt(cn);
                    try (PreparedStatement ps = cn.prepareStatement("""
                            UPDATE control_importacion_tabla_viajes SET completada = TRUE WHERE id = 1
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
        String encabezado = "id;origen_id;destino_id;pasajero_codigo;chofer_codigo;"
                + "estado;fecha_hora;tarifa;comision_app;distancia_km";
        String sql = """
                INSERT INTO viajes (id, origen_id, destino_id, pasajero_codigo,
                    chofer_codigo, estado, fecha_hora, tarifa, comision_app, distancia_km)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE id = id
                """;

        try (var lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8);
             PreparedStatement ps = cn.prepareStatement(sql)) {
            String primeraLinea = lector.readLine();
            if (primeraLinea == null || !encabezado.equals(primeraLinea.replaceFirst("^\uFEFF", ""))) {
                throw new IOException("Encabezado incorrecto en " + archivo);
            }

            int numero = 1;
            String linea;
            while ((linea = lector.readLine()) != null) {
                numero++;
                if (linea.isBlank()) {
                    continue;
                }

                String[] campos = linea.split(";", -1);
                try {
                    if (campos.length != 10) {
                        throw new IllegalArgumentException("Se esperaban 10 columnas.");
                    }
                    int id = Integer.parseInt(campos[0]);
                    if (id <= 0) {
                        throw new IllegalArgumentException("El ID debe ser positivo.");
                    }
                    ps.setInt(1, id);
                    ps.setLong(2, Long.parseLong(campos[1]));
                    ps.setLong(3, Long.parseLong(campos[2]));
                    ps.setString(4, campos[3].strip());
                    ps.setString(5, campos[4].isBlank() ? null : campos[4].strip());
                    ps.setString(6, EstadoViaje.valueOf(campos[5].strip()).name());
                    ps.setObject(7, LocalDateTime.parse(campos[6].strip().replace(' ', 'T')));
                    ps.setBigDecimal(8, decimalOpcional(campos[7]));
                    ps.setBigDecimal(9, decimalOpcional(campos[8]));
                    ps.setBigDecimal(10, new BigDecimal(campos[9].strip()));
                    ps.executeUpdate();
                } catch (SQLException | RuntimeException ex) {
                    throw new IOException(archivo + ", línea " + numero + ": "
                            + ex.getMessage(), ex);
                }
            }
        }
    }

    private BigDecimal decimalOpcional(String texto) {
        return texto.isBlank() ? null : new BigDecimal(texto.strip());
    }

    private void refrescarTrasCambio() {
        try {
            sincronizarDesdeMySQL();
        } catch (SQLException | IOException ex) {
            throw new IllegalStateException("El cambio se guardó en MySQL, pero falló la sincronización", ex);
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

    @Override
    public List<Viajes> listarFinalizados() {
    return viajes.stream()
            .filter(ES_FINALIZADO)
            .sorted(Comparator.comparingInt(Viajes::getId))
            .toList();
}

    @Override
    public List<Viajes> topPorTarifa(int cantidad) {
    return viajes.stream()
            .filter(ES_FINALIZADO)
            .filter(viaje -> viaje.getTarifa() != null)
            .sorted(Comparator.comparing(Viajes::getTarifa).reversed())
            .limit(cantidad)
            .toList();
}

    @Override
    public ResumenViajes resumenFinalizados() {
        List<Viajes> finalizados = listarFinalizados();

        BigDecimal totalTarifas = finalizados.stream()
                .map(Viajes::getTarifa)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalComisiones = finalizados.stream()
                .map(Viajes::getComisionApp)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        double promedioKm = finalizados.stream()
                .mapToDouble(Viajes::getDistanciaKm)
                .average()
                .orElse(0);

        return new ResumenViajes(finalizados.size(), totalTarifas,
                totalComisiones, promedioKm);
    }

    @Override
    public Map<EstadoViaje, Long> contarPorEstado() {
        Map<EstadoViaje, Long> conteo = new EnumMap<>(EstadoViaje.class);
        for (EstadoViaje estado : EstadoViaje.values()) {
            conteo.put(estado, 0L);
        }
        viajes.stream()
                .collect(Collectors.groupingBy(Viajes::getEstado, Collectors.counting()))
                .forEach(conteo::put);
        return conteo;
    }

    
}
