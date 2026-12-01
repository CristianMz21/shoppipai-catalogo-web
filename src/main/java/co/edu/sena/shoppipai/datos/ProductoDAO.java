package co.edu.sena.shoppipai.datos;

import co.edu.sena.shoppipai.modelo.Producto;

import java.io.Serializable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Acceso a datos de la tabla {@code producto}.
 *
 * <p>Todas las sentencias usan {@link PreparedStatement} para evitar inyección SQL
 * y los recursos se cierran con {@code try-with-resources}. El DAO no conoce
 * peticiones HTTP: recibe y devuelve objetos {@link Producto}.</p>
 */
public class ProductoDAO implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final String SQL_LISTAR =
            "SELECT id, modelo, marca, precio, stock FROM producto ORDER BY id";
    private static final String SQL_BUSCAR =
            "SELECT id, modelo, marca, precio, stock FROM producto WHERE id = ?";
    private static final String SQL_INSERTAR =
            "INSERT INTO producto (modelo, marca, precio, stock) VALUES (?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE producto SET modelo = ?, marca = ?, precio = ?, stock = ? WHERE id = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM producto WHERE id = ?";

    /**
     * Recupera todos los productos ordenados por identificador.
     *
     * @return lista de productos; vacía si la tabla no tiene registros
     * @throws SQLException si falla la consulta
     */
    public List<Producto> listar() throws SQLException {
        List<Producto> productos = new ArrayList<>();
        try (Connection conexion = GestorConexion.abrir();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                productos.add(mapear(resultado));
            }
        }
        return productos;
    }

    /**
     * Busca un producto por su identificador.
     *
     * @param id identificador del producto
     * @return el producto encontrado, o {@link Optional#empty()} si no existe
     * @throws SQLException si falla la consulta
     */
    public Optional<Producto> buscarPorId(int id) throws SQLException {
        try (Connection conexion = GestorConexion.abrir();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR)) {
            sentencia.setInt(1, id);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? Optional.of(mapear(resultado)) : Optional.empty();
            }
        }
    }

    /**
     * Inserta un producto y devuelve la clave generada por MySQL.
     *
     * @param producto datos del producto; el identificador se ignora
     * @return cantidad de filas afectadas (1 si se insertó)
     * @throws SQLException si falla la inserción
     */
    public int insertar(Producto producto) throws SQLException {
        try (Connection conexion = GestorConexion.abrir();
             PreparedStatement sentencia = conexion.prepareStatement(
                     SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, producto.getModelo());
            sentencia.setString(2, producto.getMarca());
            sentencia.setBigDecimal(3, producto.getPrecio());
            sentencia.setInt(4, producto.getStock());
            int filas = sentencia.executeUpdate();
            if (filas == 1) {
                try (ResultSet claves = sentencia.getGeneratedKeys()) {
                    if (claves.next()) {
                        producto.setId(claves.getInt(1));
                    }
                }
            }
            return filas;
        }
    }

    /**
     * Actualiza un producto existente.
     *
     * @param producto datos nuevos; el identificador selecciona la fila
     * @return cantidad de filas afectadas (1 si se actualizó)
     * @throws SQLException si falla la actualización
     */
    public int actualizar(Producto producto) throws SQLException {
        try (Connection conexion = GestorConexion.abrir();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR)) {
            sentencia.setString(1, producto.getModelo());
            sentencia.setString(2, producto.getMarca());
            sentencia.setBigDecimal(3, producto.getPrecio());
            sentencia.setInt(4, producto.getStock());
            sentencia.setInt(5, producto.getId());
            return sentencia.executeUpdate();
        }
    }

    /**
     * Elimina un producto por su identificador.
     *
     * @param id identificador del producto
     * @return cantidad de filas afectadas (1 si se eliminó)
     * @throws SQLException si falla la eliminación
     */
    public int eliminar(int id) throws SQLException {
        try (Connection conexion = GestorConexion.abrir();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {
            sentencia.setInt(1, id);
            return sentencia.executeUpdate();
        }
    }

    private Producto mapear(ResultSet resultado) throws SQLException {
        return new Producto(
                resultado.getInt("id"),
                resultado.getString("modelo"),
                resultado.getString("marca"),
                resultado.getBigDecimal("precio"),
                resultado.getInt("stock"));
    }
}
