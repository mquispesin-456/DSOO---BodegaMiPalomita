package mipalomita.gui;

import mipalomita.bd.ProductoDAO;
import mipalomita.bd.VentaDAO;
import mipalomita.gestion.GuardadorBoleta;
import mipalomita.gestion.HistorialVentas;
import mipalomita.gestion.Inventario;
import mipalomita.modelo.Boleta;
import mipalomita.modelo.Carrito;
import mipalomita.modelo.ItemVenta;
import mipalomita.modelo.Producto;
import mipalomita.modelo.ProductoPerecible;
import mipalomita.modelo.Venta;
import mipalomita.pago.MetodoPago;
import mipalomita.pago.PagoEfectivo;
import mipalomita.pago.PagoYape;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

/**
 * Pestaña "Punto de Venta": catalogo de tarjetas por producto y carrito interactivo,
 * integrado con PostgreSQL (VentaDAO, ProductoDAO) y boletas .txt (GuardadorBoleta).
 *
 * REFERENCIAS:
 * - [Tema 06]: BorderLayout, GridLayout, FlowLayout, JPanel embebidos,
 *   JRadioButton + ButtonGroup, JTextField, JButton, JLabel, JTextArea,
 *   JOptionPane, Color RGB, ActionListener con getSource(), y validate().
 * - [Proyecto real]: VentaDAO, ProductoDAO, GuardadorBoleta, Boleta.setContador.
 * - [Conocimiento propio]: IconosUI, placeholder con FocusAdapter, DocumentListener.
 */
public class PanelVenta extends JPanel implements ActionListener {
    private static final String PLACEHOLDER_BUSCAR = "Buscar por nombre o codigo...";
    private static final String FILTRO_TODOS = "TODOS";
    private static final String FILTRO_NO_PERECIBLES = "NO_PERECIBLES";
    private static final String FILTRO_PERECIBLES = "PERECIBLES";
    private static final String FILTRO_STOCK_BAJO = "STOCK_BAJO";

    private Inventario inventario;
    private HistorialVentas historial;
    private Carrito carrito;
    private Runnable alCobrar;
    private VentaDAO ventaDAO = new VentaDAO();
    private ProductoDAO productoDAO = new ProductoDAO();

    private String filtroActivo = FILTRO_TODOS;

    private JTextField txtBuscar;
    private JButton btnLimpiarBusqueda;
    private JButton btnFiltroTodos;
    private JButton btnFiltroNoPerecibles;
    private JButton btnFiltroPerecibles;
    private JButton btnFiltroStockBajo;
    private JPanel panelTarjetas;

    private JPanel panelListaCarrito;
    private JButton btnVaciar;
    private JLabel lblTotal;
    private JRadioButton rbEfectivo;
    private JRadioButton rbYape;
    private ButtonGroup grupoPago;

    private JPanel contenedorDetallePago;
    private JPanel panelEfectivo;
    private JPanel panelYape;
    private JButton btnExacto;
    private JButton btnBillete10;
    private JButton btnBillete20;
    private JButton btnBillete50;
    private JTextField txtMonto;
    private JLabel lblVuelto;
    private JLabel lblResumenYape;
    private JButton btnCobrar;

    public PanelVenta(Inventario inventario) {
        this(inventario, new HistorialVentas());
    }

    public PanelVenta(Inventario inventario, HistorialVentas historial) {
        this.inventario = inventario;
        this.historial = historial;
        this.carrito = new Carrito();

        setLayout(new BorderLayout(16, 0));
        setBackground(EstilosUI.FONDO_PRINCIPAL);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        add(crearZonaCatalogo(), BorderLayout.CENTER);
        add(crearZonaCarrito(), BorderLayout.EAST);

        actualizarCatalogo();
        actualizarCarrito();
    }

    private JPanel crearZonaCatalogo() {
        JPanel zona = new JPanel(new BorderLayout(0, 12));
        zona.setOpaque(false);

        JPanel barraSuperior = new JPanel(new BorderLayout(0, 10));
        barraSuperior.setOpaque(false);

        JPanel filaBusqueda = new JPanel(new BorderLayout(8, 0));
        filaBusqueda.setOpaque(false);

        JPanel cajaLupa = new JPanel(new BorderLayout(8, 0));
        cajaLupa.setBackground(Color.WHITE);
        cajaLupa.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(EstilosUI.BORDE_SUAVE, 1),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));

        JLabel iconoLupa = new JLabel(IconosUI.crear(IconosUI.Tipo.LUPA, 16, EstilosUI.TEXTO_SUAVE));

        txtBuscar = new JTextField(18);
        txtBuscar.setFont(EstilosUI.FUENTE_NORMAL);
        txtBuscar.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));
        txtBuscar.setBackground(Color.WHITE);
        EstilosUI.aplicarPlaceholder(txtBuscar, PLACEHOLDER_BUSCAR);
        txtBuscar.addActionListener(this);
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { actualizarCatalogo(); }
            @Override
            public void removeUpdate(DocumentEvent e) { actualizarCatalogo(); }
            @Override
            public void changedUpdate(DocumentEvent e) { actualizarCatalogo(); }
        });

        cajaLupa.add(iconoLupa, BorderLayout.WEST);
        cajaLupa.add(txtBuscar, BorderLayout.CENTER);

        btnLimpiarBusqueda = EstilosUI.botonSecundario("Limpiar");
        btnLimpiarBusqueda.addActionListener(this);

        filaBusqueda.add(cajaLupa, BorderLayout.CENTER);
        filaBusqueda.add(btnLimpiarBusqueda, BorderLayout.EAST);

        JPanel filaFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filaFiltros.setOpaque(false);

        btnFiltroTodos = EstilosUI.botonSecundario("Todos");
        btnFiltroNoPerecibles = EstilosUI.botonSecundario("No perecibles");
        btnFiltroPerecibles = EstilosUI.botonSecundario("Perecibles");
        btnFiltroStockBajo = EstilosUI.botonSecundario("Stock bajo");

        btnFiltroTodos.addActionListener(this);
        btnFiltroNoPerecibles.addActionListener(this);
        btnFiltroPerecibles.addActionListener(this);
        btnFiltroStockBajo.addActionListener(this);

        filaFiltros.add(btnFiltroTodos);
        filaFiltros.add(btnFiltroNoPerecibles);
        filaFiltros.add(btnFiltroPerecibles);
        filaFiltros.add(btnFiltroStockBajo);

        barraSuperior.add(filaBusqueda, BorderLayout.NORTH);
        barraSuperior.add(filaFiltros, BorderLayout.SOUTH);

        panelTarjetas = new JPanel(new GridLayout(0, 3, 10, 10));
        panelTarjetas.setOpaque(false);

        JPanel envoltorioTarjetas = new JPanel(new BorderLayout());
        envoltorioTarjetas.setOpaque(false);
        envoltorioTarjetas.add(panelTarjetas, BorderLayout.NORTH);

        JScrollPane scrollCatalogo = new JScrollPane(envoltorioTarjetas);
        scrollCatalogo.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollCatalogo.setBorder(BorderFactory.createEmptyBorder());
        scrollCatalogo.getViewport().setBackground(EstilosUI.FONDO_PRINCIPAL);
        scrollCatalogo.getVerticalScrollBar().setUnitIncrement(14);

        zona.add(barraSuperior, BorderLayout.NORTH);
        zona.add(scrollCatalogo, BorderLayout.CENTER);

        actualizarEstiloFiltros();
        return zona;
    }

    private JPanel crearZonaCarrito() {
        JPanel panelCarrito = EstilosUI.crearTarjeta(16);
        panelCarrito.setLayout(new BorderLayout(0, 12));
        panelCarrito.setPreferredSize(new Dimension(315, 0));

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);
        JLabel titulo = new JLabel("Carrito de Venta");
        titulo.setIcon(IconosUI.crear(IconosUI.Tipo.VENTA, 18, EstilosUI.VERDE_PRIMARIO));
        titulo.setIconTextGap(8);
        titulo.setFont(EstilosUI.FUENTE_SUBTITULO);
        titulo.setForeground(EstilosUI.TEXTO_OSCURO);

        btnVaciar = EstilosUI.botonSecundario("Vaciar");
        btnVaciar.setFont(EstilosUI.FUENTE_PEQUENA);
        btnVaciar.addActionListener(this);

        cabecera.add(titulo, BorderLayout.WEST);
        cabecera.add(btnVaciar, BorderLayout.EAST);

        panelListaCarrito = new JPanel(new GridLayout(0, 1, 0, 8));
        panelListaCarrito.setBackground(Color.WHITE);

        JPanel envoltorioCarrito = new JPanel(new BorderLayout());
        envoltorioCarrito.setBackground(Color.WHITE);
        envoltorioCarrito.add(panelListaCarrito, BorderLayout.NORTH);

        JScrollPane scrollCarrito = new JScrollPane(envoltorioCarrito);
        scrollCarrito.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollCarrito.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, EstilosUI.BORDE_SUAVE));
        scrollCarrito.getViewport().setBackground(Color.WHITE);
        scrollCarrito.getVerticalScrollBar().setUnitIncrement(12);

        JPanel pie = new JPanel(new BorderLayout(0, 10));
        pie.setOpaque(false);

        JPanel filaTotal = new JPanel(new BorderLayout());
        filaTotal.setOpaque(false);
        JLabel lblTextoTotal = new JLabel("Total:");
        lblTextoTotal.setFont(EstilosUI.FUENTE_SUBTITULO);
        lblTextoTotal.setForeground(EstilosUI.TEXTO_OSCURO);
        lblTotal = new JLabel("S/ 0.00", SwingConstants.RIGHT);
        lblTotal.setFont(EstilosUI.FUENTE_TITULO);
        lblTotal.setForeground(EstilosUI.TEXTO_OSCURO);
        filaTotal.add(lblTextoTotal, BorderLayout.WEST);
        filaTotal.add(lblTotal, BorderLayout.EAST);

        JPanel filaMetodos = new JPanel(new GridLayout(1, 2, 8, 0));
        filaMetodos.setOpaque(false);
        rbEfectivo = new JRadioButton("Efectivo", true);
        rbYape = new JRadioButton("Yape", false);
        rbEfectivo.setFont(EstilosUI.FUENTE_NEGRITA);
        rbYape.setFont(EstilosUI.FUENTE_NEGRITA);
        rbEfectivo.setHorizontalAlignment(SwingConstants.CENTER);
        rbYape.setHorizontalAlignment(SwingConstants.CENTER);
        rbEfectivo.setOpaque(true);
        rbYape.setOpaque(true);
        rbEfectivo.setFocusPainted(false);
        rbYape.setFocusPainted(false);
        rbEfectivo.addActionListener(this);
        rbYape.addActionListener(this);

        grupoPago = new ButtonGroup();
        grupoPago.add(rbEfectivo);
        grupoPago.add(rbYape);
        filaMetodos.add(rbEfectivo);
        filaMetodos.add(rbYape);

        panelEfectivo = crearPanelEfectivo();
        panelYape = crearPanelYape();

        contenedorDetallePago = new JPanel(new BorderLayout());
        contenedorDetallePago.setOpaque(false);
        contenedorDetallePago.add(panelEfectivo, BorderLayout.NORTH);

        btnCobrar = EstilosUI.botonSolido("Cobrar y Emitir Boleta", EstilosUI.VERDE_PRIMARIO, Color.WHITE);
        btnCobrar.setFont(EstilosUI.FUENTE_SUBTITULO);
        btnCobrar.setBorder(BorderFactory.createEmptyBorder(11, 14, 11, 14));
        btnCobrar.addActionListener(this);

        JPanel bloquePagos = new JPanel(new BorderLayout(0, 8));
        bloquePagos.setOpaque(false);
        bloquePagos.add(filaMetodos, BorderLayout.NORTH);
        bloquePagos.add(contenedorDetallePago, BorderLayout.CENTER);

        pie.add(filaTotal, BorderLayout.NORTH);
        pie.add(bloquePagos, BorderLayout.CENTER);
        pie.add(btnCobrar, BorderLayout.SOUTH);

        panelCarrito.add(cabecera, BorderLayout.NORTH);
        panelCarrito.add(scrollCarrito, BorderLayout.CENTER);
        panelCarrito.add(pie, BorderLayout.SOUTH);

        actualizarEstiloMetodoPago();
        return panelCarrito;
    }

    private JPanel crearPanelEfectivo() {
        JPanel p = new JPanel(new GridLayout(3, 1, 0, 6));
        p.setOpaque(false);

        JPanel billetes = new JPanel(new GridLayout(1, 4, 6, 0));
        billetes.setOpaque(false);
        btnExacto = EstilosUI.botonSecundario("Exacto");
        btnBillete10 = EstilosUI.botonSecundario("S/ 10");
        btnBillete20 = EstilosUI.botonSecundario("S/ 20");
        btnBillete50 = EstilosUI.botonSecundario("S/ 50");

        btnExacto.setFont(EstilosUI.FUENTE_PEQUENA_BOLD);
        btnBillete10.setFont(EstilosUI.FUENTE_PEQUENA_BOLD);
        btnBillete20.setFont(EstilosUI.FUENTE_PEQUENA_BOLD);
        btnBillete50.setFont(EstilosUI.FUENTE_PEQUENA_BOLD);

        btnExacto.addActionListener(this);
        btnBillete10.addActionListener(this);
        btnBillete20.addActionListener(this);
        btnBillete50.addActionListener(this);

        billetes.add(btnExacto);
        billetes.add(btnBillete10);
        billetes.add(btnBillete20);
        billetes.add(btnBillete50);

        JPanel filaMonto = new JPanel(new BorderLayout(8, 0));
        filaMonto.setOpaque(false);
        JLabel lblRecibido = new JLabel("Recibido (S/):");
        lblRecibido.setFont(EstilosUI.FUENTE_NORMAL);
        lblRecibido.setForeground(EstilosUI.TEXTO_OSCURO);
        txtMonto = EstilosUI.campoTexto(8);
        txtMonto.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { actualizarVuelto(); }
            @Override
            public void removeUpdate(DocumentEvent e) { actualizarVuelto(); }
            @Override
            public void changedUpdate(DocumentEvent e) { actualizarVuelto(); }
        });
        filaMonto.add(lblRecibido, BorderLayout.WEST);
        filaMonto.add(txtMonto, BorderLayout.CENTER);

        lblVuelto = new JLabel("Vuelto: S/ 0.00", SwingConstants.CENTER);
        lblVuelto.setFont(EstilosUI.FUENTE_NEGRITA);
        lblVuelto.setForeground(EstilosUI.VERDE_PRIMARIO);

        p.add(billetes);
        p.add(filaMonto);
        p.add(lblVuelto);
        return p;
    }

    private JPanel crearPanelYape() {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 4));
        p.setBackground(EstilosUI.MORADO_YAPE_SUAVE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(EstilosUI.MORADO_YAPE, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel tituloYape = new JLabel("Pago exacto con Yape (sin vuelto)", SwingConstants.CENTER);
        tituloYape.setFont(EstilosUI.FUENTE_PEQUENA_BOLD);
        tituloYape.setForeground(EstilosUI.MORADO_YAPE);

        lblResumenYape = new JLabel("Monto a yappear: S/ 0.00", SwingConstants.CENTER);
        lblResumenYape.setFont(EstilosUI.FUENTE_NEGRITA);
        lblResumenYape.setForeground(EstilosUI.TEXTO_OSCURO);

        p.add(tituloYape);
        p.add(lblResumenYape);
        return p;
    }

    // ---------- Catalogo de tarjetas ----------

    public void actualizarCatalogo() {
        panelTarjetas.removeAll();
        String textoBusqueda = EstilosUI.textoReal(txtBuscar, PLACEHOLDER_BUSCAR).toLowerCase();

        Producto[] lista = inventario.ordenarPorNombre();
        ArrayList<Producto> filtrados = new ArrayList<>();
        for (Producto p : lista) {
            if (!cumpleFiltro(p, textoBusqueda)) {
                continue;
            }
            filtrados.add(p);
        }

        if (filtrados.isEmpty()) {
            JPanel vacio = EstilosUI.crearTarjeta(20);
            vacio.setLayout(new BorderLayout());
            JLabel lbl = new JLabel("No hay productos que coincidan con el filtro.", SwingConstants.CENTER);
            lbl.setFont(EstilosUI.FUENTE_NORMAL);
            lbl.setForeground(EstilosUI.TEXTO_SUAVE);
            vacio.add(lbl, BorderLayout.CENTER);
            panelTarjetas.add(vacio);
        } else {
            for (Producto p : filtrados) {
                panelTarjetas.add(crearTarjetaProducto(p));
            }
        }

        panelTarjetas.revalidate();
        panelTarjetas.repaint();
    }

    private boolean cumpleFiltro(Producto p, String textoBusqueda) {
        if (!textoBusqueda.isEmpty()) {
            boolean coincideNombre = p.getNombre().toLowerCase().contains(textoBusqueda);
            boolean coincideCodigo = p.getCodigoProducto().toLowerCase().contains(textoBusqueda);
            if (!coincideNombre && !coincideCodigo) {
                return false;
            }
        }

        if (FILTRO_NO_PERECIBLES.equals(filtroActivo)) {
            return !(p instanceof ProductoPerecible);
        }
        if (FILTRO_PERECIBLES.equals(filtroActivo)) {
            return p instanceof ProductoPerecible;
        }
        if (FILTRO_STOCK_BAJO.equals(filtroActivo)) {
            return p.estaPorAgotarse();
        }
        return true;
    }

    private JPanel crearTarjetaProducto(Producto p) {
        JPanel card = EstilosUI.crearTarjeta(11);
        card.setLayout(new BorderLayout(0, 10));

        JPanel arriba = new JPanel(new BorderLayout(6, 4));
        arriba.setOpaque(false);

        JPanel info = new JPanel(new GridLayout(2, 1, 0, 1));
        info.setOpaque(false);
        JLabel lblNombre = new JLabel(p.getNombre());
        lblNombre.setFont(EstilosUI.FUENTE_SUBTITULO);
        lblNombre.setForeground(EstilosUI.TEXTO_OSCURO);
        JLabel lblCodigo = new JLabel("(" + p.getCodigoProducto() + ")");
        lblCodigo.setFont(EstilosUI.FUENTE_PEQUENA);
        lblCodigo.setForeground(EstilosUI.TEXTO_SUAVE);
        info.add(lblNombre);
        info.add(lblCodigo);

        JPanel zonaBadgeDerecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        zonaBadgeDerecha.setOpaque(false);
        JLabel badgeStock = EstilosUI.pildora("Stock: " + p.getStock(), EstilosUI.AMBAR_STOCK, EstilosUI.AMBAR_TEXTO);
        zonaBadgeDerecha.add(badgeStock);

        arriba.add(info, BorderLayout.CENTER);
        arriba.add(zonaBadgeDerecha, BorderLayout.EAST);

        JLabel avisoEspecial = crearAvisoEspecial(p);
        if (avisoEspecial != null) {
            arriba.add(avisoEspecial, BorderLayout.SOUTH);
        }

        JPanel abajo = new JPanel(new BorderLayout(6, 0));
        abajo.setOpaque(false);

        JLabel lblPrecio = new JLabel("S/ " + String.format("%.2f", p.getPrecio()));
        lblPrecio.setFont(EstilosUI.FUENTE_PRECIO);
        lblPrecio.setForeground(EstilosUI.TEXTO_OSCURO);

        int enCarrito = cantidadEnCarrito(p.getCodigoProducto());
        int disponible = p.getStock() - enCarrito;
        boolean vencido = esVencido(p);

        JButton btnAdd;
        if (vencido) {
            btnAdd = EstilosUI.botonSolido("Vencido", EstilosUI.ROJO_SUAVE, EstilosUI.ROJO_ALERTA);
            btnAdd.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));
            btnAdd.setEnabled(false);
        } else if (disponible <= 0) {
            btnAdd = EstilosUI.botonSolido("Sin stock", EstilosUI.GRIS_BOTON, EstilosUI.TEXTO_SUAVE);
            btnAdd.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));
            btnAdd.setEnabled(false);
        } else {
            btnAdd = EstilosUI.botonSolido("+ Agregar", EstilosUI.VERDE_PRIMARIO, Color.WHITE);
            btnAdd.setBorder(BorderFactory.createEmptyBorder(7, 11, 7, 11));
            btnAdd.addActionListener(e -> agregarProducto(p, 1));
        }

        abajo.add(lblPrecio, BorderLayout.WEST);
        abajo.add(btnAdd, BorderLayout.EAST);

        card.add(arriba, BorderLayout.CENTER);
        card.add(abajo, BorderLayout.SOUTH);
        return card;
    }

    private JLabel crearAvisoEspecial(Producto p) {
        if (esVencido(p)) {
            JLabel lbl = EstilosUI.pildora("Producto vencido", EstilosUI.ROJO_ALERTA, Color.WHITE);
            lbl.setIcon(IconosUI.crear(IconosUI.Tipo.AVISO, 13, Color.WHITE));
            lbl.setIconTextGap(5);
            return lbl;
        }
        if (p instanceof ProductoPerecible && ((ProductoPerecible) p).estaPorVencer()) {
            JLabel lbl = EstilosUI.pildora("Por vencer pronto", EstilosUI.NARANJA_AVISO, Color.WHITE);
            lbl.setIcon(IconosUI.crear(IconosUI.Tipo.AVISO, 13, Color.WHITE));
            lbl.setIconTextGap(5);
            return lbl;
        }
        if (p.estaPorAgotarse()) {
            JLabel lbl = EstilosUI.pildora("Stock bajo (min. " + p.getStockMinimo() + ")",
                    EstilosUI.AMBAR_BAJO_FONDO, EstilosUI.AMBAR_TEXTO);
            lbl.setIcon(IconosUI.crear(IconosUI.Tipo.AVISO, 13, EstilosUI.AMBAR_TEXTO));
            lbl.setIconTextGap(5);
            return lbl;
        }
        return null;
    }

    private boolean esVencido(Producto p) {
        if (!(p instanceof ProductoPerecible)) {
            return false;
        }
        long dias = ChronoUnit.DAYS.between(LocalDate.now(), ((ProductoPerecible) p).getFechaVencimiento());
        return dias < 0;
    }

    private int cantidadEnCarrito(String codigo) {
        for (ItemVenta item : carrito.getItems()) {
            if (item.getProducto().getCodigoProducto().equals(codigo)) {
                return item.getCantidad();
            }
        }
        return 0;
    }

    // ---------- Carrito ----------

    private void agregarProducto(Producto p, int cantidad) {
        if (p == null) {
            return;
        }
        if (esVencido(p)) {
            JOptionPane.showMessageDialog(this, "El producto " + p.getNombre() + " esta vencido.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (carrito.agregarItem(p, cantidad)) {
            actualizarCarrito();
            actualizarCatalogo();
        } else {
            JOptionPane.showMessageDialog(this,
                    "No hay mas stock disponible de " + p.getNombre() + " (stock: " + p.getStock() + ").",
                    "Stock insuficiente", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void actualizarCarrito() {
        panelListaCarrito.removeAll();
        ArrayList<ItemVenta> items = carrito.getItems();

        if (items.isEmpty()) {
            JLabel vacio = new JLabel("<html><center>Tu carrito esta vacio.<br>Haz clic en + Agregar.</center></html>", SwingConstants.CENTER);
            vacio.setFont(EstilosUI.FUENTE_NORMAL);
            vacio.setForeground(EstilosUI.TEXTO_SUAVE);
            vacio.setBorder(BorderFactory.createEmptyBorder(30, 10, 30, 10));
            panelListaCarrito.add(vacio);
        } else {
            for (ItemVenta item : items) {
                panelListaCarrito.add(crearFilaCarrito(item));
            }
        }

        double total = carrito.calcularTotal();
        lblTotal.setText("S/ " + String.format("%.2f", total));
        lblResumenYape.setText("Monto a yappear: S/ " + String.format("%.2f", total));
        actualizarVuelto();

        panelListaCarrito.revalidate();
        panelListaCarrito.repaint();
    }

    private JPanel crearFilaCarrito(ItemVenta item) {
        Producto prod = item.getProducto();
        JPanel fila = new JPanel(new BorderLayout(6, 4));
        fila.setBackground(Color.WHITE);
        fila.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(240, 237, 230)),
                BorderFactory.createEmptyBorder(6, 2, 8, 2)
        ));

        JPanel arriba = new JPanel(new BorderLayout());
        arriba.setOpaque(false);
        JLabel lblNombre = new JLabel(prod.getNombre());
        lblNombre.setFont(EstilosUI.FUENTE_NEGRITA);
        lblNombre.setForeground(EstilosUI.TEXTO_OSCURO);

        JButton btnEliminar = new JButton("x");
        btnEliminar.setFont(EstilosUI.FUENTE_PEQUENA_BOLD);
        btnEliminar.setForeground(EstilosUI.ROJO_ALERTA);
        btnEliminar.setBackground(Color.WHITE);
        btnEliminar.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 4));
        btnEliminar.setFocusPainted(false);
        btnEliminar.addActionListener(e -> {
            carrito.quitarItem(prod.getCodigoProducto());
            actualizarCarrito();
            actualizarCatalogo();
        });
        arriba.add(lblNombre, BorderLayout.WEST);
        arriba.add(btnEliminar, BorderLayout.EAST);

        JPanel abajo = new JPanel(new BorderLayout());
        abajo.setOpaque(false);

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        controles.setOpaque(false);

        JButton btnMenos = EstilosUI.botonSecundario("-");
        btnMenos.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(EstilosUI.BORDE_SUAVE, 1),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)
        ));
        btnMenos.addActionListener(e -> {
            carrito.quitarItem(prod.getCodigoProducto(), 1);
            actualizarCarrito();
            actualizarCatalogo();
        });

        JLabel lblCant = new JLabel(String.valueOf(item.getCantidad()), SwingConstants.CENTER);
        lblCant.setFont(EstilosUI.FUENTE_NEGRITA);
        lblCant.setPreferredSize(new Dimension(24, 22));

        JButton btnMas = EstilosUI.botonSecundario("+");
        btnMas.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(EstilosUI.BORDE_SUAVE, 1),
                BorderFactory.createEmptyBorder(2, 7, 2, 7)
        ));
        btnMas.addActionListener(e -> agregarProducto(prod, 1));

        controles.add(btnMenos);
        controles.add(lblCant);
        controles.add(btnMas);

        JLabel lblSubtotal = new JLabel("S/ " + String.format("%.2f", item.getSubtotal()), SwingConstants.RIGHT);
        lblSubtotal.setFont(EstilosUI.FUENTE_NEGRITA);
        lblSubtotal.setForeground(EstilosUI.TEXTO_OSCURO);

        abajo.add(controles, BorderLayout.WEST);
        abajo.add(lblSubtotal, BorderLayout.EAST);

        fila.add(arriba, BorderLayout.NORTH);
        fila.add(abajo, BorderLayout.SOUTH);
        return fila;
    }

    // ---------- Pago y cobro (conectado a PostgreSQL y archivo .txt) ----------

    private void actualizarEstiloMetodoPago() {
        if (rbEfectivo.isSelected()) {
            rbEfectivo.setBackground(EstilosUI.VERDE_PRIMARIO);
            rbEfectivo.setForeground(Color.WHITE);
            rbYape.setBackground(EstilosUI.GRIS_BOTON);
            rbYape.setForeground(EstilosUI.TEXTO_OSCURO);

            contenedorDetallePago.removeAll();
            contenedorDetallePago.add(panelEfectivo, BorderLayout.NORTH);
        } else {
            rbYape.setBackground(EstilosUI.MORADO_YAPE);
            rbYape.setForeground(Color.WHITE);
            rbEfectivo.setBackground(EstilosUI.GRIS_BOTON);
            rbEfectivo.setForeground(EstilosUI.TEXTO_OSCURO);

            contenedorDetallePago.removeAll();
            contenedorDetallePago.add(panelYape, BorderLayout.NORTH);
        }
        contenedorDetallePago.validate();
        contenedorDetallePago.repaint();
    }

    private void actualizarEstiloFiltros() {
        aplicarEstiloFiltro(btnFiltroTodos, FILTRO_TODOS.equals(filtroActivo));
        aplicarEstiloFiltro(btnFiltroNoPerecibles, FILTRO_NO_PERECIBLES.equals(filtroActivo));
        aplicarEstiloFiltro(btnFiltroPerecibles, FILTRO_PERECIBLES.equals(filtroActivo));
        aplicarEstiloFiltro(btnFiltroStockBajo, FILTRO_STOCK_BAJO.equals(filtroActivo));
    }

    private void aplicarEstiloFiltro(JButton btn, boolean activo) {
        if (activo) {
            btn.setBackground(EstilosUI.VERDE_SUAVE);
            btn.setForeground(EstilosUI.VERDE_PRIMARIO);
            btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(EstilosUI.VERDE_PRIMARIO, 1),
                    BorderFactory.createEmptyBorder(6, 12, 6, 12)
            ));
        } else {
            btn.setBackground(Color.WHITE);
            btn.setForeground(EstilosUI.TEXTO_OSCURO);
            btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(EstilosUI.BORDE_SUAVE, 1),
                    BorderFactory.createEmptyBorder(6, 12, 6, 12)
            ));
        }
    }

    private void actualizarVuelto() {
        double total = carrito.calcularTotal();
        String texto = txtMonto.getText().trim().replace(',', '.');
        if (texto.isEmpty()) {
            lblVuelto.setText("Vuelto: S/ 0.00");
            lblVuelto.setForeground(EstilosUI.TEXTO_SUAVE);
            return;
        }
        try {
            double recibido = Double.parseDouble(texto);
            double vuelto = recibido - total;
            if (vuelto < 0) {
                lblVuelto.setText("Falta: S/ " + String.format("%.2f", Math.abs(vuelto)));
                lblVuelto.setForeground(EstilosUI.ROJO_ALERTA);
            } else {
                lblVuelto.setText("Vuelto: S/ " + String.format("%.2f", vuelto));
                lblVuelto.setForeground(EstilosUI.VERDE_PRIMARIO);
            }
        } catch (NumberFormatException ex) {
            lblVuelto.setText("Monto invalido");
            lblVuelto.setForeground(EstilosUI.ROJO_ALERTA);
        }
    }

    private void cobrar() {
        if (carrito.getItems().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El carrito esta vacio.", "Punto de Venta", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        MetodoPago metodo;
        double monto;
        if (rbYape.isSelected()) {
            metodo = new PagoYape();
            monto = carrito.calcularTotal();
        } else {
            metodo = new PagoEfectivo();
            try {
                monto = Double.parseDouble(txtMonto.getText().trim().replace(',', '.'));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "El monto debe ser un numero, por ejemplo 20 o 20.50",
                        "Monto requerido", JOptionPane.WARNING_MESSAGE);
                txtMonto.requestFocus();
                return;
            }
        }

        Venta venta = new Venta(carrito, metodo, monto);
        if (!venta.confirmarVenta()) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo cobrar: el monto no alcanza o no hay stock suficiente.",
                    "Error al cobrar", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 1. Guardar la venta en la base de datos
        int numero = venta.getBoleta().getNumero();
        try {
            ventaDAO.guardar(venta);
        } catch (SQLException ex) {
            // No se guardo: se deshace lo que desconto confirmarVenta()
            for (ItemVenta i : venta.getCarrito().getItems()) {
                i.getProducto().aumentarStock(i.getCantidad());
            }
            Boleta.setContador(numero - 1);
            actualizarCatalogo();
            JOptionPane.showMessageDialog(this,
                    "No se pudo guardar la venta en la base de datos:\n" + ex.getMessage(),
                    "Error de base de datos", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 2. Actualizar el stock en la base de datos
        try {
            for (ItemVenta i : venta.getCarrito().getItems()) {
                productoDAO.actualizarStock(i.getProducto().getCodigoProducto(), i.getProducto().getStock());
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "La venta se guardo, pero no se pudo actualizar el stock en la base de datos:\n" + ex.getMessage(),
                    "Advertencia", JOptionPane.WARNING_MESSAGE);
        }

        // 3. Guardar la boleta en archivo .txt
        if (!GuardadorBoleta.guardar(venta.getBoleta())) {
            JOptionPane.showMessageDialog(this,
                    "La venta se guardo, pero no se pudo escribir el archivo de la boleta.",
                    "Advertencia", JOptionPane.WARNING_MESSAGE);
        }

        // 4. Registrar en historial, reiniciar carrito y mostrar boleta emitida
        historial.registrar(venta);
        carrito = new Carrito();
        txtMonto.setText("");
        actualizarCarrito();
        actualizarCatalogo();
        if (alCobrar != null) {
            alCobrar.run();
        }

        mostrarBoletaDialogo(venta);
        txtBuscar.requestFocus();
    }

    private void mostrarBoletaDialogo(Venta venta) {
        JPanel contenido = new JPanel(new BorderLayout(0, 10));
        contenido.setBackground(Color.WHITE);

        JLabel resumen = new JLabel(
                "Venta N° " + venta.getBoleta().getNumero()
                        + "  |  Total: S/ " + String.format("%.2f", venta.getTotal())
                        + "  |  Vuelto: S/ " + String.format("%.2f", venta.getVuelto()),
                SwingConstants.CENTER);
        resumen.setFont(EstilosUI.FUENTE_NEGRITA);
        resumen.setForeground(EstilosUI.VERDE_PRIMARIO);

        JTextArea areaBoleta = new JTextArea(venta.getBoleta().generar(), 14, 32);
        areaBoleta.setEditable(false);
        areaBoleta.setFont(EstilosUI.FUENTE_MONO);
        areaBoleta.setBackground(EstilosUI.FONDO_BARRA_LATERAL);
        areaBoleta.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        contenido.add(resumen, BorderLayout.NORTH);
        contenido.add(new JScrollPane(areaBoleta), BorderLayout.CENTER);

        JOptionPane.showMessageDialog(this, contenido,
                "Boleta Emitida - Bodega MiPalomita", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == txtBuscar) {
            String codigo = EstilosUI.textoReal(txtBuscar, PLACEHOLDER_BUSCAR);
            Producto exacto = inventario.buscarPorCodigo(codigo);
            if (exacto != null) {
                agregarProducto(exacto, 1);
                txtBuscar.setText("");
            }
        } else if (src == btnLimpiarBusqueda) {
            txtBuscar.setText("");
            txtBuscar.requestFocus();
            actualizarCatalogo();
        } else if (src == btnFiltroTodos) {
            filtroActivo = FILTRO_TODOS;
            actualizarEstiloFiltros();
            actualizarCatalogo();
        } else if (src == btnFiltroNoPerecibles) {
            filtroActivo = FILTRO_NO_PERECIBLES;
            actualizarEstiloFiltros();
            actualizarCatalogo();
        } else if (src == btnFiltroPerecibles) {
            filtroActivo = FILTRO_PERECIBLES;
            actualizarEstiloFiltros();
            actualizarCatalogo();
        } else if (src == btnFiltroStockBajo) {
            filtroActivo = FILTRO_STOCK_BAJO;
            actualizarEstiloFiltros();
            actualizarCatalogo();
        } else if (src == btnVaciar) {
            carrito.vaciar();
            actualizarCarrito();
            actualizarCatalogo();
        } else if (src == rbEfectivo || src == rbYape) {
            actualizarEstiloMetodoPago();
        } else if (src == btnExacto) {
            txtMonto.setText(String.format("%.2f", carrito.calcularTotal()).replace(',', '.'));
        } else if (src == btnBillete10) {
            txtMonto.setText("10.00");
        } else if (src == btnBillete20) {
            txtMonto.setText("20.00");
        } else if (src == btnBillete50) {
            txtMonto.setText("50.00");
        } else if (src == btnCobrar) {
            cobrar();
        }
    }

    public void setAlCobrar(Runnable alCobrar) {
        this.alCobrar = alCobrar;
    }

    public Carrito getCarrito() {
        return carrito;
    }
}
