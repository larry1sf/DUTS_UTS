package uduts.view;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

/** Muestra la imagen de la UTS ajustada al ancho, con un degradado hacia negro en el borde inferior. */
public class ImagenPanel extends JPanel {
    private static final String RECURSO = "/imagen_uts.png";
    private static final int DEGRADADO = 80;
    private static final BufferedImage IMAGEN = cargar();

    public ImagenPanel(int ancho) {
        int alto = IMAGEN == null ? ancho * 4 / 5 : Math.round(ancho * (float) IMAGEN.getHeight() / IMAGEN.getWidth());
        setPreferredSize(new Dimension(ancho, alto));
        setBackground(Tema.NEGRO);
    }

    private static BufferedImage cargar() {
        try (InputStream in = ImagenPanel.class.getResourceAsStream(RECURSO)) {
            return in == null ? null : ImageIO.read(in);
        } catch (IOException ex) {
            return null; // sin imagen la pantalla funciona igual, solo queda el fondo negro
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (IMAGEN == null) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.drawImage(IMAGEN, 0, 0, getWidth(), getHeight(), null);
        Color transparente = new Color(Tema.NEGRO.getRed(), Tema.NEGRO.getGreen(), Tema.NEGRO.getBlue(), 0);
        g2.setPaint(new GradientPaint(0, getHeight() - DEGRADADO, transparente, 0, getHeight(), Tema.NEGRO));
        g2.fillRect(0, getHeight() - DEGRADADO, getWidth(), DEGRADADO);
        g2.dispose();
    }
}
