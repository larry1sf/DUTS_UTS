package uduts.view;

import uduts.controller.GestorDuts;
import uduts.model.Estudiante;
import javax.swing.*;
import java.awt.*;
import java.util.Locale;

/** Calcula la nota definitiva con los tres cortes (30% - 30% - 40%). Dejar el corte 3 vacío calcula cuánto falta. */
public class NotasFrame extends JDialog {

    public NotasFrame(JFrame padre, GestorDuts gestor, Estudiante est) {
        super(padre, "Calcular Notas - Semestre " + est.getSemestre(), true);
        setSize(400, 300);
        setLayout(new GridLayout(6, 2, 10, 10));
        Tema.margen(this);

        add(new JLabel("Corte 1 (30%):"));
        JTextField txt1 = new JTextField(formato(est.getNota1()));
        add(txt1);

        add(new JLabel("Corte 2 (30%):"));
        JTextField txt2 = new JTextField(formato(est.getNota2()));
        add(txt2);

        add(new JLabel("Corte 3 (40%) - vacío si no hay:"));
        JTextField txt3 = new JTextField(formato(est.getNota3()));
        add(txt3);

        add(new JLabel("Definitiva:"));
        JLabel lblDefinitiva = new JLabel("-");
        add(lblDefinitiva);

        add(new JLabel("Estado:"));
        JLabel lblEstado = new JLabel("-");
        add(lblEstado);

        JButton btnCalcular = new JButton("Calcular y Guardar");
        add(btnCalcular);
        JButton btnCerrar = new JButton("Cerrar");
        add(btnCerrar);

        btnCerrar.addActionListener(e -> dispose());

        btnCalcular.addActionListener(e -> Ui.ejecutar(this, () -> {
            double n1 = leer(txt1);
            double n2 = leer(txt2);
            boolean hayCorte3 = !txt3.getText().trim().isEmpty();
            double n3 = hayCorte3 ? leer(txt3) : Double.NaN;

            gestor.guardarNotas(est, n1, n2, n3);

            if (!hayCorte3) {
                // Sin tercer corte: se muestra cuánto se necesita para pasar
                double necesaria = Estudiante.notaNecesariaCorte3(n1, n2);
                lblDefinitiva.setText("Pendiente");
                lblEstado.setForeground(Color.BLACK);
                lblEstado.setText(necesaria > Estudiante.NOTA_MAX
                        ? "Ya no alcanza el 3.0"
                        : "Necesita " + formato(necesaria) + " en el corte 3");
                return;
            }
            lblDefinitiva.setText(formato(est.calcularNotaDefinitiva()));
            lblEstado.setText(est.aprobo() ? "APROBADO" : "REPROBADO");
            lblEstado.setForeground(est.aprobo() ? new Color(0, 128, 0) : Color.RED);
        }));

        setLocationRelativeTo(padre);
    }

    /** Acepta 3,5 o 3.5 y verifica que esté entre 0 y 5. */
    private static double leer(JTextField txt) {
        double nota = Double.parseDouble(txt.getText().trim().replace(',', '.'));
        Estudiante.validarNota(nota);
        return nota;
    }

    private static String formato(double valor) {
        return Double.isNaN(valor) ? "" : String.format(Locale.US, "%.1f", valor);
    }
}
