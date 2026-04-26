package dao;

import model.entity.Usuario;
import java.util.Optional;

/**
 * DAO específico para Usuario.
 */
public interface UsuarioDAO extends GenericDAO<Usuario, Integer> {
    Optional<Usuario> findByEmail(String email);
}
