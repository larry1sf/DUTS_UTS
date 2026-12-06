package uduts.view;

import uduts.controller.GestorDuts;
import uduts.model.Usuario;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    public LoginFrame(GestorDuts gestor) {
        setTitle("Login - Plataforma DUTS");
        setSize(960, 580);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(new PanelMarca(520, "Dinero digital UTS", "Gana, envía y gestiona tus DUTS"), BorderLayout.WEST);

        // ---- formulario
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel titulo = new JLabel("PLATAFORMA DUTS", SwingConstants.CENTER);
        Tema.tituloGrande(titulo, 34f);
        c.gridy = 0;
        c.insets = new Insets(0, 0, 4, 0);
        formulario.add(titulo, c);

        JLabel subtitulo = new JLabel("Inicia sesión para continuar", SwingConstants.CENTER);
        subtitulo.setForeground(Tema.GRIS_TEXTO);
        c.gridy = 1;
        c.insets = new Insets(0, 0, 30, 0);
        formulario.add(subtitulo, c);

        c.gridy = 2;
        c.insets = new Insets(0, 0, 4, 0);
        formulario.add(new JLabel("Identificación"), c);
        JTextField txtId = new JTextField();
        txtId.setFont(txtId.getFont().deriveFont(16f));
        c.gridy = 3;
        c.insets = new Insets(0, 0, 16, 0);
        formulario.add(txtId, c);

        c.gridy = 4;
        c.insets = new Insets(0, 0, 4, 0);
        formulario.add(new JLabel("Contraseña"), c);
        JPasswordField txtPass = new JPasswordField();
        txtPass.setFont(txtPass.getFont().deriveFont(16f));
        c.gridy = 5;
        c.insets = new Insets(0, 0, 26, 0);
        formulario.add(txtPass, c);

        JButton btnIngresar = new JButton("Ingresar");
        btnIngresar.setPreferredSize(new Dimension(100, 46));
        c.gridy = 6;
        c.insets = new Insets(0, 0, 10, 0);
        formulario.add(btnIngresar, c);

        JButton btnRegistrar = new JButton("Registrarse");
        btnRegistrar.setBackground(Tema.GRIS_MEDIO);
        btnRegistrar.setPreferredSize(new Dimension(100, 40));
        c.gridy = 7;
        c.insets = new Insets(0, 0, 0, 0);
        formulario.add(btnRegistrar, c);

        add(formulario, BorderLayout.CENTER);
        getRootPane().setDefaultButton(btnIngresar); // Enter = Ingresar
        setLocationRelativeTo(null);

        btnIngresar.addActionListener(e -> {
            Usuario usuario = gestor.login(txtId.getText().trim(), new String(txtPass.getPassword()));
            if (usuario != null) {
                JOptionPane.showMessageDialog(this, "¡Bienvenido a tus créditos DUTS!\n" + usuario.getNombre(),
                        "Ingreso exitoso", JOptionPane.INFORMATION_MESSAGE);
                dispose();
                new DashboardFrame(usuario, gestor).setVisible(true);
            } else {
                Ui.mensaje(this, "Credenciales incorrectas.");
            }
        });

        btnRegistrar.addActionListener(e -> new RegistroFrame(gestor).setVisible(true));
    }
}
