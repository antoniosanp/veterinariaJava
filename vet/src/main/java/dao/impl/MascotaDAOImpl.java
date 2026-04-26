package dao.impl;

import dao.MascotaDAO;
import model.entity.Mascota;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MascotaDAOImpl extends GenericDAOImpl<Mascota, Integer> implements MascotaDAO {

    private static final String INSERT      = "INSERT INTO mascota (especie, edad, nombre, fk_cliente) VALUES (?, ?, ?, ?)";
    private static final String UPDATE      = "UPDATE mascota SET especie=?, edad=?, nombre=?, fk_cliente=? WHERE id_mascota=?";
    private static final String DELETE      = "DELETE FROM mascota WHERE id_mascota=?";
    private static final String FIND_BY_ID  = "SELECT * FROM mascota WHERE id_mascota=?";
    private static final String FIND_ALL    = "SELECT * FROM mascota";
    private static final String FIND_BY_CLI = "SELECT * FROM mascota WHERE fk_cliente=?";

    @Override
    protected Mascota mapRow(ResultSet rs) throws SQLException {
        return new Mascota(
            rs.getInt("id_mascota"),
            rs.getString("especie"),
            rs.getInt("edad"),
            rs.getString("nombre"),
            rs.getInt("fk_cliente")
        );
    }

    @Override protected String getInsertSQL()   { return INSERT; }
    @Override protected String getUpdateSQL()   { return UPDATE; }
    @Override protected String getDeleteSQL()   { return DELETE; }
    @Override protected String getFindByIdSQL() { return FIND_BY_ID; }
    @Override protected String getFindAllSQL()  { return FIND_ALL; }

    @Override
    protected void setInsertParams(PreparedStatement ps, Mascota m) throws SQLException {
        ps.setString(1, m.getEspecie());
        ps.setInt(2, m.getEdad());
        ps.setString(3, m.getNombre());
        ps.setInt(4, m.getFkCliente());
    }

    @Override
    protected void setUpdateParams(PreparedStatement ps, Mascota m) throws SQLException {
        ps.setString(1, m.getEspecie());
        ps.setInt(2, m.getEdad());
        ps.setString(3, m.getNombre());
        ps.setInt(4, m.getFkCliente());
        ps.setInt(5, m.getIdMascota());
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
    protected void setGeneratedKey(Mascota entity, ResultSet keys) throws SQLException {
        entity.setIdMascota(keys.getInt(1));
    }

    @Override
    public List<Mascota> findByCliente(int idCliente) {
        List<Mascota> list = new ArrayList<>();
        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_CLI)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error en findByCliente", e);
        }
        return list;
    }
}

