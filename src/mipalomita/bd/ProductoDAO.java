package mipalomita.bd;

import mipalomita.modelo.Producto;
import mipalomita.modelo.ProductoNoPerecible;
import mipalomita.modelo.ProductoPerecible;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;

public class ProductoDAO {

    // Lee todos los productos de la base 
    public ArrayList<Producto> listarTodos() throws SQLException {
        String sql = "SELECT codigo, nombre, precio, stock, stock_minimo, tipo, fecha_vencimiento "
                   + "FROM productos ORDER BY nombre";
        ArrayList<Producto> lista = new ArrayList<>();

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String codigo = rs.getString("codigo");
                String nombre = rs.getString("nombre");
                double precio = rs.getDouble("precio");
                int stock = rs.getInt("stock");
                int stockMinimo = rs.getInt("stock_minimo");

                if (rs.getString("tipo").equals("PERECIBLE")) {
                    lista.add(new ProductoPerecible(codigo, nombre, precio, stock, stockMinimo,
                            rs.getDate("fecha_vencimiento").toLocalDate()));
                } else {
                    lista.add(new ProductoNoPerecible(codigo, nombre, precio, stock, stockMinimo));
                }
            }
        }
        return lista;
    }

    // Guarda un producto nuevo (INSERT)
    public void insertar(Producto p) throws SQLException {
        String sql = "INSERT INTO productos "
                   + "(codigo, nombre, precio, stock, stock_minimo, tipo, fecha_vencimiento) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getCodigoProducto());
            ps.setString(2, p.getNombre());
            ps.setDouble(3, p.getPrecio());
            ps.setInt(4, p.getStock());
            ps.setInt(5, p.getStockMinimo());

            if (p instanceof ProductoPerecible) {
                ps.setString(6, "PERECIBLE");
                ps.setDate(7, Date.valueOf(((ProductoPerecible) p).getFechaVencimiento()));
            } else {
                ps.setString(6, "NO_PERECIBLE");
                ps.setNull(7, Types.DATE);
            }
            ps.executeUpdate();
        }
    }

    // El UPDATE: cambia el stock de un producto (al reponer o vender)
    public void actualizarStock(String codigo, int nuevoStock) throws SQLException {
        String sql = "UPDATE productos SET stock = ? WHERE codigo = ?";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, nuevoStock);
            ps.setString(2, codigo);
            ps.executeUpdate();
        }
    }
}