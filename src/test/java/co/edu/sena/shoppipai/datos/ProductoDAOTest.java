package co.edu.sena.shoppipai.datos;

import co.edu.sena.shoppipai.modelo.Producto;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductoDAOTest {

    static final String URL_PRUEBAS =
            "jdbc:h2:mem:shoppipai;MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE";
    static final String USUARIO_PRUEBAS = "sa";
    static final String CLAVE_PRUEBAS = "";

    private final ProductoDAO dao = new ProductoDAO();

    static {
        System.setProperty("shoppipai.db.url", URL_PRUEBAS);
        System.setProperty("shoppipai.db.user", USUARIO_PRUEBAS);
        System.setProperty("shoppipai.db.password", CLAVE_PRUEBAS);
    }

    @BeforeAll
    static void crearEsquema() throws SQLException {
        try (Connection conexion = DriverManager.getConnection(URL_PRUEBAS, USUARIO_PRUEBAS, CLAVE_PRUEBAS);
             Statement sentencia = conexion.createStatement()) {
            sentencia.execute("DROP TABLE IF EXISTS producto");
            sentencia.execute("""
                    CREATE TABLE producto (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        modelo VARCHAR(60) NOT NULL,
                        marca VARCHAR(40) NOT NULL,
                        precio DECIMAL(9, 2) NOT NULL,
                        stock SMALLINT NOT NULL DEFAULT 0
                    )
                    """);
        }
    }

    @BeforeEach
    void limpiarTabla() throws SQLException {
        try (Connection conexion = DriverManager.getConnection(URL_PRUEBAS, USUARIO_PRUEBAS, CLAVE_PRUEBAS);
             Statement sentencia = conexion.createStatement()) {
            sentencia.execute("DELETE FROM producto");
            sentencia.execute("ALTER TABLE producto ALTER COLUMN id RESTART WITH 1");
        }
    }

    @Test
    void listarSinRegistrosDevuelveListaVacia() throws SQLException {
        assertTrue(dao.listar().isEmpty());
    }

    @Test
    void insertarAsignaIdentificadorYGuardaLosDatos() throws SQLException {
        Producto producto = producto("Runner Lite 24", "189900.00", 35);

        int filas = dao.insertar(producto);

        assertEquals(1, filas);
        assertTrue(producto.getId() > 0);
        Optional<Producto> guardado = dao.buscarPorId(producto.getId());
        assertTrue(guardado.isPresent());
        assertEquals("Runner Lite 24", guardado.get().getModelo());
        assertEquals("Shoppipai", guardado.get().getMarca());
        assertEquals(0, new BigDecimal("189900.00").compareTo(guardado.get().getPrecio()));
        assertEquals(35, guardado.get().getStock());
    }

    @Test
    void listarDevuelveLosProductosOrdenadosPorIdentificador() throws SQLException {
        dao.insertar(producto("Runner Lite 24", "189900.00", 35));
        dao.insertar(producto("Classic Paseo", "129900.00", 75));

        List<Producto> productos = dao.listar();

        assertEquals(2, productos.size());
        assertTrue(productos.get(0).getId() < productos.get(1).getId());
        assertEquals("Runner Lite 24", productos.get(0).getModelo());
        assertEquals("Classic Paseo", productos.get(1).getModelo());
    }

    @Test
    void buscarPorIdInexistenteDevuelveVacio() throws SQLException {
        assertTrue(dao.buscarPorId(999).isEmpty());
    }

    @Test
    void actualizarModificaElProductoExistente() throws SQLException {
        Producto producto = producto("Runner Lite 24", "189900.00", 35);
        dao.insertar(producto);
        producto.setPrecio(new BigDecimal("154900.00"));
        producto.setStock(12);

        int filas = dao.actualizar(producto);

        assertEquals(1, filas);
        Producto actualizado = dao.buscarPorId(producto.getId()).orElseThrow();
        assertEquals(0, new BigDecimal("154900.00").compareTo(actualizado.getPrecio()));
        assertEquals(12, actualizado.getStock());
    }

    @Test
    void actualizarUnProductoInexistenteDevuelveCero() throws SQLException {
        Producto producto = producto("Fantasma", "1000.00", 1);
        producto.setId(999);

        assertEquals(0, dao.actualizar(producto));
    }

    @Test
    void eliminarBorraElProductoExistente() throws SQLException {
        Producto producto = producto("Trail Andes", "239900.00", 25);
        dao.insertar(producto);

        assertEquals(1, dao.eliminar(producto.getId()));
        assertTrue(dao.buscarPorId(producto.getId()).isEmpty());
    }

    @Test
    void eliminarUnProductoInexistenteDevuelveCero() throws SQLException {
        assertEquals(0, dao.eliminar(999));
    }

    private Producto producto(String modelo, String precio, int stock) {
        return new Producto(0, modelo, "Shoppipai", new BigDecimal(precio), stock);
    }
}
