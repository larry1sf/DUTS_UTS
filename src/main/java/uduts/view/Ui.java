package uduts.view;

import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.awt.Component;
import java.io.UncheckedIOException;
import java.time.format.DateTimeParseException;

/** Utilidades comunes de las pantallas: mensajes y manejo de errores. */
final class Ui {
    private Ui() { }

    static void mensaje(Component padre, String texto) {
        JOptionPane.showMessageDialog(padre, texto);
    }

    /** Ejecuta una acción y muestra en pantalla cualquier error de validación. */
    static void ejecutar(Component padre, Runnable accion) {
        try {
            accion.run();
        } catch (NumberFormatException ex) {
            mensaje(padre, "Escribe un valor numérico válido.");
        } catch (DateTimeParseException ex) {
            mensaje(padre, "Fecha inválida. Usa el formato AAAA-MM-DD (ej: 2026-12-15).");
        } catch (IllegalArgumentException | IllegalStateException | UncheckedIOException ex) {
            mensaje(padre, ex.getMessage());
        }
    }

    static DefaultTableModel modeloSoloLectura(String[] columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) { return false; }
        };
    }
}
