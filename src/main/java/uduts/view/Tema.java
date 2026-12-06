package uduts.view;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import java.awt.Color;
import java.awt.Font;
import java.util.Enumeration;

/** Colores de la aplicación: predomina el negro, con verde como acento y blanco para el texto. */
public final class Tema {
    public static final Color NEGRO = new Color(0x0D0D0D);
    public static final Color GRIS_OSCURO = new Color(0x1C1C1C);
    public static final Color GRIS_MEDIO = new Color(0x333333);
    public static final Color GRIS_TEXTO = new Color(0xA8A8A8);
    public static final Color BLANCO = Color.WHITE;
    public static final Color VERDE = new Color(0x1B8F3F);
    public static final Color VERDE_CLARO = new Color(0x3DDC84);

    private Tema() { }

    /** Se llama una sola vez, antes de crear la primera ventana. */
    public static void aplicar() {
        try {
            MetalLookAndFeel.setCurrentTheme(new DefaultMetalTheme()); // tema plano, sin degradados
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (UnsupportedLookAndFeelException ex) {
            // se queda con el aspecto por defecto
        }

        fondo("Panel", "OptionPane", "Viewport", "ScrollPane", "CheckBox", "RootPane");
        texto("Label", "OptionPane.messageForeground", "OptionPane.foreground", "Panel");

        UIManager.put("Button.background", VERDE);
        UIManager.put("Button.foreground", BLANCO);
        UIManager.put("Button.select", VERDE_CLARO.darker());
        UIManager.put("Button.focus", VERDE_CLARO);
        UIManager.put("Button.disabledText", GRIS_TEXTO);
        UIManager.put("Button.border", BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(VERDE_CLARO.darker()), BorderFactory.createEmptyBorder(4, 12, 4, 12)));
        UIManager.put("Button.font", new FontUIResource("SansSerif", Font.BOLD, 13));

        for (String campo : new String[]{"TextField", "PasswordField", "TextArea", "FormattedTextField"}) {
            UIManager.put(campo + ".background", GRIS_OSCURO);
            UIManager.put(campo + ".foreground", BLANCO);
            UIManager.put(campo + ".caretForeground", VERDE_CLARO);
            UIManager.put(campo + ".selectionBackground", VERDE);
            UIManager.put(campo + ".selectionForeground", BLANCO);
            UIManager.put(campo + ".inactiveBackground", GRIS_MEDIO);
            UIManager.put(campo + ".inactiveForeground", GRIS_TEXTO);
            UIManager.put(campo + ".border", BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(GRIS_MEDIO), BorderFactory.createEmptyBorder(3, 5, 3, 5)));
        }

        for (String lista : new String[]{"ComboBox", "List"}) {
            UIManager.put(lista + ".background", GRIS_OSCURO);
            UIManager.put(lista + ".foreground", BLANCO);
            UIManager.put(lista + ".selectionBackground", VERDE);
            UIManager.put(lista + ".selectionForeground", BLANCO);
        }
        UIManager.put("ComboBox.buttonBackground", VERDE);
        UIManager.put("ComboBox.disabledBackground", GRIS_MEDIO);
        UIManager.put("ComboBox.disabledForeground", GRIS_TEXTO);

        UIManager.put("Table.background", GRIS_OSCURO);
        UIManager.put("Table.foreground", BLANCO);
        UIManager.put("Table.selectionBackground", VERDE);
        UIManager.put("Table.selectionForeground", BLANCO);
        UIManager.put("Table.gridColor", GRIS_MEDIO);
        UIManager.put("Table.rowHeight", 24);
        UIManager.put("TableHeader.background", VERDE);
        UIManager.put("TableHeader.foreground", BLANCO);

        UIManager.put("TabbedPane.background", GRIS_MEDIO);
        UIManager.put("TabbedPane.foreground", BLANCO);
        UIManager.put("TabbedPane.selected", VERDE);
        UIManager.put("TabbedPane.contentAreaColor", NEGRO);
        UIManager.put("TabbedPane.tabAreaBackground", NEGRO);
        UIManager.put("TabbedPane.focus", VERDE_CLARO);

        UIManager.put("ScrollPane.border", BorderFactory.createLineBorder(GRIS_MEDIO));
        UIManager.put("ScrollBar.background", GRIS_OSCURO);
        UIManager.put("ScrollBar.thumb", VERDE);
        UIManager.put("ScrollBar.track", GRIS_OSCURO);

        UIManager.put("ProgressBar.foreground", VERDE);
        UIManager.put("ProgressBar.background", GRIS_MEDIO);
        UIManager.put("ProgressBar.selectionForeground", BLANCO);
        UIManager.put("ProgressBar.selectionBackground", BLANCO);
        UIManager.put("ProgressBar.border", BorderFactory.createLineBorder(GRIS_MEDIO));

        ajustarFuentes();
    }

    /** Margen interno de la ventana, para que los componentes no queden pegados al borde. */
    public static void margen(RootPaneContainer ventana) {
        Border margen = BorderFactory.createEmptyBorder(14, 14, 14, 14);
        ((JComponent) ventana.getContentPane()).setBorder(margen);
    }

    /** Estilo de los títulos de cada ventana. */
    public static void titulo(JLabel etiqueta) {
        etiqueta.setForeground(VERDE_CLARO);
        etiqueta.setFont(etiqueta.getFont().deriveFont(Font.BOLD, 17f));
    }

    /** Título principal de una pantalla (verde y grande). */
    public static void tituloGrande(JLabel etiqueta, float tamano) {
        etiqueta.setForeground(VERDE_CLARO);
        etiqueta.setFont(etiqueta.getFont().deriveFont(Font.BOLD, tamano));
    }

    private static void fondo(String... componentes) {
        for (String c : componentes) {
            UIManager.put(c + ".background", new ColorUIResource(NEGRO));
        }
    }

    private static void texto(String... claves) {
        for (String c : claves) {
            String clave = c.contains(".") ? c : c + ".foreground";
            UIManager.put(clave, new ColorUIResource(BLANCO));
        }
        UIManager.put("Label.disabledForeground", GRIS_TEXTO);
    }

    private static void ajustarFuentes() {
        Enumeration<Object> claves = UIManager.getDefaults().keys();
        while (claves.hasMoreElements()) {
            Object clave = claves.nextElement();
            Object valor = UIManager.get(clave);
            if (valor instanceof FontUIResource && !"Button.font".equals(clave)) {
                UIManager.put(clave, new FontUIResource("SansSerif", Font.PLAIN, 13));
            }
        }
    }
}
