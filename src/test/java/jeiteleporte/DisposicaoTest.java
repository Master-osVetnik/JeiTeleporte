package jeiteleporte;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class DisposicaoTest {
    /** Coluna de um inventário de 176 de largura, centralizado. */
    private static Ret inventario(int largura, int altura) {
        return new Ret((largura - 176) / 2, 0, 176, altura);
    }

    @Test
    void naoCobreInventarioNemBotoesDoJei() {
        int[][] telas = {{1280, 720}, {960, 540}, {640, 360}, {480, 270}, {427, 240}, {320, 240}};
        for (int[] t : telas) {
            Ret inv = inventario(t[0], t[1]);
            for (int n = 0; n <= 40; n++) {
                Disposicao d = Disposicao.calcular(t[1], List.of(inv), n);
                assertNotNull(d.painel(), t[0] + "x" + t[1] + " com " + n);
                assertFalse(d.painel().cruza(inv));
                assertFalse(d.painel().cruza(d.aba()));
                assertTrue(d.painel().y() >= 28, "invade a troca de página dos favoritos");
                assertTrue(d.aba().base() <= t[1] - 26, "invade os botões do JEI");
                assertTrue(d.linhas() * d.paginas() >= n, "algum jogador ficou de fora");
                assertFalse(d.casa().cruza(d.linha(0)));
                assertTrue(d.linha(d.linhas() - 1).base() <= (d.paginas() > 1 ? d.anterior().y() : d.painel().base()));
            }
        }
    }

    @Test
    void poucoEspacoMostraSoCabecas() {
        assertTrue(Disposicao.calcular(240, List.of(new Ret(53, 0, 300, 240)), 2).compacto());
        assertFalse(Disposicao.calcular(240, List.of(inventario(427, 240)), 2).compacto());
    }

    @Test
    void desviaDeObstaculoReduzindoLinhas() {
        // Abas do livro de receitas: tomam a esquerda só na parte de cima.
        Ret abas = new Ret(20, 0, 33, 120);
        Disposicao d = Disposicao.calcular(240, List.of(abas, new Ret(53, 0, 300, 240)), 6);
        assertNotNull(d.painel());
        assertFalse(d.painel().cruza(abas));
        assertTrue(d.paginas() > 1);
        assertTrue(d.cabecalho() < Disposicao.CABECALHO, "devia abrir mão do título");
        assertTrue(d.casa().y() >= d.painel().y() + Disposicao.BORDA);
        assertTrue(d.linha(0).base() <= d.anterior().y());
    }

    @Test
    void semEspacoNaoHaPainel() {
        Disposicao d = Disposicao.calcular(240, List.of(new Ret(28, 0, 300, 240)), 1);
        assertNotNull(d.aba());
        assertNull(d.painel());
        assertNull(Disposicao.calcular(240, List.of(new Ret(0, 0, 300, 240)), 1).aba());
    }

    @Test
    void semJogadoresReservaUmaLinhaParaOAviso() {
        Disposicao d = Disposicao.calcular(270, List.of(), 0);
        assertEquals(1, d.linhas());
        assertEquals(1, d.paginas());
    }
}
