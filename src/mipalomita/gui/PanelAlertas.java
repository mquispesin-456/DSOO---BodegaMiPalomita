package mipalomita.gui;

import mipalomita.alertas.Alertable;
import mipalomita.gestion.Inventario;
import mipalomita.modelo.Producto;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;

/**
 * Pestaña "Alertas": reemplaza el antiguo panel fijo inferior por una vista
 * dedicada con resumen por severidad y reposicion rapida de stock.
 *
 * REFERENCIAS:
 * - [Tema 06]: JPanel, BorderLayout, GridLayout, FlowLayout, JButton,
 *   JOptionPane, Color RGB.
 * - [Proyecto existente / Conocimiento propio]: JTable, DefaultTableModel y
 *   DefaultTableCellRenderer para pintar filas por tipo de alerta.
 */
public class PanelAlertas extends JPanel {
    private Inventario inventario;
    private DefaultTableModel modeloTabla;
    private JTable tabla;
    private JLabel lblEstadoGeneral;
    private JLabel lblVencidos;
    private JLabel lblPorVencer;
    private JLabel lblStockBajo;
    private Runnable alCambiar;

    public PanelAlertas(Inventario inventario) {
        this.inventario = inventario;
        setLayout(new BorderLayout(16, 16));
        setBackground(EstilosUI.FONDO_PRINCIPAL);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        add(crearCabecera(), BorderLayout.NORTH);
        add(crearContenido(), BorderLayout.CENTER);

        actualizar();
    }

    private JPanel crearCabecera() {
        JPanel cabecera = new JPanel(new BorderLayout(10, 10));
        cabecera.setOpaque(false);

        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 2));
        textos.setOpaque(false);
        JLabel titulo = new JLabel("Centro de Alertas");
        titulo.setFont(EstilosUI.FUENTE_TITULO);
        titulo.setForeground(EstilosUI.TEXTO_OSCURO);
        lblEstadoGeneral = new JLabel("Revisando inventario...");
        lblEstadoGeneral.setFont(EstilosUI.FUENTE_NORMAL);
        lblEstadoGeneral.setForeground(EstilosUI.TEXTO_SUAVE);
        textos.add(titulo);
        textos.add(lblEstadoGeneral);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        JButton btnReponer = EstilosUI.botonSolido("+ Reponer stock seleccionado", EstilosUI.VERDE_PRIMARIO, Color.WHITE);
        btnReponer.addActionListener(e -> reponerSeleccionado());
        botones.add(btnReponer);

        cabecera.add(textos, BorderLayout.WEST);
        cabecera.add(botones, BorderLayout.EAST);
        return cabecera;
    }

    private JPanel crearContenido() {
        JPanel contenido = new JPanel(new BorderLayout(14, 14));
        contenido.setOpaque(false);

        JPanel resumen = new JPanel(new GridLayout(1, 3, 14, 14));
        resumen.setOpaque(false);

        lblVencidos = new JLabel("0");
        lblPorVencer = new JLabel("0");
        lblStockBajo = new JLabel("0");

        resumen.add(crearMiniTarjeta("Productos vencidos", lblVencidos, EstilosUI.ROJO_ALERTA));
        resumen.add(crearMiniTarjeta("Por vencer pronto", lblPorVencer, EstilosUI.NARANJA_AVISO));
        resumen.add(crearMiniTarjeta("Con stock bajo", lblStockBajo, EstilosUI.AMBAR_TEXTO));

        JPanel tarjetaTabla = EstilosUI.crearTarjeta(12);
        tarjetaTabla.setLayout(new BorderLayout());

        modeloTabla = new DefaultTableModel(new String[]{"Tipo", "Detalle de la alerta"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tabla = new JTable(modeloTabla);
        EstilosUI.estilizarTabla(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setDefaultRenderer(Object.class, new RenderAlerta());
        tabla.getColumnModel().getColumn(0).setMaxWidth(140);

        tarjetaTabla.add(new JScrollPane(tabla), BorderLayout.CENTER);

        contenido.add(resumen, BorderLayout.NORTH);
        contenido.add(tarjetaTabla, BorderLayout.CENTER);
        return contenido;
    }

    private JPanel crearMiniTarjeta(String titulo, JLabel valor, Color colorValor) {
        JPanel card = EstilosUI.crearTarjeta(12);
        card.setLayout(new GridLayout(2, 1, 0, 4));
        JLabel lblT = new JLabel(titulo);
        lblT.setFont(EstilosUI.FUENTE_NORMAL);
        lblT.setForeground(EstilosUI.TEXTO_SUAVE);
        valor.setFont(EstilosUI.FUENTE_TITULO);
        valor.setForeground(colorValor);
        card.add(lblT);
        card.add(valor);
        return card;
    }

    public void setAlCambiar(Runnable alCambiar) {
        this.alCambiar = alCambiar;
    }

    // Vuelve a leer el inventario. Devuelve la cantidad de alertas activas.
    public int actualizar() {
        modeloTabla.setRowCount(0);
        ArrayList<Alertable> alertas = inventario.obtenerAlertas();
        int vencidos = 0;
        int porVencer = 0;
        int stockBajo = 0;

        for (Alertable a : alertas) {
            String tipo = a.getTipo();
            if ("Vencido".equals(tipo)) {
                vencidos++;
            } else if ("Por vencer".equals(tipo)) {
                porVencer++;
            } else {
                stockBajo++;
            }
            modeloTabla.addRow(new Object[]{tipo, a.generarAlerta()});
        }

        lblVencidos.setText(String.valueOf(vencidos));
        lblPorVencer.setText(String.valueOf(porVencer));
        lblStockBajo.setText(String.valueOf(stockBajo));

        if (alertas.isEmpty()) {
            lblEstadoGeneral.setText("Todo en orden: no hay alertas pendientes en este momento.");
        } else {
            lblEstadoGeneral.setText("Tienes " + alertas.size() + " alerta(s) activa(s) que requieren atencion.");
        }
        return alertas.size();
    }

    private void reponerSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona una alerta de la tabla.", "Alertas", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String detalle = (String) modeloTabla.getValueAt(fila, 1);
        Producto objetivo = buscarProductoEnDetalle(detalle);
        if (objetivo == null) {
            JOptionPane.showMessageDialog(this, "No se pudo identificar el producto. Hazlo desde la pestaña Productos.", "Alertas", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String texto = JOptionPane.showInputDialog(this,
                "Cantidad a reponer para " + objetivo.getNombre() + " (stock actual: " + objetivo.getStock() + "):");
        if (texto == null) {
            return;
        }
        try {
            int cantidad = Integer.parseInt(texto.trim());
            if (!objetivo.aumentarStock(cantidad)) {
                JOptionPane.showMessageDialog(this, "La cantidad debe ser mayor que 0.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            actualizar();
            if (alCambiar != null) {
                alCambiar.run();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingresa un numero entero valido.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Producto buscarProductoEnDetalle(String detalle) {
        for (Producto p : inventario.ordenarPorNombre()) {
            if (detalle.contains(p.getNombre())) {
                return p;
            }
        }
        return null;
    }

    // [Proyecto existente] Pinta cada fila segun el tipo de alerta
    private static class RenderAlerta extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor,
                boolean seleccionada, boolean foco, int fila, int columna) {
            Component c = super.getTableCellRendererComponent(t, valor, seleccionada, foco, fila, columna);
            if (!seleccionada) {
                c.setBackground(colorDe((String) t.getValueAt(fila, 0)));
                c.setForeground(EstilosUI.TEXTO_OSCURO);
            }
            return c;
        }

        private Color colorDe(String tipo) {
            if ("Vencido".equals(tipo))    return EstilosUI.ROJO_SUAVE;
            if ("Por vencer".equals(tipo)) return EstilosUI.NARANJA_SUAVE;
            return new Color(255, 246, 196);
        }
    }
}
