package mipalomita.gui;

import mipalomita.alertas.Alertable;
import mipalomita.gestion.Inventario;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class PanelAlertas extends JPanel {
    private Inventario inventario;
    private DefaultTableModel modeloTabla;
    private JTable tabla;

    public PanelAlertas(Inventario inventario) {
        this.inventario = inventario;
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(0, 140));

        modeloTabla = new DefaultTableModel(new String[]{"Tipo", "Alerta"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tabla = new JTable(modeloTabla);
        tabla.setRowHeight(22);
        tabla.setDefaultRenderer(Object.class, new RenderAlerta());
        tabla.getColumnModel().getColumn(0).setMaxWidth(110);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        actualizar();
    }

    // Vuelve a leer el inventario. Devuelve la cantidad de alertas activas
    public int actualizar() {
        modeloTabla.setRowCount(0);
        ArrayList<Alertable> alertas = inventario.obtenerAlertas();
        for (Alertable a : alertas) {
            modeloTabla.addRow(new Object[]{a.getTipo(), a.generarAlerta()});
        }
        String titulo = alertas.isEmpty() ? "Alertas: todo en orden"
                                          : "Alertas (" + alertas.size() + ")";
        setBorder(BorderFactory.createTitledBorder(titulo));
        return alertas.size();
    }

    // Pinta cada fila según el tipo de alerta
    private static class RenderAlerta extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor,
                boolean seleccionada, boolean foco, int fila, int columna) {
            Component c = super.getTableCellRendererComponent(t, valor, seleccionada, foco, fila, columna);
            if (!seleccionada) {
                c.setBackground(colorDe((String) t.getValueAt(fila, 0)));
                c.setForeground(Color.BLACK);
            }
            return c;
        }

        private Color colorDe(String tipo) {
            if (tipo.equals("Vencido"))    return new Color(244, 177, 177);  // rojo suave
            if (tipo.equals("Por vencer")) return new Color(255, 214, 153);  // naranja suave
            return new Color(255, 245, 157);                                 // amarillo suave (stock bajo)
        }
    }
}
