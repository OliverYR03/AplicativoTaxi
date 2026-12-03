package aplicativotaxi.oferta;

import aplicativotaxi.chofer.Chofer;
import aplicativotaxi.enums.EstadoOferta;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 *
 * @author Jordan Arroyop
 */
public class Oferta {

    private int id;
    private int viajeId;
    private Chofer chofer;
    private BigDecimal monto;
    private EstadoOferta estado;
    private LocalDateTime fecha;

    // Oferta nueva: la BD asigna el id, y estado y fecha tienen valor por defecto
    public Oferta(int viajeId, Chofer chofer, BigDecimal monto) {
        this.viajeId = viajeId;
        setChofer(chofer);
        setMonto(monto);
        this.estado = EstadoOferta.PENDIENTE;
        this.fecha = LocalDateTime.now();
    }

    // Oferta leída desde MySQL
    public Oferta(int id, int viajeId, Chofer chofer, BigDecimal monto,
            EstadoOferta estado, LocalDateTime fecha) {
        this.id = id;
        this.viajeId = viajeId;
        setChofer(chofer);
        setMonto(monto);
        this.estado = estado;
        this.fecha = fecha;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getViajeId() {
        return viajeId;
    }

    public void setViajeId(int viajeId) {
        this.viajeId = viajeId;
    }

    public Chofer getChofer() {
        return chofer;
    }

    public void setChofer(Chofer chofer) {
        if (chofer == null) {
            throw new IllegalArgumentException("La oferta debe tener un chofer.");
        }
        this.chofer = chofer;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        if (monto == null || monto.signum() <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor que cero.");
        }
        this.monto = monto;
    }

    public EstadoOferta getEstado() {
        return estado;
    }

    public void setEstado(EstadoOferta estado) {
        this.estado = estado;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }
}