package cl.duoc.tomomed.model;
import java.time.LocalDate;
public class MuestraMolecular extends Muestra {
    public enum Hisopado { NASOFARINGEO, FARINGEO, CULTIVO }
    public enum Urgencia { NORMAL, URGENTE }
    private final Hisopado hisopado;
    private final Urgencia urgencia;
    public MuestraMolecular(String codigo, LocalDate fecha, String centro, String prevision, boolean ayuno, Paciente paciente, Hisopado hisopado, Urgencia urgencia) {
        super("MO", codigo, fecha, centro, prevision, ayuno, paciente);
        this.hisopado = obligatorio(hisopado, "Selecciona el tipo de hisopado o tejido.");
        this.urgencia = obligatorio(urgencia, "Selecciona el nivel de urgencia.");
    }
    public Hisopado getHisopado() { return hisopado; }
    public Urgencia getUrgencia() { return urgencia; }
    @Override public String getTipo() { return "Molecular"; }
    @Override public double calcularCosto() { return urgencia == Urgencia.URGENTE ? 35000 : 25000; }
    @Override public String instruccionesManipulacion() { return "Usar medio de transporte y bioseguridad."; }
}
