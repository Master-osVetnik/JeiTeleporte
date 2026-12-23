package jeiteleporte;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(JeiTeleporte.ID)
public class JeiTeleporte {
    public static final String ID = "jeiteleporte";

    public JeiTeleporte() {
        // O mod é só do cliente; em um servidor dedicado ele não faz nada.
        if (FMLEnvironment.dist == Dist.CLIENT) {
            MinecraftForge.EVENT_BUS.register(Eventos.class);
        }
    }
}
