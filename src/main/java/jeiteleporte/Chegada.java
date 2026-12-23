package jeiteleporte;

/**
 * Vigia os primeiros instantes depois de ir para casa. Se o lugar foi tapado por blocos, o jogador ficaria
 * preso e sufocaria; nesse caso, é hora de voltar.
 */
final class Chegada {
    /** Tempo para o servidor teleportar e o mundo carregar. */
    static final int PRAZO_CHEGAR = 200;
    /** Tempo de vigia depois de chegar. */
    static final int VIGIA = 30;
    /** O próprio jogo empurra para fora quem está preso ao lado de um espaço livre: dá tempo a ele. */
    static final int PRESO = 15;

    private int restante = PRAZO_CHEGAR;
    private boolean chegou;
    private int preso;

    boolean acabou() {
        return restante <= 0;
    }

    /** Devolve verdadeiro uma única vez, no tique em que se deve voltar. */
    boolean tique(boolean noDestino, boolean dentroDeBloco) {
        if (acabou()) {
            return false;
        }
        restante--;
        if (!chegou) {
            if (!noDestino) {
                return false;
            }
            chegou = true;
            restante = VIGIA;
        }
        preso = dentroDeBloco ? preso + 1 : 0;
        if (!noDestino) {
            restante = 0;
        } else if (preso >= PRESO) {
            restante = 0;
            return true;
        }
        return false;
    }
}
