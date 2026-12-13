package cl.duoc.andescamp.service;

import cl.duoc.andescamp.dao.ClienteDAO;
import cl.duoc.andescamp.dao.EquipoCampingDAO;
import cl.duoc.andescamp.exception.PersistenciaException;
import cl.duoc.andescamp.exception.ReglaNegocioException;
import cl.duoc.andescamp.model.Cliente;
import cl.duoc.andescamp.model.EquipoCamping;
import cl.duoc.andescamp.model.EstadoArriendo;
import cl.duoc.andescamp.model.TipoEquipo;

import java.util.List;

/** Coordina las reglas de negocio de AndesCamp antes de persistir en base de datos. */
public class ArriendoService {

    // Constantes de negocio definidas en la propuesta (R2 y R3)
    private static final int MAX_EQUIPOS_POR_CLIENTE = 3;
    private static final int MAX_CARPAS = 4;
    private static final int MAX_SACOS = 6;
    private static final int MAX_COCINILLAS = 3;

    private final ClienteDAO clienteDAO;
    private final EquipoCampingDAO equipoDAO;

    public ArriendoService(ClienteDAO clienteDAO, EquipoCampingDAO equipoDAO) {
        this.clienteDAO = clienteDAO;
        this.equipoDAO = equipoDAO;
    }

    // -------------------- Operaciones de Cliente --------------------

    public List<Cliente> listarClientes() throws PersistenciaException {
        return clienteDAO.obtenerTodos();
    }

    public void registrarCliente(Cliente cliente) throws PersistenciaException, ReglaNegocioException {
        if (clienteDAO.buscarPorRut(cliente.getRut()) != null) {
            throw new ReglaNegocioException("Ya existe un cliente registrado con el RUT " + cliente.getRut() + ".");
        }
        clienteDAO.insertar(cliente);
    }

    public void actualizarCliente(Cliente cliente) throws PersistenciaException, ReglaNegocioException {
        if (clienteDAO.buscarPorRut(cliente.getRut()) == null) {
            throw new ReglaNegocioException("No existe un cliente con el RUT " + cliente.getRut() + ".");
        }
        clienteDAO.actualizar(cliente);
    }

    public void eliminarCliente(String rut) throws PersistenciaException, ReglaNegocioException {
        boolean tieneEquipos = equipoDAO.obtenerTodos().stream()
                .anyMatch(e -> e.getCliente().getRut().equals(rut));
        if (tieneEquipos) {
            throw new ReglaNegocioException("No se puede eliminar el cliente porque tiene equipos asociados.");
        }
        clienteDAO.eliminar(rut);
    }

    // -------------------- Operaciones de EquipoCamping --------------------

    public List<EquipoCamping> listarEquipos() throws PersistenciaException {
        return equipoDAO.obtenerTodos();
    }

    // Valida unicidad de código (C5), cupo por cliente (R2) y capacidad por tipo (R3)
    public void registrarEquipo(EquipoCamping nuevo) throws PersistenciaException, ReglaNegocioException {
        if (equipoDAO.buscarPorCodigo(nuevo.getCodigo()) != null) {
            throw new ReglaNegocioException("El código " + nuevo.getCodigo() + " ya está registrado.");
        }

        List<EquipoCamping> existentes = equipoDAO.obtenerTodos();
        validarLimiteCliente(existentes, nuevo.getCliente(), null);
        validarCapacidadPorTipo(existentes, nuevo.getTipo());

        // C6: todo equipo nuevo inicia obligatoriamente en estado Reservado
        nuevo.setEstado(EstadoArriendo.RESERVADO);
        equipoDAO.insertar(nuevo);
    }

    // Valida inmutabilidad de código/tipo (C5), orden de estados (C6) y límite R2 si cambia el cliente
    public void actualizarEquipo(EquipoCamping modificado) throws PersistenciaException, ReglaNegocioException {
        EquipoCamping actual = equipoDAO.buscarPorCodigo(modificado.getCodigo());
        if (actual == null) {
            throw new ReglaNegocioException("No existe el equipo con código " + modificado.getCodigo() + ".");
        }
        if (actual.getTipo() != modificado.getTipo()) {
            throw new ReglaNegocioException("No está permitido modificar el tipo de un equipo registrado.");
        }
        if (!actual.getEstado().puedeCambiarA(modificado.getEstado())) {
            throw new ReglaNegocioException("Transición de estado inválida: de "
                    + actual.getEstado() + " no puede pasar a " + modificado.getEstado() + ".");
        }

        // Si cambió el cliente y el arriendo sigue activo, verificamos que el nuevo cliente no supere R2
        if (!actual.getCliente().equals(modificado.getCliente())
                && modificado.getEstado() != EstadoArriendo.DEVUELTO) {
            validarLimiteCliente(equipoDAO.obtenerTodos(), modificado.getCliente(), actual.getCodigo());
        }

        equipoDAO.actualizar(modificado);
    }

    // Avanza un paso en el ciclo Reservado -> Entregado -> Devuelto (C6)
    public EstadoArriendo avanzarEstado(String codigo) throws PersistenciaException, ReglaNegocioException {
        EquipoCamping equipo = equipoDAO.buscarPorCodigo(codigo);
        if (equipo == null) {
            throw new ReglaNegocioException("No existe el equipo con código " + codigo + ".");
        }
        EstadoArriendo siguiente = equipo.getEstado().siguiente();
        if (siguiente == null) {
            throw new ReglaNegocioException("El equipo " + codigo + " ya fue devuelto y no admite más cambios.");
        }
        equipo.setEstado(siguiente);
        equipoDAO.actualizar(equipo);
        return siguiente;
    }

    public void eliminarEquipo(String codigo) throws PersistenciaException {
        equipoDAO.eliminar(codigo);
    }

    // Regla R2: máximo 3 equipos activos (no devueltos) por cliente
    private void validarLimiteCliente(List<EquipoCamping> existentes, Cliente cliente, String codigoExcluido)
            throws ReglaNegocioException {
        long activosCliente = existentes.stream()
                .filter(e -> !e.getCodigo().equals(codigoExcluido))
                .filter(e -> e.getEstado() != EstadoArriendo.DEVUELTO)
                .filter(e -> e.getCliente().equals(cliente))
                .count();

        if (activosCliente >= MAX_EQUIPOS_POR_CLIENTE) {
            throw new ReglaNegocioException("Regla R2: el cliente " + cliente.getNombre()
                    + " ya alcanzó el máximo de " + MAX_EQUIPOS_POR_CLIENTE + " equipos activos.");
        }
    }

    // Regla R3: máximo 4 carpas, 6 sacos y 3 cocinillas activos (sin contar Devuelto)
    private void validarCapacidadPorTipo(List<EquipoCamping> existentes, TipoEquipo tipo)
            throws ReglaNegocioException {
        long activosTipo = existentes.stream()
                .filter(e -> e.getTipo() == tipo)
                .filter(e -> e.getEstado() != EstadoArriendo.DEVUELTO)
                .count();

        int limite = switch (tipo) {
            case CARPA -> MAX_CARPAS;
            case SACO_DORMIR -> MAX_SACOS;
            case COCINILLA -> MAX_COCINILLAS;
        };

        if (activosTipo >= limite) {
            throw new ReglaNegocioException("Regla R3: capacidad máxima alcanzada para "
                    + tipo.getPlural() + " (" + limite + " unidades activas).");
        }
    }
}