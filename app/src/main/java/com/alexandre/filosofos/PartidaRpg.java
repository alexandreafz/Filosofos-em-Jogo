package com.alexandre.filosofos;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;
import java.util.Random;

/**
 * A batalha da Escola de Atenas (nível 4) em rede, no celular que criou: 2 assentos (um celular por
 * dupla) ou 4 (um por aluno, com consenso na dupla), como {@link Partida}. Fases: sala, escolha do
 * filósofo de cada dupla, batalha (jogada e, no ataque especial, a resposta da pergunta) e fim.
 */
public final class PartidaRpg {

    public enum Fase { SALA, ESCOLHA, BATALHA, FIM }

    public final List<Personagem> todos;
    public final String[] nomes;
    public final int assentos;
    public Fase fase = Fase.SALA;
    public Batalha batalha;
    /** na batalha: a dupla da vez está escolhendo a jogada (false) ou respondendo a pergunta (true) */
    public boolean respondendo;
    public Baralho.Pergunta pergunta;
    /** a última pergunta respondida, para todos verem: quem, a pergunta, a resposta */
    private Baralho.Pergunta ultimaPergunta;
    private int ultimaResposta = -1, ultimaDupla = -1;

    private final boolean[] conectado;
    private final Object[] voto;
    private final String[] escolha = new String[2];
    private final Random sorte;
    /** vindos da Config e do banco do celular que criou (ver {@link Batalha#esperaGolpe} e {@link Batalha#banco}) */
    public int esperaGolpe = 3;
    public List<Questao> banco = new java.util.ArrayList<>();

    public PartidaRpg(List<Personagem> todos, String nome1, String nome2, int assentos, Random sorte) {
        if (assentos != 2 && assentos != 4) throw new IllegalArgumentException("2 ou 4 assentos");
        this.todos = todos;
        this.nomes = new String[]{nome1, nome2};
        this.assentos = assentos;
        this.sorte = sorte;
        conectado = new boolean[assentos];
        voto = new Object[assentos];
        conectado[0] = true;
    }

    public void conectar(int assento, boolean sim) {
        conectado[assento] = sim;
        if (fase == Fase.ESCOLHA || fase == Fase.BATALHA) avancar();
    }

    public boolean conectado(int assento) {
        return conectado[assento];
    }

    public int livre() {
        for (int a = 0; a < assentos; a++) if (!conectado[a]) return a;
        return -1;
    }

    public boolean comecar() {
        if (fase != Fase.SALA || livre() >= 0) return false;
        fase = Fase.ESCOLHA;
        limpar();
        return true;
    }

    private void limpar() {
        for (int a = 0; a < assentos; a++) voto[a] = null;
    }

    /** Voto no filósofo da dupla (fase de escolha). */
    public boolean escolher(int assento, String id) {
        if (fase != Fase.ESCOLHA || escolha[Partida.dupla(assento)] != null) return false;
        if (Personagem.achar(todos, id) == null) return false;
        voto[assento] = id;
        avancar();
        return true;
    }

    /** Voto na jogada: "golpe", "especial" ou "habilidade" (só a dupla da vez). */
    public boolean jogar(int assento, String jogada) {
        if (fase != Fase.BATALHA || respondendo || Partida.dupla(assento) != batalha.vez) return false;
        if (!jogada.equals("golpe") && !jogada.equals("especial") && !jogada.equals("habilidade")) return false;
        if (jogada.equals("habilidade") && !batalha.habilidadePronta()) return false;
        if (jogada.equals("golpe") && !batalha.golpePronto()) return false;
        voto[assento] = jogada;
        avancar();
        return true;
    }

    /** Voto na alternativa da pergunta do ataque especial. */
    public boolean responder(int assento, int alternativa) {
        if (fase != Fase.BATALHA || !respondendo || Partida.dupla(assento) != batalha.vez) return false;
        if (alternativa < 0 || alternativa >= pergunta.alternativas.size()) return false;
        voto[assento] = alternativa;
        avancar();
        return true;
    }

    private Object consenso(int d) {
        Object comum = null;
        boolean alguem = false;
        for (int a = d; a < assentos; a += 2) {
            if (!conectado[a]) continue;
            alguem = true;
            if (voto[a] == null) return null;
            if (comum == null) comum = voto[a];
            else if (!comum.equals(voto[a])) return null;
        }
        return alguem ? comum : null;
    }

    public boolean discordam(int d) {
        Object comum = null;
        for (int a = d; a < assentos; a += 2) {
            if (!conectado[a] || voto[a] == null) return false;
            if (comum == null) comum = voto[a];
            else if (!comum.equals(voto[a])) return true;
        }
        return false;
    }

    private void avancar() {
        if (fase == Fase.ESCOLHA) {
            for (int d = 0; d < 2; d++) {
                Object c = consenso(d);
                if (escolha[d] == null && c != null) {
                    escolha[d] = (String) c;
                    for (int a = d; a < assentos; a += 2) voto[a] = null;
                }
            }
            if (escolha[0] != null && escolha[1] != null) {
                batalha = new Batalha(Personagem.achar(todos, escolha[0]), nomes[0], false,
                        Personagem.achar(todos, escolha[1]), nomes[1], false, sorte);
                batalha.esperaGolpe = esperaGolpe;
                batalha.banco = banco;
                fase = Fase.BATALHA;
                respondendo = false;
                limpar();
            }
            return;
        }
        if (fase != Fase.BATALHA) return;
        Object c = consenso(batalha.vez);
        if (c == null) return;
        int d = batalha.vez;
        limpar();
        if (!respondendo) {
            switch ((String) c) {
                case "golpe": batalha.golpe(); break;
                case "habilidade": batalha.habilidade(); break;
                default:
                    pergunta = batalha.pergunta(d, todos);
                    respondendo = true;
                    return;
            }
        } else {
            int alt = (Integer) c;
            ultimaPergunta = pergunta;
            ultimaResposta = alt;
            ultimaDupla = d;
            batalha.especial(alt == pergunta.certa);
            respondendo = false;
            pergunta = null;
        }
        if (batalha.acabou()) fase = Fase.FIM;
    }

    // ---------------------------------------------------------------- o que cada celular vê

    public JSONObject estado(int assento) {
        int d = Partida.dupla(assento);
        try {
            JSONObject o = new JSONObject();
            o.put("t", "estado");
            o.put("rpg", true);
            o.put("fase", fase.name());
            o.put("assento", assento);
            o.put("assentos", assentos);
            o.put("dupla", d);
            o.put("nomes", new JSONArray().put(nomes[0]).put(nomes[1]));
            JSONArray con = new JSONArray();
            for (int a = 0; a < assentos; a++) con.put(conectado[a]);
            o.put("conectados", con);
            if (voto[assento] != null) o.put("meuVoto", voto[assento]);
            int parceiro = assento + 2 < assentos ? assento + 2 : assento - 2;
            if (assentos == 4) {
                o.put("parceiroConectado", conectado[parceiro]);
                if (voto[parceiro] != null && conectado[parceiro]) o.put("votoParceiro", voto[parceiro]);
            }
            o.put("discordam", discordam(d));
            if (fase == Fase.ESCOLHA) {
                o.put("minhaEscolha", escolha[d] == null ? "" : escolha[d]);
                o.put("outraEscolheu", escolha[1 - d] != null);
            }
            if (batalha != null) {
                JSONArray lados = new JSONArray();
                for (Batalha.Lutador l : batalha.lados) {
                    JSONObject x = new JSONObject();
                    x.put("p", l.p.id);
                    x.put("vida", l.vida);
                    x.put("espera", l.espera);
                    x.put("esperaGolpe", l.esperaGolpe);
                    x.put("efeitos", new JSONArray(l.efeitos()));
                    lados.put(x);
                }
                o.put("lados", lados);
                o.put("vez", batalha.vez);
                o.put("respondendo", respondendo);
                JSONArray reg = new JSONArray();
                for (int i = Math.max(0, batalha.registro.size() - 6); i < batalha.registro.size(); i++) {
                    reg.put(batalha.registro.get(i));
                }
                o.put("registro", reg);
                o.put("vencedor", batalha.vencedor);
                if (respondendo && d == batalha.vez) o.put("pergunta", pergunta(pergunta, false, -1));
                if (ultimaPergunta != null) {
                    JSONObject u = pergunta(ultimaPergunta, true, ultimaResposta);
                    u.put("dupla", ultimaDupla);
                    o.put("ultima", u);
                }
            }
            return o;
        } catch (JSONException e) {
            throw new IllegalStateException(e);
        }
    }

    private static JSONObject pergunta(Baralho.Pergunta p, boolean gabarito, int resposta) throws JSONException {
        JSONObject o = new JSONObject();
        o.put("enunciado", p.enunciado);
        o.put("alternativas", new JSONArray(p.alternativas));
        if (gabarito) {
            o.put("certa", p.certa);
            o.put("resposta", resposta);
            o.put("explicacao", p.explicacao);
        }
        return o;
    }
}
