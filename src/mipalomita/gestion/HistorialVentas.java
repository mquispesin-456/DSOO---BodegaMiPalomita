package mipalomita.gestion;

import mipalomita.modelo.Venta;

import java.util.ArrayList;

public class HistorialVentas {
    private ArrayList<Venta> ventas = new ArrayList<>();

    // Solo se registran ventas ya confirmadas
    public void registrar(Venta venta) {
        ventas.add(venta);
    }

    public ArrayList<Venta> getVentas() {
        return ventas;
    }

    public int getCantidadVentas() {
        return ventas.size();
    }

    public double getTotalVendido() {
        double suma = 0.0;
        for (Venta v : ventas) {
            suma += v.getTotal();
        }
        return suma;
    }
}
