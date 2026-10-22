package com.alexandre.filosofos;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * A Ágora, segundo nível do jogo: o duelo de ideias (num celular só ou em rede, com 2 ou 4
 * celulares). Liberada quando a dupla é Mestre em todas as trilhas (ou pelo professor, na Config).
 * A qualquer momento dá para voltar às trilhas, o primeiro nível.
 */
public class AgoraActivity extends Activity {

    /** nome da dupla deste celular, para sugerir como "Dupla 1" do duelo */
    public static final String EXTRA_DUPLA = "dupla";

    private SharedPreferences prefs;
    private EditText nome1, nome2;

    @Override
    protected void onCreate(Bundle salvo) {
        super.onCreate(salvo);
        prefs = getSharedPreferences("prefs", MODE_PRIVATE);

        LinearLayout raiz = new LinearLayout(this);
        raiz.setOrientation(LinearLayout.VERTICAL);
        Ui.respeitarBarras(raiz);
        ScrollView rolagem = new ScrollView(this);
        LinearLayout corpo = new LinearLayout(this);
        corpo.setOrientation(LinearLayout.VERTICAL);
        int m = Ui.dp(this, 16);
        corpo.setPadding(m, m, m, m);
        rolagem.addView(corpo);
        raiz.addView(rolagem, new LinearLayout.LayoutParams(-1, 0, 1));

        TextView voltar = Ui.rotulo(this, "‹ Voltar às trilhas (nível 1)", R.color.texto_suave);
        voltar.setPadding(0, 0, 0, Ui.dp(this, 10));
        voltar.setOnClickListener(v -> finish());
        corpo.addView(voltar);

        LinearLayout topo = new LinearLayout(this);
        topo.setGravity(android.view.Gravity.CENTER_VERTICAL);
        android.view.View ins = Insignia.criar(this, Insignia.AGORA, 64, true);
        ((LinearLayout.LayoutParams) ins.getLayoutParams()).rightMargin = Ui.dp(this, 14);
        topo.addView(ins);
        LinearLayout nomes = new LinearLayout(this);
        nomes.setOrientation(LinearLayout.VERTICAL);
        nomes.addView(Ui.rotulo(this, "Nível 2", R.color.laranja));
        nomes.addView(Ui.titulo(this, 32, "Ágora"));
        topo.addView(nomes, new LinearLayout.LayoutParams(0, -2, 1));
        corpo.addView(topo);
        TextView sub = Ui.titulo(this, 20, "Duelo de Ideias");
        sub.setTextColor(getColor(R.color.laranja));
        sub.setPadding(0, 0, 0, Ui.dp(this, 10));
        corpo.addView(sub);
        TextView lema = Ui.texto(this, 15, R.color.texto_suave);
        lema.setText("Cada dupla joga uma tese de um filósofo. Vence quem fizer a melhor objeção à tese da outra dupla.");
        lema.setPadding(0, 0, 0, Ui.dp(this, 14));
        corpo.addView(lema);

        LinearLayout duplas = Ui.cartao(this, R.color.cartao, R.color.borda, 0);
        duplas.addView(Ui.rotulo(this, "Quem vai duelar", R.color.laranja));
        String minha = getIntent().getStringExtra(EXTRA_DUPLA);
        nome1 = campo(prefs.getString("agora_nome1", minha == null || minha.isEmpty() ? "Dupla 1" : minha), R.color.dupla1);
        nome2 = campo(prefs.getString("agora_nome2", "Dupla 2"), R.color.dupla2);
        duplas.addView(nome1);
        TextView x = Ui.texto(this, 14, R.color.texto_suave);
        x.setText("contra");
        x.setPadding(0, Ui.dp(this, 2), 0, Ui.dp(this, 2));
        duplas.addView(x);
        duplas.addView(nome2);
        corpo.addView(duplas);

        Dados dados = new Dados(this);
        dados.carregar();
        Baralho b = dados.baralho();
        LinearLayout baralho = Ui.cartao(this, R.color.cartao, R.color.borda, 0);
        baralho.addView(Ui.rotulo(this, b.daTurma ? "Baralho da turma" : "Baralho de exemplo", R.color.azul));
        baralho.addView(Ui.titulo(this, 18, b.cartas.size() + " cartas · " + b.quantosConfrontos() + " confrontos"));
        StringBuilder nomesCartas = new StringBuilder();
        for (Baralho.Carta c : b.cartas) nomesCartas.append(nomesCartas.length() > 0 ? ", " : "").append(c.filosofo);
        TextView quem = Ui.texto(this, 14, R.color.texto_suave);
        quem.setText(nomesCartas + " · toque para ver as cartas"
                + (b.daTurma ? "" : "\nO baralho da turma ainda não chegou: o professor monta na planilha "
                + "(e no menu ⋮ da tela inicial, Atualizar agora)."));
        baralho.addView(quem);
        baralho.setOnClickListener(v -> verCartas());
        corpo.addView(baralho);

        // os confrontos são escritos pelas duplas, como as questões das trilhas
        if (dados.config.temFormConfrontos()) {
            Button criar = Ui.botao(this, "Criar um confronto", false);
            LinearLayout.LayoutParams lc = new LinearLayout.LayoutParams(-1, -2);
            lc.bottomMargin = Ui.dp(this, 10);
            corpo.addView(criar, lc);
            criar.setOnClickListener(v -> MainActivity.abrirLink(this,
                    dados.config.linkCriarConfronto(dados.turma(), dados.numeroDupla())));
        }

        LinearLayout barra = new LinearLayout(this);
        barra.setOrientation(LinearLayout.VERTICAL);
        barra.setPadding(m, Ui.dp(this, 8), m, m);
        Button comecar = Ui.botao(this, "Duelo num celular só", true);
        Button rede = Ui.botao(this, "Duelo em rede (2 ou 4 celulares)", true);
        Button como = Ui.botao(this, "Como jogar na Ágora", false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = Ui.dp(this, 10);
        barra.addView(comecar, lp);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(-1, -2);
        lp2.bottomMargin = Ui.dp(this, 10);
        barra.addView(rede, lp2);
        barra.addView(como, new LinearLayout.LayoutParams(-1, -2));
        raiz.addView(barra);
        comecar.setOnClickListener(v -> comecar());
        rede.setOnClickListener(v -> emRede());
        como.setOnClickListener(v -> comoJogar());

        setContentView(raiz);
    }

    private EditText campo(String valor, int cor) {
        EditText e = new EditText(this);
        e.setText(valor);
        e.setSingleLine(true);
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        e.setTextColor(getColor(cor));
        e.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        e.setTextSize(18);
        e.setSelectAllOnFocus(true);
        return e;
    }

    private static String nome(EditText e, String padrao) {
        String s = e.getText().toString().trim();
        return s.isEmpty() ? padrao : s;
    }

    private void comecar() {
        String n1 = nome(nome1, "Dupla 1"), n2 = nome(nome2, "Dupla 2");
        prefs.edit().putString("agora_nome1", n1).putString("agora_nome2", n2).apply();
        startActivity(new Intent(this, DueloActivity.class)
                .putExtra(DueloActivity.EXTRA_NOME1, n1).putExtra(DueloActivity.EXTRA_NOME2, n2));
    }

    private void emRede() {
        String n1 = nome(nome1, "Dupla 1"), n2 = nome(nome2, "Dupla 2");
        prefs.edit().putString("agora_nome1", n1).putString("agora_nome2", n2).apply();
        startActivity(new Intent(this, RedeActivity.class)
                .putExtra(RedeActivity.EXTRA_NOME1, n1).putExtra(RedeActivity.EXTRA_NOME2, n2));
    }

    private void verCartas() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        int p = Ui.dp(this, 16);
        l.setPadding(p, Ui.dp(this, 8), p, 0);
        Baralho b = DueloActivity.carregar(this);
        for (Baralho.Carta c : b.cartas) {
            LinearLayout v = CartaView.criar(this, c, true, false);
            StringBuilder forte = new StringBuilder();
            for (String id : c.forteContra) {
                Baralho.Carta o = b.carta(id);
                if (o == null) continue;
                if (forte.length() > 0) forte.append(", ");
                forte.append(o.filosofo);
            }
            if (forte.length() > 0) {
                TextView t = Ui.texto(this, 13, R.color.laranja);
                t.setText("Tem vantagem contra: " + forte);
                t.setPadding(0, Ui.dp(this, 8), 0, 0);
                v.addView(t);
            }
            l.addView(v);
        }
        ScrollView sv = new ScrollView(this);
        sv.addView(l);
        Ui.dialogo(this).setTitle("Teoria do conhecimento").setView(sv).setPositiveButton("OK", null).show();
    }

    private void comoJogar() {
        String s = "**Preparação.** Cada dupla recebe 3 cartas. Cada carta é a tese de um filósofo.\n\n"
                + "**Rodada.** Cada dupla escolhe uma carta escondida da outra (passem o celular). "
                + "Depois as duas cartas são reveladas.\n\n"
                + "**Argumento.** Cada dupla responde à sua pergunta: qual objeção o seu filósofo faria à tese "
                + "da outra dupla? Se não houver um confronto clássico entre os dois, a dupla defende a "
                + "própria tese. Acertar vale " + Duelo.PONTOS_ACERTO + " pontos.\n\n"
                + "**Vantagem.** Algumas teses acertam um ponto fraco de outras (Hume contra as ideias inatas "
                + "de Descartes, por exemplo). Quem tem vantagem ganha +" + Duelo.PONTOS_VANTAGEM
                + ", mas só se acertar: quem vence é o argumento, não o filósofo.\n\n"
                + "**Empate.** Se as duas duplas fizerem os mesmos pontos, aparece a síntese: o que o debate "
                + "entre as duas teses deixou para a filosofia.\n\n"
                + "**Confrontos da turma.** As objeções são escritas pelas duplas (botão Criar um confronto), "
                + "revisadas por outra dupla e validadas pelo professor, como as questões das trilhas.\n\n"
                + "**Fim.** Depois de 3 rodadas, vence quem venceu mais rodadas (desempate pelos pontos).\n\n"
                + "**Em rede.** Com todos no mesmo Wi-Fi (o roteamento de um celular serve), um celular cria o "
                + "duelo e os outros entram. Com **2 celulares**, cada dupla joga no seu. Com **4 celulares**, "
                + "cada aluno tem o seu, e a dupla só confirma a carta ou a resposta quando os dois marcam a "
                + "mesma: conversem!";
        TextView t = Ui.texto(this, 15, R.color.texto);
        t.setText(Ui.marcacao(s));
        int p = Ui.dp(this, 22);
        t.setPadding(p, Ui.dp(this, 8), p, 0);
        ScrollView sv = new ScrollView(this);
        sv.addView(t);
        Ui.dialogo(this).setTitle("Como jogar na Ágora").setView(sv).setPositiveButton("OK", null).show();
    }
}
