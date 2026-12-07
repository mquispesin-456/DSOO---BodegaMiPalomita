package mipalomita;

import mipalomita.gestion.Inventario;
import mipalomita.gui.PanelVenta;
import mipalomita.modelo.ProductoNoPerecible;
import mipalomita.gestion.HistorialVentas;
import javax.swing.*;

public class PruebaPanelVenta extends JFrame {
    public PruebaPanelVenta() {
        Inventario inv = new Inventario();
        
        inv.agregarProducto(new ProductoNoPerecible("A01", "Arroz", 4.50, 30, 10));
        inv.agregarProducto(new ProductoNoPerecible("F01", "Fideos", 3.00, 12, 10));
        inv.agregarProducto(new ProductoNoPerecible("S01", "Sal", 1.50, 2, 5));   // stock bajo, para probar el aviso

        setTitle("Prueba - Panel de venta");
        setSize(1000, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        add(add(new PanelVenta(inv, new HistorialVentas())));
        setVisible(true); 
    }

    public static void main(String[] args) {
        new PruebaPanelVenta();
    }
}