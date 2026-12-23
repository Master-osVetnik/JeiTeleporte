package jeiteleporte;

import java.util.List;

/**
 * Onde ficam o botão e o painel. O botão fica logo acima dos botões de favoritos do JEI,
 * no canto inferior esquerdo, e o painel cresce para cima a partir dele.
 *
 * @param aba    botão que abre o painel, ou null se algo já ocupa o lugar
 * @param painel área do painel, ou null se não houver espaço
 * @param cabecalho altura até a primeira linha; sem espaço para o título, é só a borda
 * @param linhas linhas de jogadores por página, sem contar a da casa, que aparece em todas
 */
record Disposicao(Ret aba, Ret painel, int cabecalho, int linhas, int paginas) {
    static final int MARGEM = 6;
    static final int LADO_ABA = 20;
    static final int ALTURA_LINHA = 20;
    static final int BORDA = 3;
    static final int CABECALHO = 14;
    /** Separa a linha da casa das linhas de jogadores. */
    static final int VAO = 2;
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
            return new Disposicao(null, null, 0, 0, 1);
        }
        int base = aba.y() - FOLGA;
        // Prefere mostrar mais linhas; reduz só se algo ao lado tirar a largura. A última tentativa (0) é uma linha sem título.
        for (int i = Math.min(Math.max(jogadores, 1), MAXIMO_LINHAS); i >= 0; i--) {
            int linhas = Math.max(i, 1);
            int cabecalho = i == 0 ? BORDA : CABECALHO;
            int paginas = Math.max(1, (jogadores + linhas - 1) / linhas);
            int altura = cabecalho + ALTURA_LINHA + VAO + linhas * ALTURA_LINHA + BORDA + (paginas > 1 ? RODAPE : 0);
            int topo = base - altura;
            if (topo < TOPO_JEI) {
                continue;
            }
            int largura = larguraLivre(obstaculos, topo, base);
            if (largura >= LARGURA_MINIMA) {
                return new Disposicao(aba, new Ret(MARGEM, topo, largura, altura), cabecalho, linhas, paginas);
            }
        }
        return new Disposicao(aba, null, 0, 0, 1);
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

    Ret casa() {
        return faixa(painel.y() + cabecalho);
    }

    Ret linha(int i) {
        return faixa(casa().base() + VAO + i * ALTURA_LINHA);
    }

    private Ret faixa(int y) {
        return new Ret(painel.x() + BORDA, y, painel.largura() - 2 * BORDA, ALTURA_LINHA);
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
