package com.alexandre.filosofos;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * O duelo em rede, no celular que criou a partida. Há 2 assentos (um celular por dupla) ou 4 (um
 * por aluno). O assento a é da dupla a % 2: 0 = dupla 1, 1 = dupla 2, 2 = dupla 1, 3 = dupla 2.
 * Com dois celulares na dupla, a escolha (carta ou alternativa) só vale quando os dois marcam a
 * mesma: é o consenso. Quem cair da rede deixa o parceiro decidir sozinho até voltar.
 * Cada celular recebe só o que pode ver: {@link #estado(int)}.
 */
public final class Partida {

    public enum Fase { SALA, ESCOLHA, ARGUMENTO, RESULTADO, FIM }

    public final Duelo duelo;
    public final int assentos;
    public Fase fase = Fase.SALA;

    private final boolean[] conectado;
    /** voto de cada assento na fase atual: id da carta ou número da alternativa (null = não votou) */
    private final Object[] voto;
    private final boolean[] pronto;
    private final boolean[] confirmada = new boolean[2];
    private int resultado;

    public Partida(Duelo duelo, int assentos) {
        if (assentos != 2 && assentos != 4) throw new IllegalArgumentException("2 ou 4 assentos");
        this.duelo = duelo;
        this.assentos = assentos;
        conectado = new boolean[assentos];
        voto = new Object[assentos];
        pronto = new boolean[assentos];
        conectado[0] = true;   // o celular que criou
    }

    public static int dupla(int assento) {
        return assento % 2;
    }

    /** "membro 1" ou "membro 2" da dupla (só faz sentido com 4 celulares) */
    public static int membro(int assento) {
        return assento / 2 + 1;
    }

    public void conectar(int assento, boolean sim) {
        conectado[assento] = sim;
        if (fase != Fase.SALA && fase != Fase.FIM) avancar();   // quem saiu pode estar segurando o consenso
    }

    public boolean conectado(int assento) {
        return conectado[assento];
    }

    /** Primeiro assento livre para quem chega; -1 se a sala está cheia. */
    public int livre() {
        for (int a = 0; a < assentos; a++) if (!conectado[a]) return a;
        return -1;
    }

    public boolean completa() {
        return livre() < 0;
    }

    public boolean comecar() {
        if (fase != Fase.SALA || !completa()) return false;
        fase = Fase.ESCOLHA;
        limpar();
        return true;
    }

    private void limpar() {
        for (int a = 0; a < assentos; a++) {
            voto[a] = null;
            pronto[a] = false;
        }
        confirmada[0] = confirmada[1] = false;
    }

    /** Voto numa carta da mão da dupla (fase de escolha). */
    public boolean escolherCarta(int assento, String id) {
        if (fase != Fase.ESCOLHA || confirmada[dupla(assento)]) return false;
        for (Baralho.Carta c : duelo.maos.get(dupla(assento))) {
            if (c.id.equals(id)) {
                voto[assento] = id;
                avancar();
                return true;
            }
        }
        return false;
    }

    /** Voto numa alternativa da pergunta da dupla (fase de argumento). */
    public boolean responder(int assento, int alternativa) {
        int d = dupla(assento);
        if (fase != Fase.ARGUMENTO || confirmada[d]) return false;
        if (alternativa < 0 || alternativa >= duelo.perguntas[d].alternativas.size()) return false;
        voto[assento] = alternativa;
        avancar();
        return true;
    }

    /** "Continuar" depois do resultado da rodada. */
    public boolean pronto(int assento) {
        if (fase != Fase.RESULTADO) return false;
        pronto[assento] = true;
        avancar();
        return true;
    }

    /** O voto comum da dupla, se todos os membros conectados votaram igual; null se não. */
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

    /** Os membros conectados da dupla já votaram, mas em coisas diferentes. */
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
        if (fase == Fase.ESCOLHA || fase == Fase.ARGUMENTO) {
            for (int d = 0; d < 2; d++) {
                if (confirmada[d]) continue;
                Object c = consenso(d);
                if (c == null) continue;
                confirmada[d] = true;
                if (fase == Fase.ESCOLHA) duelo.escolher(d, duelo.baralho.carta((String) c));
                else duelo.responder(d, (Integer) c);
            }
            if (confirmada[0] && confirmada[1]) {
                if (fase == Fase.ESCOLHA) {
                    duelo.revelar();
                    fase = Fase.ARGUMENTO;
                } else {
                    resultado = duelo.fecharRodada();
                    fase = Fase.RESULTADO;
                }
                limpar();
            }
        } else if (fase == Fase.RESULTADO) {
            for (int a = 0; a < assentos; a++) if (conectado[a] && !pronto[a]) return;
            fase = duelo.proximaRodada() ? Fase.ESCOLHA : Fase.FIM;
            limpar();
        }
    }

    // ---------------------------------------------------------------- o que cada celular vê

    public JSONObject estado(int assento) {
        int d = dupla(assento);
        try {
            JSONObject o = new JSONObject();
            o.put("t", "estado");
            o.put("fase", fase.name());
            o.put("assento", assento);
            o.put("assentos", assentos);
            o.put("dupla", d);
            o.put("nomes", new JSONArray().put(duelo.nomes[0]).put(duelo.nomes[1]));
            o.put("rodada", duelo.rodada);
            o.put("rodadas", duelo.rodadas);
            o.put("vitorias", new JSONArray().put(duelo.vitorias[0]).put(duelo.vitorias[1]));
            o.put("pontosTotais", new JSONArray().put(duelo.pontosTotais[0]).put(duelo.pontosTotais[1]));
            o.put("empates", duelo.empates);
            o.put("falacias", duelo.baralho.falacias);
            JSONArray con = new JSONArray();
            for (int a = 0; a < assentos; a++) con.put(conectado[a]);
            o.put("conectados", con);

            JSONArray mao = new JSONArray();
            for (Baralho.Carta c : duelo.maos.get(d)) mao.put(c.id);
            o.put("mao", mao);
            o.put("confirmada", confirmada[d]);
            o.put("outraConfirmada", confirmada[1 - d]);
            o.put("discordam", discordam(d));
            if (voto[assento] != null) o.put("meuVoto", voto[assento]);
            int parceiro = assento + 2 < assentos ? assento + 2 : assento - 2;
            if (assentos == 4 && voto[parceiro] != null && conectado[parceiro]) o.put("votoParceiro", voto[parceiro]);
            if (assentos == 4) o.put("parceiroConectado", conectado[parceiro]);

            // no Labirinto as cartas na mesa são a resposta: só aparecem no resultado
            boolean mesaVisivel = fase == Fase.RESULTADO || (fase == Fase.ARGUMENTO && !duelo.baralho.falacias);
            if (mesaVisivel) {
                o.put("mesa", new JSONArray().put(duelo.escolhidas[0].id).put(duelo.escolhidas[1].id));
                o.put("vantagem", new JSONArray().put(duelo.vantagem(0)).put(duelo.vantagem(1)));
            }
            if (fase == Fase.ARGUMENTO) o.put("pergunta", pergunta(duelo.perguntas[d], false, -1));
            if (fase == Fase.RESULTADO) {
                JSONObject r = new JSONObject();
                r.put("vencedor", resultado);
                r.put("pontos", new JSONArray().put(duelo.pontos(0)).put(duelo.pontos(1)));
                r.put("perguntas", new JSONArray()
                        .put(pergunta(duelo.perguntas[0], true, duelo.respostas[0]))
                        .put(pergunta(duelo.perguntas[1], true, duelo.respostas[1])));
                if (resultado < 0) r.put("sintese", duelo.baralho.sintese(duelo.escolhidas[0], duelo.escolhidas[1]));
                o.put("resultado", r);
                o.put("pronto", pronto[assento]);
                JSONArray esperando = new JSONArray();
                for (int a = 0; a < assentos; a++) if (conectado[a] && !pronto[a]) esperando.put(a);
                o.put("esperando", esperando);
            }
            if (fase == Fase.FIM) o.put("vencedor", duelo.vencedor());
            // as cartas vão junto: o baralho do outro celular pode estar desatualizado
            JSONObject cartas = new JSONObject();
            for (Baralho.Carta c : duelo.maos.get(d)) cartas.put(c.id, carta(c));
            if (duelo.escolhidas[d] != null) cartas.put(duelo.escolhidas[d].id, carta(duelo.escolhidas[d]));
            if (mesaVisivel && duelo.escolhidas[1 - d] != null) {
                cartas.put(duelo.escolhidas[1 - d].id, carta(duelo.escolhidas[1 - d]));
            }
            o.put("cartas", cartas);
            return o;
        } catch (JSONException e) {
            throw new IllegalStateException(e);
        }
    }

    private static JSONObject carta(Baralho.Carta c) throws JSONException {
        JSONObject o = new JSONObject();
        o.put("filosofo", c.filosofo);
        o.put("tese", c.tese);
        o.put("corrente", c.corrente);
        o.put("cor", c.cor);
        o.put("resumo", c.resumo);
        return o;
    }

    /** A carta descrita no estado (ou null). */
    public static Baralho.Carta carta(JSONObject estado, String id) {
        JSONObject cs = estado.optJSONObject("cartas");
        JSONObject o = cs == null ? null : cs.optJSONObject(id);
        if (o == null) return null;
        return new Baralho.Carta(id, o.optString("filosofo"), o.optString("tese"), o.optString("corrente"),
                o.optString("cor"), o.optString("resumo"), new java.util.ArrayList<>(), new java.util.ArrayList<>());
    }

    /** A pergunta; a resposta certa e a explicação só depois de responder (no resultado). */
    private static JSONObject pergunta(Baralho.Pergunta p, boolean comGabarito, int resposta) throws JSONException {
        JSONObject o = new JSONObject();
        o.put("enunciado", p.enunciado);
        JSONArray alts = new JSONArray();
        for (String a : p.alternativas) alts.put(a);
        o.put("alternativas", alts);
        o.put("objecao", p.objecao);
        if (comGabarito) {
            o.put("certa", p.certa);
            o.put("resposta", resposta);
            o.put("explicacao", p.explicacao);
        }
        return o;
    }
}
