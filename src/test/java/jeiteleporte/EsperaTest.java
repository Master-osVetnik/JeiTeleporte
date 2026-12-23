package jeiteleporte;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EsperaTest {
    private final Espera espera = new Espera();

    @Test
    void respostaNoPrazoValeUmaVezSo() {
        int pedido = espera.comecar();
        assertTrue(espera.concluir(pedido));
        assertFalse(espera.concluir(pedido));
    }

    @Test
    void respostaDepoisDoPrazoNaoVale() {
        int pedido = espera.comecar();
        int avisos = 0;
        for (int i = 0; i < Espera.PRAZO_TIQUES * 2; i++) {
            avisos += espera.tique() ? 1 : 0;
        }
        assertEquals(1, avisos);
        assertFalse(espera.concluir(pedido));
    }

    @Test
    void respostaDePedidoAntigoOuCanceladoNaoVale() {
        int antigo = espera.comecar();
        int novo = espera.comecar();
        assertFalse(espera.concluir(antigo));
        espera.cancelar();
        assertFalse(espera.concluir(novo));
    }
}
