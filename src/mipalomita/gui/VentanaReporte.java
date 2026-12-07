package mipalomita.gui;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class VentanaReporte extends JFrame {

    public VentanaReporte() {
        super("Bodega MiPalomita - Reporte diario");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setContentPane(new PanelReporte());
        setSize(900, 620);
        setLocationRelativeTo(null);
    }

    // Para probar la ventana sola (consulta la base de datos, necesita config.properties)
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaReporte().setVisible(true));
    }
}
