package aplicativotaxi.records;

import java.math.BigDecimal;

/**
 *
 * @author Jordan Arroyop
 */
public record ResumenViajes(long cantidad, BigDecimal totalTarifas,
        BigDecimal totalComisiones, double promedioDistanciaKm) {

    public BigDecimal totalPasajeros() {
        return totalTarifas.add(totalComisiones);
    }
}
