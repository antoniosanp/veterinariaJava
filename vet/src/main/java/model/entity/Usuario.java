package model.entity;

/**
 * Entidad que representa un usuario del sistema con credenciales de autenticación.
 */
public class Usuario extends Persona {

    private int    id;
    private String password; // hash SHA-256

    public Usuario() {}

    public Usuario(int id, String nombre, String email, String password) {
        super(nombre, email);
        this.id       = id;
        this.password = password;
    }

    public int    getId()       { return id; }
    public void   setId(int id) { this.id = id; }

    public String getPassword() { return password; }
    public void   setPassword(String password) { this.password = password; }

    @Override
    public String toString() {
        return String.format("Usuario{id=%d, nombre='%s', email='%s'}",
                id, nombre, email);
    }
}
