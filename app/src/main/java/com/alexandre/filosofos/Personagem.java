package com.alexandre.filosofos;

import java.util.ArrayList;
import java.util.List;

/**
 * Um filósofo do RPG Escola de Atenas (nível 4): escola, ataque especial, habilidade e as afirmações
 * que viram as perguntas. Lido de assets/rpg/personagens.csv (ferramentas/rpg/personagens.py); o
 * efeito de cada golpe fica em {@link Batalha}, pelo id.
 */
public final class Personagem {
    public final String id, nome, escola, cor, epoca, resumo, especial, especialDesc, habilidade, habilidadeDesc;
    public final List<String> forteContra, afirmacoes;

    Personagem(String id, String nome, String escola, String cor, String epoca, String resumo, String especial,
               String especialDesc, String habilidade, String habilidadeDesc, List<String> forteContra,
               List<String> afirmacoes) {
        this.id = id;
        this.nome = nome;
        this.escola = escola;
        this.cor = cor;
        this.epoca = epoca;
        this.resumo = resumo;
        this.especial = especial;
        this.especialDesc = especialDesc;
        this.habilidade = habilidade;
        this.habilidadeDesc = habilidadeDesc;
        this.forteContra = forteContra;
        this.afirmacoes = afirmacoes;
    }

    /** Na ordem do arquivo, que é a cronológica (é a ordem da campanha). */
    public static List<Personagem> ler(String csv) {
        List<Personagem> l = new ArrayList<>();
        List<List<String>> linhas = Csv.ler(csv);
        for (int i = 1; i < linhas.size(); i++) {
            List<String> c = linhas.get(i);
            if (Csv.campo(c, 0).isEmpty()) continue;
            List<String> forte = new ArrayList<>();
            for (String x : Csv.campo(c, 10).split("\\s+")) if (!x.isEmpty()) forte.add(x);
            List<String> afs = new ArrayList<>();
            for (int k = 11; k <= 16; k++) if (!Csv.campo(c, k).isEmpty()) afs.add(Csv.campo(c, k));
            l.add(new Personagem(Csv.campo(c, 0), Csv.campo(c, 1), Csv.campo(c, 2), Csv.campo(c, 3),
                    Csv.campo(c, 4), Csv.campo(c, 5), Csv.campo(c, 6), Csv.campo(c, 7), Csv.campo(c, 8),
                    Csv.campo(c, 9), forte, afs));
        }
        return l;
    }

    public static Personagem achar(List<Personagem> todos, String id) {
        for (Personagem p : todos) if (p.id.equals(id)) return p;
        return null;
    }
}
