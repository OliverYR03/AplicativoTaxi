package aplicativotaxi.ubicacion;

/**
 *
 * @author Oliver Cavsa
 */
public record OpcionUbicacion(long id, Ubicacion ubicacion) {
    @Override
    public String toString() {
        return ubicacion.getDireccion();
    }
}