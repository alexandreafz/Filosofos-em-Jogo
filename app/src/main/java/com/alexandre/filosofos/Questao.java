package com.alexandre.filosofos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Uma questão validada pelo professor, lida da aba "Banco" da planilha pública. */
public final class Questao {
    public final String id, trilha, conceito, autor, enunciado, pista, missao;
    public final int nivel;
    public final List<String> alternativas;
    /** comentário de cada alternativa: por que está certa ou errada */
    public final List<String> comentarios;
    public final int correta;

    Questao(String id, String trilha, String conceito, int nivel, String autor, String enunciado,
            List<String> alternativas, List<String> comentarios, int correta, String pista, String missao) {
        this.id = id;
        this.trilha = trilha;
        this.conceito = conceito;
        this.nivel = nivel;
        this.autor = autor;
        this.enunciado = enunciado;
        this.alternativas = Collections.unmodifiableList(alternativas);
        this.comentarios = Collections.unmodifiableList(comentarios);
        this.correta = correta;
        this.pista = pista;
        this.missao = missao;
    }

    public static String letra(int indice) {
        return String.valueOf((char) ('A' + indice));
    }

    public String comentario(int alternativa) {
        return alternativa >= 0 && alternativa < comentarios.size() ? comentarios.get(alternativa) : "";
    }

    /**
     * Lê o CSV da aba "Banco". As colunas são achadas pelo nome do cabeçalho; linhas sem
     * enunciado, sem duas alternativas ou com gabarito inválido são ignoradas.
     */
    public static List<Questao> lerBanco(String csv) {
        List<Questao> lista = new ArrayList<>();
        List<List<String>> linhas = Csv.ler(csv);
        if (linhas.isEmpty()) return lista;
        Map<String, Integer> col = new HashMap<>();
        List<String> cab = linhas.get(0);
        for (int i = 0; i < cab.size(); i++) col.put(cab.get(i).trim().toLowerCase(), i);

        for (int n = 1; n < linhas.size(); n++) {
            List<String> l = linhas.get(n);
            String enunciado = pegar(l, col, "enunciado");
            List<String> alts = new ArrayList<>();
            List<String> coms = new ArrayList<>();
            for (char c = 'a'; c <= 'z'; c++) {
                if (!col.containsKey(String.valueOf(c))) break;
                String a = pegar(l, col, String.valueOf(c));
                if (a.isEmpty()) break;
                alts.add(a);
                coms.add(pegar(l, col, "comentario_" + c));
            }
            String gab = pegar(l, col, "gabarito").toUpperCase();
            int correta = gab.length() == 1 ? gab.charAt(0) - 'A' : -1;
            if (enunciado.isEmpty() || alts.size() < 2 || correta < 0 || correta >= alts.size()) continue;

            String id = pegar(l, col, "id");
            if (id.isEmpty()) id = "linha-" + n;
            int nivel;
            try {
                nivel = Integer.parseInt(pegar(l, col, "nivel").replaceAll("\\D", ""));
            } catch (NumberFormatException e) {
                nivel = 1;
            }
            lista.add(new Questao(id, pegar(l, col, "trilha"), pegar(l, col, "conceito"),
                    Math.max(1, nivel), pegar(l, col, "autor"), enunciado, alts, coms, correta,
                    pegar(l, col, "pista"), pegar(l, col, "missao")));
        }
        return lista;
    }

    private static String pegar(List<String> l, Map<String, Integer> col, String nome) {
        Integer i = col.get(nome);
        return i == null ? "" : Csv.campo(l, i);
    }
}
