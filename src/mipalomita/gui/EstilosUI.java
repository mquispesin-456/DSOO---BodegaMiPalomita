package mipalomita.gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/**
 * Paleta de colores, fuentes y ayudantes visuales para Bodega MiPalomita.
 *
 * REFERENCIAS:
 * - [Tema 06]: Uso de objetos java.awt.Color en RGB (new Color(r, g, b)),
 *   setBackground(), setForeground() y SwingConstants.
 * - [Conocimiento propio]: Centralizacion de estilos, tipografia Font,
 *   BorderFactory (bordes compuestos/margenes) y configuracion de JButton
 *   (setOpaque/setFocusPainted) para que los colores RGB se pinten bien en Windows.
 */
public final class EstilosUI {

    // --- [Tema 06] Objetos Color RGB ---
    public static final Color FONDO_BARRA_LATERAL = new Color(249, 246, 238); // crema suave
    public static final Color FONDO_PRINCIPAL     = new Color(245, 242, 234); // beige claro
    public static final Color FONDO_TARJETA       = Color.WHITE;
    public static final Color BORDE_SUAVE         = new Color(224, 219, 208);

    public static final Color VERDE_PRIMARIO      = new Color(16, 138, 91);   // esmeralda
    public static final Color VERDE_SUAVE         = new Color(220, 245, 234);
    public static final Color MORADO_YAPE         = new Color(116, 34, 132);
    public static final Color MORADO_YAPE_SUAVE   = new Color(243, 232, 248);

    public static final Color AMBAR_STOCK         = new Color(247, 227, 181);
    public static final Color AMBAR_TEXTO         = new Color(110, 72, 12);
    public static final Color AMBAR_BAJO_FONDO    = new Color(254, 243, 199);
    public static final Color NARANJA_AVISO       = new Color(234, 128, 16);
    public static final Color NARANJA_SUAVE       = new Color(254, 235, 200);
    public static final Color ROJO_ALERTA         = new Color(214, 54, 54);
    public static final Color ROJO_SUAVE          = new Color(254, 226, 226);

    public static final Color GRIS_BOTON          = new Color(235, 233, 226);
    public static final Color TEXTO_OSCURO        = new Color(31, 41, 55);
    public static final Color TEXTO_SUAVE         = new Color(107, 114, 128);

    // --- [Conocimiento propio] Fuentes uniformes ---
    public static final Font FUENTE_TITULO        = new Font("SansSerif", Font.BOLD, 20);
    public static final Font FUENTE_SUBTITULO     = new Font("SansSerif", Font.BOLD, 15);
    public static final Font FUENTE_NORMAL        = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FUENTE_NEGRITA       = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FUENTE_PEQUENA       = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font FUENTE_PEQUENA_BOLD  = new Font("SansSerif", Font.BOLD, 12);
    public static final Font FUENTE_PRECIO        = new Font("SansSerif", Font.BOLD, 16);
    public static final Font FUENTE_MONO          = new Font(Font.MONOSPACED, Font.PLAIN, 13);

    private EstilosUI() {
    }

    /** [Conocimiento propio] Borde de tarjeta con linea sutil y margen interno. */
    public static Border bordeTarjeta(int padding) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE_SUAVE, 1),
                BorderFactory.createEmptyBorder(padding, padding, padding, padding)
        );
    }

    /** [Conocimiento propio] Crea un JPanel con fondo blanco y borde de tarjeta. */
    public static JPanel crearTarjeta(int padding) {
        JPanel panel = new JPanel();
        panel.setBackground(FONDO_TARJETA);
        panel.setBorder(bordeTarjeta(padding));
        return panel;
    }

    /**
     * [Tema 06 + Conocimiento propio] Estiliza un JButton con colores RGB,
     * asegurando pintado solido en Windows mediante setOpaque(true).
     */
    public static JButton botonSolido(String texto, Color fondo, Color textoColor) {
        JButton btn = new JButton(texto);
        btn.setBackground(fondo);
        btn.setForeground(textoColor);
        btn.setFont(FUENTE_NEGRITA);
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /** Boton secundario / chip de filtro con borde sutil. */
    public static JButton botonSecundario(String texto) {
        JButton btn = new JButton(texto);
        btn.setBackground(Color.WHITE);
        btn.setForeground(TEXTO_OSCURO);
        btn.setFont(FUENTE_NORMAL);
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE_SUAVE, 1),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /** Estiliza un campo de texto con padding comodo. */
    public static JTextField campoTexto(int columnas) {
        JTextField txt = new JTextField(columnas);
        txt.setFont(FUENTE_NORMAL);
        txt.setBackground(Color.WHITE);
        txt.setForeground(TEXTO_OSCURO);
        txt.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE_SUAVE, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        return txt;
    }

    /**
     * [Conocimiento propio] Agrega texto guia gris (placeholder) a un JTextField
     * usando FocusAdapter; solo se muestra cuando el campo esta vacio y sin foco.
     */
    public static void aplicarPlaceholder(JTextField txt, String placeholder) {
        txt.setText(placeholder);
        txt.setForeground(TEXTO_SUAVE);
        txt.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (txt.getText().equals(placeholder) && txt.getForeground().equals(TEXTO_SUAVE)) {
                    txt.setText("");
                    txt.setForeground(TEXTO_OSCURO);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (txt.getText().trim().isEmpty()) {
                    txt.setText(placeholder);
                    txt.setForeground(TEXTO_SUAVE);
                }
            }
        });
    }

    /** Devuelve el texto ingresado ignorando el placeholder gris. */
    public static String textoReal(JTextField txt, String placeholder) {
        if (txt == null) {
            return "";
        }
        String valor = txt.getText();
        if (valor.equals(placeholder) && txt.getForeground().equals(TEXTO_SUAVE)) {
            return "";
        }
        return valor.trim();
    }

    /** Etiqueta tipo pildora (badge) de estado/stock. */
    public static JLabel pildora(String texto, Color fondo, Color colorTexto) {
        JLabel lbl = new JLabel(texto, SwingConstants.CENTER);
        lbl.setOpaque(true);
        lbl.setBackground(fondo);
        lbl.setForeground(colorTexto);
        lbl.setFont(FUENTE_PEQUENA_BOLD);
        lbl.setBorder(BorderFactory.createEmptyBorder(4, 9, 4, 9));
        return lbl;
    }

    /** Aplica estilo uniforme a las tablas JTable existentes. */
    public static void estilizarTabla(JTable tabla) {
        tabla.setRowHeight(30);
        tabla.setFont(FUENTE_NORMAL);
        tabla.setForeground(TEXTO_OSCURO);
        tabla.setBackground(Color.WHITE);
        tabla.setGridColor(new Color(238, 235, 228));
        tabla.setSelectionBackground(VERDE_SUAVE);
        tabla.setSelectionForeground(TEXTO_OSCURO);
        tabla.getTableHeader().setFont(FUENTE_NEGRITA);
        tabla.getTableHeader().setBackground(FONDO_BARRA_LATERAL);
        tabla.getTableHeader().setForeground(TEXTO_OSCURO);
    }
}
