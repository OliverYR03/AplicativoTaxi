package aplicativotaxi.enums;

/**
 *
 * @author Jordan Arroyo
 */
public enum EstadoViaje {
    PENDIENTE, OFERTADO, ACEPTADO, EN_CURSO, FINALIZADO, CANCELADO;
    
    public boolean puedePasarA(EstadoViaje destino) {
        return switch (this) {
            case PENDIENTE -> destino == OFERTADO || destino == CANCELADO;
            case OFERTADO -> destino == ACEPTADO || destino == CANCELADO;
            case ACEPTADO -> destino == EN_CURSO || destino == CANCELADO;
            case EN_CURSO -> destino == FINALIZADO;
            case FINALIZADO, CANCELADO -> false;
        };
    }
}
