package aplicativotaxi.ubicacion;

/**
 *
 * @author Jordan Arroyo
 */
public record OpcionUbicacion(long id, Ubicacion ubicacion) {
    @Override
    public String toString() {
        return ubicacion.getDireccion();
    }
}