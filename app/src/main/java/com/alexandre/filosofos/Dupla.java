package com.alexandre.filosofos;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** O que uma dupla conquistou neste celular: pontos por trilha, domínio por conceito e histórico. */
public final class Dupla {
    public final String turma;
    public final int numero;
    /** trilha → pontos acumulados */
    public final Map<String, Integer> pontos = new HashMap<>();
    /** "trilha\tconceito" → {acertos de primeira, questões respondidas} */
    public final Map<String, int[]> conceitos = new HashMap<>();
    /** id da questão → true se acertou de primeira da última vez */
    public final Map<String, Boolean> historico = new HashMap<>();
    /** duelos concluídos na Ágora (nível 2) com esta dupla neste celular: liberam o Labirinto */
    public int duelosAgora;
    /** duelos concluídos no Labirinto (nível 3): liberam a Escola de Atenas */
    public int duelosLabirinto;
    /** Escola de Atenas: adversários já vencidos na campanha, em ordem */
    public int rpgCampanha;

    public Dupla(String turma, int numero) {
        this.turma = turma;
        this.numero = numero;
    }

    public String chave() {
        return turma + "|" + numero;
    }

    public String nome() {
        return "Dupla " + numero;
    }

    public int pontos(String trilha) {
        Integer p = pontos.get(trilha);
        return p == null ? 0 : p;
    }

    public void somar(String trilha, int mais) {
        pontos.put(trilha, pontos(trilha) + mais);
    }

    /** Registra a primeira tentativa numa questão (as seguintes não mudam o domínio). */
    public void registrar(Questao q, boolean acertouDePrimeira) {
        int[] c = conceitos.computeIfAbsent(q.trilha + "\t" + q.conceito, k -> new int[2]);
        if (acertouDePrimeira) c[0]++;
        c[1]++;
        historico.put(q.id, acertouDePrimeira);
    }

    /** Conceito → {acertos, respondidas} desta trilha, na ordem dada (os sem resposta ficam fora). */
    public Map<String, int[]> dominio(String trilha, List<String> ordem) {
        Map<String, int[]> m = new LinkedHashMap<>();
        for (String c : ordem) {
            int[] v = conceitos.get(trilha + "\t" + c);
            if (v != null && v[1] > 0) m.put(c, v);
        }
        // conceitos que vieram de questões mas não estão na lista da Config
        String prefixo = trilha + "\t";
        for (Map.Entry<String, int[]> e : conceitos.entrySet()) {
            String c = e.getKey().startsWith(prefixo) ? e.getKey().substring(prefixo.length()) : null;
            if (c != null && !c.isEmpty() && !m.containsKey(c) && e.getValue()[1] > 0) m.put(c, e.getValue());
        }
        return m;
    }

    /** Pontos guardados na planilha (outro celular): fica com o maior. */
    public boolean juntarPontos(String trilha, int daPlanilha) {
        if (daPlanilha <= pontos(trilha)) return false;
        pontos.put(trilha, daPlanilha);
        return true;
    }

    public String paraJson() {
        try {
            JSONObject o = new JSONObject();
            o.put("turma", turma);
            o.put("numero", numero);
            o.put("pontos", new JSONObject(pontos));
            JSONObject c = new JSONObject();
            for (Map.Entry<String, int[]> e : conceitos.entrySet()) {
                c.put(e.getKey(), e.getValue()[0] + "/" + e.getValue()[1]);
            }
            o.put("conceitos", c);
            o.put("historico", new JSONObject(historico));
            o.put("duelosAgora", duelosAgora);
            o.put("duelosLabirinto", duelosLabirinto);
            o.put("rpgCampanha", rpgCampanha);
            return o.toString();
        } catch (JSONException e) {
            throw new IllegalStateException(e);
        }
    }

    public static Dupla deJson(String texto, String turma, int numero) {
        Dupla d = new Dupla(turma, numero);
        if (texto == null) return d;
        try {
            JSONObject o = new JSONObject(texto);
            JSONObject p = o.optJSONObject("pontos");
            if (p != null) {
                for (Iterator<String> it = p.keys(); it.hasNext(); ) {
                    String k = it.next();
                    d.pontos.put(k, p.optInt(k));
                }
            }
            JSONObject c = o.optJSONObject("conceitos");
            if (c != null) {
                for (Iterator<String> it = c.keys(); it.hasNext(); ) {
                    String k = it.next();
                    String[] v = c.optString(k).split("/");
                    if (v.length == 2) {
                        try {
                            d.conceitos.put(k, new int[]{Integer.parseInt(v[0]), Integer.parseInt(v[1])});
                        } catch (NumberFormatException ignorado) {
                            // entrada estragada: ignora só ela
                        }
                    }
                }
            }
            d.duelosAgora = o.optInt("duelosAgora");
            d.duelosLabirinto = o.optInt("duelosLabirinto");
            d.rpgCampanha = o.optInt("rpgCampanha");
            JSONObject h = o.optJSONObject("historico");
            if (h != null) {
                for (Iterator<String> it = h.keys(); it.hasNext(); ) {
                    String k = it.next();
                    d.historico.put(k, h.optBoolean(k));
                }
            }
        } catch (JSONException ignorado) {
            // arquivo corrompido: começa do zero
        }
        return d;
    }
}
