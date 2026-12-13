package cl.duoc.andescamp.dao;

import cl.duoc.andescamp.exception.PersistenciaException;
import cl.duoc.andescamp.model.EquipoCamping;

import java.util.List;

/** Contrato de persistencia para los equipos arrendados (Carpa, SacoDormir, Cocinilla). */
public interface EquipoCampingDAO {

    List<EquipoCamping> obtenerTodos() throws PersistenciaException;

    EquipoCamping buscarPorCodigo(String codigo) throws PersistenciaException;

    void insertar(EquipoCamping equipo) throws PersistenciaException;

    void actualizar(EquipoCamping equipo) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;
}