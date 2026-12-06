package uduts.view;

import uduts.controller.GestorDuts;
import uduts.model.Estudiante;
import uduts.model.Usuario;
import javax.swing.*;
import java.awt.*;

/** Todas las funcionalidades de la plataforma; los botones dependen del tipo de usuario. */
public class FuncionalidadesFrame extends JFrame {
    private final GestorDuts gestor;
    private final Usuario usuario;
    private final JPanel panelBotones = new JPanel(new GridLayout(0, 2, 14, 14));

    public FuncionalidadesFrame(Usuario usuario, GestorDuts gestor) {
        this.gestor = gestor;
        this.usuario = usuario;

        setTitle("Funcionalidades - Plataforma DUTS");
        setSize(1080, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(new PanelMarca(400, "Dinero digital UTS", "Elige qué quieres hacer con tus DUTS"), BorderLayout.WEST);

        // ---- zona derecha: título, botones y navegación
        JPanel derecha = new JPanel(new BorderLayout(0, 20));
        derecha.setBorder(BorderFactory.createEmptyBorder(28, 36, 24, 36));

        JPanel encabezado = new JPanel(new GridLayout(0, 1, 0, 4));
        JLabel titulo = new JLabel("FUNCIONALIDADES");
        Tema.tituloGrande(titulo, 36f);
        String detalle = usuario.getNombre() + "  |  " + usuario.getTipo();
        if (usuario instanceof Estudiante) {
            Estudiante est = (Estudiante) usuario;
            detalle += "  |  Semestre " + est.getSemestre() + " de " + est.getSemestreMax();
        }
        JLabel lblDetalle = new JLabel(detalle);
        lblDetalle.setForeground(Tema.GRIS_TEXTO);
        encabezado.add(titulo);
        encabezado.add(lblDetalle);
        derecha.add(encabezado, BorderLayout.NORTH);

        agregarBoton("Mi perfil", () -> Ui.mensaje(this, usuario.getPerfil()));
        agregarBoton("Saldo y movimientos", () -> new HistorialFrame(this, gestor, usuario).setVisible(true));
        agregarBoton("Transferir DUTS", this::transferir);
        agregarBoton("Eventos UTS", () -> new EventosFrame(this, gestor, usuario).setVisible(true));
        if (usuario instanceof Estudiante) {
            agregarBoton("Ranking Top " + GestorDuts.TAMANO_RANKING,
                    () -> new RankingFrame(this, gestor, usuario).setVisible(true));
            agregarBoton("Calcular Notas",
                    () -> new NotasFrame(this, gestor, (Estudiante) usuario).setVisible(true));
        }
        if (usuario.puedeAdministrar()) {
            agregarBoton("Asignar DUTS a un usuario", () -> moverDuts(true));
            agregarBoton("Descontar DUTS a un usuario", () -> moverDuts(false));
        }
        derecha.add(panelBotones, BorderLayout.CENTER);

        JButton btnVolver = new JButton("Volver al dashboard");
        btnVolver.setBackground(Tema.GRIS_MEDIO);
        btnVolver.addActionListener(e -> {
            dispose();
            new DashboardFrame(usuario, gestor).setVisible(true); // se recalcula con los datos actuales
        });
        JButton btnCerrar = new JButton("Cerrar sesión");
        btnCerrar.setBackground(Tema.GRIS_MEDIO);
        btnCerrar.addActionListener(e -> {
            dispose();
            new LoginFrame(gestor).setVisible(true);
        });
        JPanel navegacion = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        navegacion.add(btnVolver);
        navegacion.add(btnCerrar);
        derecha.add(navegacion, BorderLayout.SOUTH);

        add(derecha, BorderLayout.CENTER);
        setLocationRelativeTo(null);
    }

    private void agregarBoton(String texto, Runnable accion) {
        JButton boton = new JButton(texto);
        boton.setFont(boton.getFont().deriveFont(Font.BOLD, 17f));
        boton.addActionListener(e -> Ui.ejecutar(this, accion));
        panelBotones.add(boton);
    }

    private void transferir() {
        String idDestino = JOptionPane.showInputDialog(this, "Introduce la identificación del destino:");
        if (idDestino == null) return;
        String montoStr = JOptionPane.showInputDialog(this, "Introduce la cantidad a transferir:");
        if (montoStr == null) return;
        gestor.transferir(usuario, idDestino.trim(), Integer.parseInt(montoStr.trim()));
        Ui.mensaje(this, "Transferencia exitosa");
    }

    private void moverDuts(boolean asignar) {
        String idDestino = JOptionPane.showInputDialog(this, "Identificación del usuario:");
        if (idDestino == null) return;
        String montoStr = JOptionPane.showInputDialog(this, "Cantidad de DUTS:");
        if (montoStr == null) return;
        String motivo = JOptionPane.showInputDialog(this, "Motivo:");
        if (motivo == null) return;
        int monto = Integer.parseInt(montoStr.trim());
        if (asignar) {
            gestor.asignarDuts(usuario, idDestino.trim(), monto, motivo.trim());
            Ui.mensaje(this, "DUTS asignados");
        } else {
            gestor.descontarDuts(usuario, idDestino.trim(), monto, motivo.trim());
            Ui.mensaje(this, "DUTS descontados");
        }
    }
}
