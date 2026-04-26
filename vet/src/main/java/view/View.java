package view;

import model.entity.*;
import java.util.List;

/**
 * Contrato que toda vista debe cumplir.
 * El Controller solo conoce esta interfaz → desacoplamiento total.
 */
public interface View {
    void showMessage(String msg);
    void showError(String msg);

    void showUsuarios(List<Usuario> list);
    void showClientes(List<Cliente> list);
    void showVeterinarios(List<Veterinario> list);
    void showMascotas(List<Mascota> list);
    void showCitas(List<Cita> list);
    void showDiagnosticos(List<Diagnostico> list);

    void showUsuario(Usuario u);
    void showCliente(Cliente c);
    void showVeterinario(Veterinario v);
    void showMascota(Mascota m);
    void showCita(Cita c);
    void showDiagnostico(Diagnostico d);

    String askInput(String prompt);
    boolean confirm(String question);
    void showMenu(String[] options, String title);
    int getMenuChoice();
}

