package jeiteleporte;

import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;

/** Linha da lista: cabeça e nome de um jogador. */
class BotaoJogador extends BotaoLinha {
    private static final int CABECA = 12;
    private Jogadores.Jogador jogador;

    BotaoJogador(Consumer<Jogadores.Jogador> aoClicar) {
        super(b -> aoClicar.accept(((BotaoJogador) b).jogador));
    }

    void mostrar(Jogadores.Jogador novo) {
        if (!novo.equals(jogador)) {
            jogador = novo;
            setMessage(Component.literal(novo.nome()));
            setTooltip(Tooltip.create(Component.translatable("jeiteleporte.ir", novo.nome())));
        }
    }

    @Override
    void desenharIcone(GuiGraphics g, int x, int y) {
        var conexao = Minecraft.getInstance().getConnection();
        PlayerInfo info = conexao == null || jogador == null ? null : conexao.getPlayerInfo(jogador.id());
        if (info != null) {
            PlayerFaceRenderer.draw(g, info.getSkinLocation(), x + 2, y + 2, CABECA);
        }
    }
}
