package jeiteleporte;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class JogadoresTest {
    private static Jogadores.Jogador j(int id, String nome) {
        return new Jogadores.Jogador(new UUID(0, id), nome);
    }

    @Test
    void tiraOProprioJogadorEOrdena() {
        var lista = Jogadores.outros(List.of(j(1, "zeca"), j(2, "Eu"), j(3, "Ana"), j(4, "bia")), new UUID(0, 2));
        assertEquals(List.of("Ana", "bia", "zeca"), lista.stream().map(Jogadores.Jogador::nome).toList());
    }

    @Test
    void sozinhoFicaVazio() {
        assertEquals(List.of(), Jogadores.outros(List.of(j(2, "Eu")), new UUID(0, 2)));
    }

    @Test
    void comandoUsaAspasSoQuandoPrecisa() {
        assertEquals("tp Ana_1", Jogadores.comando("Ana_1"));
        assertEquals("tp \"Zé Bia\"", Jogadores.comando("Zé Bia"));
        assertEquals("tp \"a\\\"b\"", Jogadores.comando("a\"b"));
    }
}
