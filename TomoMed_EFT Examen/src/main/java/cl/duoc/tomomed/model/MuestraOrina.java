package cl.duoc.tomomed.model;
import java.time.LocalDate;
public class MuestraOrina extends Muestra {
    public enum Recoleccion { PRIMERA_ORINA, AISLADA, HORAS_24 }
    private final double volumen;
    private final Recoleccion recoleccion;
    public MuestraOrina(String codigo, LocalDate fecha, String centro, String prevision, boolean ayuno, Paciente paciente, double volumen, Recoleccion recoleccion) {
        super("OR", codigo, fecha, centro, prevision, ayuno, paciente);
        validarRango(volumen, 10, 2500);
        this.volumen = volumen;
        this.recoleccion = obligatorio(recoleccion, "Selecciona el tipo de recolección.");
    }
    public double getVolumen() { return volumen; }
    public Recoleccion getRecoleccion() { return recoleccion; }
    @Override public String getTipo() { return "Orina"; }
    @Override public double calcularCosto() { return recoleccion == Recoleccion.HORAS_24 ? 14500 : 8500; }
    @Override public String instruccionesManipulacion() { return "Mantener refrigerada."; }
}
