# Próximas etapas

## Outras versões do Minecraft

Situação: **não iniciado**. Hoje o mod só existe para Forge 1.20.1.

### A decidir

- Quais versões do Minecraft, e em qual ordem.
- Para cada uma, qual carregador usar (Forge, NeoForge ou Fabric). O JEI precisa existir para a combinação escolhida.
- Como organizar o código: um ramo por versão ou um projeto com uma parte comum.

### O que deve mudar pouco

Estas classes têm só regras próprias, não dependem do código do jogo e já têm testes automáticos:

- `Disposicao` e `Ret`: onde o painel e as linhas cabem na tela.
- `Espera`: prazo da resposta do servidor.
- `Chegada`: quando trazer o jogador de volta.
- `Jogadores`: quem aparece na lista e em que ordem.

### O que precisa ser conferido em cada versão

- `Casa`: os nomes `SpawnX`, `SpawnY`, `SpawnZ`, `SpawnDimension` e `SpawnForced` nos dados do jogador, e a sintaxe de `/execute`, `/tp` e `/spreadplayers`.
- `Painel`: o pedido dos dados do jogador ao servidor (o mesmo do F3+I) e o nível de permissão exigido.
- `BotaoLinha`, `BotaoJogador` e `BotaoCasa`: o desenho dos botões, do ícone e da cabeça do jogador.
- `PluginJei`: a API do JEI.
- `Eventos`, `JeiTeleporte` e `mods.toml`: os eventos e o formato do carregador.
- `build.gradle`: versão do Java, do carregador e do JEI.

### Quando considerar uma versão pronta

- Teleporte até outro jogador, na mesma dimensão e em outra.
- **Casa** com cama, sem cama, com cama destruída, com âncora e com o lugar tapado.
- Mundo de um jogador, LAN (convidado com o mod e anfitrião sem ele) e servidor dedicado.
- Sem permissão, o botão não aparece.
- Escalas de interface 1 a 3, com o livro de receitas aberto.
