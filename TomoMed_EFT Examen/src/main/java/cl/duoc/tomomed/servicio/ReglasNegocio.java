package cl.duoc.tomomed.servicio;
import cl.duoc.tomomed.model.*;
import java.util.List;
import java.util.Map;
public final class ReglasNegocio {
    public static final boolean R1 = false, R2 = true, R3 = false, R4 = false;
    private static final Map<String, Integer> CAPACIDAD = Map.of("Sangre", 25, "Orina", 15, "Molecular", 10);

    public static void validar(Muestra nueva, Muestra anterior, List<Muestra> todas) {
        if (R1 && anterior != null) {
            validarModificable(anterior);
            int salto = nueva.getEstado().ordinal() - anterior.getEstado().ordinal();
            if (salto != 0 && salto != 1) throw new IllegalArgumentException("El estado solo puede avanzar un paso.");
        }
        if (nueva.getEstado() == Estado.ENTREGADA) return;
        List<Muestra> activas = todas.stream()
                .filter(m -> m.getEstado() != Estado.ENTREGADA && !m.getCodigo().equals(nueva.getCodigo())).toList();
        if (R2 && activas.stream().filter(m -> m.getPaciente().getRut().equals(nueva.getPaciente().getRut())).count() >= 4)
            throw new IllegalArgumentException("El paciente ya tiene 4 muestras activas.");
        if (R3 && activas.stream().filter(m -> m.getTipo().equals(nueva.getTipo())).count() >= CAPACIDAD.get(nueva.getTipo()))
            throw new IllegalArgumentException("No queda capacidad para muestras de tipo " + nueva.getTipo() + ".");
    }
    public static void validarModificable(Muestra m) {
        if (R1 && m.getEstado() == Estado.ENTREGADA)
            throw new IllegalArgumentException("Una muestra entregada no se puede editar ni eliminar.");
    }
    public static double valorFinal(Muestra m, List<Muestra> todas) {
        long delPaciente = todas.stream().filter(x -> x.getPaciente().getRut().equals(m.getPaciente().getRut())).count();
        return R4 && delPaciente >= 3 ? m.calcularCosto() * 0.9 : m.calcularCosto();
    }
}
