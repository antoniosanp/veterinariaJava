package dao.impl;

import dao.UsuarioDAO;
import model.entity.Usuario;

import java.sql.*;
import java.util.Optional;

public class UsuarioDAOImpl extends GenericDAOImpl<Usuario, Integer> implements UsuarioDAO {

    private static final String INSERT     = "INSERT INTO users (email, password, nombre) VALUES (?, ?, ?)";
    private static final String UPDATE     = "UPDATE users SET email=?, password=?, nombre=? WHERE id=?";
    private static final String DELETE     = "DELETE FROM users WHERE id=?";
    private static final String FIND_BY_ID = "SELECT * FROM users WHERE id=?";
    private static final String FIND_ALL   = "SELECT * FROM users";
    private static final String FIND_EMAIL = "SELECT * FROM users WHERE email=?";

    @Override
    protected Usuario mapRow(ResultSet rs) throws SQLException {
        return new Usuario(
            rs.getInt("id"),
            rs.getString("nombre"),
            rs.getString("email"),
            rs.getString("password")
        );
    }

    @Override protected String getInsertSQL()   { return INSERT; }
    @Override protected String getUpdateSQL()   { return UPDATE; }
    @Override protected String getDeleteSQL()   { return DELETE; }
    @Override protected String getFindByIdSQL() { return FIND_BY_ID; }
    @Override protected String getFindAllSQL()  { return FIND_ALL; }

    @Override
    protected void setInsertParams(PreparedStatement ps, Usuario u) throws SQLException {
        ps.setString(1, u.getEmail());
        ps.setString(2, u.getPassword());
        ps.setString(3, u.getNombre());
    }

    @Override
    protected void setUpdateParams(PreparedStatement ps, Usuario u) throws SQLException {
        ps.setString(1, u.getEmail());
        ps.setString(2, u.getPassword());
        ps.setString(3, u.getNombre());
        ps.setInt(4, u.getId());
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
    protected void setGeneratedKey(Usuario entity, ResultSet keys) throws SQLException {
        entity.setId(keys.getInt(1));
    }

    @Override
    public Optional<Usuario> findByEmail(String email) {
        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_EMAIL)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error en findByEmail", e);
        }
    }
}

