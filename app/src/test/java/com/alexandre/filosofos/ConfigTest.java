package com.alexandre.filosofos;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

public class ConfigTest {

    static String ler(String caminho) throws IOException {
        return new String(Files.readAllBytes(Paths.get(caminho)), StandardCharsets.UTF_8);
    }

    @Test
    public void exemploQueVemNoApp() throws IOException {
        Config c = Config.ler(ler("src/main/assets/exemplo/config.csv"));
        assertEquals(4, c.trilhas.size());
        assertEquals("Kant", c.trilhas.get(0).nome);
        assertEquals("Dever e autonomia", c.trilhas.get(0).subtitulo);
        for (Config.Trilha t : c.trilhas) {
            assertEquals(5, t.conceitos.size());
            for (Config.Conceito k : t.conceitos) assertTrue(k.nome, !k.descricao.isEmpty());
        }
        assertEquals(6, c.rodadas);
        assertEquals(60, c.pontos(2));
        assertEquals(4, c.patentes.size());
        assertTrue(!c.temFormQuestoes());
        assertTrue(!c.temFormResultados());
    }

    @Test
    public void patentes() {
        Config c = Config.ler("patente,Mestre,600\npatente,Curioso,1\npatente,Aprendiz,150\npatente,Avançado,350\n");
        assertNull(c.patente(0));
        assertEquals("Curioso", c.patente(1).nome);
        assertEquals("Aprendiz", c.proxima(1).nome);
        assertEquals("Avançado", c.patente(520).nome);
        assertEquals("Mestre", c.proxima(520).nome);
        assertNull(c.proxima(600));
    }

    @Test
    public void linkPreenchido() {
        Config c = Config.ler("form_questoes,https://docs.google.com/forms/d/e/XYZ/viewform\n"
                + "trilha,Kant,Dever\n"
                + "campo_questoes,turma,entry.1\ncampo_questoes,dupla,entry.2\n"
                + "campo_questoes,trilha,entry.3\ncampo_questoes,conceito:Kant,entry.4\n");
        assertEquals("https://docs.google.com/forms/d/e/XYZ/viewform?usp=pp_url&entry.1=3%C2%BA+A"
                        + "&entry.2=3&entry.3=Kant&entry.4=Dever+e+inclina%C3%A7%C3%A3o",
                c.linkCriarQuestao("3º A", 3, "Kant", "Dever e inclinação"));
        // sem conceito: não põe o campo
        assertEquals("https://docs.google.com/forms/d/e/XYZ/viewform?usp=pp_url&entry.1=1%C2%BA+B&entry.3=Kant",
                c.linkCriarQuestao("1º B", 0, "Kant", null));
    }

    @Test
    public void versaoMinima() {
        assertTrue(Config.compararVersoes("1.4.2", "1.4.3") < 0);
        assertTrue(Config.compararVersoes("1.4.10", "1.4.3") > 0);
        assertEquals(0, Config.compararVersoes("1.4", "1.4.0"));
        Config c = Config.ler("versao_minima,1.4.3\n");
        assertTrue(c.versaoAntiga("1.4.2"));
        assertTrue(!c.versaoAntiga("1.4.3") && !c.versaoAntiga("2.0"));
        assertTrue(!Config.ler("versao_minima,\n").versaoAntiga("1.0.0"));   // vazia: qualquer versão
    }
}
