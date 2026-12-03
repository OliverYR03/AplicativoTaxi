package aplicativotaxi.oferta;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 *
 * @author Oliver Cavsa
 */
public class OfertaServicio implements IOfertaServicio {

    private static final BigDecimal PORCENTAJE_COMISION = new BigDecimal("0.10");

    private final ArrayList<Oferta> ofertas = new ArrayList<>();
    private final OfertaDAO dao = new OfertaDAO();

    public OfertaServicio() {
        try {
            ofertas.addAll(dao.listar());
        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "No se pudieron cargar las ofertas desde MySQL.", ex);
        }
    }

    private void refrescarTrasCambio() {
        try {
            List<Oferta> lista = dao.listar();
            ofertas.clear();
            ofertas.addAll(lista);
        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "El cambio se guardó en MySQL, pero falló la recarga", ex);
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
