package service;

import dao.MascotaDAO;
import dao.CitaDAO;
import model.entity.Mascota;
import model.entity.Cita;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;

import db.ConnectionManager;

/**
 * Servicio de registro integral: crea mascota y agenda su primera cita
 * dentro de una transacción JDBC.
 */
public class RegistroIntegralService {

    private final ConnectionManager cm = ConnectionManager.getInstance();
    private final MascotaDAO mascotaDAO;
    private final CitaDAO    citaDAO;

    public RegistroIntegralService(MascotaDAO mascotaDAO, CitaDAO citaDAO) {
        this.mascotaDAO = mascotaDAO;
        this.citaDAO    = citaDAO;
    }

    /**
     * Registra una mascota y agenda su primera cita de forma atómica.
     * Si la cita falla, se revierte la inserción de la mascota.
     */
    public void registrar(Mascota mascota, LocalDateTime fechaCita, int idVeterinario) {
        Connection conn = null;
        try {
            conn = cm.getConnection();
            conn.setAutoCommit(false);

            // Guardar mascota usando la misma conexión
            try (var psM = conn.prepareStatement(
                    "INSERT INTO mascota (especie, edad, nombre, fk_cliente) VALUES (?, ?, ?, ?)",
                    java.sql.Statement.RETURN_GENERATED_KEYS)) {
                psM.setString(1, mascota.getEspecie());
                psM.setInt(2, mascota.getEdad());
                psM.setString(3, mascota.getNombre());
                psM.setInt(4, mascota.getFkCliente());
                psM.executeUpdate();

                try (var keys = psM.getGeneratedKeys()) {
                    if (keys.next()) mascota.setIdMascota(keys.getInt(1));
                }
            }

            // Verificar conflictos manualmente en la misma conexión
            try (var psCheck = conn.prepareStatement(
                    "SELECT COUNT(*) FROM cita WHERE fecha=? AND (fk_veterinario=? OR fk_mascota=?)")) {
                psCheck.setTimestamp(1, java.sql.Timestamp.valueOf(fechaCita));
                psCheck.setInt(2, idVeterinario);
                psCheck.setInt(3, mascota.getIdMascota());
                try (var rs = psCheck.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new IllegalArgumentException("Conflicto de horario detectado");
                    }
                }
            }

            // Guardar cita usando la misma conexión
            try (var psC = conn.prepareStatement(
                    "INSERT INTO cita (fecha, fk_veterinario, fk_mascota) VALUES (?, ?, ?)",
                    java.sql.Statement.RETURN_GENERATED_KEYS)) {
                psC.setTimestamp(1, java.sql.Timestamp.valueOf(fechaCita));
                psC.setInt(2, idVeterinario);
                psC.setInt(3, mascota.getIdMascota());
                psC.executeUpdate();
            }

            conn.commit();
        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    throw new RuntimeException("Error en rollback", ex);
                }
            }
            throw new RuntimeException("Registro integral fallido: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {}
            }
        }
    }
}

