package mipalomita.alertas;

import mipalomita.modelo.ProductoPerecible;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class AlertaVencimiento implements Alertable {
    private ProductoPerecible producto;
    private int diasAviso;

    public AlertaVencimiento(ProductoPerecible producto, int diasAviso) {
        this.producto = producto;
        this.diasAviso = diasAviso;
    }

    private long diasParaVencer() {
        return ChronoUnit.DAYS.between(LocalDate.now(), producto.getFechaVencimiento());
    }

    @Override
    public String generarAlerta() {
        long dias = diasParaVencer();
        if (dias < 0)
            return "VENCIDO: " + producto.getNombre();
        if (dias <= diasAviso)
            return "POR VENCER: " + producto.getNombre()
                    + " vence en " + dias + " día(s)";
        return "";
    }

    @Override
    public String getTipo() {
        return diasParaVencer() < 0 ? "Vencido" : "Por vencer";
    }
}
