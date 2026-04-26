package dao;

import model.entity.Diagnostico;
import java.util.List;

/**
 * DAO específico para Diagnóstico.
 */
public interface DiagnosticoDAO extends GenericDAO<Diagnostico, Integer> {
    List<Diagnostico> findByMascota(int idMascota);
}
