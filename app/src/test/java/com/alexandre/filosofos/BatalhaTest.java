package com.alexandre.filosofos;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Random;

public class BatalhaTest {

    static List<Personagem> todos() throws IOException {
        return Personagem.ler(ConfigTest.ler("src/main/assets/rpg/personagens.csv"));
    }

    private static Batalha batalha(String a, String b, long semente) throws IOException {
        List<Personagem> t = todos();
        return new Batalha(Personagem.achar(t, a), "Azul", false, Personagem.achar(t, b), "Laranja", false,
                new Random(semente));
    }

    @Test
    public void personagensQueVemNoApp() throws IOException {
        List<Personagem> t = todos();
        assertEquals(9, t.size());
        assertEquals("tales", t.get(0).id);         // ordem cronológica = ordem da campanha
        assertEquals("aristoteles", t.get(8).id);
        for (Personagem p : t) {
            assertEquals(p.id, 6, p.afirmacoes.size());
            assertTrue(p.id, p.escola.equals("Physis") || p.escola.equals("Logos") || p.escola.equals("Ágora"));
        }
    }

    @Test
    public void vantagensDeEscolaEHistoricas() throws IOException {
        List<Personagem> t = todos();
        Personagem tales = Personagem.achar(t, "tales"), pitagoras = Personagem.achar(t, "pitagoras");
        Personagem socrates = Personagem.achar(t, "socrates"), parmenides = Personagem.achar(t, "parmenides");
        Personagem democrito = Personagem.achar(t, "democrito"), heraclito = Personagem.achar(t, "heraclito");
        assertTrue(Batalha.vantagem(pitagoras, heraclito) || Batalha.vantagem(parmenides, tales));   // Logos > Physis
        assertTrue(Batalha.vantagem(tales, socrates));          // Physis > Ágora
        assertTrue(Batalha.vantagem(socrates, pitagoras));      // Ágora > Logos
        assertTrue(Batalha.vantagem(democrito, parmenides));    // histórica, contra a escola
        assertTrue(Batalha.vantagem(heraclito, pitagoras));     // Heráclito criticou Pitágoras
        assertFalse(Batalha.vantagem(tales, heraclito));        // mesma escola
    }

    @Test
    public void perguntaSobreOProprioFilosofo() throws IOException {
        List<Personagem> t = todos();
        for (int s = 0; s < 20; s++) {
            Batalha b = batalha("parmenides", "heraclito", s);
            Baralho.Pergunta p = b.pergunta(0, t);
            assertEquals(4, new HashSet<>(p.alternativas).size());
            assertTrue(Personagem.achar(t, "parmenides").afirmacoes.contains(p.alternativas.get(p.certa)));
        }
    }

    @Test
    public void escudoDePlataoAnulaUmGolpe() throws IOException {
        Batalha b = batalha("platao", "aristoteles", 1);
        b.habilidade();                 // Platão: Mundo das Ideias
        assertTrue(b.lados[0].escudo);
        assertEquals(1, b.vez);
        b.golpe();                      // Aristóteles bate no escudo
        assertEquals(Batalha.VIDA, b.lados[0].vida);
        assertFalse(b.lados[0].escudo);
        assertTrue(b.lados[0].espera > 0);   // a habilidade espera alguns turnos
    }

    @Test
    public void especialErradoSaiFracoESemEfeito() throws IOException {
        Batalha certa = batalha("socrates", "tales", 2), errada = batalha("socrates", "tales", 2);
        certa.especial(true);
        errada.especial(false);
        assertTrue(certa.lados[1].confuso);
        assertFalse(errada.lados[1].confuso);
        assertTrue(errada.lados[1].vida > certa.lados[1].vida);
    }

    @Test
    public void parmenidesResisteUmaVez() throws IOException {
        Batalha b = batalha("parmenides", "democrito", 3);
        b.habilidade();                 // O ser não pode deixar de ser
        b.lados[0].vida = 5;
        b.especial(true);               // Demócrito: Átomos e vazio (e vantagem histórica)
        assertEquals(1, b.lados[0].vida);
        assertFalse(b.acabou());
        assertFalse(b.lados[0].cogito);
    }

    @Test
    public void tudoFluiDesfazOsReforcos() throws IOException {
        Batalha b = batalha("heraclito", "empedocles", 4);
        b.golpe();                      // Heráclito
        b.habilidade();                 // Empédocles: Quatro raízes (força)
        assertTrue(b.lados[1].forca > 0);
        b.habilidade();                 // Heráclito: Tudo flui
        assertEquals(0, b.lados[1].forca);
    }

    @Test
    public void atomosAtravessamOEscudo() throws IOException {
        Batalha b = batalha("platao", "democrito", 6);
        b.habilidade();                 // Platão: escudo
        b.especial(true);               // Demócrito: o golpe passa
        assertFalse(b.lados[0].escudo);
        assertTrue(b.lados[0].vida < Batalha.VIDA);
    }

    @Test
    public void batalhaContraOComputadorTerminaComVencedor() throws IOException {
        List<Personagem> t = todos();
        for (int s = 0; s < 40; s++) {
            Batalha b = new Batalha(t.get(s % t.size()), "PC1", true, t.get((s + 3) % t.size()), "PC2", true,
                    new Random(s));
            int turnos = 0;
            while (!b.acabou() && turnos++ < 500) b.jogarComputador();
            assertTrue("semente " + s, b.acabou());
            assertEquals(0, b.lados[1 - b.vencedor].vida);
        }
    }

    @Test
    public void golpeSimplesEsperaTresTurnos() throws IOException {
        Batalha b = batalha("tales", "platao", 7);
        b.golpe();                       // Tales
        assertEquals(3, b.lados[0].esperaGolpe);
        b.golpe();                       // Platão
        assertFalse(b.golpePronto());    // Tales espera
        int vida = b.lados[1].vida;
        b.golpe();                       // não acontece nada
        assertEquals(vida, b.lados[1].vida);
        assertEquals(0, b.vez);
        for (int i = 0; i < 3; i++) {    // três turnos de Tales (com especial) e de Platão
            b.especial(true);
            if (b.acabou()) return;
            b.especial(true);
            if (b.acabou()) return;
        }
        assertTrue(b.golpePronto());
    }

    @Test
    public void questoesDaTrilhaDoFilosofoEntramNasPerguntas() throws IOException {
        Batalha b = batalha("tales", "platao", 8);
        b.banco = Questao.lerBanco("id,trilha,conceito,nivel,autor,enunciado,a,b,c,d,gabarito\n"
                + "Q1,Tales,Arché,1,,\"Para Tales, o princípio de tudo é\",água,fogo,ar,terra,A\n"
                + "Q2,Kant,Dever,1,,Outra trilha,a,b,c,d,A\n");
        boolean viu = false;
        for (int s = 0; s < 30; s++) {
            Baralho.Pergunta p = b.pergunta(0, todos());
            if (p.enunciado.contains("trilha Tales")) {
                viu = true;
                assertEquals("água", p.alternativas.get(p.certa));
            }
            assertFalse(p.enunciado.contains("Outra trilha"));
        }
        assertTrue(viu);
        assertTrue(Batalha.trilhaDe("Tales", Personagem.achar(todos(), "tales")));
        assertFalse(Batalha.trilhaDe("Platão", Personagem.achar(todos(), "tales")));
    }
}
