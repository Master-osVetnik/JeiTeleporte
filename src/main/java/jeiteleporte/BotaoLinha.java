package jeiteleporte;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Linha do painel: ícone de 16x16 e texto, ou só o ícone quando falta largura. */
abstract class BotaoLinha extends Button {
    private static final int ICONE = 16;

    BotaoLinha(OnPress aoClicar) {
        super(0, 0, 0, Disposicao.ALTURA_LINHA, Component.empty(), aoClicar, DEFAULT_NARRATION);
    }

    abstract void desenharIcone(GuiGraphics g, int x, int y);

    @Override
    public void renderString(GuiGraphics g, Font fonte, int cor) {
        int margem = (getHeight() - ICONE) / 2;
        boolean comTexto = getWidth() >= Disposicao.LARGURA_COM_NOME - 2 * Disposicao.BORDA;
        int x = comTexto ? getX() + margem : getX() + (getWidth() - ICONE) / 2;
        desenharIcone(g, x, getY() + margem);
        if (comTexto) {
            int inicio = x + ICONE + 2;
            String texto = Painel.encurtar(fonte, getMessage().getString(), getX() + getWidth() - 4 - inicio);
            g.drawString(fonte, texto, inicio, getY() + (getHeight() - 8) / 2, cor);
        }
    }
}
