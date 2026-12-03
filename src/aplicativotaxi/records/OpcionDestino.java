package aplicativotaxi.records;

import aplicativotaxi.ubicacion.Ubicacion;

/**
 *
 * @author Jordan Arroyop
 */
public record OpcionDestino(Ubicacion ubicacion) {

        @Override
        public String toString() {
            return ubicacion.getDireccion();
        }
    }
