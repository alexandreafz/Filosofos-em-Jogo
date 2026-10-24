package com.alexandre.filosofos;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * A batalha da Escola de Atenas (nível 4) em rede, com 2 ou 4 celulares: no celular que criou rodam a
 * {@link PartidaRpg} e o {@link Rede.Servidor}; os outros mandam as escolhas e desenham o estado
 * recebido. Mesma rede e mesmo jeito de entrar da Ágora e do Labirinto ({@link PartidaActivity}).
 */
public class RpgRedeActivity extends Activity {

    private List<Personagem> todos;
    private boolean anfitriao, saindo;

    private PartidaRpg partida;
    private Rede.Servidor servidor;
    private Rede.Anuncio anuncio;
    private final Map<Integer, Integer> assentoDaConexao = new HashMap<>();
    private final Map<String, Integer> assentoDoCelular = new HashMap<>();

    private Rede.Cliente cliente;
    private String host, meuId;

    private JSONObject estado;
    private String chaveTela = "";
    private String marcado;
    private int alternativa = -1;
    private LinearLayout corpo, botoes;
    private ScrollView rolagem;

    @Override
    protected void onCreate(Bundle salvo) {
        super.onCreate(salvo);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        todos = BatalhaActivity.personagens(this);
        anfitriao = getIntent().getBooleanExtra(PartidaActivity.EXTRA_ANFITRIAO, false);
        SharedPreferences prefs = getSharedPreferences("prefs", MODE_PRIVATE);
        meuId = prefs.getString("celular", null);
        if (meuId == null) {
            meuId = UUID.randomUUID().toString();
            prefs.edit().putString("celular", meuId).apply();
        }
        LinearLayout raiz = new LinearLayout(this);
        raiz.setOrientation(LinearLayout.VERTICAL);
        Ui.respeitarBarras(raiz);
        rolagem = new ScrollView(this);
        corpo = new LinearLayout(this);
        corpo.setOrientation(LinearLayout.VERTICAL);
        int m = Ui.dp(this, 16);
        corpo.setPadding(m, m, m, m);
        rolagem.addView(corpo);
        raiz.addView(rolagem, new LinearLayout.LayoutParams(-1, 0, 1));
        botoes = new LinearLayout(this);
        botoes.setOrientation(LinearLayout.VERTICAL);
        botoes.setPadding(m, Ui.dp(this, 8), m, m);
        raiz.addView(botoes);
        setContentView(raiz);
        if (anfitriao) criar();
        else entrar();
    }

    // ---------------------------------------------------------------- rede (como em PartidaActivity)

    private void criar() {
        String n1 = getIntent().getStringExtra(PartidaActivity.EXTRA_NOME1), n2 = getIntent().getStringExtra(PartidaActivity.EXTRA_NOME2);
        partida = new PartidaRpg(todos, n1 == null ? "Dupla 1" : n1, n2 == null ? "Dupla 2" : n2,
                getIntent().getIntExtra(PartidaActivity.EXTRA_ASSENTOS, 2), new Random());
        Dados dados = new Dados(this);
        dados.carregar();
        partida.esperaGolpe = dados.config.esperaGolpe;
        partida.banco = dados.banco;
        servidor = new Rede.Servidor(new Rede.Servidor.Ouvinte() {
            @Override
            public void chegou(int conexao, JSONObject m) {
                recebido(conexao, m);
            }

            @Override
            public void saiu(int conexao) {
                Integer a = assentoDaConexao.remove(conexao);
                if (a != null) partida.conectar(a, false);
                atualizar();
            }
        });
        try {
            servidor.abrir();
        } catch (IOException e) {
            Ui.dialogo(this).setMessage("Não consegui abrir a batalha neste celular (" + e.getMessage()
                            + "). Feche outro duelo aberto e tente de novo.")
                    .setPositiveButton("OK", (d, w) -> finish()).setCancelable(false).show();
            return;
        }
        anuncio = new Rede.Anuncio(this);
        anuncio.anunciar("Escola de Atenas · " + partida.nomes[0] + " × " + partida.nomes[1]);
        assentoDoCelular.put(meuId, 0);
        atualizar();
    }

    private void recebido(int conexao, JSONObject m) {
        if (m.optString("t").equals("oi")) {
            String id = m.optString("id");
            Integer a = assentoDoCelular.get(id);
            if (a != null && partida.conectado(a)) a = null;
            if (a == null && partida.fase == PartidaRpg.Fase.SALA) a = partida.livre();
            if (a == null || a < 0) {
                servidor.enviar(conexao, Rede.msg("cheio", "motivo", partida.fase == PartidaRpg.Fase.SALA
                        ? "A batalha já está com todos os celulares." : "A batalha já começou."));
                servidor.desligar(conexao);
                return;
            }
            assentoDaConexao.put(conexao, a);
            assentoDoCelular.put(id, a);
            partida.conectar(a, true);
            atualizar();
            return;
        }
        Integer a = assentoDaConexao.get(conexao);
        if (a != null) aplicar(a, m);
    }

    private void aplicar(int assento, JSONObject m) {
        switch (m.optString("t")) {
            case "filosofo": partida.escolher(assento, m.optString("id")); break;
            case "jogada": partida.jogar(assento, m.optString("jogada")); break;
            case "resp": partida.responder(assento, m.optInt("alt", -1)); break;
            case "comecar":
                if (assento == 0) partida.comecar();
                break;
            default:
                return;
        }
        atualizar();
    }

    private void atualizar() {
        for (Map.Entry<Integer, Integer> e : assentoDaConexao.entrySet()) {
            servidor.enviar(e.getKey(), partida.estado(e.getValue()));
        }
        desenhar(partida.estado(0));
    }

    private void entrar() {
        host = getIntent().getStringExtra(PartidaActivity.EXTRA_HOST);
        aviso("Conectando a " + host + "…");
        cliente = new Rede.Cliente(new Rede.Cliente.Ouvinte() {
            @Override
            public void conectou() {
                cliente.enviar(Rede.msg("oi", "id", meuId));
                aviso("Conectado. Esperando a sala…");
            }

            @Override
            public void chegou(JSONObject m) {
                if (m.optString("t").equals("estado")) {
                    if (!m.optBoolean("rpg")) {
                        saindo = true;
                        cliente.fechar();
                        Ui.dialogo(RpgRedeActivity.this).setMessage("Este duelo é "
                                        + (m.optBoolean("falacias") ? "do Labirinto dos Sofistas (nível 3)" : "da Ágora (nível 2)")
                                        + ". Entrem por lá.")
                                .setPositiveButton("OK", (d, w) -> finish()).setCancelable(false).show();
                        return;
                    }
                    desenhar(m);
                } else if (m.optString("t").equals("cheio")) {
                    saindo = true;
                    Ui.dialogo(RpgRedeActivity.this).setMessage(m.optString("motivo"))
                            .setPositiveButton("OK", (d, w) -> finish()).setCancelable(false).show();
                }
            }

            @Override
            public void caiu(String motivo) {
                if (saindo || isFinishing()) return;
                Ui.dialogo(RpgRedeActivity.this).setTitle("Conexão perdida").setMessage(motivo)
                        .setPositiveButton("Tentar de novo", (d, w) -> entrar())
                        .setNegativeButton("Sair", (d, w) -> finish())
                        .setCancelable(false).show();
            }
        });
        cliente.conectar(host, Rede.PORTA);
    }

    private void enviar(JSONObject m) {
        if (anfitriao) aplicar(0, m);
        else if (cliente != null) cliente.enviar(m);
    }

    @Override
    public void onBackPressed() {
        if (estado != null && estado.optString("fase").equals("FIM")) {
            super.onBackPressed();
            return;
        }
        Ui.dialogo(this).setMessage(anfitriao ? "Encerrar a batalha para todos os celulares?" : "Sair da batalha?")
                .setPositiveButton("Sair", (d, w) -> finish())
                .setNegativeButton("Continuar", null).show();
    }

    @Override
    protected void onDestroy() {
        saindo = true;
        if (anuncio != null) anuncio.parar();
        if (servidor != null) servidor.fechar();
        if (cliente != null) cliente.fechar();
        super.onDestroy();
    }

    // ---------------------------------------------------------------- telas

    private void aviso(String s) {
        corpo.removeAllViews();
        botoes.removeAllViews();
        TextView t = Ui.texto(this, 16, R.color.texto_suave);
        t.setText(s);
        corpo.addView(t);
    }

    private void desenhar(JSONObject e) {
        estado = e;
        String chave = e.optString("fase") + "/" + e.optInt("vez") + "/" + e.optBoolean("respondendo")
                + "/" + e.optJSONArray("registro");
        if (!chave.equals(chaveTela)) {
            chaveTela = chave;
            marcado = null;
            alternativa = -1;
        }
        corpo.removeAllViews();
        botoes.removeAllViews();
        TextView rot = Ui.rotulo(this, "Escola de Atenas · em rede · " + e.optInt("assentos") + " celulares",
                R.color.texto_suave);
        rot.setPadding(0, 0, 0, Ui.dp(this, 6));
        corpo.addView(rot);
        switch (e.optString("fase")) {
            case "SALA": sala(e); break;
            case "ESCOLHA": escolha(e); break;
            case "BATALHA": batalha(e); break;
            default: fim(e);
        }
    }

    private String nome(JSONObject e, int d) {
        return e.optJSONArray("nomes").optString(d);
    }

    private int cor(int d) {
        return d == 0 ? R.color.dupla1 : R.color.dupla2;
    }

    private String quem(JSONObject e, int assento) {
        return nome(e, Partida.dupla(assento)) + (e.optInt("assentos") == 4 ? " · membro " + Partida.membro(assento) : "");
    }

    private void sala(JSONObject e) {
        corpo.addView(Ui.titulo(this, 24, "Sala da batalha"));
        JSONArray con = e.optJSONArray("conectados");
        LinearLayout c = Ui.cartao(this, R.color.cartao, R.color.borda, 0);
        int prontos = 0;
        for (int a = 0; a < con.length(); a++) {
            boolean ok = con.optBoolean(a);
            if (ok) prontos++;
            TextView l = Ui.texto(this, 16, ok ? cor(Partida.dupla(a)) : R.color.texto_suave);
            l.setText((ok ? "● " : "○ ") + quem(e, a) + (a == e.optInt("assento") ? " (este celular)" : "")
                    + (ok ? "" : ": esperando…"));
            l.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 4));
            c.addView(l);
        }
        corpo.addView(c);
        if (anfitriao) {
            List<String> ips = Rede.enderecos();
            TextView t = Ui.texto(this, 14, R.color.texto_suave);
            t.setText("Nos outros celulares: mesmo Wi-Fi › Filósofos em Jogo › Escola de Atenas › Duelo em rede › "
                    + "Entrar. Endereço, se precisar digitar: " + (ips.isEmpty() ? "(sem rede)" : String.join(" ou ", ips)) + ".");
            corpo.addView(t);
            Button b = botao(prontos == con.length() ? "Começar a batalha" : "Esperando " + (con.length() - prontos)
                    + (con.length() - prontos == 1 ? " celular" : " celulares"), true, v -> enviar(Rede.msg("comecar")));
            b.setAlpha(prontos == con.length() ? 1f : 0.5f);
        } else {
            TextView t = Ui.texto(this, 15, R.color.texto_suave);
            t.setText("Quando todos estiverem na sala, quem criou a batalha começa.");
            corpo.addView(t);
        }
    }

    /** Com 4 celulares: o que o parceiro marcou e o aviso de que discordam. */
    private void consenso(JSONObject e, String rotuloParceiro) {
        if (e.optInt("assentos") != 4) return;
        if (!e.optBoolean("parceiroConectado", true)) {
            nota("Parceiro fora da rede: este celular decide pela dupla.", R.color.texto_suave);
        } else if (e.optBoolean("discordam")) {
            nota("Vocês discordam: conversem e marquem a mesma coisa.", R.color.laranja);
        } else if (rotuloParceiro != null) {
            nota("O parceiro marcou: " + rotuloParceiro, R.color.azul);
        }
    }

    private void nota(String s, int cor) {
        TextView t = Ui.texto(this, 14, cor);
        t.setText(s);
        t.setPadding(0, Ui.dp(this, 2), 0, Ui.dp(this, 8));
        corpo.addView(t);
    }

    private void escolha(JSONObject e) {
        int d = e.optInt("dupla");
        String minha = e.optString("minhaEscolha");
        TextView n = Ui.titulo(this, 20, nome(e, d) + ": escolham o filósofo");
        n.setTextColor(getColor(cor(d)));
        corpo.addView(n);
        if (!minha.isEmpty()) {
            Personagem p = Personagem.achar(todos, minha);
            if (p != null) corpo.addView(PersonagemView.criar(this, p, true, true));
            nota(e.optBoolean("outraEscolheu") ? "Começando…" : "Esperando " + nome(e, 1 - d) + " escolher.", R.color.texto_suave);
            return;
        }
        Personagem pv = Personagem.achar(todos, e.optString("votoParceiro", ""));
        consenso(e, pv == null ? null : pv.nome);
        String voto = e.optString("meuVoto", null);
        if (marcado == null) marcado = voto;
        for (Personagem p : todos) {
            View v = PersonagemView.criar(this, p, true, p.id.equals(marcado));
            v.setOnClickListener(x -> {
                marcado = p.id;
                desenhar(estado);
            });
            corpo.addView(v);
        }
        Button b = botao(voto != null && voto.equals(marcado) ? "Esperando o parceiro…" : "Lutar com este filósofo", true,
                v -> {
                    if (marcado != null) enviar(Rede.msg("filosofo", "id", marcado));
                });
        b.setAlpha(marcado == null ? 0.5f : 1f);
    }

    private void painel(JSONObject e, int lado) {
        JSONObject l = e.optJSONArray("lados").optJSONObject(lado);
        Personagem p = Personagem.achar(todos, l.optString("p"));
        if (p == null) return;
        boolean vez = e.optInt("vez") == lado && e.optString("fase").equals("BATALHA");
        LinearLayout c = Ui.cartao(this, R.color.cartao, vez ? R.color.laranja : R.color.borda, vez ? 2 : 0);
        LinearLayout topo = new LinearLayout(this);
        topo.setGravity(Gravity.CENTER_VERTICAL);
        topo.addView(PersonagemView.disco(this, p, 40));
        LinearLayout nomes = new LinearLayout(this);
        nomes.setOrientation(LinearLayout.VERTICAL);
        nomes.addView(Ui.titulo(this, 17, p.nome));
        TextView q = Ui.texto(this, 13, cor(lado));
        q.setText(nome(e, lado) + " · " + p.escola);
        nomes.addView(q);
        topo.addView(nomes, new LinearLayout.LayoutParams(0, -2, 1));
        int vida = l.optInt("vida");
        int cv = vida > 50 ? R.color.certa_borda : vida > 25 ? R.color.laranja : R.color.errada_borda;
        TextView v = Ui.titulo(this, 20, String.valueOf(vida));
        v.setTextColor(getColor(cv));
        topo.addView(v);
        c.addView(topo);
        c.addView(Ui.barra(this, vida / (float) Batalha.VIDA, cv));
        JSONArray ef = l.optJSONArray("efeitos");
        if (ef != null && ef.length() > 0) {
            StringBuilder s = new StringBuilder();
            for (int i = 0; i < ef.length(); i++) s.append(i > 0 ? " · " : "").append(ef.optString(i));
            TextView t = Ui.texto(this, 12, R.color.azul);
            t.setText(s);
            t.setPadding(0, Ui.dp(this, 6), 0, 0);
            c.addView(t);
        }
        corpo.addView(c);
    }

    private void tabuleiro(JSONObject e) {
        painel(e, 1 - e.optInt("dupla"));
        TextView x = Ui.titulo(this, 18, "×");
        x.setGravity(Gravity.CENTER);
        x.setTextColor(getColor(R.color.laranja));
        corpo.addView(x);
        painel(e, e.optInt("dupla"));
    }

    private void registro(JSONObject e) {
        JSONArray r = e.optJSONArray("registro");
        if (r == null || r.length() == 0) return;
        LinearLayout c = Ui.cartao(this, R.color.cartao_claro, R.color.borda, 0);
        c.addView(Ui.rotulo(this, "O que aconteceu", R.color.texto_suave));
        for (int i = r.length() - 1; i >= 0; i--) {
            TextView t = Ui.texto(this, 14, i == r.length() - 1 ? R.color.texto : R.color.texto_suave);
            t.setText(r.optString(i));
            t.setPadding(0, Ui.dp(this, 3), 0, 0);
            c.addView(t);
        }
        corpo.addView(c);
    }

    /** A última pergunta respondida (por qualquer dupla), com o gabarito. */
    private void ultima(JSONObject e) {
        JSONObject u = e.optJSONObject("ultima");
        if (u == null) return;
        boolean certo = u.optInt("resposta") == u.optInt("certa");
        LinearLayout c = Ui.cartao(this, certo ? R.color.certa_fundo : R.color.errada_fundo,
                certo ? R.color.certa_borda : R.color.errada_borda, 1);
        c.addView(Ui.rotulo(this, "Pergunta de " + nome(e, u.optInt("dupla")) + (certo ? " · certo" : " · errado"),
                certo ? R.color.certa_borda : R.color.errada_borda));
        JSONArray alts = u.optJSONArray("alternativas");
        TextView t = Ui.texto(this, 14, R.color.texto);
        t.setText(alts.optString(u.optInt("certa")) + "\n" + u.optString("explicacao"));
        c.addView(t);
        corpo.addView(c);
    }

    private void batalha(JSONObject e) {
        int d = e.optInt("dupla");
        boolean minhaVez = e.optInt("vez") == d;
        tabuleiro(e);
        if (!minhaVez) {
            nota((e.optBoolean("respondendo") ? nome(e, 1 - d) + " está respondendo a pergunta…"
                    : "Vez de " + nome(e, 1 - d) + "…"), R.color.texto_suave);
            ultima(e);
            registro(e);
            return;
        }
        if (e.optBoolean("respondendo")) {
            JSONObject p = e.optJSONObject("pergunta");
            String pv = e.has("votoParceiro") ? String.valueOf((char) ('A' + e.optInt("votoParceiro"))) : null;
            consenso(e, pv);
            LinearLayout c = Ui.cartao(this, R.color.cartao, R.color.laranja, 1);
            TextView en = Ui.texto(this, 17, R.color.texto);
            en.setText(p.optString("enunciado"));
            c.addView(en);
            corpo.addView(c);
            int voto = e.has("meuVoto") ? e.optInt("meuVoto") : -1;
            if (alternativa < 0) alternativa = voto;
            JSONArray alts = p.optJSONArray("alternativas");
            for (int i = 0; i < alts.length(); i++) {
                int k = i;
                boolean sel = i == alternativa;
                LinearLayout a = Ui.cartao(this, sel ? R.color.selecionada_fundo : R.color.cartao,
                        sel ? R.color.laranja : R.color.borda, sel ? 2 : 1);
                TextView t = Ui.texto(this, 15, R.color.texto);
                t.setText(Ui.marcacao("**" + (char) ('A' + i) + ".** " + alts.optString(i)));
                a.addView(t);
                a.setOnClickListener(v -> {
                    alternativa = k;
                    desenhar(estado);
                });
                corpo.addView(a);
            }
            Button b = botao(voto >= 0 && voto == alternativa ? "Esperando o parceiro…" : "Confirmar", true, v -> {
                if (alternativa >= 0) enviar(Rede.msg("resp", "alt", alternativa));
            });
            b.setAlpha(alternativa < 0 ? 0.5f : 1f);
            return;
        }
        String pv = e.optString("votoParceiro", null);
        consenso(e, pv == null ? null : rotuloJogada(e, pv));
        TextView vez = Ui.titulo(this, 17, "Sua vez, " + nome(e, d));
        vez.setTextColor(getColor(cor(d)));
        corpo.addView(vez);
        Personagem eu = Personagem.achar(todos, e.optJSONArray("lados").optJSONObject(d).optString("p"));
        int espera = e.optJSONArray("lados").optJSONObject(d).optInt("espera");
        String meuVoto = e.optString("meuVoto", "");
        int esperaG = e.optJSONArray("lados").optJSONObject(d).optInt("esperaGolpe");
        Button g = jogada("golpe", "Golpe simples" + (esperaG > 0 ? " (espera " + esperaG + ")" : ""), false, meuVoto);
        g.setAlpha(esperaG > 0 ? 0.45f : 1f);
        jogada("especial", (eu == null ? "Especial" : eu.especial) + " (responder pergunta)", true, meuVoto);
        Button h = jogada("habilidade", (eu == null ? "Habilidade" : eu.habilidade) + (espera > 0 ? " (espera " + espera + ")" : ""),
                false, meuVoto);
        h.setAlpha(espera > 0 ? 0.45f : 1f);
        ultima(e);
        registro(e);
    }

    private String rotuloJogada(JSONObject e, String jogada) {
        Personagem eu = Personagem.achar(todos, e.optJSONArray("lados").optJSONObject(e.optInt("dupla")).optString("p"));
        switch (jogada) {
            case "especial": return eu == null ? "especial" : eu.especial;
            case "habilidade": return eu == null ? "habilidade" : eu.habilidade;
            default: return "golpe simples";
        }
    }

    private Button jogada(String jogada, String texto, boolean principal, String meuVoto) {
        boolean minha = jogada.equals(meuVoto);
        return botao(minha ? texto + " ✔" : texto, principal, v -> enviar(Rede.msg("jogada", "jogada", jogada)));
    }

    private void fim(JSONObject e) {
        int v = e.optInt("vencedor", -1);
        if (estado.optJSONArray("lados") != null) tabuleiro(e);
        TextView t = Ui.titulo(this, 24, v >= 0 ? nome(e, v) + " venceu!" : "Fim da batalha");
        if (v >= 0) t.setTextColor(getColor(cor(v)));
        t.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 6));
        corpo.addView(t);
        registro(e);
        botao("Voltar", true, x -> finish());
    }

    private Button botao(String texto, boolean principal, View.OnClickListener acao) {
        Button b = Ui.botao(this, texto, principal);
        b.setOnClickListener(acao);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        if (botoes.getChildCount() > 0) lp.topMargin = Ui.dp(this, 8);
        botoes.addView(b, lp);
        return b;
    }
}
