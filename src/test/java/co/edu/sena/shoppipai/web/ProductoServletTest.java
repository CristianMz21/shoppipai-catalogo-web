package co.edu.sena.shoppipai.web;

import co.edu.sena.shoppipai.datos.ProductoDAO;
import co.edu.sena.shoppipai.modelo.Producto;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductoServletTest {

    private static final String VISTA_BITACORA = "/WEB-INF/vistas/bitacora.jsp";

    private HttpServletRequest peticion;
    private HttpServletResponse respuesta;
    private RequestDispatcher despachador;
    private ProductoDAO dao;
    private ProductoServlet servlet;

    @BeforeEach
    void preparar() {
        peticion = mock(HttpServletRequest.class);
        respuesta = mock(HttpServletResponse.class);
        despachador = mock(RequestDispatcher.class);
        dao = mock(ProductoDAO.class);
        servlet = new ProductoServlet(dao);

        when(peticion.getContextPath()).thenReturn("/app");
        when(peticion.getRequestDispatcher(anyString())).thenReturn(despachador);
        when(peticion.getMethod()).thenReturn("GET");
        when(peticion.getRequestURI()).thenReturn("/app/productos");
    }

    @Test
    void listarPublicaLosProductosYReenviaALaVista() throws Exception {
        List<Producto> productos = List.of(producto(1, "Runner Lite 24"));
        when(dao.listar()).thenReturn(productos);

        servlet.doGet(peticion, respuesta);

        verify(peticion).setAttribute("productos", productos);
        verify(despachador).forward(peticion, respuesta);
    }

    @Test
    void nuevoReenviaElFormularioVacioEnModoCreacion() throws Exception {
        when(peticion.getParameter("accion")).thenReturn("nuevo");

        servlet.doGet(peticion, respuesta);

        ArgumentCaptor<String> claveProducto = ArgumentCaptor.forClass(String.class);
        verify(peticion).setAttribute(claveProducto.capture(), any(Producto.class));
        assertEquals("producto", claveProducto.getValue());
        verify(peticion).setAttribute("modo", "crear");
        verify(peticion).setAttribute("errores", List.of());
        verify(despachador).forward(peticion, respuesta);
    }

    @Test
    void editarConIdentificadorValidoReenviaElFormularioDiligenciado() throws Exception {
        Producto producto = producto(7, "Urban Flex 27");
        when(peticion.getParameter("accion")).thenReturn("editar");
        when(peticion.getParameter("id")).thenReturn("7");
        when(dao.buscarPorId(7)).thenReturn(Optional.of(producto));

        servlet.doGet(peticion, respuesta);

        verify(peticion).setAttribute("producto", producto);
        verify(peticion).setAttribute("modo", "actualizar");
        verify(despachador).forward(peticion, respuesta);
    }

    @Test
    void editarConIdentificadorInvalidoRedirigeSinConsultarElDao() throws Exception {
        when(peticion.getParameter("accion")).thenReturn("editar");
        when(peticion.getParameter("id")).thenReturn("abc");

        servlet.doGet(peticion, respuesta);

        verify(respuesta).sendRedirect("/app/productos?aviso=no_encontrado");
        verify(dao, never()).buscarPorId(anyInt());
    }

    @Test
    void editarUnProductoInexistenteRedirigeAlCatalogo() throws Exception {
        when(peticion.getParameter("accion")).thenReturn("editar");
        when(peticion.getParameter("id")).thenReturn("7");
        when(dao.buscarPorId(7)).thenReturn(Optional.empty());

        servlet.doGet(peticion, respuesta);

        verify(respuesta).sendRedirect("/app/productos?aviso=no_encontrado");
    }

    @Test
    void bitacoraReenviaALaVistaDeRegistros() throws Exception {
        when(peticion.getParameter("accion")).thenReturn("bitacora");

        servlet.doGet(peticion, respuesta);

        verify(peticion).getRequestDispatcher(VISTA_BITACORA);
        verify(despachador).forward(peticion, respuesta);
    }

    @Test
    void unaAccionGetDesconocidaRespondeError400() throws Exception {
        when(peticion.getParameter("accion")).thenReturn("desconocida");

        servlet.doGet(peticion, respuesta);

        verify(respuesta).sendError(eq(400), contains("Acción GET no reconocida"));
    }

    @Test
    void unErrorSqlEnLaConsultaRespondeError500() throws Exception {
        when(dao.listar()).thenThrow(new SQLException("sin conexión"));

        servlet.doGet(peticion, respuesta);

        verify(respuesta).sendError(eq(500), contains("No fue posible procesar"));
    }

    @Test
    void unErrorAlReenviarLaVistaRespondeError500() throws Exception {
        when(dao.listar()).thenReturn(List.of());
        doThrow(new ServletException("fallo de forward"))
                .when(despachador).forward(peticion, respuesta);

        servlet.doGet(peticion, respuesta);

        verify(respuesta).sendError(eq(500), contains("No fue posible procesar"));
    }

    @Test
    void noIntentaEscribirSiLaRespuestaYaFueConfirmada() throws Exception {
        when(dao.listar()).thenThrow(new SQLException("sin conexión"));
        when(respuesta.isCommitted()).thenReturn(true);

        servlet.doGet(peticion, respuesta);

        verify(respuesta, never()).sendError(anyInt(), anyString());
    }

    @Test
    void crearUnProductoValidoRedirigeConAvisoDeCreado() throws Exception {
        prepararCreacion("Urban Flex 27", "Shoppipai", "154900", "12");
        when(dao.insertar(any(Producto.class))).thenReturn(1);

        servlet.doPost(peticion, respuesta);

        ArgumentCaptor<Producto> captor = ArgumentCaptor.forClass(Producto.class);
        verify(dao).insertar(captor.capture());
        Producto producto = captor.getValue();
        assertEquals(0, producto.getId());
        assertEquals("Urban Flex 27", producto.getModelo());
        assertEquals("Shoppipai", producto.getMarca());
        assertEquals(0, new BigDecimal("154900").compareTo(producto.getPrecio()));
        assertEquals(12, producto.getStock());
        verify(respuesta).sendRedirect("/app/productos?aviso=creado");
    }

    @Test
    void crearConDatosInvalidosVuelveAlFormularioSinInsertar() throws Exception {
        when(peticion.getParameter("accion")).thenReturn("crear");
        when(peticion.getParameter("modelo")).thenReturn("   ");
        when(peticion.getParameter("marca")).thenReturn(null);
        when(peticion.getParameter("precio")).thenReturn("abc");
        when(peticion.getParameter("stock")).thenReturn("-5");

        servlet.doPost(peticion, respuesta);

        verify(dao, never()).insertar(any(Producto.class));
        ArgumentCaptor<String> clave = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<List<String>> captor = argumentoDeErrores();
        verify(peticion).setAttribute(clave.capture(), captor.capture());
        assertEquals("errores", clave.getValue());
        assertEquals(4, captor.getValue().size());
        assertTrue(captor.getValue().contains("El modelo es obligatorio."));
        assertTrue(captor.getValue().contains("La marca es obligatoria."));
        assertTrue(captor.getValue().contains(
                "El precio debe ser un número válido, por ejemplo 189900."));
        assertTrue(captor.getValue().contains(
                "El stock debe ser un número entero mayor o igual a cero."));
        verify(despachador).forward(peticion, respuesta);
    }

    @Test
    void actualizarUnProductoValidoRedirigeConAvisoDeActualizado() throws Exception {
        prepararActualizacion("4", "154900", "12");
        when(dao.actualizar(any(Producto.class))).thenReturn(1);

        servlet.doPost(peticion, respuesta);

        ArgumentCaptor<Producto> captor = ArgumentCaptor.forClass(Producto.class);
        verify(dao).actualizar(captor.capture());
        assertEquals(4, captor.getValue().getId());
        verify(respuesta).sendRedirect("/app/productos?aviso=actualizado");
    }

    @Test
    void actualizarSinIdentificadorVuelveAlFormularioConError() throws Exception {
        prepararActualizacion("0", "154900", "12");

        servlet.doPost(peticion, respuesta);

        verify(dao, never()).actualizar(any(Producto.class));
        ArgumentCaptor<String> clave = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<List<String>> captor = argumentoDeErrores();
        verify(peticion).setAttribute(clave.capture(), captor.capture());
        assertEquals("errores", clave.getValue());
        assertTrue(captor.getValue().contains(
                "No se indicó el producto que se desea actualizar."));
        verify(despachador).forward(peticion, respuesta);
    }

    @Test
    void actualizarUnProductoInexistenteVuelveAlFormularioConError() throws Exception {
        prepararActualizacion("4", "154900", "12");
        when(dao.actualizar(any(Producto.class))).thenReturn(0);

        servlet.doPost(peticion, respuesta);

        ArgumentCaptor<String> clave = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<List<String>> captor = argumentoDeErrores();
        verify(peticion).setAttribute(clave.capture(), captor.capture());
        assertEquals("errores", clave.getValue());
        assertTrue(captor.getValue().contains("No se encontró el producto solicitado."));
        verify(despachador).forward(peticion, respuesta);
    }

    @Test
    void eliminarUnProductoExistenteRedirigeConAvisoDeEliminado() throws Exception {
        when(peticion.getParameter("accion")).thenReturn("eliminar");
        when(peticion.getParameter("id")).thenReturn("3");
        when(dao.eliminar(3)).thenReturn(1);

        servlet.doPost(peticion, respuesta);

        verify(respuesta).sendRedirect("/app/productos?aviso=eliminado");
    }

    @Test
    void eliminarUnProductoInexistenteRedirigeConAvisoNoEncontrado() throws Exception {
        when(peticion.getParameter("accion")).thenReturn("eliminar");
        when(peticion.getParameter("id")).thenReturn("3");
        when(dao.eliminar(3)).thenReturn(0);

        servlet.doPost(peticion, respuesta);

        verify(respuesta).sendRedirect("/app/productos?aviso=no_encontrado");
    }

    @Test
    void eliminarConIdentificadorInvalidoRedirigeSinConsultarElDao() throws Exception {
        when(peticion.getParameter("accion")).thenReturn("eliminar");
        when(peticion.getParameter("id")).thenReturn("x");

        servlet.doPost(peticion, respuesta);

        verify(respuesta).sendRedirect("/app/productos?aviso=no_encontrado");
        verify(dao, never()).eliminar(anyInt());
    }

    @Test
    void unaAccionPostDesconocidaRespondeError400() throws Exception {
        when(peticion.getParameter("accion")).thenReturn("desconocida");

        servlet.doPost(peticion, respuesta);

        verify(respuesta).sendError(eq(400), contains("Acción POST no reconocida"));
    }

    @Test
    void unErrorSqlAlGuardarRespondeError500() throws Exception {
        prepararCreacion("Urban Flex 27", "Shoppipai", "154900", "12");
        when(dao.insertar(any(Producto.class))).thenThrow(new SQLException("sin conexión"));

        servlet.doPost(peticion, respuesta);

        verify(respuesta).sendError(eq(500), contains("No fue posible procesar"));
    }

    @Test
    void unErrorDeEscrituraAlRedirigirRespondeError500() throws Exception {
        prepararCreacion("Urban Flex 27", "Shoppipai", "154900", "12");
        when(dao.insertar(any(Producto.class))).thenReturn(1);
        doThrow(new IOException("fallo de escritura"))
                .when(respuesta).sendRedirect(anyString());

        servlet.doPost(peticion, respuesta);

        verify(respuesta).sendError(eq(500), contains("No fue posible procesar"));
    }

    @SuppressWarnings("unchecked")
    private ArgumentCaptor<List<String>> argumentoDeErrores() {
        return ArgumentCaptor.forClass(List.class);
    }

    private void prepararCreacion(String modelo, String marca, String precio, String stock) {
        when(peticion.getParameter("accion")).thenReturn("crear");
        when(peticion.getParameter("modelo")).thenReturn(modelo);
        when(peticion.getParameter("marca")).thenReturn(marca);
        when(peticion.getParameter("precio")).thenReturn(precio);
        when(peticion.getParameter("stock")).thenReturn(stock);
    }

    private void prepararActualizacion(String id, String precio, String stock) {
        when(peticion.getParameter("accion")).thenReturn("actualizar");
        when(peticion.getParameter("id")).thenReturn(id);
        when(peticion.getParameter("modelo")).thenReturn("Urban Flex 27");
        when(peticion.getParameter("marca")).thenReturn("Shoppipai");
        when(peticion.getParameter("precio")).thenReturn(precio);
        when(peticion.getParameter("stock")).thenReturn(stock);
    }

    private Producto producto(int id, String modelo) {
        return new Producto(id, modelo, "Shoppipai", new BigDecimal("189900.00"), 35);
    }
}
