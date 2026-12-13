package aula;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AlumnoTest {

    private Alumno alumno;

    @BeforeEach //Creamos un nuevo alumno antes de cada test
    void preparar() {
        alumno = new Alumno();
    }

    @Test
    void fronteraCinco() {
        alumno.agregarNota(4.99);
        alumno.agregarNota(5);
        assertEquals(1, alumno.aprobados());
        assertEquals(1, alumno.suspensos());
    }

    @Test
    void mediaYMaximo() {
        alumno.agregarNota(4);
        alumno.agregarNota(6);
        alumno.agregarNota(8);
        alumno.agregarNota(2);
        assertEquals(5.0, alumno.media(), 0.001);
        assertEquals(8.0, alumno.maximo(), 0.001);
    }

    @Test
    void notaFueraDeRango() {
        assertThrows(IllegalArgumentException.class, () -> alumno.agregarNota(-1));
        assertThrows(IllegalArgumentException.class, () -> alumno.agregarNota(11));
        assertEquals(0, alumno.numeroNotas());
    }

    @Test
    void notasLimite() {
        alumno.agregarNota(0);
        alumno.agregarNota(10);
        assertEquals(2, alumno.numeroNotas());
    }

    @Test
    void sinNotasMedia() {
        assertThrows(IllegalStateException.class, () -> alumno.media());
    }

    @Test
    void sinNotasMaximo() {
        assertThrows(IllegalStateException.class, () -> alumno.maximo());
    }

    @Test
    void todosAprobados() {
        alumno.agregarNota(5);
        alumno.agregarNota(7);
        assertTrue(alumno.todosAprobados());
    }

    @Test
    void noTodosAprobados() {
        alumno.agregarNota(7);
        alumno.agregarNota(3);
        assertFalse(alumno.todosAprobados());
    }

    @Test
    void todosAprobadosSinNotas() {
        assertFalse(alumno.todosAprobados());
    }
}
