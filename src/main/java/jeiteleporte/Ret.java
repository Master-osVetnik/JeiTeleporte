package jeiteleporte;

/** Retângulo em coordenadas da interface. */
record Ret(int x, int y, int largura, int altura) {
    int direita() {
        return x + largura;
    }

    int base() {
        return y + altura;
    }

    boolean contem(double px, double py) {
        return px >= x && px < direita() && py >= y && py < base();
    }

    boolean cruza(Ret o) {
        return x < o.direita() && o.x < direita() && y < o.base() && o.y < base();
    }
}
