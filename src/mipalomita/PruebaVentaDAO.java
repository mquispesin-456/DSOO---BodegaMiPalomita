package mipalomita;

import mipalomita.bd.ProductoDAO;
import mipalomita.bd.VentaDAO;
import mipalomita.gestion.GuardadorBoleta;
import mipalomita.gestion.Inventario;
import mipalomita.modelo.Boleta;
import mipalomita.modelo.Carrito;
import mipalomita.modelo.Producto;
import mipalomita.modelo.Venta;
import mipalomita.pago.PagoEfectivo;

import java.sql.SQLException;

public class PruebaVentaDAO {
    public static void main(String[] args) {
        try {
            // Inventario cargado desde la base de datos
            ProductoDAO productoDAO = new ProductoDAO();
            Inventario inv = new Inventario();
            for (Producto p : productoDAO.listarTodos()) {
                inv.agregarProducto(p);
            }

            // La numeración continúa desde la última boleta guardada
            VentaDAO ventaDAO = new VentaDAO();
            Boleta.setContador(ventaDAO.obtenerUltimoNumero());

            // Una venta nueva se guarda en la base de datos, el stock se actualiza y se escribe el .txt
            Producto arroz = inv.buscarPorCodigo("A01");
            Carrito carrito = new Carrito();
            carrito.agregarItem(arroz, 2);
            Venta venta = new Venta(carrito, new PagoEfectivo(), 20.00);

            if (venta.confirmarVenta()) {
                ventaDAO.guardar(venta);
                productoDAO.actualizarStock(arroz.getCodigoProducto(), arroz.getStock());
                GuardadorBoleta.guardar(venta.getBoleta());
                System.out.println("Venta guardada con boleta N° " + venta.getBoleta().getNumero());
            }

            //Cargar todas las ventas guardadas
            System.out.println("\n--- Ventas en la base ---");
            for (Venta v : ventaDAO.cargarTodas(inv)) {
                System.out.println(v.getBoleta().generar());
            }
        } catch (SQLException e) {
            System.out.println("Error de base de datos: " + e.getMessage());
        }
    }
}