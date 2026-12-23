package jeiteleporte;

import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

/** Descobre a casa do jogador (última cama ou âncora) e monta os comandos que levam até ela. */
final class Casa {
    private Casa() {}

    /** O jogo só grava estes campos quando há um ponto de renascimento definido. */
    static boolean definida(CompoundTag dados) {
        return dados.contains("SpawnX", Tag.TAG_ANY_NUMERIC)
                && dados.contains("SpawnY", Tag.TAG_ANY_NUMERIC)
                && dados.contains("SpawnZ", Tag.TAG_ANY_NUMERIC);
    }

    static String dimensao(CompoundTag dados) {
        String dimensao = dados.getString("SpawnDimension");
        return dimensao.isEmpty() ? "minecraft:overworld" : dimensao;
    }

    /** Onde ficam os pés de quem chega ao ponto de renascimento gravado nos dados do jogador. */
    static BlockPos lugar(CompoundTag dados) {
        int y = dados.getInt("SpawnY");
        // O ponto é o bloco da cama ou da âncora: chega em cima dele. Já o do /spawnpoint é o lugar dos pés.
        if (!dados.getBoolean("SpawnForced")) {
            y++;
        }
        return new BlockPos(dados.getInt("SpawnX"), y, dados.getInt("SpawnZ"));
    }

    /** Comando, sem a barra, para ir ao ponto de renascimento. */
    static String ateACama(CompoundTag dados) {
        BlockPos p = lugar(dados);
        return tp(dimensao(dados), p.getX(), p.getY(), p.getZ());
    }

    /**
     * Comandos para o ponto inicial do mundo. O segundo sobe o jogador até a superfície, como o jogo faz ao
     * renascer. Se não houver chão firme ali, ele falha e o jogador fica onde o primeiro o deixou.
     */
    static List<String> ateOInicio(BlockPos inicio) {
        return List.of(
                tp("minecraft:overworld", inicio.getX(), inicio.getY(), inicio.getZ()),
                // O /spreadplayers não troca de dimensão: a condição evita mover alguém que não chegou.
                "execute at @s if dimension minecraft:overworld run spreadplayers "
                        + inicio.getX() + " " + inicio.getZ() + " 0 1 false @s");
    }

    /** Comando para voltar ao lugar exato de onde o jogador saiu. */
    static String voltar(String dimensao, double x, double y, double z) {
        return String.format(Locale.ROOT, "execute in %s run tp @s %.3f %.3f %.3f", dimensao, x, y, z);
    }

    /** Com x e z inteiros, o próprio comando centraliza no bloco. */
    private static String tp(String dimensao, int x, int y, int z) {
        return "execute in " + dimensao + " run tp @s " + x + " " + y + " " + z;
    }
}
