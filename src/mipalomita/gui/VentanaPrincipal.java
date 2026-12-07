package mipalomita.gui;

import mipalomita.gestion.Bodega;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Ventana principal de Bodega MiPalomita con barra lateral izquierda,
 * logo e iconos vectoriales, y cambio dinamico entre 7 pantallas
 * (conectada con PanelReporte de base de datos).
 *
 * REFERENCIAS:
 * - [Tema 06]: JFrame, JPanel embebidos, BorderLayout (WEST + CENTER),
 *   GridLayout, Color RGB, clase interior ActionListener con getSource(),
 *   y validate() al cambiar de vista.
 * - [Proyecto real]: usa PanelReporte conectado a ReporteDAO/ReporteDiario.
 */
public class VentanaPrincipal extends JFrame {
    private PanelInicio panelInicio;
    private PanelVenta panelVenta;
    private PanelProductos panelProductos;
    private PanelHistorial panelHistorial;
    private PanelAlertas panelAlertas;
    private PanelReporte panelReporte;
    private PanelCaja panelCaja;

    private JPanel contenedorPrincipal;
    private JButton btnInicio;
    private JButton btnVenta;
    private JButton btnProductos;
    private JButton btnHistorial;
    private JButton btnAlertas;
    private JLabel lblTextoAlertas;
    private JLabel lblBadgeAlertas;
    private JButton btnReportes;
    private JButton btnCaja;

    private String vistaActual = "VENTA";

    public VentanaPrincipal(Bodega bodega) {
        super("Bodega MiPalomita");
        aplicarLookAndFeelBase();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        panelProductos = new PanelProductos(bodega.getInventario());
        panelVenta = new PanelVenta(bodega.getInventario(), bodega.getHistorial());
        panelHistorial = new PanelHistorial(bodega.getHistorial());
        panelAlertas = new PanelAlertas(bodega.getInventario());
        panelReporte = new PanelReporte();
        panelCaja = new PanelCaja(bodega.getHistorial());
        panelInicio = new PanelInicio(bodega.getInventario(), bodega.getHistorial(), this::mostrarVista);

        panelProductos.setAlCambiar(this::refrescarTodo);
        panelVenta.setAlCobrar(this::refrescarTodo);
        panelAlertas.setAlCambiar(this::refrescarTodo);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(EstilosUI.FONDO_PRINCIPAL);

        contenedorPrincipal = new JPanel(new BorderLayout());
        contenedorPrincipal.setBackground(EstilosUI.FONDO_PRINCIPAL);

        raiz.add(crearBarraLateral(), BorderLayout.WEST);
        raiz.add(contenedorPrincipal, BorderLayout.CENTER);
        setContentPane(raiz);

        mostrarVista("VENTA");
        refrescarTodo();

        setSize(1260, 760);
        setMinimumSize(new Dimension(1120, 680));
        setLocationRelativeTo(null);
    }

    private void aplicarLookAndFeelBase() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }
    }

    private JPanel crearBarraLateral() {
        JPanel barra = new JPanel(new BorderLayout(0, 18));
        barra.setBackground(EstilosUI.FONDO_BARRA_LATERAL);
        barra.setPreferredSize(new Dimension(215, 0));
        barra.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, EstilosUI.BORDE_SUAVE),
                BorderFactory.createEmptyBorder(18, 14, 18, 14)
        ));

        JPanel cabeceraMarca = new JPanel(new BorderLayout(10, 8));
        cabeceraMarca.setOpaque(false);

        JLabel lblLogo = new JLabel(IconosUI.crear(IconosUI.Tipo.LOGO_PALOMA, 38, EstilosUI.AMBAR_TEXTO));
        JPanel textosMarca = new JPanel(new GridLayout(2, 1, 0, 0));
        textosMarca.setOpaque(false);
        JLabel lblBodega = new JLabel("Bodega");
        lblBodega.setFont(EstilosUI.FUENTE_NORMAL);
        lblBodega.setForeground(EstilosUI.TEXTO_SUAVE);
        JLabel lblNombre = new JLabel("MiPalomita");
        lblNombre.setFont(EstilosUI.FUENTE_TITULO);
        lblNombre.setForeground(EstilosUI.TEXTO_OSCURO);
        textosMarca.add(lblBodega);
        textosMarca.add(lblNombre);

        JPanel filaLogo = new JPanel(new BorderLayout(8, 0));
        filaLogo.setOpaque(false);
        filaLogo.add(lblLogo, BorderLayout.WEST);
        filaLogo.add(textosMarca, BorderLayout.CENTER);

        JLabel lblTurno = EstilosUI.pildora("Turno Abierto", EstilosUI.VERDE_SUAVE, EstilosUI.VERDE_PRIMARIO);
        cabeceraMarca.add(filaLogo, BorderLayout.CENTER);
        cabeceraMarca.add(lblTurno, BorderLayout.SOUTH);

        JPanel menu = new JPanel(new GridLayout(0, 1, 0, 6));
        menu.setOpaque(false);

        btnInicio = crearBotonMenu("Inicio");
        btnVenta = crearBotonMenu("Punto de Venta");
        btnProductos = crearBotonMenu("Productos");
        btnHistorial = crearBotonMenu("Historial");
        btnAlertas = crearBotonAlertas();
        btnReportes = crearBotonMenu("Reportes");
        btnCaja = crearBotonMenu("Caja");

        ListenerMenu listener = new ListenerMenu();
        btnInicio.addActionListener(listener);
        btnVenta.addActionListener(listener);
        btnProductos.addActionListener(listener);
        btnHistorial.addActionListener(listener);
        btnAlertas.addActionListener(listener);
        btnReportes.addActionListener(listener);
        btnCaja.addActionListener(listener);

        menu.add(btnInicio);
        menu.add(btnVenta);
        menu.add(btnProductos);
        menu.add(btnHistorial);
        menu.add(btnAlertas);
        menu.add(btnReportes);
        menu.add(btnCaja);

        JPanel zonaSuperiorMenu = new JPanel(new BorderLayout(0, 18));
        zonaSuperiorMenu.setOpaque(false);
        zonaSuperiorMenu.add(cabeceraMarca, BorderLayout.NORTH);
        zonaSuperiorMenu.add(menu, BorderLayout.CENTER);

        JLabel pie = new JLabel("<html>Sistema POS v2.0<br>Moneda: Soles (S/)</html>");
        pie.setFont(EstilosUI.FUENTE_PEQUENA);
        pie.setForeground(EstilosUI.TEXTO_SUAVE);

        barra.add(zonaSuperiorMenu, BorderLayout.NORTH);
        barra.add(pie, BorderLayout.SOUTH);
        return barra;
    }

    private JButton crearBotonMenu(String texto) {
        JButton btn = new JButton(texto);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setIconTextGap(10);
        btn.setFont(EstilosUI.FUENTE_NEGRITA);
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        return btn;
    }

    private JButton crearBotonAlertas() {
        JButton btn = new JButton();
        btn.setLayout(new BorderLayout(6, 0));
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        lblTextoAlertas = new JLabel("Alertas");
        lblTextoAlertas.setFont(EstilosUI.FUENTE_NEGRITA);
        lblTextoAlertas.setIconTextGap(10);

        lblBadgeAlertas = new JLabel();
        lblBadgeAlertas.setHorizontalAlignment(SwingConstants.RIGHT);

        btn.add(lblTextoAlertas, BorderLayout.WEST);
        btn.add(lblBadgeAlertas, BorderLayout.EAST);
        return btn;
    }

    public void mostrarVista(String clave) {
        vistaActual = clave;
        contenedorPrincipal.removeAll();

        if ("INICIO".equals(clave)) {
            panelInicio.actualizar();
            contenedorPrincipal.add(panelInicio, BorderLayout.CENTER);
        } else if ("PRODUCTOS".equals(clave)) {
            panelProductos.actualizarTabla();
            contenedorPrincipal.add(panelProductos, BorderLayout.CENTER);
        } else if ("HISTORIAL".equals(clave)) {
            panelHistorial.actualizar();
            contenedorPrincipal.add(panelHistorial, BorderLayout.CENTER);
        } else if ("ALERTAS".equals(clave)) {
            panelAlertas.actualizar();
            contenedorPrincipal.add(panelAlertas, BorderLayout.CENTER);
        } else if ("REPORTES".equals(clave)) {
            panelReporte.actualizar();
            contenedorPrincipal.add(panelReporte, BorderLayout.CENTER);
        } else if ("CAJA".equals(clave)) {
            panelCaja.actualizar();
            contenedorPrincipal.add(panelCaja, BorderLayout.CENTER);
        } else {
            vistaActual = "VENTA";
            panelVenta.actualizarCatalogo();
            contenedorPrincipal.add(panelVenta, BorderLayout.CENTER);
        }

        contenedorPrincipal.validate();
        contenedorPrincipal.repaint();
        actualizarEstilosMenu();
    }

    private void actualizarEstilosMenu() {
        estilizarBotonMenu(btnInicio, IconosUI.Tipo.INICIO, "INICIO".equals(vistaActual));
        estilizarBotonMenu(btnVenta, IconosUI.Tipo.VENTA, "VENTA".equals(vistaActual));
        estilizarBotonMenu(btnProductos, IconosUI.Tipo.PRODUCTOS, "PRODUCTOS".equals(vistaActual));
        estilizarBotonMenu(btnHistorial, IconosUI.Tipo.HISTORIAL, "HISTORIAL".equals(vistaActual));
        estilizarBotonAlertas("ALERTAS".equals(vistaActual));
        estilizarBotonMenu(btnReportes, IconosUI.Tipo.REPORTES, "REPORTES".equals(vistaActual));
        estilizarBotonMenu(btnCaja, IconosUI.Tipo.CAJA, "CAJA".equals(vistaActual));
    }

    private void estilizarBotonMenu(JButton btn, IconosUI.Tipo tipoIcono, boolean activo) {
        Color colorContenido = activo ? Color.WHITE : EstilosUI.TEXTO_OSCURO;
        btn.setBackground(activo ? EstilosUI.VERDE_PRIMARIO : EstilosUI.FONDO_BARRA_LATERAL);
        btn.setForeground(colorContenido);
        btn.setIcon(IconosUI.crear(tipoIcono, 18, colorContenido));
    }

    private void estilizarBotonAlertas(boolean activo) {
        Color colorContenido = activo ? Color.WHITE : EstilosUI.TEXTO_OSCURO;
        btnAlertas.setBackground(activo ? EstilosUI.VERDE_PRIMARIO : EstilosUI.FONDO_BARRA_LATERAL);
        lblTextoAlertas.setForeground(colorContenido);
        lblTextoAlertas.setIcon(IconosUI.crear(IconosUI.Tipo.ALERTAS, 18, colorContenido));
    }

    private void refrescarTodo() {
        panelProductos.actualizarTabla();
        panelVenta.actualizarCatalogo();
        panelHistorial.actualizar();
        panelReporte.actualizar();
        panelCaja.actualizar();
        panelInicio.actualizar();
        int cantAlertas = panelAlertas.actualizar();
        if (cantAlertas > 0) {
            lblBadgeAlertas.setIcon(IconosUI.crearBadgeRojo(cantAlertas));
            lblBadgeAlertas.setVisible(true);
        } else {
            lblBadgeAlertas.setIcon(null);
            lblBadgeAlertas.setVisible(false);
        }
        actualizarEstilosMenu();
    }

    private class ListenerMenu implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Object src = e.getSource();
            if (src == btnInicio) {
                mostrarVista("INICIO");
            } else if (src == btnVenta) {
                mostrarVista("VENTA");
            } else if (src == btnProductos) {
                mostrarVista("PRODUCTOS");
            } else if (src == btnHistorial) {
                mostrarVista("HISTORIAL");
            } else if (src == btnAlertas) {
                mostrarVista("ALERTAS");
            } else if (src == btnReportes) {
                mostrarVista("REPORTES");
            } else if (src == btnCaja) {
                mostrarVista("CAJA");
            }
        }
    }
}
