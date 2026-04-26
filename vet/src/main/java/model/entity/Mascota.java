package model.entity;

/**
 * Entidad Mascota (paciente).
 */
public class Mascota {

    private int    idMascota;
    private String especie;
    private int    edad;
    private String nombre;
    private int    fkCliente;

    public Mascota() {}

    public Mascota(int idMascota, String especie, int edad, String nombre, int fkCliente) {
        this.idMascota = idMascota;
        this.especie   = especie;
        this.edad      = edad;
        this.nombre    = nombre;
        this.fkCliente = fkCliente;
    }

    public int    getIdMascota() { return idMascota; }
    public void   setIdMascota(int idMascota) { this.idMascota = idMascota; }

    public String getEspecie() { return especie; }
    public void   setEspecie(String especie) { this.especie = especie; }

    public int    getEdad() { return edad; }
    public void   setEdad(int edad) { this.edad = edad; }

    public String getNombre() { return nombre; }
    public void   setNombre(String nombre) { this.nombre = nombre; }

    public int    getFkCliente() { return fkCliente; }
    public void   setFkCliente(int fkCliente) { this.fkCliente = fkCliente; }

    @Override
    public String toString() {
        return String.format("Mascota{idMascota=%d, nombre='%s', especie='%s', edad=%d, fkCliente=%d}",
                idMascota, nombre, especie, edad, fkCliente);
    }
}
