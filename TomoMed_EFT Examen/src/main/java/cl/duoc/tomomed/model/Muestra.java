package cl.duoc.tomomed.model;
import java.time.LocalDate;
import java.util.List;
public abstract class Muestra implements Informable {
    public static final List<String> CENTROS = List.of("Santiago Centro", "Providencia", "Las Condes", "Ñuñoa",
            "Maipú", "La Florida", "Puente Alto", "Valparaíso", "Viña del Mar", "Quilpué", "Villa Alemana", "San Antonio");
    public static final List<String> PREVISIONES = List.of("Fonasa", "Isapre", "Particular");
    private final String codigo, centro, prevision;
    private final LocalDate fecha;
    private final boolean ayuno;
    private final Paciente paciente;
    private Estado estado = Estado.RECEPCIONADA;

    protected Muestra(String prefijo, String codigo, LocalDate fecha, String centro, String prevision,
                      boolean ayuno, Paciente paciente) {
        if (codigo == null || !codigo.matches(prefijo + "-\\d{5}"))
            throw new IllegalArgumentException("El código debe tener el formato " + prefijo + "-00000.");
        if (fecha == null || fecha.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("Ingresa una fecha de toma no futura.");
        if (!CENTROS.contains(centro)) throw new IllegalArgumentException("Selecciona el centro de origen.");
        if (!PREVISIONES.contains(prevision)) throw new IllegalArgumentException("Selecciona la previsión.");
        if (paciente == null) throw new IllegalArgumentException("Selecciona un paciente.");
        this.codigo = codigo; this.fecha = fecha; this.centro = centro;
        this.prevision = prevision; this.ayuno = ayuno; this.paciente = paciente;
    }
    protected static void validarRango(double v, double min, double max) {
        if (!(v >= min && v <= max))
            throw new IllegalArgumentException("El volumen debe estar entre " + (int) min + " y " + (int) max + " ml.");
    }
    protected static <T> T obligatorio(T valor, String mensaje) {
        if (valor == null) throw new IllegalArgumentException(mensaje);
        return valor;
    }
    public String getCodigo() { return codigo; }
    public LocalDate getFecha() { return fecha; }
    public String getCentro() { return centro; }
    public String getPrevision() { return prevision; }
    public boolean isAyuno() { return ayuno; }
    public Paciente getPaciente() { return paciente; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = obligatorio(estado, "Selecciona el estado."); }
    public abstract String getTipo();
    public abstract double calcularCosto();
}
