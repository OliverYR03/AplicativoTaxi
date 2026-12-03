package aplicativotaxi.viajes;

import aplicativotaxi.enums.EstadoViaje;
import aplicativotaxi.records.ResumenViajes;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 *
 * @author Oliver Cavsa
 */
public class ReporteViajesTxt {

    private static final Path CARPETA = Path.of("reportes");
    private static final DateTimeFormatter NOMBRE_ARCHIVO
            = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private static final DateTimeFormatter FECHA_REPORTE
            = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String LINEA = "=".repeat(112);
    private static final String SEPARADOR = "-".repeat(112);

    public Path generar(List<Viajes> detalle, List<Viajes> top,
            ResumenViajes resumen, Map<EstadoViaje, Long> conteo) {
        LocalDateTime ahora = LocalDateTime.now();
        List<String> lineas = new ArrayList<>();

        lineas.add(LINEA);
        lineas.add("REPORTE DE VIAJES - APLICATIVO TAXI");
        lineas.add("Generado: " + ahora.format(FECHA_REPORTE));
        lineas.add(LINEA);
        lineas.add("");

        lineas.add("1. DETALLE DE VIAJES (" + detalle.size() + ")");
        lineas.add(SEPARADOR);
        lineas.add(String.format("%-5s %-16s %-16s %-37s %5s %8s %8s %-10s",
                "ID", "Pasajero", "Chofer", "Ruta", "Km", "Tarifa", "Comision", "Estado"));
        lineas.add(SEPARADOR);
        if (detalle.isEmpty()) {
            lineas.add("Sin viajes registrados.");
        }
        for (Viajes v : detalle) {
            lineas.add(filaDetalle(v));
        }
        lineas.add("");

        lineas.add("2. TOP " + top.size() + " VIAJES FINALIZADOS POR TARIFA");
        lineas.add(SEPARADOR);
        if (top.isEmpty()) {
            lineas.add("Sin viajes finalizados.");
        }
        int puesto = 1;
        for (Viajes v : top) {
            lineas.add(String.format("%d. Viaje #%d  %-18s S/ %s",
                    puesto++, v.getId(), cortar(v.getPasajero().getNombres(), 18),
                    dinero(v.getTarifa())));
        }
        lineas.add("");

        lineas.add("3. INDICADORES");
        lineas.add(SEPARADOR);
        long total = detalle.size();
        lineas.add("Total de viajes: " + total);
        for (Map.Entry<EstadoViaje, Long> e : conteo.entrySet()) {
            lineas.add(String.format("  %-11s %d", e.getKey() + ":", e.getValue()));
        }
        long cancelados = conteo.getOrDefault(EstadoViaje.CANCELADO, 0L);
        double tasa = total == 0 ? 0 : cancelados * 100.0 / total;
        lineas.add(String.format(Locale.US, "Tasa de cancelacion: %.1f%%", tasa));
        lineas.add("");
        lineas.add("Viajes finalizados: " + resumen.cantidad());
        lineas.add("  Total tarifas de choferes:  S/ " + dinero(resumen.totalTarifas()));
        lineas.add("  Total comisiones de la app: S/ " + dinero(resumen.totalComisiones()));
        lineas.add("  Total pagado por pasajeros: S/ " + dinero(resumen.totalPasajeros()));
        lineas.add(String.format(Locale.US, "  Distancia promedio:         %.2f km",
                resumen.promedioDistanciaKm()));
        lineas.add(LINEA);

        try {
            Files.createDirectories(CARPETA);
            Path destino = CARPETA.resolve(
                    "reporte_viajes_" + ahora.format(NOMBRE_ARCHIVO) + ".txt");
            Files.write(destino, lineas, StandardCharsets.UTF_8);
            return destino;
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo generar el reporte TXT", ex);
        }
    }

    private String filaDetalle(Viajes v) {
        String chofer = v.getChofer() == null ? "Sin asignar" : v.getChofer().getNombres();
        String ruta = cortar(v.getOrigen().getDireccion(), 17) + " > "
                + cortar(v.getDestino().getDireccion(), 17);
        return String.format(Locale.US, "%-5d %-16s %-16s %-37s %5.1f %8s %8s %-10s",
                v.getId(),
                cortar(v.getPasajero().getNombres(), 16),
                cortar(chofer, 16),
                ruta,
                v.getDistanciaKm(),
                dinero(v.getTarifa()),
                dinero(v.getComisionApp()),
                v.getEstado());
    }

    private String dinero(BigDecimal valor) {
        return valor == null ? "-" : valor.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
    }

    private String cortar(String texto, int max) {
        if (texto == null) {
            return "";
        }
        return texto.length() <= max ? texto : texto.substring(0, max - 1) + ".";
    }
}