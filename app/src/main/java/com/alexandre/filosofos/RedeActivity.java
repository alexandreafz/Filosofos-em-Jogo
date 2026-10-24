package com.alexandre.filosofos;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.HashSet;
import java.util.Set;

/** Duelo em rede: criar (2 ou 4 celulares) ou entrar num duelo achado na rede (ou pelo endereço). */
public class RedeActivity extends Activity {

    public static final String EXTRA_NOME1 = "nome1", EXTRA_NOME2 = "nome2";
    private int nivel;

    private int assentos = 2;
    private Button dois, quatro;
    private LinearLayout achados;
    private TextView procurando;
    private final Set<String> vistos = new HashSet<>();
    private Rede.Busca busca;

    @Override
    protected void onCreate(Bundle salvo) {
        super.onCreate(salvo);
        LinearLayout raiz = new LinearLayout(this);
        raiz.setOrientation(LinearLayout.VERTICAL);
        Ui.respeitarBarras(raiz);
        ScrollView rolagem = new ScrollView(this);
        LinearLayout corpo = new LinearLayout(this);
        corpo.setOrientation(LinearLayout.VERTICAL);
        int m = Ui.dp(this, 16);
        corpo.setPadding(m, m, m, m);
        rolagem.addView(corpo);
        raiz.addView(rolagem, new LinearLayout.LayoutParams(-1, -1));
        setContentView(raiz);

        nivel = getIntent().getIntExtra(DueloActivity.EXTRA_NIVEL, 2);
        corpo.addView(Ui.rotulo(this, nivel == 4 ? "Escola de Atenas · nível 4"
                : nivel == 3 ? "Labirinto dos Sofistas · nível 3" : "Ágora · nível 2",
                R.color.texto_suave));
        TextView titulo = Ui.titulo(this, 26, "Duelo em rede");
        titulo.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 6));
        corpo.addView(titulo);
        TextView rede = Ui.texto(this, 14, R.color.texto_suave);
        rede.setText("Todos os celulares no mesmo Wi-Fi: o roteamento de um dos celulares, o roteador da turma "
                + "ou o Wi-Fi da escola. Não gasta internet.");
        rede.setPadding(0, 0, 0, Ui.dp(this, 12));
        corpo.addView(rede);

        // criar
        LinearLayout criar = Ui.cartao(this, R.color.cartao, R.color.borda, 0);
        criar.addView(Ui.rotulo(this, "Criar o duelo neste celular", R.color.laranja));
        TextView quem = Ui.texto(this, 15, R.color.texto);
        quem.setText(nome(EXTRA_NOME1, "Dupla 1") + " × " + nome(EXTRA_NOME2, "Dupla 2"));
        quem.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 8));
        criar.addView(quem);
        LinearLayout modos = new LinearLayout(this);
        modos.setBaselineAligned(false);
        dois = Ui.botao(this, "2 celulares", false);
        quatro = Ui.botao(this, "4 celulares", false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
        lp.rightMargin = Ui.dp(this, 10);
        modos.addView(dois, lp);
        modos.addView(quatro, new LinearLayout.LayoutParams(0, -2, 1));
        criar.addView(modos);
        TextView explica = Ui.texto(this, 13, R.color.texto_suave);
        explica.setText("2 celulares: um por dupla. 4 celulares: um por aluno; a dupla só confirma quando os "
                + "dois marcam a mesma resposta.");
        explica.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 8));
        criar.addView(explica);
        Button criarB = Ui.botao(this, "Criar o duelo", true);
        criar.addView(criarB);
        corpo.addView(criar);
        dois.setOnClickListener(v -> modo(2));
        quatro.setOnClickListener(v -> modo(4));
        modo(2);
        criarB.setOnClickListener(v -> startActivity(new Intent(this, nivel == 4 ? RpgRedeActivity.class : PartidaActivity.class)
                .putExtra(DueloActivity.EXTRA_NIVEL, nivel)
                .putExtra(PartidaActivity.EXTRA_ANFITRIAO, true)
                .putExtra(PartidaActivity.EXTRA_ASSENTOS, assentos)
                .putExtra(PartidaActivity.EXTRA_NOME1, nome(EXTRA_NOME1, "Dupla 1"))
                .putExtra(PartidaActivity.EXTRA_NOME2, nome(EXTRA_NOME2, "Dupla 2"))));

        // entrar
        LinearLayout entrar = Ui.cartao(this, R.color.cartao, R.color.borda, 0);
        entrar.addView(Ui.rotulo(this, "Entrar num duelo", R.color.azul));
        procurando = Ui.texto(this, 14, R.color.texto_suave);
        procurando.setText("Procurando duelos nesta rede…");
        procurando.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 6));
        entrar.addView(procurando);
        achados = new LinearLayout(this);
        achados.setOrientation(LinearLayout.VERTICAL);
        entrar.addView(achados);
        Button digitar = Ui.botao(this, "Digitar o endereço", false);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(-1, -2);
        lp2.topMargin = Ui.dp(this, 8);
        entrar.addView(digitar, lp2);
        digitar.setOnClickListener(v -> digitar());
        corpo.addView(entrar);

        busca = new Rede.Busca(this, a -> achou(a.nome, a.host));
    }

    private String nome(String extra, String padrao) {
        String s = getIntent().getStringExtra(extra);
        return s == null || s.isEmpty() ? padrao : s;
    }

    private void modo(int n) {
        assentos = n;
        dois.setAlpha(n == 2 ? 1f : 0.45f);
        quatro.setAlpha(n == 4 ? 1f : 0.45f);
        dois.setTextColor(getColor(n == 2 ? R.color.laranja : R.color.texto));
        quatro.setTextColor(getColor(n == 4 ? R.color.laranja : R.color.texto));
    }

    @Override
    protected void onResume() {
        super.onResume();
        achados.removeAllViews();
        vistos.clear();
        // no roteamento, quem roteia é o "portão" da rede: costuma ser o celular que criou o duelo
        String portao = Rede.portao(this);
        if (portao != null && !Rede.enderecos().contains(portao)) achou("Celular do roteamento (ou roteador)", portao);
        busca.comecar();
    }

    @Override
    protected void onPause() {
        busca.parar();
        super.onPause();
    }

    private void achou(String nome, String host) {
        if (!vistos.add(host) || Rede.enderecos().contains(host)) return;
        procurando.setText("Toque no duelo para entrar:");
        LinearLayout l = Ui.cartao(this, R.color.cartao_claro, R.color.borda, 1);
        l.addView(Ui.titulo(this, 16, nome));
        TextView h = Ui.texto(this, 13, R.color.texto_suave);
        h.setText(host);
        l.addView(h);
        l.setOnClickListener(v -> entrarEm(host));
        achados.addView(l);
    }

    private void digitar() {
        EditText e = new EditText(this);
        e.setInputType(InputType.TYPE_CLASS_PHONE);
        e.setHint("ex.: 192.168.43.1");
        String portao = Rede.portao(this);
        if (portao != null) e.setText(portao);
        LinearLayout l = new LinearLayout(this);
        int p = Ui.dp(this, 22);
        l.setPadding(p, Ui.dp(this, 8), p, 0);
        l.addView(e, new LinearLayout.LayoutParams(-1, -2));
        Ui.dialogo(this).setTitle("Endereço do celular que criou o duelo").setView(l)
                .setPositiveButton("Entrar", (d, w) -> {
                    String h = e.getText().toString().trim();
                    if (!h.isEmpty()) entrarEm(h);
                })
                .setNegativeButton("Cancelar", null).show();
    }

    private void entrarEm(String host) {
        startActivity(new Intent(this, nivel == 4 ? RpgRedeActivity.class : PartidaActivity.class)
                .putExtra(PartidaActivity.EXTRA_HOST, host)
                .putExtra(DueloActivity.EXTRA_NIVEL, nivel));
    }
}
