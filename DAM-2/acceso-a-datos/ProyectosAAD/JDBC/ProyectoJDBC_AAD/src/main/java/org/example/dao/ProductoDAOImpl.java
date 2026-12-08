package org.example.dao;

import org.example.config.ConexionDB;
import org.example.exception.StockInsuficienteException;
import org.example.model.Producto;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ProductoDAOImpl implements ProductoDAO {

    @Override
    public int crear(Producto producto) throws SQLException {
        String sql = "INSERT INTO productos (nombre, precio, stock, categoria_id) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, producto.getNombre());
            ps.setBigDecimal(2, BigDecimal.valueOf(producto.getPrecio()));
            ps.setInt(3, producto.getStock());
            ps.setInt(4, producto.getCategoriaId());

            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int idGenerado = keys.getInt(1);
                        producto.setId(idGenerado);
                        return idGenerado;
                    }
                }
            }
        }
        return -1;
    }

    @Override
    public Producto obtenerPorId(int id) throws SQLException {
        String sql = """
                SELECT p.id,
                       p.nombre,
                       p.precio,
                       p.stock,
                       p.categoria_id,
                       c.nombre AS categoria_nombre
                FROM productos p
                INNER JOIN categorias c ON p.categoria_id = c.id
                WHERE p.id = ?
                """;

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearProducto(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Producto> listarTodos() throws SQLException {
        String sql = """
                SELECT p.id,
                       p.nombre,
                       p.precio,
                       p.stock,
                       p.categoria_id,
                       c.nombre AS categoria_nombre
                FROM productos p
                INNER JOIN categorias c ON p.categoria_id = c.id
                ORDER BY p.id
                """;

        List<Producto> productos = new ArrayList<>();

        try (Connection conn = ConexionDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                productos.add(mapearProducto(rs));
            }
        }
        return productos;
    }

    @Override
    public boolean actualizar(Producto producto) throws SQLException {
        String sql = "UPDATE productos SET nombre = ?, precio = ?, stock = ?, categoria_id = ? WHERE id = ?";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, producto.getNombre());
            ps.setBigDecimal(2, BigDecimal.valueOf(producto.getPrecio()));
            ps.setInt(3, producto.getStock());
            ps.setInt(4, producto.getCategoriaId());
            ps.setInt(5, producto.getId());

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM productos WHERE id = ?";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<Producto> buscarPorNombre(String texto) throws SQLException {
        String sql = """
                SELECT p.id,
                       p.nombre,
                       p.precio,
                       p.stock,
                       p.categoria_id,
                       c.nombre AS categoria_nombre
                FROM productos p
                INNER JOIN categorias c ON p.categoria_id = c.id
                WHERE LOWER(p.nombre) LIKE ?
                ORDER BY p.id
                """;

        String criterio = (texto == null) ? "" : texto.toLowerCase();
        List<Producto> productos = new ArrayList<>();

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + criterio + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    productos.add(mapearProducto(rs));
                }
            }
        }
        return productos;
    }

    @Override
    public void registrarVenta(int productoId, int cantidad)
            throws StockInsuficienteException, SQLException {

        if (cantidad <= 0) {
            throw new StockInsuficienteException("La cantidad debe ser mayor que 0.");
        }

        String selectSql = "SELECT precio, stock FROM productos WHERE id = ? FOR UPDATE";
        String updateStockSql = "UPDATE productos SET stock = stock - ? WHERE id = ?";
        String insertVentaSql = "INSERT INTO ventas (producto_id, cantidad, total) VALUES (?, ?, ?)";

        try (Connection conn = ConexionDB.getConnection()) {
            conn.setAutoCommit(false);

            try {
                BigDecimal precio;
                int stockActual;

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

                try (PreparedStatement psUpdate = conn.prepareStatement(updateStockSql)) {
                    psUpdate.setInt(1, cantidad);
                    psUpdate.setInt(2, productoId);
                    psUpdate.executeUpdate();
                }

                BigDecimal total = precio.multiply(BigDecimal.valueOf(cantidad));
                try (PreparedStatement psInsert = conn.prepareStatement(insertVentaSql)) {
                    psInsert.setInt(1, productoId);
                    psInsert.setInt(2, cantidad);
                    psInsert.setBigDecimal(3, total);
                    psInsert.executeUpdate();
                }

                conn.commit();
            } catch (SQLException | StockInsuficienteException e) {
                try {
                    conn.rollback();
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

    @Override
    public int importarMasivo(List<Producto> productos) throws SQLException {
        if (productos == null || productos.isEmpty()) {
            return 0;
        }

        String sql = "INSERT INTO productos (nombre, precio, stock, categoria_id) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConexionDB.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (Producto producto : productos) {
                    ps.setString(1, producto.getNombre());
                    ps.setBigDecimal(2, BigDecimal.valueOf(producto.getPrecio()));
                    ps.setInt(3, producto.getStock());
                    ps.setInt(4, producto.getCategoriaId());
                    ps.addBatch();
                }

                int[] resultados = ps.executeBatch();
                conn.commit();
                return resultados.length;
            } catch (SQLException e) {
                try {
                    conn.rollback();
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

    @Override
    public int aplicarDescuentoCategoria(int categoriaId, double porcentaje) throws SQLException {
        String sql = "{call aplicar_descuento_categoria(?, ?, ?)}";

        try (Connection conn = ConexionDB.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setInt(1, categoriaId);
            cs.setBigDecimal(2, BigDecimal.valueOf(porcentaje));
            cs.registerOutParameter(3, Types.INTEGER);
            cs.execute();

            return cs.getInt(3);
        }
    }

    @Override
    public Map<Integer, String> listarCategorias() throws SQLException {
        String sql = "SELECT id, nombre FROM categorias ORDER BY id";
        Map<Integer, String> categorias = new LinkedHashMap<>();

        try (Connection conn = ConexionDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                categorias.put(rs.getInt("id"), rs.getString("nombre"));
            }
        }
        return categorias;
    }

    private Producto mapearProducto(ResultSet rs) throws SQLException {
        return new Producto(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getBigDecimal("precio").doubleValue(),
                rs.getInt("stock"),
                rs.getInt("categoria_id"),
                rs.getString("categoria_nombre")
        );
    }
}
