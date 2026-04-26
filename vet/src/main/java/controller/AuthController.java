package controller;

import model.entity.Usuario;
import service.AuthService;
import view.View;

import java.util.Optional;

/**
 * Controlador de autenticación.
 */
public class AuthController {

    private final View view;
    private final AuthService authService;

    public AuthController(View view, AuthService authService) {
        this.view = view;
        this.authService = authService;
    }

    public Optional<Usuario> login() {
        String email = view.askInput("Email");
        String pass  = view.askInput("Contraseña");
        Optional<Usuario> u = authService.login(email, pass);
        if (u.isPresent()) {
            view.showMessage("Bienvenido, " + u.get().getNombre());
        } else {
            view.showError("Credenciales inválidas");
        }
        return u;
    }

    public void registrar() {
        String nombre = view.askInput("Nombre");
        String email  = view.askInput("Email");
        String pass   = view.askInput("Contraseña");
        try {
            Usuario u = authService.registrar(nombre, email, pass);
            view.showMessage("Usuario registrado con ID: " + u.getId());
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
        }
    }
}

