package mipalomita.gestion;

import mipalomita.modelo.Boleta;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;

public class GuardadorBoleta {
    private static final String CARPETA = "boletas";

    // guarda la boleta en boletas/boleta_N.txt. Devuelve true si se pudo escribir
    public static boolean guardar(Boleta boleta) {
        new File(CARPETA).mkdirs();   // crea la carpeta si no existe

        String ruta = CARPETA + "/boleta_" + boleta.getNumero() + ".txt";
        PrintWriter salida = null;
        try {
            salida = new PrintWriter(ruta);
            salida.println(boleta.generar());
            return true;
        } catch (FileNotFoundException e) {
            System.out.println("No se pudo guardar la boleta: " + e.getMessage());
            return false;
        } finally {
            if (salida != null) {
                salida.close();   // siempre se cierra el archivo
            }
        }
    }
}