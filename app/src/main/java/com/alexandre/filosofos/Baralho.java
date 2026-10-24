package com.alexandre.filosofos;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * As cartas e o que acontece quando duas se enfrentam. Dois baralhos usam esta classe:
 * <ul>
 * <li>Ágora (nível 2): cartas de filósofos; a pergunta é a objeção de uma carta contra a outra, há
 * vantagem e síntese do empate ({@link #ler}; assets/baralho, ferramentas/agora/baralho.py);</li>
 * <li>Labirinto dos Sofistas (nível 3): cartas de falácias ({@link #falacias} = true); a pergunta é
 * reconhecer a falácia num argumento da outra dupla ({@link #lerFalacias}; assets/falacias,
 * ferramentas/labirinto/falacias.py). Na carta de falácia, filosofo = nome, tese = definição,
 * corrente = categoria e resumo = explicação.</li>
 * </ul>
 */
public final class Baralho {

    public static final class Carta {
        public final String id, filosofo, tese, corrente, cor, resumo;
        public final List<String> afirmacoes;
        public final List<String> forteContra;

        public Carta(String id, String filosofo, String tese, String corrente, String cor, String resumo,
              List<String> afirmacoes, List<String> forteContra) {
            this.id = id;
            this.filosofo = filosofo;
            this.tese = tese;
            this.corrente = corrente;
            this.cor = cor;
            this.resumo = resumo;
            this.afirmacoes = afirmacoes;
            this.forteContra = forteContra;
        }
    }

    /** Pergunta de múltipla escolha; a alternativa certa é a da posição {@link #certa}. */
    public static final class Pergunta {
        public final String enunciado, explicacao;
        public final List<String> alternativas;
        public final int certa;
        /** true se é a objeção de um confronto; false se é a pergunta de defesa da própria tese */
        public final boolean objecao;

        Pergunta(String enunciado, List<String> alternativas, int certa, String explicacao, boolean objecao) {
            this.enunciado = enunciado;
            this.alternativas = alternativas;
            this.certa = certa;
            this.explicacao = explicacao;
            this.objecao = objecao;
        }
    }

    private static final class Confronto {
        final String de, para, pergunta, explicacao;
        final List<String> alternativas;   // a primeira é a certa

        Confronto(String de, String para, String pergunta, List<String> alternativas, String explicacao) {
            this.de = de;
            this.para = para;
            this.pergunta = pergunta;
            this.alternativas = alternativas;
            this.explicacao = explicacao;
        }
    }

    public final List<Carta> cartas = new ArrayList<>();
    /** true = veio da planilha da turma; false = o baralho que vem no app */
    public boolean daTurma;
    /** true = baralho de falácias (Labirinto dos Sofistas) */
    public boolean falacias;
    /** Labirinto: argumentos de exemplo de cada falácia: {id da falácia, argumento, explicação} */
    private final List<String[]> argumentos = new ArrayList<>();
    private final List<Confronto> confrontos = new ArrayList<>();
    private final List<String[]> sinteses = new ArrayList<>();

    public static Baralho ler(String cartas, String confrontos, String sinteses) {
        Baralho b = new Baralho();
        List<List<String>> lc = Csv.ler(cartas);
        for (int i = 1; i < lc.size(); i++) {
            List<String> l = lc.get(i);
            if (Csv.campo(l, 0).isEmpty()) continue;
            b.cartas.add(new Carta(Csv.campo(l, 0), Csv.campo(l, 1), Csv.campo(l, 2), Csv.campo(l, 3),
                    Csv.campo(l, 4), Csv.campo(l, 5), Arrays.asList(Csv.campo(l, 6), Csv.campo(l, 7)),
                    palavras(Csv.campo(l, 8))));
        }
        List<List<String>> lf = Csv.ler(confrontos);
        for (int i = 1; i < lf.size(); i++) {
            List<String> l = lf.get(i);
            List<String> alts = new ArrayList<>();
            for (int k = 3; k <= 6; k++) if (!Csv.campo(l, k).isEmpty()) alts.add(Csv.campo(l, k));
            if (alts.size() < 2) continue;
            b.confrontos.add(new Confronto(Csv.campo(l, 0), Csv.campo(l, 1), Csv.campo(l, 2), alts, Csv.campo(l, 7)));
        }
        List<List<String>> ls = Csv.ler(sinteses);
        for (int i = 1; i < ls.size(); i++) {
            List<String> l = ls.get(i);
            b.sinteses.add(new String[]{Csv.campo(l, 0), Csv.campo(l, 1), Csv.campo(l, 2)});
        }
        return b;
    }

    /** Baralho de falácias: id,nome,definicao,categoria,cor,explicacao e falacia,argumento,explicacao. */
    public static Baralho lerFalacias(String falacias, String argumentos) {
        Baralho b = new Baralho();
        b.falacias = true;
        List<List<String>> lf = Csv.ler(falacias);
        for (int i = 1; i < lf.size(); i++) {
            List<String> l = lf.get(i);
            if (Csv.campo(l, 0).isEmpty() || Csv.campo(l, 1).isEmpty()) continue;
            b.cartas.add(new Carta(Csv.campo(l, 0), Csv.campo(l, 1), Csv.campo(l, 2), Csv.campo(l, 3),
                    Csv.campo(l, 4), Csv.campo(l, 5), new ArrayList<>(), new ArrayList<>()));
        }
        List<List<String>> la = Csv.ler(argumentos);
        for (int i = 1; i < la.size(); i++) {
            List<String> l = la.get(i);
            if (b.carta(Csv.campo(l, 0)) == null || Csv.campo(l, 1).isEmpty()) continue;
            b.argumentos.add(new String[]{Csv.campo(l, 0), Csv.campo(l, 1), Csv.campo(l, 2)});
        }
        return b;
    }

    private static List<String> palavras(String s) {
        List<String> l = new ArrayList<>();
        for (String p : s.trim().split("\\s+")) if (!p.isEmpty()) l.add(p);
        return l;
    }

    /** Confrontos (Ágora) ou argumentos (Labirinto). */
    public int quantosConfrontos() {
        return falacias ? argumentos.size() : confrontos.size();
    }

    public Carta carta(String id) {
        for (Carta c : cartas) if (c.id.equals(id)) return c;
        return null;
    }

    /** A carta a tem vantagem contra b (a objeção de a acerta um ponto fraco de b). */
    public boolean vantagem(Carta a, Carta b) {
        return !falacias && a.forteContra.contains(b.id);
    }

    /**
     * O que a dupla de "quem" responde ao enfrentar "contra": a objeção do confronto, se existir;
     * senão, reconhecer a própria tese entre as de outros filósofos. Alternativas embaralhadas.
     */
    public Pergunta pergunta(Carta quem, Carta contra, Random sorte) {
        if (falacias) return desmascarar(contra, sorte);
        for (Confronto c : confrontos) {
            if (c.de.equals(quem.id) && c.para.equals(contra.id)) {
                return embaralhada(c.pergunta, c.alternativas, c.explicacao, true, sorte);
            }
        }
        List<String> alts = new ArrayList<>();
        alts.add(quem.afirmacoes.get(sorte.nextInt(quem.afirmacoes.size())));
        List<Carta> outras = new ArrayList<>(cartas);
        outras.remove(quem);
        Collections.shuffle(outras, sorte);
        for (Carta o : outras) {
            if (alts.size() == 4) break;
            alts.add(o.afirmacoes.get(sorte.nextInt(o.afirmacoes.size())));
        }
        return embaralhada("Diante de " + contra.filosofo + ", defendam a sua tese. Qual afirmação é de "
                        + quem.filosofo + "?", alts,
                quem.filosofo + ": " + quem.resumo, false, sorte);
    }

    /**
     * Labirinto: um argumento que comete a falácia jogada pela outra dupla; a dupla precisa dizer
     * qual é. Sem argumento de exemplo, reconhecer a falácia pela definição.
     */
    private Pergunta desmascarar(Carta contra, Random sorte) {
        List<String[]> deste = new ArrayList<>();
        for (String[] a : argumentos) if (a[0].equals(contra.id)) deste.add(a);
        List<String> alts = new ArrayList<>();
        alts.add(contra.filosofo);
        List<Carta> outras = new ArrayList<>(cartas);
        outras.remove(contra);
        Collections.shuffle(outras, sorte);
        for (Carta o : outras) {
            if (alts.size() == 4) break;
            if (!alts.contains(o.filosofo)) alts.add(o.filosofo);
        }
        if (deste.isEmpty()) {
            return embaralhada("A outra dupla usou uma falácia que se define assim: \"" + contra.tese
                    + "\" Qual é ela?", alts, contra.filosofo + ": " + contra.resumo, true, sorte);
        }
        String[] a = deste.get(sorte.nextInt(deste.size()));
        return embaralhada("A outra dupla usou este argumento:\n\n*" + a[1] + "*\n\nQual falácia ele comete?",
                alts, contra.filosofo + ": " + contra.tese + (a[2].isEmpty() ? "" : " " + a[2]), true, sorte);
    }

    private static Pergunta embaralhada(String enunciado, List<String> alts, String explicacao, boolean objecao,
                                        Random sorte) {
        List<String> l = new ArrayList<>(alts);
        String certa = l.get(0);
        Collections.shuffle(l, sorte);
        return new Pergunta(enunciado, l, l.indexOf(certa), explicacao, objecao);
    }

    /** O texto do empate entre as duas cartas. */
    public String sintese(Carta a, Carta b) {
        if (falacias) {
            return "Empate. Para não cair nos truques dos sofistas, revejam as duas: " + a.filosofo + " (" + a.tese
                    + ") e " + b.filosofo + " (" + b.tese + ").";
        }
        for (String[] s : sinteses) {
            if ((s[0].equals(a.id) && s[1].equals(b.id)) || (s[0].equals(b.id) && s[1].equals(a.id))) return s[2];
        }
        return "As duas teses resistiram. Na ágora, um bom debate não termina com um vencedor, mas com uma "
                + "pergunta melhor: o que " + a.filosofo + " vê que " + b.filosofo + " não vê, e o contrário?";
    }
}
