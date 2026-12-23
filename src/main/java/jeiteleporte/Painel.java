package jeiteleporte;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Botão e lista de jogadores de uma tela de inventário aberta. */
final class Painel {
    /** Nível de permissão que o comando /tp exige. */
    private static final int NIVEL_TP = 2;

    private static Painel atual;

    final Screen tela;
    private final Button aba;
    private final BotaoCasa casa;
    private final Espera espera = new Espera();
    private final Button anterior;
    private final Button proxima;
    private final List<BotaoJogador> linhas = new ArrayList<>();
    private final List<AbstractWidget> todos = new ArrayList<>();

    private boolean aberto;
    private boolean visivel;
    private int pagina;
    private List<Jogadores.Jogador> jogadores = List.of();
    private Disposicao lugar = new Disposicao(null, null, 0, 0, 1);

    private Painel(Screen tela) {
        this.tela = tela;
        aba = new Button(0, 0, Disposicao.LADO_ABA, Disposicao.LADO_ABA, Component.translatable("jeiteleporte.aba"),
                b -> alternar(), s -> s.get()) {
            @Override
            public void renderString(GuiGraphics g, Font fonte, int cor) {
                g.renderItem(new ItemStack(Items.ENDER_PEARL), getX() + 2, getY() + 2);
            }
        };
        anterior = seta("<", "jeiteleporte.anterior", -1);
        proxima = seta(">", "jeiteleporte.proxima", 1);
        casa = new BotaoCasa(this::pedirCasa);
        todos.add(aba);
        todos.add(casa);
        for (int i = 0; i < Disposicao.MAXIMO_LINHAS; i++) {
            BotaoJogador linha = new BotaoJogador(this::teleportar);
            linhas.add(linha);
            todos.add(linha);
        }
        todos.add(anterior);
        todos.add(proxima);
    }

    private Button seta(String texto, String dica, int passo) {
        return Button.builder(Component.literal(texto), b -> mudarPagina(passo))
                .tooltip(Tooltip.create(Component.translatable(dica)))
                .build();
    }

    /** Chamado quando a tela é montada, inclusive ao redimensionar a janela. */
    static void montar(Screen tela, Consumer<GuiEventListener> adicionar) {
        Painel novo = new Painel(tela);
        if (atual != null && atual.tela == tela) {
            novo.aberto = atual.aberto;
            novo.pagina = atual.pagina;
        }
        atual = novo;
        novo.atualizar();
        novo.todos.forEach(adicionar);
    }

    static Painel em(Screen tela) {
        return atual != null && atual.tela == tela ? atual : null;
    }

    static void descartar() {
        atual = null;
    }

    static List<Ret> areasOcupadas() {
        Painel p = em(Minecraft.getInstance().screen);
        if (p == null || !p.visivel) {
            return List.of();
        }
        return p.mostraLista() ? List.of(p.lugar.aba(), p.lugar.painel()) : List.of(p.lugar.aba());
    }

    /** Refaz tudo a partir do estado do jogo: permissão, jogadores online e espaço livre. */
    void atualizar() {
        LocalPlayer eu = Minecraft.getInstance().player;
        boolean podeTeleportar = eu != null && eu.hasPermissions(NIVEL_TP);
        // Sumir por falta de espaço ou com o JEI escondido é passageiro; perder a permissão fecha a lista.
        aberto &= podeTeleportar;
        if (!podeTeleportar) {
            espera.cancelar();
            casa.mostrar(BotaoCasa.Estado.PRONTO);
        } else if (espera.tique()) {
            casa.mostrar(BotaoCasa.Estado.SEM_RESPOSTA);
        }
        visivel = podeTeleportar && PluginJei.visivel(tela);
        if (visivel) {
            jogadores = Jogadores.outros(eu.connection.getListedOnlinePlayers().stream()
                    .map(i -> new Jogadores.Jogador(i.getProfile().getId(), i.getProfile().getName()))
                    .toList(), eu.getUUID());
            lugar = Disposicao.calcular(tela.height, PluginJei.obstaculos(tela), jogadores.size());
            visivel = lugar.aba() != null;
        }
        posicionar();
    }

    private void posicionar() {
        todos.forEach(w -> mostrar(w, null));
        if (!visivel) {
            return;
        }
        mostrar(aba, lugar.aba());
        aba.active = lugar.painel() != null;
        if (!mostraLista()) {
            aba.setTooltip(Tooltip.create(Component.translatable(
                    aba.active ? "jeiteleporte.aba" : "jeiteleporte.aba.sem_espaco")));
            return;
        }
        // Com a lista aberta, a dica do botão taparia o nome do jogador logo acima.
        aba.setTooltip(null);
        mostrar(casa, lugar.casa());
        casa.active = !espera.ativa();
        pagina = Math.max(0, Math.min(pagina, lugar.paginas() - 1));
        for (int i = 0; i < lugar.linhas(); i++) {
            int indice = pagina * lugar.linhas() + i;
            if (indice < jogadores.size()) {
                linhas.get(i).mostrar(jogadores.get(indice));
                mostrar(linhas.get(i), lugar.linha(i));
            }
        }
        if (lugar.paginas() > 1) {
            mostrar(anterior, lugar.anterior());
            mostrar(proxima, lugar.proxima());
            anterior.active = pagina > 0;
            proxima.active = pagina < lugar.paginas() - 1;
        }
    }

    private static void mostrar(AbstractWidget w, Ret r) {
        w.visible = r != null;
        w.active = r != null;
        if (r != null) {
            w.setX(r.x());
            w.setY(r.y());
            w.setWidth(r.largura());
            w.setHeight(r.altura());
        }
    }

    private boolean mostraLista() {
        return visivel && aberto && lugar.painel() != null;
    }

    private void alternar() {
        aberto = !aberto;
        pagina = 0;
        // Fechar a lista desiste do pedido em andamento.
        espera.cancelar();
        casa.mostrar(BotaoCasa.Estado.PRONTO);
        posicionar();
    }

    void mudarPagina(int passo) {
        pagina += passo;
        posicionar();
    }

    private void teleportar(Jogadores.Jogador alvo) {
        LocalPlayer eu = Minecraft.getInstance().player;
        if (eu == null || !eu.hasPermissions(NIVEL_TP) || eu.connection.getPlayerInfo(alvo.id()) == null) {
            return;
        }
        // Quem decide se pode é o servidor, como se o comando fosse digitado no chat.
        eu.connection.sendCommand(Jogadores.comando(alvo.nome()));
        tela.onClose();
    }

    /**
     * O jogo não conta ao cliente onde é a casa. Como o F3+I, pede ao servidor os dados do próprio jogador;
     * ele só responde a quem tem permissão.
     */
    private void pedirCasa() {
        LocalPlayer eu = Minecraft.getInstance().player;
        if (eu == null || !eu.hasPermissions(NIVEL_TP) || espera.ativa()) {
            return;
        }
        int pedido = espera.comecar();
        casa.mostrar(BotaoCasa.Estado.ESPERANDO);
        posicionar();
        eu.connection.getDebugQueryHandler().queryEntityTag(eu.getId(), dados -> irParaCasa(eu, pedido, dados));
    }

    private void irParaCasa(LocalPlayer quemPediu, int pedido, CompoundTag dados) {
        Minecraft mc = Minecraft.getInstance();
        // Resposta atrasada, tela fechada, jogador trocado ou permissão perdida: não teleporta.
        if (!espera.concluir(pedido) || em(mc.screen) != this || mc.player != quemPediu
                || !quemPediu.hasPermissions(NIVEL_TP)) {
            return;
        }
        if (dados == null) {
            casa.mostrar(BotaoCasa.Estado.SEM_RESPOSTA);
            return;
        }
        boolean temCasa = Casa.definida(dados);
        if (temCasa) {
            Retorno.vigiar(quemPediu, Casa.dimensao(dados), Casa.lugar(dados));
            quemPediu.connection.sendCommand(Casa.ateACama(dados));
        } else {
            Casa.ateOInicio(quemPediu.clientLevel.getSharedSpawnPos()).forEach(quemPediu.connection::sendCommand);
            quemPediu.displayClientMessage(Component.translatable("jeiteleporte.casa.sem_cama"), false);
        }
        tela.onClose();
    }

    boolean contem(double x, double y) {
        return visivel && (lugar.aba().contem(x, y) || sobreLista(x, y));
    }

    boolean sobreLista(double x, double y) {
        return mostraLista() && lugar.painel().contem(x, y);
    }

    void clicar(double x, double y, int botao) {
        for (AbstractWidget w : todos) {
            if (w.mouseClicked(x, y, botao)) {
                return;
            }
        }
    }

    /** Fundo, título e contador; os botões se desenham sozinhos por cima. */
    void desenharFundo(GuiGraphics g) {
        if (!mostraLista()) {
            return;
        }
        Font fonte = Minecraft.getInstance().font;
        Ret p = lugar.painel();
        g.fill(p.x(), p.y(), p.direita(), p.base(), 0xFF000000);
        g.fill(p.x() + 1, p.y() + 1, p.direita() - 1, p.base() - 1, 0xFFC6C6C6);
        int centro = p.x() + p.largura() / 2;
        int util = p.largura() - 2 * Disposicao.BORDA;
        if (lugar.cabecalho() < Disposicao.CABECALHO) {
            // Sem espaço para o título.
        } else if (lugar.compacto()) {
            g.renderItem(new ItemStack(Items.ENDER_PEARL), centro - 8, p.y() - 1);
        } else {
            centralizar(g, fonte, Component.translatable("jeiteleporte.titulo").getString(), centro, p.y() + 4, util);
        }
        if (jogadores.isEmpty()) {
            String vazio = lugar.compacto() ? "0" : Component.translatable("jeiteleporte.ninguem").getString();
            centralizar(g, fonte, vazio, centro, lugar.linha(0).y() + 6, util);
        }
        if (lugar.paginas() > 1 && !lugar.compacto()) {
            centralizar(g, fonte, (pagina + 1) + "/" + lugar.paginas(), centro, lugar.anterior().y() + 2, util);
        }
    }

    private static void centralizar(GuiGraphics g, Font fonte, String texto, int centro, int y, int largura) {
        String cabe = encurtar(fonte, texto, largura);
        g.drawString(fonte, cabe, centro - fonte.width(cabe) / 2, y, 0xFF404040, false);
    }

    static String encurtar(Font fonte, String texto, int largura) {
        if (fonte.width(texto) <= largura) {
            return texto;
        }
        return fonte.plainSubstrByWidth(texto, Math.max(0, largura - fonte.width("..."))) + "...";
    }
}
