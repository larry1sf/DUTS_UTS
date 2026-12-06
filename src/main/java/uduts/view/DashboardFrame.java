package uduts.view;

import uduts.controller.GestorDuts;
import uduts.model.Estudiante;
import uduts.model.Evento;
import uduts.model.Periodo;
import uduts.model.Usuario;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

/** Pantalla de inicio: resumen de la cuenta y botón para ir a las funcionalidades. */
public class DashboardFrame extends JFrame {

    public DashboardFrame(Usuario usuario, GestorDuts gestor) {
        setTitle("Dashboard - Plataforma DUTS");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(0, 20));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(26, 36, 26, 36));

        // ---- encabezado
        JPanel encabezado = new JPanel(new GridLayout(0, 1, 0, 4));
        JLabel titulo = new JLabel("PLATAFORMA DUTS", SwingConstants.CENTER);
        Tema.tituloGrande(titulo, 46f);
        JLabel bienvenida = new JLabel("Bienvenido, " + usuario.getNombre(), SwingConstants.CENTER);
        bienvenida.setFont(bienvenida.getFont().deriveFont(Font.BOLD, 22f));
        String detalle = usuario.getTipo().toString();
        if (usuario instanceof Estudiante) {
            Estudiante est = (Estudiante) usuario;
            detalle += " - Semestre " + est.getSemestre() + " de " + est.getSemestreMax();
        }
        JLabel tipo = new JLabel(detalle, SwingConstants.CENTER);
        tipo.setForeground(Tema.GRIS_TEXTO);
        encabezado.add(titulo);
        encabezado.add(bienvenida);
        encabezado.add(tipo);
        add(encabezado, BorderLayout.NORTH);

        // ---- tarjetas con el resumen
        JPanel tarjetas = new JPanel(new GridLayout(2, 2, 18, 18));
        tarjetas.add(tarjeta("Saldo actual", usuario.getSaldoDuts() + " DUTS", 30f));
        if (usuario instanceof Estudiante) {
            tarjetas.add(tarjeta("Tu puesto en el ranking", "#" + gestor.obtenerPosicion(usuario), 30f));
        } else {
            tarjetas.add(tarjeta("Eventos que has creado", String.valueOf(eventosCreados(usuario, gestor)), 30f));
        }
        tarjetas.add(tarjeta("Próximo evento", proximoEvento(gestor), 20f));
        tarjetas.add(tarjeta("DUTS ganados por semana (promedio)",
                String.format("%.1f DUTS", gestor.promedioGanado(usuario, Periodo.SEMANA)), 30f));

        // ---- progreso hacia la meta
        int porcentaje = (int) Math.min(100, usuario.getSaldoDuts() * 100L / GestorDuts.META_DUTS);
        JProgressBar barra = new JProgressBar(0, 100);
        barra.setValue(porcentaje);
        barra.setStringPainted(true);
        barra.setString(usuario.getSaldoDuts() + " / " + GestorDuts.META_DUTS + " DUTS  (" + porcentaje + "%)");
        barra.setPreferredSize(new Dimension(100, 28));
        JPanel meta = new JPanel(new BorderLayout(0, 6));
        JLabel lblMeta = new JLabel("Progreso hacia la meta de " + GestorDuts.META_DUTS + " DUTS");
        lblMeta.setForeground(Tema.GRIS_TEXTO);
        meta.add(lblMeta, BorderLayout.NORTH);
        meta.add(barra, BorderLayout.CENTER);

        JPanel centro = new JPanel(new BorderLayout(0, 18));
        centro.add(tarjetas, BorderLayout.CENTER);
        centro.add(meta, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);

        // ---- botones
        JButton btnFuncionalidades = new JButton("Ir a las funcionalidades");
        btnFuncionalidades.setFont(btnFuncionalidades.getFont().deriveFont(Font.BOLD, 18f));
        btnFuncionalidades.setPreferredSize(new Dimension(360, 56));
        JButton btnCerrar = new JButton("Cerrar sesión");
        btnCerrar.setBackground(Tema.GRIS_MEDIO);
        btnCerrar.setPreferredSize(new Dimension(180, 56));
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        botones.add(btnFuncionalidades);
        botones.add(btnCerrar);
        add(botones, BorderLayout.SOUTH);

        btnFuncionalidades.addActionListener(e -> {
            dispose();
            new FuncionalidadesFrame(usuario, gestor).setVisible(true);
        });
        btnCerrar.addActionListener(e -> {
            dispose();
            new LoginFrame(gestor).setVisible(true);
        });

        setLocationRelativeTo(null);
    }

    private static JPanel tarjeta(String titulo, String valor, float tamanoValor) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBackground(Tema.GRIS_OSCURO);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 0, 0, 0, Tema.VERDE),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)));
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setForeground(Tema.GRIS_TEXTO);
        JLabel lblValor = new JLabel("<html>" + escapar(valor) + "</html>");
        lblValor.setFont(lblValor.getFont().deriveFont(Font.BOLD, tamanoValor));
        panel.add(lblTitulo, BorderLayout.NORTH);
        panel.add(lblValor, BorderLayout.CENTER);
        return panel;
    }

    private static String escapar(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static String proximoEvento(GestorDuts gestor) {
        LocalDate hoy = LocalDate.now();
        for (Evento ev : gestor.getEventos()) { // ya vienen ordenados por fecha
            if (!ev.getFecha().isBefore(hoy)) {
                return ev.getTitulo() + " (" + ev.getFecha() + ")";
            }
        }
        return "Sin eventos próximos";
    }

    private static int eventosCreados(Usuario usuario, GestorDuts gestor) {
        int total = 0;
        for (Evento ev : gestor.getEventos()) {
            if (usuario.getIdentificacion().equals(ev.getCreadorId())) total++;
        }
        return total;
    }
}
