package aplicativotaxi.conexion;

 

import java.sql.Connection;

import java.sql.SQLException;

 

public class PruebaConexion {

    

    public static void main(String[] args){

        try(Connection cn = ConexionBD.obtener()){

            System.out.println(

            "CONEXION EXITOSA A MYSQL");

            

            System.out.println(

                "Base de datos: " + cn.getCatalog());

            

            

        }catch (SQLException e){

            System.out.println(

                "error de conexion; " 

                + e.getMessage());

        }

    }

    

}