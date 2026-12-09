package cl.duoc.veterinariahuellitas.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private  static final String URL = "jdbc:mysql://:/veterinaria_huellitas";
    private  static final  String USUARIO = "";
    private  static final  String CLAVE= "";

    private  ConexionBD() {
    }

    public static Connection getConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }


}
