package jeiteleporte;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ChegadaTest {
    private final Chegada chegada = new Chegada();

    private int voltas(int tiques, boolean noDestino, boolean preso) {
        int n = 0;
        for (int i = 0; i < tiques; i++) {
            n += chegada.tique(noDestino, preso) ? 1 : 0;
        }
        return n;
    }

    @Test
    void presoVoltaUmaVezSo() {
        assertEquals(0, voltas(50, false, false));
        assertEquals(1, voltas(500, true, true));
        assertTrue(chegada.acabou());
    }

    @Test
    void empurradoParaForaNaoVolta() {
        assertEquals(0, voltas(Chegada.PRESO - 1, true, true));
        assertEquals(0, voltas(500, true, false));
        assertTrue(chegada.acabou());
    }

    @Test
    void presoAntesDeChegarNaoConta() {
        assertEquals(0, voltas(Chegada.PRAZO_CHEGAR - 1, false, true));
        assertFalse(chegada.acabou());
        assertEquals(0, voltas(1, false, true));
        assertEquals(0, voltas(500, true, true));
    }

    @Test
    void sairDoLugarEncerraAVigia() {
        voltas(5, true, false);
        voltas(1, false, false);
        assertEquals(0, voltas(500, true, true));
    }
}
