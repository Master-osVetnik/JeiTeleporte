package jeiteleporte;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

/** Traz o jogador de volta se a casa dele estiver tapada por blocos. */
final class Retorno {
    /** Folga para cair até a cama ou ser empurrado para o lado. */
    private static final double PERTO = 3;

    private static Retorno atual;

    private final ClientPacketListener conexao;
    private final String dimensao;
    private final Vec3 destino;
    private final String volta;
    private final Chegada chegada = new Chegada();

    private Retorno(LocalPlayer eu, String dimensao, BlockPos destino) {
        this.conexao = eu.connection;
        this.dimensao = dimensao;
        this.destino = Vec3.atBottomCenterOf(destino);
        this.volta = Casa.voltar(eu.level().dimension().location().toString(), eu.getX(), eu.getY(), eu.getZ());
    }

    /** Chamar antes de enviar o teleporte, para guardar o lugar de partida. */
    static void vigiar(LocalPlayer eu, String dimensao, BlockPos destino) {
        atual = new Retorno(eu, dimensao, destino);
    }

    static void tique() {
        Retorno r = atual;
        if (r == null) {
            return;
        }
        // Trocar de dimensão cria outro LocalPlayer, mas a conexão é a mesma.
        LocalPlayer eu = Minecraft.getInstance().player;
        if (eu == null || eu.connection != r.conexao || !eu.isAlive()) {
            atual = null;
            return;
        }
        boolean noDestino = eu.level().dimension().location().toString().equals(r.dimensao)
                && eu.position().distanceToSqr(r.destino) < PERTO * PERTO
                && eu.level().hasChunkAt(eu.blockPosition());
        if (r.chegada.tique(noDestino, eu.isInWall())) {
            eu.connection.sendCommand(r.volta);
            eu.displayClientMessage(Component.translatable("jeiteleporte.casa.tapada"), false);
        }
        if (r.chegada.acabou()) {
            atual = null;
        }
    }
}
