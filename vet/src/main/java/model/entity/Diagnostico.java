package model.entity;

/**
 * Entidad Diagnóstico (historial médico vinculado a una cita).
 */
public class Diagnostico {

    private int    idDiagnostico;
    private String datalles;
    private int    fkCita;

    public Diagnostico() {}

    public Diagnostico(int idDiagnostico, String datalles, int fkCita) {
        this.idDiagnostico = idDiagnostico;
        this.datalles      = datalles;
        this.fkCita        = fkCita;
    }

    public int    getIdDiagnostico() { return idDiagnostico; }
    public void   setIdDiagnostico(int idDiagnostico) { this.idDiagnostico = idDiagnostico; }

    public String getDatalles() { return datalles; }
    public void   setDatalles(String datalles) { this.datalles = datalles; }

    public int    getFkCita() { return fkCita; }
    public void   setFkCita(int fkCita) { this.fkCita = fkCita; }

    @Override
    public String toString() {
        return String.format("Diagnostico{idDiagnostico=%d, fkCita=%d, datalles='%s'}",
                idDiagnostico, fkCita, datalles);
    }
}
