package service;

import dao.CitaDAO;
import model.entity.Cita;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para CitaService.
 * Usa un CitaDAO en memoria (mock manual).
 */
class CitaServiceTest {

    private CitaService citaService;
    private final List<Cita> db = new ArrayList<>();
    private int nextId = 1;

    @BeforeEach
    void setUp() {
        db.clear();
        nextId = 1;

        CitaDAO dao = new CitaDAO() {
            @Override public Cita save(Cita c) {
                c.setIdCita(nextId++);
                db.add(c);
                return c;
            }
            @Override public Optional<Cita> findById(Integer id) {
                return db.stream().filter(c -> c.getIdCita() == id).findFirst();
            }
            @Override public List<Cita> findAll() { return new ArrayList<>(db); }
            @Override public boolean update(Cita c) { return true; }
            @Override public boolean deleteById(Integer id) {
                return db.removeIf(c -> c.getIdCita() == id);
            }
            @Override public boolean existsByVeterinarioAndFecha(int idVet, LocalDateTime fecha) {
                return db.stream().anyMatch(c ->
                    c.getFkVeterinario() == idVet && c.getFecha().equals(fecha));
            }
            @Override public boolean existsByMascotaAndFecha(int idMas, LocalDateTime fecha) {
                return db.stream().anyMatch(c ->
                    c.getFkMascota() == idMas && c.getFecha().equals(fecha));
            }
            @Override public List<Cita> findByMascota(int idMas) {
                return db.stream().filter(c -> c.getFkMascota() == idMas).toList();
            }
        };

        citaService = new CitaService(dao);
    }

    @Test
    void agendarCitaSinConflictoFunciona() {
        LocalDateTime fecha = LocalDateTime.of(2025, 6, 1, 10, 0);
        Cita c = new Cita(0, fecha, 1, 1);
        Cita resultado = citaService.agendar(c);
        assertTrue(resultado.getIdCita() > 0);
    }

    @Test
    void agendarCitaMismoVeterinarioMismaFechaFalla() {
        LocalDateTime fecha = LocalDateTime.of(2025, 6, 1, 10, 0);
        citaService.agendar(new Cita(0, fecha, 1, 1));

        Cita conflicto = new Cita(0, fecha, 1, 2);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> citaService.agendar(conflicto));
        assertTrue(ex.getMessage().toLowerCase().contains("veterinario"));
    }

    @Test
    void agendarCitaMismaMascotaMismaFechaFalla() {
        LocalDateTime fecha = LocalDateTime.of(2025, 6, 1, 10, 0);
        citaService.agendar(new Cita(0, fecha, 1, 1));

        Cita conflicto = new Cita(0, fecha, 2, 1);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> citaService.agendar(conflicto));
        assertTrue(ex.getMessage().toLowerCase().contains("mascota"));
    }

    @Test
    void agendarCitaEnFechaPasadaFalla() {
        LocalDateTime ayer = LocalDateTime.now().minusDays(1);
        Cita c = new Cita(0, ayer, 1, 1);
        assertThrows(IllegalArgumentException.class, () -> citaService.agendar(c));
    }
}

