package mipalomita.gui;

import mipalomita.gestion.HistorialVentas;
import mipalomita.gestion.Inventario;
import mipalomita.modelo.Carrito;
import mipalomita.modelo.ItemVenta;
import mipalomita.modelo.Producto;
import mipalomita.modelo.Venta;
import mipalomita.pago.MetodoPago;
import mipalomita.pago.PagoEfectivo;
import mipalomita.pago.PagoYape;

import mipalomita.bd.ProductoDAO;
import mipalomita.bd.VentaDAO;
import mipalomita.gestion.GuardadorBoleta;
import mipalomita.modelo.Boleta;

import java.sql.SQLException;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class PanelVenta extends JPanel implements ActionListener {
    private Inventario inventario;
    private HistorialVentas historial;
    private Carrito carrito;
    private Runnable alCobrar;   // aviso a la ventana principal tras una venta
    private VentaDAO ventaDAO = new VentaDAO();
    private ProductoDAO productoDAO = new ProductoDAO();

    private JTextField txtCodigo;
    private JTextField txtCantidad;
    private JButton btnAgregar;
    private JButton btnQuitar;
    private JButton btnVaciar;
    private JTextArea areaCarrito;
    private JLabel lblTotal;

    private JRadioButton rbEfectivo;
    private JRadioButton rbYape;
    private ButtonGroup grupoPago;
    private JTextField txtMonto;
    private JButton btnCobrar;
    private JTextArea areaBoleta;

    public PanelVenta(Inventario inventario, HistorialVentas historial) {
        this.inventario = inventario;
        this.historial = historial;
        this.carrito = new Carrito();

        setLayout(new BorderLayout());

        //crear los componentes
        txtCodigo = new JTextField(8);
        txtCantidad = new JTextField(4);
        btnAgregar = new JButton("Agregar");
        btnQuitar = new JButton("Quitar");
        btnVaciar = new JButton("Vaciar");
        areaCarrito = new JTextArea();
        areaCarrito.setEditable(false);
        areaCarrito.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        lblTotal = new JLabel("Total: S/ 0.00", JLabel.CENTER);

        rbEfectivo = new JRadioButton("Efectivo", true);
        rbYape = new JRadioButton("Yape", false);
        grupoPago = new ButtonGroup();
        grupoPago.add(rbEfectivo);
        grupoPago.add(rbYape);
        txtMonto = new JTextField("", 6);
        btnCobrar = new JButton("Cobrar");
        areaBoleta = new JTextArea(15, 28);
        areaBoleta.setEditable(false);
        areaBoleta.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JPanel panelPago = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelPago.add(new JLabel("Pago:"));
        panelPago.add(rbEfectivo);
        panelPago.add(rbYape);
        panelPago.add(new JLabel("Monto recibido:"));
        panelPago.add(txtMonto);
        panelPago.add(btnCobrar);

        JPanel panelSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelSuperior.add(new JLabel("Codigo:"));
        panelSuperior.add(txtCodigo);
        panelSuperior.add(new JLabel("Cantidad:"));
        panelSuperior.add(txtCantidad);
        panelSuperior.add(btnAgregar);
        panelSuperior.add(btnQuitar);
        panelSuperior.add(btnVaciar);

        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.add(lblTotal, BorderLayout.NORTH);
        panelInferior.add(panelPago, BorderLayout.CENTER);

        add(panelSuperior, BorderLayout.NORTH);
        add(panelInferior, BorderLayout.SOUTH);
        add(new JScrollPane(areaBoleta), BorderLayout.EAST);
        add(new JScrollPane(areaCarrito), BorderLayout.CENTER);

        btnAgregar.addActionListener(this);
        btnQuitar.addActionListener(this);
        btnVaciar.addActionListener(this);
        txtCantidad.addActionListener(this);
        btnCobrar.addActionListener(this);
        rbEfectivo.addActionListener(this);
        rbYape.addActionListener(this);
        actualizarVista();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnAgregar || e.getSource() == txtCantidad) {
            agregar();

        } else if (e.getSource() == btnQuitar) {
            quitar();

        } else if (e.getSource() == btnVaciar) {
            carrito.vaciar();
            actualizarVista();
        } else if (e.getSource() == btnCobrar) {
            cobrar();
        } else if (e.getSource() == rbYape) {
            txtMonto.setEnabled(false);      // se cobra el total exacto en yape
            txtMonto.setText("");
        } else if (e.getSource() == rbEfectivo) {
            txtMonto.setEnabled(true);
        }
    }

    private void agregar(){
        String codigo = txtCodigo.getText().trim();
        int cantidad;

        if (codigo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Escribe el código del producto.");
            return;
        }

        try{
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser un número entero");
            return;
        }

        Producto p = inventario.buscarPorCodigo(codigo);
        if(p == null) {
            JOptionPane.showMessageDialog(this, "El producto no existe");
            return;
        }

        if (carrito.agregarItem(p, cantidad)) {
            actualizarVista();
            txtCodigo.setText("");
            txtCantidad.setText("");
            txtCodigo.requestFocus();
        } else {
            JOptionPane.showMessageDialog(this, "Cantidad invalida o sin stock disponible (stock: " + p.getStock() + ")");
        }
    }

    private void quitar() {
        String codigo = txtCodigo.getText().trim();
        if (codigo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Escribe el código del producto.");
            return;
        }

        String textoCantidad = txtCantidad.getText().trim();
        boolean quitado;
        if (textoCantidad.isEmpty()) {
            quitado = carrito.quitarItem(codigo);
        } else {
            int cantidad;
            try {
                cantidad = Integer.parseInt(textoCantidad);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "La cantidad debe ser un número entero");
                return;
            }
            quitado = carrito.quitarItem(codigo, cantidad);
        }

        if (quitado) {
            actualizarVista();
            txtCodigo.setText("");
            txtCantidad.setText("");
            txtCodigo.requestFocus();
        }
        else {
            JOptionPane.showMessageDialog(this, "Ese producto no está en el carrito o la cantidad es inválida.");
        }
    }

    private void cobrar() {
        // verficar si el carrito esta vacío
        if (carrito.getItems().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El carrito está vacío.");
            return;
        }

        // Elegir el método de pago
        MetodoPago metodo;
        double monto;

        if (rbYape.isSelected()) {
            metodo = new PagoYape();
            monto = carrito.calcularTotal();
        } else {
            metodo = new PagoEfectivo();
            // leer el monto recibido (tomando en cuenta los decimales tambien)
            try {
                monto = Double.parseDouble(txtMonto.getText().trim().replace(',', '.'));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "El monto debe ser un número, por ejemplo 20 o 20.50");
                return;
            }
        }

        // crear la venta y confirmarla (descuenta el stock en memoria)
        Venta venta = new Venta(carrito, metodo, monto);

        if (!venta.confirmarVenta()) {
            // venta fallida: el carrito se queda como estaba
            JOptionPane.showMessageDialog(null, "No se pudo cobrar: el monto no alcanza o no hay stock suficiente.");
            return;
        }

        // 1. Guardar la venta en la base de datos
        int numero = venta.getBoleta().getNumero();
        try {
            ventaDAO.guardar(venta);
        } catch (SQLException ex) {
            // No se guardó, se deshace lo que hizo confirmarVenta()
            for (ItemVenta i : venta.getCarrito().getItems()) {
                i.getProducto().aumentarStock(i.getCantidad());
            }
            Boleta.setContador(numero - 1);
            actualizarVista();
            JOptionPane.showMessageDialog(this, "No se pudo guardar la venta en la base de datos:\n" + ex.getMessage());
            return;
        }

        // 2. Actualizar el stock en la base de datos
        try {
            for (ItemVenta i : venta.getCarrito().getItems()) {
                productoDAO.actualizarStock(i.getProducto().getCodigoProducto(), i.getProducto().getStock());
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "La venta se guardó, pero no se pudo actualizar el stock en la base de datos:\n" + ex.getMessage());
        }

        // 3. Guardar la boleta en archivo .txt
        if (!GuardadorBoleta.guardar(venta.getBoleta())) {
            JOptionPane.showMessageDialog(this, "La venta se guardó, pero no se pudo escribir el archivo de la boleta.");
        }

        // Venta exitosa, mostrar la boleta y empezar un carrito nuevo
        areaBoleta.setText(venta.getBoleta().generar());
        historial.registrar(venta);
        carrito = new Carrito();   // no se usa vaciar() ya que la venta guarda el carrito anterior
        txtMonto.setText("");
        actualizarVista();
        if (alCobrar != null) {
            alCobrar.run();  // la ventana refresca stock, historial y alertas
        }

        //mensaje con el vuelto para el cajero
        JOptionPane.showMessageDialog(this, "Venta N° " + venta.getBoleta().getNumero() + " registrada.\n"
            + "Total: S/ " + String.format("%.2f", venta.getTotal()) + "\n" + "Vuelto: S/ " + String.format("%.2f", venta.getVuelto()));
        txtCodigo.requestFocus();
    }

    private void actualizarVista() {
        String texto = "";
        for (ItemVenta i : carrito.getItems()) {
            texto += i.getProducto().getCodigoProducto() + " | " + i.getProducto().getNombre() + " | x" + i.getCantidad()
                + " | S/ " + String.format("%.2f", i.getSubtotal()) + "\n";
        }

        areaCarrito.setText(texto);
        lblTotal.setText("Total: S/ " + String.format("%.2f", carrito.calcularTotal()));
    }

    public void setAlCobrar(Runnable alCobrar) {
        this.alCobrar = alCobrar;
    }

    public Carrito getCarrito() {
        return carrito;
    }
}