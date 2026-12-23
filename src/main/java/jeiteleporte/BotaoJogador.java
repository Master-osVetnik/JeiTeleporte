package jeiteleporte;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;

/** Linha da lista: cabeça e nome de um jogador. */
class BotaoJogador extends Button {
    private static final int CABECA = 12;
    private Jogadores.Jogador jogador;

    BotaoJogador(java.util.function.Consumer<Jogadores.Jogador> aoClicar) {
        super(0, 0, 0, Disposicao.ALTURA_LINHA, Component.empty(),
                b -> aoClicar.accept(((BotaoJogador) b).jogador), DEFAULT_NARRATION);
    }

    void mostrar(Jogadores.Jogador novo) {
        if (!novo.equals(jogador)) {
            jogador = novo;
            setMessage(Component.literal(novo.nome()));
            setTooltip(Tooltip.create(Component.translatable("jeiteleporte.ir", novo.nome())));
        }
    }

    @Override
    public void renderString(GuiGraphics g, Font fonte, int cor) {
        int margem = (getHeight() - CABECA) / 2;
        boolean comNome = getWidth() >= Disposicao.LARGURA_COM_NOME - 2 * Disposicao.BORDA;
        int x = comNome ? getX() + margem : getX() + (getWidth() - CABECA) / 2;
        var conexao = Minecraft.getInstance().getConnection();
        PlayerInfo info = conexao == null || jogador == null ? null : conexao.getPlayerInfo(jogador.id());
        if (info != null) {
            PlayerFaceRenderer.draw(g, info.getSkinLocation(), x, getY() + margem, CABECA);
        }
        if (comNome) {
            int inicio = x + CABECA + 4;
            String nome = Painel.encurtar(fonte, getMessage().getString(), getX() + getWidth() - 4 - inicio);
            g.drawString(fonte, nome, inicio, getY() + (getHeight() - 8) / 2, cor);
        }
    }
}
