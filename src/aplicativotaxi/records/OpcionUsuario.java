package aplicativotaxi.records;

/**
 *
 * @author Oliver Cavsa
 */
public record OpcionUsuario(String codigo, String nombre) {

        @Override
        public String toString() {
            return codigo + " - " + nombre;
        }
    }