package com.alexandre.filosofos;

import android.app.Activity;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Uma sessão numa trilha: pergunta → confirmação → acerto ou missão → … → mapa de acertos e erros. */
public class JogoActivity extends Activity {

    public static final String EXTRA_TRILHA = "trilha";

    private enum Tela { PERGUNTA, CERTA, MISSAO, ERRADA, MAPA }

    private Dados dados;
    private Dupla dupla;
    private Sessao sessao;
    private Config.Trilha trilha;

    private Tela tela = Tela.PERGUNTA;
    private int escolha = -1;
    private int ultimaResposta = -1;
    private int ganhos;
    private String novaPatente;
    /** insígnia da patente nova, ou Insignia.CORUJA se a dupla acabou de ficar Mestre em todas */
    private int novaInsignia = -1;
    private boolean resultadoEnviado;

    private TextView cabecalho, placar;
    private LinearLayout progresso, corpo, botoes;
    private ScrollView rolagem;

    @Override
    protected void onCreate(Bundle salvo) {
        super.onCreate(salvo);
        dados = new Dados(this);
        dados.carregar();
        trilha = dados.config.trilha(getIntent().getStringExtra(EXTRA_TRILHA));
        dupla = dados.dupla();
        if (trilha == null || dupla.numero == 0) {
            finish();
            return;
        }
        sessao = new Sessao(dados.config, dupla, trilha.nome, dados.banco, new Random());
        if (sessao.rodadas.isEmpty()) {
            finish();
            return;
        }
        montarTela();
        mostrar();
    }

    private void montarTela() {
        int m = Ui.dp(this, 16);
        LinearLayout raiz = new LinearLayout(this);
        raiz.setOrientation(LinearLayout.VERTICAL);
        Ui.respeitarBarras(raiz);

        LinearLayout topo = new LinearLayout(this);
        topo.setOrientation(LinearLayout.VERTICAL);
        topo.setPadding(m, Ui.dp(this, 12), m, 0);
        cabecalho = Ui.texto(this, 14, R.color.texto_suave);
        placar = Ui.texto(this, 14, R.color.laranja);
        placar.setTypeface(Typeface.DEFAULT_BOLD);
        topo.addView(Ui.linha(this, cabecalho, placar));
        progresso = new LinearLayout(this);
        topo.addView(progresso, new LinearLayout.LayoutParams(-1, -2));
        raiz.addView(topo);

        rolagem = new ScrollView(this);
        corpo = new LinearLayout(this);
        corpo.setOrientation(LinearLayout.VERTICAL);
        corpo.setPadding(m, m, m, m);
        rolagem.addView(corpo);
        raiz.addView(rolagem, new LinearLayout.LayoutParams(-1, 0, 1));

        botoes = new LinearLayout(this);
        botoes.setPadding(m, Ui.dp(this, 8), m, m);
        botoes.setBaselineAligned(false);
        raiz.addView(botoes);
        setContentView(raiz);
    }

    // ---------------------------------------------------------------- telas

    private void mostrar() {
        corpo.removeAllViews();
        botoes.removeAllViews();
        botoes.setOrientation(tela == Tela.MAPA ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        progresso.removeAllViews();
        placar.setText(dupla.pontos(trilha.nome) + " pts");
        if (tela == Tela.MAPA) {
            cabecalho.setText(trilha.nome + " · fim da sessão");
            progresso.addView(Ui.barra(this, 1, R.color.azul));
            mapa();
        } else {
            cabecalho.setText(trilha.nome + " · Rodada " + (sessao.atual + 1) + " de " + sessao.rodadas.size());
            progresso.addView(Ui.barra(this, (sessao.atual + (tela == Tela.PERGUNTA ? 0 : 1))
                    / (float) sessao.rodadas.size(), R.color.azul));
            if (tela == Tela.PERGUNTA) pergunta();
            else veredito();
        }
        rolagem.post(() -> rolagem.scrollTo(0, 0));
    }

    private void pergunta() {
        Questao q = sessao.questao();
        LinearLayout c = Ui.cartao(this, R.color.cartao, R.color.borda, 0);
        c.addView(Ui.rotulo(this, "Questão original · nível " + q.nivel + (sessao.repetida(q) ? " · repetida" : ""),
                R.color.laranja));
        TextView autoria = Ui.texto(this, 13, R.color.texto_suave);
        autoria.setText(q.conceito + (q.autor.isEmpty() ? "" : " · por " + q.autor));
        autoria.setPadding(0, Ui.dp(this, 2), 0, Ui.dp(this, 10));
        c.addView(autoria);
        TextView enun = Ui.texto(this, 18, R.color.texto);
        enun.setText(Ui.marcacao(q.enunciado));
        c.addView(enun);
        corpo.addView(c);

        for (int i = 0; i < q.alternativas.size(); i++) corpo.addView(alternativa(q, i));

        TextView dica = Ui.texto(this, 14, R.color.texto_suave);
        dica.setGravity(Gravity.CENTER);
        dica.setPadding(0, Ui.dp(this, 6), 0, 0);
        dica.setText(sessao.naNovaTentativa()
                ? "Nova tentativa: vale " + sessao.valorNovaTentativa(q) + " pontos. Discutam antes de confirmar."
                : sessao.repetida(q)
                ? "Questão repetida: vale " + sessao.valor(q) + " pontos. Discutam antes de confirmar."
                : "Discutam com a dupla antes de confirmar");
        corpo.addView(dica);

        Button confirmar = Ui.botao(this, "Confirmar resposta", true);
        confirmar.setAlpha(escolha >= 0 ? 1f : 0.5f);
        confirmar.setOnClickListener(v -> confirmar());
        botoes.addView(confirmar, new LinearLayout.LayoutParams(-1, -2));
    }

    private View alternativa(Questao q, int i) {
        boolean descartada = sessao.descartadas.contains(i);
        boolean marcada = escolha == i;
        LinearLayout l = Ui.cartao(this, marcada ? R.color.selecionada_fundo : R.color.cartao,
                marcada ? R.color.selecionada_borda : R.color.borda, marcada ? 2 : 1);
        TextView t = Ui.texto(this, 16, R.color.texto);
        t.setText(Ui.marcacao("**" + Questao.letra(i) + ".** " + q.alternativas.get(i)));
        if (descartada) {
            t.setPaintFlags(t.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            l.setAlpha(0.45f);
        } else {
            l.setOnClickListener(v -> {
                escolha = i;
                mostrar();
            });
        }
        l.addView(t);
        return l;
    }

    private void confirmar() {
        if (escolha < 0) {
            android.widget.Toast.makeText(this, "Escolham uma alternativa.", android.widget.Toast.LENGTH_SHORT).show();
            return;
        }
        Questao q = sessao.questao();
        Config.Patente antes = dados.config.patente(dupla.pontos(trilha.nome));
        boolean corujaAntes = Insignia.coruja(dados.config, dupla);
        int pontosAntes = sessao.pontos;
        ultimaResposta = escolha;
        Sessao.Resultado r = sessao.responder(escolha);
        ganhos = sessao.pontos - pontosAntes;
        escolha = -1;
        dados.salvar(dupla);
        Config.Patente depois = dados.config.patente(dupla.pontos(trilha.nome));
        novaPatente = depois != null && depois != antes ? depois.nome + " em " + trilha.nome : null;
        novaInsignia = novaPatente == null ? -1
                : !corujaAntes && Insignia.coruja(dados.config, dupla) ? Insignia.CORUJA
                : Insignia.daPatente(dados.config, depois);
        switch (r) {
            case CERTA:
            case CERTA_NA_NOVA:
                tela = Tela.CERTA;
                break;
            case MISSAO:
                tela = Tela.MISSAO;
                break;
            default:
                tela = Tela.ERRADA;
        }
        if (q.alternativas.size() - sessao.descartadas.size() <= 1 && tela == Tela.MISSAO) {
            // só sobrou uma alternativa: não há o que tentar de novo
            tela = Tela.ERRADA;
        }
        mostrar();
    }

    private void veredito() {
        Questao q = sessao.questao();
        String letra = Questao.letra(ultimaResposta);
        if (tela == Tela.CERTA) {
            LinearLayout c = Ui.cartao(this, R.color.certa_fundo, R.color.certa_borda, 2);
            c.addView(Ui.rotulo(this, "Resposta " + letra + " · correta", R.color.certa_borda));
            c.addView(tituloCartao(ganhos < sessao.valor(q) ? "Missão cumprida!" : "Mandaram bem!"));
            paragrafo(c, q.comentario(q.correta));
            TextView pts = Ui.texto(this, 15, R.color.laranja);
            pts.setTypeface(Typeface.DEFAULT_BOLD);
            pts.setText("+" + ganhos + " pontos");
            pts.setPadding(0, Ui.dp(this, 8), 0, 0);
            c.addView(pts);
            corpo.addView(c);
            patente();
            gabaritoComentado(q);
            botaoSeguir();
        } else if (tela == Tela.MISSAO) {
            LinearLayout c = Ui.cartao(this, R.color.cartao, R.color.laranja, 2);
            c.addView(Ui.rotulo(this, "Resposta " + letra + " · ainda não", R.color.laranja));
            c.addView(tituloCartao("O erro virou uma missão"));
            paragrafo(c, q.comentario(ultimaResposta));
            corpo.addView(c);

            if (!q.pista.isEmpty()) {
                LinearLayout p = Ui.cartao(this, R.color.cartao, R.color.borda, 0);
                p.addView(Ui.rotulo(this, "Pista", R.color.azul));
                paragrafo(p, q.pista);
                corpo.addView(p);
            }
            LinearLayout m = Ui.cartao(this, R.color.cartao, R.color.borda, 0);
            m.addView(Ui.rotulo(this, "Missão de retorno", R.color.laranja));
            paragrafo(m, q.missao.isEmpty() ? "Releiam o enunciado e descartem a alternativa que escolheram. "
                    + "O que o conceito de " + q.conceito + " diz sobre isso?" : q.missao);
            TextView vale = Ui.texto(this, 13, R.color.texto_suave);
            vale.setText("Nova tentativa vale " + dados.config.novaTentativa + "% dos pontos");
            vale.setPadding(0, Ui.dp(this, 8), 0, 0);
            m.addView(vale);
            corpo.addView(m);

            Button conceito = Ui.botao(this, "Ver o conceito", false);
            Button tentar = Ui.botao(this, "Tentar de novo", true);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
            lp.rightMargin = Ui.dp(this, 10);
            botoes.addView(conceito, lp);
            botoes.addView(tentar, new LinearLayout.LayoutParams(0, -2, 1));
            conceito.setOnClickListener(v -> verConceito(q));
            tentar.setOnClickListener(v -> {
                tela = Tela.PERGUNTA;
                mostrar();
            });
        } else {
            LinearLayout c = Ui.cartao(this, R.color.errada_fundo, R.color.errada_borda, 2);
            c.addView(Ui.rotulo(this, ultimaResposta >= 0 ? "Resposta " + letra + " · não foi desta vez"
                    : "Resposta revelada", R.color.laranja));
            c.addView(tituloCartao("A resposta é a " + Questao.letra(q.correta)));
            paragrafo(c, "**" + q.alternativas.get(q.correta) + "**");
            paragrafo(c, q.comentario(q.correta));
            corpo.addView(c);
            gabaritoComentado(q);
            botaoSeguir();
        }
    }

    private void verConceito(Questao q) {
        Config.Conceito c = trilha.conceito(q.conceito);
        String desc = c == null || c.descricao.isEmpty()
                ? "Este conceito ainda não tem descrição na planilha." : c.descricao;
        Ui.dialogo(this)
                .setTitle(q.conceito.isEmpty() ? trilha.nome : q.conceito)
                .setMessage(Ui.marcacao(desc))
                .setPositiveButton("Tentar de novo", (d, w) -> {
                    tela = Tela.PERGUNTA;
                    mostrar();
                })
                .setNeutralButton("Mostrar a resposta", (d, w) -> {
                    ultimaResposta = -1;
                    tela = Tela.ERRADA;
                    mostrar();
                })
                .show();
    }

    /** Todas as alternativas com o comentário dos autores: o "gabarito comentado". */
    private void gabaritoComentado(Questao q) {
        boolean tem = false;
        for (String s : q.comentarios) tem |= !s.isEmpty();
        if (!tem) return;
        LinearLayout c = Ui.cartao(this, R.color.cartao, R.color.borda, 0);
        c.addView(Ui.rotulo(this, "Gabarito comentado", R.color.azul));
        for (int i = 0; i < q.alternativas.size(); i++) {
            String com = q.comentario(i);
            paragrafo(c, "**" + Questao.letra(i) + (i == q.correta ? " ✔" : "") + ".** " + q.alternativas.get(i)
                    + (com.isEmpty() ? "" : "\n*" + com.replace("*", "") + "*"));
        }
        corpo.addView(c);
    }

    private void patente() {
        if (novaPatente == null) return;
        boolean coruja = novaInsignia == Insignia.CORUJA;
        LinearLayout c = Ui.cartao(this, R.color.cartao_claro, R.color.laranja, coruja ? 2 : 1);
        c.setOrientation(LinearLayout.HORIZONTAL);
        View ins = Insignia.criar(this, novaInsignia, coruja ? 84 : 64, true);
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) ins.getLayoutParams();
        lp.rightMargin = Ui.dp(this, 14);
        lp.gravity = android.view.Gravity.CENTER_VERTICAL;
        c.addView(ins);
        LinearLayout textos = new LinearLayout(this);
        textos.setOrientation(LinearLayout.VERTICAL);
        if (coruja) {
            textos.addView(Ui.rotulo(this, "Insígnia máxima", R.color.laranja));
            textos.addView(tituloCartao("Coruja de Minerva"));
            paragrafo(textos, "Mestres em todas as trilhas! " + Insignia.SENTIDOS[Insignia.CORUJA]
                    + " E a Ágora está liberada: o nível 2 do jogo, na tela inicial.");
        } else {
            textos.addView(Ui.rotulo(this, "Nova patente", R.color.laranja));
            textos.addView(tituloCartao(novaPatente));
            paragrafo(textos, "Insígnia: " + Insignia.NOMES[novaInsignia] + ".");
        }
        c.addView(textos, new LinearLayout.LayoutParams(0, -2, 1));
        corpo.addView(c);
    }

    private void botaoSeguir() {
        boolean ultima = sessao.atual + 1 >= sessao.rodadas.size();
        Button b = Ui.botao(this, ultima ? "Ver o mapa da sessão" : "Próxima rodada", true);
        b.setOnClickListener(v -> {
            if (sessao.proxima()) {
                tela = Tela.PERGUNTA;
            } else {
                tela = Tela.MAPA;
                enviarResultado();
            }
            mostrar();
        });
        botoes.addView(b, new LinearLayout.LayoutParams(-1, -2));
    }

    private void mapa() {
        TextView r = Ui.rotulo(this, trilha.nome + " · sessão da " + dupla.nome(), R.color.texto_suave);
        corpo.addView(r);
        TextView t = Ui.titulo(this, 26, "Mapa de acertos e erros");
        t.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 12));
        corpo.addView(t);

        LinearLayout numeros = new LinearLayout(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
        lp.rightMargin = Ui.dp(this, 8);
        numeros.addView(numero(sessao.acertosDePrimeira + sessao.acertosNaNova, "acertos", R.color.azul), lp);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, -2, 1);
        lp2.rightMargin = Ui.dp(this, 8);
        numeros.addView(numero(sessao.erros, "erros", R.color.laranja), lp2);
        numeros.addView(numero(sessao.pontos, "pontos", R.color.texto), new LinearLayout.LayoutParams(0, -2, 1));
        corpo.addView(numeros);

        List<String> ordem = new ArrayList<>();
        for (Config.Conceito c : trilha.conceitos) ordem.add(c.nome);
        Map<String, int[]> dom = dupla.dominio(trilha.nome, ordem);
        if (!dom.isEmpty()) {
            LinearLayout c = Ui.cartao(this, R.color.cartao, R.color.borda, 0);
            c.addView(Ui.rotulo(this, "Domínio por conceito", R.color.azul));
            for (Map.Entry<String, int[]> e : dom.entrySet()) {
                int pct = Math.round(100f * e.getValue()[0] / e.getValue()[1]);
                TextView nome = Ui.texto(this, 15, R.color.texto);
                nome.setText(e.getKey());
                TextView v = Ui.texto(this, 15, R.color.texto);
                v.setTypeface(Typeface.DEFAULT_BOLD);
                v.setText(pct + "%");
                LinearLayout linha = Ui.linha(this, nome, v);
                linha.setPadding(0, Ui.dp(this, 12), 0, 0);
                c.addView(linha);
                c.addView(Ui.barra(this, pct / 100f, pct < 50 ? R.color.laranja : R.color.azul));
            }
            TextView obs = Ui.texto(this, 12, R.color.texto_suave);
            obs.setText("Acertos de primeira em todas as sessões desta dupla.");
            obs.setPadding(0, Ui.dp(this, 10), 0, 0);
            c.addView(obs);
            corpo.addView(c);
        }

        String rever = sessao.conceitoParaRevisar();
        LinearLayout c = Ui.cartao(this, R.color.cartao, R.color.borda, 0);
        c.addView(Ui.rotulo(this, rever != null ? "Para revisar" : "Para a turma", R.color.laranja));
        int n = rever == null ? 0 : sessao.errosNoConceito(rever);
        paragrafo(c, rever != null
                ? rever + ": " + n + (n == 1 ? " erro" : " erros") + ". Que tal criar uma questão sobre esse conceito?"
                : "Nenhum erro de primeira nesta sessão! Que tal criar uma questão nova para a turma?");
        corpo.addView(c);

        TextView envio = Ui.texto(this, 13, R.color.texto_suave);
        envio.setText(dados.exemplo() ? "Modo exemplo: o resultado não vai para nenhuma planilha."
                : dados.pendentes() > 0 ? "Resultado guardado: vai para o professor quando houver internet."
                : "Resultado enviado ao professor.");
        corpo.addView(envio);

        Button criar = Ui.botao(this, rever != null ? "Criar questão sobre este conceito" : "Criar questão", true);
        criar.setOnClickListener(v -> {
            if (!dados.config.temFormQuestoes()) {
                Ui.dialogo(this).setMessage("No modo exemplo não há formulário. Configure a planilha da turma "
                        + "no menu ⋮ da tela inicial.").setPositiveButton("OK", null).show();
                return;
            }
            MainActivity.abrirLink(this, dados.config.linkCriarQuestao(dupla.turma, dupla.numero, trilha.nome, rever));
        });
        Button voltar = Ui.botao(this, "Voltar ao início", false);
        voltar.setOnClickListener(v -> finish());
        LinearLayout.LayoutParams lb = new LinearLayout.LayoutParams(-1, -2);
        lb.bottomMargin = Ui.dp(this, 10);
        botoes.addView(criar, lb);
        botoes.addView(voltar, new LinearLayout.LayoutParams(-1, -2));
    }

    private View numero(int valor, String legenda, int cor) {
        LinearLayout c = Ui.cartao(this, R.color.cartao, R.color.borda, 0);
        c.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView v = Ui.titulo(this, 30, String.valueOf(valor));
        v.setTextColor(getColor(cor));
        v.setGravity(Gravity.CENTER);
        c.addView(v);
        TextView l = Ui.texto(this, 13, R.color.texto_suave);
        l.setText(legenda);
        l.setGravity(Gravity.CENTER);
        c.addView(l);
        return c;
    }

    private TextView tituloCartao(String s) {
        TextView t = Ui.titulo(this, 20, s);
        t.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 4));
        return t;
    }

    private void paragrafo(LinearLayout c, String s) {
        if (s == null || s.isEmpty()) return;
        TextView t = Ui.texto(this, 16, R.color.texto);
        t.setText(Ui.marcacao(s));
        t.setPadding(0, Ui.dp(this, 6), 0, 0);
        c.addView(t);
    }

    // ---------------------------------------------------------------- resultado

    private void enviarResultado() {
        if (resultadoEnviado || sessao.respondidas.isEmpty()) return;
        resultadoEnviado = true;
        String versao;
        try {
            versao = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception e) {
            versao = "";
        }
        dados.enfileirar(sessao.camposResultados(versao));
        new Thread(() -> {
            if (dados.enviarPendentes() > 0) runOnUiThread(() -> {
                if (tela == Tela.MAPA && !isFinishing()) mostrar();
            });
        }).start();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (tela == Tela.MAPA || sessao == null || sessao.respondidas.isEmpty()) {
            super.onBackPressed();
            return;
        }
        Ui.dialogo(this)
                .setMessage("Encerrar a sessão agora? Os pontos já ganhos ficam com a dupla.")
                .setPositiveButton("Encerrar", (d, w) -> {
                    enviarResultado();
                    finish();
                })
                .setNegativeButton("Continuar jogando", null)
                .show();
    }
}
