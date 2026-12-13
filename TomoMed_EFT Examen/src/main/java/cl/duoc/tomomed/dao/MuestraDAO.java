package cl.duoc.tomomed.dao;
import cl.duoc.tomomed.model.*;
import java.util.List;
public interface MuestraDAO {
    List<Muestra> obtenerTodas() throws PersistenciaException;
    List<Paciente> obtenerPacientes() throws PersistenciaException;
    void insertar(Muestra m) throws PersistenciaException;
    void actualizar(Muestra m) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
}
