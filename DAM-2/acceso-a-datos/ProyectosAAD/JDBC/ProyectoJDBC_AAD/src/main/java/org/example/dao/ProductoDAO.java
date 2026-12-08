package org.example.dao;

import org.example.exception.StockInsuficienteException;
import org.example.model.Producto;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public interface ProductoDAO {

    int crear(Producto producto) throws SQLException;

    Producto obtenerPorId(int id) throws SQLException;

    List<Producto> listarTodos() throws SQLException;

    boolean actualizar(Producto producto) throws SQLException;

    boolean eliminar(int id) throws SQLException;

    List<Producto> buscarPorNombre(String texto) throws SQLException;

    void registrarVenta(int productoId, int cantidad) throws StockInsuficienteException, SQLException;

    int importarMasivo(List<Producto> productos) throws SQLException;

    int aplicarDescuentoCategoria(int categoriaId, double porcentaje) throws SQLException;

    Map<Integer, String> listarCategorias() throws SQLException;
}
