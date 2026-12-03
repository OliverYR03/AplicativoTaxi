package aplicativotaxi.chofer;

import aplicativotaxi.enums.TipoVehiculo;

/**
 *
 * @author Jordan Arroyo
 */
public class Vehiculo {
    
    private String placa;
    private String choferCodigo;
    private String marca;
    private String modelo;
    private String color;
    private TipoVehiculo tipo;

    public Vehiculo(String placa, String choferCodigo, String marca,
                    String modelo, String color, TipoVehiculo tipo) {
        this.placa = placa;
        this.choferCodigo = choferCodigo;
        this.marca = marca;
        this.modelo = modelo;
        this.color = color;
        this.tipo = tipo;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public String getChoferCodigo() {
        return choferCodigo;
    }

    public void setChoferCodigo(String choferCodigo) {
        this.choferCodigo = choferCodigo;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public TipoVehiculo getTipo() {
        return tipo;
    }

    public void setTipo(TipoVehiculo tipo) {
        this.tipo = tipo;
    }
}