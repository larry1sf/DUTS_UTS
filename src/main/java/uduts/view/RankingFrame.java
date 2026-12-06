package uduts.view;

import uduts.controller.GestorDuts;
import uduts.model.Estudiante;
import uduts.model.Usuario;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Muestra los 17 estudiantes con más DUTS. */
public class RankingFrame extends JDialog {

    public RankingFrame(JFrame padre, GestorDuts gestor, Usuario actual) {
        super(padre, "Ranking - Top " + GestorDuts.TAMANO_RANKING + " DUTS", true);
        setSize(520, 420);
        setLayout(new BorderLayout(10, 10));
        Tema.margen(this);

        DefaultTableModel modelo = Ui.modeloSoloLectura(new String[]{"Puesto", "Nombre", "Programa", "Semestre", "DUTS"});

        List<Estudiante> ranking = gestor.obtenerRanking();
        int filaActual = -1;
        for (int i = 0; i < ranking.size(); i++) {
            Estudiante e = ranking.get(i);
            modelo.addRow(new Object[]{i + 1, e.getNombre(), e.getTipo(), e.getSemestre(), e.getSaldoDuts()});
            if (e.getIdentificacion().equals(actual.getIdentificacion())) filaActual = i;
        }

        JTable tabla = new JTable(modelo);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(50);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(160);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(150);
        if (filaActual >= 0) {
            tabla.setRowSelectionInterval(filaActual, filaActual); // resalta al usuario
        }
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        String pie = filaActual >= 0
                ? "Estás en el puesto " + (filaActual + 1)
                : "Tu puesto: " + gestor.obtenerPosicion(actual) + " (fuera del top " + GestorDuts.TAMANO_RANKING + ")";
        add(new JLabel(pie, SwingConstants.CENTER), BorderLayout.NORTH);

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dispose());
        add(btnCerrar, BorderLayout.SOUTH);

        setLocationRelativeTo(padre);
    }
}
