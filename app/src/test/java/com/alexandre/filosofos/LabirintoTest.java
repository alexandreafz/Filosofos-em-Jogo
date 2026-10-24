package com.alexandre.filosofos;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.json.JSONObject;
import org.junit.Test;

import java.io.IOException;
import java.util.HashSet;
import java.util.Random;

public class LabirintoTest {

    static Baralho falacias() throws IOException {
        return Baralho.lerFalacias(ConfigTest.ler("src/main/assets/falacias/falacias.csv"),
                ConfigTest.ler("src/main/assets/falacias/argumentos.csv"));
    }

    @Test
    public void baralhoDeFalaciasQueVemNoApp() throws IOException {
        Baralho b = falacias();
        assertTrue(b.falacias);
        assertEquals(24, b.cartas.size());
        assertEquals(48, b.quantosConfrontos());   // 2 argumentos por falácia
        Baralho.Carta esp = b.carta("espantalho");
        assertEquals("Espantalho", esp.filosofo);
        assertEquals("Truque de debate", esp.corrente);
        assertFalse(b.vantagem(esp, b.carta("ad-hominem")));   // no Labirinto não há vantagem
    }

    @Test
    public void desmascararAFalaciaDaOutraDupla() throws IOException {
        Baralho b = falacias();
        for (int s = 0; s < 20; s++) {
            Baralho.Pergunta p = b.pergunta(b.carta("ad-hominem"), b.carta("falso-dilema"), new Random(s));
            assertEquals(4, p.alternativas.size());
            assertEquals(4, new HashSet<>(p.alternativas).size());
            assertEquals("Falso dilema", p.alternativas.get(p.certa));   // a falácia da OUTRA dupla
            assertTrue(p.enunciado, p.enunciado.contains("Qual falácia ele comete?"));
            assertTrue(p.explicacao.startsWith("Falso dilema: "));
        }
        // falácia sem argumento de exemplo: reconhecer pela definição
        Baralho so = Baralho.lerFalacias("id,nome,definicao,categoria,cor,explicacao\na,Primeira,Def A,X,#fff,E\n"
                + "b,Segunda,Def B,X,#fff,E\n", "falacia,argumento,explicacao\n");
        Baralho.Pergunta p = so.pergunta(so.carta("a"), so.carta("b"), new Random(1));
        assertTrue(p.enunciado.contains("Def B"));
        assertEquals("Segunda", p.alternativas.get(p.certa));
    }

    @Test
    public void desmascararVale2EEnganarVale1() throws IOException {
        Duelo d = new Duelo(falacias(), "A", "B", new Random(3));
        assertEquals(3, d.rodadas);
        d.escolher(0, d.maos.get(0).get(0));
        d.escolher(1, d.maos.get(1).get(0));
        d.revelar();
        d.responder(0, d.perguntas[0].certa);                     // A desmascara
        d.responder(1, (d.perguntas[1].certa + 1) % 4);           // B cai no truque de A
        assertEquals(Duelo.PONTOS_ACERTO + Duelo.PONTOS_ENGANO, d.pontos(0));
        assertEquals(0, d.pontos(1));
        assertEquals(0, d.fecharRodada());
        assertTrue(d.baralho.sintese(d.escolhidas[0], d.escolhidas[1]).startsWith("Empate."));
    }

    @Test
    public void emRedeAsCartasSoAparecemNoResultado() throws Exception {
        Partida p = new Partida(new Duelo(falacias(), "A", "B", new Random(8)), 2);
        p.conectar(1, true);
        p.comecar();
        String minha = p.duelo.maos.get(1).get(0).id, dela = p.duelo.maos.get(0).get(0).id;
        p.escolherCarta(0, dela);
        p.escolherCarta(1, minha);
        JSONObject arg = p.estado(1);
        assertEquals("ARGUMENTO", arg.getString("fase"));
        assertTrue(arg.getBoolean("falacias"));
        assertFalse(arg.has("mesa"));   // a carta da outra dupla é a resposta: não pode aparecer
        assertTrue(arg.getJSONObject("cartas").has(minha));
        assertFalse(arg.getJSONObject("cartas").has(dela));   // nem descrita no estado
        p.responder(0, 0);
        p.responder(1, 0);
        JSONObject res = p.estado(1);
        assertTrue(res.has("mesa"));
        assertTrue(res.getJSONObject("cartas").has(dela));
    }

    @Test
    public void labirintoDepoisDosDuelosDaAgora() {
        Config c = Config.ler("patente,Mestre,600\ntrilha,Kant\nduelos_nivel3,3\n");
        Dupla d = new Dupla("3º A", 1);
        d.somar("Kant", 600);   // coruja e Ágora
        assertTrue(Insignia.agora(c, d));
        assertFalse(Insignia.labirinto(c, d));
        d.duelosAgora = 3;
        assertTrue(Insignia.labirinto(c, d));
        Dupla nova = Dupla.deJson(d.paraJson(), "3º A", 1);
        assertEquals(3, nova.duelosAgora);
        assertTrue(Insignia.labirinto(Config.ler("labirinto_livre,sim\n"), new Dupla("3º A", 2)));
    }

    @Test
    public void escolaDeAtenasDepoisDosDuelosDoLabirinto() {
        Config c = Config.ler("patente,Mestre,600\ntrilha,Kant\nduelos_nivel3,3\nduelos_nivel4,2\n");
        Dupla d = new Dupla("3º A", 1);
        d.somar("Kant", 600);
        d.duelosAgora = 3;                       // Labirinto liberado
        assertTrue(Insignia.labirinto(c, d));
        assertFalse(Insignia.escola(c, d));
        d.duelosLabirinto = 2;
        assertTrue(Insignia.escola(c, d));
        Dupla nova = Dupla.deJson(d.paraJson(), "3º A", 1);
        assertEquals(2, nova.duelosLabirinto);
        assertTrue(Insignia.escola(Config.ler("nivel4_livre,sim\n"), new Dupla("3º A", 2)));
    }
}
