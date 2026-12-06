package uduts.view;

import uduts.controller.GestorDuts;
import uduts.model.Periodo;
import uduts.model.Transaccion;
import uduts.model.Usuario;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;

/** Saldo actual, movimientos y DUTS promedio ganados por semana, mes, semestre y año. */
public class HistorialFrame extends JDialog {
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public HistorialFrame(JFrame padre, GestorDuts gestor, Usuario usuario) {
        super(padre, "Saldo y movimientos", true);
        setSize(680, 420);
        setLayout(new BorderLayout(10, 10));
        Tema.margen(this);

        add(new JLabel("Saldo actual: " + usuario.getSaldoDuts() + " DUTS   |   Meta: "
                + GestorDuts.META_DUTS + " DUTS", SwingConstants.CENTER), BorderLayout.NORTH);

        DefaultTableModel movimientos = Ui.modeloSoloLectura(new String[]{"Fecha", "Tipo", "Monto", "Descripción"});
        for (Transaccion t : gestor.historial(usuario)) {
            movimientos.addRow(new Object[]{
                    t.getFecha().format(FORMATO), t.getTipo(),
                    (t.esIngreso() ? "+" : "-") + t.getMonto(), t.getDescripcion()});
        }
        JTable tablaMovimientos = new JTable(movimientos);
        tablaMovimientos.getColumnModel().getColumn(0).setPreferredWidth(110);
        tablaMovimientos.getColumnModel().getColumn(1).setPreferredWidth(140);
        tablaMovimientos.getColumnModel().getColumn(2).setPreferredWidth(60);
        tablaMovimientos.getColumnModel().getColumn(3).setPreferredWidth(300);

        DefaultTableModel promedios = Ui.modeloSoloLectura(new String[]{"Periodo", "DUTS promedio ganados"});
        for (Periodo p : Periodo.values()) {
            promedios.addRow(new Object[]{"Por " + p, String.format("%.1f DUTS", gestor.promedioGanado(usuario, p))});
        }

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Movimientos", new JScrollPane(tablaMovimientos));
        pestanas.addTab("Promedios", new JScrollPane(new JTable(promedios)));
        add(pestanas, BorderLayout.CENTER);

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dispose());
        add(btnCerrar, BorderLayout.SOUTH);

        setLocationRelativeTo(padre);
    }
}
