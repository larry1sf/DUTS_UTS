package uduts.view;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;

/** Columna izquierda de login y funcionalidades: la imagen de la UTS y debajo el lema en verde. */
public class PanelMarca extends JPanel {

    public PanelMarca(int ancho, String lema, String detalle) {
        super(new BorderLayout());
        setBackground(Tema.NEGRO);
        add(new ImagenPanel(ancho), BorderLayout.NORTH);

        JLabel lblLema = new JLabel(lema, SwingConstants.CENTER);
        Tema.tituloGrande(lblLema, 26f);
        JLabel lblDetalle = new JLabel("<html><div style='text-align:center'>" + detalle + "</div></html>",
                SwingConstants.CENTER);
        lblDetalle.setForeground(Tema.GRIS_TEXTO);

        JPanel textos = new JPanel(new GridLayout(0, 1, 0, 6));
        textos.setOpaque(false);
        textos.setBorder(BorderFactory.createEmptyBorder(6, 20, 0, 20));
        textos.add(lblLema);
        textos.add(lblDetalle);
        JPanel anclaje = new JPanel(new BorderLayout());
        anclaje.setOpaque(false);
        anclaje.add(textos, BorderLayout.NORTH);
        add(anclaje, BorderLayout.CENTER);
    }
}
