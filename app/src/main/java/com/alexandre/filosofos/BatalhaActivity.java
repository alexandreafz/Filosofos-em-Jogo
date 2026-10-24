package com.alexandre.filosofos;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Random;

/**
 * Uma batalha da Escola de Atenas (nível 4) num celular só: a dupla contra o computador (campanha) ou
 * duas duplas, uma de cada vez. O motor é {@link Batalha}; aqui ficam só as telas.
 */
public class BatalhaActivity extends Activity {

    public static final String EXTRA_CAMPANHA = "campanha", EXTRA_P1 = "p1", EXTRA_P2 = "p2",
            EXTRA_NOME1 = "nome1", EXTRA_NOME2 = "nome2", EXTRA_ADVERSARIO = "adversario";

    private enum Tela { ACAO, PERGUNTA, RESPOSTA, RESULTADO, FIM }

    private List<Personagem> todos;
    private Batalha b;
    private boolean campanha;
    /** campanha: posição deste adversário na ordem (0 = primeiro) */
    private int adversario;
    private Tela tela = Tela.ACAO;
    private Baralho.Pergunta pergunta;
    private int alternativa = -1;
    private boolean contado;
    /** onde começam, no registro, as linhas da última jogada (mostradas no cartão de resultado) */
    private int inicioJogada;
    private final Handler espera = new Handler(Looper.getMainLooper());

    private LinearLayout corpo, botoes;
    private ScrollView rolagem;

    static List<Personagem> personagens(Context c) {
        try (InputStream in = c.getAssets().open("rpg/personagens.csv")) {
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) > 0) o.write(buf, 0, n);
            return Personagem.ler(o.toString("UTF-8"));
        } catch (IOException e) {
            return Personagem.ler("");
        }
    }

    @Override
    protected void onCreate(Bundle salvo) {
        super.onCreate(salvo);
        todos = personagens(this);
        campanha = getIntent().getBooleanExtra(EXTRA_CAMPANHA, false);
        adversario = getIntent().getIntExtra(EXTRA_ADVERSARIO, 0);
        Personagem p1 = Personagem.achar(todos, getIntent().getStringExtra(EXTRA_P1));
        Personagem p2 = Personagem.achar(todos, getIntent().getStringExtra(EXTRA_P2));
        if (p1 == null || p2 == null) {
            finish();
            return;
        }
        String n1 = getIntent().getStringExtra(EXTRA_NOME1), n2 = getIntent().getStringExtra(EXTRA_NOME2);
        b = new Batalha(p1, n1 == null ? "Dupla 1" : n1, false, p2, campanha ? "Computador" : n2 == null ? "Dupla 2" : n2,
                campanha, new Random());
        Dados dados = new Dados(this);
        dados.carregar();
        b.esperaGolpe = dados.config.esperaGolpe;
        b.banco = dados.banco;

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
        mostrar();
    }

    @Override
    protected void onDestroy() {
        espera.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (tela == Tela.FIM) {
            super.onBackPressed();
            return;
        }
        Ui.dialogo(this).setMessage("Abandonar a batalha?")
                .setPositiveButton("Abandonar", (d, w) -> finish())
                .setNegativeButton("Continuar", null).show();
    }

    // ---------------------------------------------------------------- telas

    private void mostrar() {
        corpo.removeAllViews();
        botoes.removeAllViews();
        if (b.acabou() && tela != Tela.RESULTADO) tela = Tela.FIM;
        TextView rot = Ui.rotulo(this, "Escola de Atenas · " + (campanha ? "campanha, adversário "
                + (adversario + 1) : "duelo entre duplas"), R.color.texto_suave);
        rot.setPadding(0, 0, 0, Ui.dp(this, 8));
        corpo.addView(rot);
        corpo.addView(painel(1));
        TextView x = Ui.titulo(this, 18, "×");
        x.setGravity(Gravity.CENTER);
        x.setTextColor(getColor(R.color.laranja));
        corpo.addView(x);
        corpo.addView(painel(0));
        switch (tela) {
            case PERGUNTA: perguntaTela(); break;
            case RESPOSTA: respostaTela(); break;
            case RESULTADO: resultado(); break;
            case FIM: fim(); break;
            default: acao();
        }
        registro();
    }

    /** Um lado: filósofo, quem joga com ele, vida e efeitos. */
    private View painel(int lado) {
        Batalha.Lutador l = b.lados[lado];
        boolean vez = !b.acabou() && b.vez == lado;
        LinearLayout c = Ui.cartao(this, R.color.cartao, vez ? R.color.laranja : R.color.borda, vez ? 2 : 0);
        LinearLayout topo = new LinearLayout(this);
        topo.setGravity(Gravity.CENTER_VERTICAL);
        topo.addView(PersonagemView.disco(this, l.p, 40));
        LinearLayout nomes = new LinearLayout(this);
        nomes.setOrientation(LinearLayout.VERTICAL);
        nomes.addView(Ui.titulo(this, 17, l.p.nome));
        TextView quem = Ui.texto(this, 13, lado == 0 ? R.color.dupla1 : R.color.dupla2);
        quem.setText(l.nome + " · " + l.p.escola);
        nomes.addView(quem);
        topo.addView(nomes, new LinearLayout.LayoutParams(0, -2, 1));
        TextView vida = Ui.titulo(this, 20, String.valueOf(l.vida));
        vida.setTextColor(getColor(l.vida > 50 ? R.color.certa_borda : l.vida > 25 ? R.color.laranja : R.color.errada_borda));
        topo.addView(vida);
        c.addView(topo);
        c.addView(Ui.barra(this, l.vida / (float) Batalha.VIDA,
                l.vida > 50 ? R.color.certa_borda : l.vida > 25 ? R.color.laranja : R.color.errada_borda));
        List<String> ef = l.efeitos();
        if (!ef.isEmpty()) {
            TextView e = Ui.texto(this, 12, R.color.azul);
            e.setText(String.join(" · ", ef));
            e.setPadding(0, Ui.dp(this, 6), 0, 0);
            c.addView(e);
        }
        return c;
    }

    /** As últimas jogadas. */
    private void registro() {
        if (b.registro.isEmpty() || tela == Tela.RESULTADO) return;
        LinearLayout c = Ui.cartao(this, R.color.cartao_claro, R.color.borda, 0);
        c.addView(Ui.rotulo(this, "O que aconteceu", R.color.texto_suave));
        int de = Math.max(0, b.registro.size() - 5);
        for (int i = b.registro.size() - 1; i >= de; i--) {
            TextView t = Ui.texto(this, 14, i == b.registro.size() - 1 ? R.color.texto : R.color.texto_suave);
            t.setText(b.registro.get(i));
            t.setPadding(0, Ui.dp(this, 3), 0, 0);
            c.addView(t);
        }
        corpo.addView(c);
    }

    private void acao() {
        Batalha.Lutador eu = b.atual();
        if (eu.computador) {
            TextView t = Ui.texto(this, 15, R.color.texto_suave);
            t.setText(eu.p.nome + " está pensando…");
            t.setGravity(Gravity.CENTER);
            corpo.addView(t);
            espera.post(() -> jogada(b::jogarComputador));   // normalmente o Continuar já fez isso
            return;
        }
        TextView vez = Ui.titulo(this, 17, "Vez de " + eu.nome + " (" + eu.p.nome + ")");
        vez.setTextColor(getColor(b.vez == 0 ? R.color.dupla1 : R.color.dupla2));
        vez.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 6));
        corpo.addView(vez);
        Button g = botao("Golpe simples" + (b.golpePronto() ? "" : " (espera " + eu.esperaGolpe + ")"), false, v -> {
            if (b.golpePronto()) jogada(b::golpe);
        });
        g.setAlpha(b.golpePronto() ? 1f : 0.45f);
        botao(eu.p.especial + " (responder pergunta)", true, v -> {
            pergunta = b.pergunta(b.vez, todos);
            alternativa = -1;
            tela = Tela.PERGUNTA;
            mostrar();
        });
        Button h = botao(eu.p.habilidade + (b.habilidadePronta() ? "" : " (espera " + eu.espera + ")"), false, v -> {
            if (!b.habilidadePronta()) return;
            jogada(b::habilidade);
        });
        h.setAlpha(b.habilidadePronta() ? 1f : 0.45f);
    }

    private void perguntaTela() {
        LinearLayout c = Ui.cartao(this, R.color.cartao, R.color.laranja, 1);
        TextView e = Ui.texto(this, 17, R.color.texto);
        e.setText(pergunta.enunciado);
        c.addView(e);
        corpo.addView(c);
        for (int i = 0; i < pergunta.alternativas.size(); i++) {
            int k = i;
            boolean sel = i == alternativa;
            LinearLayout a = Ui.cartao(this, sel ? R.color.selecionada_fundo : R.color.cartao,
                    sel ? R.color.laranja : R.color.borda, sel ? 2 : 1);
            TextView t = Ui.texto(this, 15, R.color.texto);
            t.setText(Ui.marcacao("**" + (char) ('A' + i) + ".** " + pergunta.alternativas.get(i)));
            a.addView(t);
            a.setOnClickListener(v -> {
                alternativa = k;
                mostrar();
            });
            corpo.addView(a);
        }
        Button ok = botao("Confirmar", true, v -> {
            if (alternativa < 0) return;
            tela = Tela.RESPOSTA;
            mostrar();
        });
        ok.setAlpha(alternativa < 0 ? 0.5f : 1f);
    }

    private void respostaTela() {
        boolean certo = alternativa == pergunta.certa;
        LinearLayout c = Ui.cartao(this, certo ? R.color.certa_fundo : R.color.errada_fundo,
                certo ? R.color.certa_borda : R.color.errada_borda, 2);
        c.addView(Ui.rotulo(this, certo ? "Certo: o golpe sai inteiro" : "Errado: o golpe sai fraco",
                certo ? R.color.certa_borda : R.color.errada_borda));
        TextView r = Ui.titulo(this, 15, (char) ('A' + pergunta.certa) + ". " + pergunta.alternativas.get(pergunta.certa));
        r.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 4));
        c.addView(r);
        TextView ex = Ui.texto(this, 14, R.color.texto);
        ex.setText(pergunta.explicacao);
        c.addView(ex);
        corpo.addView(c);
        botao("Usar " + b.atual().p.especial, true, v -> jogada(() -> b.especial(certo)));
    }

    /** Faz a jogada e mostra o cartão com o que ela causou, até tocarem em Continuar. */
    private void jogada(Runnable r) {
        inicioJogada = b.registro.size();
        r.run();
        tela = Tela.RESULTADO;
        mostrar();
        rolagem.post(() -> rolagem.scrollTo(0, 0));
    }

    /** O que a última jogada causou, com Continuar (para dar tempo de ler e conversar). */
    private void resultado() {
        Batalha.Lutador quem = b.lados[b.acabou() ? b.vencedor : 1 - b.vez];
        LinearLayout c = Ui.cartao(this, R.color.cartao_claro, R.color.laranja, 2);
        c.addView(Ui.rotulo(this, "Jogada de " + quem.nome + " (" + quem.p.nome + ")", R.color.laranja));
        for (int i = inicioJogada; i < b.registro.size(); i++) {
            TextView t = Ui.texto(this, 16, R.color.texto);
            t.setText(b.registro.get(i));
            t.setPadding(0, Ui.dp(this, 5), 0, 0);
            c.addView(t);
        }
        corpo.addView(c, 4);   // logo abaixo dos dois painéis
        Batalha.Lutador prox = b.atual();
        botao(b.acabou() ? "Ver o resultado" : "Continuar: vez de " + prox.nome + " (" + prox.p.nome + ")", true, v -> {
            if (!b.acabou() && b.atual().computador) {
                jogada(b::jogarComputador);   // direto para o cartão com a jogada do computador
                return;
            }
            tela = b.acabou() ? Tela.FIM : Tela.ACAO;
            mostrar();
        });
    }

    private void fim() {
        int v = b.vencedor;
        boolean ganhou = !campanha || v == 0;
        TextView t = Ui.titulo(this, 24, campanha ? (v == 0 ? "Vitória!" : "Derrota") : b.lados[v].nome + " venceu!");
        t.setTextColor(getColor(v == 0 ? R.color.dupla1 : R.color.dupla2));
        t.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 4));
        corpo.addView(t);
        TextView m = Ui.texto(this, 15, R.color.texto_suave);
        Personagem venc = b.lados[v].p, perd = b.lados[1 - v].p;
        m.setText(venc.nome + " venceu " + perd.nome + ". " + (campanha
                ? (v == 0 ? "Próximo adversário liberado na campanha." : "Estudem os poderes e tentem de novo.")
                : "Troquem de filósofo e joguem de novo."));
        corpo.addView(m);
        if (campanha && v == 0 && !contado) {
            contado = true;
            Dados d = new Dados(this);
            d.carregar();
            if (d.numeroDupla() > 0) {
                Dupla dupla = d.dupla();
                dupla.rpgCampanha = Math.max(dupla.rpgCampanha, adversario + 1);
                d.salvar(dupla);
            }
        }
        if (campanha && !ganhou) botao("Tentar de novo", true, x -> recreate());
        else if (!campanha) botao("Jogar de novo", true, x -> recreate());
        botao(campanha ? "Voltar à campanha" : "Voltar", !ganhou ? false : campanha, x -> finish());
    }

    private Button botao(String texto, boolean principal, View.OnClickListener acao) {
        Button bt = Ui.botao(this, texto, principal);
        bt.setOnClickListener(acao);
        bt.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        if (botoes.getChildCount() > 0) lp.topMargin = Ui.dp(this, 8);
        botoes.addView(bt, lp);
        return bt;
    }

    static Intent paraCampanha(Context c, String meu, String adversario, int posicao, String nome) {
        return new Intent(c, BatalhaActivity.class).putExtra(EXTRA_CAMPANHA, true).putExtra(EXTRA_P1, meu)
                .putExtra(EXTRA_P2, adversario).putExtra(EXTRA_ADVERSARIO, posicao).putExtra(EXTRA_NOME1, nome);
    }
}
