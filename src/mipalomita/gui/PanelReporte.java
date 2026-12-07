package mipalomita.gui;

import mipalomita.bd.ReporteDAO;
import mipalomita.gestion.ReporteDiario;
import mipalomita.gestion.ReporteDiario.ProductoVendido;
import mipalomita.gestion.ReporteDiario.ResumenVenta;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

/**
 * Pestaña "Reportes": consulta diaria en PostgreSQL (ReporteDAO / ReporteDiario),
 * ordenamiento de ventas, producto mas vendido y exportacion a archivo .txt.
 *
 * REFERENCIAS:
 * - [Tema 06]: JPanel embebidos, BorderLayout, GridLayout, FlowLayout,
 *   JTextField, JButton, JComboBox, JLabel, JOptionPane, Color RGB.
 * - [Proyecto real]: ReporteDAO, ReporteDiario, compatibilidad con VentanaReporte.
 * - [Conocimiento propio]: EstilosUI, IconosUI y JTable estilizadas en tarjetas.
 */
public class PanelReporte extends JPanel {
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private ReporteDAO reporteDAO = new ReporteDAO();
    private ReporteDiario reporte;

    private JTextField txtFecha;
    private JButton btnHoy;
    private JButton btnConsultar;
    private JButton btnExportar;
    private JComboBox<String> cmbOrden;

    private JLabel lblTotalDia;
    private JLabel lblCantidadDia;
    private JLabel lblMasVendido;
    private JLabel lblResumen;

    private DefaultTableModel modeloVentas;
    private DefaultTableModel modeloProductos;

    public PanelReporte() {
        setLayout(new BorderLayout(14, 14));
        setBackground(EstilosUI.FONDO_PRINCIPAL);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        add(crearCabecera(), BorderLayout.NORTH);
        add(crearCentro(), BorderLayout.CENTER);
        add(crearProductosVendidos(), BorderLayout.SOUTH);

        btnHoy.addActionListener(e -> {
            txtFecha.setText(LocalDate.now().format(FORMATO_FECHA));
            cargar(true);
        });
        btnConsultar.addActionListener(e -> cargar(true));
        txtFecha.addActionListener(e -> cargar(true));
        cmbOrden.addActionListener(e -> llenarTablaVentas());
        btnExportar.addActionListener(e -> exportar());

        cargar(false);
    }

    private JPanel crearCabecera() {
        JPanel norte = new JPanel(new BorderLayout(10, 12));
        norte.setOpaque(false);

        JPanel filaTituloControles = new JPanel(new BorderLayout(10, 8));
        filaTituloControles.setOpaque(false);

        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 2));
        textos.setOpaque(false);
        JLabel titulo = new JLabel("Reporte Diario de Ventas");
        titulo.setIcon(IconosUI.crear(IconosUI.Tipo.REPORTES, 22, EstilosUI.VERDE_PRIMARIO));
        titulo.setIconTextGap(10);
        titulo.setFont(EstilosUI.FUENTE_TITULO);
        titulo.setForeground(EstilosUI.TEXTO_OSCURO);

        lblResumen = new JLabel("Consultando ventas del dia...");
        lblResumen.setFont(EstilosUI.FUENTE_NORMAL);
        lblResumen.setForeground(EstilosUI.TEXTO_SUAVE);
        textos.add(titulo);
        textos.add(lblResumen);

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        barra.setOpaque(false);
        JLabel lblFecha = new JLabel("Fecha (dd/mm/aaaa):");
        lblFecha.setFont(EstilosUI.FUENTE_NORMAL);
        lblFecha.setForeground(EstilosUI.TEXTO_OSCURO);

        txtFecha = EstilosUI.campoTexto(9);
        txtFecha.setText(LocalDate.now().format(FORMATO_FECHA));
        btnHoy = EstilosUI.botonSecundario("Hoy");
        btnConsultar = EstilosUI.botonSecundario("Consultar");
        btnExportar = EstilosUI.botonSolido("Exportar a archivo", EstilosUI.VERDE_PRIMARIO, Color.WHITE);

        barra.add(lblFecha);
        barra.add(txtFecha);
        barra.add(btnHoy);
        barra.add(btnConsultar);
        barra.add(btnExportar);

        filaTituloControles.add(textos, BorderLayout.WEST);
        filaTituloControles.add(barra, BorderLayout.EAST);

        // Tarjetas KPI superiores
        JPanel filaKpis = new JPanel(new GridLayout(1, 3, 14, 14));
        filaKpis.setOpaque(false);

        lblTotalDia = new JLabel("S/ 0.00");
        lblCantidadDia = new JLabel("0 ventas");
        lblMasVendido = new JLabel("Sin datos");

        filaKpis.add(crearTarjetaKpi("Total vendido en la fecha", lblTotalDia, EstilosUI.VERDE_PRIMARIO));
        filaKpis.add(crearTarjetaKpi("Cantidad de ventas", lblCantidadDia, EstilosUI.TEXTO_OSCURO));
        filaKpis.add(crearTarjetaKpi("Producto mas vendido", lblMasVendido, EstilosUI.MORADO_YAPE));

        norte.add(filaTituloControles, BorderLayout.NORTH);
        norte.add(filaKpis, BorderLayout.SOUTH);
        return norte;
    }

    private JPanel crearTarjetaKpi(String titulo, JLabel valor, Color colorValor) {
        JPanel card = EstilosUI.crearTarjeta(12);
        card.setLayout(new GridLayout(2, 1, 0, 4));
        JLabel lblT = new JLabel(titulo);
        lblT.setFont(EstilosUI.FUENTE_NORMAL);
        lblT.setForeground(EstilosUI.TEXTO_SUAVE);
        valor.setFont(EstilosUI.FUENTE_SUBTITULO);
        valor.setForeground(colorValor);
        card.add(lblT);
        card.add(valor);
        return card;
    }

    private JPanel crearCentro() {
        JPanel centro = EstilosUI.crearTarjeta(12);
        centro.setLayout(new BorderLayout(0, 10));

        JPanel barraTabla = new JPanel(new BorderLayout());
        barraTabla.setOpaque(false);

        JLabel lblTitulo = new JLabel("Ventas del dia");
        lblTitulo.setFont(EstilosUI.FUENTE_SUBTITULO);
        lblTitulo.setForeground(EstilosUI.TEXTO_OSCURO);

        JPanel ordenar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        ordenar.setOpaque(false);
        JLabel lblOrden = new JLabel("Ordenar ventas por:");
        lblOrden.setFont(EstilosUI.FUENTE_NORMAL);
        lblOrden.setForeground(EstilosUI.TEXTO_OSCURO);

        cmbOrden = new JComboBox<>(new String[]{
            "Hora (mas antigua primero)", "Total (mayor a menor)", "N° de boleta"});
        cmbOrden.setFont(EstilosUI.FUENTE_NORMAL);

        ordenar.add(lblOrden);
        ordenar.add(cmbOrden);

        barraTabla.add(lblTitulo, BorderLayout.WEST);
        barraTabla.add(ordenar, BorderLayout.EAST);

        modeloVentas = crearModelo(new String[]{"Boleta N°", "Hora", "Pago", "Unidades", "Total (S/)", "Vuelto (S/)"});
        JTable tablaVentas = new JTable(modeloVentas);
        EstilosUI.estilizarTabla(tablaVentas);

        centro.add(barraTabla, BorderLayout.NORTH);
        centro.add(new JScrollPane(tablaVentas), BorderLayout.CENTER);
        return centro;
    }

    private JPanel crearProductosVendidos() {
        JPanel panel = EstilosUI.crearTarjeta(12);
        panel.setLayout(new BorderLayout(0, 8));
        panel.setPreferredSize(new Dimension(0, 175));

        JLabel lblTitulo = new JLabel("Productos vendidos (de mas a menos)");
        lblTitulo.setFont(EstilosUI.FUENTE_SUBTITULO);
        lblTitulo.setForeground(EstilosUI.TEXTO_OSCURO);

        modeloProductos = crearModelo(new String[]{"Codigo", "Producto", "Unidades", "Monto (S/)"});
        JTable tablaProductos = new JTable(modeloProductos);
        EstilosUI.estilizarTabla(tablaProductos);

        panel.add(lblTitulo, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaProductos), BorderLayout.CENTER);
        return panel;
    }

    public void actualizar() {
        cargar(false);
    }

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
            lblTotalDia.setText("S/ 0.00");
            lblCantidadDia.setText("0 ventas");
            lblMasVendido.setText("Sin ventas registradas");
            return;
        }

        lblTotalDia.setText("S/ " + String.format("%.2f", reporte.getTotalVendido()));
        lblCantidadDia.setText(reporte.getCantidadVentas() + " venta(s)  |  " + reporte.getUnidadesVendidas() + " und.");
        lblResumen.setText("Efectivo: S/ " + String.format("%.2f", reporte.getTotalPorMetodo("Efectivo"))
                + "   |   Yape: S/ " + String.format("%.2f", reporte.getTotalPorMetodo("Yape")));

        ProductoVendido top = reporte.getProductoMasVendido();
        if (top != null) {
            lblMasVendido.setText(top.getNombre() + " (" + top.getUnidades() + " und.)");
        } else {
            lblMasVendido.setText("Sin datos");
        }
    }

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

    private DefaultTableModel crearModelo(String[] columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }
}
