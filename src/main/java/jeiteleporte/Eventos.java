package jeiteleporte;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraftforge.client.event.ContainerScreenEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Eventos de tela do cliente. */
public final class Eventos {
    /** O último clique começou em cima do botão ou do painel. */
    private static boolean cliqueNosso;

    private Eventos() {}

    @SubscribeEvent
    public static void aoMontar(ScreenEvent.Init.Post e) {
        // Esta classe cobre o inventário de sobrevivência, o criativo e o do Curios.
        // No criativo, a tela de sobrevivência abre e se troca sozinha: a que já saiu é ignorada.
        if (e.getScreen() instanceof EffectRenderingInventoryScreen<?> tela && Minecraft.getInstance().screen == tela) {
            Painel.montar(tela, e::addListener);
        }
    }

    @SubscribeEvent
    public static void aoFechar(ScreenEvent.Closing e) {
        if (Painel.em(e.getScreen()) != null) {
            Painel.descartar();
        }
    }

    @SubscribeEvent
    public static void aCadaTique(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) {
            return;
        }
        Retorno.tique();
        Painel p = Painel.em(Minecraft.getInstance().screen);
        if (p != null) {
            p.atualizar();
        }
    }

    @SubscribeEvent
    public static void aoDesenharFundo(ContainerScreenEvent.Render.Background e) {
        Painel p = Painel.em(e.getContainerScreen());
        if (p != null) {
            p.desenharFundo(e.getGuiGraphics());
        }
    }

    // Os cliques são tratados antes de todos e cancelados: sem isso, o inventário entenderia
    // um clique fora dele e jogaria no chão o item que estivesse no cursor.

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void aoApertar(ScreenEvent.MouseButtonPressed.Pre e) {
        Painel p = Painel.em(e.getScreen());
        cliqueNosso = p != null && p.contem(e.getMouseX(), e.getMouseY());
        if (cliqueNosso) {
            p.clicar(e.getMouseX(), e.getMouseY(), e.getButton());
            e.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void aoSoltar(ScreenEvent.MouseButtonReleased.Pre e) {
        if (cliqueNosso) {
            cliqueNosso = false;
            e.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void aoRolar(ScreenEvent.MouseScrolled.Pre e) {
        Painel p = Painel.em(e.getScreen());
        if (p != null && p.sobreLista(e.getMouseX(), e.getMouseY())) {
            p.mudarPagina(e.getScrollDelta() > 0 ? -1 : 1);
            e.setCanceled(true);
        }
    }
}
