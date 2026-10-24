package com.alexandre.filosofos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Uma batalha por turnos do RPG Escola de Atenas (nível 4), entre dois filósofos. Cada turno, quem
 * tem a vez escolhe: golpe simples, ataque especial (antes dele a dupla responde uma pergunta sobre o
 * próprio filósofo; errou, o golpe sai fraco e sem efeito) ou habilidade (sem pergunta, depois espera
 * {@link #ESPERA} turnos). Vantagem de escola (Logos > Physis > Ágora > Logos) ou histórica (forte
 * contra) multiplica o dano por {@link #VANTAGEM}. Sem Android: as telas e os testes
 * usam esta classe.
 */
public final class Batalha {

    public static final int VIDA = 100, ESPERA = 3;
    public static final double VANTAGEM = 1.5, FORCA = 1.4, DEFESA = 0.4;

    /** Um lado da batalha: o filósofo, quem o controla e os efeitos sobre ele. */
    public static final class Lutador {
        public final Personagem p;
        public final String nome;
        public final boolean computador;
        public int vida = VIDA;
        /** turnos em que cada efeito ainda vale (cego, força e espera: do próprio; defesa: do adversário) */
        public int cego, defesa, forca, espera, esperaGolpe;
        public boolean confuso, escudo, cogito;

        Lutador(Personagem p, String nome, boolean computador) {
            this.p = p;
            this.nome = nome;
            this.computador = computador;
        }

        boolean temReforco() {
            return escudo || defesa > 0 || forca > 0 || cogito;
        }

        void perderReforcos() {
            escudo = false;
            defesa = 0;
            forca = 0;
            cogito = false;
        }

        /** Os efeitos, para mostrar na tela. */
        public List<String> efeitos() {
            List<String> l = new ArrayList<>();
            if (cego > 0) l.add("cego (" + cego + ")");
            if (confuso) l.add("confuso");
            if (escudo) l.add("escudo");
            if (defesa > 0) l.add("defesa (" + defesa + ")");
            if (forca > 0) l.add("força (" + forca + ")");
            if (cogito) l.add("resiste com 1");
            return l;
        }
    }

    public final Lutador[] lados = new Lutador[2];
    /** turnos de espera depois de um golpe simples (Config "espera_golpe"; 0 = sem espera) */
    public int esperaGolpe = 3;
    /** questões das trilhas (nível 1): entram nas perguntas do filósofo que tiver trilha com o nome dele */
    public java.util.List<Questao> banco = new ArrayList<>();
    public int vez;
    public int vencedor = -1;
    public final List<String> registro = new ArrayList<>();
    private final Random sorte;

    public Batalha(Personagem a, String nomeA, boolean computadorA, Personagem b, String nomeB, boolean computadorB,
                   Random sorte) {
        lados[0] = new Lutador(a, nomeA, computadorA);
        lados[1] = new Lutador(b, nomeB, computadorB);
        this.sorte = sorte;
    }

    public Lutador atual() {
        return lados[vez];
    }

    public boolean acabou() {
        return vencedor >= 0;
    }

    /**
     * Vantagem de a contra b: histórica (forte contra) ou de escola, o "pedra-papel-tesoura" das escolas
     * antigas: Logos > Physis > Ágora > Logos.
     */
    public static boolean vantagem(Personagem a, Personagem b) {
        if (a.forteContra.contains(b.id)) return true;
        return (a.escola.equals("Logos") && b.escola.equals("Physis"))
                || (a.escola.equals("Physis") && b.escola.equals("Ágora"))
                || (a.escola.equals("Ágora") && b.escola.equals("Logos"));
    }

    /**
     * A pergunta do ataque especial: reconhecer uma afirmação do próprio filósofo entre as de outros. Se
     * houver questões de uma trilha com o nome do filósofo, metade das vezes vem uma delas.
     */
    public Baralho.Pergunta pergunta(int lado, List<Personagem> todos) {
        Personagem p = lados[lado].p;
        List<Questao> daTrilha = new ArrayList<>();
        for (Questao q : banco) if (trilhaDe(q.trilha, p)) daTrilha.add(q);
        if (!daTrilha.isEmpty() && sorte.nextBoolean()) {
            Questao q = daTrilha.get(sorte.nextInt(daTrilha.size()));
            String coment = q.comentario(q.correta);
            return new Baralho.Pergunta("Para o " + p.especial + " sair inteiro (questão da trilha " + q.trilha + "): "
                    + q.enunciado, new ArrayList<>(q.alternativas), q.correta, coment.isEmpty() ? p.nome + ": " + p.resumo
                    : coment, true);
        }
        List<String> alts = new ArrayList<>();
        alts.add(p.afirmacoes.get(sorte.nextInt(p.afirmacoes.size())));
        List<Personagem> outros = new ArrayList<>(todos);
        outros.remove(p);
        Collections.shuffle(outros, sorte);
        for (Personagem o : outros) {
            if (alts.size() == 4) break;
            if (o.afirmacoes.isEmpty()) continue;
            String a = o.afirmacoes.get(sorte.nextInt(o.afirmacoes.size()));
            if (!alts.contains(a)) alts.add(a);
        }
        String certa = alts.get(0);
        Collections.shuffle(alts, sorte);
        return new Baralho.Pergunta("Para o " + p.especial + " sair inteiro: qual destas afirmações é de " + p.nome
                + "?", alts, alts.indexOf(certa), p.nome + ": " + p.resumo, true);
    }

    /** A trilha (nível 1) é deste filósofo? "Platão" casa com "Platão"; "Tales" com "Tales de Mileto". */
    static boolean trilhaDe(String trilha, Personagem p) {
        String t = trilha.trim().toLowerCase(), n = p.nome.toLowerCase();
        return !t.isEmpty() && (n.equals(t) || n.startsWith(t + " "));
    }

    // ---------------------------------------------------------------- jogadas

    public boolean golpePronto() {
        return atual().esperaGolpe == 0;
    }

    /** Golpe simples; depois dele, espera {@link #esperaGolpe} turnos (para a dupla usar o especial). */
    public void golpe() {
        Lutador eu = atual(), ele = lados[1 - vez];
        if (eu.esperaGolpe > 0) return;
        anotar(eu.nome + " (" + eu.p.nome + ") dá um golpe simples.");
        ferir(eu, ele, 10 + sorte.nextInt(5));
        if (esperaGolpe > 0) eu.esperaGolpe = esperaGolpe + 1;   // conta o próprio turno, que termina agora
        terminarTurno();
    }

    /** Ataque especial; acertou = acertou a pergunta. */
    public void especial(boolean acertou) {
        Lutador eu = atual(), ele = lados[1 - vez];
        anotar(eu.nome + " usa " + eu.p.especial + (acertou ? "!" : ", mas errou a pergunta: o golpe sai fraco."));
        int dano;
        switch (eu.p.id) {
            case "tales": dano = 18; break;
            case "pitagoras": dano = 16; break;
            case "heraclito": dano = 24; break;
            case "parmenides": dano = 16; break;
            case "empedocles": dano = 18; break;
            case "democrito": dano = 20; break;
            case "socrates": dano = 18; break;
            case "platao": dano = 8; break;
            case "aristoteles": dano = 24; break;
            default: dano = 22;
        }
        if (acertou && eu.p.id.equals("democrito") && (ele.escudo || ele.defesa > 0)) {
            ele.escudo = false;
            ele.defesa = 0;
            anotar("Os átomos atravessam o vazio: as proteções de " + ele.p.nome + " se desfazem.");
        }
        ferir(eu, ele, acertou ? dano : dano / 2);
        if (acertou && !acabou()) {
            switch (eu.p.id) {
                case "socrates":
                case "parmenides":
                    ele.confuso = true;
                    anotar(ele.p.nome + " se contradiz e fica confuso: o próximo golpe dele pode falhar.");
                    break;
                case "platao":
                    ele.cego = 2;
                    anotar(ele.p.nome + " fica preso entre as sombras: cego por 2 turnos.");
                    break;
                case "tales":
                    curar(eu, 6);
                    break;
                case "empedocles":
                    curar(eu, 8);
                    break;
                case "pitagoras":
                    eu.forca = 2;
                    anotar("Os próximos 2 golpes de " + eu.p.nome + " saem mais fortes.");
                    break;
                default:
            }
        }
        terminarTurno();
    }

    public boolean habilidadePronta() {
        return atual().espera == 0;
    }

    /** Habilidade (sem pergunta); depois dela, espera alguns turnos. */
    public void habilidade() {
        Lutador eu = atual(), ele = lados[1 - vez];
        if (eu.espera > 0) return;
        anotar(eu.nome + " usa " + eu.p.habilidade + ".");
        switch (eu.p.id) {
            case "tales":
                ele.cego = Math.max(ele.cego, 1);
                anotar(ele.p.nome + " fica no escuro: cego por 1 turno.");
                break;
            case "pitagoras":
            case "socrates":
                eu.defesa = 2;
                anotar(eu.p.nome + " recebe muito menos dano por 2 turnos.");
                break;
            case "heraclito":
                eu.cego = 0;
                eu.confuso = false;
                if (ele.temReforco()) anotar("Tudo flui: os reforços de " + ele.p.nome + " se desfazem.");
                ele.perderReforcos();
                break;
            case "parmenides":
                eu.cogito = true;
                curar(eu, 8);
                anotar("Na próxima vez que fosse derrotado, " + eu.p.nome + " fica com 1 ponto.");
                break;
            case "empedocles":
                eu.forca = 2;
                curar(eu, 6);
                anotar("Os próximos 2 golpes de " + eu.p.nome + " saem mais fortes.");
                break;
            case "democrito":
                curar(eu, 15);
                eu.cego = 0;
                eu.confuso = false;
                break;
            case "platao":
                eu.escudo = true;
                anotar("O próximo golpe contra " + eu.p.nome + " será anulado.");
                break;
            case "aristoteles":
                curar(eu, 20);
                eu.cego = 0;
                eu.confuso = false;
                break;
            default:
                curar(eu, 15);
        }
        eu.espera = ESPERA + 1;   // conta o próprio turno, que termina agora
        terminarTurno();
    }

    // ---------------------------------------------------------------- regras

    private void ferir(Lutador eu, Lutador ele, int base) {
        if (eu.cego > 0 && sorte.nextBoolean()) {
            anotar(eu.p.nome + " está cego e erra o alvo.");
            return;
        }
        if (eu.confuso) {
            eu.confuso = false;
            if (sorte.nextBoolean()) {
                anotar(eu.p.nome + " está confuso e o golpe falha.");
                return;
            }
        }
        if (ele.escudo) {
            ele.escudo = false;
            anotar("O Mundo das Ideias anula o golpe contra " + ele.p.nome + ".");
            return;
        }
        double m = 1;
        boolean vant = vantagem(eu.p, ele.p);
        if (vant) m *= VANTAGEM;
        if (eu.forca > 0) {
            m *= FORCA;
            eu.forca--;
        }
        if (ele.defesa > 0) m *= DEFESA;
        int dano = Math.max(1, (int) Math.round(base * m));
        ele.vida -= dano;
        anotar(ele.p.nome + " perde " + dano + (vant ? " (vantagem de " + eu.p.nome + ")" : "") + ".");
        if (ele.vida <= 0 && ele.cogito) {
            ele.vida = 1;
            ele.cogito = false;
            anotar("O ser não pode deixar de ser: " + ele.p.nome + " resiste com 1 ponto!");
        }
        if (ele.vida <= 0) {
            ele.vida = 0;
            vencedor = eu == lados[0] ? 0 : 1;
            anotar(ele.p.nome + " ficou sem argumentos. " + eu.nome + " vence!");
        }
    }

    private void curar(Lutador eu, int pontos) {
        int antes = eu.vida;
        eu.vida = Math.min(VIDA, eu.vida + pontos);
        if (eu.vida > antes) anotar(eu.p.nome + " recupera " + (eu.vida - antes) + ".");
    }

    private void terminarTurno() {
        Lutador eu = atual(), ele = lados[1 - vez];
        if (eu.cego > 0) eu.cego--;
        if (eu.espera > 0) eu.espera--;
        if (eu.esperaGolpe > 0) eu.esperaGolpe--;
        // a defesa conta os turnos do adversário em que ela protege
        if (ele.defesa > 0) ele.defesa--;
        if (!acabou()) vez = 1 - vez;
    }

    private void anotar(String s) {
        registro.add(s);
    }

    // ---------------------------------------------------------------- o computador

    /** 0 = golpe, 1 = especial, 2 = habilidade. */
    public int escolhaDoComputador() {
        Lutador eu = atual();
        boolean cura = eu.p.id.equals("aristoteles") || eu.p.id.equals("democrito") || eu.p.id.equals("parmenides")
                || eu.p.id.equals("empedocles");
        if (eu.espera == 0 && ((cura && eu.vida < 55) || sorte.nextInt(100) < 30)) return 2;
        return eu.esperaGolpe == 0 && sorte.nextInt(100) >= 45 ? 0 : 1;
    }

    /** O computador "responde" a pergunta: acerta 65% das vezes. */
    public boolean computadorAcerta() {
        return sorte.nextInt(100) < 65;
    }

    /** Joga o turno do computador inteiro. */
    public void jogarComputador() {
        switch (escolhaDoComputador()) {
            case 2: habilidade(); break;
            case 1: especial(computadorAcerta()); break;
            default: golpe();
        }
    }
}
