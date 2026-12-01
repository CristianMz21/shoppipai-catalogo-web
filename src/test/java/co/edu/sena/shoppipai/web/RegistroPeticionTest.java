package co.edu.sena.shoppipai.web;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RegistroPeticionTest {

    @Test
    void exponeTodosLosDatosDelRegistro() {
        RegistroPeticion registro = new RegistroPeticion(
                "10:15:30", "POST", "/productos", "accion=crear&modelo=Runner", 302, 12L);

        assertEquals("10:15:30", registro.getHora());
        assertEquals("POST", registro.getMetodo());
        assertEquals("/productos", registro.getRuta());
        assertEquals("accion=crear&modelo=Runner", registro.getParametros());
        assertEquals(302, registro.getEstado());
        assertEquals(12L, registro.getMilisegundos());
    }
}
