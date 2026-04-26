package controller;

import dao.MascotaDAO;
import model.entity.Mascota;
import view.View;

import java.util.List;
import java.util.Optional;

/**
 * Controlador de mascotas.
 */
public class MascotaController {

    private final View view;
    private final MascotaDAO mascotaDAO;

    public MascotaController(View view, MascotaDAO mascotaDAO) {
        this.view = view;
        this.mascotaDAO = mascotaDAO;
    }

    public void run() {
        String[] opts = {"Listar", "Buscar por ID", "Crear", "Actualizar", "Eliminar", "Ver por cliente", "Volver"};
        boolean running = true;
        while (running) {
            view.showMenu(opts, "Gestión de Mascotas");
            switch (view.getMenuChoice()) {
                case 1 -> listar();
                case 2 -> buscar();
                case 3 -> crear();
                case 4 -> actualizar();
                case 5 -> eliminar();
                case 6 -> verPorCliente();
                case 7 -> running = false;
                default -> view.showError("Opción inválida");
            }
        }
    }

    private void listar() {
        view.showMascotas(mascotaDAO.findAll());
    }

    private void buscar() {
        try {
            int id = Integer.parseInt(view.askInput("ID de la mascota"));
            Optional<Mascota> m = mascotaDAO.findById(id);
            m.ifPresentOrElse(view::showMascota, () -> view.showError("No encontrado"));
        } catch (NumberFormatException e) {
            view.showError("ID inválido");
        }
    }

    private void crear() {
        String nombre = view.askInput("Nombre");
        String especie = view.askInput("Especie");
        String edadStr = view.askInput("Edad");
        String fkStr = view.askInput("ID del cliente");
        try {
            int edad = Integer.parseInt(edadStr);
            int fk = Integer.parseInt(fkStr);
            Mascota m = new Mascota(0, especie, edad, nombre, fk);
            mascotaDAO.save(m);
            view.showMessage("Mascota creada con ID: " + m.getIdMascota());
        } catch (NumberFormatException e) {
            view.showError("Edad o ID de cliente inválidos");
        }
    }

    private void actualizar() {
        try {
            int id = Integer.parseInt(view.askInput("ID a actualizar"));
            Optional<Mascota> opt = mascotaDAO.findById(id);
            if (opt.isEmpty()) {
                view.showError("No encontrado");
                return;
            }
            Mascota m = opt.get();
            String nombre  = view.askInput("Nuevo nombre [" + m.getNombre() + "]");
            String especie = view.askInput("Nueva especie [" + m.getEspecie() + "]");
            String edadStr = view.askInput("Nueva edad [" + m.getEdad() + "]");
            String fkStr   = view.askInput("Nuevo ID cliente [" + m.getFkCliente() + "]");
            if (!nombre.isBlank())  m.setNombre(nombre);
            if (!especie.isBlank()) m.setEspecie(especie);
            if (!edadStr.isBlank()) m.setEdad(Integer.parseInt(edadStr));
            if (!fkStr.isBlank())   m.setFkCliente(Integer.parseInt(fkStr));
            mascotaDAO.update(m);
            view.showMessage("Actualizado");
        } catch (NumberFormatException e) {
            view.showError("Datos inválidos");
        }
    }

    private void eliminar() {
        try {
            int id = Integer.parseInt(view.askInput("ID a eliminar"));
            if (view.confirm("¿Eliminar mascota " + id + "?")) {
                boolean ok = mascotaDAO.deleteById(id);
                view.showMessage(ok ? "Eliminado" : "No se pudo eliminar");
            }
        } catch (NumberFormatException e) {
            view.showError("ID inválido");
        }
    }

    private void verPorCliente() {
        try {
            int id = Integer.parseInt(view.askInput("ID del cliente"));
            List<Mascota> list = mascotaDAO.findByCliente(id);
            view.showMascotas(list);
        } catch (NumberFormatException e) {
            view.showError("ID inválido");
        }
    }
}

