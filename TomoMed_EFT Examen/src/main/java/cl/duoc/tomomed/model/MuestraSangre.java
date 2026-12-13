package cl.duoc.tomomed.model;
import java.time.LocalDate;
public class MuestraSangre extends Muestra {
    public enum Tubo { LILA, ROJA, CELESTE }
    private final double volumen;
    private final Tubo tubo;
    public MuestraSangre(String codigo, LocalDate fecha, String centro, String prevision, boolean ayuno, Paciente paciente, double volumen, Tubo tubo) {
        super("SA", codigo, fecha, centro, prevision, ayuno, paciente);
        validarRango(volumen, 2, 30);
        this.volumen = volumen;
        this.tubo = obligatorio(tubo, "Selecciona el tipo de tubo.");
    }
    public double getVolumen() { return volumen; }
    public Tubo getTubo() { return tubo; }
    @Override public String getTipo() { return "Sangre"; }
    @Override public double calcularCosto() {
        double costo = 12000;
        if (tubo == Tubo.CELESTE) costo += 4500;
        if (getPrevision().equals("Fonasa")) costo -= 3000;
        return costo;
    }
    @Override public String instruccionesManipulacion() { return "Homogeneizar el tubo y no agitar."; }
}
