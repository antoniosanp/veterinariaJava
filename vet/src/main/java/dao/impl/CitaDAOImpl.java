package dao.impl;

import dao.CitaDAO;
import model.entity.Cita;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CitaDAOImpl extends GenericDAOImpl<Cita, Integer> implements CitaDAO {

    private static final String INSERT       = "INSERT INTO cita (fecha, fk_veterinario, fk_mascota) VALUES (?, ?, ?)";
    private static final String UPDATE       = "UPDATE cita SET fecha=?, fk_veterinario=?, fk_mascota=? WHERE id_cita=?";
    private static final String DELETE       = "DELETE FROM cita WHERE id_cita=?";
    private static final String FIND_BY_ID   = "SELECT * FROM cita WHERE id_cita=?";
    private static final String FIND_ALL     = "SELECT * FROM cita";
    private static final String EXISTS_VET   = "SELECT COUNT(*) FROM cita WHERE fecha=? AND fk_veterinario=?";
    private static final String EXISTS_MAS   = "SELECT COUNT(*) FROM cita WHERE fecha=? AND fk_mascota=?";
    private static final String FIND_BY_MAS  = "SELECT * FROM cita WHERE fk_mascota=? ORDER BY fecha";

    @Override
    protected Cita mapRow(ResultSet rs) throws SQLException {
        return new Cita(
            rs.getInt("id_cita"),
            rs.getTimestamp("fecha").toLocalDateTime(),
            rs.getInt("fk_veterinario"),
            rs.getInt("fk_mascota")
        );
    }

    @Override protected String getInsertSQL()   { return INSERT; }
    @Override protected String getUpdateSQL()   { return UPDATE; }
    @Override protected String getDeleteSQL()   { return DELETE; }
    @Override protected String getFindByIdSQL() { return FIND_BY_ID; }
    @Override protected String getFindAllSQL()  { return FIND_ALL; }

    @Override
    protected void setInsertParams(PreparedStatement ps, Cita c) throws SQLException {
        ps.setTimestamp(1, Timestamp.valueOf(c.getFecha()));
        ps.setInt(2, c.getFkVeterinario());
        ps.setInt(3, c.getFkMascota());
    }

    @Override
    protected void setUpdateParams(PreparedStatement ps, Cita c) throws SQLException {
        ps.setTimestamp(1, Timestamp.valueOf(c.getFecha()));
        ps.setInt(2, c.getFkVeterinario());
        ps.setInt(3, c.getFkMascota());
        ps.setInt(4, c.getIdCita());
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
    protected void setGeneratedKey(Cita entity, ResultSet keys) throws SQLException {
        entity.setIdCita(keys.getInt(1));
    }

    @Override
    public boolean existsByVeterinarioAndFecha(int idVeterinario, LocalDateTime fecha) {
        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(EXISTS_VET)) {
            ps.setTimestamp(1, Timestamp.valueOf(fecha));
            ps.setInt(2, idVeterinario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error en existsByVeterinarioAndFecha", e);
        }
    }

    @Override
    public boolean existsByMascotaAndFecha(int idMascota, LocalDateTime fecha) {
        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(EXISTS_MAS)) {
            ps.setTimestamp(1, Timestamp.valueOf(fecha));
            ps.setInt(2, idMascota);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error en existsByMascotaAndFecha", e);
        }
    }

    @Override
    public List<Cita> findByMascota(int idMascota) {
        List<Cita> list = new ArrayList<>();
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

