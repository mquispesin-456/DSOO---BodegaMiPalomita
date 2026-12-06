package mipalomita;

import mipalomita.gestion.GuardadorBoleta;
import mipalomita.modelo.*;
import mipalomita.pago.PagoEfectivo;

import java.time.LocalDateTime;

public class PruebaBoleta {
    public static void main(String[] args) {
        Producto arroz = new ProductoNoPerecible("A01", "Arroz", 4.50, 30, 10);

        // 1) Venta nueva: descuenta stock y guarda el .txt
        Boleta.setContador(7);   // simula que en la BD la última boleta fue la 7
        Carrito carrito = new Carrito();
        carrito.agregarItem(arroz, 2);
        Venta nueva = new Venta(carrito, new PagoEfectivo(), 20.00);
        nueva.confirmarVenta();
        System.out.println("Boleta N° " + nueva.getBoleta().getNumero());   // 8
        System.out.println("Guardada: " + GuardadorBoleta.guardar(nueva.getBoleta()));
        System.out.println("Stock arroz: " + arroz.getStock());

        // 2) Venta vieja reconstruida: no debe tocar el stock
        Carrito viejo = new Carrito();
        viejo.agregarItemHistorico(arroz, 100);
        Venta vieja = new Venta(LocalDateTime.now().minusDays(1), viejo, new PagoEfectivo(), 500.00, 450.00, 50.00, 3);
        System.out.println(vieja.getBoleta().generar());
        System.out.println("Stock arroz sigue en: " + arroz.getStock());
    }
}