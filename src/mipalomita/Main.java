package mipalomita;

import mipalomita.bd.ProductoDAO;
import mipalomita.bd.VentaDAO;
import mipalomita.gestion.Bodega;
import mipalomita.gestion.Inventario;
import mipalomita.gui.VentanaPrincipal;
import mipalomita.modelo.Boleta;
import mipalomita.modelo.Producto;
import mipalomita.modelo.Venta;

import javax.swing.JOptionPane;
import java.sql.SQLException;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        Bodega bodega = new Bodega();
        Inventario inventario = bodega.getInventario();

        ProductoDAO productoDAO = new ProductoDAO();
        VentaDAO ventaDAO = new VentaDAO();

        try {
            //leer los productos de la base de datos y ponerlos en el inventario
            ArrayList<Producto> productos = productoDAO.listarTodos();
            for (int i = 0; i < productos.size(); i++) {
                Producto p = productos.get(i);
                inventario.agregarProducto(p);
            }

            //la numeración de boletas continúa desde la última guardada
            int ultimoNumero = ventaDAO.obtenerUltimoNumero();
            Boleta.setContador(ultimoNumero);

            //leer las ventas guardadas y ponerlas en el historial
            ArrayList<Venta> ventas = ventaDAO.cargarTodas(inventario);
            for (int i = 0; i < ventas.size(); i++) {
                Venta v = ventas.get(i);
                bodega.getHistorial().registrar(v);
            }

        } catch (SQLException e) {
            // Si no hay conexión, se avisa y el programa no abre
            JOptionPane.showMessageDialog(null, "No se pudo conectar a la base de datos:\n" + e.getMessage());
            return;
        }

        //abrir la ventana principal
        VentanaPrincipal ventana = new VentanaPrincipal(bodega);
        ventana.setVisible(true);
    }
}