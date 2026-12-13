package cl.duoc.andescamp.connection;

import java.sql.Connection;
import java.sql.SQLException;

public class ProbarConexion {
    public static void main(String[] args) {
        try (Connection con = ConexionBD.getConnection()) {
            System.out.println("Conexión exitosa a MySQL.");
        } catch (SQLException e) {
            System.out.println("Error de conexión: " + e.getMessage());
        }
    }
}