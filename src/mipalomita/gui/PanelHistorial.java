package mipalomita.gui;

import mipalomita.gestion.HistorialVentas;
import mipalomita.modelo.Venta;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;

/**
 * Pestaña "Historial": listado de ventas con filtro por metodo de pago,
 * busqueda por numero de boleta y vista previa del comprobante.
 *
 * REFERENCIAS:
 * - [Tema 06]: JPanel embebidos, BorderLayout, FlowLayout, GridLayout,
 *   JComboBox, JTextField, JTextArea, JLabel, Color RGB.
 * - [Proyecto existente / Conocimiento propio]: JTable, DefaultTableModel
 *   y DocumentListener.
 */
public class PanelHistorial extends JPanel {
    private HistorialVentas historial;
    private DefaultTableModel modeloTabla;
    private JTable tabla;
    private JTextArea areaBoleta;
    private JLabel lblResumen;
    private JComboBox<String> cmbMetodo;
    private JTextField txtBuscarBoleta;
    private final ArrayList<Venta> ventasVisibles = new ArrayList<>();

    public PanelHistorial(HistorialVentas historial) {
        this.historial = historial;
        setLayout(new BorderLayout(14, 14));
        setBackground(EstilosUI.FONDO_PRINCIPAL);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        add(crearCabecera(), BorderLayout.NORTH);
        add(crearContenido(), BorderLayout.CENTER);

        actualizar();
    }

    private JPanel crearCabecera() {
        JPanel cabecera = new JPanel(new BorderLayout(10, 8));
        cabecera.setOpaque(false);

        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 2));
        textos.setOpaque(false);
        JLabel titulo = new JLabel("Historial de Ventas");
        titulo.setFont(EstilosUI.FUENTE_TITULO);
        titulo.setForeground(EstilosUI.TEXTO_OSCURO);

        lblResumen = new JLabel("Aun no hay ventas registradas.");
        lblResumen.setFont(EstilosUI.FUENTE_NORMAL);
        lblResumen.setForeground(EstilosUI.TEXTO_SUAVE);

        textos.add(titulo);
        textos.add(lblResumen);

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filtros.setOpaque(false);

        txtBuscarBoleta = EstilosUI.campoTexto(8);
        txtBuscarBoleta.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { actualizar(); }
            @Override
            public void removeUpdate(DocumentEvent e) { actualizar(); }
            @Override
            public void changedUpdate(DocumentEvent e) { actualizar(); }
        });

        cmbMetodo = new JComboBox<>(new String[]{"Todos los pagos", "Efectivo", "Yape"});
        cmbMetodo.setFont(EstilosUI.FUENTE_NORMAL);
        cmbMetodo.addActionListener(e -> actualizar());

        filtros.add(new JLabel("Boleta N°:"));
        filtros.add(txtBuscarBoleta);
        filtros.add(new JLabel("Pago:"));
        filtros.add(cmbMetodo);

        cabecera.add(textos, BorderLayout.WEST);
        cabecera.add(filtros, BorderLayout.EAST);
        return cabecera;
    }

    private JPanel crearContenido() {
        JPanel cuerpo = new JPanel(new BorderLayout(14, 0));
        cuerpo.setOpaque(false);

        JPanel tarjetaTabla = EstilosUI.crearTarjeta(12);
        tarjetaTabla.setLayout(new BorderLayout());

        String[] columnas = {"Boleta N°", "Fecha", "Unidades", "Pago", "Total (S/)", "Vuelto (S/)"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tabla = new JTable(modeloTabla);
        EstilosUI.estilizarTabla(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarBoletaSeleccionada();
            }
        });
        tarjetaTabla.add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel tarjetaBoleta = EstilosUI.crearTarjeta(14);
        tarjetaBoleta.setLayout(new BorderLayout(0, 10));
        tarjetaBoleta.setPreferredSize(new Dimension(300, 0));

        JLabel lblBoleta = new JLabel("Detalle de Boleta");
        lblBoleta.setFont(EstilosUI.FUENTE_SUBTITULO);
        lblBoleta.setForeground(EstilosUI.TEXTO_OSCURO);

        areaBoleta = new JTextArea();
        areaBoleta.setEditable(false);
        areaBoleta.setFont(EstilosUI.FUENTE_MONO);
        areaBoleta.setBackground(EstilosUI.FONDO_BARRA_LATERAL);
        areaBoleta.setForeground(EstilosUI.TEXTO_OSCURO);
        areaBoleta.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane scrollBoleta = new JScrollPane(areaBoleta);
        scrollBoleta.setBorder(BorderFactory.createLineBorder(EstilosUI.BORDE_SUAVE, 1));

        tarjetaBoleta.add(lblBoleta, BorderLayout.NORTH);
        tarjetaBoleta.add(scrollBoleta, BorderLayout.CENTER);

        cuerpo.add(tarjetaTabla, BorderLayout.CENTER);
        cuerpo.add(tarjetaBoleta, BorderLayout.EAST);
        return cuerpo;
    }

    public void actualizar() {
        modeloTabla.setRowCount(0);
        ventasVisibles.clear();

        String metodoFiltro = cmbMetodo == null ? "Todos los pagos" : (String) cmbMetodo.getSelectedItem();
        String boletaFiltro = txtBuscarBoleta == null ? "" : txtBuscarBoleta.getText().trim();

        ArrayList<Venta> ventas = historial.getVentas();
        for (int i = ventas.size() - 1; i >= 0; i--) {
            Venta v = ventas.get(i);
            String metodo = v.getMetodoPago().getNombre();
            if ("Efectivo".equals(metodoFiltro) && !"Efectivo".equalsIgnoreCase(metodo)) {
                continue;
            }
            if ("Yape".equals(metodoFiltro) && !"Yape".equalsIgnoreCase(metodo)) {
                continue;
            }
            if (!boletaFiltro.isEmpty() && !String.valueOf(v.getBoleta().getNumero()).contains(boletaFiltro)) {
                continue;
            }

            ventasVisibles.add(v);
            modeloTabla.addRow(new Object[]{
                v.getBoleta().getNumero(),
                v.getFechaTexto(),
                v.getCarrito().getCantidadUnidades(),
                metodo,
                String.format("%.2f", v.getTotal()),
                String.format("%.2f", v.getVuelto())
            });
        }

        if (ventas.isEmpty()) {
            lblResumen.setText("Aun no hay ventas registradas en este turno.");
            areaBoleta.setText("Selecciona una venta para ver la boleta.");
        } else {
            lblResumen.setText("Ventas totales: " + historial.getCantidadVentas()
                    + "   |   Total vendido: S/ " + String.format("%.2f", historial.getTotalVendido()));
            if (!ventasVisibles.isEmpty()) {
                tabla.setRowSelectionInterval(0, 0);
            } else {
                areaBoleta.setText("No hay ventas con ese filtro.");
            }
        }
    }

    private void mostrarBoletaSeleccionada() {
        int fila = tabla.getSelectedRow();
        if (fila == -1 || fila >= ventasVisibles.size()) {
            areaBoleta.setText("");
            return;
        }
        areaBoleta.setText(ventasVisibles.get(fila).getBoleta().generar());
        areaBoleta.setCaretPosition(0);
    }
}
