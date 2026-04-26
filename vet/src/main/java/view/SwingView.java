package view;

import model.entity.*;
import javax.swing.*;
import java.util.List;

/**
 * Vista basada en JOptionPane (Swing).
 */
public class SwingView extends BaseView {

    @Override
    public void showMessage(String msg) {
        JOptionPane.showMessageDialog(null, msg, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void showError(String msg) {
        JOptionPane.showMessageDialog(null, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void showUsuarios(List<Usuario> list) {
        JOptionPane.showMessageDialog(null, formatUsuarios(list), "Usuarios", JOptionPane.PLAIN_MESSAGE);
    }
    @Override
    public void showClientes(List<Cliente> list) {
        JOptionPane.showMessageDialog(null, formatClientes(list), "Clientes", JOptionPane.PLAIN_MESSAGE);
    }
    @Override
    public void showVeterinarios(List<Veterinario> list) {
        JOptionPane.showMessageDialog(null, formatVeterinarios(list), "Veterinarios", JOptionPane.PLAIN_MESSAGE);
    }
    @Override
    public void showMascotas(List<Mascota> list) {
        JOptionPane.showMessageDialog(null, formatMascotas(list), "Mascotas", JOptionPane.PLAIN_MESSAGE);
    }
    @Override
    public void showCitas(List<Cita> list) {
        JOptionPane.showMessageDialog(null, formatCitas(list), "Citas", JOptionPane.PLAIN_MESSAGE);
    }
    @Override
    public void showDiagnosticos(List<Diagnostico> list) {
        JOptionPane.showMessageDialog(null, formatDiagnosticos(list), "Diagnósticos", JOptionPane.PLAIN_MESSAGE);
    }

    @Override
    public void showUsuario(Usuario u)       { JOptionPane.showMessageDialog(null, u.toString(), "Usuario", JOptionPane.PLAIN_MESSAGE); }
    @Override
    public void showCliente(Cliente c)       { JOptionPane.showMessageDialog(null, c.toString(), "Cliente", JOptionPane.PLAIN_MESSAGE); }
    @Override
    public void showVeterinario(Veterinario v){ JOptionPane.showMessageDialog(null, v.toString(), "Veterinario", JOptionPane.PLAIN_MESSAGE); }
    @Override
    public void showMascota(Mascota m)       { JOptionPane.showMessageDialog(null, m.toString(), "Mascota", JOptionPane.PLAIN_MESSAGE); }
    @Override
    public void showCita(Cita c)             { JOptionPane.showMessageDialog(null, c.toString(), "Cita", JOptionPane.PLAIN_MESSAGE); }
    @Override
    public void showDiagnostico(Diagnostico d){ JOptionPane.showMessageDialog(null, d.toString(), "Diagnóstico", JOptionPane.PLAIN_MESSAGE); }

    @Override
    public String askInput(String prompt) {
        return JOptionPane.showInputDialog(null, prompt);
    }

    @Override
    public boolean confirm(String question) {
        int r = JOptionPane.showConfirmDialog(null, question, "Confirmar", JOptionPane.YES_NO_OPTION);
        return r == JOptionPane.YES_OPTION;
    }

    @Override
    public void showMenu(String[] options, String title) {
        // El menú en Swing se gestiona en getMenuChoice
    }

    @Override
    public int getMenuChoice() {
        String[] opts = {
            "Login", "Registrar usuario",
            "Gestionar clientes", "Gestionar veterinarios", "Gestionar mascotas",
            "Gestionar citas", "Gestionar diagnósticos",
            "Registro integral (mascota + cita)", "Salir"
        };
        Object sel = JOptionPane.showInputDialog(null, "Selecciona una opción:", "Menú Principal",
                JOptionPane.PLAIN_MESSAGE, null, opts, opts[0]);
        if (sel == null) return opts.length;
        for (int i = 0; i < opts.length; i++) {
            if (opts[i].equals(sel)) return i + 1;
        }
        return -1;
    }
}

