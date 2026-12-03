package aplicativotaxi.ubicacion;

/**
 *
 * @author Jordan Arroyo
 */
public class Ubicacion {

    private int idUbicacion;
    private String direccion;
    private String referencia;

    public Ubicacion(int idUbicacion, String direccion, String referencia) {
        this.direccion = direccion;
        this.referencia = referencia;
        this.idUbicacion = idUbicacion;

    }

    public int getIdUbicacion() {
        return idUbicacion;
    }

    public void setIdUbicacion(int idUbicacion) {
        this.idUbicacion = idUbicacion;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getReferencia() {
        return referencia;
    }

    public void setReferencia(String referencia) {
        this.referencia = referencia;
    }

}
