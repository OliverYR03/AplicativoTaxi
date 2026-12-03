package aplicativotaxi.pasajero;

import aplicativotaxi.Usuario;
import aplicativotaxi.enums.RolUsuarios;

/**
 *
 * @author Jordan Arroyop
 */
public class Pasajero extends Usuario {

    public Pasajero(String codigo, String nombres, String apellidos, String telefono, String correo, String clave) {
        super(codigo, nombres, apellidos, telefono, correo, clave,RolUsuarios.PASAJERO);
    }

    
}
