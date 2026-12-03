package aplicativotaxi.records;

import aplicativotaxi.enums.EstadoViaje;
import aplicativotaxi.ubicacion.Ubicacion;

/**
 *
 * @author Jordan Arroyop
 */
public record OpcionViajes(int id, Ubicacion origen, Ubicacion destino, EstadoViaje estado) {

        @Override
        public String toString() {
            return "#" + id + " - " + origen.getDireccion() + " -> " + destino.getDireccion( ) + " - " + estado.toString();
        }

  
    }