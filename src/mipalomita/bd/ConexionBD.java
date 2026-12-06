package mipalomita.bd;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexionBD {
    private static final String ARCHIVO_CONFIG = "config.properties";

    public static Connection obtenerConexion() throws SQLException {
        Properties config = new Properties();
        try (FileInputStream archivo = new FileInputStream(ARCHIVO_CONFIG)) {
            config.load(archivo);
        } catch (IOException e) {
            throw new SQLException("No se pudo leer " + ARCHIVO_CONFIG
                + ". Copia config.properties.example y completa tus datos.", e);
        }

        String url = "jdbc:postgresql://" + config.getProperty("db.host")
            + ":" + config.getProperty("db.port")
            + "/" + config.getProperty("db.name");

        return DriverManager.getConnection(url,
            config.getProperty("db.user"),
            config.getProperty("db.password"));
    }
}