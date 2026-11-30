package co.edu.sena.shoppipai.web;

/**
 * Entrada de la bitácora HTTP: describe una petición atendida por la aplicación.
 */
public class RegistroPeticion {

    private final String hora;
    private final String metodo;
    private final String ruta;
    private final String parametros;
    private final int estado;
    private final long milisegundos;

    public RegistroPeticion(String hora, String metodo, String ruta, String parametros,
                            int estado, long milisegundos) {
        this.hora = hora;
        this.metodo = metodo;
        this.ruta = ruta;
        this.parametros = parametros;
        this.estado = estado;
        this.milisegundos = milisegundos;
    }

    public String getHora() {
        return hora;
    }

    public String getMetodo() {
        return metodo;
    }

    public String getRuta() {
        return ruta;
    }

    public String getParametros() {
        return parametros;
    }

    public int getEstado() {
        return estado;
    }

    public long getMilisegundos() {
        return milisegundos;
    }
}
