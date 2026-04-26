package service;

import dao.UsuarioDAO;
import model.entity.Usuario;
import util.PasswordUtil;

import java.util.Optional;

/**
 * Servicio de autenticación.
 * Gestiona login y encriptación de contraseñas.
 */
public class AuthService {

    private final UsuarioDAO usuarioDAO;

    public AuthService(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    /**
     * Registra un nuevo usuario con contraseña encriptada.
     */
    public Usuario registrar(String nombre, String email, String passwordPlano) {
        if (nombre == null || nombre.isBlank() || email == null || email.isBlank()
                || passwordPlano == null || passwordPlano.isBlank()) {
            throw new IllegalArgumentException("Todos los campos son obligatorios");
        }
        usuarioDAO.findByEmail(email).ifPresent(u -> {
            throw new IllegalArgumentException("El email ya está registrado");
        });
        String hash = PasswordUtil.hash(passwordPlano);
        Usuario u = new Usuario(0, nombre, email, hash);
        return usuarioDAO.save(u);
    }

    /**
     * Valida credenciales y retorna el usuario si son correctas.
     */
    public Optional<Usuario> login(String email, String passwordPlano) {
        Optional<Usuario> opt = usuarioDAO.findByEmail(email);
        if (opt.isPresent() && PasswordUtil.verify(passwordPlano, opt.get().getPassword())) {
            return opt;
        }
        return Optional.empty();
    }
}

