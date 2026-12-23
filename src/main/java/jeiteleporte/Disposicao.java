package jeiteleporte;

import java.util.List;

/**
 * Onde ficam o botão e o painel. O botão fica logo acima dos botões de favoritos do JEI,
 * no canto inferior esquerdo, e o painel cresce para cima a partir dele.
 *
 * @param aba    botão que abre o painel, ou null se algo já ocupa o lugar
 * @param painel área do painel, ou null se não houver espaço
 */
record Disposicao(Ret aba, Ret painel, int linhas, int paginas) {
    static final int MARGEM = 6;
    static final int LADO_ABA = 20;
    static final int ALTURA_LINHA = 20;
    static final int BORDA = 3;
    static final int CABECALHO = 14;
    static final int RODAPE = 16;
    static final int LARGURA_MAXIMA = 110;
    /** Só cabe a cabeça do jogador. */
    static final int LARGURA_MINIMA = 26;
    /** Abaixo desta largura, o painel mostra só as cabeças. */
    static final int LARGURA_COM_NOME = 60;
    static final int MAXIMO_LINHAS = 8;
    /** O JEI usa o rodapé (favoritos) e o topo (troca de página dos favoritos). */
    private static final int RODAPE_JEI = 28;
    private static final int TOPO_JEI = 28;
    private static final int FOLGA = 2;

    static Disposicao calcular(int alturaTela, List<Ret> obstaculos, int jogadores) {
        Ret aba = new Ret(MARGEM, alturaTela - RODAPE_JEI - LADO_ABA, LADO_ABA, LADO_ABA);
        if (obstaculos.stream().anyMatch(aba::cruza)) {
            return new Disposicao(null, null, 0, 1);
        }
        int base = aba.y() - FOLGA;
        // Prefere mostrar mais linhas; reduz só se algo ao lado tirar a largura.
        for (int linhas = Math.min(Math.max(jogadores, 1), MAXIMO_LINHAS); linhas >= 1; linhas--) {
            int paginas = Math.max(1, (jogadores + linhas - 1) / linhas);
            int altura = CABECALHO + linhas * ALTURA_LINHA + BORDA + (paginas > 1 ? RODAPE : 0);
            int topo = base - altura;
            if (topo < TOPO_JEI) {
                continue;
            }
            int largura = larguraLivre(obstaculos, topo, base);
            if (largura >= LARGURA_MINIMA) {
                return new Disposicao(aba, new Ret(MARGEM, topo, largura, altura), linhas, paginas);
            }
        }
        return new Disposicao(aba, null, 0, 1);
    }

    private static int larguraLivre(List<Ret> obstaculos, int topo, int base) {
        int limite = MARGEM + LARGURA_MAXIMA;
        for (Ret o : obstaculos) {
            if (o.y() < base && o.base() > topo && o.direita() > MARGEM) {
                limite = Math.min(limite, o.x() - FOLGA);
            }
        }
        return limite - MARGEM;
    }

    boolean compacto() {
        return painel != null && painel.largura() < LARGURA_COM_NOME;
    }

    Ret linha(int i) {
        return new Ret(painel.x() + BORDA, painel.y() + CABECALHO + i * ALTURA_LINHA,
                painel.largura() - 2 * BORDA, ALTURA_LINHA);
    }

    Ret anterior() {
        return new Ret(painel.x() + BORDA, painel.base() - BORDA - 12, larguraSeta(), 12);
    }

    Ret proxima() {
        return new Ret(painel.direita() - BORDA - larguraSeta(), painel.base() - BORDA - 12, larguraSeta(), 12);
    }

    private int larguraSeta() {
        return compacto() ? (painel.largura() - 2 * BORDA) / 2 : 20;
    }
}
