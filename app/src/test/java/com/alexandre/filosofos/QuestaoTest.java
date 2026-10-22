package com.alexandre.filosofos;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.IOException;
import java.util.List;

public class QuestaoTest {

    @Test
    public void bancoDeExemplo() throws IOException {
        List<Questao> qs = Questao.lerBanco(ConfigTest.ler("src/main/assets/exemplo/banco.csv"));
        Config c = Config.ler(ConfigTest.ler("src/main/assets/exemplo/config.csv"));
        assertEquals(8, qs.size());
        for (Questao q : qs) {
            assertEquals(q.id, 4, q.alternativas.size());
            assertEquals(q.id, 4, q.comentarios.size());
            assertTrue(q.id, !q.pista.isEmpty() && !q.missao.isEmpty());
            Config.Trilha t = c.trilha(q.trilha);
            assertTrue(q.id + " trilha", t != null);
            assertTrue(q.id + " conceito " + q.conceito, t.conceito(q.conceito) != null);
        }
        Questao kant = qs.get(0);
        assertEquals("EX01", kant.id);
        assertEquals(1, kant.correta);
        assertEquals(2, kant.nivel);
    }

    @Test
    public void ignoraLinhasIncompletasEAceitaTresAlternativas() {
        String csv = "id,trilha,conceito,nivel,enunciado,a,b,c,d,gabarito,comentario_a\n"
                + "Q1,Kant,Autonomia,2 — médio,Pergunta?,x,y,z,,C,porque\n"
                + "Q2,Kant,Autonomia,1,,x,y,z,w,A,\n"          // sem enunciado
                + "Q3,Kant,Autonomia,1,Outra?,x,y,,,D,\n"        // gabarito fora das alternativas
                + "Q4,Kant,Autonomia,1,Mais uma?,x,y,z,w,,\n";   // sem gabarito
        List<Questao> qs = Questao.lerBanco(csv);
        assertEquals(1, qs.size());
        assertEquals(3, qs.get(0).alternativas.size());
        assertEquals(2, qs.get(0).nivel);
        assertEquals("porque", qs.get(0).comentario(0));
        assertEquals("", qs.get(0).comentario(2));
    }
}
