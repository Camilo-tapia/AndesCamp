package cl.duoc.andescamp.controller;

import cl.duoc.andescamp.dao.ClienteDAOMySql;
import cl.duoc.andescamp.dao.EquipoCampingDAOMySql;
import cl.duoc.andescamp.exception.PersistenciaException;
import cl.duoc.andescamp.exception.ReglaNegocioException;
import cl.duoc.andescamp.exception.ValidacionException;
import cl.duoc.andescamp.model.Carpa;
import cl.duoc.andescamp.model.Cliente;
import cl.duoc.andescamp.model.Cocinilla;
import cl.duoc.andescamp.model.Combustible;
import cl.duoc.andescamp.model.EquipoCamping;
import cl.duoc.andescamp.model.EstadoArriendo;
import cl.duoc.andescamp.model.Higienizable;
import cl.duoc.andescamp.model.Relleno;
import cl.duoc.andescamp.model.SacoDormir;
import cl.duoc.andescamp.model.Temporada;
import cl.duoc.andescamp.model.TipoEquipo;
import cl.duoc.andescamp.service.ArriendoService;
import cl.duoc.andescamp.util.Formato;
import cl.duoc.andescamp.util.Validaciones;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/** Controlador de la ventana principal: coordina formularios, tablas y mensajes con ArriendoService. */
public class MainController {

    // Servicio inyectado con las implementaciones JDBC de MySQL
    private final ArriendoService service = new ArriendoService(
            new ClienteDAOMySql(),
            new EquipoCampingDAOMySql()
    );

    // Listas observables persistentes para que TableView y ComboBox se actualicen al instante
    private final ObservableList<EquipoCamping> datosEquipos = FXCollections.observableArrayList();
    private final ObservableList<Cliente> datosClientes = FXCollections.observableArrayList();

    // -------------------- Controles Pestaña 1: Equipos --------------------
    @FXML private ComboBox<TipoEquipo> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private TextField txtMarca;
    @FXML private TextField txtAnioCompra;
    @FXML private TextField txtDiasArriendo;
    @FXML private ComboBox<EstadoArriendo> cbEstado;

    @FXML private TextField txtCapacidad;
    @FXML private ComboBox<Temporada> cbTemporada;

    @FXML private TextField txtTemperaturaMinima;
    @FXML private ComboBox<Relleno> cbRelleno;

    @FXML private ComboBox<Combustible> cbCombustible;
    @FXML private TextField txtQuemadores;

    @FXML private Button btnRegistrarEquipo;
    @FXML private Button btnCancelarEquipo;

    @FXML private TableView<EquipoCamping> tablaEquipos;
    @FXML private TableColumn<EquipoCamping, String> colCodigo;
    @FXML private TableColumn<EquipoCamping, String> colTipo;
    @FXML private TableColumn<EquipoCamping, String> colCliente;
    @FXML private TableColumn<EquipoCamping, String> colMarca;
    @FXML private TableColumn<EquipoCamping, String> colDetalle;
    @FXML private TableColumn<EquipoCamping, Integer> colDias;
    @FXML private TableColumn<EquipoCamping, String> colEstado;
    @FXML private TableColumn<EquipoCamping, String> colLimpieza;
    @FXML private TableColumn<EquipoCamping, String> colCostoTotal;

    // -------------------- Controles Pestaña 2: Clientes --------------------
    @FXML private TextField txtRutCliente;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefonoCliente;
    @FXML private Button btnRegistrarCliente;
    @FXML private Button btnCancelarCliente;

    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, String> colRutCliente;
    @FXML private TableColumn<Cliente, String> colNombreCliente;
    @FXML private TableColumn<Cliente, String> colTelefonoCliente;

    // -------------------- Barra de estado compartida --------------------
    @FXML private Label lblMensaje;

    /** Equipo actualmente en edición; null si se está creando uno nuevo. */
    private EquipoCamping equipoEnEdicion;

    /** Cliente actualmente en edición; null si se está creando uno nuevo. */
    private Cliente clienteEnEdicion;

    // Inicializa combos, columnas de tablas y carga datos iniciales desde MySQL
    @FXML
    private void initialize() {
        configurarCombos();
        configurarTablaEquipos();
        configurarTablaClientes();

        limpiarFormularioEquipo();
        limpiarFormularioCliente();

        cargarClientes();
        cargarEquipos();
    }

    private void configurarCombos() {
        cbTipo.setItems(FXCollections.observableArrayList(TipoEquipo.values()));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        cbCliente.setItems(datosClientes);
        cbTemporada.setItems(FXCollections.observableArrayList(Temporada.values()));
        cbRelleno.setItems(FXCollections.observableArrayList(Relleno.values()));
        cbCombustible.setItems(FXCollections.observableArrayList(Combustible.values()));
    }

    private void configurarTablaEquipos() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo().getEtiqueta()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().toString()));
        colMarca.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMarca()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(resumirDetalle(c.getValue())));
        colDias.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDiasArriendo()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getEtiqueta()));
        colLimpieza.setCellValueFactory(c -> new SimpleStringProperty(obtenerTextoLimpieza(c.getValue())));
        colCostoTotal.setCellValueFactory(c ->
                new SimpleStringProperty(Formato.pesos(c.getValue().calcularCostoArriendo())));

        tablaEquipos.setItems(datosEquipos);
        tablaEquipos.setPlaceholder(new Label("No hay equipos arrendados para mostrar."));
    }

    private void configurarTablaClientes() {
        colRutCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRut()));
        colNombreCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colTelefonoCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefono()));

        tablaClientes.setItems(datosClientes);
        tablaClientes.setPlaceholder(new Label("No hay clientes registrados."));
    }

    // =====================================================================
    // ACCIONES DE EQUIPOS
    // =====================================================================

    @FXML
    private void onRegistrarEquipo() {
        EquipoCamping equipo;
        try {
            equipo = construirEquipoDesdeFormulario();
        } catch (ValidacionException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (equipoEnEdicion == null) {
                service.registrarEquipo(equipo);
                cargarEquipos();
                limpiarFormularioEquipo();
                mostrarExito("Equipo " + equipo.getCodigo() + " registrado en estado Reservado. Costo total: "
                        + Formato.pesos(equipo.calcularCostoArriendo()) + ".");
            } else {
                service.actualizarEquipo(equipo);
                cargarEquipos();
                limpiarFormularioEquipo();
                mostrarExito("Equipo " + equipo.getCodigo() + " actualizado correctamente.");
            }
        } catch (ReglaNegocioException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditarEquipo() {
        EquipoCamping seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un equipo de la tabla para editar.");
            return;
        }

        equipoEnEdicion = seleccionado;
        cbTipo.setValue(seleccionado.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(seleccionado.getCodigo());
        txtCodigo.setDisable(true); // Regla C5: el código no se modifica una vez registrado

        // Busca la instancia exacta en datosClientes por RUT para que el ComboBox la seleccione sin desfase
        Cliente clienteMatch = datosClientes.stream()
                .filter(c -> c.getRut().equals(seleccionado.getCliente().getRut()))
                .findFirst()
                .orElse(seleccionado.getCliente());
        cbCliente.setValue(clienteMatch);

        txtMarca.setText(seleccionado.getMarca());
        txtAnioCompra.setText(String.valueOf(seleccionado.getAnioCompra()));
        txtDiasArriendo.setText(String.valueOf(seleccionado.getDiasArriendo()));

        // Habilita solo el estado actual y el siguiente válido según regla C6
        EstadoArriendo actual = seleccionado.getEstado();
        EstadoArriendo siguiente = actual.siguiente();
        if (siguiente != null) {
            cbEstado.setItems(FXCollections.observableArrayList(actual, siguiente));
            cbEstado.setDisable(false);
        } else {
            cbEstado.setItems(FXCollections.observableArrayList(actual));
            cbEstado.setDisable(true);
        }
        cbEstado.setValue(actual);

        if (seleccionado instanceof Carpa carpa) {
            txtCapacidad.setText(String.valueOf(carpa.getCapacidad()));
            cbTemporada.setValue(carpa.getTemporada());
        } else if (seleccionado instanceof SacoDormir saco) {
            txtTemperaturaMinima.setText(String.valueOf(saco.getTemperaturaMinima()));
            cbRelleno.setValue(saco.getRelleno());
        } else if (seleccionado instanceof Cocinilla cocinilla) {
            cbCombustible.setValue(cocinilla.getCombustible());
            txtQuemadores.setText(String.valueOf(cocinilla.getQuemadores()));
        }

        btnRegistrarEquipo.setText("Guardar cambios");
        btnCancelarEquipo.setDisable(false);
        mostrarInfo("Editando equipo " + seleccionado.getCodigo() + ". Modifique los datos y guarde.");
    }

    @FXML
    private void onAvanzarEstado() {
        EquipoCamping seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un equipo de la tabla para avanzar su estado.");
            return;
        }

        try {
            EstadoArriendo nuevoEstado = service.avanzarEstado(seleccionado.getCodigo());
            if (equipoEnEdicion != null && equipoEnEdicion.getCodigo().equals(seleccionado.getCodigo())) {
                limpiarFormularioEquipo();
            }
            cargarEquipos();
            mostrarExito("Equipo " + seleccionado.getCodigo() + " avanzó a estado: " + nuevoEstado.getEtiqueta() + ".");
        } catch (ReglaNegocioException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEliminarEquipo() {
        EquipoCamping seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un equipo de la tabla para eliminar.");
            return;
        }

        try {
            service.eliminarEquipo(seleccionado.getCodigo());
            if (equipoEnEdicion != null && equipoEnEdicion.getCodigo().equals(seleccionado.getCodigo())) {
                limpiarFormularioEquipo();
            }
            cargarEquipos();
            mostrarExito("Equipo " + seleccionado.getCodigo() + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelarEquipo() {
        limpiarFormularioEquipo();
        mostrarInfo("Edición de equipo cancelada.");
    }

    // =====================================================================
    // ACCIONES DE CLIENTES
    // =====================================================================

    @FXML
    private void onRegistrarCliente() {
        Cliente cliente;
        try {
            cliente = new Cliente(
                    txtRutCliente.getText(),
                    txtNombreCliente.getText(),
                    txtTelefonoCliente.getText()
            );
        } catch (ValidacionException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (clienteEnEdicion == null) {
                service.registrarCliente(cliente);
                cargarClientes();
                limpiarFormularioCliente();
                mostrarExito("Cliente " + cliente.getNombre() + " (" + cliente.getRut() + ") registrado.");
            } else {
                service.actualizarCliente(cliente);
                cargarClientes();
                cargarEquipos();
                limpiarFormularioCliente();
                mostrarExito("Cliente " + cliente.getNombre() + " actualizado correctamente.");
            }
        } catch (ReglaNegocioException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditarCliente() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un cliente de la tabla para editar.");
            return;
        }

        clienteEnEdicion = seleccionado;
        txtRutCliente.setText(seleccionado.getRut());
        txtRutCliente.setDisable(true);
        txtNombreCliente.setText(seleccionado.getNombre());
        txtTelefonoCliente.setText(seleccionado.getTelefono());

        btnRegistrarCliente.setText("Guardar cambios");
        btnCancelarCliente.setDisable(false);
        mostrarInfo("Editando cliente " + seleccionado.getNombre() + ".");
    }

    @FXML
    private void onEliminarCliente() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un cliente de la tabla para eliminar.");
            return;
        }

        try {
            service.eliminarCliente(seleccionado.getRut());
            if (clienteEnEdicion != null && clienteEnEdicion.getRut().equals(seleccionado.getRut())) {
                limpiarFormularioCliente();
            }
            cargarClientes();
            mostrarExito("Cliente " + seleccionado.getNombre() + " eliminado correctamente.");
        } catch (ReglaNegocioException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelarCliente() {
        limpiarFormularioCliente();
        mostrarInfo("Edición de cliente cancelada.");
    }

    // =====================================================================
    // MÉTODOS AUXILIARES
    // =====================================================================

    private EquipoCamping construirEquipoDesdeFormulario() {
        TipoEquipo tipo = Validaciones.opcionObligatoria(cbTipo.getValue(), "Tipo de equipo");
        String codigo = txtCodigo.getText();
        Cliente cliente = Validaciones.opcionObligatoria(cbCliente.getValue(), "Cliente");
        String marca = txtMarca.getText();
        int anioCompra = Validaciones.parsearEntero(txtAnioCompra.getText(), "Año de compra");
        int diasArriendo = Validaciones.parsearEntero(txtDiasArriendo.getText(), "Días de arriendo");

        EquipoCamping equipo = switch (tipo) {
            case CARPA -> {
                int capacidad = Validaciones.parsearEntero(txtCapacidad.getText(), "Capacidad");
                Temporada temporada = Validaciones.opcionObligatoria(cbTemporada.getValue(), "Temporada");
                yield new Carpa(codigo, marca, anioCompra, diasArriendo, cliente, capacidad, temporada);
            }
            case SACO_DORMIR -> {
                int temperatura = Validaciones.parsearEntero(txtTemperaturaMinima.getText(), "Temperatura mínima");
                Relleno relleno = Validaciones.opcionObligatoria(cbRelleno.getValue(), "Relleno");
                yield new SacoDormir(codigo, marca, anioCompra, diasArriendo, cliente, temperatura, relleno);
            }
            case COCINILLA -> {
                Combustible combustible = Validaciones.opcionObligatoria(cbCombustible.getValue(), "Combustible");
                int quemadores = Validaciones.parsearEntero(txtQuemadores.getText(), "Quemadores");
                yield new Cocinilla(codigo, marca, anioCompra, diasArriendo, cliente, combustible, quemadores);
            }
        };

        if (equipoEnEdicion != null && cbEstado.getValue() != null) {
            equipo.setEstado(cbEstado.getValue());
        }
        return equipo;
    }

    private void actualizarCamposPorTipo() {
        TipoEquipo tipo = cbTipo.getValue();
        boolean esCarpa = tipo == TipoEquipo.CARPA;
        boolean esSaco = tipo == TipoEquipo.SACO_DORMIR;
        boolean esCocinilla = tipo == TipoEquipo.COCINILLA;

        if (equipoEnEdicion == null && tipo != null) {
            txtCodigo.setPromptText("Ej: " + tipo.getPrefijo() + "-001");
        }

        txtCapacidad.setDisable(!esCarpa);
        cbTemporada.setDisable(!esCarpa);

        txtTemperaturaMinima.setDisable(!esSaco);
        cbRelleno.setDisable(!esSaco);

        cbCombustible.setDisable(!esCocinilla);
        txtQuemadores.setDisable(!esCocinilla);
    }

    private void limpiarFormularioEquipo() {
        equipoEnEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.getSelectionModel().clearSelection();
        cbTipo.setValue(null);
        txtCodigo.setDisable(false);
        txtCodigo.clear();
        txtCodigo.setPromptText("Ej: CAR-001");
        cbCliente.getSelectionModel().clearSelection();
        cbCliente.setValue(null);
        txtMarca.clear();
        txtAnioCompra.clear();
        txtDiasArriendo.clear();

        cbEstado.setItems(FXCollections.observableArrayList(EstadoArriendo.RESERVADO));
        cbEstado.setValue(EstadoArriendo.RESERVADO);
        cbEstado.setDisable(true);

        txtCapacidad.clear();
        cbTemporada.setValue(null);
        txtTemperaturaMinima.clear();
        cbRelleno.setValue(null);
        cbCombustible.setValue(null);
        txtQuemadores.clear();

        btnRegistrarEquipo.setText("Registrar");
        btnCancelarEquipo.setDisable(true);
        actualizarCamposPorTipo();
        tablaEquipos.getSelectionModel().clearSelection();
    }

    private void limpiarFormularioCliente() {
        clienteEnEdicion = null;
        txtRutCliente.setDisable(false);
        txtRutCliente.clear();
        txtNombreCliente.clear();
        txtTelefonoCliente.clear();

        btnRegistrarCliente.setText("Registrar cliente");
        btnCancelarCliente.setDisable(true);
        tablaClientes.getSelectionModel().clearSelection();
    }

    private void cargarEquipos() {
        try {
            datosEquipos.setAll(service.listarEquipos());
            tablaEquipos.refresh();
        } catch (PersistenciaException e) {
            datosEquipos.clear();
            mostrarError("Error al cargar equipos: " + e.getMessage());
        }
    }

    private void cargarClientes() {
        try {
            datosClientes.setAll(service.listarClientes());
            tablaClientes.refresh();
        } catch (PersistenciaException e) {
            datosClientes.clear();
            mostrarError("Error al cargar clientes: " + e.getMessage());
        }
    }

    // Evalúa polimórficamente la interfaz Higienizable (Carpa y SacoDormir sí; Cocinilla no)
    private String obtenerTextoLimpieza(EquipoCamping equipo) {
        if (equipo instanceof Higienizable higienizable) {
            return higienizable.requiereLimpiezaProfunda() ? "Sí" : "No";
        }
        return "No aplica";
    }

    private String resumirDetalle(EquipoCamping equipo) {
        if (equipo instanceof Carpa carpa) {
            return carpa.getCapacidad() + " pers. / " + carpa.getTemporada().getEtiqueta();
        }
        if (equipo instanceof SacoDormir saco) {
            return saco.getTemperaturaMinima() + " °C / " + saco.getRelleno().getEtiqueta();
        }
        if (equipo instanceof Cocinilla cocinilla) {
            return cocinilla.getCombustible().getEtiqueta() + " / " + cocinilla.getQuemadores() + " quem.";
        }
        return "";
    }

    private void mostrarExito(String mensaje) {
        aplicarEstiloMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        aplicarEstiloMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        aplicarEstiloMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void aplicarEstiloMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}