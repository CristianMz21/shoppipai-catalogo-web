package co.edu.sena.shoppipai.datos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Centraliza la obtención de conexiones JDBC hacia la base de datos de Shoppipai.
 *
 * <p>La URL, el usuario y la clave se pueden sobrescribir con las propiedades
 * de sistema {@code shoppipai.db.url}, {@code shoppipai.db.user} y
 * {@code shoppipai.db.password}, o con las variables de entorno
 * {@code SHOPPIPAI_DB_URL}, {@code SHOPPIPAI_DB_USER} y
 * {@code SHOPPIPAI_DB_PASSWORD}. Las propiedades de sistema tienen prioridad y
 * permiten aislar las pruebas. Los valores por defecto corresponden al
 * contenedor local de desarrollo descrito en el README.</p>
 */
public final class GestorConexion {

    private static final String URL_POR_DEFECTO =
            "jdbc:mysql://localhost:3307/shoppipai"
                    + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Bogota";
    private static final String USUARIO_POR_DEFECTO = "shoppipai";
    private static final String CLAVE_POR_DEFECTO = "shoppipai2026";

    private static final String URL = valor("shoppipai.db.url", "SHOPPIPAI_DB_URL", URL_POR_DEFECTO);
    private static final String USUARIO = valor("shoppipai.db.user", "SHOPPIPAI_DB_USER", USUARIO_POR_DEFECTO);
    private static final String CLAVE = valor("shoppipai.db.password", "SHOPPIPAI_DB_PASSWORD", CLAVE_POR_DEFECTO);

    static {
        try {
            // Registra el driver en el classloader de la aplicación web. La
            // carga explícita evita el error "No suitable driver" cuando el
            // contenedor ya inicializó DriverManager desde otro classloader.
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException excepcion) {
            throw new ExceptionInInitializerError(
                    "No se encontró el driver JDBC de MySQL en WEB-INF/lib: " + excepcion.getMessage());
        }
    }

    private GestorConexion() {
    }

    /**
     * Abre una conexión nueva. El llamador es responsable de cerrarla, preferiblemente
     * con un bloque {@code try-with-resources}.
     *
     * @return conexión activa a la base de datos
     * @throws SQLException si el servidor no está disponible o las credenciales fallan
     */
    public static Connection abrir() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    private static String valor(String propiedad, String variable, String porDefecto) {
        String valor = System.getProperty(propiedad);
        if (valor == null) {
            valor = System.getenv(variable);
        }
        return valor == null ? porDefecto : valor;
    }
}
