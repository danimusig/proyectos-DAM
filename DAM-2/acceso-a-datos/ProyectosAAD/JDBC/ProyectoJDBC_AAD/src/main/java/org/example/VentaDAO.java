package org.example;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class VentaDAO {

    public void registrarVenta(int productoId, int cantidad)
            throws StockInsuficienteException, SQLException {

        if (cantidad <= 0) {
            throw new StockInsuficienteException("La cantidad vendida debe ser mayor que 0.");
        }

        String selectSql = "SELECT precio, stock FROM productos WHERE id = ? FOR UPDATE";
        String updateStockSql = "UPDATE productos SET stock = stock - ? WHERE id = ?";
        String insertVentaSql = "INSERT INTO ventas (producto_id, cantidad, total) VALUES (?, ?, ?)";

        try (Connection conn = ConexionDB.getConnection()) {
            conn.setAutoCommit(false);

            try {
                BigDecimal precio;
                int stockActual;

                // 1. Comprobar precio y stock actual del producto
                try (PreparedStatement psSelect = conn.prepareStatement(selectSql)) {
                    psSelect.setInt(1, productoId);
                    try (ResultSet rs = psSelect.executeQuery()) {
                        if (!rs.next()) {
                            throw new StockInsuficienteException(
                                    "No existe ningún producto con el ID " + productoId + ".");
                        }
                        precio = rs.getBigDecimal("precio");
                        stockActual = rs.getInt("stock");
                    }
                }

                if (stockActual < cantidad) {
                    throw new StockInsuficienteException(
                            "Stock insuficiente para el producto ID " + productoId
                                    + " (disponible: " + stockActual + ", solicitado: " + cantidad + ").");
                }

                // 2. Descontar la cantidad vendida en productos
                try (PreparedStatement psUpdate = conn.prepareStatement(updateStockSql)) {
                    psUpdate.setInt(1, cantidad);
                    psUpdate.setInt(2, productoId);
                    psUpdate.executeUpdate();
                }

                // 3. Insertar el registro correspondiente en ventas
                BigDecimal total = precio.multiply(BigDecimal.valueOf(cantidad));
                try (PreparedStatement psInsert = conn.prepareStatement(insertVentaSql)) {
                    psInsert.setInt(1, productoId);
                    psInsert.setInt(2, cantidad);
                    psInsert.setBigDecimal(3, total);
                    psInsert.executeUpdate();
                }

                conn.commit();
                System.out.printf("Venta registrada correctamente (Producto ID: %d, Cantidad: %d, Total: %.2f).%n",
                        productoId, cantidad, total);

            } catch (SQLException | StockInsuficienteException e) {
                try {
                    conn.rollback();
                    System.err.println("Transacción revertida (rollback): " + e.getMessage());
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
                throw e;
            } finally {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
            }
        }
    }
}
