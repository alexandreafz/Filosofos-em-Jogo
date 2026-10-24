package com.alexandre.filosofos;

import android.app.Activity;
import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Random;

/**
 * Ágora (nível 2), duelo num celular só: do sorteio das mãos ao resultado final. Veio do projeto
 * Ágora: Duelo de Ideias (../Agora-Duelo-de-Ideias), fundido a este app.
 */
public class DueloActivity extends Activity {

    public static final String EXTRA_NOME1 = "nome1", EXTRA_NOME2 = "nome2";
    /** 2 = Ágora (filósofos), 3 = Labirinto dos Sofistas (falácias) */
    public static final String EXTRA_NIVEL = "nivel";
    private int nivel;
    private boolean contado;

    private enum Tela { PASSAR, ESCOLHER, MESA, PERGUNTA, RESPOSTA, RESULTADO, FIM }

    private Duelo duelo;
    private Tela tela = Tela.PASSAR;
    /** a dupla da vez (quem escolhe, quem argumenta) */
    private int vez;
    /** quantas duplas já escolheram / já argumentaram nesta rodada */
    private int feitas;
    private Baralho.Carta marcada;
    private int alternativa = -1;
    private int resultadoRodada;

    private LinearLayout corpo, botoes;
    private ScrollView rolagem;

    /** O baralho do nível: o da turma (planilha) ou, sem ele, o que vem no app. */
    static Baralho carregar(Context c, int nivel) {
        return new Dados(c).baralho(nivel);
    }

    /**
     * Duelo concluído: conta para a dupla deste celular. Os da Ágora (nível 2) liberam o Labirinto; os do
     * Labirinto (nível 3) liberam a Escola de Atenas.
     */
    static void contarDuelo(Context c, int nivel) {
        Dados d = new Dados(c);
        d.carregar();
        if (d.numeroDupla() == 0) return;
        Dupla dupla = d.dupla();
        if (nivel == 3) dupla.duelosLabirinto++;
        else dupla.duelosAgora++;
        d.salvar(dupla);
    }

    @Override
    protected void onCreate(Bundle salvo) {
        super.onCreate(salvo);
        String n1 = getIntent().getStringExtra(EXTRA_NOME1), n2 = getIntent().getStringExtra(EXTRA_NOME2);
        nivel = getIntent().getIntExtra(EXTRA_NIVEL, 2);
        Baralho b = carregar(this, nivel);
        if (b.cartas.size() < 2) {
            finish();
            return;
        }
        duelo = new Duelo(b, n1 == null ? "Dupla 1" : n1, n2 == null ? "Dupla 2" : n2, new Random());
        vez = duelo.primeira();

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
    public void onBackPressed() {
        if (tela == Tela.FIM) {
            super.onBackPressed();
            return;
        }
        Ui.dialogo(this).setMessage("Encerrar o duelo agora?")
                .setPositiveButton("Encerrar", (d, w) -> finish())
                .setNegativeButton("Continuar", null).show();
    }

    // ---------------------------------------------------------------- telas

    private void mostrar() {
        corpo.removeAllViews();
        botoes.removeAllViews();
        switch (tela) {
            case PASSAR: passar(); break;
            case ESCOLHER: escolher(); break;
            case MESA: mesa(); break;
            case PERGUNTA: pergunta(); break;
            case RESPOSTA: resposta(); break;
            case RESULTADO: resultado(); break;
            default: fim();
        }
        rolagem.post(() -> rolagem.scrollTo(0, 0));
    }

    private int cor(int dupla) {
        return dupla == 0 ? R.color.dupla1 : R.color.dupla2;
    }

    private TextView cabecalho() {
        TextView t = Ui.rotulo(this, "Rodada " + (duelo.rodada + 1) + " de " + duelo.rodadas + " · "
                + placar(), R.color.texto_suave);
        t.setPadding(0, 0, 0, Ui.dp(this, 10));
        corpo.addView(t);
        return t;
    }

    private String placar() {
        return duelo.nomes[0] + " " + duelo.vitorias[0] + " × " + duelo.vitorias[1] + " " + duelo.nomes[1];
    }

    private TextView nomeDupla(int dupla, float sp) {
        TextView t = Ui.titulo(this, sp, duelo.nomes[dupla]);
        t.setTextColor(getColor(cor(dupla)));
        return t;
    }

    /** Tela que esconde a escolha da outra dupla enquanto o celular troca de mãos. */
    private void passar() {
        cabecalho();
        LinearLayout c = Ui.cartao(this, R.color.cartao, cor(vez), 2);
        c.setGravity(Gravity.CENTER_HORIZONTAL);
        c.addView(Ui.rotulo(this, "Passem o celular para", R.color.texto_suave));
        TextView n = nomeDupla(vez, 28);
        n.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 8));
        c.addView(n);
        TextView t = Ui.texto(this, 15, R.color.texto_suave);
        t.setGravity(Gravity.CENTER);
        t.setText("Vocês vão escolher uma carta. " + duelo.nomes[1 - vez] + " não pode ver.");
        c.addView(t);
        corpo.addView(c);
        botao("Somos " + duelo.nomes[vez], true, v -> {
            marcada = null;
            tela = Tela.ESCOLHER;
            mostrar();
        });
    }

    private void escolher() {
        cabecalho();
        corpo.addView(nomeDupla(vez, 22));
        TextView t = Ui.texto(this, 15, R.color.texto_suave);
        t.setText(duelo.baralho.falacias
                ? "Escolham a falácia que vão usar: a outra dupla vai receber um argumento com ela e precisa "
                + "desmascará-la. Escolham uma difícil de reconhecer!"
                : "Escolham a tese que vão defender nesta rodada.");
        t.setPadding(0, Ui.dp(this, 2), 0, Ui.dp(this, 12));
        corpo.addView(t);
        for (Baralho.Carta c : duelo.maos.get(vez)) {
            View v = CartaView.criar(this, c, true, c == marcada);
            v.setOnClickListener(x -> {
                marcada = c;
                mostrar();
            });
            corpo.addView(v);
        }
        Button b = botao("Jogar esta carta", true, v -> {
            if (marcada == null) return;
            duelo.escolher(vez, marcada);
            feitas++;
            if (feitas < 2) {
                vez = 1 - vez;
                tela = Tela.PASSAR;
            } else {
                duelo.revelar();
                feitas = 0;
                vez = duelo.primeira();
                // no Labirinto, as cartas só aparecem no resultado: elas são a resposta
                tela = duelo.baralho.falacias ? Tela.PERGUNTA : Tela.MESA;
                alternativa = -1;
            }
            mostrar();
        });
        b.setAlpha(marcada == null ? 0.5f : 1f);
    }

    /** As duas cartas na mesa e quem tem vantagem. */
    private void mesa() {
        cabecalho();
        corpo.addView(Ui.titulo(this, 22, "As cartas na mesa"));
        for (int d = 0; d < 2; d++) {
            TextView n = nomeDupla(d, 15);
            n.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 4));
            corpo.addView(n);
            corpo.addView(CartaView.criar(this, duelo.escolhidas[d], true, false));
            if (d == 0) {
                TextView x = Ui.titulo(this, 22, "×");
                x.setGravity(Gravity.CENTER);
                x.setTextColor(getColor(R.color.laranja));
                corpo.addView(x);
            }
        }
        for (int d = 0; d < 2; d++) {
            if (!duelo.vantagem(d)) continue;
            LinearLayout c = Ui.cartao(this, R.color.cartao_claro, R.color.laranja, 1);
            c.addView(Ui.rotulo(this, "Vantagem de " + duelo.nomes[d], R.color.laranja));
            TextView t = Ui.texto(this, 14, R.color.texto);
            t.setText(duelo.escolhidas[d].filosofo + " acerta um ponto fraco de " + duelo.escolhidas[1 - d].filosofo
                    + ": +" + Duelo.PONTOS_VANTAGEM + " ponto, se a dupla acertar a objeção.");
            c.addView(t);
            corpo.addView(c);
        }
        botao(duelo.nomes[vez] + " argumenta", true, v -> {
            alternativa = -1;
            tela = Tela.PERGUNTA;
            mostrar();
        });
    }

    private void pergunta() {
        cabecalho();
        Baralho.Pergunta p = duelo.perguntas[vez];
        corpo.addView(nomeDupla(vez, 20));
        TextView quem = Ui.texto(this, 14, R.color.texto_suave);
        quem.setText(duelo.baralho.falacias ? "Desmascarem o truque de " + duelo.nomes[1 - vez]
                : duelo.escolhidas[vez].filosofo + " contra " + duelo.escolhidas[1 - vez].filosofo
                + (p.objecao ? " · objeção" : " · defesa da tese"));
        quem.setPadding(0, 0, 0, Ui.dp(this, 10));
        corpo.addView(quem);

        LinearLayout c = Ui.cartao(this, R.color.cartao, R.color.borda, 0);
        TextView e = Ui.texto(this, 18, R.color.texto);
        e.setText(Ui.marcacao(p.enunciado));
        c.addView(e);
        corpo.addView(c);
        for (int i = 0; i < p.alternativas.size(); i++) {
            int k = i;
            boolean sel = i == alternativa;
            LinearLayout a = Ui.cartao(this, sel ? R.color.selecionada_fundo : R.color.cartao,
                    sel ? R.color.laranja : R.color.borda, sel ? 2 : 1);
            TextView t = Ui.texto(this, 16, R.color.texto);
            t.setText(Ui.marcacao("**" + (char) ('A' + i) + ".** " + p.alternativas.get(i)));
            a.addView(t);
            a.setOnClickListener(v -> {
                alternativa = k;
                mostrar();
            });
            corpo.addView(a);
        }
        TextView dica = Ui.texto(this, 14, R.color.texto_suave);
        dica.setGravity(Gravity.CENTER);
        dica.setText("Discutam na dupla antes de confirmar");
        corpo.addView(dica);
        Button b = botao("Confirmar o argumento", true, v -> {
            if (alternativa < 0) return;
            duelo.responder(vez, alternativa);
            feitas++;
            tela = Tela.RESPOSTA;
            mostrar();
        });
        b.setAlpha(alternativa < 0 ? 0.5f : 1f);
    }

    private void resposta() {
        cabecalho();
        Baralho.Pergunta p = duelo.perguntas[vez];
        boolean certo = duelo.acertou(vez);
        corpo.addView(nomeDupla(vez, 20));
        LinearLayout c = Ui.cartao(this, certo ? R.color.certa_fundo : R.color.errada_fundo,
                certo ? R.color.certa_borda : R.color.errada_borda, 2);
        c.addView(Ui.rotulo(this, certo ? "Argumento certeiro" : "O argumento não se sustentou",
                certo ? R.color.certa_borda : R.color.errada_borda));
        TextView r = Ui.titulo(this, 17, (char) ('A' + p.certa) + ". " + p.alternativas.get(p.certa));
        r.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 6));
        c.addView(r);
        TextView e = Ui.texto(this, 15, R.color.texto);
        e.setText(p.explicacao);
        c.addView(e);
        TextView pts = Ui.texto(this, 16, R.color.laranja);
        pts.setTypeface(Typeface.DEFAULT_BOLD);
        pts.setPadding(0, Ui.dp(this, 10), 0, 0);
        int ganhos = duelo.pontosDoAcerto(vez);
        pts.setText(ganhos == 0 ? (duelo.baralho.falacias ? "0 ponto: o truque de " + duelo.nomes[1 - vez]
                + " funcionou (+" + Duelo.PONTOS_ENGANO + " para eles)" : "0 ponto")
                : "+" + ganhos + " pontos" + (duelo.vantagem(vez) ? " (com a vantagem)" : ""));
        c.addView(pts);
        corpo.addView(c);

        if (feitas < 2) {
            botao(duelo.nomes[1 - vez] + " argumenta", true, v -> {
                vez = 1 - vez;
                alternativa = -1;
                tela = Tela.PERGUNTA;
                mostrar();
            });
        } else {
            botao("Ver quem venceu a rodada", true, v -> {
                resultadoRodada = duelo.fecharRodada();
                tela = Tela.RESULTADO;
                mostrar();
            });
        }
    }

    private void resultado() {
        cabecalho();
        LinearLayout pl = new LinearLayout(this);
        for (int d = 0; d < 2; d++) {
            LinearLayout c = Ui.cartao(this, R.color.cartao, resultadoRodada == d ? cor(d) : R.color.borda,
                    resultadoRodada == d ? 2 : 0);
            c.setGravity(Gravity.CENTER_HORIZONTAL);
            c.addView(nomeDupla(d, 15));
            TextView f = Ui.texto(this, 13, R.color.texto_suave);
            f.setText(duelo.escolhidas[d].filosofo);
            c.addView(f);
            TextView n = Ui.titulo(this, 30, String.valueOf(duelo.pontos(d)));
            c.addView(n);
            c.addView(Ui.rotulo(this, "pontos", R.color.texto_suave));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
            if (d == 0) lp.rightMargin = Ui.dp(this, 10);
            pl.addView(c, lp);
        }
        corpo.addView(pl);

        if (resultadoRodada >= 0) {
            TextView v = Ui.titulo(this, 22, duelo.nomes[resultadoRodada] + " venceu a rodada");
            v.setTextColor(getColor(cor(resultadoRodada)));
            v.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 8));
            corpo.addView(v);
        } else {
            LinearLayout c = Ui.cartao(this, R.color.cartao_claro, R.color.azul, 2);
            c.addView(Ui.rotulo(this, "Empate · síntese", R.color.azul));
            TextView t = Ui.texto(this, 16, R.color.texto);
            t.setText(duelo.baralho.sintese(duelo.escolhidas[0], duelo.escolhidas[1]));
            t.setPadding(0, Ui.dp(this, 6), 0, 0);
            c.addView(t);
            corpo.addView(c);
        }
        TextView pl2 = Ui.texto(this, 15, R.color.texto_suave);
        pl2.setText("Placar: " + placar() + (duelo.empates > 0 ? " · " + duelo.empates
                + (duelo.empates == 1 ? " empate" : " empates") : ""));
        corpo.addView(pl2);

        boolean ultima = duelo.rodada + 1 >= duelo.rodadas;
        botao(ultima ? "Ver o resultado do duelo" : "Próxima rodada", true, v -> {
            if (duelo.proximaRodada()) {
                feitas = 0;
                vez = duelo.primeira();
                tela = Tela.PASSAR;
            } else {
                tela = Tela.FIM;
            }
            mostrar();
        });
    }

    private void fim() {
        int v = duelo.vencedor();
        if (!contado) {
            contado = true;
            contarDuelo(this, nivel);
        }
        corpo.addView(Ui.rotulo(this, "Fim do duelo", R.color.texto_suave));
        TextView t;
        if (v >= 0) {
            t = Ui.titulo(this, 28, duelo.nomes[v] + " venceu o duelo!");
            t.setTextColor(getColor(cor(v)));
        } else {
            t = Ui.titulo(this, 28, duelo.baralho.falacias ? "Empate no labirinto" : "Empate na ágora");
        }
        t.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 12));
        corpo.addView(t);

        LinearLayout c = Ui.cartao(this, R.color.cartao, R.color.borda, 0);
        for (int d = 0; d < 2; d++) {
            TextView n = nomeDupla(d, 17);
            n.setText(duelo.nomes[d] + ": " + duelo.vitorias[d] + (duelo.vitorias[d] == 1 ? " rodada" : " rodadas")
                    + " · " + duelo.pontosTotais[d] + " pontos");
            n.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 4));
            c.addView(n);
        }
        if (duelo.empates > 0) {
            TextView e = Ui.texto(this, 14, R.color.texto_suave);
            e.setText(duelo.empates + (duelo.empates == 1 ? " rodada empatada" : " rodadas empatadas"));
            c.addView(e);
        }
        corpo.addView(c);

        TextView m = Ui.texto(this, 15, R.color.texto_suave);
        m.setText(duelo.baralho.falacias
                ? (v >= 0 ? "Venceu quem desmascarou mais truques. Cada duelo sorteia falácias diferentes: joguem de "
                + "novo." : "Nenhuma dupla caiu mais que a outra nos truques dos sofistas.")
                : v >= 0 ? "Venceu quem argumentou melhor, não o filósofo mais forte. Troquem as cartas e "
                + "tentem de novo: cada duelo sorteia mãos diferentes."
                : "Nenhuma tese derrotou a outra. Na filosofia, um bom debate termina com uma pergunta melhor.");
        m.setPadding(0, Ui.dp(this, 4), 0, 0);
        corpo.addView(m);

        botao("Jogar de novo", true, x -> recreate());
        botao("Voltar ao início", false, x -> finish());
    }

    private Button botao(String texto, boolean principal, View.OnClickListener acao) {
        Button b = Ui.botao(this, texto, principal);
        b.setOnClickListener(acao);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        if (botoes.getChildCount() > 0) lp.topMargin = Ui.dp(this, 10);
        botoes.addView(b, lp);
        return b;
    }
}
