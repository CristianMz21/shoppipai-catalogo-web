package co.edu.sena.shoppipai.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class FiltroCodificacionTest {

    private final FiltroCodificacion filtro = new FiltroCodificacion();

    @Test
    void fuerzaUtf8EnPeticionYRespuestaYDelegaLaCadena() throws Exception {
        ServletRequest peticion = mock(ServletRequest.class);
        ServletResponse respuesta = mock(ServletResponse.class);
        FilterChain cadena = mock(FilterChain.class);

        filtro.doFilter(peticion, respuesta, cadena);

        verify(peticion).setCharacterEncoding("UTF-8");
        verify(respuesta).setCharacterEncoding("UTF-8");
        verify(cadena).doFilter(peticion, respuesta);
    }

    @Test
    void initYDestroyNoRequierenConfiguracion() {
        FilterConfig config = mock(FilterConfig.class);

        assertDoesNotThrow(() -> {
            filtro.init(config);
            filtro.destroy();
        });
    }
}
