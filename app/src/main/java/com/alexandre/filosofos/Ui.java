package com.alexandre.filosofos;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Html;
import android.text.Spanned;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Miudezas de interface no visual do mockup: cartões, rótulos, botões, barras e a marcação de texto. */
final class Ui {
    private Ui() {
    }

    static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                c.getResources().getDisplayMetrics()));
    }

    static GradientDrawable caixa(Context c, int corFundo, int corBorda, float larguraBordaDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(c.getColor(corFundo));
        g.setCornerRadius(dp(c, 12));
        if (larguraBordaDp > 0) g.setStroke(dp(c, larguraBordaDp), c.getColor(corBorda));
        return g;
    }

    static TextView texto(Context c, float sp, int cor) {
        TextView t = new TextView(c);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(c.getColor(cor));
        t.setLineSpacing(0, 1.15f);
        return t;
    }

    static TextView titulo(Context c, float sp, String s) {
        TextView t = texto(c, sp, R.color.texto);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setText(s);
        return t;
    }

    /** Rótulo pequeno em maiúsculas, como "TÍTULO ATUAL" e "PISTA" no mockup. */
    static TextView rotulo(Context c, String s, int cor) {
        TextView t = texto(c, 12, cor);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setLetterSpacing(0.06f);
        t.setText(s.toUpperCase());
        return t;
    }

    /** Cartão vertical com cantos arredondados e margem embaixo. */
    static LinearLayout cartao(Context c, int corFundo, int corBorda, float borda) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setBackground(caixa(c, corFundo, corBorda, borda));
        int p = dp(c, 14);
        l.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(c, 10);
        l.setLayoutParams(lp);
        return l;
    }

    /** Botão grande: laranja (principal) ou azul-noite (secundário). */
    static Button botao(Context c, String s, boolean principal) {
        Button b = new Button(c, null, android.R.attr.borderlessButtonStyle);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextColor(c.getColor(principal ? R.color.laranja_texto : R.color.texto));
        b.setBackground(caixa(c, principal ? R.color.laranja : R.color.cartao_claro, R.color.borda, 0));
        b.setMinHeight(dp(c, 50));
        // com a fonte do sistema aumentada, encolhe o texto em vez de quebrar a linha
        b.setMaxLines(1);
        b.setAutoSizeTextTypeUniformWithConfiguration(11, 16, 1, TypedValue.COMPLEX_UNIT_SP);
        b.setPadding(dp(c, 10), 0, dp(c, 10), 0);
        return b;
    }

    /** Barra de progresso fina e arredondada, de 0 a 1. */
    static View barra(Context c, float fracao, int cor) {
        LinearLayout trilho = new LinearLayout(c);
        trilho.setBackground(caixa(c, R.color.trilho, R.color.trilho, 0));
        float f = Math.max(0f, Math.min(1f, fracao));
        if (f > 0) {
            View cheio = new View(c);
            cheio.setBackground(caixa(c, cor, cor, 0));
            trilho.addView(cheio, new LinearLayout.LayoutParams(0, -1, f));
        }
        if (f < 1) trilho.addView(new View(c), new LinearLayout.LayoutParams(0, -1, 1 - f));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(c, 7));
        lp.topMargin = dp(c, 8);
        trilho.setLayoutParams(lp);
        return trilho;
    }

    /** Linha com texto à esquerda e outro à direita. */
    static LinearLayout linha(Context c, View esquerda, View direita) {
        LinearLayout l = new LinearLayout(c);
        l.setGravity(Gravity.CENTER_VERTICAL);
        l.addView(esquerda, new LinearLayout.LayoutParams(0, -2, 1));
        if (direita != null) l.addView(direita);
        return l;
    }

    /** Desde o Android 15 a tela vai até as bordas: afasta o conteúdo das barras do sistema. */
    static void respeitarBarras(View raiz) {
        raiz.setOnApplyWindowInsetsListener((v, ins) -> {
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets i = ins.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.ime());
                v.setPadding(i.left, i.top, i.right, i.bottom);
            } else {
                v.setPadding(ins.getSystemWindowInsetLeft(), ins.getSystemWindowInsetTop(),
                        ins.getSystemWindowInsetRight(), ins.getSystemWindowInsetBottom());
            }
            return ins;
        });
    }

    static AlertDialog.Builder dialogo(Activity a) {
        return new AlertDialog.Builder(a, R.style.Dialogo);
    }

    /**
     * Marcação aceita nos textos das questões: **negrito**, *itálico*, quebras de linha e
     * linhas começadas por "- " viram marcadores.
     */
    static Spanned marcacao(String s) {
        return Html.fromHtml(html(s), Html.FROM_HTML_MODE_LEGACY);
    }

    /** A parte de {@link #marcacao} que não depende do Android, para os testes. */
    static String html(String s) {
        StringBuilder html = new StringBuilder();
        String[] linhas = s.split("\n", -1);
        for (int i = 0; i < linhas.length; i++) {
            String l = linhas[i];
            if (l.startsWith("- ") || l.startsWith("* ")) l = "• " + l.substring(2);
            l = l.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
            l = l.replaceAll("\\*\\*(.+?)\\*\\*", "<b>$1</b>");
            l = l.replaceAll("(?<![\\p{L}\\d*])\\*(?![\\s*])([^*]+?)(?<!\\s)\\*(?![\\p{L}\\d*])", "<i>$1</i>");
            if (i > 0) html.append("<br>");
            html.append(l);
        }
        return html.toString();
    }
}
