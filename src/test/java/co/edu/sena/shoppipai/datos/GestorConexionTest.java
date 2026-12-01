package co.edu.sena.shoppipai.datos;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GestorConexionTest {

    @BeforeAll
    static void configurarBaseDePruebas() {
        System.setProperty("shoppipai.db.url", ProductoDAOTest.URL_PRUEBAS);
        System.setProperty("shoppipai.db.user", ProductoDAOTest.USUARIO_PRUEBAS);
        System.setProperty("shoppipai.db.password", ProductoDAOTest.CLAVE_PRUEBAS);
    }

    @Test
    void abrirDevuelveUnaConexionValida() throws Exception {
        try (Connection conexion = GestorConexion.abrir()) {
            assertNotNull(conexion);
            assertTrue(conexion.isValid(2));
        }
    }
}
