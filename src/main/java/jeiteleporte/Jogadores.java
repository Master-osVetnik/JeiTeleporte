package jeiteleporte;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** Regras da lista de jogadores, sem depender do Minecraft. */
final class Jogadores {
    record Jogador(UUID id, String nome) {}

    private Jogadores() {}

    /** Todos menos o próprio jogador, em ordem alfabética. */
    static List<Jogador> outros(Collection<Jogador> online, UUID eu) {
        return online.stream()
                .filter(j -> !j.id().equals(eu))
                .sorted(Comparator.comparing(Jogador::nome, String.CASE_INSENSITIVE_ORDER).thenComparing(Jogador::id))
                .toList();
    }

    /** Comando enviado ao servidor, sem a barra. */
    static String comando(String nome) {
        // Fora destes caracteres (nomes offline com acento ou espaço), o comando exige aspas.
        if (nome.matches("[0-9A-Za-z_.+-]+")) {
            return "tp " + nome;
        }
        return "tp \"" + nome.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }
}
