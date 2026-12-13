package cl.duoc.tomomed.controller;
import cl.duoc.tomomed.dao.*;
import cl.duoc.tomomed.model.*;
import cl.duoc.tomomed.model.MuestraMolecular.*;
import cl.duoc.tomomed.model.MuestraOrina.Recoleccion;
import cl.duoc.tomomed.model.MuestraSangre.Tubo;
import cl.duoc.tomomed.servicio.MuestraRepository;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.time.LocalDate;
import java.util.List;

public class FormController {
    @FXML private ComboBox<String> cbTipo, cbCentro, cbPrevision;
    @FXML private ComboBox<Estado> cbEstado;
    @FXML private ComboBox<Paciente> cbPaciente;
    @FXML private ComboBox<Tubo> cbTubo;
    @FXML private ComboBox<Recoleccion> cbRecoleccion;
    @FXML private ComboBox<Hisopado> cbHisopado;
    @FXML private ComboBox<Urgencia> cbUrgencia;
    @FXML private TextField txtCodigo, txtVolumen, txtRut, txtNombre, txtTelefono;
    @FXML private DatePicker dpFecha, dpNacimiento;
    @FXML private CheckBox chkAyuno, chkNuevo;
    @FXML private Label lblError;
    private MuestraRepository repo;
    private Muestra original;

    void iniciar(MuestraRepository repo, Muestra m) throws PersistenciaException {
        this.repo = repo; this.original = m;
        cbTipo.getItems().setAll("Sangre", "Orina", "Molecular");
        cbCentro.getItems().setAll(Muestra.CENTROS);
        cbPrevision.getItems().setAll(Muestra.PREVISIONES);
        cbEstado.getItems().setAll(Estado.values());
        cbTubo.getItems().setAll(Tubo.values());
        cbRecoleccion.getItems().setAll(Recoleccion.values());
        cbHisopado.getItems().setAll(Hisopado.values());
        cbUrgencia.getItems().setAll(Urgencia.values());
        cbPaciente.getItems().setAll(repo.obtenerPacientes());
        cbTipo.valueProperty().addListener((o, a, b) -> habilitar());
        chkNuevo.selectedProperty().addListener((o, a, b) -> habilitar());
        cbEstado.setValue(Estado.RECEPCIONADA);
        cbEstado.setDisable(m == null);
        dpFecha.setValue(LocalDate.now());
        if (m != null) cargar(m);
        habilitar();
    }
    private void cargar(Muestra m) {
        cbTipo.setValue(m.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(m.getCodigo());
        txtCodigo.setEditable(false);
        dpFecha.setValue(m.getFecha());
        cbCentro.setValue(m.getCentro());
        cbPrevision.setValue(m.getPrevision());
        chkAyuno.setSelected(m.isAyuno());
        cbEstado.setValue(m.getEstado());
        cbPaciente.getItems().stream().filter(p -> p.getId() == m.getPaciente().getId())
                .findFirst().ifPresent(cbPaciente::setValue);
        if (m instanceof MuestraSangre s) { txtVolumen.setText("" + s.getVolumen()); cbTubo.setValue(s.getTubo()); }
        else if (m instanceof MuestraOrina o) { txtVolumen.setText("" + o.getVolumen()); cbRecoleccion.setValue(o.getRecoleccion()); }
        else if (m instanceof MuestraMolecular x) { cbHisopado.setValue(x.getHisopado()); cbUrgencia.setValue(x.getUrgencia()); }
    }
    private void habilitar() {
        String t = cbTipo.getValue();
        txtVolumen.setDisable(!"Sangre".equals(t) && !"Orina".equals(t));
        cbTubo.setDisable(!"Sangre".equals(t));
        cbRecoleccion.setDisable(!"Orina".equals(t));
        cbHisopado.setDisable(!"Molecular".equals(t));
        cbUrgencia.setDisable(!"Molecular".equals(t));
        boolean nuevo = chkNuevo.isSelected();
        cbPaciente.setDisable(nuevo);
        txtRut.setDisable(!nuevo); txtNombre.setDisable(!nuevo);
        txtTelefono.setDisable(!nuevo); dpNacimiento.setDisable(!nuevo);
        if (original == null && t != null) txtCodigo.setText(siguienteCodigo(t));
    }
    private String siguienteCodigo(String tipo) {
        return repo.siguienteCodigo(tipo);
    }
    @FXML private void onGuardar() {
        try {
            Muestra m = crear();
            m.setEstado(cbEstado.getValue());
            if (original == null) repo.agregar(m); else repo.modificar(m, original);
            onCerrar();
        } catch (IllegalArgumentException | PersistenciaException e) { lblError.setText(e.getMessage()); }
    }
    private Muestra crear() {
        String t = cbTipo.getValue();
        if (t == null) throw new IllegalArgumentException("Selecciona el tipo.");
        Paciente p = cbPaciente.getValue();
        if (chkNuevo.isSelected()) {
            p = new Paciente(0, txtRut.getText(), txtNombre.getText(), dpNacimiento.getValue(), txtTelefono.getText());
            String rut = p.getRut();
            if (cbPaciente.getItems().stream().anyMatch(x -> x.getRut().equals(rut)))
                throw new IllegalArgumentException("Ese RUT ya está registrado: selecciónalo en la lista.");
        }
        String cod = txtCodigo.getText().trim(), centro = cbCentro.getValue(), prev = cbPrevision.getValue();
        LocalDate fecha = dpFecha.getValue();
        boolean ayuno = chkAyuno.isSelected();
        return switch (t) {
            case "Sangre" -> new MuestraSangre(cod, fecha, centro, prev, ayuno, p, volumen(), cbTubo.getValue());
            case "Orina" -> new MuestraOrina(cod, fecha, centro, prev, ayuno, p, volumen(), cbRecoleccion.getValue());
            default -> new MuestraMolecular(cod, fecha, centro, prev, ayuno, p, cbHisopado.getValue(), cbUrgencia.getValue());
        };
    }
    private double volumen() {
        try { return Double.parseDouble(txtVolumen.getText().trim().replace(',', '.')); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("El volumen debe ser un número."); }
    }
    @FXML private void onCerrar() { lblError.getScene().getWindow().hide(); }
}
