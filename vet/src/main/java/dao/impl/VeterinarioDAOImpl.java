package dao.impl;

import dao.VeterinarioDAO;
import model.entity.Veterinario;

import java.sql.*;

public class VeterinarioDAOImpl extends GenericDAOImpl<Veterinario, Integer> implements VeterinarioDAO {

    private static final String INSERT     = "INSERT INTO veterinario (nombre, email) VALUES (?, ?)";
    private static final String UPDATE     = "UPDATE veterinario SET nombre=?, email=? WHERE id_veterinario=?";
    private static final String DELETE     = "DELETE FROM veterinario WHERE id_veterinario=?";
    private static final String FIND_BY_ID = "SELECT * FROM veterinario WHERE id_veterinario=?";
    private static final String FIND_ALL   = "SELECT * FROM veterinario";

    @Override
    protected Veterinario mapRow(ResultSet rs) throws SQLException {
        return new Veterinario(
            rs.getInt("id_veterinario"),
            rs.getString("nombre"),
            rs.getString("email")
        );
    }

    @Override protected String getInsertSQL()   { return INSERT; }
    @Override protected String getUpdateSQL()   { return UPDATE; }
    @Override protected String getDeleteSQL()   { return DELETE; }
    @Override protected String getFindByIdSQL() { return FIND_BY_ID; }
    @Override protected String getFindAllSQL()  { return FIND_ALL; }

    @Override
    protected void setInsertParams(PreparedStatement ps, Veterinario v) throws SQLException {
        ps.setString(1, v.getNombre());
        ps.setString(2, v.getEmail());
    }

    @Override
    protected void setUpdateParams(PreparedStatement ps, Veterinario v) throws SQLException {
        ps.setString(1, v.getNombre());
        ps.setString(2, v.getEmail());
        ps.setInt(3, v.getIdVeterinario());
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
    protected void setGeneratedKey(Veterinario entity, ResultSet keys) throws SQLException {
        entity.setIdVeterinario(keys.getInt(1));
    }
}

