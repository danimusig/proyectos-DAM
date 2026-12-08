package org.example.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexionDB {

    private static final String PROPERTIES_FILE = "db.properties";

    private ConexionDB() {
        // Clase utilitaria no instanciable
    }

    public static Connection getConnection() throws SQLException {
        Properties props = new Properties();

        try (InputStream input = ConexionDB.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (input == null) {
                throw new SQLException("No se encontró el archivo '" + PROPERTIES_FILE + "' en la carpeta resources.");
            }
            props.load(input);
        } catch (IOException e) {
            throw new SQLException("Error al leer el archivo '" + PROPERTIES_FILE + "'.", e);
        }

        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password", "");

        if (url == null || url.isBlank()) {
            throw new SQLException("La propiedad 'db.url' no está definida o está vacía en " + PROPERTIES_FILE + ".");
        }
        if (user == null || user.isBlank()) {
            throw new SQLException("La propiedad 'db.user' no está definida o está vacía en " + PROPERTIES_FILE + ".");
        }

        return DriverManager.getConnection(url.trim(), user.trim(), password);
    }
}
