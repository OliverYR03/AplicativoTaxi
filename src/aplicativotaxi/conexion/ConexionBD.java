package aplicativotaxi.conexion;

import java.sql.*;

public class ConexionBD {

    private static final String URL = "jdbc:mysql://localhost:3306/aplicativotaxi";

    private static final String USUARIO = "root";

    private static final String CLAVE = "542345qaz";

    public static Connection obtener() throws SQLException {

        return DriverManager.getConnection(URL, USUARIO, CLAVE);

    }

}