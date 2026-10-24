package com.alexandre.filosofos;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Uma carta do baralho na tela: disco na cor da corrente (ou da categoria da falácia), com a inicial
 * do filósofo ou o ícone da falácia; o nome, a corrente (categoria) e a tese (definição).
 */
final class CartaView {
    private CartaView() {
    }

    /** completa = com o resumo (na lista do baralho e na mesa); senão, só filósofo e tese (na mão). */
    static LinearLayout criar(Context c, Baralho.Carta carta, boolean completa, boolean selecionada) {
        LinearLayout cartao = Ui.cartao(c, selecionada ? R.color.selecionada_fundo : R.color.cartao,
                selecionada ? R.color.laranja : R.color.borda, selecionada ? 2 : 1);
        int cor = cor(carta);

        LinearLayout topo = new LinearLayout(c);
        topo.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable disco = new GradientDrawable();
        disco.setShape(GradientDrawable.OVAL);
        disco.setColor(cor);
        int lado = Ui.dp(c, completa ? 48 : 42);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(lado, lado);
        lp.rightMargin = Ui.dp(c, 12);
        // falácia com ícone próprio (ferramentas/labirinto/icones.py); senão, a inicial do nome
        int icone = c.getResources().getIdentifier("falacia_" + carta.id.replace('-', '_'), "drawable",
                c.getPackageName());
        if (icone != 0) {
            android.widget.FrameLayout f = new android.widget.FrameLayout(c);
            f.setBackground(disco);
            android.widget.ImageView img = new android.widget.ImageView(c);
            img.setImageResource(icone);
            img.setColorFilter(0xFF141A33, android.graphics.PorterDuff.Mode.SRC_IN);
            int s = Math.round(lado * 0.72f);
            f.addView(img, new android.widget.FrameLayout.LayoutParams(s, s, Gravity.CENTER));
            topo.addView(f, lp);
        } else {
            TextView inicial = Ui.titulo(c, 20, carta.filosofo.substring(0, 1));
            inicial.setTextColor(0xFF141A33);
            inicial.setGravity(Gravity.CENTER);
            inicial.setBackground(disco);
            topo.addView(inicial, lp);
        }

        LinearLayout nomes = new LinearLayout(c);
        nomes.setOrientation(LinearLayout.VERTICAL);
        nomes.addView(Ui.titulo(c, 18, carta.filosofo));
        TextView corrente = Ui.rotulo(c, carta.corrente, R.color.texto_suave);
        corrente.setTextColor(cor);
        nomes.addView(corrente);
        topo.addView(nomes, new LinearLayout.LayoutParams(0, -2, 1));
        cartao.addView(topo);

        TextView tese = Ui.texto(c, completa ? 17 : 16, R.color.texto);
        tese.setTypeface(Typeface.create(Typeface.SERIF, Typeface.ITALIC));
        tese.setText(icone != 0 ? carta.tese : "“" + carta.tese + "”");
        tese.setPadding(0, Ui.dp(c, 10), 0, 0);
        cartao.addView(tese);

        if (completa) {
            TextView resumo = Ui.texto(c, 14, R.color.texto_suave);
            resumo.setText(carta.resumo);
            resumo.setPadding(0, Ui.dp(c, 8), 0, 0);
            cartao.addView(resumo);
        }
        return cartao;
    }

    static int cor(Baralho.Carta carta) {
        try {
            return Color.parseColor(carta.cor);
        } catch (IllegalArgumentException e) {
            return 0xFFA3ABD1;
        }
    }
}
