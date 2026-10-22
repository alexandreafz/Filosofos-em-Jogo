package com.alexandre.filosofos;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.json.JSONObject;
import org.junit.Test;

import java.io.IOException;
import java.util.Random;

public class PartidaTest {

    private static Partida partida(int assentos) throws IOException {
        Partida p = new Partida(new Duelo(DueloTest.baralho(), "Azul", "Laranja", new Random(4)), assentos);
        for (int a = 1; a < assentos; a++) p.conectar(a, true);
        assertTrue(p.comecar());
        return p;
    }

    private static String carta(Partida p, int dupla, int i) {
        return p.duelo.maos.get(dupla).get(i).id;
    }

    @Test
    public void salaSoComecaCheia() throws Exception {
        Partida p = new Partida(new Duelo(DueloTest.baralho(), "A", "B", new Random(1)), 4);
        assertEquals(1, p.livre());
        p.conectar(1, true);
        p.conectar(2, true);
        assertFalse(p.comecar());
        assertEquals(3, p.livre());
        p.conectar(3, true);
        assertTrue(p.completa());
        assertTrue(p.comecar());
        assertEquals(Partida.Fase.ESCOLHA, p.fase);
    }

    @Test
    public void doisCelularesUmaRodadaInteira() throws Exception {
        Partida p = partida(2);
        assertTrue(p.escolherCarta(0, carta(p, 0, 0)));
        assertFalse(p.escolherCarta(0, carta(p, 1, 0)));   // carta da outra dupla não vale
        assertEquals(Partida.Fase.ESCOLHA, p.fase);
        p.escolherCarta(1, carta(p, 1, 2));
        assertEquals(Partida.Fase.ARGUMENTO, p.fase);

        p.responder(0, p.duelo.perguntas[0].certa);
        p.responder(1, (p.duelo.perguntas[1].certa + 1) % 4);
        assertEquals(Partida.Fase.RESULTADO, p.fase);
        assertEquals(1, p.duelo.vitorias[0]);

        p.pronto(0);
        assertEquals(Partida.Fase.RESULTADO, p.fase);
        p.pronto(1);
        assertEquals(Partida.Fase.ESCOLHA, p.fase);
        assertEquals(1, p.duelo.rodada);
        assertEquals(2, p.duelo.maos.get(0).size());
    }

    @Test
    public void quatroCelularesSoValeComConsenso() throws Exception {
        Partida p = partida(4);
        String a = carta(p, 0, 0), b = carta(p, 0, 1);
        p.escolherCarta(0, a);
        p.escolherCarta(2, b);   // o parceiro marcou outra
        assertTrue(p.discordam(0));
        assertTrue(p.estado(0).getBoolean("discordam"));
        assertEquals(b, p.estado(0).getString("votoParceiro"));
        p.escolherCarta(2, a);   // conversaram
        assertFalse(p.discordam(0));
        assertTrue(p.estado(2).getBoolean("confirmada"));
        assertTrue(p.estado(1).getBoolean("outraConfirmada"));
        assertFalse(p.escolherCarta(0, b));   // depois de confirmada, não muda

        p.escolherCarta(1, carta(p, 1, 0));
        assertEquals(Partida.Fase.ESCOLHA, p.fase);   // falta o outro membro da dupla 2
        p.escolherCarta(3, carta(p, 1, 0));
        assertEquals(Partida.Fase.ARGUMENTO, p.fase);
        assertEquals(a, p.duelo.escolhidas[0].id);
    }

    @Test
    public void quemCaiDeixaOParceiroDecidir() throws Exception {
        Partida p = partida(4);
        p.escolherCarta(0, carta(p, 0, 0));
        assertFalse(p.estado(0).getBoolean("confirmada"));
        p.conectar(2, false);   // o parceiro caiu: o voto que já estava vale sozinho
        assertTrue(p.estado(0).getBoolean("confirmada"));
        assertEquals(2, p.livre());   // o assento dele fica livre para voltar
    }

    @Test
    public void cadaCelularSoVeOQuePode() throws Exception {
        Partida p = partida(2);
        JSONObject e = p.estado(1);
        assertEquals(1, e.getInt("dupla"));
        assertEquals(carta(p, 1, 0), e.getJSONArray("mao").getString(0));
        assertFalse(e.has("mesa"));   // as cartas só aparecem depois das duas escolhas
        p.escolherCarta(0, carta(p, 0, 0));
        assertFalse(p.estado(1).has("meuVoto"));
        p.escolherCarta(1, carta(p, 1, 0));
        JSONObject arg = p.estado(1);
        assertTrue(arg.has("mesa"));
        String outra = arg.getJSONArray("mesa").getString(0);   // a carta da outra dupla vem descrita no estado
        assertEquals(p.duelo.escolhidas[0].filosofo, Partida.carta(arg, outra).filosofo);
        assertFalse(arg.getJSONObject("pergunta").has("certa"));   // o gabarito só no resultado
        p.responder(0, 0);
        p.responder(1, 0);
        JSONObject res = p.estado(0).getJSONObject("resultado");
        assertTrue(res.getJSONArray("perguntas").getJSONObject(1).has("explicacao"));
    }

    @Test
    public void duelaAteOFim() throws Exception {
        Partida p = partida(2);
        for (int r = 0; r < 3; r++) {
            p.escolherCarta(0, carta(p, 0, 0));
            p.escolherCarta(1, carta(p, 1, 0));
            p.responder(0, p.duelo.perguntas[0].certa);
            p.responder(1, p.duelo.perguntas[1].certa);
            p.pronto(0);
            p.pronto(1);
        }
        assertEquals(Partida.Fase.FIM, p.fase);
        assertTrue(p.estado(0).has("vencedor"));
    }
}
