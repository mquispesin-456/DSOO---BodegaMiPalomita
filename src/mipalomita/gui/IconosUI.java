package mipalomita.gui;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;

/**
 * Iconos vectoriales dibujados en Java (sin archivos PNG/JPG externos).
 *
 * REFERENCIAS:
 * - [Tema 06]: Uso de colores java.awt.Color en RGB.
 * - [Conocimiento propio]: Implementacion de la interfaz javax.swing.Icon con
 *   Graphics2D y trazos vectoriales (RenderingHints antialiasing) para que el
 *   logo de MiPalomita y los iconos del menu se vean nitidos en cualquier escala.
 */
public final class IconosUI {

    public enum Tipo {
        LOGO_PALOMA,
        INICIO,
        VENTA,
        PRODUCTOS,
        HISTORIAL,
        ALERTAS,
        REPORTES,
        CAJA,
        LUPA,
        AVISO
    }

    private IconosUI() {
    }

    public static Icon crear(Tipo tipo, int tamano, Color color) {
        return new IconoVectorial(tipo, tamano, color);
    }

    public static Icon crearBadgeRojo(int numero) {
        return new BadgeCircularIcon(numero);
    }

    private static class IconoVectorial implements Icon {
        private final Tipo tipo;
        private final int size;
        private final Color color;

        IconoVectorial(Tipo tipo, int size, Color color) {
            this.tipo = tipo;
            this.size = size;
            this.color = color;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.translate(x, y);

            double s = size / 24.0;
            g2.scale(s, s);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.85f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            switch (tipo) {
                case LOGO_PALOMA:
                    dibujarPaloma(g2);
                    break;
                case INICIO:
                    dibujarInicio(g2);
                    break;
                case VENTA:
                    dibujarCarrito(g2);
                    break;
                case PRODUCTOS:
                    dibujarCajaProducto(g2);
                    break;
                case HISTORIAL:
                    dibujarHistorial(g2);
                    break;
                case ALERTAS:
                    dibujarCampana(g2);
                    break;
                case REPORTES:
                    dibujarReportes(g2);
                    break;
                case CAJA:
                    dibujarCajaBilletera(g2);
                    break;
                case LUPA:
                    dibujarLupa(g2);
                    break;
                case AVISO:
                    dibujarAviso(g2);
                    break;
            }
            g2.dispose();
        }

        private void dibujarPaloma(Graphics2D g2) {
            // [Conocimiento propio] Renderiza el emoji de paloma (U+1F54A) con fuente
            // Segoe UI Emoji (o respaldo del sistema) dentro de un suave circulo calido.
            g2.setColor(EstilosUI.AMBAR_STOCK);
            g2.fillOval(1, 1, 22, 22);
            g2.setColor(new Color(214, 188, 132));
            g2.setStroke(new BasicStroke(1.0f));
            g2.drawOval(1, 1, 22, 22);

            String paloma = "\uD83D\uDD4A";
            int cp = paloma.codePointAt(0);
            Font fuente = new Font("Segoe UI Emoji", Font.PLAIN, 13);
            if (!fuente.canDisplay(cp)) {
                fuente = new Font("Segoe UI Symbol", Font.PLAIN, 13);
            }
            if (!fuente.canDisplay(cp)) {
                fuente = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
            }
            g2.setFont(fuente);
            g2.setColor(new Color(74, 52, 18));
            FontMetrics fm = g2.getFontMetrics();
            int tx = (24 - fm.stringWidth(paloma)) / 2;
            int ty = (24 - fm.getHeight()) / 2 + fm.getAscent() + 1;
            g2.drawString(paloma, tx, ty);
        }

        private void dibujarInicio(Graphics2D g2) {
            Path2D techo = new Path2D.Double();
            techo.moveTo(3, 11);
            techo.lineTo(12, 3);
            techo.lineTo(21, 11);
            g2.draw(techo);

            g2.drawRect(6, 11, 12, 10);
            g2.drawRect(10, 15, 4, 6);
        }

        private void dibujarCarrito(Graphics2D g2) {
            Path2D cuerpo = new Path2D.Double();
            cuerpo.moveTo(2, 4);
            cuerpo.lineTo(5, 4);
            cuerpo.lineTo(7, 15);
            cuerpo.lineTo(19, 15);
            cuerpo.lineTo(21, 7);
            cuerpo.lineTo(6, 7);
            g2.draw(cuerpo);

            g2.fillOval(8, 18, 3, 3);
            g2.fillOval(16, 18, 3, 3);
        }

        private void dibujarCajaProducto(Graphics2D g2) {
            Path2D hex = new Path2D.Double();
            hex.moveTo(12, 3);
            hex.lineTo(20, 7.5);
            hex.lineTo(20, 16.5);
            hex.lineTo(12, 21);
            hex.lineTo(4, 16.5);
            hex.lineTo(4, 7.5);
            hex.closePath();
            g2.draw(hex);

            g2.draw(new Line2D.Double(4, 7.5, 12, 12));
            g2.draw(new Line2D.Double(20, 7.5, 12, 12));
            g2.drawLine(12, 12, 12, 21);
        }

        private void dibujarHistorial(Graphics2D g2) {
            g2.drawArc(4, 4, 16, 16, 40, 290);
            // Flecha superior izquierda
            g2.drawLine(4, 5, 4, 9);
            g2.drawLine(4, 9, 8, 9);
            // Agujas del reloj
            g2.drawLine(12, 8, 12, 12);
            g2.drawLine(12, 12, 15, 14);
        }

        private void dibujarCampana(Graphics2D g2) {
            Path2D campana = new Path2D.Double();
            campana.moveTo(6, 16);
            campana.lineTo(6, 10);
            campana.curveTo(6, 6.5, 8.5, 4, 12, 4);
            campana.curveTo(15.5, 4, 18, 6.5, 18, 10);
            campana.lineTo(18, 16);
            campana.lineTo(20, 18);
            campana.lineTo(4, 18);
            campana.closePath();
            g2.draw(campana);
            g2.drawArc(10, 19, 4, 2, 180, 180);
        }

        private void dibujarReportes(Graphics2D g2) {
            g2.drawRoundRect(4, 4, 16, 16, 3, 3);
            g2.drawLine(8, 16, 8, 12);
            g2.drawLine(12, 16, 12, 8);
            g2.drawLine(16, 16, 16, 10);
        }

        private void dibujarCajaBilletera(Graphics2D g2) {
            g2.drawRoundRect(3, 6, 18, 13, 3, 3);
            g2.drawLine(3, 10, 21, 10);
            g2.drawRoundRect(15, 12, 6, 4, 2, 2);
        }

        private void dibujarLupa(Graphics2D g2) {
            g2.drawOval(4, 4, 12, 12);
            g2.draw(new Line2D.Double(14.5, 14.5, 20, 20));
        }

        private void dibujarAviso(Graphics2D g2) {
            Path2D tri = new Path2D.Double();
            tri.moveTo(12, 3);
            tri.lineTo(21, 19);
            tri.lineTo(3, 19);
            tri.closePath();
            g2.draw(tri);
            g2.drawLine(12, 9, 12, 14);
            g2.fillOval(11, 16, 2, 2);
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }

    private static class BadgeCircularIcon implements Icon {
        private final int numero;
        private static final int DIAMETRO = 20;

        BadgeCircularIcon(int numero) {
            this.numero = numero;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(EstilosUI.ROJO_ALERTA);
            g2.fillOval(x, y, DIAMETRO, DIAMETRO);

            g2.setColor(Color.WHITE);
            g2.setFont(EstilosUI.FUENTE_PEQUENA_BOLD);
            String texto = numero > 99 ? "99+" : String.valueOf(numero);
            int anchoTexto = g2.getFontMetrics().stringWidth(texto);
            int altoTexto = g2.getFontMetrics().getAscent();
            g2.drawString(texto, x + (DIAMETRO - anchoTexto) / 2, y + (DIAMETRO + altoTexto) / 2 - 2);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return DIAMETRO;
        }

        @Override
        public int getIconHeight() {
            return DIAMETRO;
        }
    }
}
