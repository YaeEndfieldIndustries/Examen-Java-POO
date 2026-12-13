package cl.duoc.tomomed.model;
import java.time.LocalDate;
public class Paciente {
    private int id;
    private final String rut, nombre, telefono;
    private final LocalDate nacimiento;
    public Paciente(int id, String rut, String nombre, LocalDate nacimiento, String telefono) {
        this.id = id;
        this.rut = rut == null ? "" : rut.replace(".", "").trim().toUpperCase();
        if (!rutValido(this.rut)) throw new IllegalArgumentException("RUT inválido. Usa el formato 12345678-5.");
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("Ingresa el nombre del paciente.");
        if (nacimiento == null || nacimiento.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("Ingresa una fecha de nacimiento no futura.");
        if (telefono == null || !telefono.trim().matches("\\d{9}"))
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos.");
        this.nombre = nombre.trim(); this.nacimiento = nacimiento; this.telefono = telefono.trim();
    }
    private static boolean rutValido(String rut) {
        if (!rut.matches("\\d{7,8}-[\\dK]")) return false;
        int suma = 0, factor = 2;
        for (int i = rut.length() - 3; i >= 0; i--) {
            suma += (rut.charAt(i) - '0') * factor;
            factor = factor == 7 ? 2 : factor + 1;
        }
        int r = 11 - suma % 11;
        char dv = r == 11 ? '0' : r == 10 ? 'K' : (char) ('0' + r);
        return rut.charAt(rut.length() - 1) == dv;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getRut() { return rut; }
    public String getNombre() { return nombre; }
    public LocalDate getNacimiento() { return nacimiento; }
    public String getTelefono() { return telefono; }
    @Override public String toString() { return rut + " · " + nombre; }
}
