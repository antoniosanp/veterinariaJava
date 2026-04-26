package model.entity;

/**
 * Entidad Cliente (dueño de mascotas).
 */
public class Cliente extends Persona {

    private int idCliente;

    public Cliente() {}

    public Cliente(int idCliente, String nombre, String email) {
        super(nombre, email);
        this.idCliente = idCliente;
    }

    public int  getIdCliente() { return idCliente; }
    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }

    @Override
    public String toString() {
        return String.format("Cliente{idCliente=%d, nombre='%s', email='%s'}",
                idCliente, nombre, email);
    }
}
