package mipalomita.gui;

import mipalomita.alertas.Alertable;
import mipalomita.gestion.HistorialVentas;
import mipalomita.gestion.Inventario;
import mipalomita.modelo.Producto;
import mipalomita.modelo.Venta;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.function.Consumer;

/**
 * Pestaña "Inicio": resumen general de la bodega y accesos directos.
 *
 * REFERENCIAS:
 * - [Tema 06]: JPanel embebidos, BorderLayout, GridLayout(1, 4), FlowLayout,
 *   JLabel con SwingConstants, JButton y clase interior ActionListener.
 * - [Conocimiento propio]: JTable de ultimas ventas y Consumer<String> para
 *   pedir a VentanaPrincipal que cambie de seccion.
 */
public class PanelInicio extends JPanel {
    private Inventario inventario;
    private HistorialVentas historial;
    private Consumer<String> alNavegar;

    private JLabel lblVentasHoy;
    private JLabel lblBoletas;
    private JLabel lblProductos;
    private JLabel lblAlertas;
    private JLabel lblDetallePagos;
    private DefaultTableModel modeloRecientes;

    public PanelInicio(Inventario inventario, HistorialVentas historial, Consumer<String> alNavegar) {
        this.inventario = inventario;
        this.historial = historial;
        this.alNavegar = alNavegar;

        // [Tema 06] BorderLayout + panel embebido + fondo RGB
        setLayout(new BorderLayout(16, 16));
        setBackground(EstilosUI.FONDO_PRINCIPAL);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        add(crearCabecera(), BorderLayout.NORTH);
        add(crearCentro(), BorderLayout.CENTER);

        actualizar();
    }

    private JPanel crearCabecera() {
        JPanel cabecera = new JPanel(new BorderLayout(10, 10));
        cabecera.setOpaque(false);

        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 2));
        textos.setOpaque(false);
        JLabel titulo = new JLabel("Resumen de Bodega MiPalomita");
        titulo.setFont(EstilosUI.FUENTE_TITULO);
        titulo.setForeground(EstilosUI.TEXTO_OSCURO);
        JLabel subtitulo = new JLabel("Estado rapido del inventario, ventas del turno y alertas activas");
        subtitulo.setFont(EstilosUI.FUENTE_NORMAL);
        subtitulo.setForeground(EstilosUI.TEXTO_SUAVE);
        textos.add(titulo);
        textos.add(subtitulo);

        // [Tema 06] FlowLayout + JButton + Listener interno
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        JButton btnIrVenta = EstilosUI.botonSolido("Ir a Punto de Venta", EstilosUI.VERDE_PRIMARIO, Color.WHITE);
        JButton btnIrProductos = EstilosUI.botonSecundario("Gestionar Productos");
        JButton btnIrAlertas = EstilosUI.botonSecundario("Revisar Alertas");

        ListenerNavegacion listener = new ListenerNavegacion(btnIrVenta, btnIrProductos, btnIrAlertas);
        btnIrVenta.addActionListener(listener);
        btnIrProductos.addActionListener(listener);
        btnIrAlertas.addActionListener(listener);

        acciones.add(btnIrProductos);
        acciones.add(btnIrAlertas);
        acciones.add(btnIrVenta);

        cabecera.add(textos, BorderLayout.WEST);
        cabecera.add(acciones, BorderLayout.EAST);
        return cabecera;
    }

    private JPanel crearCentro() {
        JPanel centro = new JPanel(new BorderLayout(16, 16));
        centro.setOpaque(false);

        // [Tema 06] GridLayout de 1 fila x 4 columnas para tarjetas KPI
        JPanel filaKpis = new JPanel(new GridLayout(1, 4, 14, 14));
        filaKpis.setOpaque(false);

        lblVentasHoy = new JLabel("S/ 0.00");
        lblBoletas = new JLabel("0");
        lblProductos = new JLabel("0");
        lblAlertas = new JLabel("0");

        filaKpis.add(crearTarjetaKpi("Vendido en el turno", lblVentasHoy, EstilosUI.VERDE_PRIMARIO));
        filaKpis.add(crearTarjetaKpi("Boletas emitidas", lblBoletas, EstilosUI.TEXTO_OSCURO));
        filaKpis.add(crearTarjetaKpi("Productos en catalogo", lblProductos, EstilosUI.TEXTO_OSCURO));
        filaKpis.add(crearTarjetaKpi("Alertas activas", lblAlertas, EstilosUI.ROJO_ALERTA));

        JPanel zonaMedia = new JPanel(new BorderLayout(12, 12));
        zonaMedia.setBackground(EstilosUI.FONDO_TARJETA);
        zonaMedia.setBorder(EstilosUI.bordeTarjeta(14));

        JPanel barraTabla = new JPanel(new BorderLayout());
        barraTabla.setOpaque(false);
        JLabel lblTituloTabla = new JLabel("Ultimas boletas emitidas");
        lblTituloTabla.setFont(EstilosUI.FUENTE_SUBTITULO);
        lblTituloTabla.setForeground(EstilosUI.TEXTO_OSCURO);
        lblDetallePagos = new JLabel("Efectivo: S/ 0.00   |   Yape: S/ 0.00", SwingConstants.RIGHT);
        lblDetallePagos.setFont(EstilosUI.FUENTE_NORMAL);
        lblDetallePagos.setForeground(EstilosUI.TEXTO_SUAVE);
        barraTabla.add(lblTituloTabla, BorderLayout.WEST);
        barraTabla.add(lblDetallePagos, BorderLayout.EAST);

        modeloRecientes = new DefaultTableModel(
                new String[]{"Boleta N°", "Fecha", "Metodo de pago", "Unidades", "Total (S/)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tablaRecientes = new JTable(modeloRecientes);
        EstilosUI.estilizarTabla(tablaRecientes);

        zonaMedia.add(barraTabla, BorderLayout.NORTH);
        zonaMedia.add(new JScrollPane(tablaRecientes), BorderLayout.CENTER);

        centro.add(filaKpis, BorderLayout.NORTH);
        centro.add(zonaMedia, BorderLayout.CENTER);
        return centro;
    }

    private JPanel crearTarjetaKpi(String titulo, JLabel valor, Color colorValor) {
        JPanel card = EstilosUI.crearTarjeta(14);
        card.setLayout(new GridLayout(2, 1, 0, 6));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(EstilosUI.FUENTE_NORMAL);
        lblTitulo.setForeground(EstilosUI.TEXTO_SUAVE);

        valor.setFont(EstilosUI.FUENTE_TITULO);
        valor.setForeground(colorValor);

        card.add(lblTitulo);
        card.add(valor);
        return card;
    }

    public void actualizar() {
        lblVentasHoy.setText("S/ " + String.format("%.2f", historial.getTotalVendido()));
        lblBoletas.setText(String.valueOf(historial.getCantidadVentas()));

        Producto[] productos = inventario.ordenarPorNombre();
        lblProductos.setText(String.valueOf(productos.length));

        ArrayList<Alertable> alertas = inventario.obtenerAlertas();
        lblAlertas.setText(String.valueOf(alertas.size()));
        lblAlertas.setForeground(alertas.isEmpty() ? EstilosUI.VERDE_PRIMARIO : EstilosUI.ROJO_ALERTA);

        double totalEfectivo = 0.0;
        double totalYape = 0.0;
        ArrayList<Venta> ventas = historial.getVentas();
        for (Venta v : ventas) {
            if ("Yape".equalsIgnoreCase(v.getMetodoPago().getNombre())) {
                totalYape += v.getTotal();
            } else {
                totalEfectivo += v.getTotal();
            }
        }
        lblDetallePagos.setText(
                "Efectivo: S/ " + String.format("%.2f", totalEfectivo)
                        + "   |   Yape: S/ " + String.format("%.2f", totalYape)
        );

        modeloRecientes.setRowCount(0);
        int limite = Math.max(0, ventas.size() - 6);
        for (int i = ventas.size() - 1; i >= limite; i--) {
            Venta v = ventas.get(i);
            modeloRecientes.addRow(new Object[]{
                v.getBoleta().getNumero(),
                v.getFechaTexto(),
                v.getMetodoPago().getNombre(),
                v.getCarrito().getCantidadUnidades(),
                String.format("%.2f", v.getTotal())
            });
        }
    }

    // [Tema 06] Clase interior privada implementando ActionListener con getSource()
    private class ListenerNavegacion implements ActionListener {
        private final JButton btnVenta;
        private final JButton btnProductos;
        private final JButton btnAlertas;

        ListenerNavegacion(JButton btnVenta, JButton btnProductos, JButton btnAlertas) {
            this.btnVenta = btnVenta;
            this.btnProductos = btnProductos;
            this.btnAlertas = btnAlertas;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (alNavegar == null) {
                return;
            }
            if (e.getSource() == btnVenta) {
                alNavegar.accept("VENTA");
            } else if (e.getSource() == btnProductos) {
                alNavegar.accept("PRODUCTOS");
            } else if (e.getSource() == btnAlertas) {
                alNavegar.accept("ALERTAS");
            }
        }
    }
}
