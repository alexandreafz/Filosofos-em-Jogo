package com.alexandre.filosofos;

import android.content.Context;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.ImageView;

/**
 * As conquistas: uma insígnia para cada patente (ponto de interrogação, lanterna de Diógenes, tocha,
 * coroa de louros), a coruja de Minerva para a dupla que for Mestre em todas as trilhas do jogo, a
 * Ágora (nível 2), que a coruja libera, o Labirinto dos Sofistas (nível 3), que a Ágora libera, e a
 * Escola de Atenas (nível 4, o RPG), que o Labirinto libera.
 * Os desenhos (e as cores: bronze, prata e o ouro da coruja) saem de ferramentas/insignias/gerar.py.
 */
final class Insignia {
    private Insignia() {
    }

    static final int CURIOSO = 0, APRENDIZ = 1, AVANCADO = 2, MESTRE = 3, CORUJA = 4, AGORA = 5, LABIRINTO = 6,
            ESCOLA = 7;

    static final String[] NOMES = {
            "Ponto de interrogação", "Lanterna de Diógenes", "Tocha", "Coroa de louros", "Coruja de Minerva", "Ágora",
            "Labirinto dos Sofistas", "Escola de Atenas"};

    static final String[] SENTIDOS = {
            "O espanto: para Platão e Aristóteles, a filosofia começa quando a gente se admira e pergunta.",
            "Diógenes andava com uma lanterna acesa em pleno dia, procurando um ser humano: "
                    + "quem procura ainda está a caminho.",
            "A luz do esclarecimento, que também lembra a saída da caverna de Platão.",
            "O prêmio dos vencedores na Grécia antiga.",
            "Símbolo da sabedoria. Hegel: \"a coruja de Minerva só alça voo ao entardecer\", "
                    + "isto é, depois do percurso inteiro.",
            "A praça de Atenas onde se discutia filosofia em público. Abre o segundo nível do jogo: "
                    + "o duelo de ideias entre duplas.",
            "Os sofistas eram mestres em vencer discussões com truques. Abre o terceiro nível: reconhecer "
                    + "as falácias, um truque de cada vez, até achar a saída do labirinto.",
            "No quadro de Rafael, todos os filósofos se encontram sob o mesmo arco. Abre o quarto nível: "
                    + "batalhas por turnos em que cada filósofo luta com os poderes da própria teoria."};

    /** bronze (Curioso, Aprendiz), prata (Avançado, Mestre) e a coruja de ouro */
    private static final int[] COMPLETA = {R.drawable.insignia_curioso_cor, R.drawable.insignia_aprendiz_cor,
            R.drawable.insignia_avancado_cor, R.drawable.insignia_mestre_cor, R.drawable.insignia_coruja_cor,
            R.drawable.insignia_agora_cor, R.drawable.insignia_labirinto_cor, R.drawable.insignia_escola_cor};

    /** Insígnia de uma patente (-1 se ainda não pontuou). A última patente é sempre a dos louros. */
    static int daPatente(Config cfg, Config.Patente p) {
        int i = p == null ? -1 : cfg.patentes.indexOf(p);
        if (i < 0) return -1;
        return i == cfg.patentes.size() - 1 ? MESTRE : Math.min(i, AVANCADO);
    }

    /** Quantas trilhas do jogo a dupla já tem na patente máxima. */
    static int trilhasMestre(Config cfg, Dupla d) {
        if (cfg.patentes.isEmpty()) return 0;
        int minimo = cfg.patentes.get(cfg.patentes.size() - 1).minimo;
        int n = 0;
        for (Config.Trilha t : cfg.trilhas) if (d.pontos(t.nome) >= minimo) n++;
        return n;
    }

    /** A coruja de Minerva: Mestre em todas as trilhas do jogo. */
    static boolean coruja(Config cfg, Dupla d) {
        return !cfg.trilhas.isEmpty() && trilhasMestre(cfg, d) == cfg.trilhas.size();
    }

    /** A Ágora (nível 2): liberada com a coruja, ou para todos se o professor liberar na Config. */
    static boolean agora(Config cfg, Dupla d) {
        return cfg.agoraLivre || coruja(cfg, d);
    }

    /** O Labirinto dos Sofistas (nível 3): depois de concluir duelos na Ágora, ou liberado pelo professor. */
    static boolean labirinto(Config cfg, Dupla d) {
        return cfg.labirintoLivre || (agora(cfg, d) && d.duelosAgora >= cfg.duelosNivel3);
    }

    /** A Escola de Atenas (nível 4, o RPG): depois de concluir duelos no Labirinto, ou liberada pelo professor. */
    static boolean escola(Config cfg, Dupla d) {
        return cfg.nivel4Livre || (labirinto(cfg, d) && d.duelosLabirinto >= cfg.duelosNivel4);
    }

    /**
     * A insígnia completa, sempre em cor cheia; a que falta conquistar ganha um cadeado no canto.
     * A coruja e a Ágora saem um pouco maiores que as outras.
     */
    static FrameLayout criar(Context c, int tipo, float tamanhoDp, boolean conquistada) {
        int lado = Ui.dp(c, tipo >= CORUJA ? tamanhoDp * 1.15f : tamanhoDp);
        FrameLayout f = new FrameLayout(c);
        ImageView img = new ImageView(c);
        img.setImageResource(COMPLETA[tipo]);
        f.addView(img, new FrameLayout.LayoutParams(lado, lado, Gravity.CENTER));
        if (!conquistada) {
            ImageView cadeado = new ImageView(c);
            cadeado.setImageResource(R.drawable.insignia_cadeado);
            int s = Math.round(lado * 0.38f);
            f.addView(cadeado, new FrameLayout.LayoutParams(s, s, Gravity.BOTTOM | Gravity.END));
        }
        f.setLayoutParams(new android.widget.LinearLayout.LayoutParams(lado, lado));
        f.setContentDescription(NOMES[tipo] + (conquistada ? "" : " (a conquistar)"));
        return f;
    }
}
