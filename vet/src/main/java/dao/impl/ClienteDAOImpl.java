package dao.impl;

import dao.ClienteDAO;
import model.entity.Cliente;

import java.sql.*;

public class ClienteDAOImpl extends GenericDAOImpl<Cliente, Integer> implements ClienteDAO {

    private static final String INSERT     = "INSERT INTO cliente (nombre, email) VALUES (?, ?)";
    private static final String UPDATE     = "UPDATE cliente SET nombre=?, email=? WHERE id_cliente=?";
    private static final String DELETE     = "DELETE FROM cliente WHERE id_cliente=?";
    private static final String FIND_BY_ID = "SELECT * FROM cliente WHERE id_cliente=?";
    private static final String FIND_ALL   = "SELECT * FROM cliente";

    @Override
    protected Cliente mapRow(ResultSet rs) throws SQLException {
        return new Cliente(
            rs.getInt("id_cliente"),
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
    protected void setInsertParams(PreparedStatement ps, Cliente c) throws SQLException {
        ps.setString(1, c.getNombre());
        ps.setString(2, c.getEmail());
    }

    @Override
    protected void setUpdateParams(PreparedStatement ps, Cliente c) throws SQLException {
        ps.setString(1, c.getNombre());
        ps.setString(2, c.getEmail());
        ps.setInt(3, c.getIdCliente());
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
    protected void setGeneratedKey(Cliente entity, ResultSet keys) throws SQLException {
        entity.setIdCliente(keys.getInt(1));
    }
}

