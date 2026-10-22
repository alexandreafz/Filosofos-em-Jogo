package com.alexandre.filosofos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Uma sessão de jogo numa trilha: as rodadas sorteadas e as regras de tentativa.
 * Errou de primeira → pista e missão de retorno, e a nova tentativa vale uma parte dos pontos.
 * Errou de novo (ou desistiu) → mostra a resposta e não pontua.
 */
public final class Sessao {

    public enum Resultado { CERTA, CERTA_NA_NOVA, MISSAO, ERRADA }

    public final String trilha;
    public final List<Questao> rodadas;
    private final Config config;
    private final Dupla dupla;

    public int atual;
    /** alternativas já descartadas na rodada atual */
    public final Set<Integer> descartadas = new HashSet<>();
    public boolean encerrada;

    public int acertosDePrimeira, acertosNaNova, erros, pontos;
    public final List<String> respondidas = new ArrayList<>();
    public final List<String> erradasDePrimeira = new ArrayList<>();
    /** questões desta sessão que a dupla já tinha respondido antes (valem menos) */
    private final Set<String> repetidas = new HashSet<>();
    /** conceito → {acertos de primeira, respondidas} só desta sessão */
    public final Map<String, int[]> conceitos = new LinkedHashMap<>();

    public Sessao(Config config, Dupla dupla, String trilha, List<Questao> banco, Random sorte) {
        this.config = config;
        this.dupla = dupla;
        this.trilha = trilha;
        this.rodadas = escolher(banco, trilha, dupla, Math.max(1, config.rodadas), sorte);
        for (Questao q : rodadas) if (dupla.historico.containsKey(q.id)) repetidas.add(q.id);
    }

    /**
     * Primeiro as questões que a dupla nunca viu, depois as que errou, depois as que acertou;
     * sorteadas dentro de cada grupo.
     */
    static List<Questao> escolher(List<Questao> banco, String trilha, Dupla dupla, int n, Random sorte) {
        List<Questao> novas = new ArrayList<>(), erradas = new ArrayList<>(), certas = new ArrayList<>();
        for (Questao q : banco) {
            if (!q.trilha.equalsIgnoreCase(trilha)) continue;
            Boolean h = dupla.historico.get(q.id);
            (h == null ? novas : h ? certas : erradas).add(q);
        }
        Collections.shuffle(novas, sorte);
        Collections.shuffle(erradas, sorte);
        Collections.shuffle(certas, sorte);
        List<Questao> todas = new ArrayList<>(novas);
        todas.addAll(erradas);
        todas.addAll(certas);
        return new ArrayList<>(todas.subList(0, Math.min(n, todas.size())));
    }

    public Questao questao() {
        return rodadas.get(atual);
    }

    public boolean naNovaTentativa() {
        return !descartadas.isEmpty();
    }

    public boolean repetida(Questao q) {
        return repetidas.contains(q.id);
    }

    /** Pontos do acerto de primeira: os do nível, ou só uma parte se a questão é repetida. */
    public int valor(Questao q) {
        int p = config.pontos(q.nivel);
        return repetida(q) ? Math.round(p * config.repetida / 100f) : p;
    }

    public int valorNovaTentativa(Questao q) {
        return Math.round(valor(q) * config.novaTentativa / 100f);
    }

    /** Confirma a alternativa escolhida na questão atual. */
    public Resultado responder(int escolha) {
        Questao q = questao();
        boolean certa = escolha == q.correta;
        if (!naNovaTentativa()) {
            dupla.registrar(q, certa);
            int[] c = conceitos.computeIfAbsent(q.conceito, k -> new int[2]);
            if (certa) c[0]++;
            c[1]++;
            respondidas.add(q.id);
            if (certa) {
                acertosDePrimeira++;
                ganhar(valor(q));
                return Resultado.CERTA;
            }
            erros++;
            erradasDePrimeira.add(q.id);
            descartadas.add(escolha);
            return Resultado.MISSAO;
        }
        if (certa) {
            acertosNaNova++;
            ganhar(valorNovaTentativa(q));
            return Resultado.CERTA_NA_NOVA;
        }
        erros++;
        descartadas.add(escolha);
        return Resultado.ERRADA;
    }

    private void ganhar(int p) {
        pontos += p;
        dupla.somar(trilha, p);
    }

    /** Vai para a próxima rodada; false se a sessão acabou. */
    public boolean proxima() {
        descartadas.clear();
        if (atual + 1 >= rodadas.size()) {
            encerrada = true;
            return false;
        }
        atual++;
        return true;
    }

    /** Conceito com mais erros nesta sessão (para "Criar questão sobre este conceito"); null se não errou. */
    public String conceitoParaRevisar() {
        String pior = null;
        int maisErros = 0;
        for (Map.Entry<String, int[]> e : conceitos.entrySet()) {
            int errosAqui = e.getValue()[1] - e.getValue()[0];
            if (errosAqui > maisErros && !e.getKey().isEmpty()) {
                maisErros = errosAqui;
                pior = e.getKey();
            }
        }
        return pior;
    }

    public int errosNoConceito(String conceito) {
        int[] c = conceitos.get(conceito);
        return c == null ? 0 : c[1] - c[0];
    }

    /** Campos do formulário de resultados (entry.NNN → valor). Vazio se a Config não tem o formulário. */
    public Map<String, String> camposResultados(String versaoApp) {
        Map<String, String> v = new LinkedHashMap<>();
        Config.Patente pat = config.patente(dupla.pontos(trilha));
        StringBuilder dom = new StringBuilder();
        for (Map.Entry<String, int[]> e : conceitos.entrySet()) {
            if (dom.length() > 0) dom.append("; ");
            dom.append(e.getKey().isEmpty() ? "(sem conceito)" : e.getKey())
                    .append('=').append(e.getValue()[0]).append('/').append(e.getValue()[1]);
        }
        put(v, "codigo", config.codigo);
        put(v, "turma", dupla.turma);
        put(v, "dupla", String.valueOf(dupla.numero));
        put(v, "trilha", trilha);
        put(v, "acertos", String.valueOf(acertosDePrimeira));
        put(v, "acertos_nova", String.valueOf(acertosNaNova));
        put(v, "erros", String.valueOf(erros));
        put(v, "pontos_sessao", String.valueOf(pontos));
        put(v, "pontos_trilha", String.valueOf(dupla.pontos(trilha)));
        put(v, "patente", pat == null ? "" : pat.nome);
        put(v, "conceitos", dom.toString());
        put(v, "respondidas", String.join(" ", respondidas));
        put(v, "erradas", String.join(" ", erradasDePrimeira));
        put(v, "versao", versaoApp);
        return v;
    }

    private void put(Map<String, String> v, String campo, String valor) {
        String entrada = config.camposResultados.get(campo);
        if (entrada != null && !entrada.isEmpty()) v.put(entrada, valor);
    }
}
