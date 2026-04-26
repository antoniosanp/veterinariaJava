package dao.impl;

import dao.DiagnosticoDAO;
import model.entity.Diagnostico;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DiagnosticoDAOImpl extends GenericDAOImpl<Diagnostico, Integer> implements DiagnosticoDAO {

    private static final String INSERT      = "INSERT INTO diagnostico (datalles, fk_cita) VALUES (?, ?)";
    private static final String UPDATE      = "UPDATE diagnostico SET datalles=?, fk_cita=? WHERE id_diagnostico=?";
    private static final String DELETE      = "DELETE FROM diagnostico WHERE id_diagnostico=?";
    private static final String FIND_BY_ID  = "SELECT * FROM diagnostico WHERE id_diagnostico=?";
    private static final String FIND_ALL    = "SELECT * FROM diagnostico";
    private static final String FIND_BY_MAS =
        "SELECT d.* FROM diagnostico d JOIN cita c ON d.fk_cita = c.id_cita WHERE c.fk_mascota=?";

    @Override
    protected Diagnostico mapRow(ResultSet rs) throws SQLException {
        return new Diagnostico(
            rs.getInt("id_diagnostico"),
            rs.getString("datalles"),
            rs.getInt("fk_cita")
        );
    }

    @Override protected String getInsertSQL()   { return INSERT; }
    @Override protected String getUpdateSQL()   { return UPDATE; }
    @Override protected String getDeleteSQL()   { return DELETE; }
    @Override protected String getFindByIdSQL() { return FIND_BY_ID; }
    @Override protected String getFindAllSQL()  { return FIND_ALL; }

    @Override
    protected void setInsertParams(PreparedStatement ps, Diagnostico d) throws SQLException {
        ps.setString(1, d.getDatalles());
        ps.setInt(2, d.getFkCita());
    }

    @Override
    protected void setUpdateParams(PreparedStatement ps, Diagnostico d) throws SQLException {
        ps.setString(1, d.getDatalles());
        ps.setInt(2, d.getFkCita());
        ps.setInt(3, d.getIdDiagnostico());
    }

    @Override
    protected void setDeleteParam(PreparedStatement ps, Integer id) throws SQLException {
        ps.setInt(1, id);
    }

    @Override
    protected void setFindByIdParam(PreparedStatement ps, Integer id) throws SQLException {
        ps.setInt(1, id);
    }

    @Override
    protected void setGeneratedKey(Diagnostico entity, ResultSet keys) throws SQLException {
        entity.setIdDiagnostico(keys.getInt(1));
    }

    @Override
    public List<Diagnostico> findByMascota(int idMascota) {
        List<Diagnostico> list = new ArrayList<>();
        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_MAS)) {
            ps.setInt(1, idMascota);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error en findByMascota", e);
        }
        return list;
    }
}

