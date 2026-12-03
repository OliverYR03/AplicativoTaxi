package aplicativotaxi;

import aplicativotaxi.enums.RolUsuarios;

/**
 *
 * @author Jordan Arroyo
 */
public abstract class Usuario {
    private String  codigo, nombres, apellidos;
    private String telefono;
    private String correo;
    private String clave;
    private RolUsuarios rol;

    public Usuario(String codigo, String nombres, String apellidos, String telefono, String correo, String clave, RolUsuarios rol) {
        this.codigo = codigo;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.telefono = telefono;
        this.correo = correo;
        this.clave = clave;
        this.rol = rol;
    }
           
    public  boolean verificarContrasena(String clave){return true;};
    public  boolean cambiarContrasena(String nueva){return true;};

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }
    
    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }

    public RolUsuarios getRol() {
        return rol;
    }

    public void setRol(RolUsuarios rol) {
        this.rol = rol;
    }
    
    
    
}
