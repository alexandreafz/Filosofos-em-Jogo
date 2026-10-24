package com.alexandre.filosofos;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Lê o que o Apps Script grava na planilha pública, simulado por ferramentas/simular-planilha.js.
 * Se o script mudar, rode o simulador de novo antes destes testes.
 */
public class PlanilhaSimuladaTest {

    private static final String DIR = "src/test/resources/simulado/";

    @Test
    public void configDoScript() throws IOException {
        Config c = Config.ler(ConfigTest.ler(DIR + "config.csv"));
        assertEquals(4, c.trilhas.size());   // Sartre entrou pela aba Trilhas e Marx foi desativado
        assertEquals("Sartre", c.trilhas.get(3).nome);
        assertEquals(null, c.trilha("Marx"));
        assertEquals(3, c.trilha("Sartre").conceitos.size());
        assertEquals(7, c.turmas.size());   // a aba Turmas acrescentou o 3º C
        assertEquals("3º C", c.turmas.get(6));
        assertEquals(25, c.duplas);
        assertTrue(c.temFormQuestoes());
        assertTrue(c.temFormResultados());
        assertTrue(c.formResultados.endsWith("/formResponse"));
        assertTrue(!c.bancoGid.isEmpty() && !c.progressoGid.isEmpty() && !c.codigo.isEmpty());
        for (Config.Trilha t : c.trilhas) assertTrue(t.nome, c.camposQuestoes.containsKey("conceito:" + t.nome));
        String link = c.linkCriarQuestao("3º A", 5, "Sartre", "Má-fé");
        assertTrue(link, link.contains(c.camposQuestoes.get("conceito:Sartre") + "=M%C3%A1-f%C3%A9"));
    }

    @Test
    public void bancoDoScript() throws IOException {
        List<Questao> qs = Questao.lerBanco(ConfigTest.ler(DIR + "banco.csv"));
        // Q0001 + 6 de exemplo de Kant, Rousseau e Han (Marx foi desativado) + a de Sartre
        assertEquals(20, qs.size());
        Config c = Config.ler(ConfigTest.ler(DIR + "config.csv"));
        for (Questao t : qs) {
            assertEquals(t.id, 4, t.comentarios.size());
            assertTrue(t.id, !t.pista.isEmpty() && !t.missao.isEmpty());
            assertTrue(t.id + " " + t.conceito, c.trilha(t.trilha).conceito(t.conceito) != null);
        }
        Questao q = qs.get(0);
        assertEquals("Q0001", q.id);
        assertEquals("Autonomia", q.conceito);
        assertEquals(2, q.nivel);
        assertEquals("Dupla 5 · 3º A", q.autor);
        assertEquals("Enunciado da dupla 5,\ncom quebra de linha.", q.enunciado);
        assertEquals("= Alternativa C, com \"aspas\"", q.alternativas.get(2));
        assertEquals(2, q.correta);
        assertEquals("- comentário A\n- segunda linha", q.comentario(0));
    }

    @Test
    public void resultadoUsaTodosOsCamposDoFormulario() throws IOException {
        Config c = Config.ler(ConfigTest.ler(DIR + "config.csv"));
        List<Questao> soQ1 = new java.util.ArrayList<>();
        for (Questao q : Questao.lerBanco(ConfigTest.ler(DIR + "banco.csv"))) if (q.id.equals("Q0001")) soQ1.add(q);
        Sessao s = new Sessao(c, new Dupla("3º A", 5), "Kant", soQ1, new Random(1));
        s.responder(0);
        s.responder(2);
        s.proxima();
        Map<String, String> campos = s.camposResultados("1.0.0");
        assertEquals(c.camposResultados.size(), campos.size());
        assertEquals(c.codigo, campos.get(c.camposResultados.get("codigo")));
        assertEquals("Autonomia=0/1", campos.get(c.camposResultados.get("conceitos")));
        assertEquals("Q0001", campos.get(c.camposResultados.get("erradas")));
    }

    @Test
    public void agoraPelaPlanilha() throws IOException {
        Config c = Config.ler(ConfigTest.ler(DIR + "config.csv"));
        assertTrue(c.temFormConfrontos());
        assertTrue(!c.cartasGid.isEmpty() && !c.confrontosGid.isEmpty() && !c.sintesesGid.isEmpty());
        String link = c.linkCriarConfronto("3º A", 5);
        assertTrue(link, link.contains(c.camposConfrontos.get("dupla") + "=5"));

        Baralho b = Baralho.ler(ConfigTest.ler(DIR + "cartas.csv"), ConfigTest.ler(DIR + "confrontos.csv"),
                ConfigTest.ler(DIR + "sinteses.csv"));
        assertEquals(6, b.cartas.size());
        assertEquals(13, b.quantosConfrontos());   // 12 de exemplo + 1 escrito por uma dupla
        Baralho.Carta hume = b.carta("david-hume"), descartes = b.carta("rene-descartes");
        assertTrue(b.vantagem(hume, descartes));
        assertTrue(b.pergunta(hume, descartes, new Random(1)).objecao);
        assertTrue(b.pergunta(b.carta("immanuel-kant"), b.carta("john-locke"), new Random(1)).objecao);   // o da dupla
        assertTrue(b.sintese(hume, descartes).contains("Kant"));
        assertEquals("Síntese da dupla 5.", b.sintese(b.carta("john-locke"), b.carta("immanuel-kant")));
    }

    @Test
    public void labirintoPelaPlanilha() throws IOException {
        Config c = Config.ler(ConfigTest.ler(DIR + "config.csv"));
        assertTrue(c.temFormArgumentos());
        assertEquals(3, c.duelosNivel3);
        assertTrue(!c.labirintoLivre && !c.falaciasGid.isEmpty() && !c.argumentosGid.isEmpty());
        assertTrue(c.linkCriarArgumento("3º A", 5).contains(c.camposArgumentos.get("dupla") + "=5"));
        Baralho b = Baralho.lerFalacias(ConfigTest.ler(DIR + "falacias.csv"), ConfigTest.ler(DIR + "argumentos.csv"));
        assertEquals(24, b.cartas.size());
        assertEquals(49, b.quantosConfrontos());   // 48 de exemplo + 1 escrito por uma dupla
        // o id calculado pela planilha (nome sem acentos) é o mesmo do app: os ícones casam
        assertEquals("Falácia do apostador", b.carta("falacia-do-apostador").filosofo);
        assertEquals("Apelo à emoção", b.carta("apelo-a-emocao").filosofo);
    }

    @Test
    public void celularesDesativados() throws IOException {
        Config c = Config.ler(ConfigTest.ler(DIR + "config.csv"));
        assertTrue(c.temFormRegistro());
        assertTrue(c.formRegistro.endsWith("/formResponse"));
        assertTrue(c.camposRegistro.containsKey("celular") && c.camposRegistro.containsKey("estado"));
        assertTrue(Dados.bloqueado(c, "aaa111"));    // Ativo = Não na planilha Celulares
        assertTrue(!Dados.bloqueado(c, "bbb222"));
        assertTrue(!c.celularesPendentes && !Dados.pendente(c, "bbb222"));
        Config p = Config.ler("celulares_novos,pendente\nliberado,aaa\npendente,bbb\n");
        assertTrue(!Dados.pendente(p, "aaa"));     // liberado (Sim)
        assertTrue(Dados.pendente(p, "bbb"));      // Pendente na planilha
        assertTrue(Dados.pendente(p, "zzz"));      // nunca visto: espera
        assertTrue(Dados.pendente(Config.ler("pendente,bbb\n"), "bbb"));   // Pendente espera mesmo no modo liberado
    }
}
