package cl.duoc.andes.controller;

import cl.duoc.andes.dao.PersistenciaException;
import cl.duoc.andes.model.Carpa;
import cl.duoc.andes.model.Cliente;
import cl.duoc.andes.model.Equipo;
import cl.duoc.andes.model.Mochila;
import cl.duoc.andes.model.SacoDormir;
import cl.duoc.andes.service.ArriendoService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class FormularioController {

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private Label lblFormatoCodigo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtDias;
    @FXML private ComboBox<String> cbEstado;

    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private CheckBox chkClienteNuevo;
    @FXML private VBox boxClienteNuevo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefono;

    @FXML private VBox boxCarpa;
    @FXML private TextField txtPersonas;
    @FXML private ComboBox<String> cbTemporada;
    @FXML private VBox boxSaco;
    @FXML private TextField txtConfort;
    @FXML private ComboBox<String> cbRelleno;
    @FXML private VBox boxMochila;
    @FXML private TextField txtLitros;
    @FXML private ComboBox<String> cbUso;

    @FXML private Label lblMensaje;

    private ArriendoService servicio;
    private Equipo enEdicion;
    private Equipo guardado;
    public Equipo getGuardado() {
        return guardado;
    }

    public void configurar(ArriendoService servicio, Equipo enEdicion) {
        this.servicio = servicio;
        this.enEdicion = enEdicion;

        cbTipo.setItems(FXCollections.observableArrayList(Carpa.TIPO, SacoDormir.TIPO, Mochila.TIPO));
        cbTemporada.setItems(FXCollections.observableArrayList(Carpa.TEMPORADAS));
        cbRelleno.setItems(FXCollections.observableArrayList(SacoDormir.RELLENOS));
        cbUso.setItems(FXCollections.observableArrayList(Mochila.USOS));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> {
            actualizarCamposPorTipo();
            actualizarFormatoCodigo(anterior, actual);
        });
        chkClienteNuevo.selectedProperty().addListener((obs, anterior, actual) -> actualizarCamposCliente());

        try {
            cbCliente.setItems(FXCollections.observableArrayList(servicio.obtenerClientes()));
            if (cbCliente.getItems().isEmpty()) {
                chkClienteNuevo.setSelected(true);
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }

        if (enEdicion == null) {
            lblTitulo.setText("Nuevo equipo");
            cbEstado.setItems(FXCollections.observableArrayList(Equipo.ESTADOS.get(0)));
            cbEstado.setValue(Equipo.ESTADOS.get(0));
            cbEstado.setDisable(true);
        } else {
            cargarEnFormulario(enEdicion);
        }
        actualizarCamposPorTipo();
        actualizarCamposCliente();
    }


    @FXML
    private void onGuardar() {
        Equipo equipo;
        try {
            equipo = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }
        try {
            if (enEdicion == null) {
                servicio.registrar(equipo);
            } else {
                equipo.setId(enEdicion.getId());
                servicio.actualizar(equipo);
            }
            guardado = equipo;
            cerrar();
        } catch (PersistenciaException | IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private Equipo crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo.");
        }
        String codigo = txtCodigo.getText();
        String marca = txtMarca.getText();
        int dias = leerEntero(txtDias.getText(), "Días de arriendo: debe ser un número entero.");
        Cliente cliente = obtenerCliente();

        Equipo equipo;
        if (Carpa.TIPO.equals(tipo)) {
            equipo = new Carpa(codigo, marca, dias, cliente,
                    leerEntero(txtPersonas.getText(), "Personas: debe ser un número entero."), cbTemporada.getValue());
        } else if (SacoDormir.TIPO.equals(tipo)) {
            equipo = new SacoDormir(codigo, marca, dias, cliente,
                    leerEntero(txtConfort.getText(), "Confort: debe ser un número entero."), cbRelleno.getValue());
        } else {
            equipo = new Mochila(codigo, marca, dias, cliente,
                    leerEntero(txtLitros.getText(), "Litros: debe ser un número entero."), cbUso.getValue());
        }
        equipo.setEstado(cbEstado.getValue());
        return equipo;
    }

    private Cliente obtenerCliente() {
        if (chkClienteNuevo.isSelected()) {
            return new Cliente(txtRut.getText(), txtNombreCliente.getText(), txtTelefono.getText());
        }
        if (cbCliente.getValue() == null) {
            throw new IllegalArgumentException("Selecciona un cliente de la lista o registra uno nuevo.");
        }
        return cbCliente.getValue();
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esCarpa = Carpa.TIPO.equals(cbTipo.getValue());
        boolean esSaco = SacoDormir.TIPO.equals(cbTipo.getValue());
        boolean esMochila = Mochila.TIPO.equals(cbTipo.getValue());
        boxCarpa.setDisable(!esCarpa);
        boxSaco.setDisable(!esSaco);
        boxMochila.setDisable(!esMochila);
    }

    private void actualizarCamposCliente() {
        boolean nuevo = chkClienteNuevo.isSelected();
        cbCliente.setDisable(nuevo);
        boxClienteNuevo.setDisable(!nuevo);
    }

    private void actualizarFormatoCodigo(String anterior, String actual) {
        String prefijo = prefijoDe(actual);
        if (prefijo == null) {
            return;
        }
        lblFormatoCodigo.setText("Formato: " + prefijo + "-0000 (ejemplo: " + prefijo + "-0012)");
        txtCodigo.setPromptText(prefijo + "-0012");
        if (enEdicion == null) {
            String texto = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim();
            String prefijoAnterior = prefijoDe(anterior);
            if (texto.isEmpty() || (prefijoAnterior != null && texto.equalsIgnoreCase(prefijoAnterior + "-"))) {
                txtCodigo.setText(prefijo + "-");
                txtCodigo.positionCaret(txtCodigo.getText().length());
            }
        }
    }

    private String prefijoDe(String tipo) {
        if (Carpa.TIPO.equals(tipo)) {
            return Carpa.PREFIJO;
        }
        if (SacoDormir.TIPO.equals(tipo)) {
            return SacoDormir.PREFIJO;
        }
        if (Mochila.TIPO.equals(tipo)) {
            return Mochila.PREFIJO;
        }
        return null;
    }

    private void cargarEnFormulario(Equipo equipo) {
        lblTitulo.setText("Editar equipo " + equipo.getCodigo());
        cbTipo.setValue(equipo.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(equipo.getCodigo());
        txtCodigo.setDisable(true);
        txtMarca.setText(equipo.getMarca());
        txtDias.setText(String.valueOf(equipo.getDiasArriendo()));

        cbEstado.setItems(FXCollections.observableArrayList(equipo.getEstado(), equipo.siguienteEstado()));
        cbEstado.setValue(equipo.getEstado());

        chkClienteNuevo.setVisible(false);
        chkClienteNuevo.setManaged(false);
        boxClienteNuevo.setVisible(false);
        boxClienteNuevo.setManaged(false);
        cbCliente.getSelectionModel().select(equipo.getCliente());

        if (equipo instanceof Carpa carpa) {
            txtPersonas.setText(String.valueOf(carpa.getPersonas()));
            cbTemporada.setValue(carpa.getTemporada());
        } else if (equipo instanceof SacoDormir saco) {
            txtConfort.setText(String.valueOf(saco.getConfort()));
            cbRelleno.setValue(saco.getRelleno());
        } else if (equipo instanceof Mochila mochila) {
            txtLitros.setText(String.valueOf(mochila.getLitros()));
            cbUso.setValue(mochila.getUso());
        }
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setText(mensaje);
    }
    private void cerrar() {
        ((Stage) lblMensaje.getScene().getWindow()).close();
    }
}
