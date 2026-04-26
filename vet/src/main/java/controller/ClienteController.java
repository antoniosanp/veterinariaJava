package controller;

import dao.ClienteDAO;
import model.entity.Cliente;
import view.View;

import java.util.List;
import java.util.Optional;

/**
 * Controlador de clientes.
 */
public class ClienteController {

    private final View view;
    private final ClienteDAO clienteDAO;

    public ClienteController(View view, ClienteDAO clienteDAO) {
        this.view = view;
        this.clienteDAO = clienteDAO;
    }

    public void run() {
        String[] opts = {"Listar", "Buscar por ID", "Crear", "Actualizar", "Eliminar", "Volver"};
        boolean running = true;
        while (running) {
            view.showMenu(opts, "Gestión de Clientes");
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
        List<Cliente> list = clienteDAO.findAll();
        view.showClientes(list);
    }

    private void buscar() {
        try {
            int id = Integer.parseInt(view.askInput("ID del cliente"));
            Optional<Cliente> c = clienteDAO.findById(id);
            c.ifPresentOrElse(view::showCliente, () -> view.showError("No encontrado"));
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
        Cliente c = new Cliente(0, nombre, email);
        clienteDAO.save(c);
        view.showMessage("Cliente creado con ID: " + c.getIdCliente());
    }

    private void actualizar() {
        try {
            int id = Integer.parseInt(view.askInput("ID a actualizar"));
            Optional<Cliente> opt = clienteDAO.findById(id);
            if (opt.isEmpty()) {
                view.showError("No encontrado");
                return;
            }
            Cliente c = opt.get();
            String nombre = view.askInput("Nuevo nombre [" + c.getNombre() + "]");
            String email  = view.askInput("Nuevo email [" + c.getEmail() + "]");
            if (!nombre.isBlank()) c.setNombre(nombre);
            if (!email.isBlank())  c.setEmail(email);
            clienteDAO.update(c);
            view.showMessage("Actualizado");
        } catch (NumberFormatException e) {
            view.showError("ID inválido");
        }
    }

    private void eliminar() {
        try {
            int id = Integer.parseInt(view.askInput("ID a eliminar"));
            if (view.confirm("¿Eliminar cliente " + id + "?")) {
                boolean ok = clienteDAO.deleteById(id);
                view.showMessage(ok ? "Eliminado" : "No se pudo eliminar");
            }
        } catch (NumberFormatException e) {
            view.showError("ID inválido");
        }
    }
}

