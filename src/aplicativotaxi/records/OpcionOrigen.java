package aplicativotaxi.records;

import aplicativotaxi.ubicacion.Ubicacion;

/**
 *
 * @author Jordan Arroyop
 */
public record OpcionOrigen(Ubicacion ubicacion) {

        @Override
        public String toString() {
            return ubicacion.getDireccion();
        }
    }