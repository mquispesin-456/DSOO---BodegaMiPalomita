package mipalomita.gui;

import mipalomita.gestion.Inventario;
import mipalomita.modelo.Producto;
import mipalomita.modelo.ProductoNoPerecible;
import mipalomita.modelo.ProductoPerecible;
import mipalomita.bd.ProductoDAO;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

/**
 * Pestaña "Productos": inventario estilizado con busqueda por nombre/codigo,
 * filtros rapidos, tabla con estados de color y formulario de registro.
 *
 * REFERENCIAS:
 * - [Tema 06]: JPanel embebidos, BorderLayout, GridLayout, FlowLayout,
 *   JComboBox, JTextField, JButton, JLabel, JOptionPane, Color RGB.
 * - [Proyecto existente / Conocimiento propio]: JTable, DefaultTableModel,
 *   DefaultTableCellRenderer y DocumentListener para filtrado en vivo.
 */
public class PanelProductos extends JPanel {
    private Inventario inventario;

    private DefaultTableModel modeloTabla;
    private JTable tabla;
    private JTextField txtBuscar;
    private JComboBox<String> cmbFiltro;
    private JComboBox<String> cmbOrden;

    private JTextField txtCodigo, txtNombre, txtPrecio, txtStock, txtStockMin, txtFecha;
    private JComboBox<String> cmbTipo;

    private Runnable alCambiar;
    
    private ProductoDAO productoDAO = new ProductoDAO();

    public PanelProductos(Inventario inventario) {
        this.inventario = inventario;
        setLayout(new BorderLayout(14, 14));
        setBackground(EstilosUI.FONDO_PRINCIPAL);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        add(crearPanelBusqueda(), BorderLayout.NORTH);
        add(crearTabla(), BorderLayout.CENTER);
        add(crearFormulario(), BorderLayout.SOUTH);

        actualizarTabla();
    }

    private JPanel crearPanelBusqueda() {
        JPanel barra = new JPanel(new BorderLayout(10, 10));
        barra.setOpaque(false);

        JLabel titulo = new JLabel("Gestion de Productos");
        titulo.setFont(EstilosUI.FUENTE_TITULO);
        titulo.setForeground(EstilosUI.TEXTO_OSCURO);

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        controles.setOpaque(false);

        JLabel lblBuscar = new JLabel("Buscar (nombre o codigo):");
        lblBuscar.setFont(EstilosUI.FUENTE_NORMAL);
        lblBuscar.setForeground(EstilosUI.TEXTO_OSCURO);

        txtBuscar = EstilosUI.campoTexto(14);
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { actualizarTabla(); }
            @Override
            public void removeUpdate(DocumentEvent e) { actualizarTabla(); }
            @Override
            public void changedUpdate(DocumentEvent e) { actualizarTabla(); }
        });

        JButton btnTodos = EstilosUI.botonSecundario("Mostrar todos");
        btnTodos.addActionListener(e -> {
            txtBuscar.setText("");
            cmbFiltro.setSelectedIndex(0);
            actualizarTabla();
        });

        cmbFiltro = new JComboBox<>(new String[]{"Todos", "No perecibles", "Perecibles", "Stock bajo"});
        cmbFiltro.setFont(EstilosUI.FUENTE_NORMAL);
        cmbFiltro.addActionListener(e -> actualizarTabla());

        cmbOrden = new JComboBox<>(new String[]{"Nombre (A-Z)", "Stock (menor a mayor)"});
        cmbOrden.setFont(EstilosUI.FUENTE_NORMAL);
        cmbOrden.addActionListener(e -> actualizarTabla());

        JButton btnReponer = EstilosUI.botonSolido("+ Reponer stock", EstilosUI.VERDE_PRIMARIO, Color.WHITE);
        btnReponer.addActionListener(e -> reponerStock());

        controles.add(lblBuscar);
        controles.add(txtBuscar);
        controles.add(btnTodos);
        controles.add(new JLabel("Filtro:"));
        controles.add(cmbFiltro);
        controles.add(new JLabel("Orden:"));
        controles.add(cmbOrden);
        controles.add(btnReponer);

        barra.add(titulo, BorderLayout.NORTH);
        barra.add(controles, BorderLayout.SOUTH);
        return barra;
    }

    private JPanel crearTabla() {
        JPanel tarjeta = EstilosUI.crearTarjeta(12);
        tarjeta.setLayout(new BorderLayout());

        String[] columnas = {"Codigo", "Nombre", "Tipo", "Precio (S/)",
                             "Stock", "Stock min.", "Vence", "Estado"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tabla = new JTable(modeloTabla);
        EstilosUI.estilizarTabla(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getColumnModel().getColumn(7).setCellRenderer(new RenderEstadoProducto());

        tarjeta.add(new JScrollPane(tabla), BorderLayout.CENTER);
        return tarjeta;
    }

    private JPanel crearFormulario() {
        txtCodigo = EstilosUI.campoTexto(8);
        txtNombre = EstilosUI.campoTexto(12);
        txtPrecio = EstilosUI.campoTexto(8);
        txtStock = EstilosUI.campoTexto(8);
        txtStockMin = EstilosUI.campoTexto(8);
        txtFecha = EstilosUI.campoTexto(10);
        txtFecha.setEnabled(false);
        txtFecha.setBackground(EstilosUI.GRIS_BOTON);

        cmbTipo = new JComboBox<>(new String[]{"No perecible", "Perecible"});
        cmbTipo.setFont(EstilosUI.FUENTE_NORMAL);
        cmbTipo.addActionListener(e -> {
            boolean perecible = cmbTipo.getSelectedIndex() == 1;
            txtFecha.setEnabled(perecible);
            txtFecha.setBackground(perecible ? Color.WHITE : EstilosUI.GRIS_BOTON);
        });

        // [Tema 06] GridLayout(0, 4, 10, 8)
        JPanel campos = new JPanel(new GridLayout(0, 4, 10, 8));
        campos.setOpaque(false);
        campos.add(etiquetaCampo("Codigo:"));              campos.add(txtCodigo);
        campos.add(etiquetaCampo("Nombre:"));              campos.add(txtNombre);
        campos.add(etiquetaCampo("Precio (S/):"));         campos.add(txtPrecio);
        campos.add(etiquetaCampo("Stock inicial:"));       campos.add(txtStock);
        campos.add(etiquetaCampo("Stock minimo:"));        campos.add(txtStockMin);
        campos.add(etiquetaCampo("Tipo:"));                campos.add(cmbTipo);
        campos.add(etiquetaCampo("Vence (aaaa-mm-dd):"));  campos.add(txtFecha);

        JButton btnLimpiar = EstilosUI.botonSecundario("Limpiar");
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        JButton btnAgregar = EstilosUI.botonSolido("+ Agregar producto", EstilosUI.VERDE_PRIMARIO, Color.WHITE);
        btnAgregar.addActionListener(e -> agregar());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        botones.add(btnLimpiar);
        botones.add(btnAgregar);

        JPanel formulario = EstilosUI.crearTarjeta(14);
        formulario.setLayout(new BorderLayout(0, 10));
        JLabel lblTituloForm = new JLabel("Registrar nuevo producto");
        lblTituloForm.setFont(EstilosUI.FUENTE_SUBTITULO);
        lblTituloForm.setForeground(EstilosUI.TEXTO_OSCURO);

        formulario.add(lblTituloForm, BorderLayout.NORTH);
        formulario.add(campos, BorderLayout.CENTER);
        formulario.add(botones, BorderLayout.SOUTH);
        return formulario;
    }

    private JLabel etiquetaCampo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(EstilosUI.FUENTE_NORMAL);
        lbl.setForeground(EstilosUI.TEXTO_OSCURO);
        return lbl;
    }

    // ---------- Acciones ----------

    public void actualizarTabla() {
        Producto[] base = (cmbOrden != null && cmbOrden.getSelectedIndex() == 1)
                ? inventario.ordenarPorStock()
                : inventario.ordenarPorNombre();

        String query = txtBuscar == null ? "" : txtBuscar.getText().trim().toLowerCase();
        int filtroIdx = cmbFiltro == null ? 0 : cmbFiltro.getSelectedIndex();

        ArrayList<Producto> filtrados = new ArrayList<>();
        for (Producto p : base) {
            if (!query.isEmpty()) {
                boolean enNombre = p.getNombre().toLowerCase().contains(query);
                boolean enCodigo = p.getCodigoProducto().toLowerCase().contains(query);
                if (!enNombre && !enCodigo) {
                    continue;
                }
            }
            if (filtroIdx == 1 && (p instanceof ProductoPerecible)) continue;
            if (filtroIdx == 2 && !(p instanceof ProductoPerecible)) continue;
            if (filtroIdx == 3 && !p.estaPorAgotarse()) continue;
            filtrados.add(p);
        }

        cargarTabla(filtrados.toArray(new Producto[0]));
    }

    private void cargarTabla(Producto[] lista) {
        modeloTabla.setRowCount(0);
        for (Producto p : lista) {
            boolean perecible = p instanceof ProductoPerecible;
            modeloTabla.addRow(new Object[]{
                p.getCodigoProducto(),
                p.getNombre(),
                perecible ? "Perecible" : "No perecible",
                String.format("%.2f", p.getPrecio()),
                p.getStock(),
                p.getStockMinimo(),
                perecible ? ((ProductoPerecible) p).getFechaVencimiento().toString() : "-",
                estadoDe(p)
            });
        }
    }

    private String estadoDe(Producto p) {
        String estado = "";
        if (p.estaPorAgotarse()) {
            estado = "Stock bajo";
        }
        if (p instanceof ProductoPerecible) {
            ProductoPerecible pp = (ProductoPerecible) p;
            long dias = ChronoUnit.DAYS.between(LocalDate.now(), pp.getFechaVencimiento());
            if (dias < 0) {
                estado = estado.isEmpty() ? "Vencido" : estado + " / Vencido";
            } else if (pp.estaPorVencer()) {
                estado = estado.isEmpty() ? "Por vencer" : estado + " / Por vencer";
            }
        }
        return estado.isEmpty() ? "OK" : estado;
    }

    private void agregar() {
        String codigo = txtCodigo.getText().trim();
        String nombre = txtNombre.getText().trim();
        if (codigo.isEmpty() || nombre.isEmpty()) {
            mostrarError("El codigo y el nombre son obligatorios.");
            return;
        }

        double precio;
        int stock;
        int stockMin;
        try {
            precio = Double.parseDouble(txtPrecio.getText().trim().replace(',', '.'));
            stock = Integer.parseInt(txtStock.getText().trim());
            stockMin = Integer.parseInt(txtStockMin.getText().trim());
        } catch (NumberFormatException e) {
            mostrarError("El precio, el stock y el stock minimo deben ser numeros validos.");
            return;
        }
        if (precio < 0 || stock < 0 || stockMin < 0) {
            mostrarError("Los valores no pueden ser negativos.");
            return;
        }

        Producto p;
        if (cmbTipo.getSelectedIndex() == 1) {
            LocalDate fecha;
            try {
                fecha = LocalDate.parse(txtFecha.getText().trim());
            } catch (DateTimeParseException e) {
                mostrarError("Fecha invalida. Usa el formato aaaa-mm-dd, por ejemplo 2026-12-15.");
                return;
            }
            p = new ProductoPerecible(codigo, nombre, precio, stock, stockMin, fecha);
        } else {
            p = new ProductoNoPerecible(codigo, nombre, precio, stock, stockMin);
        }

        try {
            inventario.agregarProducto(p);
            try {
                productoDAO.insertar(p);
            } catch (SQLException ex) {
                mostrarError("El producto se agregó, pero no se guardó en la base de datos:\n" + ex.getMessage());
            }
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }
        actualizarTabla();
        avisarCambio();
        limpiarFormulario();
        JOptionPane.showMessageDialog(this, "Producto agregado: " + nombre,
                "Productos", JOptionPane.INFORMATION_MESSAGE);
    }
    private void reponerStock() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            mostrarError("Selecciona un producto de la tabla.");
            return;
        }
        String codigo = (String) modeloTabla.getValueAt(fila, 0);
        Producto p = inventario.buscarPorCodigo(codigo);
        if (p == null) {
            return;
        }

        String texto = JOptionPane.showInputDialog(this,
                "Cantidad a agregar al stock de " + p.getNombre() + ":");
        if (texto == null) {
            return;
        }
        try {
            int cantidad = Integer.parseInt(texto.trim());
            if (!p.aumentarStock(cantidad)) {
                mostrarError("La cantidad debe ser mayor que 0.");
                return;
            }
            try {
                productoDAO.actualizarStock(p.getCodigoProducto(), p.getStock());
            } catch (SQLException ex) {
                mostrarError("El stock subió, pero no se guardó en la base de datos:\n" + ex.getMessage());
            }
            actualizarTabla();
            avisarCambio();
        } catch (NumberFormatException e) {
            mostrarError("Ingresa un numero entero valido.");
        }
    }

    public void setAlCambiar(Runnable alCambiar) {
        this.alCambiar = alCambiar;
    }

    private void avisarCambio() {
        if (alCambiar != null) {
            alCambiar.run();
        }
    }

    private void limpiarFormulario() {
        txtCodigo.setText("");
        txtNombre.setText("");
        txtPrecio.setText("");
        txtStock.setText("");
        txtStockMin.setText("");
        txtFecha.setText("");
        cmbTipo.setSelectedIndex(0);
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private static class RenderEstadoProducto extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(EstilosUI.FUENTE_PEQUENA_BOLD);
            if (!isSelected && value != null) {
                String estado = value.toString();
                if (estado.contains("Vencido")) {
                    c.setBackground(EstilosUI.ROJO_SUAVE);
                    c.setForeground(EstilosUI.ROJO_ALERTA);
                } else if (estado.contains("Por vencer")) {
                    c.setBackground(EstilosUI.NARANJA_SUAVE);
                    c.setForeground(EstilosUI.AMBAR_TEXTO);
                } else if (estado.contains("Stock bajo")) {
                    c.setBackground(EstilosUI.AMBAR_STOCK);
                    c.setForeground(EstilosUI.AMBAR_TEXTO);
                } else {
                    c.setBackground(EstilosUI.VERDE_SUAVE);
                    c.setForeground(EstilosUI.VERDE_PRIMARIO);
                }
            }
            return c;
        }
    }
}
