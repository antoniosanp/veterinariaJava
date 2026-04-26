package dao;

import model.entity.Mascota;
import java.util.List;

/**
 * DAO específico para Mascota.
 */
public interface MascotaDAO extends GenericDAO<Mascota, Integer> {
    List<Mascota> findByCliente(int idCliente);
}
