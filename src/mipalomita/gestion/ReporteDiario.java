package mipalomita.gestion;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;

// Reporte de las ventas de un día. Los datos los trae ReporteDAO desde la base de datos;
// esta clase se encarga de los totales, el orden, el producto más vendido y la exportación.
public class ReporteDiario {
    private static final String CARPETA = "reportes";
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    private LocalDate fecha;
    private ArrayList<ResumenVenta> ventas;       // ventas del día, de la más antigua a la más reciente
    private ArrayList<ProductoVendido> productos; // ranking: del más vendido al menos vendido

    public ReporteDiario(LocalDate fecha, ArrayList<ResumenVenta> ventas, ArrayList<ProductoVendido> productos) {
        this.fecha = fecha;
        this.ventas = ventas;
        this.productos = productos;

        // más unidades primero; si empatan, por nombre
        this.ventas.sort(Comparator.comparing(ResumenVenta::getFecha));
        this.productos.sort(Comparator.comparingInt(ProductoVendido::getUnidades).reversed()
                .thenComparing(ProductoVendido::getNombre, String.CASE_INSENSITIVE_ORDER));
    }

    // Una fila del reporte: lo básico de una venta (no hace falta reconstruir el carrito)
    public static class ResumenVenta {
        private int numero;
        private LocalDateTime fecha;
        private String metodoPago;
        private int unidades;
        private double total;
        private double vuelto;

        public ResumenVenta(int numero, LocalDateTime fecha, String metodoPago,
                            int unidades, double total, double vuelto) {
            this.numero = numero;
            this.fecha = fecha;
            this.metodoPago = metodoPago;
            this.unidades = unidades;
            this.total = total;
            this.vuelto = vuelto;
        }

        public int getNumero() { return numero; }
        public LocalDateTime getFecha() { return fecha; }
        public String getHoraTexto() { return fecha.format(FORMATO_HORA); }
        public String getMetodoPago() { return metodoPago; }
        public int getUnidades() { return unidades; }
        public double getTotal() { return total; }
        public double getVuelto() { return vuelto; }
    }

    // Cuánto se vendió de un producto en el día
    public static class ProductoVendido {
        private String codigo;
        private String nombre;
        private int unidades;
        private double monto;

        public ProductoVendido(String codigo, String nombre, int unidades, double monto) {
            this.codigo = codigo;
            this.nombre = nombre;
            this.unidades = unidades;
            this.monto = monto;
        }

        public String getCodigo() { return codigo; }
        public String getNombre() { return nombre; }
        public int getUnidades() { return unidades; }
        public double getMonto() { return monto; }
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public String getFechaTexto() {
        return fecha.format(FORMATO_FECHA);
    }

    public ArrayList<ResumenVenta> getVentas() {
        return ventas;
    }

    public ArrayList<ProductoVendido> getProductosVendidos() {
        return productos;
    }

    public int getCantidadVentas() {
        return ventas.size();
    }

    public double getTotalVendido() {
        double suma = 0.0;
        for (ResumenVenta v : ventas) {
            suma += v.getTotal();
        }
        return suma;
    }

    // Total cobrado con un método de pago ("Efectivo" o "Yape")
    public double getTotalPorMetodo(String metodo) {
        double suma = 0.0;
        for (ResumenVenta v : ventas) {
            if (v.getMetodoPago().equals(metodo)) {
                suma += v.getTotal();
            }
        }
        return suma;
    }

    public int getCantidadPorMetodo(String metodo) {
        int cantidad = 0;
        for (ResumenVenta v : ventas) {
            if (v.getMetodoPago().equals(metodo)) {
                cantidad++;
            }
        }
        return cantidad;
    }

    public int getUnidadesVendidas() {
        int suma = 0;
        for (ResumenVenta v : ventas) {
            suma += v.getUnidades();
        }
        return suma;
    }

    // null si no hubo ventas ese día
    public ProductoVendido getProductoMasVendido() {
        if (productos.isEmpty()) {
            return null;
        }
        return productos.get(0);
    }

    // Ordenar ventas: cada método devuelve una copia ordenada, la lista original no se toca
    public ArrayList<ResumenVenta> ordenarPorHora() {
        ArrayList<ResumenVenta> copia = new ArrayList<>(ventas);
        copia.sort(Comparator.comparing(ResumenVenta::getFecha));
        return copia;
    }

    public ArrayList<ResumenVenta> ordenarPorTotal() {
        ArrayList<ResumenVenta> copia = new ArrayList<>(ventas);
        copia.sort(Comparator.comparingDouble(ResumenVenta::getTotal).reversed());   // mayor a menor
        return copia;
    }

    public ArrayList<ResumenVenta> ordenarPorNumero() {
        ArrayList<ResumenVenta> copia = new ArrayList<>(ventas);
        copia.sort(Comparator.comparingInt(ResumenVenta::getNumero));
        return copia;
    }

    // El reporte armado como texto (es lo que se guarda en el archivo)
    public String generar() {
        StringBuilder texto = new StringBuilder();
        texto.append("BODEGA MIPALOMITA\n");
        texto.append("REPORTE DIARIO - ").append(getFechaTexto()).append("\n");
        texto.append("------------------------------\n");
        texto.append("Ventas realizadas: ").append(getCantidadVentas()).append("\n");
        texto.append("Unidades vendidas: ").append(getUnidadesVendidas()).append("\n");
        texto.append("TOTAL VENDIDO: S/ ").append(String.format("%.2f", getTotalVendido())).append("\n");
        texto.append("  Efectivo: S/ ").append(String.format("%.2f", getTotalPorMetodo("Efectivo")))
             .append(" (").append(getCantidadPorMetodo("Efectivo")).append(" venta(s))\n");
        texto.append("  Yape:     S/ ").append(String.format("%.2f", getTotalPorMetodo("Yape")))
             .append(" (").append(getCantidadPorMetodo("Yape")).append(" venta(s))\n");

        ProductoVendido top = getProductoMasVendido();
        if (top != null) {
            texto.append("Producto más vendido: ").append(top.getNombre())
                 .append(" (").append(top.getUnidades()).append(" unidades)\n");
        }

        texto.append("------------------------------\n");
        texto.append("VENTAS DEL DIA\n");
        for (ResumenVenta v : ordenarPorHora()) {
            texto.append("Boleta ").append(v.getNumero())
                 .append(" | ").append(v.getHoraTexto())
                 .append(" | ").append(v.getMetodoPago())
                 .append(" | ").append(v.getUnidades()).append(" und")
                 .append(" | S/ ").append(String.format("%.2f", v.getTotal())).append("\n");
        }

        texto.append("------------------------------\n");
        texto.append("PRODUCTOS VENDIDOS\n");
        for (ProductoVendido p : productos) {
            texto.append(p.getNombre()).append(" x").append(p.getUnidades())
                 .append("  S/ ").append(String.format("%.2f", p.getMonto())).append("\n");
        }
        return texto.toString();
    }

    // Guarda el reporte en reportes/reporte_AAAA-MM-DD.txt
    // Devuelve la ruta del archivo, o null si no se pudo escribir
    public String exportar() {
        new File(CARPETA).mkdirs();   // crea la carpeta si no existe

        String ruta = CARPETA + "/reporte_" + fecha + ".txt";   // LocalDate se escribe como 2026-12-06
        PrintWriter salida = null;
        try {
            salida = new PrintWriter(ruta, "UTF-8");
            salida.println(generar());
            return ruta;
        } catch (FileNotFoundException | java.io.UnsupportedEncodingException e) {
            System.out.println("No se pudo guardar el reporte: " + e.getMessage());
            return null;
        } finally {
            if (salida != null) {
                salida.close();   // siempre se cierra el archivo
            }
        }
    }
}
