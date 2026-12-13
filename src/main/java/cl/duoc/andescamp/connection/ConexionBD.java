package cl.duoc.andescamp.connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Provee conexiones JDBC hacia la base de datos MySQL de AndesCamp. */
public final class ConexionBD {

    // Parámetros de conexión al motor MySQL local
    private static final String URL = "jdbc:mysql://localhost:3306/andescamp"
            + "?useSSL=false&serverTimezone=America/Santiago&allowPublicKeyRetrieval=true";
    private static final String USUARIO = "root";
    private static final String CLAVE = "system";

    private ConexionBD() {
    }

    // Abre y retorna una nueva conexión; cada DAO la cierra automáticamente con try-with-resources
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}