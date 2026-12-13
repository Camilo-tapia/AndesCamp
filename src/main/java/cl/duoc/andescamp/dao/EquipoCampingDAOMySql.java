package cl.duoc.andescamp.dao;

import cl.duoc.andescamp.connection.ConexionBD;
import cl.duoc.andescamp.exception.PersistenciaException;
import cl.duoc.andescamp.model.Carpa;
import cl.duoc.andescamp.model.Cliente;
import cl.duoc.andescamp.model.Cocinilla;
import cl.duoc.andescamp.model.Combustible;
import cl.duoc.andescamp.model.EquipoCamping;
import cl.duoc.andescamp.model.EstadoArriendo;
import cl.duoc.andescamp.model.Relleno;
import cl.duoc.andescamp.model.SacoDormir;
import cl.duoc.andescamp.model.Temporada;
import cl.duoc.andescamp.model.TipoEquipo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/** Implementación JDBC en MySQL para la jerarquía polimórfica EquipoCamping. */
public class EquipoCampingDAOMySql implements EquipoCampingDAO {

    // Consulta base con JOIN a cliente para reconstruir cada equipo junto a su arrendatario
    private static final String SQL_BASE =
            "SELECT e.codigo, e.id_tipo, e.id_estado, e.marca, e.anio_compra, e.dias_arriendo, "
                    + "e.capacidad, e.temporada, e.temperatura_minima, e.relleno, e.combustible, e.quemadores, "
                    + "c.rut, c.nombre, c.telefono "
                    + "FROM equipo_camping e "
                    + "INNER JOIN cliente c ON e.rut_cliente = c.rut ";

    @Override
    public List<EquipoCamping> obtenerTodos() throws PersistenciaException {
        List<EquipoCamping> equipos = new ArrayList<>();
        String sql = SQL_BASE + "ORDER BY e.codigo";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                equipos.add(mapearEquipo(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener los equipos: " + e.getMessage(), e);
        }
        return equipos;
    }

    @Override
    public EquipoCamping buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = SQL_BASE + "WHERE e.codigo = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearEquipo(rs);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar el equipo " + codigo + ": " + e.getMessage(), e);
        }
        return null;
    }

    // Inserta un equipo rellenando con NULL las columnas que pertenecen a las otras subclases
    @Override
    public void insertar(EquipoCamping equipo) throws PersistenciaException {
        String sql = "INSERT INTO equipo_camping (codigo, id_tipo, id_estado, rut_cliente, "
                + "marca, anio_compra, dias_arriendo, capacidad, temporada, "
                + "temperatura_minima, relleno, combustible, quemadores) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, equipo.getCodigo());
            ps.setInt(2, equipo.getTipo().getId());
            ps.setInt(3, equipo.getEstado().getId());
            ps.setString(4, equipo.getCliente().getRut());
            ps.setString(5, equipo.getMarca());
            ps.setInt(6, equipo.getAnioCompra());
            ps.setInt(7, equipo.getDiasArriendo());

            asignarColumnasEspecificas(ps, equipo, 8);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el equipo: " + e.getMessage(), e);
        }
    }

    // Actualiza datos editables y estado; el código y el tipo nunca se modifican (regla C5)
    @Override
    public void actualizar(EquipoCamping equipo) throws PersistenciaException {
        String sql = "UPDATE equipo_camping SET id_estado = ?, rut_cliente = ?, marca = ?, "
                + "anio_compra = ?, dias_arriendo = ?, capacidad = ?, temporada = ?, "
                + "temperatura_minima = ?, relleno = ?, combustible = ?, quemadores = ? "
                + "WHERE codigo = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, equipo.getEstado().getId());
            ps.setString(2, equipo.getCliente().getRut());
            ps.setString(3, equipo.getMarca());
            ps.setInt(4, equipo.getAnioCompra());
            ps.setInt(5, equipo.getDiasArriendo());

            asignarColumnasEspecificas(ps, equipo, 6);
            ps.setString(12, equipo.getCodigo());

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró el equipo " + equipo.getCodigo() + " para actualizar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar el equipo: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM equipo_camping WHERE codigo = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigo);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró el equipo " + codigo + " para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el equipo: " + e.getMessage(), e);
        }
    }

    // Reconstruye la subclase exacta (Carpa, SacoDormir o Cocinilla) desde una fila SQL
    private EquipoCamping mapearEquipo(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(
                rs.getString("rut"),
                rs.getString("nombre"),
                rs.getString("telefono")
        );

        TipoEquipo tipo = TipoEquipo.desdeId(rs.getInt("id_tipo"));
        EstadoArriendo estado = EstadoArriendo.desdeId(rs.getInt("id_estado"));
        String codigo = rs.getString("codigo");
        String marca = rs.getString("marca");
        int anioCompra = rs.getInt("anio_compra");
        int diasArriendo = rs.getInt("dias_arriendo");

        EquipoCamping equipo = switch (tipo) {
            case CARPA -> new Carpa(
                    codigo, marca, anioCompra, diasArriendo, cliente,
                    rs.getInt("capacidad"),
                    Temporada.valueOf(rs.getString("temporada"))
            );
            case SACO_DORMIR -> new SacoDormir(
                    codigo, marca, anioCompra, diasArriendo, cliente,
                    rs.getInt("temperatura_minima"),
                    Relleno.valueOf(rs.getString("relleno"))
            );
            case COCINILLA -> new Cocinilla(
                    codigo, marca, anioCompra, diasArriendo, cliente,
                    Combustible.valueOf(rs.getString("combustible")),
                    rs.getInt("quemadores")
            );
        };

        equipo.setEstado(estado);
        return equipo;
    }

    // Setea los 6 parámetros específicos según el tipo real del objeto usando pattern matching
    private void asignarColumnasEspecificas(PreparedStatement ps, EquipoCamping equipo, int inicio)
            throws SQLException, PersistenciaException {
        if (equipo instanceof Carpa carpa) {
            ps.setInt(inicio, carpa.getCapacidad());
            ps.setString(inicio + 1, carpa.getTemporada().name());
            ps.setNull(inicio + 2, Types.INTEGER);
            ps.setNull(inicio + 3, Types.VARCHAR);
            ps.setNull(inicio + 4, Types.VARCHAR);
            ps.setNull(inicio + 5, Types.INTEGER);
        } else if (equipo instanceof SacoDormir saco) {
            ps.setNull(inicio, Types.INTEGER);
            ps.setNull(inicio + 1, Types.VARCHAR);
            ps.setInt(inicio + 2, saco.getTemperaturaMinima());
            ps.setString(inicio + 3, saco.getRelleno().name());
            ps.setNull(inicio + 4, Types.VARCHAR);
            ps.setNull(inicio + 5, Types.INTEGER);
        } else if (equipo instanceof Cocinilla cocinilla) {
            ps.setNull(inicio, Types.INTEGER);
            ps.setNull(inicio + 1, Types.VARCHAR);
            ps.setNull(inicio + 2, Types.INTEGER);
            ps.setNull(inicio + 3, Types.VARCHAR);
            ps.setString(inicio + 4, cocinilla.getCombustible().name());
            ps.setInt(inicio + 5, cocinilla.getQuemadores());
        } else {
            throw new PersistenciaException("Tipo de equipo no soportado.");
        }
    }
}