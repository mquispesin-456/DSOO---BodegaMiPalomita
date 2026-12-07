package mipalomita.gui;

import mipalomita.bd.ReporteDAO;
import mipalomita.gestion.ReporteDiario;
import mipalomita.gestion.ReporteDiario.ProductoVendido;
import mipalomita.gestion.ReporteDiario.ResumenVenta;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

public class PanelReporte extends JPanel {
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private ReporteDAO reporteDAO = new ReporteDAO();
    private ReporteDiario reporte;   // el último reporte consultado (null si aún no hay)

    private JTextField txtFecha;
    private JButton btnHoy;
    private JButton btnConsultar;
    private JButton btnExportar;
    private JComboBox<String> cmbOrden;
    private JLabel lblResumen;
    private JLabel lblMasVendido;
    private DefaultTableModel modeloVentas;
    private DefaultTableModel modeloProductos;

    public PanelReporte() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- Parte de arriba: fecha, botones y resumen ---
        txtFecha = new JTextField(LocalDate.now().format(FORMATO_FECHA), 9);
        btnHoy = new JButton("Hoy");
        btnConsultar = new JButton("Consultar");
        btnExportar = new JButton("Exportar a archivo");

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barra.add(new JLabel("Fecha (dd/mm/aaaa):"));
        barra.add(txtFecha);
        barra.add(btnHoy);
        barra.add(btnConsultar);
        barra.add(btnExportar);

        lblResumen = new JLabel(" ");
        lblResumen.setFont(lblResumen.getFont().deriveFont(Font.BOLD, 14f));
        lblMasVendido = new JLabel(" ");

        JPanel norte = new JPanel(new GridLayout(3, 1));
        norte.add(barra);
        norte.add(lblResumen);
        norte.add(lblMasVendido);

        // --- Centro: tabla de ventas del día, con selector de orden ---
        cmbOrden = new JComboBox<>(new String[]{
            "Hora (más antigua primero)", "Total (mayor a menor)", "N° de boleta"});

        modeloVentas = crearModelo(new String[]{"Boleta N°", "Hora", "Pago", "Unidades", "Total (S/)", "Vuelto (S/)"});
        JTable tablaVentas = new JTable(modeloVentas);
        tablaVentas.setRowHeight(24);

        JPanel ordenar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ordenar.add(new JLabel("Ordenar ventas por:"));
        ordenar.add(cmbOrden);

        JPanel centro = new JPanel(new BorderLayout());
        centro.add(ordenar, BorderLayout.NORTH);
        centro.add(new JScrollPane(tablaVentas), BorderLayout.CENTER);
        centro.setBorder(BorderFactory.createTitledBorder("Ventas del día"));

        // --- Abajo: productos vendidos (el primero es el más vendido) ---
        modeloProductos = crearModelo(new String[]{"Código", "Producto", "Unidades", "Monto (S/)"});
        JTable tablaProductos = new JTable(modeloProductos);
        tablaProductos.setRowHeight(24);
        JScrollPane panelProductos = new JScrollPane(tablaProductos);
        panelProductos.setBorder(BorderFactory.createTitledBorder("Productos vendidos (de más a menos)"));
        panelProductos.setPreferredSize(new Dimension(0, 150));

        add(norte, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
        add(panelProductos, BorderLayout.SOUTH);

        // --- Eventos ---
        btnHoy.addActionListener(e -> {
            txtFecha.setText(LocalDate.now().format(FORMATO_FECHA));
            cargar(true);
        });
        btnConsultar.addActionListener(e -> cargar(true));
        txtFecha.addActionListener(e -> cargar(true));          // también con Enter
        cmbOrden.addActionListener(e -> llenarTablaVentas());
        btnExportar.addActionListener(e -> exportar());

        cargar(false);
    }

    // Público: la ventana principal lo llama cuando cambia algo (por ejemplo, después de una venta)
    public void actualizar() {
        cargar(false);
    }

    // Lee la fecha escrita, consulta la base de datos y muestra el reporte.
    // avisar = true cuando el usuario apretó un botón (se muestran los mensajes de error)
    private void cargar(boolean avisar) {
        LocalDate fecha;
        try {
            fecha = LocalDate.parse(txtFecha.getText().trim(), FORMATO_FECHA);
        } catch (DateTimeParseException e) {
            if (avisar) {
                JOptionPane.showMessageDialog(this, "La fecha debe tener el formato dd/mm/aaaa, por ejemplo 06/12/2026");
            }
            return;
        }

        try {
            reporte = reporteDAO.generar(fecha);
            mostrar();
        } catch (SQLException e) {
            if (avisar) {
                JOptionPane.showMessageDialog(this, "No se pudo consultar la base de datos:\n" + e.getMessage());
            } else {
                lblResumen.setText("No se pudo consultar la base de datos.");
            }
        }
    }

    private void mostrar() {
        llenarTablaVentas();

        modeloProductos.setRowCount(0);
        for (ProductoVendido p : reporte.getProductosVendidos()) {
            modeloProductos.addRow(new Object[]{
                p.getCodigo(), p.getNombre(), p.getUnidades(), String.format("%.2f", p.getMonto())});
        }

        if (reporte.getCantidadVentas() == 0) {
            lblResumen.setText("No hay ventas el " + reporte.getFechaTexto() + ".");
            lblMasVendido.setText(" ");
            return;
        }

        lblResumen.setText("Ventas: " + reporte.getCantidadVentas()
            + "   |   Total vendido: S/ " + String.format("%.2f", reporte.getTotalVendido())
            + "   |   Efectivo: S/ " + String.format("%.2f", reporte.getTotalPorMetodo("Efectivo"))
            + "   |   Yape: S/ " + String.format("%.2f", reporte.getTotalPorMetodo("Yape")));

        ProductoVendido top = reporte.getProductoMasVendido();
        lblMasVendido.setText("Producto más vendido: " + top.getNombre()
            + " (" + top.getUnidades() + " unidades)");
    }

    // Llena la tabla de ventas según el orden elegido en el combo
    private void llenarTablaVentas() {
        modeloVentas.setRowCount(0);
        if (reporte == null) {
            return;
        }

        ArrayList<ResumenVenta> lista;
        switch (cmbOrden.getSelectedIndex()) {
            case 1:  lista = reporte.ordenarPorTotal();  break;
            case 2:  lista = reporte.ordenarPorNumero(); break;
            default: lista = reporte.ordenarPorHora();
        }

        for (ResumenVenta v : lista) {
            modeloVentas.addRow(new Object[]{
                v.getNumero(),
                v.getHoraTexto(),
                v.getMetodoPago(),
                v.getUnidades(),
                String.format("%.2f", v.getTotal()),
                String.format("%.2f", v.getVuelto())
            });
        }
    }

    private void exportar() {
        if (reporte == null || reporte.getCantidadVentas() == 0) {
            JOptionPane.showMessageDialog(this, "No hay ventas para exportar en esa fecha.");
            return;
        }
        String ruta = reporte.exportar();
        if (ruta == null) {
            JOptionPane.showMessageDialog(this, "No se pudo escribir el archivo del reporte.");
        } else {
            JOptionPane.showMessageDialog(this, "Reporte guardado en:\n" + ruta);
        }
    }

    // Tabla de solo lectura
    private DefaultTableModel crearModelo(String[] columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }
}
