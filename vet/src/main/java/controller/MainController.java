package controller;

import dao.*;
import dao.impl.*;
import model.entity.Usuario;
import service.*;
import view.View;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Optional;

/**
 * Controlador principal que orquesta la aplicación.
 * Mantiene el menú principal y despacha a los sub-controladores.
 */
public class MainController {

    private final View view;
    private final AuthController authController;
    private final ClienteController clienteController;
    private final VeterinarioController veterinarioController;
    private final MascotaController mascotaController;
    private final CitaController citaController;
    private final DiagnosticoController diagnosticoController;
    private final RegistroIntegralService registroIntegralService;

    private Usuario usuarioAutenticado;

    public MainController(View view) {
        this.view = view;

        // DAOs
        UsuarioDAO usuarioDAO = new UsuarioDAOImpl();
        ClienteDAO clienteDAO = new ClienteDAOImpl();
        VeterinarioDAO veterinarioDAO = new VeterinarioDAOImpl();
        MascotaDAO mascotaDAO = new MascotaDAOImpl();
        CitaDAO citaDAO = new CitaDAOImpl();
        DiagnosticoDAO diagnosticoDAO = new DiagnosticoDAOImpl();

        // Services
        AuthService authService = new AuthService(usuarioDAO);
        CitaService citaService = new CitaService(citaDAO);
        this.registroIntegralService = new RegistroIntegralService(mascotaDAO, citaDAO);

        // Controllers
        this.authController = new AuthController(view, authService);
        this.clienteController = new ClienteController(view, clienteDAO);
        this.veterinarioController = new VeterinarioController(view, veterinarioDAO);
        this.mascotaController = new MascotaController(view, mascotaDAO);
        this.citaController = new CitaController(view, citaService, citaDAO);
        this.diagnosticoController = new DiagnosticoController(view, diagnosticoDAO);
    }

    public void run() {
        view.showMessage("=== Clínica Veterinaria Huellas Sanas ===");

        // Login simple
        boolean autenticado = false;
        while (!autenticado) {
            String[] loginOpts = {"Iniciar sesión", "Registrarse", "Salir"};
            view.showMenu(loginOpts, "Autenticación");
            int choice = view.getMenuChoice();
            switch (choice) {
                case 1 -> {
                    Optional<Usuario> u = authController.login();
                    if (u.isPresent()) {
                        usuarioAutenticado = u.get();
                        autenticado = true;
                    }
                }
                case 2 -> authController.registrar();
                case 3 -> {
                    view.showMessage("Hasta luego.");
                    return;
                }
                default -> view.showError("Opción inválida");
            }
        }

        // Menú principal
        boolean running = true;
        while (running) {
            String[] opts = {
                "Clientes", "Veterinarios", "Mascotas",
                "Citas", "Diagnósticos",
                "Registro integral (mascota + cita)", "Cerrar sesión"
            };
            view.showMenu(opts, "Menú Principal | Usuario: " + usuarioAutenticado.getNombre());
            int choice = view.getMenuChoice();
            switch (choice) {
                case 1 -> clienteController.run();
                case 2 -> veterinarioController.run();
                case 3 -> mascotaController.run();
                case 4 -> citaController.run();
                case 5 -> diagnosticoController.run();
                case 6 -> registroIntegral();
                case 7 -> running = false;
                default -> view.showError("Opción inválida");
            }
        }
        view.showMessage("Sesión cerrada. ¡Hasta luego!");
    }

    private void registroIntegral() {
        view.showMessage("--- Registro Integral: Mascota + Primera Cita ---");
        String nombre   = view.askInput("Nombre de la mascota");
        String especie  = view.askInput("Especie");
        String edadStr  = view.askInput("Edad");
        String cliStr   = view.askInput("ID del cliente");
        String fechaStr = view.askInput("Fecha y hora de la cita (yyyy-MM-dd HH:mm)");
        String vetStr   = view.askInput("ID del veterinario");

        try {
            int edad = Integer.parseInt(edadStr);
            int cli  = Integer.parseInt(cliStr);
            int vet  = Integer.parseInt(vetStr);
            LocalDateTime fecha = LocalDateTime.parse(fechaStr,
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

            model.entity.Mascota m = new model.entity.Mascota(0, especie, edad, nombre, cli);
            registroIntegralService.registrar(m, fecha, vet);
            view.showMessage("Registro integral exitoso. Mascota ID: " + m.getIdMascota());
        } catch (DateTimeParseException e) {
            view.showError("Formato de fecha inválido. Use: yyyy-MM-dd HH:mm");
        } catch (NumberFormatException e) {
            view.showError("Edad o IDs inválidos");
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
        } catch (RuntimeException e) {
            view.showError("Error en transacción: " + e.getMessage());
        }
    }
}

