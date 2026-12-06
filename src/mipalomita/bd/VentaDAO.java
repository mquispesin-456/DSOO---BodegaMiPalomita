package mipalomita.bd;

import mipalomita.gestion.Inventario;
import mipalomita.modelo.Carrito;
import mipalomita.modelo.ItemVenta;
import mipalomita.modelo.Producto;
import mipalomita.modelo.Venta;
import mipalomita.pago.MetodoPago;
import mipalomita.pago.PagoEfectivo;
import mipalomita.pago.PagoYape;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;

public class VentaDAO {

    // Mayor número de boleta guardado (0 si todavía no hay ventas)
    public int obtenerUltimoNumero() throws SQLException {
        String sql = "SELECT COALESCE(MAX(numero), 0) FROM ventas";

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = ConexionBD.obtenerConexion();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1);
        } finally {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            if (con != null) con.close();
        }
    }

    // Guarda la venta y detalles (O se guarda todo o no se guarda nada)
    public void guardar(Venta venta) throws SQLException {
        String sqlVenta = "INSERT INTO ventas " + "(numero, fecha, metodo_pago, monto_pagado, total, vuelto) " + "VALUES (?, ?, ?, ?, ?, ?)";
        String sqlDetalle = "INSERT INTO detalle_venta " + "(numero_venta, codigo_producto, cantidad, precio_unitario) " + "VALUES (?, ?, ?, ?)";

        Connection con = null;
        PreparedStatement psVenta = null;
        PreparedStatement psDetalle = null;

        try {
            con = ConexionBD.obtenerConexion();
            con.setAutoCommit(false);   // los INSERT quedan pendientes hasta el commit

            psVenta = con.prepareStatement(sqlVenta);
            psDetalle = con.prepareStatement(sqlDetalle);

            int numero = venta.getBoleta().getNumero();
            psVenta.setInt(1, numero);
            psVenta.setTimestamp(2, Timestamp.valueOf(venta.getFecha()));
            psVenta.setString(3, venta.getMetodoPago().getNombre());
            psVenta.setDouble(4, venta.getMontoPagado());
            psVenta.setDouble(5, venta.getTotal());
            psVenta.setDouble(6, venta.getVuelto());
            psVenta.executeUpdate();

            for (ItemVenta i : venta.getCarrito().getItems()) {
                psDetalle.setInt(1, numero);
                psDetalle.setString(2, i.getProducto().getCodigoProducto());
                psDetalle.setInt(3, i.getCantidad());
                psDetalle.setDouble(4, i.getProducto().getPrecio());
                psDetalle.executeUpdate();
            }
            con.commit();           // si todo salió bien, se guarda

        } catch (SQLException e) {
            if (con != null) {
                con.rollback();     // si algo falló, se deshace todo
            }
            throw e;
        } finally {
            if (psDetalle != null) psDetalle.close();
            if (psVenta != null) psVenta.close();
            if (con != null) con.close();
        }
    }

    // Lee todas las ventas guardadas
    public ArrayList<Venta> cargarTodas(Inventario inventario) throws SQLException {
        String sqlVentas = "SELECT numero, fecha, metodo_pago, monto_pagado, total, vuelto " + "FROM ventas ORDER BY numero";
        String sqlDetalle = "SELECT codigo_producto, cantidad FROM detalle_venta " + "WHERE numero_venta = ?";
        ArrayList<Venta> lista = new ArrayList<>();

        Connection con = null;
        PreparedStatement psVentas = null;
        PreparedStatement psDetalle = null;
        ResultSet rs = null;

        try {
            con = ConexionBD.obtenerConexion();
            psVentas = con.prepareStatement(sqlVentas);
            psDetalle = con.prepareStatement(sqlDetalle);
            rs = psVentas.executeQuery();

            while (rs.next()) {
                int numero = rs.getInt("numero");

                // Armar el carrito de esa venta con su detalle respectivo
                Carrito carrito = new Carrito();
                psDetalle.setInt(1, numero);
                ResultSet rsDet = null;
                try {
                    rsDet = psDetalle.executeQuery();
                    while (rsDet.next()) {
                        Producto p = inventario.buscarPorCodigo(rsDet.getString("codigo_producto"));
                        if (p != null) {
                            carrito.agregarItemHistorico(p, rsDet.getInt("cantidad"));
                        }
                    }
                } finally {
                    if (rsDet != null) rsDet.close();
                }

                MetodoPago metodo;
                if (rs.getString("metodo_pago").equals("Yape")) {
                    metodo = new PagoYape();
                } else {
                    metodo = new PagoEfectivo();
                }

                lista.add(new Venta(rs.getTimestamp("fecha").toLocalDateTime(), carrito, metodo, rs.getDouble("monto_pagado"), 
                    rs.getDouble("total"), rs.getDouble("vuelto"), numero));
            }
            
        } finally {
            if (rs != null) rs.close();
            if (psDetalle != null) psDetalle.close();
            if (psVentas != null) psVentas.close();
            if (con != null) con.close();
        }
        return lista;
    }
}
