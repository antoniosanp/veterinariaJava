package controller;

import dao.VeterinarioDAO;
import model.entity.Veterinario;
import view.View;

import java.util.List;
import java.util.Optional;

/**
 * Controlador de veterinarios.
 */
public class VeterinarioController {

    private final View view;
    private final VeterinarioDAO veterinarioDAO;

    public VeterinarioController(View view, VeterinarioDAO veterinarioDAO) {
        this.view = view;
        this.veterinarioDAO = veterinarioDAO;
    }

    public void run() {
        String[] opts = {"Listar", "Buscar por ID", "Crear", "Actualizar", "Eliminar", "Volver"};
        boolean running = true;
        while (running) {
            view.showMenu(opts, "Gestión de Veterinarios");
            switch (view.getMenuChoice()) {
                case 1 -> listar();
                case 2 -> buscar();
                case 3 -> crear();
                case 4 -> actualizar();
                case 5 -> eliminar();
                case 6 -> running = false;
                default -> view.showError("Opción inválida");
            }
        }
    }

    private void listar() {
        List<Veterinario> list = veterinarioDAO.findAll();
        view.showVeterinarios(list);
    }

    private void buscar() {
        try {
            int id = Integer.parseInt(view.askInput("ID del veterinario"));
            Optional<Veterinario> v = veterinarioDAO.findById(id);
            v.ifPresentOrElse(view::showVeterinario, () -> view.showError("No encontrado"));
        } catch (NumberFormatException e) {
            view.showError("ID inválido");
        }
    }

    private void crear() {
        String nombre = view.askInput("Nombre");
        String email  = view.askInput("Email");
        if (nombre.isBlank() || email.isBlank()) {
            view.showError("Todos los campos son obligatorios");
            return;
        }
        Veterinario v = new Veterinario(0, nombre, email);
        veterinarioDAO.save(v);
        view.showMessage("Veterinario creado con ID: " + v.getIdVeterinario());
    }

    private void actualizar() {
        try {
            int id = Integer.parseInt(view.askInput("ID a actualizar"));
            Optional<Veterinario> opt = veterinarioDAO.findById(id);
            if (opt.isEmpty()) {
                view.showError("No encontrado");
                return;
            }
            Veterinario v = opt.get();
            String nombre = view.askInput("Nuevo nombre [" + v.getNombre() + "]");
            String email  = view.askInput("Nuevo email [" + v.getEmail() + "]");
            if (!nombre.isBlank()) v.setNombre(nombre);
            if (!email.isBlank())  v.setEmail(email);
            veterinarioDAO.update(v);
            view.showMessage("Actualizado");
        } catch (NumberFormatException e) {
            view.showError("ID inválido");
        }
    }

    private void eliminar() {
        try {
            int id = Integer.parseInt(view.askInput("ID a eliminar"));
            if (view.confirm("¿Eliminar veterinario " + id + "?")) {
                boolean ok = veterinarioDAO.deleteById(id);
                view.showMessage(ok ? "Eliminado" : "No se pudo eliminar");
            }
        } catch (NumberFormatException e) {
            view.showError("ID inválido");
        }
    }
}

