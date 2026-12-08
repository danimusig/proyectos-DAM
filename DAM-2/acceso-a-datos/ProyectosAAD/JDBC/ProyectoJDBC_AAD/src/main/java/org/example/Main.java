package org.example;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        try (Connection connection = ConexionDB.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            System.out.println("Conexión establecida correctamente.");
            System.out.println("Motor de base de datos: " + metaData.getDatabaseProductName());
            System.out.println("Versión del motor: " + metaData.getDatabaseProductVersion());
        } catch (SQLException e) {
            System.err.println("Error al conectar con la base de datos: " + e.getMessage());
        }
    }
}
