package jeiteleporte;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;

class CasaTest {
    private static CompoundTag dados(int x, int y, int z, String dimensao, boolean forcado) {
        CompoundTag t = new CompoundTag();
        t.putInt("SpawnX", x);
        t.putInt("SpawnY", y);
        t.putInt("SpawnZ", z);
        t.putBoolean("SpawnForced", forcado);
        if (dimensao != null) {
            t.putString("SpawnDimension", dimensao);
        }
        return t;
    }

    @Test
    void semCamaNaoHaCasa() {
        assertFalse(Casa.definida(new CompoundTag()));
        assertTrue(Casa.definida(dados(0, 64, 0, null, false)));
    }

    @Test
    void chegaEmCimaDaCamaOuDaAncora() {
        assertEquals("execute in minecraft:overworld run tp @s 10 65 -4",
                Casa.ateACama(dados(10, 64, -4, "minecraft:overworld", false)));
        assertEquals("execute in minecraft:the_nether run tp @s -20000000 91 7",
                Casa.ateACama(dados(-20000000, 90, 7, "minecraft:the_nether", false)));
    }

    @Test
    void pontoDefinidoPorComandoEOLugarDosPes() {
        assertEquals("execute in minecraft:overworld run tp @s 1 64 2",
                Casa.ateACama(dados(1, 64, 2, null, true)));
    }

    @Test
    void semCamaVaiAoInicioESobeParaASuperficie() {
        assertEquals(List.of(
                "execute in minecraft:overworld run tp @s 8 70 -9",
                "execute at @s if dimension minecraft:overworld run spreadplayers 8 -9 0 1 false @s"),
                Casa.ateOInicio(new BlockPos(8, 70, -9)));
    }

    @Test
    void voltaAoLugarExatoComPontoDecimal() {
        assertEquals("execute in minecraft:the_end run tp @s -1.250 64.000 0.500",
                Casa.voltar("minecraft:the_end", -1.25, 64, 0.5));
    }
}
