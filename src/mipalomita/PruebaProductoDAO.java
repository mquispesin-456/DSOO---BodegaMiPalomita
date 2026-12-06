package mipalomita;

import mipalomita.bd.ProductoDAO;
import mipalomita.modelo.Producto;

import java.sql.SQLException;
import java.util.ArrayList;

public class PruebaProductoDAO {
    public static void main(String[] args) {
        ProductoDAO dao = new ProductoDAO();
        try {
            System.out.println("== Productos en la base ==");
            for (Producto p : dao.listarTodos()) {
                System.out.println(p.getCodigoProducto() + " | " + p.getDescripcion()
                        + " | stock: " + p.getStock());
            }

            // Prueba del UPDATE
            int original = leerStock(dao, "A01");
            dao.actualizarStock("A01", original + 1);
            System.out.println("\nDespués del UPDATE, A01 tiene: "
                    + leerStock(dao, "A01") + " (antes: " + original + ")");
            dao.actualizarStock("A01", original);
            System.out.println("Devuelto a: " + leerStock(dao, "A01"));

        } catch (SQLException e) {
            System.out.println("Error de base de datos: " + e.getMessage());
        }
    }

    private static int leerStock(ProductoDAO dao, String codigo) throws SQLException {
        ArrayList<Producto> lista = dao.listarTodos();
        for (Producto p : lista) {
            if (p.getCodigoProducto().equals(codigo)) return p.getStock();
        }
        return -1;
    }
}