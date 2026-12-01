package co.edu.sena.shoppipai.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FiltroBitacoraTest {

    private FiltroBitacora filtro;
    private HttpServletRequest solicitud;
    private HttpServletResponse respuesta;
    private FilterChain cadena;
    private ServletContext contexto;
    private Deque<RegistroPeticion> bitacora;

    @BeforeEach
    void preparar() throws Exception {
        filtro = new FiltroBitacora();
        solicitud = mock(HttpServletRequest.class);
        respuesta = mock(HttpServletResponse.class);
        cadena = mock(FilterChain.class);
        contexto = mock(ServletContext.class);
        bitacora = new ArrayDeque<>();

        when(solicitud.getRequestURI()).thenReturn("/app/productos");
        when(solicitud.getContextPath()).thenReturn("/app");
        when(solicitud.getServletContext()).thenReturn(contexto);
        when(solicitud.getMethod()).thenReturn("GET");
        when(solicitud.getQueryString()).thenReturn("accion=listar");
        when(respuesta.getStatus()).thenReturn(200);
        when(contexto.getAttribute(FiltroBitacora.ATRIBUTO)).thenReturn(bitacora);
    }

    @Test
    void initPublicaLaBitacoraEnElContexto() {
        FilterConfig config = mock(FilterConfig.class);
        when(config.getServletContext()).thenReturn(contexto);

        filtro.init(config);

        verify(contexto).setAttribute(eq(FiltroBitacora.ATRIBUTO), any(Deque.class));
    }

    @Test
    void registraUnaPeticionGetConSuRutaParametrosYEstado() throws Exception {
        filtro.doFilter(solicitud, respuesta, cadena);

        assertEquals(1, bitacora.size());
        RegistroPeticion registro = bitacora.peekFirst();
        assertEquals("GET", registro.getMetodo());
        assertEquals("/productos", registro.getRuta());
        assertEquals("accion=listar", registro.getParametros());
        assertEquals(200, registro.getEstado());
        assertTrue(registro.getMilisegundos() >= 0);
    }

    @Test
    void noRegistraLosRecursosEstaticos() throws Exception {
        when(solicitud.getRequestURI()).thenReturn("/app/css/estilos.css");

        filtro.doFilter(solicitud, respuesta, cadena);

        assertTrue(bitacora.isEmpty());
    }

    @Test
    void noFallaSiElContextoNoTieneBitacora() throws Exception {
        when(contexto.getAttribute(FiltroBitacora.ATRIBUTO)).thenReturn(null);

        assertDoesNotThrow(() -> filtro.doFilter(solicitud, respuesta, cadena));
    }

    @Test
    void describeLosParametrosDelCuerpoCuandoNoHayCadenaDeConsulta() throws Exception {
        when(solicitud.getQueryString()).thenReturn(null);
        Map<String, String[]> parametros = new LinkedHashMap<>();
        parametros.put("accion", new String[]{"crear"});
        parametros.put("modelo", new String[]{"Runner Lite 24"});
        when(solicitud.getParameterMap()).thenReturn(parametros);

        filtro.doFilter(solicitud, respuesta, cadena);

        assertEquals("accion=crear&modelo=Runner Lite 24", bitacora.peekFirst().getParametros());
    }

    @Test
    void usaGuionCuandoNoHayParametros() throws Exception {
        when(solicitud.getQueryString()).thenReturn(null);
        when(solicitud.getParameterMap()).thenReturn(new LinkedHashMap<>());

        filtro.doFilter(solicitud, respuesta, cadena);

        assertEquals("—", bitacora.peekFirst().getParametros());
    }

    @Test
    void conservaSoloLosUltimosTreintaRegistros() throws Exception {
        for (int i = 0; i < 30; i++) {
            bitacora.addFirst(new RegistroPeticion("10:00:00", "GET", "/anterior", "—", 200, 1L));
        }

        filtro.doFilter(solicitud, respuesta, cadena);

        assertEquals(30, bitacora.size());
        assertEquals("/productos", bitacora.peekFirst().getRuta());
    }

    @Test
    void destroyNoLiberaRecursosDelContexto() {
        assertDoesNotThrow(filtro::destroy);
    }
}
