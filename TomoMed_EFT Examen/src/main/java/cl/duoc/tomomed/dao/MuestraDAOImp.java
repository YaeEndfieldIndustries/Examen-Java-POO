package cl.duoc.tomomed.dao;
import cl.duoc.tomomed.conexion.ConexionBD;
import cl.duoc.tomomed.model.*;
import java.sql.*;
import java.util.*;

public class MuestraDAOImp implements MuestraDAO {
    @Override public List<Paciente> obtenerPacientes() throws PersistenciaException {
        try (Connection c = ConexionBD.getConnection(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM paciente ORDER BY nombre")) {
            List<Paciente> lista = new ArrayList<>();
            while (rs.next()) lista.add(paciente(rs, rs.getInt("id")));
            return lista;
        } catch (SQLException e) { throw error("leer los pacientes", e); }
    }
    @Override public List<Muestra> obtenerTodas() throws PersistenciaException {
        String sql = "SELECT m.*, p.rut, p.nombre, p.nacimiento, p.telefono, ce.nombre AS centro, pr.nombre AS prevision "
                + "FROM muestra m JOIN paciente p ON p.id = m.id_paciente "
                + "JOIN centro ce ON ce.id = m.id_centro JOIN prevision pr ON pr.id = m.id_prevision ORDER BY m.codigo";
        try (Connection c = ConexionBD.getConnection(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            List<Muestra> lista = new ArrayList<>();
            while (rs.next()) {
                String cod = rs.getString("codigo"), centro = rs.getString("centro"), prev = rs.getString("prevision");
                var fecha = rs.getDate("fecha_toma").toLocalDate();
                boolean ayuno = rs.getBoolean("ayuno");
                Paciente p = paciente(rs, rs.getInt("id_paciente"));
                Muestra m = switch (rs.getString("tipo")) {
                    case "Sangre" -> new MuestraSangre(cod, fecha, centro, prev, ayuno, p,
                            rs.getDouble("volumen"), MuestraSangre.Tubo.valueOf(rs.getString("tubo")));
                    case "Orina" -> new MuestraOrina(cod, fecha, centro, prev, ayuno, p,
                            rs.getDouble("volumen"), MuestraOrina.Recoleccion.valueOf(rs.getString("recoleccion")));
                    default -> new MuestraMolecular(cod, fecha, centro, prev, ayuno, p,
                            MuestraMolecular.Hisopado.valueOf(rs.getString("hisopado")),
                            MuestraMolecular.Urgencia.valueOf(rs.getString("urgencia")));
                };
                m.setEstado(Estado.valueOf(rs.getString("estado")));
                lista.add(m);
            }
            return lista;
        } catch (SQLException e) { throw error("leer las muestras", e); }
    }
    @Override public void insertar(Muestra m) throws PersistenciaException {
        guardar(m, "INSERT INTO muestra (tipo, fecha_toma, id_centro, id_prevision, ayuno, estado, id_paciente, volumen, "
                + "tubo, recoleccion, hisopado, urgencia, codigo) VALUES (?,?,(SELECT id FROM centro WHERE nombre=?),(SELECT id FROM prevision WHERE nombre=?),?,?,?,?,?,?,?,?,?)");
    }
    @Override public void actualizar(Muestra m) throws PersistenciaException {
        guardar(m, "UPDATE muestra SET tipo=?, fecha_toma=?, id_centro=(SELECT id FROM centro WHERE nombre=?), id_prevision=(SELECT id FROM prevision WHERE nombre=?), ayuno=?, estado=?, id_paciente=?, "
                + "volumen=?, tubo=?, recoleccion=?, hisopado=?, urgencia=? WHERE codigo=?");
    }
    private void guardar(Muestra m, String sql) throws PersistenciaException {
        Connection c = null;
        try {
            c = ConexionBD.getConnection();
            c.setAutoCommit(false);   // si algo falla, al cerrar sin commit no se guarda nada
            Paciente p = m.getPaciente();
            int idPaciente = p.getId();
            if (idPaciente == 0) {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO paciente (rut, nombre, nacimiento, telefono) VALUES (?,?,?,?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, p.getRut()); ps.setString(2, p.getNombre());
                    ps.setDate(3, java.sql.Date.valueOf(p.getNacimiento())); ps.setString(4, p.getTelefono());
                    ps.executeUpdate();
                    try (ResultSet k = ps.getGeneratedKeys()) { k.next(); idPaciente = k.getInt(1); }
                }
            }
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                Object[] d = {m.getTipo(), java.sql.Date.valueOf(m.getFecha()), m.getCentro(), m.getPrevision(),
                        m.isAyuno(), m.getEstado().name(), idPaciente, null, null, null, null, null, m.getCodigo()};
                if (m instanceof MuestraSangre s) { d[7] = s.getVolumen(); d[8] = s.getTubo().name(); }
                else if (m instanceof MuestraOrina o) { d[7] = o.getVolumen(); d[9] = o.getRecoleccion().name(); }
                else if (m instanceof MuestraMolecular x) { d[10] = x.getHisopado().name(); d[11] = x.getUrgencia().name(); }
                for (int i = 0; i < d.length; i++) ps.setObject(i + 1, d[i]);
                if (ps.executeUpdate() != 1) throw new PersistenciaException("No se pudo guardar la muestra.");
            }
            c.commit();
        } catch (SQLException e) { throw error("guardar la muestra", e); }
        finally { ConexionBD.cerrar(c); }
    }
    @Override public void eliminar(String codigo) throws PersistenciaException {
        try (Connection c = ConexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM muestra WHERE codigo=?")) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() == 0) throw new PersistenciaException("La muestra ya no existe.");
        } catch (SQLException e) { throw error("eliminar la muestra", e); }
    }
    private Paciente paciente(ResultSet rs, int id) throws SQLException {
        return new Paciente(id, rs.getString("rut"), rs.getString("nombre"),
                rs.getDate("nacimiento").toLocalDate(), rs.getString("telefono"));
    }
    private PersistenciaException error(String accion, SQLException e) {
        return new PersistenciaException("No se pudo " + accion + ": " + e.getMessage(), e);
    }
}
