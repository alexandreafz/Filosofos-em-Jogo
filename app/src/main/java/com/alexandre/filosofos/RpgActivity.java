package com.alexandre.filosofos;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * A Escola de Atenas, nível 4: o RPG dos filósofos. Campanha (a dupla contra o computador, em ordem
 * cronológica) e duelo entre duplas (num celular só ou em rede, com 2 ou 4 celulares). Liberada
 * depois de concluir duelos no Labirinto dos Sofistas. Dá para voltar às trilhas a qualquer momento.
 */
public class RpgActivity extends Activity {

    private SharedPreferences prefs;
    private List<Personagem> todos;
    private Dados dados;
    private LinearLayout corpo;
    private EditText nome1, nome2;

    @Override
    protected void onCreate(Bundle salvo) {
        super.onCreate(salvo);
        prefs = getSharedPreferences("prefs", MODE_PRIVATE);
        todos = BatalhaActivity.personagens(this);
        LinearLayout raiz = new LinearLayout(this);
        raiz.setOrientation(LinearLayout.VERTICAL);
        Ui.respeitarBarras(raiz);
        ScrollView rolagem = new ScrollView(this);
        corpo = new LinearLayout(this);
        corpo.setOrientation(LinearLayout.VERTICAL);
        int m = Ui.dp(this, 16);
        corpo.setPadding(m, m, m, m);
        rolagem.addView(corpo);
        raiz.addView(rolagem, new LinearLayout.LayoutParams(-1, -1));
        setContentView(raiz);
    }

    @Override
    protected void onResume() {
        super.onResume();
        dados = new Dados(this);
        dados.carregar();
        montar();
    }

    private void montar() {
        corpo.removeAllViews();
        TextView voltar = Ui.rotulo(this, "‹ Voltar às trilhas (nível 1)", R.color.texto_suave);
        voltar.setPadding(0, 0, 0, Ui.dp(this, 10));
        voltar.setOnClickListener(v -> finish());
        corpo.addView(voltar);

        LinearLayout topo = new LinearLayout(this);
        topo.setGravity(android.view.Gravity.CENTER_VERTICAL);
        View ins = Insignia.criar(this, Insignia.ESCOLA, 64, true);
        ((LinearLayout.LayoutParams) ins.getLayoutParams()).rightMargin = Ui.dp(this, 14);
        topo.addView(ins);
        LinearLayout nomes = new LinearLayout(this);
        nomes.setOrientation(LinearLayout.VERTICAL);
        nomes.addView(Ui.rotulo(this, "Nível 4", R.color.laranja));
        nomes.addView(Ui.titulo(this, 28, "Escola de Atenas"));
        topo.addView(nomes, new LinearLayout.LayoutParams(0, -2, 1));
        corpo.addView(topo);
        TextView sub = Ui.titulo(this, 18, "Batalha de Ideias");
        sub.setTextColor(getColor(R.color.laranja));
        sub.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 6));
        corpo.addView(sub);
        TextView lema = Ui.texto(this, 15, R.color.texto_suave);
        lema.setText("Os filósofos da Grécia antiga, dos pré-socráticos a Aristóteles, lutam com os poderes da "
                + "própria teoria. Antes do ataque especial, a dupla responde "
                + "uma pergunta sobre o seu filósofo: acertou, o golpe sai inteiro.");
        lema.setPadding(0, 0, 0, Ui.dp(this, 12));
        corpo.addView(lema);

        campanha();
        duelo();

        LinearLayout extras = new LinearLayout(this);
        extras.setBaselineAligned(false);
        Button ver = Ui.botao(this, "Os filósofos", false);
        Button como = Ui.botao(this, "Como jogar", false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
        lp.rightMargin = Ui.dp(this, 10);
        extras.addView(ver, lp);
        extras.addView(como, new LinearLayout.LayoutParams(0, -2, 1));
        corpo.addView(extras);
        ver.setOnClickListener(v -> verFilosofos());
        como.setOnClickListener(v -> comoJogar());
    }

    // ---------------------------------------------------------------- campanha

    private void campanha() {
        LinearLayout c = Ui.cartao(this, R.color.cartao, R.color.borda, 0);
        c.addView(Ui.rotulo(this, "Campanha · a dupla contra o computador", R.color.laranja));
        Personagem meu = escolhido("rpg_meu", 0);
        List<Personagem> adversarios = new ArrayList<>(todos);
        adversarios.remove(meu);
        Dupla dupla = dados.dupla();
        int vencidos = Math.min(dupla.rpgCampanha, adversarios.size());
        TextView t = Ui.texto(this, 14, R.color.texto_suave);
        t.setText("Dos pré-socráticos a Aristóteles, um adversário de cada vez. Vencidos: " + vencidos + " de "
                + adversarios.size() + ". Toque no filósofo para trocar.");
        t.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 8));
        c.addView(t);
        View v = PersonagemView.criar(this, meu, false, true);
        v.setOnClickListener(x -> escolher("rpg_meu", "Seu filósofo na campanha"));
        c.addView(v);
        if (vencidos >= adversarios.size()) {
            TextView ok = Ui.titulo(this, 16, "Campanha completa: vocês venceram todos os filósofos!");
            ok.setTextColor(getColor(R.color.certa_borda));
            c.addView(ok);
            Button de = Ui.botao(this, "Recomeçar a campanha", false);
            de.setOnClickListener(x -> {
                dupla.rpgCampanha = 0;
                dados.salvar(dupla);
                montar();
            });
            c.addView(de);
        } else {
            Personagem prox = adversarios.get(vencidos);
            Button bt = Ui.botao(this, "Batalhar contra " + prox.nome, true);
            bt.setOnClickListener(x -> startActivity(BatalhaActivity.paraCampanha(this, meu.id, prox.id, vencidos,
                    dupla.numero == 0 ? "Vocês" : dupla.nome())));
            c.addView(bt);
        }
        corpo.addView(c);
    }

    // ---------------------------------------------------------------- duelo entre duplas

    private void duelo() {
        LinearLayout c = Ui.cartao(this, R.color.cartao, R.color.borda, 0);
        c.addView(Ui.rotulo(this, "Duelo entre duplas", R.color.azul));
        nome1 = campo(prefs.getString("rpg_nome1", dados.numeroDupla() == 0 ? "Dupla 1" : dados.dupla().nome()), R.color.dupla1);
        nome2 = campo(prefs.getString("rpg_nome2", "Dupla 2"), R.color.dupla2);
        c.addView(nome1);
        View v1 = PersonagemView.criar(this, escolhido("rpg_p1", 1), false, false);
        v1.setOnClickListener(x -> escolher("rpg_p1", "Filósofo de " + texto(nome1, "Dupla 1")));
        c.addView(v1);
        TextView x = Ui.texto(this, 14, R.color.texto_suave);
        x.setText("contra");
        c.addView(x);
        c.addView(nome2);
        View v2 = PersonagemView.criar(this, escolhido("rpg_p2", 4), false, false);
        v2.setOnClickListener(y -> escolher("rpg_p2", "Filósofo de " + texto(nome2, "Dupla 2")));
        c.addView(v2);
        Button um = Ui.botao(this, "Duelo num celular só", true);
        um.setOnClickListener(y -> {
            guardarNomes();
            startActivity(new Intent(this, BatalhaActivity.class)
                    .putExtra(BatalhaActivity.EXTRA_P1, escolhido("rpg_p1", 1).id)
                    .putExtra(BatalhaActivity.EXTRA_P2, escolhido("rpg_p2", 4).id)
                    .putExtra(BatalhaActivity.EXTRA_NOME1, texto(nome1, "Dupla 1"))
                    .putExtra(BatalhaActivity.EXTRA_NOME2, texto(nome2, "Dupla 2")));
        });
        c.addView(um);
        Button rede = Ui.botao(this, "Duelo em rede (2 ou 4 celulares)", false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = Ui.dp(this, 8);
        c.addView(rede, lp);
        rede.setOnClickListener(y -> {
            guardarNomes();
            startActivity(new Intent(this, RedeActivity.class).putExtra(DueloActivity.EXTRA_NIVEL, 4)
                    .putExtra(RedeActivity.EXTRA_NOME1, texto(nome1, "Dupla 1"))
                    .putExtra(RedeActivity.EXTRA_NOME2, texto(nome2, "Dupla 2")));
        });
        TextView obs = Ui.texto(this, 12, R.color.texto_suave);
        obs.setText("Em rede, cada dupla escolhe o filósofo no próprio celular.");
        obs.setPadding(0, Ui.dp(this, 6), 0, 0);
        c.addView(obs);
        corpo.addView(c);
    }

    private void guardarNomes() {
        prefs.edit().putString("rpg_nome1", texto(nome1, "Dupla 1")).putString("rpg_nome2", texto(nome2, "Dupla 2")).apply();
    }

    private EditText campo(String valor, int cor) {
        EditText e = new EditText(this);
        e.setText(valor);
        e.setSingleLine(true);
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        e.setTextColor(getColor(cor));
        e.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        e.setTextSize(17);
        e.setSelectAllOnFocus(true);
        return e;
    }

    private static String texto(EditText e, String padrao) {
        String s = e.getText().toString().trim();
        return s.isEmpty() ? padrao : s;
    }

    // ---------------------------------------------------------------- escolher filósofo

    private Personagem escolhido(String chave, int padrao) {
        Personagem p = Personagem.achar(todos, prefs.getString(chave, ""));
        return p != null ? p : todos.get(Math.min(padrao, todos.size() - 1));
    }

    private void escolher(String chave, String titulo) {
        if (nome1 != null) guardarNomes();
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        int p = Ui.dp(this, 16);
        l.setPadding(p, Ui.dp(this, 8), p, 0);
        android.app.AlertDialog[] d = new android.app.AlertDialog[1];
        Personagem atual = escolhido(chave, 0);
        for (Personagem f : todos) {
            View v = PersonagemView.criar(this, f, true, f == atual);
            v.setOnClickListener(x -> {
                prefs.edit().putString(chave, f.id).apply();
                if (d[0] != null) d[0].dismiss();
                montar();
            });
            l.addView(v);
        }
        ScrollView sv = new ScrollView(this);
        sv.addView(l);
        d[0] = Ui.dialogo(this).setTitle(titulo).setView(sv).setNegativeButton("Cancelar", null).show();
    }

    private void verFilosofos() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        int p = Ui.dp(this, 16);
        l.setPadding(p, Ui.dp(this, 8), p, 0);
        for (Personagem f : todos) l.addView(PersonagemView.criar(this, f, true, false));
        ScrollView sv = new ScrollView(this);
        sv.addView(l);
        Ui.dialogo(this).setTitle("Os filósofos").setView(sv).setPositiveButton("OK", null).show();
    }

    private void comoJogar() {
        String s = "**Batalha por turnos.** Cada filósofo começa com " + Batalha.VIDA + " pontos de argumento. "
                + "Na sua vez, a dupla escolhe uma jogada:\n"
                + "- **Golpe simples:** dano pequeno, sem pergunta.\n"
                + "- **Ataque especial:** antes, uma pergunta sobre o próprio filósofo. Acertou, o golpe sai inteiro, "
                + "com o efeito; errou, sai fraco e sem efeito.\n"
                + "- **Habilidade:** sem pergunta, mas depois espera " + Batalha.ESPERA + " turnos.\n\n"
                + "**As três escolas.** Physis: os que procuram o princípio na natureza (Tales, Heráclito, Empédocles, "
                + "Demócrito). Logos: os que confiam na razão acima dos sentidos (Pitágoras, Parmênides, Platão). "
                + "Ágora: os que trazem a filosofia para as coisas humanas (Sócrates, Aristóteles).\n\n"
                + "**Vantagens.** Logos vence Physis (a razão desmente o que os sentidos mostram), Physis vence Ágora "
                + "(a natureza não se curva às opiniões da praça), Ágora vence Logos (o diálogo e a experiência põem "
                + "à prova as certezas da razão pura): quem tem vantagem tira 50% a mais. E há vantagens da "
                + "história: Parmênides contra Heráclito, Demócrito contra Parmênides, Aristóteles contra Platão…\n\n"
                + "**Efeitos.** Cego (o golpe pode errar), confuso (o próximo golpe pode falhar), escudo (anula o "
                + "próximo golpe recebido), defesa (recebe menos dano), força (golpes mais fortes) e resistência "
                + "(fica com 1 ponto uma vez, em vez de ser derrotado).\n\n"
                + "**Campanha.** A dupla enfrenta o computador, um filósofo de cada vez, dos pré-socráticos a "
                + "Aristóteles.\n\n"
                + "**Duelo entre duplas.** Num celular só (passando a vez) ou em rede, com 2 ou 4 celulares.";
        TextView t = Ui.texto(this, 15, R.color.texto);
        t.setText(Ui.marcacao(s));
        int p = Ui.dp(this, 22);
        t.setPadding(p, Ui.dp(this, 8), p, 0);
        ScrollView sv = new ScrollView(this);
        sv.addView(t);
        Ui.dialogo(this).setTitle("Como jogar na Escola de Atenas").setView(sv).setPositiveButton("OK", null).show();
    }
}
