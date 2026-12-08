package org.example;

import org.example.dao.ProductoDAO;
import org.example.dao.ProductoDAOImpl;
import org.example.exception.StockInsuficienteException;
import org.example.model.Producto;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class AppTienda {

    private final ProductoDAO productoDAO;
    private final Scanner scanner;

    public AppTienda(ProductoDAO productoDAO) {
        this.productoDAO = productoDAO;
        this.scanner = new Scanner(System.in);
    }

    public static void main(String[] args) {
        ProductoDAO dao = new ProductoDAOImpl();
        AppTienda app = new AppTienda(dao);
        app.iniciar();
    }

    public void iniciar() {
        int opcion;
        do {
            mostrarMenu();
            opcion = leerEntero("Elige una opción: ");
            procesarOpcion(opcion);
        } while (opcion != 0);

        System.out.println("Saliendo de la aplicación. ¡Hasta pronto!");
        scanner.close();
    }

    private void mostrarMenu() {
        System.out.println("\n================ GESTIÓN DE TIENDA (JDBC) ================");
        System.out.println("1. Listar todos los productos");
        System.out.println("2. Buscar producto por ID");
        System.out.println("3. Buscar productos por nombre");
        System.out.println("4. Crear nuevo producto");
        System.out.println("5. Actualizar producto");
        System.out.println("6. Eliminar producto");
        System.out.println("7. Registrar venta (transaccional)");
        System.out.println("8. Importación masiva de 50 productos (Batch)");
        System.out.println("9. Aplicar descuento a categoría (Procedimiento)");
        System.out.println("0. Salir");
        System.out.println("==========================================================");
    }

    private void procesarOpcion(int opcion) {
        try {
            switch (opcion) {
                case 1 -> listarProductos();
                case 2 -> buscarPorId();
                case 3 -> buscarPorNombre();
                case 4 -> crearProducto();
                case 5 -> actualizarProducto();
                case 6 -> eliminarProducto();
                case 7 -> registrarVenta();
                case 8 -> importarLote();
                case 9 -> aplicarDescuento();
                case 0 -> { }
                default -> System.out.println("Opción no válida. Elige entre 0 y 9.");
            }
        } catch (SQLException e) {
            System.err.println("Error de base de datos: " + e.getMessage());
        }
    }

    private void listarProductos() throws SQLException {
        List<Producto> productos = productoDAO.listarTodos();
        if (productos.isEmpty()) {
            System.out.println("No hay productos registrados en el inventario.");
            return;
        }
        System.out.println("\nID | Producto | Categoría | Precio | Stock");
        System.out.println("-----------------------------------------------------------");
        for (Producto p : productos) {
            System.out.println(p);
        }
    }

    private void buscarPorId() throws SQLException {
        int id = leerEntero("Introduce el ID del producto: ");
        Producto producto = productoDAO.obtenerPorId(id);
        if (producto != null) {
            System.out.println("Producto encontrado -> " + producto);
        } else {
            System.out.println("No existe ningún producto con ID " + id + ".");
        }
    }

    private void buscarPorNombre() throws SQLException {
        System.out.print("Texto a buscar en el nombre: ");
        String texto = scanner.nextLine();
        List<Producto> resultados = productoDAO.buscarPorNombre(texto);
        if (resultados.isEmpty()) {
            System.out.println("No se encontraron productos que contengan \"" + texto + "\".");
            return;
        }
        for (Producto p : resultados) {
            System.out.println(p);
        }
    }

    private void crearProducto() throws SQLException {
        mostrarCategorias();
        System.out.print("Nombre del producto: ");
        String nombre = scanner.nextLine().trim();
        double precio = leerDouble("Precio: ");
        int stock = leerEntero("Stock inicial: ");
        int categoriaId = leerEntero("ID de categoría: ");

        Producto nuevo = new Producto(nombre, precio, stock, categoriaId);
        int idGenerado = productoDAO.crear(nuevo);
        if (idGenerado != -1) {
            System.out.println("Producto creado con éxito. ID asignado: " + idGenerado);
        } else {
            System.out.println("No se pudo crear el producto.");
        }
    }

    private void actualizarProducto() throws SQLException {
        int id = leerEntero("ID del producto a actualizar: ");
        Producto existente = productoDAO.obtenerPorId(id);
        if (existente == null) {
            System.out.println("No se encontró ningún producto con ID " + id + ".");
            return;
        }

        System.out.println("Producto actual: " + existente);
        mostrarCategorias();

        System.out.print("Nuevo nombre (Enter para mantener '" + existente.getNombre() + "'): ");
        String nombre = scanner.nextLine().trim();
        if (nombre.isEmpty()) {
            nombre = existente.getNombre();
        }

        double precio = leerDoubleOpcional(
                "Nuevo precio (Enter para mantener " + existente.getPrecio() + "): ",
                existente.getPrecio());
        int stock = leerEnteroOpcional(
                "Nuevo stock (Enter para mantener " + existente.getStock() + "): ",
                existente.getStock());
        int categoriaId = leerEnteroOpcional(
                "Nueva categoría ID (Enter para mantener " + existente.getCategoriaId() + "): ",
                existente.getCategoriaId());

        Producto actualizado = new Producto(id, nombre, precio, stock, categoriaId);
        if (productoDAO.actualizar(actualizado)) {
            System.out.println("Producto actualizado correctamente.");
        } else {
            System.out.println("No se pudo actualizar el producto.");
        }
    }

    private void eliminarProducto() throws SQLException {
        int id = leerEntero("ID del producto a eliminar: ");
        if (productoDAO.eliminar(id)) {
            System.out.println("Producto con ID " + id + " eliminado correctamente.");
        } else {
            System.out.println("No se encontró ningún producto con el ID " + id + ".");
        }
    }

    private void registrarVenta() throws SQLException {
        int productoId = leerEntero("ID del producto vendido: ");
        int cantidad = leerEntero("Cantidad vendida: ");
        try {
            productoDAO.registrarVenta(productoId, cantidad);
            System.out.println("Venta registrada y stock actualizado correctamente.");
        } catch (StockInsuficienteException e) {
            System.out.println("Venta cancelada (rollback): " + e.getMessage());
        }
    }

    private void importarLote() throws SQLException {
        List<Producto> lote = new ArrayList<>();
        for (int i = 1; i <= 50; i++) {
            int categoriaId = (i % 3) + 1;
            double precio = 10.0 + (i * 1.5);
            int stock = 5 + i;
            lote.add(new Producto("Producto Lote #" + i, precio, stock, categoriaId));
        }

        long inicio = System.nanoTime();
        int procesados = productoDAO.importarMasivo(lote);
        double ms = (System.nanoTime() - inicio) / 1_000_000.0;
        System.out.printf("Importados %d productos por lotes en %.2f ms.%n", procesados, ms);
    }

    private void aplicarDescuento() throws SQLException {
        mostrarCategorias();
        int categoriaId = leerEntero("ID de la categoría a rebajar: ");
        double porcentaje = leerDouble("Porcentaje de descuento (ej. 10): ");
        int actualizados = productoDAO.aplicarDescuentoCategoria(categoriaId, porcentaje);
        System.out.println("Total de productos rebajados: " + actualizados);
    }

    private void mostrarCategorias() throws SQLException {
        Map<Integer, String> categorias = productoDAO.listarCategorias();
        System.out.println("Categorías disponibles:");
        categorias.forEach((id, nombre) -> System.out.println("  " + id + " -> " + nombre));
    }

    private int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine().trim();
            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Introduce un número entero válido.");
            }
        }
    }

    private int leerEnteroOpcional(String mensaje, int valorActual) {
        while (true) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine().trim();
            if (entrada.isEmpty()) {
                return valorActual;
            }
            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Introduce un número entero válido o pulsa Enter.");
            }
        }
    }

    private double leerDouble(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine().trim().replace(',', '.');
            try {
                return Double.parseDouble(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Introduce un número decimal válido.");
            }
        }
    }

    private double leerDoubleOpcional(String mensaje, double valorActual) {
        while (true) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine().trim().replace(',', '.');
            if (entrada.isEmpty()) {
                return valorActual;
            }
            try {
                return Double.parseDouble(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Introduce un número decimal válido o pulsa Enter.");
            }
        }
    }
}
