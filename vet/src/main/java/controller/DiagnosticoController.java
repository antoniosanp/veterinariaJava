package controller;

import dao.DiagnosticoDAO;
import model.entity.Diagnostico;
import view.View;

import java.util.List;
import java.util.Optional;

/**
 * Controlador de diagnósticos.
 */
public class DiagnosticoController {

    private final View view;
    private final DiagnosticoDAO diagnosticoDAO;

    public DiagnosticoController(View view, DiagnosticoDAO diagnosticoDAO) {
        this.view = view;
        this.diagnosticoDAO = diagnosticoDAO;
    }

    public void run() {
        String[] opts = {"Listar", "Buscar por ID", "Crear", "Actualizar", "Eliminar", "Ver por mascota", "Volver"};
        boolean running = true;
        while (running) {
            view.showMenu(opts, "Gestión de Diagnósticos");
            switch (view.getMenuChoice()) {
                case 1 -> listar();
                case 2 -> buscar();
                case 3 -> crear();
                case 4 -> actualizar();
                case 5 -> eliminar();
                case 6 -> verPorMascota();
                case 7 -> running = false;
                default -> view.showError("Opción inválida");
            }
        }
    }

    private void listar() {
        view.showDiagnosticos(diagnosticoDAO.findAll());
    }

    private void buscar() {
        try {
            int id = Integer.parseInt(view.askInput("ID del diagnóstico"));
            Optional<Diagnostico> d = diagnosticoDAO.findById(id);
            d.ifPresentOrElse(view::showDiagnostico, () -> view.showError("No encontrado"));
        } catch (NumberFormatException e) {
            view.showError("ID inválido");
        }
    }

    private void crear() {
        String detalles = view.askInput("Detalles");
        String citaStr  = view.askInput("ID de la cita");
        try {
            int cita = Integer.parseInt(citaStr);
            Diagnostico d = new Diagnostico(0, detalles, cita);
            diagnosticoDAO.save(d);
            view.showMessage("Diagnóstico creado con ID: " + d.getIdDiagnostico());
        } catch (NumberFormatException e) {
            view.showError("ID de cita inválido");
        }
    }

    private void actualizar() {
        try {
            int id = Integer.parseInt(view.askInput("ID a actualizar"));
            Optional<Diagnostico> opt = diagnosticoDAO.findById(id);
            if (opt.isEmpty()) {
                view.showError("No encontrado");
                return;
            }
            Diagnostico d = opt.get();
            String detalles = view.askInput("Nuevos detalles [" + d.getDatalles() + "]");
            String citaStr  = view.askInput("Nuevo ID cita [" + d.getFkCita() + "]");
            if (!detalles.isBlank()) d.setDatalles(detalles);
            if (!citaStr.isBlank())  d.setFkCita(Integer.parseInt(citaStr));
            diagnosticoDAO.update(d);
            view.showMessage("Actualizado");
        } catch (NumberFormatException e) {
            view.showError("Datos inválidos");
        }
    }

    private void eliminar() {
        try {
            int id = Integer.parseInt(view.askInput("ID a eliminar"));
            if (view.confirm("¿Eliminar diagnóstico " + id + "?")) {
                boolean ok = diagnosticoDAO.deleteById(id);
                view.showMessage(ok ? "Eliminado" : "No se pudo eliminar");
            }
        } catch (NumberFormatException e) {
            view.showError("ID inválido");
        }
    }

    private void verPorMascota() {
        try {
            int id = Integer.parseInt(view.askInput("ID de la mascota"));
            List<Diagnostico> list = diagnosticoDAO.findByMascota(id);
            view.showDiagnosticos(list);
        } catch (NumberFormatException e) {
            view.showError("ID inválido");
        }
    }
}

