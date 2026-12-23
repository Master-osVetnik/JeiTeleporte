# JEI Teleporte

Mod para Minecraft Forge 1.20.1 que põe, ao lado do [JEI](https://github.com/mezz/JustEnoughItems), um botão para se teleportar para casa ou até outro jogador. Feito por [Master-osVetnik](https://github.com/Master-osVetnik).

Foi pensado para mundos LAN entre amigos, em que todos podem usar trapaças.

## O que faz

- No inventário (sobrevivência ou criativo), mostra um botão com uma pérola do ender no canto inferior esquerdo, logo acima dos botões do JEI.
- O botão abre a lista de quem está online, com a cabeça e o nome de cada um. A lista se atualiza quando alguém entra ou sai e tem páginas quando há muita gente.
- Clicar em um jogador teleporta até ele, mesmo em outra dimensão, e fecha o inventário.
- A primeira linha da lista, **Casa**, leva ao ponto de renascimento do próprio jogador: a última cama usada ou a âncora de renascimento, mesmo em outra dimensão. Quem ainda não tem cama vai ao ponto inicial do mundo, e uma mensagem avisa.
- O JEI desvia seus itens para não ficar embaixo da lista.
- Os textos estão em português e inglês.
- Também responde a controle, com o [Controllable](https://github.com/MrCrayfish/Controllable) (opcional, testado na 0.21.9).

O mod só envia comandos do próprio jogo (`/tp`, `/execute` e `/spreadplayers`), como se fossem digitados no chat. Para achar a casa, pede ao servidor os dados do próprio jogador, como faz o atalho F3+I. Quem decide se tudo isso vale é o servidor. Sem permissão de operador (nível 2 ou mais), o botão nem aparece.

## Como usar

1. Abra o inventário e clique na pérola do ender, no canto inferior esquerdo.
2. Clique em **Casa** ou no nome de um jogador.

Se o botão não aparecer, falta permissão para usar comandos: veja [Como liberar no mundo LAN](#como-liberar-no-mundo-lan).

## Requisitos

| Mod | Versão testada |
|---|---|
| Forge | 1.20.1-47.4.28 |
| JEI | 15.20.0.130 |

Só precisa ser instalado por quem quer usar o botão. O servidor, o anfitrião e os outros jogadores não precisam dele.

## Como liberar no mundo LAN

Ao abrir o mundo, o anfitrião deve escolher **Abrir em LAN** e marcar **Permitir trapaças: Sim**. Isso libera os comandos para todos que entrarem, não só o teleporte.

Se o mundo já foi aberto sem trapaças, é preciso sair dele e abrir de novo. Em um servidor dedicado, use `/op <nome>`.

## Problemas conhecidos

- O teleporte é o do próprio jogo e não verifica o destino: ir até alguém que está voando pode terminar em queda.
- **Casa** leva para cima da cama ou da âncora, não para o lado. Com teto muito baixo, o jogador chega rastejando.
- Se a cama foi destruída, **Casa** ainda leva ao lugar onde ela estava, porque o jogo guarda esse ponto até a pessoa dormir em outra cama ou renascer.
- Se o lugar da cama foi tapado por blocos, o jogador volta sozinho em menos de um segundo para onde estava, com um aviso, e pode perder um pouco de vida.
- Em telas pequenas, com o livro de receitas aberto, a lista mostra só as cabeças. O nome aparece ao passar o cursor.
- Com a lista aberta e muitos jogadores, o JEI pode mover os próprios favoritos para o lado.
- O botão some junto com o JEI quando ele é escondido (Ctrl+O).

## Próximas etapas

- [ ] Levar o mod para outras versões do Minecraft. Ainda não começou; as versões serão escolhidas depois.

O que já se sabe sobre esse trabalho está em [PROXIMAS-ETAPAS.md](PROXIMAS-ETAPAS.md). O que mudou em cada versão está em [CHANGELOG.md](CHANGELOG.md).

## Compilar

Requer Java 17. Rode `./gradlew build`; a API do JEI é baixada do repositório oficial. O mod sai em `build/libs/`.

## Licença

[PolyForm Noncommercial 1.0.0](LICENSE.md). Em resumo:

- **Pode:** usar, modificar e compartilhar, com ou sem mudanças, para fins não comerciais.
- **Não pode:** vender ou usar comercialmente.
- **Ao compartilhar:** inclua a licença e o aviso de copyright (`Required Notice`).

O resumo é só um guia; o que vale é o texto da licença.

Projeto não oficial, sem vínculo com os autores do JEI. Desenvolvido com o auxílio do Claude Code.
