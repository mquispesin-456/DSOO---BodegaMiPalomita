package mipalomita.gui;

import mipalomita.gestion.Bodega;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;

public class VentanaPrincipal extends JFrame {
    private PanelProductos panelProductos;
    private PanelHistorial panelHistorial;
    private PanelAlertas panelAlertas;
    private PanelReporte panelReporte;

    public VentanaPrincipal(Bodega bodega) {
        super("Bodega MiPalomita");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        panelProductos = new PanelProductos(bodega.getInventario());
        PanelVenta panelVenta = new PanelVenta(bodega.getInventario(), bodega.getHistorial());
        panelHistorial = new PanelHistorial(bodega.getHistorial());
        panelAlertas = new PanelAlertas(bodega.getInventario());
        panelReporte = new PanelReporte();

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Productos", panelProductos);
        pestanas.addTab("Venta", panelVenta);
        pestanas.addTab("Historial", panelHistorial);
        pestanas.addTab("Reporte", panelReporte);

        // Cada panel avisa cuando cambia algo; al cambiar de pestaña también se refresca todo
        panelProductos.setAlCambiar(this::refrescarTodo);
        panelVenta.setAlCobrar(this::refrescarTodo);
        pestanas.addChangeListener(e -> refrescarTodo());

        // Las alertas quedan siempre visibles, debajo de las pestañas
        JPanel contenido = new JPanel(new BorderLayout());
        contenido.add(pestanas, BorderLayout.CENTER);
        contenido.add(panelAlertas, BorderLayout.SOUTH);
        setContentPane(contenido);

        setSize(980, 720);
        setLocationRelativeTo(null);
    }

    private void refrescarTodo() {
        panelProductos.actualizarTabla();
        panelHistorial.actualizar();
        panelAlertas.actualizar();
        panelReporte.actualizar();
    }
}

