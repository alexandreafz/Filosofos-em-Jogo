package com.alexandre.filosofos;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.json.JSONObject;
import org.junit.Test;

import java.util.Random;

public class PartidaRpgTest {

    private static PartidaRpg partida(int assentos) throws Exception {
        PartidaRpg p = new PartidaRpg(BatalhaTest.todos(), "Azul", "Laranja", assentos, new Random(9));
        for (int a = 1; a < assentos; a++) p.conectar(a, true);
        assertTrue(p.comecar());
        return p;
    }

    @Test
    public void escolhaComConsensoEBatalhaAteOFim() throws Exception {
        PartidaRpg p = partida(4);
        p.escolher(0, "platao");
        p.escolher(2, "heraclito");                 // o parceiro discorda
        assertTrue(p.discordam(0));
        p.escolher(2, "platao");
        p.escolher(1, "aristoteles");
        p.escolher(3, "aristoteles");
        assertEquals(PartidaRpg.Fase.BATALHA, p.fase);
        assertEquals("platao", p.batalha.lados[0].p.id);

        // a dupla 2 não joga fora da vez
        assertFalse(p.jogar(1, "golpe"));
        p.jogar(0, "especial");
        assertEquals(PartidaRpg.Fase.BATALHA, p.fase);
        assertFalse(p.respondendo);            // falta o voto do parceiro
        p.jogar(2, "especial");
        assertTrue(p.respondendo);
        JSONObject meu = p.estado(0), deles = p.estado(1);
        assertTrue(meu.has("pergunta"));
        assertFalse(deles.has("pergunta"));    // só a dupla da vez vê a pergunta
        int certa = p.pergunta.certa;
        p.responder(0, certa);
        p.responder(2, certa);
        assertFalse(p.respondendo);
        assertEquals(1, p.batalha.vez);
        assertTrue(p.estado(1).getJSONObject("ultima").getInt("resposta") == certa);

        int voltas = 0;
        while (p.fase == PartidaRpg.Fase.BATALHA && voltas++ < 400) {
            int d = p.batalha.vez;
            String j = p.batalha.golpePronto() ? "golpe" : "especial";   // o golpe simples espera 3 turnos
            p.jogar(d, j);
            p.jogar(d + 2, j);
            if (p.respondendo) {
                p.responder(d, p.pergunta.certa);
                p.responder(d + 2, p.pergunta.certa);
            }
        }
        assertEquals(PartidaRpg.Fase.FIM, p.fase);
        assertTrue(p.estado(0).getInt("vencedor") >= 0);
    }

    @Test
    public void comDoisCelularesUmVotoBasta() throws Exception {
        PartidaRpg p = partida(2);
        p.escolher(0, "socrates");
        p.escolher(1, "democrito");
        p.jogar(0, "habilidade");
        assertEquals(1, p.batalha.vez);
        assertFalse(p.jogar(0, "golpe"));     // não é a vez dele
    }

    @Test
    public void quemCaiDeixaOParceiroDecidir() throws Exception {
        PartidaRpg p = partida(4);
        p.escolher(0, "parmenides");
        p.conectar(2, false);
        assertEquals("parmenides", p.estado(0).getString("minhaEscolha"));
    }
}
