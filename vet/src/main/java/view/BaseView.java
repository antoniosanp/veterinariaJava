package view;

import model.entity.*;
import java.util.List;

/**
 * Comportamiento común a todas las vistas.
 */
public abstract class BaseView implements View {

    protected String formatListEmpty() {
        return "(Sin registros)";
    }

    protected String formatUsuarios(List<Usuario> list) {
        if (list.isEmpty()) return formatListEmpty();
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-5s %-20s %-30s%n", "ID", "NOMBRE", "EMAIL"));
        sb.append("─".repeat(55)).append("\n");
        for (Usuario u : list) {
            sb.append(String.format("%-5d %-20s %-30s%n", u.getId(), u.getNombre(), u.getEmail()));
        }
        return sb.toString();
    }

    protected String formatClientes(List<Cliente> list) {
        if (list.isEmpty()) return formatListEmpty();
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-5s %-20s %-30s%n", "ID", "NOMBRE", "EMAIL"));
        sb.append("─".repeat(55)).append("\n");
        for (Cliente c : list) {
            sb.append(String.format("%-5d %-20s %-30s%n", c.getIdCliente(), c.getNombre(), c.getEmail()));
        }
        return sb.toString();
    }

    protected String formatVeterinarios(List<Veterinario> list) {
        if (list.isEmpty()) return formatListEmpty();
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-5s %-20s %-30s%n", "ID", "NOMBRE", "EMAIL"));
        sb.append("─".repeat(55)).append("\n");
        for (Veterinario v : list) {
            sb.append(String.format("%-5d %-20s %-30s%n", v.getIdVeterinario(), v.getNombre(), v.getEmail()));
        }
        return sb.toString();
    }

    protected String formatMascotas(List<Mascota> list) {
        if (list.isEmpty()) return formatListEmpty();
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-5s %-15s %-5s %-15s %-10s%n", "ID", "NOMBRE", "EDAD", "ESPECIE", "ID_CLI"));
        sb.append("─".repeat(60)).append("\n");
        for (Mascota m : list) {
            sb.append(String.format("%-5d %-15s %-5d %-15s %-10d%n",
                    m.getIdMascota(), m.getNombre(), m.getEdad(), m.getEspecie(), m.getFkCliente()));
        }
        return sb.toString();
    }

    protected String formatCitas(List<Cita> list) {
        if (list.isEmpty()) return formatListEmpty();
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-5s %-20s %-15s %-10s%n", "ID", "FECHA", "ID_VET", "ID_MAS"));
        sb.append("─".repeat(55)).append("\n");
        for (Cita c : list) {
            sb.append(String.format("%-5d %-20s %-15d %-10d%n",
                    c.getIdCita(), c.getFecha().toString(), c.getFkVeterinario(), c.getFkMascota()));
        }
        return sb.toString();
    }

    protected String formatDiagnosticos(List<Diagnostico> list) {
        if (list.isEmpty()) return formatListEmpty();
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-5s %-10s %-50s%n", "ID", "ID_CITA", "DETALLES"));
        sb.append("─".repeat(70)).append("\n");
        for (Diagnostico d : list) {
            sb.append(String.format("%-5d %-10d %-50s%n",
                    d.getIdDiagnostico(), d.getFkCita(), d.getDatalles()));
        }
        return sb.toString();
    }

    protected String buildMenu(String[] options, String title) {
        StringBuilder sb = new StringBuilder();
        sb.append("╔═══ ").append(title).append(" ═══╗\n");
        for (int i = 0; i < options.length; i++) {
            sb.append(String.format("  %d. %s%n", i + 1, options[i]));
        }
        sb.append("╚" + "═".repeat(title.length() + 8) + "╝");
        return sb.toString();
    }
}

