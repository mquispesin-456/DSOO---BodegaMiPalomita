package mipalomita.gui;

import mipalomita.gestion.HistorialVentas;
import mipalomita.modelo.Venta;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class PanelHistorial extends JPanel {
    private HistorialVentas historial;
    private DefaultTableModel modeloTabla;
    private JTable tabla;
    private JTextArea areaBoleta;
    private JLabel lblResumen;

    public PanelHistorial(HistorialVentas historial) {
        this.historial = historial;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        lblResumen = new JLabel();
        lblResumen.setFont(lblResumen.getFont().deriveFont(Font.BOLD, 14f));

        String[] columnas = {"Boleta N°", "Fecha", "Unidades", "Pago", "Total (S/)", "Vuelto (S/)"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tabla = new JTable(modeloTabla);
        tabla.setRowHeight(24);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarBoletaSeleccionada();
            }
        });

        areaBoleta = new JTextArea(15, 30);
        areaBoleta.setEditable(false);
        areaBoleta.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane panelBoleta = new JScrollPane(areaBoleta);
        panelBoleta.setBorder(BorderFactory.createTitledBorder("Boleta"));

        add(lblResumen, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(panelBoleta, BorderLayout.EAST);

        actualizar();
    }

    // Público: la ventana principal lo llama después de cada venta
    public void actualizar() {
        modeloTabla.setRowCount(0);
        ArrayList<Venta> ventas = historial.getVentas();
        for (int i = ventas.size() - 1; i >= 0; i--) {      // la más reciente primero
            Venta v = ventas.get(i);
            modeloTabla.addRow(new Object[]{
                v.getBoleta().getNumero(),
                v.getFechaTexto(),
                v.getCarrito().getCantidadUnidades(),
                v.getMetodoPago().getNombre(),
                String.format("%.2f", v.getTotal()),
                String.format("%.2f", v.getVuelto())
            });
        }

        if (ventas.isEmpty()) {
            lblResumen.setText("Aún no hay ventas registradas.");
        } else {
            lblResumen.setText("Ventas: " + historial.getCantidadVentas()
                    + "   |   Total vendido: S/ " + String.format("%.2f", historial.getTotalVendido()));
            tabla.setRowSelectionInterval(0, 0);             // muestra la boleta más reciente
        }
    }

    private void mostrarBoletaSeleccionada() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            areaBoleta.setText("");
            return;
        }
        int indice = historial.getVentas().size() - 1 - fila;   // la tabla va al revés de la lista
        areaBoleta.setText(historial.getVentas().get(indice).getBoleta().generar());
        areaBoleta.setCaretPosition(0);
    }
}
