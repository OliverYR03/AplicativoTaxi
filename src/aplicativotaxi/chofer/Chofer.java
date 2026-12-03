package aplicativotaxi.chofer;

import aplicativotaxi.Usuario;
import aplicativotaxi.enums.RolUsuarios;

/**
 *
 * @author Jordan Arroyop
 */
public class Chofer extends Usuario {

    private boolean disponible;
    private Double calificacion;

    public Chofer(String codigo,String nombres, String apellidos, String telefono, String correo, String clave, boolean disponible, Double calificacion) {
        super(codigo,nombres, apellidos, telefono, correo, clave, RolUsuarios.CHOFER);
        this.disponible = disponible;
        this.calificacion = calificacion;
    }
    
    public void iniciarViaje(){
    
    }
    
    public void finalizarViaje(){
    
    }
    
    public Chofer buscarChofer(){
        return null;
    }
    
    public void registrarPago(){
    
    }
    
    public void eliminarViaje() {
    
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    public Double getCalificacion() {
        return calificacion;
    }

    public void setCalificacion(Double calificacion) {
        this.calificacion = calificacion;
    }
    
    
 
   
}
