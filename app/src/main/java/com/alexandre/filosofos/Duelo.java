package com.alexandre.filosofos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Um duelo entre duas duplas no mesmo celular. Cada dupla recebe metade do baralho e, a cada rodada,
 * escolhe uma carta às escondidas. Reveladas as cartas, cada dupla responde a sua pergunta (a objeção
 * contra a carta da outra): acertar vale {@link #PONTOS_ACERTO}, e quem tem vantagem ganha mais
 * {@link #PONTOS_VANTAGEM}, só se acertar. Mais pontos vence a rodada; empate mostra a síntese.
 */
public final class Duelo {

    public static final int PONTOS_ACERTO = 2, PONTOS_VANTAGEM = 1, PONTOS_ENGANO = 1;

    public final Baralho baralho;
    public final String[] nomes;
    public final List<List<Baralho.Carta>> maos = new ArrayList<>();
    public final int rodadas;
    private final Random sorte;

    /** rodada atual, a partir de 0 */
    public int rodada;
    public final Baralho.Carta[] escolhidas = new Baralho.Carta[2];
    public final Baralho.Pergunta[] perguntas = new Baralho.Pergunta[2];
    /** resposta de cada dupla na rodada (-1 = ainda não respondeu) */
    public final int[] respostas = {-1, -1};
    public final int[] vitorias = new int[2];
    public final int[] pontosTotais = new int[2];
    public int empates;

    public Duelo(Baralho baralho, String nome1, String nome2, Random sorte) {
        this.baralho = baralho;
        this.nomes = new String[]{nome1, nome2};
        this.sorte = sorte;
        List<Baralho.Carta> todas = new ArrayList<>(baralho.cartas);
        Collections.shuffle(todas, sorte);
        // três cartas para cada dupla (menos, se o baralho for pequeno)
        int metade = Math.min(3, todas.size() / 2);
        maos.add(new ArrayList<>(todas.subList(0, metade)));
        maos.add(new ArrayList<>(todas.subList(metade, 2 * metade)));
        rodadas = metade;
    }

    /** Quem argumenta primeiro nesta rodada (alterna a cada rodada). */
    public int primeira() {
        return rodada % 2;
    }

    public void escolher(int dupla, Baralho.Carta c) {
        escolhidas[dupla] = c;
    }

    /** Com as duas cartas na mesa, sorteia a pergunta de cada dupla. */
    public void revelar() {
        for (int d = 0; d < 2; d++) {
            perguntas[d] = baralho.pergunta(escolhidas[d], escolhidas[1 - d], sorte);
            respostas[d] = -1;
        }
    }

    public boolean vantagem(int dupla) {
        return baralho.vantagem(escolhidas[dupla], escolhidas[1 - dupla]);
    }

    /** Registra a resposta; devolve se acertou. */
    public boolean responder(int dupla, int alternativa) {
        respostas[dupla] = alternativa;
        return acertou(dupla);
    }

    public boolean acertou(int dupla) {
        return perguntas[dupla] != null && respostas[dupla] == perguntas[dupla].certa;
    }

    /**
     * Pontos da dupla na rodada. Ágora: acertar a objeção (+ vantagem). Labirinto: desmascarar a
     * falácia da outra dupla vale {@link #PONTOS_ACERTO}, e enganar a outra dupla (ela errar a sua)
     * vale {@link #PONTOS_ENGANO}.
     */
    public int pontos(int dupla) {
        int p = pontosDoAcerto(dupla);
        if (baralho.falacias && respostas[1 - dupla] >= 0 && !acertou(1 - dupla)) p += PONTOS_ENGANO;
        return p;
    }

    /** Só o que vem da resposta da própria dupla (sem o engano): o que já dá para mostrar ao responder. */
    public int pontosDoAcerto(int dupla) {
        if (!acertou(dupla)) return 0;
        return PONTOS_ACERTO + (vantagem(dupla) ? PONTOS_VANTAGEM : 0);
    }

    /** Fecha a rodada: 0 ou 1 = dupla que venceu; -1 = empate. As cartas usadas saem da mão. */
    public int fecharRodada() {
        int p0 = pontos(0), p1 = pontos(1);
        pontosTotais[0] += p0;
        pontosTotais[1] += p1;
        int r = p0 == p1 ? -1 : p0 > p1 ? 0 : 1;
        if (r < 0) empates++;
        else vitorias[r]++;
        maos.get(0).remove(escolhidas[0]);
        maos.get(1).remove(escolhidas[1]);
        return r;
    }

    /** Vai para a próxima rodada; false se o duelo acabou. */
    public boolean proximaRodada() {
        rodada++;
        escolhidas[0] = escolhidas[1] = null;
        perguntas[0] = perguntas[1] = null;
        respostas[0] = respostas[1] = -1;
        return rodada < rodadas;
    }

    /** Vencedor do duelo: mais rodadas vencidas; empatou nas rodadas, mais pontos; -1 = empate. */
    public int vencedor() {
        if (vitorias[0] != vitorias[1]) return vitorias[0] > vitorias[1] ? 0 : 1;
        if (pontosTotais[0] != pontosTotais[1]) return pontosTotais[0] > pontosTotais[1] ? 0 : 1;
        return -1;
    }
}
