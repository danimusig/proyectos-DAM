package org.example;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        // Ejercicio 1: Verificar conexión y metadatos de la base de datos
        try (Connection connection = ConexionDB.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            System.out.println("Conexión establecida correctamente.");
            System.out.println("Motor de base de datos: " + metaData.getDatabaseProductName());
            System.out.println("Versión del motor: " + metaData.getDatabaseProductVersion());
        } catch (SQLException e) {
            System.err.println("Error al conectar con la base de datos: " + e.getMessage());
            return;
        }

        System.out.println("\n=== Ejercicio 2: Listado de productos con categoría ===");
        ProductoDAO productoDAO = new ProductoDAO();
        try {
            productoDAO.listarProductosConCategoria();
        } catch (SQLException e) {
            System.err.println("Error al listar los productos: " + e.getMessage());
        }

        System.out.println("\n=== Ejercicio 3: Inserción y clave autogenerada ===");
        int idGenerado = productoDAO.insertarProducto("Auriculares Gaming USB", 49.95, 15, 2);
        if (idGenerado != -1) {
            System.out.println("Producto insertado correctamente con ID: " + idGenerado);
        } else {
            System.err.println("No se pudo insertar el producto (devuelto -1).");
        }

        System.out.println("\n=== Ejercicio 4: Búsqueda parametrizada (anti-inyección SQL) ===");
        productoDAO.buscarPorNombre("RATÓN");
        System.out.println();
        productoDAO.buscarPorNombre("' OR '1'='1");

        System.out.println("\n=== Ejercicio 4: Eliminación por ID ===");
        if (idGenerado != -1) {
            productoDAO.eliminarProducto(idGenerado);
        }
        productoDAO.eliminarProducto(9999);
    }
}
