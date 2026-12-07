package mipalomita.gui;

import mipalomita.gestion.HistorialVentas;
import mipalomita.modelo.Venta;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.util.ArrayList;

/**
 * Pestaña "Caja": arqueo rapido del turno separando Efectivo y Yape.
 *
 * REFERENCIAS:
 * - [Tema 06]: JPanel embebidos, BorderLayout, GridLayout, JLabel, Color RGB.
 * - [Conocimiento propio]: JTable/DefaultTableModel para listar movimientos de caja.
 */
public class PanelCaja extends JPanel {
    private HistorialVentas historial;

    private JLabel lblTotalCaja;
    private JLabel lblTotalEfectivo;
    private JLabel lblTotalYape;
    private JLabel lblUnidades;
    private DefaultTableModel modeloMovimientos;

    public PanelCaja(HistorialVentas historial) {
        this.historial = historial;

        setLayout(new BorderLayout(16, 16));
        setBackground(EstilosUI.FONDO_PRINCIPAL);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        add(crearCabecera(), BorderLayout.NORTH);
        add(crearContenido(), BorderLayout.CENTER);

        actualizar();
    }

    private JPanel crearCabecera() {
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);

        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 2));
        textos.setOpaque(false);
        JLabel titulo = new JLabel("Caja del Turno");
        titulo.setFont(EstilosUI.FUENTE_TITULO);
        titulo.setForeground(EstilosUI.TEXTO_OSCURO);
        JLabel subtitulo = new JLabel("Desglose en tiempo real de ingresos en Efectivo y Yape");
        subtitulo.setFont(EstilosUI.FUENTE_NORMAL);
        subtitulo.setForeground(EstilosUI.TEXTO_SUAVE);
        textos.add(titulo);
        textos.add(subtitulo);

        JLabel estadoTurno = EstilosUI.pildora("Turno Abierto", EstilosUI.VERDE_PRIMARIO, Color.WHITE);
        cabecera.add(textos, BorderLayout.WEST);
        cabecera.add(estadoTurno, BorderLayout.EAST);
        return cabecera;
    }

    private JPanel crearContenido() {
        JPanel contenedor = new JPanel(new BorderLayout(16, 16));
        contenedor.setOpaque(false);

        JPanel tarjetas = new JPanel(new GridLayout(1, 4, 14, 14));
        tarjetas.setOpaque(false);

        lblTotalCaja = new JLabel("S/ 0.00");
        lblTotalEfectivo = new JLabel("S/ 0.00");
        lblTotalYape = new JLabel("S/ 0.00");
        lblUnidades = new JLabel("0");

        tarjetas.add(crearResumenCard("Total General", lblTotalCaja, EstilosUI.VERDE_PRIMARIO));
        tarjetas.add(crearResumenCard("En Efectivo (neto)", lblTotalEfectivo, EstilosUI.TEXTO_OSCURO));
        tarjetas.add(crearResumenCard("Por Yape", lblTotalYape, EstilosUI.MORADO_YAPE));
        tarjetas.add(crearResumenCard("Unidades Vendidas", lblUnidades, EstilosUI.TEXTO_OSCURO));

        JPanel panelTabla = EstilosUI.crearTarjeta(14);
        panelTabla.setLayout(new BorderLayout(10, 10));
        JLabel lblMovs = new JLabel("Movimientos de caja del turno");
        lblMovs.setFont(EstilosUI.FUENTE_SUBTITULO);
        lblMovs.setForeground(EstilosUI.TEXTO_OSCURO);

        modeloMovimientos = new DefaultTableModel(
                new String[]{"Boleta N°", "Hora", "Metodo", "Recibido (S/)", "Vuelto (S/)", "Ingreso Neto (S/)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabla = new JTable(modeloMovimientos);
        EstilosUI.estilizarTabla(tabla);

        panelTabla.add(lblMovs, BorderLayout.NORTH);
        panelTabla.add(new JScrollPane(tabla), BorderLayout.CENTER);

        contenedor.add(tarjetas, BorderLayout.NORTH);
        contenedor.add(panelTabla, BorderLayout.CENTER);
        return contenedor;
    }

    private JPanel crearResumenCard(String titulo, JLabel valor, Color colorValor) {
        JPanel card = EstilosUI.crearTarjeta(14);
        card.setLayout(new GridLayout(2, 1, 0, 6));

        JLabel lblT = new JLabel(titulo);
        lblT.setFont(EstilosUI.FUENTE_NORMAL);
        lblT.setForeground(EstilosUI.TEXTO_SUAVE);

        valor.setFont(EstilosUI.FUENTE_TITULO);
        valor.setForeground(colorValor);

        card.add(lblT);
        card.add(valor);
        return card;
    }

    public void actualizar() {
        double efectivo = 0.0;
        double yape = 0.0;
        int unidades = 0;

        modeloMovimientos.setRowCount(0);
        ArrayList<Venta> ventas = historial.getVentas();
        for (int i = ventas.size() - 1; i >= 0; i--) {
            Venta v = ventas.get(i);
            String metodo = v.getMetodoPago().getNombre();
            if ("Yape".equalsIgnoreCase(metodo)) {
                yape += v.getTotal();
            } else {
                efectivo += v.getTotal();
            }
            unidades += v.getCarrito().getCantidadUnidades();

            modeloMovimientos.addRow(new Object[]{
                v.getBoleta().getNumero(),
                v.getFechaTexto(),
                metodo,
                String.format("%.2f", v.getMontoPagado()),
                String.format("%.2f", v.getVuelto()),
                String.format("%.2f", v.getTotal())
            });
        }

        lblTotalCaja.setText("S/ " + String.format("%.2f", historial.getTotalVendido()));
        lblTotalEfectivo.setText("S/ " + String.format("%.2f", efectivo));
        lblTotalYape.setText("S/ " + String.format("%.2f", yape));
        lblUnidades.setText(String.valueOf(unidades));
    }
}
