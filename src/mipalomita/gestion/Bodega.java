package mipalomita.gestion;

public class Bodega {
    private Inventario inventario;
    private HistorialVentas historial;

    public Bodega() {
        this.inventario = new Inventario();
        this.historial = new HistorialVentas();
    }

    public Inventario getInventario() {
        return inventario;
    }

    public HistorialVentas getHistorial() {
        return historial;
    }
}
