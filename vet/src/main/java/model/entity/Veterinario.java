package model.entity;

/**
 * Entidad Veterinario.
 */
public class Veterinario extends Persona {

    private int idVeterinario;

    public Veterinario() {}

    public Veterinario(int idVeterinario, String nombre, String email) {
        super(nombre, email);
        this.idVeterinario = idVeterinario;
    }

    public int  getIdVeterinario() { return idVeterinario; }
    public void setIdVeterinario(int idVeterinario) { this.idVeterinario = idVeterinario; }

    @Override
    public String toString() {
        return String.format("Veterinario{idVeterinario=%d, nombre='%s', email='%s'}",
                idVeterinario, nombre, email);
    }
}
