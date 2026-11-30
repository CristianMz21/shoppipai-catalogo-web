package co.edu.sena.shoppipai.web;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import java.io.IOException;

/**
 * Fuerza UTF-8 en todas las peticiones y respuestas de la aplicación.
 *
 * <p>Sin este filtro, Tomcat interpreta los parámetros POST con la codificación
 * ISO-8859-1 y los nombres con tildes o eñes llegan corruptos al servlet.</p>
 */
public class FiltroCodificacion implements Filter {

    @Override
    public void init(FilterConfig config) {
        // Sin configuración adicional.
    }

    @Override
    public void doFilter(ServletRequest peticion, ServletResponse respuesta, FilterChain cadena)
            throws IOException, ServletException {
        peticion.setCharacterEncoding("UTF-8");
        respuesta.setCharacterEncoding("UTF-8");
        cadena.doFilter(peticion, respuesta);
    }

    @Override
    public void destroy() {
        // Sin recursos que liberar.
    }
}
