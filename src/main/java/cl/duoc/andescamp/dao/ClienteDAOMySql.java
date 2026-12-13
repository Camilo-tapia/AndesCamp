package cl.duoc.andescamp.dao;

import cl.duoc.andescamp.connection.ConexionBD;
import cl.duoc.andescamp.exception.PersistenciaException;
import cl.duoc.andescamp.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Implementación JDBC en MySQL para administrar clientes. */
public class ClienteDAOMySql implements ClienteDAO {

    // Consulta todos los clientes ordenados alfabéticamente para cargar la tabla y el ComboBox
    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT rut, nombre, telefono FROM cliente ORDER BY nombre";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                clientes.add(new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono")
                ));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible listar los clientes: " + e.getMessage(), e);
        }
        return clientes;
    }

    // Busca un cliente puntual por su RUT normalizado
    @Override
    public Cliente buscarPorRut(String rut) throws PersistenciaException {
        String sql = "SELECT rut, nombre, telefono FROM cliente WHERE rut = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(
                            rs.getString("rut"),
                            rs.getString("nombre"),
                            rs.getString("telefono")
                    );
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el cliente: " + e.getMessage(), e);
        }
        return null;
    }

    // Registra un cliente nuevo usando PreparedStatement para evitar inyección SQL
    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        String sql = "INSERT INTO cliente (rut, nombre, telefono) VALUES (?, ?, ?)";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el cliente: " + e.getMessage(), e);
        }
    }

    // Actualiza nombre y teléfono manteniendo intacto el RUT (clave primaria)
    @Override
    public void actualizar(Cliente cliente) throws PersistenciaException {
        String sql = "UPDATE cliente SET nombre = ?, telefono = ? WHERE rut = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getRut());

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró el cliente con RUT " + cliente.getRut() + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar el cliente: " + e.getMessage(), e);
        }
    }

    // Elimina un cliente por su RUT (falla si tiene arriendos asociados por clave foránea)
    @Override
    public void eliminar(String rut) throws PersistenciaException {
        String sql = "DELETE FROM cliente WHERE rut = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, rut);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró el cliente con RUT " + rut + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se puede eliminar el cliente (verifique que no tenga equipos asociados).", e);
        }
    }
}