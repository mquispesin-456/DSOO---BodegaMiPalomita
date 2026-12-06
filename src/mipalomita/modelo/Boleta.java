package mipalomita.modelo;

public class Boleta {
    private static int contador = 0;
    private int numero;
    private Venta venta;

    // Venta nueva
    public Boleta(Venta venta) {
        contador++;
        this.numero = contador;
        this.venta = venta;
    }

    // Venta vieja cargada desde la base de datos
    public Boleta(Venta venta, int numero) {
        this.numero = numero;
        this.venta = venta;
    }

    public static void setContador(int ultimoNumero) {
        contador = ultimoNumero;
    }

    public int getNumero() {
        return numero;
    }

    public String generar() {
        String texto = "BODEGA MIPALOMITA\n";
        texto += "Boleta N° " + numero + "\n";
        texto += "Fecha: " + venta.getFechaTexto() + "\n";
        texto += "------------------------------\n";

        for (ItemVenta i : venta.getCarrito().getItems()) {
            texto += i.getProducto().getNombre() + " x" + i.getCantidad()
                + "  S/ " + String.format("%.2f", i.getSubtotal()) + "\n";
        }

        texto += "------------------------------\n";
        texto += "TOTAL: S/ " + String.format("%.2f", venta.getTotal()) + "\n";
        texto += "Pago (" + venta.getMetodoPago().getNombre() + "): S/ "
                + String.format("%.2f", venta.getMontoPagado()) + "\n";
        texto += "Vuelto: S/ " + String.format("%.2f", venta.getVuelto()) + "\n";
        return texto;
    }
}