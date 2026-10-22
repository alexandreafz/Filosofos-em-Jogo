package com.alexandre.filosofos;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class DueloTest {

    static Baralho baralho() throws IOException {
        return Baralho.ler(ler("cartas.csv"), ler("confrontos.csv"), ler("sinteses.csv"));
    }

    private static String ler(String nome) throws IOException {
        return new String(Files.readAllBytes(Paths.get("src/main/assets/baralho/" + nome)), StandardCharsets.UTF_8);
    }

    @Test
    public void baralhoQueVemNoApp() throws IOException {
        Baralho b = baralho();
        assertEquals(6, b.cartas.size());
        Baralho.Carta hume = b.carta("hume"), descartes = b.carta("descartes");
        assertTrue(b.vantagem(hume, descartes));
        assertFalse(b.vantagem(descartes, b.carta("kant")));
        for (Baralho.Carta c : b.cartas) {
            assertEquals(c.id, 2, c.afirmacoes.size());
            for (String id : c.forteContra) assertNotNull(c.id + "→" + id, b.carta(id));
        }
    }

    @Test
    public void objecaoDoConfrontoOuDefesaDaTese() throws IOException {
        Baralho b = baralho();
        Baralho.Pergunta p = b.pergunta(b.carta("hume"), b.carta("descartes"), new Random(1));
        assertTrue(p.objecao);
        assertEquals(4, p.alternativas.size());
        assertTrue(p.alternativas.get(p.certa).startsWith("De que impressão vem essa ideia?"));

        // sem confronto escrito (Kant contra Locke): reconhecer uma afirmação do próprio Kant
        for (int s = 0; s < 20; s++) {
            Baralho.Pergunta d = b.pergunta(b.carta("kant"), b.carta("locke"), new Random(s));
            assertFalse(d.objecao);
            assertEquals(4, d.alternativas.size());
            assertEquals(4, new HashSet<>(d.alternativas).size());
            assertTrue(b.carta("kant").afirmacoes.contains(d.alternativas.get(d.certa)));
        }
    }

    @Test
    public void alternativaCertaMudaDeLugar() throws IOException {
        Baralho b = baralho();
        Set<Integer> lugares = new HashSet<>();
        for (int s = 0; s < 30; s++) lugares.add(b.pergunta(b.carta("kant"), b.carta("hume"), new Random(s)).certa);
        assertTrue(lugares.size() > 1);
    }

    @Test
    public void rodadasPontosEVencedor() throws IOException {
        Baralho b = baralho();
        Duelo d = new Duelo(b, "Azul", "Laranja", new Random(5));
        assertEquals(3, d.rodadas);
        assertEquals(3, d.maos.get(0).size());
        Set<String> todas = new HashSet<>();
        for (int k = 0; k < 2; k++) for (Baralho.Carta c : d.maos.get(k)) todas.add(c.id);
        assertEquals(6, todas.size());   // as mãos não repetem cartas

        for (int r = 0; r < 3; r++) {
            d.escolher(0, d.maos.get(0).get(0));
            d.escolher(1, d.maos.get(1).get(0));
            d.revelar();
            // a dupla 0 sempre acerta, a 1 sempre erra
            assertTrue(d.responder(0, d.perguntas[0].certa));
            assertFalse(d.responder(1, (d.perguntas[1].certa + 1) % 4));
            assertEquals(Duelo.PONTOS_ACERTO + (d.vantagem(0) ? Duelo.PONTOS_VANTAGEM : 0), d.pontos(0));
            assertEquals(0, d.pontos(1));
            assertEquals(0, d.fecharRodada());
            assertEquals(r < 2, d.proximaRodada());
        }
        assertEquals(3, d.vitorias[0]);
        assertEquals(0, d.vencedor());
        assertTrue(d.maos.get(0).isEmpty());
    }

    @Test
    public void empateMostraSintese() throws IOException {
        Baralho b = baralho();
        Duelo d = new Duelo(b, "A", "B", new Random(2));
        d.escolher(0, d.maos.get(0).get(0));
        d.escolher(1, d.maos.get(1).get(0));
        d.revelar();
        d.responder(0, (d.perguntas[0].certa + 1) % 4);
        d.responder(1, (d.perguntas[1].certa + 1) % 4);
        assertEquals(-1, d.fecharRodada());
        assertEquals(1, d.empates);
        assertFalse(b.sintese(d.escolhidas[0], d.escolhidas[1]).isEmpty());
        assertTrue(b.sintese(b.carta("hume"), b.carta("descartes")).contains("Kant"));
        assertTrue(b.sintese(b.carta("descartes"), b.carta("hume")).contains("Kant"));   // a ordem não importa
    }
}
