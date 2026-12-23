package jeiteleporte;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Primeira linha do painel: leva à última cama do jogador. */
class BotaoCasa extends BotaoLinha {
    enum Estado {
        PRONTO("jeiteleporte.casa", "jeiteleporte.casa.dica"),
        ESPERANDO("jeiteleporte.casa.esperando", "jeiteleporte.casa.esperando"),
        SEM_RESPOSTA("jeiteleporte.casa.sem_resposta", "jeiteleporte.casa.sem_resposta.dica");

        private final String texto;
        private final String dica;

        Estado(String texto, String dica) {
            this.texto = texto;
            this.dica = dica;
        }
    }

    private Estado estado;

    BotaoCasa(Runnable aoClicar) {
        super(b -> aoClicar.run());
        mostrar(Estado.PRONTO);
    }

    void mostrar(Estado novo) {
        if (novo != estado) {
            estado = novo;
            setMessage(Component.translatable(novo.texto));
            setTooltip(Tooltip.create(Component.translatable(novo.dica)));
        }
    }

    @Override
    void desenharIcone(GuiGraphics g, int x, int y) {
        g.renderItem(new ItemStack(Items.RED_BED), x, y);
    }
}
