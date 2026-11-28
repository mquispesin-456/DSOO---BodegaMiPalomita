package mipalomita.gestion;

import mipalomita.alertas.Alertable;
import mipalomita.alertas.AlertaStock;
import mipalomita.alertas.AlertaVencimiento;
import mipalomita.modelo.Producto;
import mipalomita.modelo.ProductoPerecible;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;

public class Inventario {
    private HashMap<String, Producto> productos = new HashMap<>();

    public void agregarProducto(Producto p) {
        if (productos.containsKey(p.getCodigoProducto())) {
            throw new IllegalArgumentException(
                "Ya existe un producto con el código " + p.getCodigoProducto());
        }
        productos.put(p.getCodigoProducto(), p);
    }

    // Devuelve null si no existe
    public Producto buscarPorCodigo(String c) {
        return productos.get(c);
    }

    public Producto[] ordenarPorNombre() {
        Producto[] lista = productos.values().toArray(new Producto[0]);
        Arrays.sort(lista, Comparator.comparing(Producto::getNombre, String.CASE_INSENSITIVE_ORDER));
        return lista;
    }

    public Producto[] ordenarPorStock() {
        Producto[] lista = productos.values().toArray(new Producto[0]);
        Arrays.sort(lista, Comparator.comparingInt(Producto::getStock));
        return lista;
    }

    // Todas las alertas activas del inventario (stock bajo, por vencer, vencidos)
    public ArrayList<Alertable> obtenerAlertas() {
        ArrayList<Alertable> alertas = new ArrayList<>();
        for (Producto p : ordenarPorNombre()) {
            Alertable porStock = new AlertaStock(p);
            if (!porStock.generarAlerta().isEmpty()) {
                alertas.add(porStock);
            }
            if (p instanceof ProductoPerecible) {
                Alertable porFecha = new AlertaVencimiento((ProductoPerecible) p,
                        ProductoPerecible.DIAS_AVISO);
                if (!porFecha.generarAlerta().isEmpty()) {
                    alertas.add(porFecha);
                }
            }
        }
        return alertas;
    }
}
