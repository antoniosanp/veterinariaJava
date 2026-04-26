package controller;

import dao.CitaDAO;
import dao.MascotaDAO;
import dao.VeterinarioDAO;
import model.entity.Cita;
import service.CitaService;
import view.View;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

/**
 * Controlador de citas.
 */
public class CitaController {

    private final View view;
    private final CitaService citaService;
    private final CitaDAO citaDAO;

    public CitaController(View view, CitaService citaService, CitaDAO citaDAO) {
        this.view = view;
        this.citaService = citaService;
        this.citaDAO = citaDAO;
    }

    public void run() {
        String[] opts = {"Listar", "Buscar por ID", "Crear", "Eliminar", "Ver por mascota", "Volver"};
        boolean running = true;
        while (running) {
            view.showMenu(opts, "Gestión de Citas");
            switch (view.getMenuChoice()) {
                case 1 -> listar();
                case 2 -> buscar();
                case 3 -> crear();
                case 4 -> eliminar();
                case 5 -> verPorMascota();
                case 6 -> running = false;
                default -> view.showError("Opción inválida");
            }
        }
    }

    private void listar() {
        view.showCitas(citaDAO.findAll());
    }

    private void buscar() {
        try {
            int id = Integer.parseInt(view.askInput("ID de la cita"));
            Optional<Cita> c = citaDAO.findById(id);
            c.ifPresentOrElse(view::showCita, () -> view.showError("No encontrado"));
        } catch (NumberFormatException e) {
            view.showError("ID inválido");
        }
    }

    private void crear() {
        String fechaStr = view.askInput("Fecha y hora (yyyy-MM-dd HH:mm)");
        String vetStr   = view.askInput("ID del veterinario");
        String masStr   = view.askInput("ID de la mascota");
        try {
            LocalDateTime fecha = LocalDateTime.parse(fechaStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            int vet = Integer.parseInt(vetStr);
            int mas = Integer.parseInt(masStr);
            Cita cita = new Cita(0, fecha, vet, mas);
            citaService.agendar(cita);
            view.showMessage("Cita agendada con ID: " + cita.getIdCita());
        } catch (DateTimeParseException e) {
            view.showError("Formato de fecha inválido. Use: yyyy-MM-dd HH:mm");
        } catch (NumberFormatException e) {
            view.showError("IDs inválidos");
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
        }
    }

    private void eliminar() {
        try {
            int id = Integer.parseInt(view.askInput("ID a eliminar"));
            if (view.confirm("¿Eliminar cita " + id + "?")) {
                boolean ok = citaDAO.deleteById(id);
                view.showMessage(ok ? "Eliminado" : "No se pudo eliminar");
            }
        } catch (NumberFormatException e) {
            view.showError("ID inválido");
        }
    }

    private void verPorMascota() {
        try {
            int id = Integer.parseInt(view.askInput("ID de la mascota"));
            List<Cita> list = citaDAO.findByMascota(id);
            view.showCitas(list);
        } catch (NumberFormatException e) {
            view.showError("ID inválido");
        }
    }
}

