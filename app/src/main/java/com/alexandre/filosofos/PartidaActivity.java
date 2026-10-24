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
 * O duelo em rede, com 2 ou 4 celulares. No celular que criou (anfitrião) rodam a {@link Partida} e
 * o {@link Rede.Servidor}; os outros só mandam as escolhas e desenham o estado que recebem. A tela é
 * a mesma nos dois casos: tudo sai de {@link #desenhar(JSONObject)}.
 */
public class PartidaActivity extends Activity {

    public static final String EXTRA_ANFITRIAO = "anfitriao", EXTRA_ASSENTOS = "assentos",
            EXTRA_HOST = "host", EXTRA_NOME1 = "nome1", EXTRA_NOME2 = "nome2";

    /** 2 = Ágora, 3 = Labirinto dos Sofistas (o mesmo extra de DueloActivity) */
    private int nivel;
    private boolean contado;

    private Baralho baralho;
    private boolean anfitriao;
    private boolean saindo;

    // anfitrião
    private Partida partida;
    private Rede.Servidor servidor;
    private Rede.Anuncio anuncio;
    /** conexão → assento; identificação do celular → assento (para voltar ao mesmo lugar se cair) */
    private final Map<Integer, Integer> assentoDaConexao = new HashMap<>();
    private final Map<String, Integer> assentoDoCelular = new HashMap<>();

    // convidado
    private Rede.Cliente cliente;
    private String host;
    private String meuId;

    // tela
    private JSONObject estado;
    private String chaveTela = "";
    private String cartaMarcada;
    private int alternativaMarcada = -1;
    private LinearLayout corpo, botoes;
    private ScrollView rolagem;

    @Override
    protected void onCreate(Bundle salvo) {
        super.onCreate(salvo);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        nivel = getIntent().getIntExtra(DueloActivity.EXTRA_NIVEL, 2);
        baralho = DueloActivity.carregar(this, nivel);
        anfitriao = getIntent().getBooleanExtra(EXTRA_ANFITRIAO, false);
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

    // ---------------------------------------------------------------- anfitrião

    private void criar() {
        String n1 = getIntent().getStringExtra(EXTRA_NOME1), n2 = getIntent().getStringExtra(EXTRA_NOME2);
        int assentos = getIntent().getIntExtra(EXTRA_ASSENTOS, 2);
        partida = new Partida(new Duelo(baralho, n1 == null ? "Dupla 1" : n1, n2 == null ? "Dupla 2" : n2,
                new Random()), assentos);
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
            Ui.dialogo(this).setMessage("Não consegui abrir o duelo neste celular (" + e.getMessage()
                            + "). Feche outro duelo aberto e tente de novo.")
                    .setPositiveButton("OK", (d, w) -> finish()).setCancelable(false).show();
            return;
        }
        anuncio = new Rede.Anuncio(this);
        anuncio.anunciar((nivel == 3 ? "Labirinto · " : "Ágora · ") + partida.duelo.nomes[0] + " × "
                + partida.duelo.nomes[1]);
        assentoDoCelular.put(meuId, 0);
        atualizar();
    }

    private void recebido(int conexao, JSONObject m) {
        String t = m.optString("t");
        if (t.equals("oi")) {
            String id = m.optString("id");
            Integer a = assentoDoCelular.get(id);
            if (a != null && partida.conectado(a)) a = null;   // o mesmo celular duas vezes: trata como novo
            if (a == null && partida.fase == Partida.Fase.SALA) a = partida.livre();
            if (a == null || a < 0) {
                servidor.enviar(conexao, Rede.msg("cheio", "motivo", partida.fase == Partida.Fase.SALA
                        ? "O duelo já está com todos os celulares." : "O duelo já começou."));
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
            case "carta": partida.escolherCarta(assento, m.optString("id")); break;
            case "resp": partida.responder(assento, m.optInt("alt", -1)); break;
            case "pronto": partida.pronto(assento); break;
            case "comecar":
                if (assento == 0) partida.comecar();
                break;
            default:
                return;
        }
        atualizar();
    }

    /** Manda a cada celular o que ele pode ver e redesenha esta tela. */
    private void atualizar() {
        for (Map.Entry<Integer, Integer> e : assentoDaConexao.entrySet()) {
            servidor.enviar(e.getKey(), partida.estado(e.getValue()));
        }
        desenhar(partida.estado(0));
    }

    // ---------------------------------------------------------------- convidado

    private void entrar() {
        host = getIntent().getStringExtra(EXTRA_HOST);
        mostrarAviso("Conectando a " + host + "…");
        cliente = new Rede.Cliente(new Rede.Cliente.Ouvinte() {
            @Override
            public void conectou() {
                cliente.enviar(Rede.msg("oi", "id", meuId));
                mostrarAviso("Conectado. Esperando a sala…");
            }

            @Override
            public void chegou(JSONObject m) {
                if (m.optString("t").equals("estado")) {
                    if (m.optBoolean("rpg") || m.optBoolean("falacias") != (nivel == 3)) {
                        // entrou pelo nível errado: o duelo é do outro nível
                        saindo = true;
                        cliente.fechar();
                        Ui.dialogo(PartidaActivity.this).setMessage("Este duelo é "
                                        + (m.optBoolean("rpg") ? "da Escola de Atenas (nível 4)"
                                        : m.optBoolean("falacias") ? "do Labirinto dos Sofistas (nível 3)" : "da Ágora (nível 2)")
                                        + ". Entrem por lá.")
                                .setPositiveButton("OK", (d, w) -> finish()).setCancelable(false).show();
                        return;
                    }
                    desenhar(m);
                } else if (m.optString("t").equals("cheio")) {
                    saindo = true;
                    Ui.dialogo(PartidaActivity.this).setMessage(m.optString("motivo"))
                            .setPositiveButton("OK", (d, w) -> finish()).setCancelable(false).show();
                }
            }

            @Override
            public void caiu(String motivo) {
                if (saindo || isFinishing()) return;
                Ui.dialogo(PartidaActivity.this).setTitle("Conexão perdida").setMessage(motivo)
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
        String fase = estado == null ? "" : estado.optString("fase");
        if (fase.equals("FIM")) {
            super.onBackPressed();
            return;
        }
        Ui.dialogo(this).setMessage(anfitriao ? "Encerrar o duelo para todos os celulares?" : "Sair do duelo?")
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

    private void mostrarAviso(String s) {
        corpo.removeAllViews();
        botoes.removeAllViews();
        TextView t = Ui.texto(this, 16, R.color.texto_suave);
        t.setText(s);
        corpo.addView(t);
    }

    private void desenhar(JSONObject e) {
        estado = e;
        String chave = e.optString("fase") + "/" + e.optInt("rodada");
        if (!chave.equals(chaveTela)) {
            chaveTela = chave;
            cartaMarcada = null;
            alternativaMarcada = -1;
            rolagem.post(() -> rolagem.scrollTo(0, 0));
        }
        corpo.removeAllViews();
        botoes.removeAllViews();
        switch (e.optString("fase")) {
            case "SALA": sala(e); break;
            case "ESCOLHA": escolha(e); break;
            case "ARGUMENTO": argumento(e); break;
            case "RESULTADO": resultado(e); break;
            default: fim(e);
        }
    }

    /** A carta pelo id: a que veio no estado (do celular que criou) ou, se faltar, a do baralho daqui. */
    private Baralho.Carta carta(String id) {
        Baralho.Carta c = estado == null ? null : Partida.carta(estado, id);
        return c != null ? c : baralho.carta(id);
    }

    private String nome(JSONObject e, int dupla) {
        return e.optJSONArray("nomes").optString(dupla);
    }

    private int cor(int dupla) {
        return dupla == 0 ? R.color.dupla1 : R.color.dupla2;
    }

    private TextView nomeDupla(JSONObject e, int dupla, float sp) {
        TextView t = Ui.titulo(this, sp, nome(e, dupla));
        t.setTextColor(getColor(cor(dupla)));
        return t;
    }

    /** "Dupla 1 · membro 2", como aparece na sala. */
    private String quem(JSONObject e, int assento) {
        return nome(e, Partida.dupla(assento)) + (e.optInt("assentos") == 4 ? " · membro " + Partida.membro(assento) : "");
    }

    private void cabecalho(JSONObject e) {
        JSONArray v = e.optJSONArray("vitorias");
        TextView t = Ui.rotulo(this, "Rodada " + (e.optInt("rodada") + 1) + " de " + e.optInt("rodadas") + " · "
                + nome(e, 0) + " " + v.optInt(0) + " × " + v.optInt(1) + " " + nome(e, 1), R.color.texto_suave);
        t.setPadding(0, 0, 0, Ui.dp(this, 6));
        corpo.addView(t);
        int a = e.optInt("assento");
        TextView eu = Ui.texto(this, 13, cor(Partida.dupla(a)));
        eu.setText("Este celular: " + quem(e, a));
        eu.setPadding(0, 0, 0, Ui.dp(this, 10));
        corpo.addView(eu);
    }

    private void aviso(String rotulo, String texto, int cor) {
        LinearLayout c = Ui.cartao(this, R.color.cartao_claro, cor, 1);
        c.addView(Ui.rotulo(this, rotulo, cor));
        TextView t = Ui.texto(this, 15, R.color.texto);
        t.setText(texto);
        c.addView(t);
        corpo.addView(c);
    }

    private void sala(JSONObject e) {
        corpo.addView(Ui.rotulo(this, "Duelo em rede · " + e.optInt("assentos") + " celulares", R.color.texto_suave));
        TextView t = Ui.titulo(this, 26, "Sala do duelo");
        t.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 10));
        corpo.addView(t);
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
            aviso("Como entrar", "Nos outros celulares: mesmo Wi-Fi (ou o roteamento deste celular) › Ágora › "
                    + "Duelo em rede › Entrar. Se o duelo não aparecer na lista, digitem o endereço: "
                    + (ips.isEmpty() ? "(sem rede)" : String.join(" ou ", ips)) + ".", R.color.azul);
            Button b = botao(prontos == con.length() ? "Começar o duelo" : "Esperando " + (con.length() - prontos)
                    + (con.length() - prontos == 1 ? " celular" : " celulares"), true, v -> enviar(Rede.msg("comecar")));
            b.setEnabled(prontos == con.length());
            b.setAlpha(prontos == con.length() ? 1f : 0.5f);
        } else {
            TextView w = Ui.texto(this, 15, R.color.texto_suave);
            w.setText("Quando todos estiverem na sala, quem criou o duelo começa.");
            corpo.addView(w);
        }
    }

    private void escolha(JSONObject e) {
        cabecalho(e);
        int d = e.optInt("dupla");
        boolean quatro = e.optInt("assentos") == 4;
        if (e.optBoolean("confirmada")) {
            aviso("Carta escolhida", e.optBoolean("outraConfirmada") ? "Revelando…"
                    : "Esperando " + nome(e, 1 - d) + " escolher.", cor(d));
            Baralho.Carta c = carta(e.optString("meuVoto", ""));
            if (c != null) corpo.addView(CartaView.criar(this, c, true, true));
            return;
        }
        corpo.addView(nomeDupla(e, d, 22));
        TextView t = Ui.texto(this, 15, R.color.texto_suave);
        t.setText(quatro ? "Escolham juntos a tese desta rodada: a carta só vale quando os dois marcarem a mesma."
                : "Escolham a tese que vão defender nesta rodada.");
        t.setPadding(0, Ui.dp(this, 2), 0, Ui.dp(this, 10));
        corpo.addView(t);
        consenso(e, true);

        JSONArray mao = e.optJSONArray("mao");
        String voto = e.optString("meuVoto", null);
        if (cartaMarcada == null) cartaMarcada = voto;
        for (int i = 0; i < mao.length(); i++) {
            Baralho.Carta c = carta(mao.optString(i));
            if (c == null) continue;
            View v = CartaView.criar(this, c, true, c.id.equals(cartaMarcada));
            v.setOnClickListener(x -> {
                cartaMarcada = c.id;
                desenhar(estado);
            });
            corpo.addView(v);
        }
        Button b = botao(voto != null && voto.equals(cartaMarcada) ? "Esperando o parceiro…" : "Jogar esta carta",
                true, v -> {
                    if (cartaMarcada != null) enviar(Rede.msg("carta", "id", cartaMarcada));
                });
        b.setAlpha(cartaMarcada == null ? 0.5f : 1f);
    }

    /** Com 4 celulares: o que o parceiro marcou e o aviso de que discordam. */
    private void consenso(JSONObject e, boolean cartas) {
        if (e.optInt("assentos") != 4) return;
        if (!e.optBoolean("parceiroConectado", true)) {
            aviso("Parceiro fora da rede", "Enquanto ele não volta, este celular decide pela dupla.", R.color.texto_suave);
            return;
        }
        if (e.optBoolean("discordam")) {
            aviso("Vocês discordam", "Cada um marcou uma coisa. Conversem e marquem a mesma.", R.color.laranja);
        } else if (e.has("votoParceiro")) {
            String p;
            if (cartas) {
                Baralho.Carta c = carta(e.optString("votoParceiro"));
                p = c == null ? "?" : c.filosofo;
            } else {
                p = String.valueOf((char) ('A' + e.optInt("votoParceiro")));
            }
            TextView t = Ui.texto(this, 14, R.color.azul);
            t.setText("O parceiro marcou: " + p);
            t.setPadding(0, 0, 0, Ui.dp(this, 8));
            corpo.addView(t);
        }
    }

    private void mesa(JSONObject e) {
        JSONArray mesa = e.optJSONArray("mesa"), vant = e.optJSONArray("vantagem");
        for (int d = 0; d < 2; d++) {
            TextView n = nomeDupla(e, d, 14);
            n.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 2));
            corpo.addView(n);
            Baralho.Carta c = carta(mesa.optString(d));
            if (c != null) corpo.addView(CartaView.criar(this, c, false, false));
        }
        for (int d = 0; d < 2; d++) {
            if (!vant.optBoolean(d)) continue;
            Baralho.Carta c = carta(mesa.optString(d)), o = carta(mesa.optString(1 - d));
            if (c == null || o == null) continue;
            aviso("Vantagem de " + nome(e, d), c.filosofo + " acerta um ponto fraco de " + o.filosofo + ": +"
                    + Duelo.PONTOS_VANTAGEM + " ponto, se a dupla acertar.", R.color.laranja);
        }
    }

    private void argumento(JSONObject e) {
        cabecalho(e);
        int d = e.optInt("dupla");
        if (e.has("mesa")) mesa(e);
        if (e.optBoolean("confirmada")) {
            aviso("Argumento enviado", e.optBoolean("outraConfirmada") ? "Calculando…"
                    : "Esperando " + nome(e, 1 - d) + " argumentar.", cor(d));
            return;
        }
        JSONObject p = e.optJSONObject("pergunta");
        TextView q = nomeDupla(e, d, 20);
        q.setPadding(0, Ui.dp(this, 10), 0, 0);
        corpo.addView(q);
        TextView tipo = Ui.texto(this, 13, R.color.texto_suave);
        tipo.setText(e.optBoolean("falacias") ? "Desmascarem o truque de " + nome(e, 1 - d)
                : p.optBoolean("objecao") ? "Objeção" : "Defesa da tese");
        tipo.setPadding(0, 0, 0, Ui.dp(this, 8));
        corpo.addView(tipo);
        consenso(e, false);
        LinearLayout c = Ui.cartao(this, R.color.cartao, R.color.borda, 0);
        TextView en = Ui.texto(this, 18, R.color.texto);
        en.setText(Ui.marcacao(p.optString("enunciado")));
        c.addView(en);
        corpo.addView(c);
        int voto = e.has("meuVoto") ? e.optInt("meuVoto") : -1;
        if (alternativaMarcada < 0) alternativaMarcada = voto;
        JSONArray alts = p.optJSONArray("alternativas");
        for (int i = 0; i < alts.length(); i++) {
            int k = i;
            boolean sel = i == alternativaMarcada;
            LinearLayout a = Ui.cartao(this, sel ? R.color.selecionada_fundo : R.color.cartao,
                    sel ? R.color.laranja : R.color.borda, sel ? 2 : 1);
            TextView t = Ui.texto(this, 16, R.color.texto);
            t.setText(Ui.marcacao("**" + (char) ('A' + i) + ".** " + alts.optString(i)));
            a.addView(t);
            a.setOnClickListener(v -> {
                alternativaMarcada = k;
                desenhar(estado);
            });
            corpo.addView(a);
        }
        Button b = botao(voto >= 0 && voto == alternativaMarcada ? "Esperando o parceiro…" : "Confirmar o argumento",
                true, v -> {
                    if (alternativaMarcada >= 0) enviar(Rede.msg("resp", "alt", alternativaMarcada));
                });
        b.setAlpha(alternativaMarcada < 0 ? 0.5f : 1f);
    }

    private void resultado(JSONObject e) {
        cabecalho(e);
        JSONObject r = e.optJSONObject("resultado");
        int venc = r.optInt("vencedor");
        JSONArray pts = r.optJSONArray("pontos"), mesa = e.optJSONArray("mesa");
        LinearLayout pl = new LinearLayout(this);
        for (int d = 0; d < 2; d++) {
            LinearLayout c = Ui.cartao(this, R.color.cartao, venc == d ? cor(d) : R.color.borda, venc == d ? 2 : 0);
            c.setGravity(Gravity.CENTER_HORIZONTAL);
            c.addView(nomeDupla(e, d, 15));
            Baralho.Carta carta = carta(mesa.optString(d));
            TextView f = Ui.texto(this, 13, R.color.texto_suave);
            f.setText(carta == null ? "" : carta.filosofo);
            c.addView(f);
            c.addView(Ui.titulo(this, 30, String.valueOf(pts.optInt(d))));
            c.addView(Ui.rotulo(this, "pontos", R.color.texto_suave));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
            if (d == 0) lp.rightMargin = Ui.dp(this, 10);
            pl.addView(c, lp);
        }
        corpo.addView(pl);
        if (venc >= 0) {
            TextView v = Ui.titulo(this, 22, nome(e, venc) + " venceu a rodada");
            v.setTextColor(getColor(cor(venc)));
            v.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 8));
            corpo.addView(v);
        } else {
            aviso("Empate · síntese", r.optString("sintese"), R.color.azul);
        }
        int minha = e.optInt("dupla");
        JSONArray ps = r.optJSONArray("perguntas");
        for (int k = 0; k < 2; k++) {
            int d = k == 0 ? minha : 1 - minha;
            JSONObject p = ps.optJSONObject(d);
            boolean certo = p.optInt("resposta") == p.optInt("certa");
            LinearLayout c = Ui.cartao(this, certo ? R.color.certa_fundo : R.color.errada_fundo,
                    certo ? R.color.certa_borda : R.color.errada_borda, 1);
            c.addView(Ui.rotulo(this, (d == minha ? "O argumento de vocês" : "O argumento de " + nome(e, d))
                    + (certo ? " · certeiro" : " · não se sustentou"), certo ? R.color.certa_borda : R.color.errada_borda));
            JSONArray alts = p.optJSONArray("alternativas");
            TextView certa = Ui.titulo(this, 15, (char) ('A' + p.optInt("certa")) + ". " + alts.optString(p.optInt("certa")));
            certa.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 4));
            c.addView(certa);
            TextView ex = Ui.texto(this, 14, R.color.texto);
            ex.setText(p.optString("explicacao"));
            c.addView(ex);
            corpo.addView(c);
        }
        if (e.optBoolean("pronto")) {
            JSONArray esp = e.optJSONArray("esperando");
            StringBuilder s = new StringBuilder();
            for (int i = 0; i < esp.length(); i++) {
                if (s.length() > 0) s.append(", ");
                s.append(quem(e, esp.optInt(i)));
            }
            TextView w = Ui.texto(this, 15, R.color.texto_suave);
            w.setText("Esperando: " + s);
            corpo.addView(w);
        } else {
            boolean ultima = e.optInt("rodada") + 1 >= e.optInt("rodadas");
            botao(ultima ? "Ver o resultado do duelo" : "Continuar", true, v -> enviar(Rede.msg("pronto")));
        }
    }

    private void fim(JSONObject e) {
        int v = e.optInt("vencedor", -1);
        corpo.addView(Ui.rotulo(this, "Fim do duelo", R.color.texto_suave));
        if (!contado) {
            contado = true;
            DueloActivity.contarDuelo(this, nivel);
        }
        TextView t = v >= 0 ? nomeDupla(e, v, 28)
                : Ui.titulo(this, 28, e.optBoolean("falacias") ? "Empate no labirinto" : "Empate na ágora");
        if (v >= 0) t.setText(nome(e, v) + " venceu o duelo!");
        t.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 12));
        corpo.addView(t);
        JSONArray vit = e.optJSONArray("vitorias"), pts = e.optJSONArray("pontosTotais");
        LinearLayout c = Ui.cartao(this, R.color.cartao, R.color.borda, 0);
        for (int d = 0; d < 2; d++) {
            TextView n = nomeDupla(e, d, 17);
            n.setText(nome(e, d) + ": " + vit.optInt(d) + (vit.optInt(d) == 1 ? " rodada" : " rodadas") + " · "
                    + pts.optInt(d) + " pontos");
            n.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 4));
            c.addView(n);
        }
        corpo.addView(c);
        TextView m = Ui.texto(this, 15, R.color.texto_suave);
        m.setText(e.optBoolean("falacias")
                ? (v >= 0 ? "Venceu quem desmascarou mais truques." : "Nenhuma dupla caiu mais que a outra nos truques.")
                : v >= 0 ? "Venceu quem argumentou melhor, não o filósofo mais forte."
                : "Nenhuma tese derrotou a outra. Na filosofia, um bom debate termina com uma pergunta melhor.");
        corpo.addView(m);
        botao("Voltar ao início", true, x -> finish());
    }

    private Button botao(String texto, boolean principal, View.OnClickListener acao) {
        Button b = Ui.botao(this, texto, principal);
        b.setOnClickListener(acao);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        if (botoes.getChildCount() > 0) lp.topMargin = Ui.dp(this, 10);
        botoes.addView(b, lp);
        return b;
    }
}
