package cl.duoc.tomomed.servicio;
import cl.duoc.tomomed.dao.*;
import cl.duoc.tomomed.model.*;
import java.util.*;

public class MuestraRepository {
    private final MuestraDAO dao;
    private final List<Muestra> muestras = new ArrayList<>();

    public MuestraRepository(MuestraDAO dao) { this.dao = dao; }

    public void cargar() throws PersistenciaException {
        List<Muestra> desdeBD = dao.obtenerTodas();
        muestras.clear();
        muestras.addAll(desdeBD);
    }
    public List<Muestra> obtenerTodas() { return List.copyOf(muestras); }
    public List<Paciente> obtenerPacientes() throws PersistenciaException { return dao.obtenerPacientes(); }

    public List<Muestra> buscar(String texto) { return buscar(texto, "Todos"); }
    public List<Muestra> buscar(String texto, String tipo) {
        String q = texto.trim().toLowerCase();
        List<Muestra> resultado = new ArrayList<>();
        for (Muestra m : muestras) {
            boolean tipoOk = tipo.equals("Todos") || m.getTipo().equals(tipo);
            if (tipoOk && (m.getCodigo() + " " + m.getPaciente()).toLowerCase().contains(q)) resultado.add(m);
        }
        return resultado;
    }
    public String siguienteCodigo(String tipo) {
        int mayor = 0;
        for (Muestra m : muestras)
            if (m.getTipo().equals(tipo)) mayor = Math.max(mayor, Integer.parseInt(m.getCodigo().substring(3)));
        return String.format("%s-%05d", tipo.substring(0, 2).toUpperCase(), mayor + 1);
    }
    public void agregar(Muestra m) throws PersistenciaException {
        for (Muestra x : muestras)
            if (x.getCodigo().equals(m.getCodigo())) throw new IllegalArgumentException("Ese código ya existe.");
        ReglasNegocio.validar(m, null, muestras);
        dao.insertar(m);
        cargar();
    }
    public void modificar(Muestra nueva, Muestra anterior) throws PersistenciaException {
        ReglasNegocio.validar(nueva, anterior, muestras);
        dao.actualizar(nueva);
        cargar();
    }
    public void eliminar(Muestra m) throws PersistenciaException {
        ReglasNegocio.validarModificable(m);
        dao.eliminar(m.getCodigo());
        Iterator<Muestra> it = muestras.iterator();
        while (it.hasNext()) if (it.next().getCodigo().equals(m.getCodigo())) it.remove();
    }
    public double valorFinal(Muestra m) { return ReglasNegocio.valorFinal(m, muestras); }
}
