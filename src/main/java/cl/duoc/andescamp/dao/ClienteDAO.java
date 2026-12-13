package cl.duoc.andescamp.dao;

import cl.duoc.andescamp.exception.PersistenciaException;
import cl.duoc.andescamp.model.Cliente;

import java.util.List;

/** Contrato de persistencia para la entidad Cliente. */
public interface ClienteDAO {

    List<Cliente> obtenerTodos() throws PersistenciaException;

    Cliente buscarPorRut(String rut) throws PersistenciaException;

    void insertar(Cliente cliente) throws PersistenciaException;

    void actualizar(Cliente cliente) throws PersistenciaException;

    void eliminar(String rut) throws PersistenciaException;
}