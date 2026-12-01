package co.edu.sena.shoppipai.modelo;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ProductoTest {

    @Test
    void constructorVacioDejaLosValoresPorDefecto() {
        Producto producto = new Producto();

        assertEquals(0, producto.getId());
        assertNull(producto.getModelo());
        assertNull(producto.getMarca());
        assertNull(producto.getPrecio());
        assertEquals(0, producto.getStock());
    }

    @Test
    void constructorCompletoAsignaTodosLosCampos() {
        BigDecimal precio = new BigDecimal("189900.00");

        Producto producto = new Producto(7, "Runner Lite 24", "Shoppipai", precio, 35);

        assertEquals(7, producto.getId());
        assertEquals("Runner Lite 24", producto.getModelo());
        assertEquals("Shoppipai", producto.getMarca());
        assertEquals(precio, producto.getPrecio());
        assertEquals(35, producto.getStock());
    }

    @Test
    void losSettersActualizanTodosLosCampos() {
        Producto producto = new Producto();
        BigDecimal precio = new BigDecimal("129900.00");

        producto.setId(3);
        producto.setModelo("Classic Paseo");
        producto.setMarca("Shoppipai");
        producto.setPrecio(precio);
        producto.setStock(75);

        assertEquals(3, producto.getId());
        assertEquals("Classic Paseo", producto.getModelo());
        assertEquals("Shoppipai", producto.getMarca());
        assertEquals(precio, producto.getPrecio());
        assertEquals(75, producto.getStock());
    }

    @Test
    void toStringIncluyeLosDatosDelProducto() {
        Producto producto = new Producto(1, "Trail Andes", "Shoppipai",
                new BigDecimal("239900.00"), 25);

        String texto = producto.toString();

        assertEquals("Producto{id=1, modelo='Trail Andes', marca='Shoppipai', "
                + "precio=239900.00, stock=25}", texto);
    }
}
