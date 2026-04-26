package service;

import dao.CitaDAO;
import model.entity.Cita;

import java.time.LocalDateTime;

/**
 * Servicio de gestión de citas.
 * Valida reglas de negocio antes de persistir.
 */
public class CitaService {

    private final CitaDAO citaDAO;

    public CitaService(CitaDAO citaDAO) {
        this.citaDAO = citaDAO;
    }

    /**
     * Crea una cita si no existe conflicto de horario.
     * @throws IllegalArgumentException si hay conflicto
     */
    public Cita agendar(Cita cita) {
        if (cita.getFecha() == null || cita.getFecha().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("La fecha de la cita no es válida");
        }
        if (citaDAO.existsByVeterinarioAndFecha(cita.getFkVeterinario(), cita.getFecha())) {
            throw new IllegalArgumentException("El veterinario ya tiene una cita en esa fecha y hora");
        }
        if (citaDAO.existsByMascotaAndFecha(cita.getFkMascota(), cita.getFecha())) {
            throw new IllegalArgumentException("La mascota ya tiene una cita en esa fecha y hora");
        }
        return citaDAO.save(cita);
    }
}

