package uduts.main;

import uduts.controller.GestorDuts;
import uduts.view.LoginFrame;
import uduts.view.Tema;

import javax.swing.JOptionPane;

public class Main {
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> {
            Tema.aplicar();
            try {
                GestorDuts gestor = new GestorDuts();
                if (!gestor.getAvisos().isEmpty()) {
                    JOptionPane.showMessageDialog(null, String.join("\n", gestor.getAvisos()));
                }
                new LoginFrame(gestor).setVisible(true);
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(null, "No se pudieron cargar los datos:\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
