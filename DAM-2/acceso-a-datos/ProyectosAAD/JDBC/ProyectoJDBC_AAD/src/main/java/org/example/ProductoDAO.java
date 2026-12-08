package org.example;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.List;

public class ProductoDAO {

    public void listarProductosConCategoria() throws SQLException {
        String sql = """
                SELECT p.id,
                       p.nombre AS producto,
                       c.nombre AS categoria,
                       p.precio,
                       p.stock
                FROM productos p
                INNER JOIN categorias c ON p.categoria_id = c.id
                ORDER BY p.id
                """;

        try (Connection connection = ConexionDB.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {

            System.out.println("ID | Producto | Categoría | Precio | Stock");
            System.out.println("-----------------------------------------------------------");

            boolean hayResultados = false;
            while (rs.next()) {
                hayResultados = true;
                int id = rs.getInt("id");
                String producto = rs.getString("producto");
                String categoria = rs.getString("categoria");
                BigDecimal precio = rs.getBigDecimal("precio");
                int stock = rs.getInt("stock");

                System.out.printf("%d | %s | %s | %.2f | %d%n",
                        id, producto, categoria, precio, stock);
            }

            if (!hayResultados) {
                System.out.println("(No hay productos registrados)");
            }

            ResultSetMetaData metaData = rs.getMetaData();
            int numColumnas = metaData.getColumnCount();
            System.out.println("\nMetadatos de la consulta:");
            System.out.println("Número de columnas devueltas: " + numColumnas);
            for (int i = 1; i <= numColumnas; i++) {
                System.out.printf("Columna %d (%s) -> Tipo SQL: %s%n",
                        i,
                        metaData.getColumnLabel(i),
                        metaData.getColumnTypeName(i));
            }
        }
    }

    public int insertarProducto(String nombre, double precio, int stock, int categoriaId) {
        String sql = "INSERT INTO productos (nombre, precio, stock, categoria_id) VALUES (?, ?, ?, ?)";

        try (Connection connection = ConexionDB.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, nombre);
            ps.setBigDecimal(2, BigDecimal.valueOf(precio));
            ps.setInt(3, stock);
            ps.setInt(4, categoriaId);

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar el producto: " + e.getMessage());
        }

        return -1;
    }

    public void buscarPorNombre(String texto) {
        String sql = """
                SELECT p.id,
                       p.nombre AS producto,
                       c.nombre AS categoria,
                       p.precio,
                       p.stock
                FROM productos p
                INNER JOIN categorias c ON p.categoria_id = c.id
                WHERE LOWER(p.nombre) LIKE ?
                ORDER BY p.id
                """;

        String criterio = (texto == null) ? "" : texto.toLowerCase();

        try (Connection connection = ConexionDB.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, "%" + criterio + "%");

            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("Resultados de búsqueda para: \"" + texto + "\"");
                System.out.println("ID | Producto | Categoría | Precio | Stock");
                System.out.println("-----------------------------------------------------------");

                boolean hayResultados = false;
                while (rs.next()) {
                    hayResultados = true;
                    int id = rs.getInt("id");
                    String producto = rs.getString("producto");
                    String categoria = rs.getString("categoria");
                    BigDecimal precio = rs.getBigDecimal("precio");
                    int stock = rs.getInt("stock");

                    System.out.printf("%d | %s | %s | %.2f | %d%n",
                            id, producto, categoria, precio, stock);
                }

                if (!hayResultados) {
                    System.out.println("(No se encontraron productos que coincidan)");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar productos por nombre: " + e.getMessage());
        }
    }

    public void eliminarProducto(int id) {
        String sql = "DELETE FROM productos WHERE id = ?";

        try (Connection connection = ConexionDB.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, id);
            int filasAfectadas = ps.executeUpdate();

            if (filasAfectadas > 0) {
                System.out.println("Producto con ID " + id + " eliminado correctamente.");
            } else {
                System.out.println("No se encontró ningún producto con el ID " + id + ".");
            }
        } catch (SQLException e) {
            System.err.println("Error al eliminar el producto con ID " + id + ": " + e.getMessage());
        }
    }

    public void importarProductosMasivos(List<Producto> listaProductos) throws SQLException {
        if (listaProductos == null || listaProductos.isEmpty()) {
            System.out.println("No hay productos que importar.");
            return;
        }

        String sql = "INSERT INTO productos (nombre, precio, stock, categoria_id) VALUES (?, ?, ?, ?)";
        long inicio = System.nanoTime();

        try (Connection conn = ConexionDB.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (Producto producto : listaProductos) {
                    ps.setString(1, producto.getNombre());
                    ps.setBigDecimal(2, BigDecimal.valueOf(producto.getPrecio()));
                    ps.setInt(3, producto.getStock());
                    ps.setInt(4, producto.getCategoriaId());
                    ps.addBatch();
                }

                int[] resultados = ps.executeBatch();
                conn.commit();

                long fin = System.nanoTime();
                double duracionMs = (fin - inicio) / 1_000_000.0;
                System.out.printf("Importación masiva completada: %d productos procesados en %.2f ms.%n",
                        resultados.length, duracionMs);

            } catch (SQLException e) {
                try {
                    conn.rollback();
                    System.err.println("Error en la importación masiva. Rollback ejecutado: " + e.getMessage());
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

    public int aplicarDescuentoCategoria(int categoriaId, double porcentaje) throws SQLException {
        String sql = "{call aplicar_descuento_categoria(?, ?, ?)}";

        try (Connection conn = ConexionDB.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setInt(1, categoriaId);
            cs.setBigDecimal(2, BigDecimal.valueOf(porcentaje));
            cs.registerOutParameter(3, Types.INTEGER);

            cs.execute();

            int actualizados = cs.getInt(3);
            System.out.printf("Descuento del %.2f%% aplicado a la categoría %d. Total de productos rebajados: %d%n",
                    porcentaje, categoriaId, actualizados);
            return actualizados;
        }
    }
}
