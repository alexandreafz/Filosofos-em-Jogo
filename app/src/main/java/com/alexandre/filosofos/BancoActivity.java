package com.alexandre.filosofos;

import android.app.Activity;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** O banco da turma numa trilha: questões validadas por conceito; tocar mostra o gabarito comentado. */
public class BancoActivity extends Activity {

    private Dados dados;
    private Config.Trilha trilha;

    @Override
    protected void onCreate(Bundle salvo) {
        super.onCreate(salvo);
        dados = new Dados(this);
        dados.carregar();
        trilha = dados.config.trilha(getIntent().getStringExtra(JogoActivity.EXTRA_TRILHA));
        if (trilha == null) {
            finish();
            return;
        }

        int m = Ui.dp(this, 16);
        LinearLayout raiz = new LinearLayout(this);
        raiz.setOrientation(LinearLayout.VERTICAL);
        Ui.respeitarBarras(raiz);
        ScrollView rolagem = new ScrollView(this);
        LinearLayout corpo = new LinearLayout(this);
        corpo.setOrientation(LinearLayout.VERTICAL);
        corpo.setPadding(m, m, m, m);
        rolagem.addView(corpo);
        raiz.addView(rolagem, new LinearLayout.LayoutParams(-1, 0, 1));

        corpo.addView(Ui.rotulo(this, "Banco da turma · " + trilha.subtitulo, R.color.texto_suave));
        TextView t = Ui.titulo(this, 26, trilha.nome);
        t.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 4));
        corpo.addView(t);

        List<Questao> qs = dados.questoes(trilha.nome);
        TextView info = Ui.texto(this, 14, R.color.texto_suave);
        info.setText(qs.size() + (qs.size() == 1 ? " questão validada" : " questões validadas")
                + " pelo professor. Toque numa questão para ver o gabarito comentado.");
        info.setPadding(0, 0, 0, Ui.dp(this, 12));
        corpo.addView(info);

        // por conceito, na ordem da Config; os que não estão na lista vão no fim
        Map<String, List<Questao>> grupos = new LinkedHashMap<>();
        for (Config.Conceito c : trilha.conceitos) grupos.put(c.nome, new ArrayList<>());
        for (Questao q : qs) {
            String chave = q.conceito;
            for (String k : grupos.keySet()) if (k.equalsIgnoreCase(q.conceito)) chave = k;
            grupos.computeIfAbsent(chave, k -> new ArrayList<>()).add(q);
        }
        for (Map.Entry<String, List<Questao>> g : grupos.entrySet()) {
            TextView nome = Ui.rotulo(this, (g.getKey().isEmpty() ? "Sem conceito" : g.getKey())
                    + " · " + g.getValue().size(), g.getValue().isEmpty() ? R.color.texto_suave : R.color.laranja);
            nome.setPadding(0, Ui.dp(this, 10), 0, Ui.dp(this, 8));
            corpo.addView(nome);
            if (g.getValue().isEmpty()) {
                TextView vazio = Ui.texto(this, 14, R.color.texto_suave);
                vazio.setText("Nenhuma questão ainda: espaço para a sua dupla!");
                vazio.setPadding(0, 0, 0, Ui.dp(this, 6));
                corpo.addView(vazio);
            }
            for (Questao q : g.getValue()) corpo.addView(cartao(q));
        }

        LinearLayout barra = new LinearLayout(this);
        barra.setPadding(m, Ui.dp(this, 8), m, m);
        Button criar = Ui.botao(this, "Criar questão", true);
        criar.setOnClickListener(v -> {
            if (!dados.config.temFormQuestoes()) {
                Ui.dialogo(this).setMessage("No modo exemplo não há formulário. Configure a planilha da turma "
                        + "no menu ⋮ da tela inicial.").setPositiveButton("OK", null).show();
                return;
            }
            MainActivity.abrirLink(this, dados.config.linkCriarQuestao(dados.turma(), dados.numeroDupla(),
                    trilha.nome, null));
        });
        barra.addView(criar, new LinearLayout.LayoutParams(-1, -2));
        raiz.addView(barra);
        setContentView(raiz);
    }

    private LinearLayout cartao(Questao q) {
        LinearLayout c = Ui.cartao(this, R.color.cartao, R.color.borda, 0);
        TextView meta = Ui.texto(this, 12, R.color.texto_suave);
        meta.setText("Nível " + q.nivel + (q.autor.isEmpty() ? "" : " · " + q.autor) + " · " + q.id);
        c.addView(meta);
        TextView enun = Ui.texto(this, 16, R.color.texto);
        enun.setText(Ui.marcacao(q.enunciado));
        enun.setPadding(0, Ui.dp(this, 4), 0, 0);
        c.addView(enun);

        LinearLayout detalhe = new LinearLayout(this);
        detalhe.setOrientation(LinearLayout.VERTICAL);
        detalhe.setVisibility(android.view.View.GONE);
        for (int i = 0; i < q.alternativas.size(); i++) {
            TextView a = Ui.texto(this, 15, i == q.correta ? R.color.certa_borda : R.color.texto);
            String com = q.comentario(i);
            a.setText(Ui.marcacao("**" + Questao.letra(i) + (i == q.correta ? " ✔" : "") + ".** "
                    + q.alternativas.get(i) + (com.isEmpty() ? "" : "\n" + com)));
            a.setPadding(0, Ui.dp(this, 10), 0, 0);
            if (i == q.correta) a.setTypeface(Typeface.DEFAULT);
            detalhe.addView(a);
        }
        if (!q.pista.isEmpty()) {
            TextView p = Ui.texto(this, 14, R.color.azul);
            p.setText(Ui.marcacao("**Pista:** " + q.pista));
            p.setPadding(0, Ui.dp(this, 10), 0, 0);
            detalhe.addView(p);
        }
        c.addView(detalhe);
        c.setOnClickListener(v -> detalhe.setVisibility(
                detalhe.getVisibility() == android.view.View.VISIBLE ? android.view.View.GONE : android.view.View.VISIBLE));
        return c;
    }
}
