package cl.duoc.andes.controller;

import cl.duoc.andes.App;
import cl.duoc.andes.dao.ClienteMysqlDAO;
import cl.duoc.andes.dao.EquipoDAO;
import cl.duoc.andes.dao.EquipoMysqlDAO;
import cl.duoc.andes.dao.PersistenciaException;
import cl.duoc.andes.model.Carpa;
import cl.duoc.andes.model.Equipo;
import cl.duoc.andes.model.Higienizable;
import cl.duoc.andes.model.Mochila;
import cl.duoc.andes.model.SacoDormir;
import cl.duoc.andes.service.ArriendoService;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class MainController {
    private final EquipoDAO equipoDao = new EquipoMysqlDAO();
    private final ArriendoService servicio = new ArriendoService(equipoDao, new ClienteMysqlDAO());

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final String TODOS = "Todos";

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private Button btnEditar;
    @FXML private Button btnAvanzar;
    @FXML private Button btnEliminar;

    @FXML private TableView<Equipo> tabla;
    @FXML private TableColumn<Equipo, String> colCodigo;
    @FXML private TableColumn<Equipo, String> colTipo;
    @FXML private TableColumn<Equipo, String> colMarca;
    @FXML private TableColumn<Equipo, String> colCliente;
    @FXML private TableColumn<Equipo, Integer> colDias;
    @FXML private TableColumn<Equipo, String> colEstado;
    @FXML private TableColumn<Equipo, String> colHigienizado;
    @FXML private TableColumn<Equipo, String> colValor;

    @FXML private Label lblTotalEquipos;
    @FXML private Label lblValorTotal;
    @FXML private Label lblMostrando;
    @FXML private Label lblMensaje;

    private List<Equipo> equipos = List.of();
    private Map<Integer, Double> valores = Map.of();

    @FXML
    private void initialize() {
        cbFiltroTipo.setItems(FXCollections.observableArrayList(TODOS, Carpa.TIPO, SacoDormir.TIPO, Mochila.TIPO));
        cbFiltroTipo.setValue(TODOS);

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colMarca.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMarca()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getNombreCompleto()));
        colDias.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDiasArriendo()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colHigienizado.setCellValueFactory(c -> new SimpleStringProperty(describirHigiene(c.getValue())));

        colValor.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(valores.getOrDefault(c.getValue().getId(), 0.0))));
        colValor.setStyle("-fx-alignment: CENTER-RIGHT;");

        tabla.setPlaceholder(new Label("No hay equipos para mostrar."));

        colCliente.prefWidthProperty().bind(tabla.widthProperty().subtract(
                colCodigo.getPrefWidth() + colTipo.getPrefWidth() + colMarca.getPrefWidth() + colDias.getPrefWidth()
                        + colEstado.getPrefWidth() + colHigienizado.getPrefWidth() + colValor.getPrefWidth() + 22));

        tabla.setRowFactory(t -> new TableRow<Equipo>() {
            @Override
            protected void updateItem(Equipo equipo, boolean vacio) {
                super.updateItem(equipo, vacio);
                getStyleClass().removeIf(clase -> clase.startsWith("estado-"));
                if (!vacio && equipo != null) {
                    getStyleClass().add(claseDeEstado(equipo.getEstado()));
                }
            }
        });

        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
        cbFiltroTipo.valueProperty().addListener((obs, anterior, actual) -> aplicarFiltro());

        btnEditar.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull());
        btnAvanzar.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull());
        btnEliminar.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull());

        cargarTabla();
    }

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Equipo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un equipo de la tabla para editar.");
            return;
        }
        try {
            servicio.validarModificable(seleccionado, "editarse");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onAvanzarEstado() {
        Equipo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un equipo de la tabla para avanzar su estado.");
            return;
        }
        try {
            servicio.avanzarEstado(seleccionado);
            cargarTabla();
            seleccionarPorId(seleccionado.getId());
            mostrarExito(describir(seleccionado) + " avanzó al siguiente estado.");
        } catch (PersistenciaException | IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Equipo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un equipo de la tabla para eliminar.");
            return;
        }
        try {
            servicio.validarModificable(seleccionado, "eliminarse");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar " + describir(seleccionado) + "? Esta acción no se puede deshacer.",
                ButtonType.YES, ButtonType.NO);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Confirmar eliminación");
        confirmacion.getDialogPane().getStylesheets().add(App.class.getResource(App.HOJA_DE_ESTILOS).toExternalForm());
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.YES) {
            mostrarInfo("Eliminación cancelada.");
            return;
        }
        try {
            servicio.eliminar(seleccionado);
            cargarTabla();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (PersistenciaException | IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    private void abrirFormulario(Equipo enEdicion) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/formulario-view.fxml"));
            Parent raiz = loader.load();
            FormularioController formulario = loader.getController();
            formulario.configurar(servicio, enEdicion);

            Stage ventana = new Stage();
            ventana.initOwner(tabla.getScene().getWindow());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setTitle(enEdicion == null ? "Nuevo equipo" : "Editar equipo " + enEdicion.getCodigo());
            Scene escena = new Scene(raiz);
            escena.getStylesheets().add(App.class.getResource(App.HOJA_DE_ESTILOS).toExternalForm());
            ventana.setScene(escena);
            ventana.setResizable(false);
            ventana.showAndWait();

            if (formulario.getGuardado() != null) {
                cargarTabla();
                seleccionarPorId(formulario.getGuardado().getId());
                mostrarExito(describir(formulario.getGuardado())
                        + (enEdicion == null ? " registrado correctamente." : " actualizado correctamente."));
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            equipos = servicio.obtenerEquipos();
            valores = servicio.calcularValores(equipos);
        } catch (PersistenciaException e) {
            equipos = List.of();
            valores = Map.of();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
        double suma = valores.values().stream().mapToDouble(Double::doubleValue).sum();
        lblTotalEquipos.setText(String.valueOf(equipos.size()));
        lblValorTotal.setText(formatearCosto(suma));
        aplicarFiltro();
    }

    private void aplicarFiltro() {
        String tipo = TODOS.equals(cbFiltroTipo.getValue()) ? null : cbFiltroTipo.getValue();
        List<Equipo> visibles = servicio.filtrar(equipos, txtBuscar.getText(), tipo);
        tabla.setItems(FXCollections.observableArrayList(visibles));
        lblMostrando.setText("Mostrando " + visibles.size() + " de " + equipos.size());
    }

    private void seleccionarPorId(int id) {
        for (Equipo equipo : tabla.getItems()) {
            if (equipo.getId() == id) {
                tabla.getSelectionModel().select(equipo);
                tabla.scrollTo(equipo);
                return;
            }
        }
    }

    private String describirHigiene(Equipo equipo) {
        if (equipo instanceof Higienizable h) {
            return h.isHigienizado() ? "Sí" : "No";
        }
        return "No aplica";
    }

    private String claseDeEstado(String estado) {
        return "estado-" + estado.toLowerCase(LOCALE_CL).replace(' ', '-');
    }

    private String describir(Equipo equipo) {
        return equipo.getCodigo() + " (" + equipo.getTipo() + ")";
    }
    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-exito");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-info");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-error");
    }

    private void mostrarMensaje(String mensaje, String clase) {
        lblMensaje.getStyleClass().setAll("label", "mensaje", clase);
        lblMensaje.setText(mensaje);
    }
}
