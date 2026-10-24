package com.alexandre.filosofos;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Aba "Config" da planilha pública, escrita pelo Apps Script (planilha/FilosofosEmJogo.gs).
 * Cada linha é "chave, valor1, valor2, valor3"; veja o Leia-me para a lista de chaves.
 */
public final class Config {

    public static final class Conceito {
        public final String nome, descricao;

        Conceito(String nome, String descricao) {
            this.nome = nome;
            this.descricao = descricao;
        }
    }

    public static final class Trilha {
        public final String nome, subtitulo;
        public final List<Conceito> conceitos = new ArrayList<>();

        Trilha(String nome, String subtitulo) {
            this.nome = nome;
            this.subtitulo = subtitulo;
        }

        public Conceito conceito(String nome) {
            for (Conceito c : conceitos) if (c.nome.equalsIgnoreCase(nome)) return c;
            return null;
        }
    }

    public static final class Patente {
        public final String nome;
        public final int minimo;

        Patente(String nome, int minimo) {
            this.nome = nome;
            this.minimo = minimo;
        }
    }

    public String codigo = "";
    public String bancoGid = "", progressoGid = "";
    public String formQuestoes = "", formResultados = "";
    /** Ágora (nível 2): abas públicas do baralho e o formulário de confrontos */
    public String cartasGid = "", confrontosGid = "", sintesesGid = "", formConfrontos = "";
    public final Map<String, String> camposConfrontos = new LinkedHashMap<>();
    /** Labirinto dos Sofistas (nível 3): abas públicas das falácias e o formulário de argumentos */
    public String falaciasGid = "", argumentosGid = "", formArgumentos = "";
    public final Map<String, String> camposArgumentos = new LinkedHashMap<>();
    /** registro dos celulares (planilha "Celulares" do professor) e os celulares desativados */
    public String formRegistro = "";
    public final Map<String, String> camposRegistro = new LinkedHashMap<>();
    public final java.util.Set<String> bloqueados = new java.util.HashSet<>();
    /** modo pendente: só os celulares liberados (Sim na planilha) funcionam */
    public boolean celularesPendentes;
    public final java.util.Set<String> liberados = new java.util.HashSet<>();
    /** celulares marcados Pendente na planilha (esperam em qualquer modo) */
    public final java.util.Set<String> pendentes = new java.util.HashSet<>();
    /** versão mínima do app pedida pelo professor (vazia = qualquer uma) */
    public String versaoMinima = "";
    /** duelos concluídos na Ágora para liberar o Labirinto */
    public int duelosNivel3 = 3;
    /** o professor liberou o Labirinto (nível 3) para todas as duplas */
    public boolean labirintoLivre;
    /** duelos concluídos no Labirinto para liberar a Escola de Atenas (nível 4, o RPG) */
    public int duelosNivel4 = 3;
    /** o professor liberou a Escola de Atenas para todas as duplas */
    public boolean nivel4Livre;
    /** Escola de Atenas: turnos de espera depois de um golpe simples */
    public int esperaGolpe = 3;
    public int rodadas = 6;
    /** porcentagem dos pontos que vale a nova tentativa depois de errar */
    public int novaTentativa = 50;
    /** porcentagem dos pontos que vale uma questão que a dupla já respondeu antes */
    public int repetida = 50;
    /** o professor liberou a Ágora (nível 2) para todas as duplas, sem precisar da coruja */
    public boolean agoraLivre;
    public int duplas = 20;
    public final Map<Integer, Integer> pontosNivel = new TreeMap<>();
    public final List<Patente> patentes = new ArrayList<>();
    public final List<String> turmas = new ArrayList<>();
    public final List<Trilha> trilhas = new ArrayList<>();
    /** nome do campo (turma, dupla, trilha, conceito:Kant…) → entry.NNN do formulário */
    public final Map<String, String> camposQuestoes = new LinkedHashMap<>();
    public final Map<String, String> camposResultados = new LinkedHashMap<>();

    public static Config ler(String csv) {
        Config c = new Config();
        for (List<String> l : Csv.ler(csv)) {
            String chave = Csv.campo(l, 0), v1 = Csv.campo(l, 1), v2 = Csv.campo(l, 2), v3 = Csv.campo(l, 3);
            switch (chave) {
                case "codigo": c.codigo = v1; break;
                case "banco_gid": c.bancoGid = v1; break;
                case "progresso_gid": c.progressoGid = v1; break;
                case "form_questoes": c.formQuestoes = v1; break;
                case "form_resultados": c.formResultados = v1; break;
                case "cartas_gid": c.cartasGid = v1; break;
                case "confrontos_gid": c.confrontosGid = v1; break;
                case "sinteses_gid": c.sintesesGid = v1; break;
                case "form_confrontos": c.formConfrontos = v1; break;
                case "campo_confrontos": c.camposConfrontos.put(v1, v2); break;
                case "falacias_gid": c.falaciasGid = v1; break;
                case "argumentos_gid": c.argumentosGid = v1; break;
                case "form_argumentos": c.formArgumentos = v1; break;
                case "campo_argumentos": c.camposArgumentos.put(v1, v2); break;
                case "form_registro": c.formRegistro = v1; break;
                case "campo_registro": c.camposRegistro.put(v1, v2); break;
                case "bloqueado":
                    if (!v1.isEmpty()) c.bloqueados.add(v1);
                    break;
                case "celulares_novos": c.celularesPendentes = v1.equalsIgnoreCase("pendente"); break;
                case "liberado":
                    if (!v1.isEmpty()) c.liberados.add(v1);
                    break;
                case "pendente":
                    if (!v1.isEmpty()) c.pendentes.add(v1);
                    break;
                case "versao_minima": c.versaoMinima = v1; break;
                case "duelos_nivel3": c.duelosNivel3 = inteiro(v1, 3); break;
                case "labirinto_livre": c.labirintoLivre = sim(v1); break;
                case "duelos_nivel4": c.duelosNivel4 = inteiro(v1, 3); break;
                case "nivel4_livre": c.nivel4Livre = sim(v1); break;
                case "espera_golpe": c.esperaGolpe = inteiro(v1, 3); break;
                case "rodadas": c.rodadas = inteiro(v1, 6); break;
                case "nova_tentativa": c.novaTentativa = inteiro(v1, 50); break;
                case "repetida": c.repetida = inteiro(v1, 50); break;
                case "agora_livre": c.agoraLivre = sim(v1); break;
                case "duplas": c.duplas = inteiro(v1, 20); break;
                case "pontos_nivel": c.pontosNivel.put(inteiro(v1, 1), inteiro(v2, 40)); break;
                case "patente":
                    if (!v1.isEmpty()) c.patentes.add(new Patente(v1, inteiro(v2, 1)));
                    break;
                case "turma":
                    if (!v1.isEmpty()) c.turmas.add(v1);
                    break;
                case "trilha":
                    if (!v1.isEmpty() && c.trilha(v1) == null) c.trilhas.add(new Trilha(v1, v2));
                    break;
                case "conceito": {
                    Trilha t = c.trilha(v1);
                    if (t != null && !v2.isEmpty()) t.conceitos.add(new Conceito(v2, v3));
                    break;
                }
                case "campo_questoes": c.camposQuestoes.put(v1, v2); break;
                case "campo_resultados": c.camposResultados.put(v1, v2); break;
                default:
                    // cabeçalho, comentários e chaves de versões futuras
            }
        }
        c.patentes.sort((a, b) -> Integer.compare(a.minimo, b.minimo));
        return c;
    }

    /** Compara versões como "1.4.10" e "1.4.3", número a número; negativo se a for mais antiga. */
    public static int compararVersoes(String a, String b) {
        String[] x = a.trim().split("\\."), y = b.trim().split("\\.");
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            int u = i < x.length ? inteiro(x[i].replaceAll("\\D", ""), 0) : 0;
            int v = i < y.length ? inteiro(y[i].replaceAll("\\D", ""), 0) : 0;
            if (u != v) return Integer.compare(u, v);
        }
        return 0;
    }

    /** Esta versão do app está abaixo da mínima pedida na Config. */
    public boolean versaoAntiga(String versaoDoApp) {
        return !versaoMinima.isEmpty() && !versaoDoApp.isEmpty() && compararVersoes(versaoDoApp, versaoMinima) < 0;
    }

    private static boolean sim(String v) {
        return v.equalsIgnoreCase("sim") || v.equals("1") || v.equalsIgnoreCase("true");
    }

    private static int inteiro(String s, int padrao) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return padrao;
        }
    }

    public Trilha trilha(String nome) {
        for (Trilha t : trilhas) if (t.nome.equalsIgnoreCase(nome)) return t;
        return null;
    }

    public int pontos(int nivel) {
        Integer p = pontosNivel.get(nivel);
        return p != null ? p : 20 + 20 * Math.max(1, nivel);
    }

    /** Patente para esses pontos; null se ainda não pontuou (a trilha é "Nova trilha"). */
    public Patente patente(int pontos) {
        Patente atual = null;
        for (Patente p : patentes) if (pontos >= p.minimo) atual = p;
        return atual;
    }

    /** A próxima patente a conquistar; null se já está na mais alta. */
    public Patente proxima(int pontos) {
        for (Patente p : patentes) if (pontos < p.minimo) return p;
        return null;
    }

    public boolean temFormQuestoes() {
        return !formQuestoes.isEmpty();
    }

    public boolean temFormResultados() {
        return !formResultados.isEmpty() && !camposResultados.isEmpty();
    }

    /** Link do formulário de questões já com turma, dupla, trilha e conceito preenchidos. */
    public String linkCriarQuestao(String turma, int dupla, String trilha, String conceito) {
        StringBuilder u = new StringBuilder(formQuestoes);
        u.append(formQuestoes.contains("?") ? "&" : "?").append("usp=pp_url");
        preencher(u, camposQuestoes.get("turma"), turma);
        preencher(u, camposQuestoes.get("dupla"), dupla > 0 ? String.valueOf(dupla) : "");
        preencher(u, camposQuestoes.get("trilha"), trilha);
        if (trilha != null) preencher(u, camposQuestoes.get("conceito:" + trilha), conceito);
        return u.toString();
    }

    public boolean temFormRegistro() {
        return !formRegistro.isEmpty() && !camposRegistro.isEmpty();
    }

    public boolean temFormArgumentos() {
        return !formArgumentos.isEmpty();
    }

    /** Link do formulário de argumentos do Labirinto com turma e dupla preenchidas. */
    public String linkCriarArgumento(String turma, int dupla) {
        StringBuilder u = new StringBuilder(formArgumentos);
        u.append(formArgumentos.contains("?") ? "&" : "?").append("usp=pp_url");
        preencher(u, camposArgumentos.get("turma"), turma);
        preencher(u, camposArgumentos.get("dupla"), dupla > 0 ? String.valueOf(dupla) : "");
        return u.toString();
    }

    public boolean temFormConfrontos() {
        return !formConfrontos.isEmpty();
    }

    /** Link do formulário de confrontos da Ágora com turma e dupla preenchidas. */
    public String linkCriarConfronto(String turma, int dupla) {
        StringBuilder u = new StringBuilder(formConfrontos);
        u.append(formConfrontos.contains("?") ? "&" : "?").append("usp=pp_url");
        preencher(u, camposConfrontos.get("turma"), turma);
        preencher(u, camposConfrontos.get("dupla"), dupla > 0 ? String.valueOf(dupla) : "");
        return u.toString();
    }

    private static void preencher(StringBuilder u, String entrada, String valor) {
        if (entrada == null || entrada.isEmpty() || valor == null || valor.isEmpty()) return;
        u.append('&').append(entrada).append('=').append(codificar(valor));
    }

    static String codificar(String s) {
        try {
            return URLEncoder.encode(s, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }
}
