package com.alexandre.filosofos;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class SessaoTest {

    private static Config config() {
        return Config.ler("rodadas,3\nnova_tentativa,50\npontos_nivel,1,40\npontos_nivel,2,60\n"
                + "patente,Curioso,1\npatente,Aprendiz,100\ncodigo,abc\n"
                + "trilha,Kant,Dever\nconceito,Kant,Autonomia,\nconceito,Kant,Dever e inclinação,\n"
                + "campo_resultados,codigo,entry.1\ncampo_resultados,acertos,entry.2\n"
                + "campo_resultados,conceitos,entry.3\ncampo_resultados,erradas,entry.4\n"
                + "campo_resultados,pontos_trilha,entry.5\ncampo_resultados,patente,entry.6\n");
    }

    private static List<Questao> banco() {
        StringBuilder csv = new StringBuilder("id,trilha,conceito,nivel,enunciado,a,b,c,d,gabarito\n");
        for (int i = 1; i <= 5; i++) {
            csv.append("K").append(i).append(",Kant,").append(i % 2 == 0 ? "Autonomia" : "Dever e inclinação")
                    .append(",").append(i == 1 ? 2 : 1).append(",P").append(i).append("?,a,b,c,d,A\n");
        }
        csv.append("R1,Rousseau,Vontade geral,1,P?,a,b,c,d,A\n");
        return Questao.lerBanco(csv.toString());
    }

    @Test
    public void escolhePrimeiroAsNovasDepoisAsErradas() {
        Dupla d = new Dupla("3º A", 3);
        List<Questao> b = banco();
        d.historico.put("K1", true);
        d.historico.put("K2", false);
        d.historico.put("K3", true);
        List<Questao> r = Sessao.escolher(b, "Kant", d, 3, new Random(1));
        assertEquals(3, r.size());
        List<String> ids = new ArrayList<>();
        for (Questao q : r) ids.add(q.id);
        assertTrue(ids.contains("K4") && ids.contains("K5"));
        assertEquals("K2", ids.get(2));
        for (Questao q : r) assertEquals("Kant", q.trilha);
    }

    @Test
    public void acertoErroMissaoEPontos() {
        Config c = config();
        Dupla d = new Dupla("3º A", 3);
        Sessao s = new Sessao(c, d, "Kant", banco(), new Random(7));
        assertEquals(3, s.rodadas.size());

        // rodada 1: acerta de primeira
        Questao q1 = s.questao();
        assertEquals(Sessao.Resultado.CERTA, s.responder(q1.correta));
        assertEquals(c.pontos(q1.nivel), s.pontos);
        assertTrue(s.proxima());

        // rodada 2: erra, cumpre a missão e acerta na nova tentativa (50%)
        Questao q2 = s.questao();
        int antes = s.pontos;
        assertEquals(Sessao.Resultado.MISSAO, s.responder(1));
        assertTrue(s.naNovaTentativa());
        assertEquals(Sessao.Resultado.CERTA_NA_NOVA, s.responder(q2.correta));
        assertEquals(antes + c.pontos(q2.nivel) / 2, s.pontos);
        assertTrue(s.proxima());
        assertFalse(s.naNovaTentativa());

        // rodada 3: erra duas vezes
        Questao q3 = s.questao();
        assertEquals(Sessao.Resultado.MISSAO, s.responder(1));
        assertEquals(Sessao.Resultado.ERRADA, s.responder(2));
        assertFalse(s.proxima());
        assertTrue(s.encerrada);

        assertEquals(1, s.acertosDePrimeira);
        assertEquals(1, s.acertosNaNova);
        assertEquals(3, s.erros);
        assertEquals(s.pontos, d.pontos("Kant"));
        assertEquals(Boolean.TRUE, d.historico.get(q1.id));
        assertEquals(Boolean.FALSE, d.historico.get(q2.id));
        assertEquals(2, s.erradasDePrimeira.size());
        assertTrue(s.erradasDePrimeira.contains(q3.id));
        assertTrue(s.conceitoParaRevisar() != null);

        Map<String, String> campos = s.camposResultados("1.0.0");
        assertEquals("abc", campos.get("entry.1"));
        assertEquals("1", campos.get("entry.2"));
        assertTrue(campos.get("entry.3").contains("/"));
        assertEquals(q2.id + " " + q3.id, campos.get("entry.4"));
        assertEquals(String.valueOf(d.pontos("Kant")), campos.get("entry.5"));
        assertEquals(c.patente(d.pontos("Kant")).nome, campos.get("entry.6"));
    }

    @Test
    public void semErrosNaoHaConceitoParaRevisar() {
        Config c = config();
        Dupla d = new Dupla("3º A", 3);
        Sessao s = new Sessao(c, d, "Kant", banco(), new Random(2));
        do {
            s.responder(s.questao().correta);
        } while (s.proxima());
        assertNull(s.conceitoParaRevisar());
        assertEquals(3, s.acertosDePrimeira);
    }

    @Test
    public void duplaVaiEVoltaDoJson() {
        Dupla d = new Dupla("3º A", 3);
        d.somar("Kant", 120);
        d.registrar(banco().get(0), true);
        d.registrar(banco().get(1), false);
        Dupla e = Dupla.deJson(d.paraJson(), "3º A", 3);
        assertEquals(120, e.pontos("Kant"));
        assertEquals(Boolean.TRUE, e.historico.get("K1"));
        assertEquals(Boolean.FALSE, e.historico.get("K2"));
        List<String> ordem = new ArrayList<>();
        ordem.add("Autonomia");
        ordem.add("Dever e inclinação");
        Map<String, int[]> dom = e.dominio("Kant", ordem);
        assertEquals(0, dom.get("Autonomia")[0]);
        assertEquals(1, dom.get("Dever e inclinação")[0]);
        assertFalse(e.juntarPontos("Kant", 100));
        assertTrue(e.juntarPontos("Kant", 300));
        assertEquals(300, e.pontos("Kant"));
        assertEquals(0, Dupla.deJson("{estragado", "x", 1).pontos.size());
    }

    @Test
    public void questaoRepetidaValeMenos() {
        Config c = Config.ler("rodadas,5\nnova_tentativa,50\nrepetida,25\npontos_nivel,1,40\npontos_nivel,2,60\n");
        Dupla d = new Dupla("3º A", 3);
        d.historico.put("K1", true);   // já acertou a K1 numa sessão anterior
        Sessao s = new Sessao(c, d, "Kant", banco(), new Random(3));
        Questao k1 = null, nova = null;
        for (Questao q : s.rodadas) {
            if (q.id.equals("K1")) k1 = q;
            else if (q.nivel == 1) nova = q;
        }
        assertTrue(s.repetida(k1));
        assertEquals(15, s.valor(k1));           // nível 2 = 60, repetida vale 25%
        assertEquals(8, s.valorNovaTentativa(k1));   // e a nova tentativa, metade disso
        assertFalse(s.repetida(nova));
        assertEquals(40, s.valor(nova));
        // responder durante a sessão não torna a questão "repetida" nesta mesma sessão
        while (s.questao() != nova) s.proxima();
        s.responder(nova.correta);
        assertEquals(40, s.pontos);
        assertFalse(s.repetida(nova));
    }
}
