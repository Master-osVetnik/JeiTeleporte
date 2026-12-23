package jeiteleporte;

/** Um pedido ao servidor por vez, com prazo curto, para uma resposta atrasada não teleportar ninguém. */
final class Espera {
    static final int PRAZO_TIQUES = 60;

    private int numero;
    private int restante;

    /** Começa um pedido e devolve o número dele. */
    int comecar() {
        restante = PRAZO_TIQUES;
        return ++numero;
    }

    boolean ativa() {
        return restante > 0;
    }

    /** Devolve verdadeiro no tique em que o prazo acaba. */
    boolean tique() {
        return restante > 0 && --restante == 0;
    }

    /** Aceita a resposta só se for do pedido atual e ainda estiver no prazo. */
    boolean concluir(int pedido) {
        if (!ativa() || pedido != numero) {
            return false;
        }
        restante = 0;
        return true;
    }

    void cancelar() {
        restante = 0;
    }
}
