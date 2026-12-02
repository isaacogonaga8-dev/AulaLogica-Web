package ec.edu.uta.aulalogica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import ec.edu.uta.aulalogica.service.AulaLogicaService;

class AulaLogicaServiceTest {
    private final AulaLogicaService service = new AulaLogicaService();

    @Test
    void verificarAlcanceCompleto() {
        assertEquals(6, service.obtenerModulos().size());
        assertEquals(50, service.obtenerPracticas().size());
        assertEquals(10, service.obtenerEvaluacion().size());
        assertTrue(service.obtenerGlosario().size() >= 15);
    }

    @Test
    void verificarValidacionesParciales() {
        assertTrue(service.validarPractica(1, "12").startsWith("¡Correcto!"));
        assertTrue(service.validarPractica(26, "new").startsWith("¡Correcto!"));
        assertTrue(service.validarPractica(48, "ArrayList").startsWith("¡Correcto!"));
    }
}
