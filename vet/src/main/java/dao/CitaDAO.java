package dao;

import model.entity.Cita;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DAO específico para Cita.
 */
public interface CitaDAO extends GenericDAO<Cita, Integer> {
    boolean existsByVeterinarioAndFecha(int idVeterinario, LocalDateTime fecha);
    boolean existsByMascotaAndFecha(int idMascota, LocalDateTime fecha);
    List<Cita> findByMascota(int idMascota);
}
