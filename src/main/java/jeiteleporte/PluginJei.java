package jeiteleporte;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.handlers.IGlobalGuiHandler;
import mezz.jei.api.gui.handlers.IGuiProperties;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.api.runtime.IScreenHelper;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.ResourceLocation;

/** Ligação com o JEI, só pela API pública. */
@JeiPlugin
public class PluginJei implements IModPlugin {
    /** Com menos que isto à direita do inventário, o JEI não consegue mostrar a lista de itens. */
    private static final int LARGURA_MINIMA_LISTA = 100;

    private static IJeiRuntime runtime;
    /** Evita que as nossas próprias áreas voltem como obstáculo. */
    private static boolean consultando;

    @Override
    public ResourceLocation getPluginUid() {
        return new ResourceLocation(JeiTeleporte.ID, "jei");
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registro) {
        registro.addGlobalGuiHandler(new IGlobalGuiHandler() {
            @Override
            public Collection<Rect2i> getGuiExtraAreas() {
                if (consultando) {
                    return List.of();
                }
                return Painel.areasOcupadas().stream()
                        .map(r -> new Rect2i(r.x(), r.y(), r.largura(), r.altura()))
                        .toList();
            }
        });
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime novo) {
        runtime = novo;
    }

    @Override
    public void onRuntimeUnavailable() {
        runtime = null;
    }

    /**
     * Acompanha a lista de itens do JEI, para sumir junto quando a pessoa a esconde com o atalho.
     * Com o livro de receitas aberto em telas pequenas, a lista some só por falta de espaço; aí o botão continua.
     */
    static boolean visivel(Screen tela) {
        if (runtime == null) {
            return false;
        }
        return runtime.getIngredientListOverlay().isListDisplayed()
                || runtime.getScreenHelper().getGuiProperties(tela)
                        .filter(p -> p.getScreenWidth() - p.getGuiLeft() - p.getGuiXSize() < LARGURA_MINIMA_LISTA)
                        .isPresent();
    }

    /** O inventário e tudo que outros mods avisaram ao JEI que ocupam (livro de receitas, efeitos, Curios...). */
    static List<Ret> obstaculos(Screen tela) {
        IScreenHelper ajuda = runtime.getScreenHelper();
        List<Ret> areas = new ArrayList<>();
        ajuda.getGuiProperties(tela).ifPresent(p -> areas.add(colunaDoInventario(p)));
        consultando = true;
        try {
            ajuda.getGuiExclusionAreas(tela)
                    .forEach(r -> areas.add(new Ret(r.getX(), r.getY(), r.getWidth(), r.getHeight())));
        } finally {
            consultando = false;
        }
        return areas;
    }

    /** Vale para a altura toda da tela, porque as abas do criativo saem por cima e por baixo. */
    private static Ret colunaDoInventario(IGuiProperties p) {
        return new Ret(p.getGuiLeft(), 0, p.getGuiXSize(), p.getScreenHeight());
    }
}
