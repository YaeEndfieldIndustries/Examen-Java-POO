package cl.duoc.tomomed.controller;
import cl.duoc.tomomed.Contexto;
import cl.duoc.tomomed.dao.*;
import cl.duoc.tomomed.servicio.MuestraRepository;
import cl.duoc.tomomed.model.*;
import cl.duoc.tomomed.servicio.ReglasNegocio;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.*;
import java.util.*;
import java.util.function.Function;

public class MainController {
    private final MuestraRepository repo = Contexto.getRepo();
    private List<Muestra> todas = new ArrayList<>();
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltro;
    @FXML private TableView<Muestra> tabla;
    @FXML private TableColumn<Muestra, String> colCodigo, colTipo, colPaciente, colEstado, colValor;
    @FXML private Label lblIndicadores, lblMensaje;

    @FXML private void initialize() {
        columna(colCodigo, Muestra::getCodigo);
        columna(colTipo, Muestra::getTipo);
        columna(colPaciente, m -> m.getPaciente().toString());
        columna(colEstado, m -> m.getEstado().toString());
        columna(colValor, m -> pesos(repo.valorFinal(m)));
        tabla.setRowFactory(t -> new TableRow<>() {
            @Override protected void updateItem(Muestra m, boolean vacia) {
                super.updateItem(m, vacia);
                getStyleClass().removeIf(s -> s.startsWith("estado-"));
                if (m != null && !vacia) getStyleClass().add("estado-" + m.getEstado().name().toLowerCase(Locale.ROOT));
            }
        });
        cbFiltro.getItems().setAll("Todos", "Sangre", "Orina", "Molecular");
        cbFiltro.setValue("Todos");
        cbFiltro.valueProperty().addListener((o, a, b) -> filtrar());
        txtBuscar.textProperty().addListener((o, a, b) -> filtrar());
        cargar();
    }
    private void columna(TableColumn<Muestra, String> col, Function<Muestra, String> dato) {
        col.setCellValueFactory(c -> new SimpleStringProperty(dato.apply(c.getValue())));
    }
    private void cargar() {
        try { repo.cargar(); }
        catch (PersistenciaException e) { lblMensaje.setText(e.getMessage()); }
        todas = repo.obtenerTodas();
        filtrar();
        double suma = todas.stream().mapToDouble(repo::valorFinal).sum();
        lblIndicadores.setText("Muestras registradas: " + todas.size() + "   |   Valor total: " + pesos(suma));
    }
    private void filtrar() {
        tabla.setItems(FXCollections.observableArrayList(repo.buscar(txtBuscar.getText(), cbFiltro.getValue())));
    }
    private String pesos(double v) { return String.format(Locale.forLanguageTag("es-CL"), "$%,.0f", v); }

    @FXML private void onNueva() { abrirFormulario(null); }
    @FXML private void onEditar() {
        Muestra m = seleccionada();
        if (m != null) abrirFormulario(m);
    }
    @FXML private void onEliminar() {
        Muestra m = seleccionada();
        if (m == null) return;
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar la muestra " + m.getCodigo() + "?");
        if (alerta.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        try {
            repo.eliminar(m);
            cargar();
            lblMensaje.setText("Muestra eliminada.");
        } catch (PersistenciaException e) { lblMensaje.setText(e.getMessage()); }
    }
    private Muestra seleccionada() {
        Muestra m = tabla.getSelectionModel().getSelectedItem();
        try {
            if (m == null) throw new IllegalArgumentException("Selecciona una muestra de la tabla.");
            ReglasNegocio.validarModificable(m);
            return m;
        } catch (IllegalArgumentException e) { lblMensaje.setText(e.getMessage()); return null; }
    }
    private void abrirFormulario(Muestra m) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/tomomed/view/form-view.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle(m == null ? "Registrar muestra" : "Editar muestra");
            stage.initModality(Modality.APPLICATION_MODAL);
            loader.<FormController>getController().iniciar(repo, m);
            stage.showAndWait();
            cargar();
        } catch (Exception e) { lblMensaje.setText("No se pudo abrir el formulario: " + e.getMessage()); }
    }
}
