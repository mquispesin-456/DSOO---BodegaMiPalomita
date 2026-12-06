package mipalomita.modelo;

import mipalomita.pago.MetodoPago;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Venta {
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private LocalDateTime fecha;
    private Carrito carrito;
    private MetodoPago metodoPago;
    private double montoPagado;
    private double total;
    private double vuelto;
    private Boleta boleta;

    public Venta(Carrito carrito, MetodoPago metodoPago, double montoPagado) {
        this.fecha = LocalDateTime.now();
        this.carrito = carrito;
        this.metodoPago = metodoPago;
        this.montoPagado = montoPagado;
    }

    // Para reconstruir una venta ya hecha (desde la base de datos)
    public Venta(LocalDateTime fecha, Carrito carrito, MetodoPago metodoPago,
                 double montoPagado, double total, double vuelto, int numeroBoleta) {
        this.fecha = fecha;
        this.carrito = carrito;
        this.metodoPago = metodoPago;
        this.montoPagado = montoPagado;
        this.total = total;
        this.vuelto = vuelto;
        this.boleta = new Boleta(this, numeroBoleta);
    }

    // Devuelve true si la venta se realizo, false si no (carrito vacío, dinero insuficiente o ya no hay stock)
    public boolean confirmarVenta() {
        if (carrito.getItems().isEmpty()) {
            return false;
        }

        total = Math.round(carrito.calcularTotal()*100.0) / 100.0;

        double resultado = metodoPago.calcularVuelto(total, montoPagado);
        if (resultado < 0) {
            return false;                       // dinero insuficiente
        }
        vuelto = Math.round(resultado * 100.0) / 100.0;

        // Primero verificamos el stock
        for (ItemVenta i : carrito.getItems()) {
            if (i.getCantidad() > i.getProducto().getStock()) {
                return false;
            }
        }

        // Luego descontamos
        for (ItemVenta i : carrito.getItems()) {
            i.getProducto().descontarStock(i.getCantidad());
        }

        boleta = new Boleta(this); 
        return true;
    }

    public LocalDateTime getFecha() { 
        return fecha; 
    }
    public String getFechaTexto() {
        return fecha.format(FORMATO);
    }
    public Carrito getCarrito() { 
        return carrito; 
    }
    public MetodoPago getMetodoPago() { 
        return metodoPago; 
    }
    public double getMontoPagado() { 
        return montoPagado; 
    }
    public double getTotal() { 
        return total; 
    }
    public double getVuelto() { 
        return vuelto; 
    }
    public Boleta getBoleta() { 
        return boleta; 
    }
}