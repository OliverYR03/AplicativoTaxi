package aplicativotaxi.viajes;

import aplicativotaxi.ubicacion.Ubicacion;
import aplicativotaxi.enums.EstadoViaje;
import aplicativotaxi.pasajero.Pasajero;
import java.math.BigDecimal;
import aplicativotaxi.chofer.Chofer;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 *
 * @author Jordan Arroyo
 */
public class Viajes {
    private int id;
    private Ubicacion origen;
    private Pasajero pasajero;
    private Chofer chofer;
    private Ubicacion destino;
    private EstadoViaje estado;
    private LocalDateTime fechaHora;
    private BigDecimal tarifa;
    private BigDecimal comisionApp;
    private double distanciaKm;

    public Viajes(Pasajero pasajero, Chofer chofer,
              Ubicacion origen, Ubicacion destino,
              BigDecimal tarifa, BigDecimal comisionApp,
              double distanciaKm) {
    this.pasajero = pasajero;
    this.chofer = chofer;
    this.origen = origen;
    this.destino = destino;
     this.estado = EstadoViaje.PENDIENTE;
        this.fechaHora = LocalDateTime.now();
    this.tarifa = tarifa;
    this.comisionApp = comisionApp;
    this.distanciaKm = distanciaKm;
}

public Pasajero getPasajero() {
    return pasajero;
}
    public void agregarOferta(){};
    public void aceptarOferta(){};
    public void cambiarEstado(EstadoViaje nuevo) {
    if (!estado.puedePasarA(nuevo)) {
        throw new IllegalStateException(
                "No se puede pasar de " + estado + " a " + nuevo + ".");
    }
    this.estado = nuevo;
}
    public void cancelar() {
     cambiarEstado(EstadoViaje.CANCELADO);
    }   

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setPasajero(Pasajero pasajero) {
        this.pasajero = pasajero;
    }

    public Chofer getChofer() {
        return chofer;
    }

    public void setChofer(Chofer chofer) {
        this.chofer = chofer;
    }

    public Ubicacion getOrigen() {
        return origen;
    }

    public void setOrigen(Ubicacion origen) {
        this.origen = origen;
    }

    public Ubicacion getDestino() {
        return destino;
    }

    public void setDestino(Ubicacion destino) {
        this.destino = destino;
    }

    public EstadoViaje getEstado() {
        return estado;
    }

    public void setEstado(EstadoViaje estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public BigDecimal getTarifa() {
        return tarifa;
    }

    public void setTarifa(BigDecimal tarifa) {
        this.tarifa = tarifa;
    }

    public BigDecimal getComisionApp() {
        return comisionApp;
    }

    public void setComisionApp(BigDecimal comisionApp) {
        this.comisionApp = comisionApp;
    }
    public double getDistanciaKm() {
        return distanciaKm;
    }

    public void setDistanciaKm(double distanciaKm) {
        this.distanciaKm = distanciaKm;
    }
    
    
}
