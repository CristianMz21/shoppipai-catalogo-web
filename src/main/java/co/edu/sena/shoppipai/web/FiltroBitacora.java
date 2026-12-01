package co.edu.sena.shoppipai.web;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;

/**
 * Registra en memoria las últimas peticiones atendidas por la aplicación.
 *
 * <p>La bitácora se publica en el {@code ServletContext} y se muestra en la vista
 * {@code bitacora.jsp}. Sirve como evidencia de que el servlet atiende métodos
 * GET y POST con sus respectivos parámetros.</p>
 */
public class FiltroBitacora implements Filter {

    /** Nombre del atributo de contexto donde se guarda la bitácora. */
    public static final String ATRIBUTO = "bitacora";
    private static final int MAXIMO_REGISTROS = 30;
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    @Override
    public void init(FilterConfig config) {
        config.getServletContext().setAttribute(ATRIBUTO, new ArrayDeque<RegistroPeticion>());
    }

    @Override
    @SuppressWarnings("unchecked")
    public void doFilter(ServletRequest peticion, ServletResponse respuesta, FilterChain cadena)
            throws IOException, ServletException {
        long inicio = System.currentTimeMillis();
        cadena.doFilter(peticion, respuesta);
        long duracion = System.currentTimeMillis() - inicio;

        HttpServletRequest solicitud = (HttpServletRequest) peticion;
        HttpServletResponse resp = (HttpServletResponse) respuesta;
        String ruta = solicitud.getRequestURI().substring(solicitud.getContextPath().length());
        if (esRecursoEstatico(ruta)) {
            return;
        }

        Object valor = solicitud.getServletContext().getAttribute(ATRIBUTO);
        if (!(valor instanceof Deque)) {
            return;
        }
        Deque<RegistroPeticion> bitacora = (Deque<RegistroPeticion>) valor;
        RegistroPeticion registro = new RegistroPeticion(
                LocalTime.now(ZoneId.systemDefault()).format(FORMATO_HORA),
                solicitud.getMethod(),
                ruta,
                describirParametros(solicitud),
                resp.getStatus(),
                duracion);
        synchronized (bitacora) {
            bitacora.addFirst(registro);
            while (bitacora.size() > MAXIMO_REGISTROS) {
                bitacora.removeLast();
            }
        }
    }

    @Override
    public void destroy() {
        // La bitácora vive en el contexto y se descarta con la aplicación.
    }

    private boolean esRecursoEstatico(String ruta) {
        return ruta.startsWith("/css/")
                || ruta.startsWith("/js/")
                || ruta.endsWith(".css")
                || ruta.endsWith(".js")
                || ruta.endsWith(".png")
                || ruta.endsWith(".ico");
    }

    private String describirParametros(HttpServletRequest solicitud) {
        String consulta = solicitud.getQueryString();
        if (consulta != null && !consulta.isBlank()) {
            return consulta;
        }
        StringBuilder descripcion = new StringBuilder();
        for (Map.Entry<String, String[]> entrada : solicitud.getParameterMap().entrySet()) {
            if (descripcion.length() > 0) {
                descripcion.append('&');
            }
            descripcion.append(entrada.getKey()).append('=')
                    .append(String.join(",", entrada.getValue()));
        }
        return descripcion.length() == 0 ? "—" : descripcion.toString();
    }
}
