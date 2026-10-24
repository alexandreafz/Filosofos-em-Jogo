package com.alexandre.filosofos;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Um filósofo do RPG na tela: disco na cor da escola com a inicial, nome, escola e época, e os poderes. */
final class PersonagemView {
    private PersonagemView() {
    }

    static LinearLayout criar(Context c, Personagem p, boolean completo, boolean selecionado) {
        LinearLayout cartao = Ui.cartao(c, selecionado ? R.color.selecionada_fundo : R.color.cartao,
                selecionado ? R.color.laranja : R.color.borda, selecionado ? 2 : 1);
        LinearLayout topo = new LinearLayout(c);
        topo.setGravity(Gravity.CENTER_VERTICAL);
        topo.addView(disco(c, p, completo ? 46 : 40));
        LinearLayout nomes = new LinearLayout(c);
        nomes.setOrientation(LinearLayout.VERTICAL);
        nomes.addView(Ui.titulo(c, 18, p.nome));
        TextView escola = Ui.rotulo(c, p.escola + " · " + p.epoca, R.color.texto_suave);
        escola.setTextColor(cor(p));
        nomes.addView(escola);
        topo.addView(nomes, new LinearLayout.LayoutParams(0, -2, 1));
        cartao.addView(topo);
        if (completo) {
            TextView r = Ui.texto(c, 14, R.color.texto_suave);
            r.setText(p.resumo);
            r.setPadding(0, Ui.dp(c, 8), 0, Ui.dp(c, 4));
            cartao.addView(r);
            TextView poderes = Ui.texto(c, 14, R.color.texto);
            poderes.setText(Ui.marcacao("**Especial: " + p.especial + ".** " + p.especialDesc + "\n**Habilidade: "
                    + p.habilidade + ".** " + p.habilidadeDesc));
            cartao.addView(poderes);
        }
        return cartao;
    }

    /** O disco com a inicial do filósofo, na cor da escola. */
    static TextView disco(Context c, Personagem p, float dp) {
        TextView inicial = Ui.titulo(c, dp * 0.45f, p.nome.substring(0, 1));
        inicial.setTextColor(0xFF141A33);
        inicial.setGravity(Gravity.CENTER);
        inicial.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable disco = new GradientDrawable();
        disco.setShape(GradientDrawable.OVAL);
        disco.setColor(cor(p));
        inicial.setBackground(disco);
        int lado = Ui.dp(c, dp);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(lado, lado);
        lp.rightMargin = Ui.dp(c, 12);
        inicial.setLayoutParams(lp);
        return inicial;
    }

    static int cor(Personagem p) {
        try {
            return Color.parseColor(p.cor);
        } catch (IllegalArgumentException e) {
            return 0xFFA3ABD1;
        }
    }
}
