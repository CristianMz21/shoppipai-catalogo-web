package co.edu.sena.shoppipai.web;

import co.edu.sena.shoppipai.datos.ProductoDAO;
import co.edu.sena.shoppipai.modelo.Producto;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controlador del catálogo de productos de Shoppipai.
 *
 * <p>Atiende las peticiones GET de consulta y las peticiones POST de creación,
 * actualización y eliminación. Después de un POST exitoso redirige con el patrón
 * Post/Redirect/Get para evitar envíos duplicados.</p>
 */
public class ProductoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger REGISTRO = Logger.getLogger(ProductoServlet.class.getName());

    private static final String ACCION_CREAR = "crear";
    private static final String ACCION_ACTUALIZAR = "actualizar";
    private static final String RUTA_NO_ENCONTRADO = "/productos?aviso=no_encontrado";
    private static final String VISTA_LISTA = "/WEB-INF/vistas/lista.jsp";
    private static final String VISTA_FORMULARIO = "/WEB-INF/vistas/formulario.jsp";
    private static final String VISTA_BITACORA = "/WEB-INF/vistas/bitacora.jsp";

    private final ProductoDAO productoDAO;

    /** Constructor requerido por el contenedor de servlets. */
    public ProductoServlet() {
        this(new ProductoDAO());
    }

    /**
     * Constructor para pruebas: permite sustituir la capa de datos.
     *
     * @param productoDAO DAO que atenderá las operaciones de persistencia
     */
    ProductoServlet(ProductoDAO productoDAO) {
        this.productoDAO = productoDAO;
    }

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta) {
        String accion = Optional.ofNullable(peticion.getParameter("accion")).orElse("listar");
        try {
            switch (accion) {
                case "listar" -> listar(peticion, respuesta);
                case "nuevo" -> mostrarFormulario(peticion, respuesta, new Producto(), ACCION_CREAR, List.of());
                case "editar" -> mostrarEdicion(peticion, respuesta);
                case "bitacora" -> peticion.getRequestDispatcher(VISTA_BITACORA).forward(peticion, respuesta);
                default -> respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "Acción GET no reconocida: " + accion);
            }
        } catch (SQLException | ServletException | IOException excepcion) {
            manejarError(peticion, respuesta, excepcion);
        }
    }

    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta) {
        String accion = Optional.ofNullable(peticion.getParameter("accion")).orElse("");
        try {
            switch (accion) {
                case ACCION_CREAR -> guardar(peticion, respuesta, true);
                case ACCION_ACTUALIZAR -> guardar(peticion, respuesta, false);
                case "eliminar" -> eliminar(peticion, respuesta);
                default -> respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "Acción POST no reconocida: " + accion);
            }
        } catch (SQLException | ServletException | IOException excepcion) {
            manejarError(peticion, respuesta, excepcion);
        }
    }

    private void manejarError(HttpServletRequest peticion, HttpServletResponse respuesta,
                              Exception excepcion) {
        REGISTRO.log(Level.SEVERE, excepcion,
                () -> "Error al procesar " + peticion.getMethod() + " " + peticion.getRequestURI());
        if (respuesta.isCommitted()) {
            return;
        }
        try {
            respuesta.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "No fue posible procesar la solicitud.");
        } catch (IOException excepcionRespuesta) {
            REGISTRO.log(Level.SEVERE, "No se pudo enviar la respuesta de error.", excepcionRespuesta);
        }
    }

    private void listar(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws SQLException, ServletException, IOException {
        peticion.setAttribute("productos", productoDAO.listar());
        peticion.getRequestDispatcher(VISTA_LISTA).forward(peticion, respuesta);
    }

    private void mostrarEdicion(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws SQLException, ServletException, IOException {
        int id = parsearEntero(peticion.getParameter("id"), -1);
        if (id <= 0) {
            respuesta.sendRedirect(peticion.getContextPath() + RUTA_NO_ENCONTRADO);
            return;
        }
        Optional<Producto> producto = productoDAO.buscarPorId(id);
        if (producto.isEmpty()) {
            respuesta.sendRedirect(peticion.getContextPath() + RUTA_NO_ENCONTRADO);
            return;
        }
        mostrarFormulario(peticion, respuesta, producto.get(), ACCION_ACTUALIZAR, List.of());
    }

    private void guardar(HttpServletRequest peticion, HttpServletResponse respuesta, boolean creacion)
            throws SQLException, ServletException, IOException {
        List<String> errores = new ArrayList<>();
        Producto producto = leerProducto(peticion, errores);
        if (creacion) {
            producto.setId(0);
        } else if (producto.getId() <= 0) {
            errores.add("No se indicó el producto que se desea actualizar.");
        }

        if (errores.isEmpty()) {
            int filas = creacion ? productoDAO.insertar(producto) : productoDAO.actualizar(producto);
            if (filas == 1) {
                String aviso = creacion ? "creado" : "actualizado";
                respuesta.sendRedirect(peticion.getContextPath() + "/productos?aviso=" + aviso);
                return;
            }
            errores.add("No se encontró el producto solicitado.");
        }
        mostrarFormulario(peticion, respuesta, producto,
                creacion ? ACCION_CREAR : ACCION_ACTUALIZAR, errores);
    }

    private void eliminar(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws SQLException, IOException {
        int id = parsearEntero(peticion.getParameter("id"), -1);
        if (id <= 0) {
            respuesta.sendRedirect(peticion.getContextPath() + RUTA_NO_ENCONTRADO);
            return;
        }
        int filas = productoDAO.eliminar(id);
        String aviso = filas == 1 ? "eliminado" : "no_encontrado";
        respuesta.sendRedirect(peticion.getContextPath() + "/productos?aviso=" + aviso);
    }

    private void mostrarFormulario(HttpServletRequest peticion, HttpServletResponse respuesta,
                                   Producto producto, String modo, List<String> errores)
            throws ServletException, IOException {
        peticion.setAttribute("producto", producto);
        peticion.setAttribute("modo", modo);
        peticion.setAttribute("errores", errores);
        peticion.getRequestDispatcher(VISTA_FORMULARIO).forward(peticion, respuesta);
    }

    private Producto leerProducto(HttpServletRequest peticion, List<String> errores) {
        Producto producto = new Producto();
        producto.setId(parsearEntero(peticion.getParameter("id"), 0));
        producto.setModelo(limpiar(peticion.getParameter("modelo")));
        producto.setMarca(limpiar(peticion.getParameter("marca")));

        if (producto.getModelo().isEmpty()) {
            errores.add("El modelo es obligatorio.");
        }
        if (producto.getMarca().isEmpty()) {
            errores.add("La marca es obligatoria.");
        }

        String precio = limpiar(peticion.getParameter("precio"));
        if (precio.isEmpty()) {
            errores.add("El precio es obligatorio.");
        } else {
            try {
                BigDecimal valor = new BigDecimal(precio);
                if (valor.signum() <= 0) {
                    errores.add("El precio debe ser mayor que cero.");
                } else {
                    producto.setPrecio(valor);
                }
            } catch (NumberFormatException excepcion) {
                errores.add("El precio debe ser un número válido, por ejemplo 189900.");
            }
        }

        int stock = parsearEntero(peticion.getParameter("stock"), -1);
        if (stock < 0) {
            errores.add("El stock debe ser un número entero mayor o igual a cero.");
        } else {
            producto.setStock(stock);
        }
        return producto;
    }

    private String limpiar(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private int parsearEntero(String valor, int porDefecto) {
        try {
            return Integer.parseInt(limpiar(valor));
        } catch (NumberFormatException excepcion) {
            return porDefecto;
        }
    }
}
