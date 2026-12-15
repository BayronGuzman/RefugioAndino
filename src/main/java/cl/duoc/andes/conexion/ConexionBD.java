package cl.duoc.andes.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    // Cambia USUARIO y CLAVE por los de tu servidor MySQL.
    private static final String URL = "jdbc:mysql://localhost:3306/andes";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
