package mipalomita.bd;

import mipalomita.gestion.ReporteDiario;
import mipalomita.gestion.ReporteDiario.ProductoVendido;
import mipalomita.gestion.ReporteDiario.ResumenVenta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;

public class ReporteDAO {

    // Consulta la base de datos y arma el reporte de un día (de 00:00 a 23:59)
    public ReporteDiario generar(LocalDate fecha) throws SQLException {
        // el día completo: desde las 00:00 de hoy hasta antes de las 00:00 de mañana
        Timestamp desde = Timestamp.valueOf(fecha.atStartOfDay());
        Timestamp hasta = Timestamp.valueOf(fecha.plusDays(1).atStartOfDay());

        // Cada venta con su cantidad de unidades (suma de su detalle)
        String sqlVentas = "SELECT v.numero, v.fecha, v.metodo_pago, v.total, v.vuelto, "
                         + "COALESCE(SUM(d.cantidad), 0) AS unidades "
                         + "FROM ventas v LEFT JOIN detalle_venta d ON d.numero_venta = v.numero "
                         + "WHERE v.fecha >= ? AND v.fecha < ? "
                         + "GROUP BY v.numero, v.fecha, v.metodo_pago, v.total, v.vuelto "
                         + "ORDER BY v.fecha";

        // Cuánto se vendió de cada producto en el día
        String sqlProductos = "SELECT p.codigo, p.nombre, SUM(d.cantidad) AS unidades, "
                            + "SUM(d.cantidad * d.precio_unitario) AS monto "
                            + "FROM detalle_venta d "
                            + "JOIN ventas v ON v.numero = d.numero_venta "
                            + "JOIN productos p ON p.codigo = d.codigo_producto "
                            + "WHERE v.fecha >= ? AND v.fecha < ? "
                            + "GROUP BY p.codigo, p.nombre";

        ArrayList<ResumenVenta> ventas = new ArrayList<>();
        ArrayList<ProductoVendido> productos = new ArrayList<>();

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement psVentas = con.prepareStatement(sqlVentas);
             PreparedStatement psProductos = con.prepareStatement(sqlProductos)) {

            psVentas.setTimestamp(1, desde);
            psVentas.setTimestamp(2, hasta);
            try (ResultSet rs = psVentas.executeQuery()) {
                while (rs.next()) {
                    ventas.add(new ResumenVenta(
                        rs.getInt("numero"),
                        rs.getTimestamp("fecha").toLocalDateTime(),
                        rs.getString("metodo_pago"),
                        rs.getInt("unidades"),
                        rs.getDouble("total"),
                        rs.getDouble("vuelto")));
                }
            }

            psProductos.setTimestamp(1, desde);
            psProductos.setTimestamp(2, hasta);
            try (ResultSet rs = psProductos.executeQuery()) {
                while (rs.next()) {
                    productos.add(new ProductoVendido(
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getInt("unidades"),
                        rs.getDouble("monto")));
                }
            }
        }
        return new ReporteDiario(fecha, ventas, productos);
    }
}
