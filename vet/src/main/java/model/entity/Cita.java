package model.entity;

import java.time.LocalDateTime;

/**
 * Entidad Cita médica.
 */
public class Cita {

    private int           idCita;
    private LocalDateTime fecha;
    private int           fkVeterinario;
    private int           fkMascota;

    public Cita() {}

    public Cita(int idCita, LocalDateTime fecha, int fkVeterinario, int fkMascota) {
        this.idCita        = idCita;
        this.fecha         = fecha;
        this.fkVeterinario = fkVeterinario;
        this.fkMascota     = fkMascota;
    }

    public int    getIdCita() { return idCita; }
    public void   setIdCita(int idCita) { this.idCita = idCita; }

    public LocalDateTime getFecha() { return fecha; }
    public void          setFecha(LocalDateTime fecha) { this.fecha = fecha; }

    public int    getFkVeterinario() { return fkVeterinario; }
    public void   setFkVeterinario(int fkVeterinario) { this.fkVeterinario = fkVeterinario; }

    public int    getFkMascota() { return fkMascota; }
    public void   setFkMascota(int fkMascota) { this.fkMascota = fkMascota; }

    @Override
    public String toString() {
        return String.format("Cita{idCita=%d, fecha=%s, fkVeterinario=%d, fkMascota=%d}",
                idCita, fecha, fkVeterinario, fkMascota);
    }
}
