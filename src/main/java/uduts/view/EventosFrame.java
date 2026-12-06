package uduts.view;

import uduts.controller.GestorDuts;
import uduts.model.Evento;
import uduts.model.Usuario;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Lista de eventos UTS: todos pueden inscribirse o darse de baja; los directivos también hacen el CRUD. */
public class EventosFrame extends JDialog {
    private final GestorDuts gestor;
    private final Usuario usuario;
    private final DefaultTableModel modelo;
    private final JTable tabla;
    private final JTextArea detalle = new JTextArea(4, 30);
    private List<Evento> eventos = new ArrayList<>();

    public EventosFrame(JFrame padre, GestorDuts gestor, Usuario usuario) {
        super(padre, "Eventos UTS - ¿Dónde obtener DUTS?", true);
        this.gestor = gestor;
        this.usuario = usuario;
        setSize(760, 480);
        setLayout(new BorderLayout(10, 10));
        Tema.margen(this);

        modelo = Ui.modeloSoloLectura(new String[]{"ID", "Título", "Fecha", "Lugar", "DUTS", "Cupos", "Inscrito"});
        tabla = new JTable(modelo);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e -> mostrarDetalle());
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        detalle.setEditable(false);
        detalle.setLineWrap(true);
        detalle.setWrapStyleWord(true);

        JPanel botones = new JPanel(new FlowLayout());
        boton(botones, "Inscribirme", this::inscribirse);
        boton(botones, "Darme de baja", this::darseDeBaja);
        if (usuario.puedeAdministrar()) {
            boton(botones, "Crear", () -> formulario(null));
            boton(botones, "Editar", () -> formulario(seleccionado()));
            boton(botones, "Eliminar", this::eliminar);
        }
        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dispose());
        botones.add(btnCerrar);

        JPanel sur = new JPanel(new BorderLayout(5, 5));
        sur.add(new JScrollPane(detalle), BorderLayout.CENTER);
        sur.add(botones, BorderLayout.SOUTH);
        add(sur, BorderLayout.SOUTH);

        recargar();
        setLocationRelativeTo(padre);
    }

    private void boton(JPanel panel, String texto, Runnable accion) {
        JButton b = new JButton(texto);
        b.addActionListener(e -> Ui.ejecutar(this, accion));
        panel.add(b);
    }

    private void recargar() {
        eventos = gestor.getEventos();
        modelo.setRowCount(0);
        for (Evento ev : eventos) {
            modelo.addRow(new Object[]{ev.getId(), ev.getTitulo(), ev.getFecha(), ev.getLugar(),
                    ev.getRecompensaDuts(), ev.getInscritos().size() + "/" + ev.getCupo(),
                    ev.estaInscrito(usuario.getIdentificacion()) ? "Sí" : "No"});
        }
        detalle.setText("");
    }

    private Evento seleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= eventos.size()) {
            throw new IllegalStateException("Selecciona un evento de la lista");
        }
        return eventos.get(fila);
    }

    private void mostrarDetalle() {
        int fila = tabla.getSelectedRow();
        if (fila >= 0 && fila < eventos.size()) {
            detalle.setText(eventos.get(fila).getDescripcion());
        }
    }

    private void inscribirse() {
        Evento ev = seleccionado();
        gestor.inscribir(usuario, ev);
        recargar();
        Ui.mensaje(this, "Inscripción exitosa"
                + (ev.getRecompensaDuts() > 0 ? ". Recibiste " + ev.getRecompensaDuts() + " DUTS." : "."));
    }

    private void darseDeBaja() {
        Evento ev = seleccionado();
        gestor.darDeBaja(usuario, ev);
        recargar();
        Ui.mensaje(this, "Te diste de baja del evento.");
    }

    private void eliminar() {
        Evento ev = seleccionado();
        int r = JOptionPane.showConfirmDialog(this, "¿Eliminar el evento \"" + ev.getTitulo() + "\"?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (r == JOptionPane.YES_OPTION) {
            gestor.eliminarEvento(usuario, ev);
            recargar();
        }
    }

    /** Crea un evento nuevo (existente = null) o edita el que se pasa. */
    private void formulario(Evento existente) {
        JTextField txtTitulo = new JTextField(existente == null ? "" : existente.getTitulo());
        JTextField txtDescripcion = new JTextField(existente == null ? "" : existente.getDescripcion());
        JTextField txtFecha = new JTextField(existente == null ? LocalDate.now().plusDays(7).toString()
                : existente.getFecha().toString());
        JTextField txtLugar = new JTextField(existente == null ? "" : existente.getLugar());
        JTextField txtRecompensa = new JTextField(existente == null ? "0" : String.valueOf(existente.getRecompensaDuts()));
        JTextField txtCupo = new JTextField(existente == null ? "50" : String.valueOf(existente.getCupo()));

        JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));
        panel.add(new JLabel("Título:"));             panel.add(txtTitulo);
        panel.add(new JLabel("Descripción:"));        panel.add(txtDescripcion);
        panel.add(new JLabel("Fecha (AAAA-MM-DD):")); panel.add(txtFecha);
        panel.add(new JLabel("Lugar:"));              panel.add(txtLugar);
        panel.add(new JLabel("Recompensa (DUTS):"));  panel.add(txtRecompensa);
        panel.add(new JLabel("Cupo:"));               panel.add(txtCupo);

        int r = JOptionPane.showConfirmDialog(this, panel, existente == null ? "Nuevo evento" : "Editar evento",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return;

        LocalDate fecha = LocalDate.parse(txtFecha.getText().trim());
        int recompensa = Integer.parseInt(txtRecompensa.getText().trim());
        int cupo = Integer.parseInt(txtCupo.getText().trim());
        if (existente == null) {
            gestor.crearEvento(usuario, txtTitulo.getText(), txtDescripcion.getText(), fecha,
                    txtLugar.getText(), recompensa, cupo);
        } else {
            gestor.actualizarEvento(usuario, existente, txtTitulo.getText(), txtDescripcion.getText(), fecha,
                    txtLugar.getText(), recompensa, cupo);
        }
        recargar();
    }
}
