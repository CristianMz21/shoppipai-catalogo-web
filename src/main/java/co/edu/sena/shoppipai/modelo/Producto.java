package co.edu.sena.shoppipai.modelo;

import java.math.BigDecimal;

/**
 * Representa un producto del catálogo de Shoppipai.
 *
 * <p>Es un objeto de transferencia simple: no contiene lógica de persistencia ni
 * referencias a la base de datos, de modo que la capa de datos y la capa web
 * trabajan sobre el mismo contrato.</p>
 */
public class Producto {

    private int id;
    private String modelo;
    private String marca;
    private BigDecimal precio;
    private int stock;

    /** Crea un producto vacío, utilizado por el formulario de registro. */
    public Producto() {
    }

    /**
     * Crea un producto con todos sus atributos.
     *
     * @param id     identificador asignado por la base de datos
     * @param modelo nombre comercial del producto
     * @param marca  marca del producto
     * @param precio precio unitario en pesos colombianos
     * @param stock  unidades disponibles
     */
    public Producto(int id, String modelo, String marca, BigDecimal precio, int stock) {
        this.id = id;
        this.modelo = modelo;
        this.marca = marca;
        this.precio = precio;
        this.stock = stock;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    @Override
    public String toString() {
        return "Producto{id=" + id + ", modelo='" + modelo + "', marca='" + marca
                + "', precio=" + precio + ", stock=" + stock + '}';
    }
}
