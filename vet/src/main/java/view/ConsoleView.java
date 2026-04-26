package view;

import model.entity.*;
import java.util.List;
import java.util.Scanner;

/**
 * Vista de consola (System.in / System.out).
 */
public class ConsoleView extends BaseView {

    private final Scanner scanner = new Scanner(System.in);

    @Override
    public void showMessage(String msg) {
        System.out.println("[INFO] " + msg);
    }

    @Override
    public void showError(String msg) {
        System.err.println("[ERROR] " + msg);
    }

    @Override
    public void showUsuarios(List<Usuario> list)       { System.out.println("\n" + formatUsuarios(list)); }
    @Override
    public void showClientes(List<Cliente> list)       { System.out.println("\n" + formatClientes(list)); }
    @Override
    public void showVeterinarios(List<Veterinario> list){ System.out.println("\n" + formatVeterinarios(list)); }
    @Override
    public void showMascotas(List<Mascota> list)       { System.out.println("\n" + formatMascotas(list)); }
    @Override
    public void showCitas(List<Cita> list)             { System.out.println("\n" + formatCitas(list)); }
    @Override
    public void showDiagnosticos(List<Diagnostico> list){ System.out.println("\n" + formatDiagnosticos(list)); }

    @Override
    public void showUsuario(Usuario u)       { System.out.println("\n" + u); }
    @Override
    public void showCliente(Cliente c)       { System.out.println("\n" + c); }
    @Override
    public void showVeterinario(Veterinario v){ System.out.println("\n" + v); }
    @Override
    public void showMascota(Mascota m)       { System.out.println("\n" + m); }
    @Override
    public void showCita(Cita c)             { System.out.println("\n" + c); }
    @Override
    public void showDiagnostico(Diagnostico d){ System.out.println("\n" + d); }

    @Override
    public String askInput(String prompt) {
        System.out.print(prompt + ": ");
        return scanner.nextLine().trim();
    }

    @Override
    public boolean confirm(String question) {
        System.out.print(question + " (s/n): ");
        String r = scanner.nextLine().trim().toLowerCase();
        return r.equals("s") || r.equals("si") || r.equals("sí");
    }

    @Override
    public void showMenu(String[] options, String title) {
        System.out.println("\n" + buildMenu(options, title));
    }

    @Override
    public int getMenuChoice() {
        System.out.print("Opción: ");
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}

