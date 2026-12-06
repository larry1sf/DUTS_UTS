package uduts.view;

import uduts.controller.GestorDuts;
import uduts.model.TipoUsuario;
import uduts.model.Usuario;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class RegistroFrame extends JFrame {

    public RegistroFrame(GestorDuts gestor) {
        setTitle("Registro de Usuario");
        setSize(500, 380);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new GridLayout(7, 2, 10, 10));
        Tema.margen(this);

        add(new JLabel("Nombre Completo:"));
        JTextField txtNombre = new JTextField();
        add(txtNombre);

        add(new JLabel("Identificación:"));
        JTextField txtId = new JTextField();
        add(txtId);

        add(new JLabel("Nueva Contraseña:"));
        JPasswordField txtPass = new JPasswordField();
        add(txtPass);

        add(new JLabel("Tipo de usuario:"));
        // Solo se ofrecen los tipos que permiten registro (sin técnico ni virtual)
        List<TipoUsuario> opciones = new ArrayList<>();
        for (TipoUsuario t : TipoUsuario.values()) {
            if (t.seRegistra()) opciones.add(t);
        }
        JComboBox<TipoUsuario> cmbTipo = new JComboBox<>(opciones.toArray(new TipoUsuario[0]));
        add(cmbTipo);

        // Los semestres disponibles dependen del tipo (técnico 4, ingeniería 10...)
        add(new JLabel("Semestre:"));
        JComboBox<Integer> cmbSemestre = new JComboBox<>();
        add(cmbSemestre);

        add(new JLabel("Código institucional (directivos):"));
        JPasswordField txtCodigo = new JPasswordField();
        add(txtCodigo);

        Runnable actualizarSemestres = () -> {
            TipoUsuario tipo = (TipoUsuario) cmbTipo.getSelectedItem();
            DefaultComboBoxModel<Integer> modelo = new DefaultComboBoxModel<>();
            for (int i = tipo.getSemestreMin(); i <= tipo.getSemestreMax(); i++) {
                modelo.addElement(i);
            }
            cmbSemestre.setModel(modelo);
            cmbSemestre.setEnabled(tipo.esEstudiante());
            txtCodigo.setEnabled(!tipo.esEstudiante());
        };
        cmbTipo.addActionListener(e -> actualizarSemestres.run());
        actualizarSemestres.run();

        JButton btnCancelar = new JButton("Cancelar");
        add(btnCancelar);

        JButton btnRegistrar = new JButton("Registrar");
        add(btnRegistrar);

        setLocationRelativeTo(null);

        btnCancelar.addActionListener(e -> dispose());

        btnRegistrar.addActionListener(e -> Ui.ejecutar(this, () -> {
            TipoUsuario tipo = (TipoUsuario) cmbTipo.getSelectedItem();
            int semestre = tipo.esEstudiante() ? (Integer) cmbSemestre.getSelectedItem() : 0;
            Usuario nuevo = gestor.registrar(tipo, txtId.getText(), txtNombre.getText(),
                    new String(txtPass.getPassword()), semestre, new String(txtCodigo.getPassword()));
            Ui.mensaje(this, "Usuario registrado"
                    + (nuevo.getSaldoDuts() > 0 ? " con " + nuevo.getSaldoDuts() + " DUTS de bono." : "."));
            dispose();
        }));
    }
}
