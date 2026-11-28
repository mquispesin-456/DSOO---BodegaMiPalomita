package mipalomita;

import mipalomita.modelo.*;
import mipalomita.pago.*;

public class PruebaVenta {
    public static void main(String[] args) {
        Producto arroz = new ProductoNoPerecible("A01", "Arroz", 4.50, 30, 10);
        Carrito carrito = new Carrito();
        carrito.agregarItem(arroz, 2);

        Venta venta = new Venta(carrito, new PagoEfectivo(), 20.00);
        System.out.println("¿Venta ok? " + venta.confirmarVenta());
        System.out.println(venta.getBoleta().generar());
        System.out.println("Stock de arroz: " + arroz.getStock());

        Venta corta = new Venta(carrito, new PagoEfectivo(), 5.00);
        System.out.println("¿Pago insuficiente? " + corta.confirmarVenta());
    }
}