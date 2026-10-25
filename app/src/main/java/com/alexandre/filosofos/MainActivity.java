package com.alexandre.filosofos;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Tela inicial da dupla: título atual, trilhas, a Ágora (nível 2) e o botão Jogar; o resto fica no menu ⋮. */
public class MainActivity extends Activity {

    private Dados dados;
    private LinearLayout corpo, barra;
    /** a linha de status no fim da tela (atualizada sozinha, sem redesenhar a tela inteira) */
    private TextView status;
    private String statusRede = "";
    private boolean baixando, perguntandoDupla;
    /** baixa de novo ao voltar para a tela se a última atualização for mais velha que isto */
    private static final long VALIDADE = 10 * 60 * 1000;

    @Override
    protected void onCreate(Bundle salvo) {
        super.onCreate(salvo);
        dados = new Dados(this);

        LinearLayout raiz = new LinearLayout(this);
        raiz.setOrientation(LinearLayout.VERTICAL);
        Ui.respeitarBarras(raiz);

        ScrollView rolagem = new ScrollView(this);
        corpo = new LinearLayout(this);
        corpo.setOrientation(LinearLayout.VERTICAL);
        int m = Ui.dp(this, 16);
        corpo.setPadding(m, m, m, m);
        rolagem.addView(corpo);
        raiz.addView(rolagem, new LinearLayout.LayoutParams(-1, 0, 1));

        barra = new LinearLayout(this);
        barra.setPadding(m, Ui.dp(this, 8), m, m);
        Button jogar = Ui.botao(this, "Jogar", true);
        barra.addView(jogar, new LinearLayout.LayoutParams(-1, -2));
        raiz.addView(barra);
        jogar.setOnClickListener(v -> abrir(JogoActivity.class));

        setContentView(raiz);
        dados.carregar();
    }

    @Override
    protected void onResume() {
        super.onResume();
        dados.carregar();
        montar();
        if (!dados.exemplo() && System.currentTimeMillis() - dados.atualizadoEm > VALIDADE) atualizar(false);
    }

    /** Sem dupla escolhida, ou com uma turma que não existe mais na planilha: pergunta. */
    private void conferirDupla() {
        Config cfg = dados.config;
        boolean turmaInvalida = !cfg.turmas.isEmpty() && !cfg.turmas.contains(dados.turma());
        if (!perguntandoDupla && !cfg.trilhas.isEmpty() && (dados.numeroDupla() == 0 || turmaInvalida)) {
            escolherDupla(false);
        }
    }

    // ---------------------------------------------------------------- tela

    private void montar() {
        corpo.removeAllViews();
        if (dados.desativado()) {
            barra.setVisibility(View.GONE);
            telaDesativada();
            return;
        }
        barra.setVisibility(View.VISIBLE);
        Config cfg = dados.config;
        Dupla dupla = dados.dupla();

        TextView menu = Ui.titulo(this, 22, "⋮");
        menu.setTextColor(getColor(R.color.texto_suave));
        menu.setPadding(Ui.dp(this, 16), 0, Ui.dp(this, 4), 0);
        menu.setOnClickListener(this::menu);
        String quem = dupla.numero == 0 ? "Escolha a dupla"
                : dupla.nome() + (dupla.turma.isEmpty() ? "" : " · " + dupla.turma);
        TextView cab = Ui.rotulo(this, quem + " · Revisão cooperativa", R.color.texto_suave);
        cab.setOnClickListener(v -> escolherDupla(true));
        corpo.addView(Ui.linha(this, cab, menu));

        TextView titulo = Ui.titulo(this, 28, "Filósofos em Jogo");
        titulo.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 14));
        corpo.addView(titulo);

        if (cfg.trilhas.isEmpty()) {
            TextView t = Ui.texto(this, 16, R.color.texto_suave);
            t.setText(baixando ? "Baixando o banco de questões…"
                    : "Ainda não há banco de questões neste celular. Conecte à internet e toque em ⋮ › Atualizar agora.");
            corpo.addView(t);
            mostrarStatus();
            return;
        }

        corpo.addView(cartaoTitulo(cfg, dupla));

        TextView escolha = Ui.rotulo(this, "Escolha uma trilha", R.color.texto_suave);
        escolha.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 8));
        corpo.addView(escolha);

        String sel = trilhaSelecionada();
        for (Config.Trilha t : cfg.trilhas) corpo.addView(cartaoTrilha(cfg, dupla, t, t.nome.equals(sel)));
        corpo.addView(cartaoAgora(cfg, dupla));
        corpo.addView(cartaoLabirinto(cfg, dupla));
        corpo.addView(cartaoEscola(cfg, dupla));
        mostrarStatus();
        conferirDupla();
    }

    private View cartaoTitulo(Config cfg, Dupla dupla) {
        LinearLayout cartao = Ui.cartao(this, R.color.cartao, R.color.borda, 0);
        cartao.setOrientation(LinearLayout.HORIZONTAL);
        cartao.setOnClickListener(v -> mostrarInsignias());
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.addView(Ui.rotulo(this, "Título atual", R.color.laranja));
        // o título é o da trilha com mais pontos
        Config.Trilha melhor = null;
        for (Config.Trilha t : cfg.trilhas) {
            if (melhor == null || dupla.pontos(t.nome) > dupla.pontos(melhor.nome)) melhor = t;
        }
        int pts = melhor == null ? 0 : dupla.pontos(melhor.nome);
        Config.Patente pat = cfg.patente(pts);
        Config.Patente prox = cfg.proxima(pts);
        boolean coruja = Insignia.coruja(cfg, dupla);
        TextView nome = Ui.titulo(this, 22, coruja ? "Coruja de Minerva"
                : pat == null ? "Iniciante" : pat.nome + " em " + melhor.nome);
        nome.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 2));
        c.addView(nome);
        TextView falta = Ui.texto(this, 14, R.color.texto_suave);
        if (coruja) {
            falta.setText("Mestre em todas as trilhas · insígnia máxima");
        } else if (pat == null) {
            falta.setText("Jogue uma trilha para conquistar o primeiro título.");
        } else if (prox != null) {
            falta.setText(pts + " de " + prox.minimo + " pontos para " + prox.nome + " em " + melhor.nome);
        } else {
            falta.setText(pts + " pontos · patente máxima");
        }
        c.addView(falta);
        c.addView(Ui.barra(this, prox == null ? (pat == null ? 0 : 1) : pts / (float) prox.minimo, R.color.laranja));
        if (!coruja && pat != null && cfg.trilhas.size() > 1) {
            TextView rumo = Ui.texto(this, 12, R.color.texto_suave);
            rumo.setText("Coruja de Minerva: Mestre em " + Insignia.trilhasMestre(cfg, dupla) + " de "
                    + cfg.trilhas.size() + " trilhas");
            rumo.setPadding(0, Ui.dp(this, 6), 0, 0);
            c.addView(rumo);
        }

        int tipo = coruja ? Insignia.CORUJA : Insignia.daPatente(cfg, pat);
        View ins = Insignia.criar(this, Math.max(tipo, Insignia.CURIOSO), 62, tipo >= 0);
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) ins.getLayoutParams();
        lp.rightMargin = Ui.dp(this, 14);
        lp.gravity = android.view.Gravity.CENTER_VERTICAL;
        cartao.addView(ins);
        cartao.addView(c, new LinearLayout.LayoutParams(0, -2, 1));
        return cartao;
    }

    /** O nível 2: a Ágora, com cadeado até a dupla ser Mestre em todas as trilhas. */
    private View cartaoAgora(Config cfg, Dupla dupla) {
        boolean livre = Insignia.agora(cfg, dupla);
        LinearLayout cartao = Ui.cartao(this, livre ? R.color.cartao_claro : R.color.cartao,
                livre ? R.color.laranja : R.color.borda, livre ? 2 : 0);
        cartao.setOrientation(LinearLayout.HORIZONTAL);
        ((LinearLayout.LayoutParams) cartao.getLayoutParams()).topMargin = Ui.dp(this, 8);
        View ins = Insignia.criar(this, Insignia.AGORA, 52, livre);
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) ins.getLayoutParams();
        lp.rightMargin = Ui.dp(this, 14);
        lp.gravity = android.view.Gravity.CENTER_VERTICAL;
        cartao.addView(ins);
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.addView(Ui.rotulo(this, "Nível 2", livre ? R.color.laranja : R.color.texto_suave));
        c.addView(Ui.titulo(this, 18, livre ? "Entrar na Ágora" : "Ágora"));
        TextView t = Ui.texto(this, 14, R.color.texto_suave);
        t.setText(livre ? "Duelo de ideias: a dupla defende a tese de um filósofo contra outra dupla."
                : "Liberada quando a dupla for Mestre em todas as trilhas: " + Insignia.trilhasMestre(cfg, dupla)
                + " de " + cfg.trilhas.size() + ".");
        c.addView(t);
        cartao.addView(c, new LinearLayout.LayoutParams(0, -2, 1));
        cartao.setOnClickListener(v -> {
            if (livre) {
                startActivity(new Intent(this, AgoraActivity.class).putExtra(AgoraActivity.EXTRA_DUPLA,
                        dupla.numero == 0 ? "" : dupla.nome() + (dupla.turma.isEmpty() ? "" : " · " + dupla.turma)));
            } else {
                mostrarInsignias();
            }
        });
        return cartao;
    }

    /** O nível 3: o Labirinto dos Sofistas, com cadeado até a dupla concluir duelos na Ágora. */
    private View cartaoLabirinto(Config cfg, Dupla dupla) {
        boolean livre = Insignia.labirinto(cfg, dupla);
        LinearLayout cartao = Ui.cartao(this, livre ? R.color.cartao_claro : R.color.cartao,
                livre ? R.color.laranja : R.color.borda, livre ? 2 : 0);
        cartao.setOrientation(LinearLayout.HORIZONTAL);
        View ins = Insignia.criar(this, Insignia.LABIRINTO, 52, livre);
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) ins.getLayoutParams();
        lp.rightMargin = Ui.dp(this, 14);
        lp.gravity = android.view.Gravity.CENTER_VERTICAL;
        cartao.addView(ins);
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.addView(Ui.rotulo(this, "Nível 3", livre ? R.color.laranja : R.color.texto_suave));
        c.addView(Ui.titulo(this, 18, livre ? "Entrar no Labirinto dos Sofistas" : "Labirinto dos Sofistas"));
        TextView t = Ui.texto(this, 14, R.color.texto_suave);
        t.setText(livre ? "Duelo de falácias: escondam um truque num argumento e desmascarem o da outra dupla."
                : !Insignia.agora(cfg, dupla) ? "Liberado depois da Ágora (nível 2)."
                : "Liberado depois de concluir " + cfg.duelosNivel3 + " duelos na Ágora: "
                + Math.min(dupla.duelosAgora, cfg.duelosNivel3) + " de " + cfg.duelosNivel3 + ".");
        c.addView(t);
        cartao.addView(c, new LinearLayout.LayoutParams(0, -2, 1));
        cartao.setOnClickListener(v -> {
            if (livre) {
                startActivity(new Intent(this, AgoraActivity.class).putExtra(DueloActivity.EXTRA_NIVEL, 3)
                        .putExtra(AgoraActivity.EXTRA_DUPLA, dupla.numero == 0 ? ""
                                : dupla.nome() + (dupla.turma.isEmpty() ? "" : " · " + dupla.turma)));
            } else {
                mostrarInsignias();
            }
        });
        return cartao;
    }

    /** O nível 4: a Escola de Atenas (o RPG), com cadeado até a dupla concluir duelos no Labirinto. */
    private View cartaoEscola(Config cfg, Dupla dupla) {
        boolean livre = Insignia.escola(cfg, dupla);
        LinearLayout cartao = Ui.cartao(this, livre ? R.color.cartao_claro : R.color.cartao,
                livre ? R.color.laranja : R.color.borda, livre ? 2 : 0);
        cartao.setOrientation(LinearLayout.HORIZONTAL);
        View ins = Insignia.criar(this, Insignia.ESCOLA, 52, livre);
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) ins.getLayoutParams();
        lp.rightMargin = Ui.dp(this, 14);
        lp.gravity = android.view.Gravity.CENTER_VERTICAL;
        cartao.addView(ins);
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.addView(Ui.rotulo(this, "Nível 4", livre ? R.color.laranja : R.color.texto_suave));
        c.addView(Ui.titulo(this, 18, livre ? "Entrar na Escola de Atenas" : "Escola de Atenas"));
        TextView t = Ui.texto(this, 14, R.color.texto_suave);
        t.setText(livre ? "RPG: batalhas por turnos em que cada filósofo luta com os poderes da própria teoria."
                : !Insignia.labirinto(cfg, dupla) ? "Liberada depois do Labirinto dos Sofistas (nível 3)."
                : "Liberada depois de concluir " + cfg.duelosNivel4 + " duelos no Labirinto: "
                + Math.min(dupla.duelosLabirinto, cfg.duelosNivel4) + " de " + cfg.duelosNivel4 + ".");
        c.addView(t);
        cartao.addView(c, new LinearLayout.LayoutParams(0, -2, 1));
        cartao.setOnClickListener(v -> {
            if (livre) startActivity(new Intent(this, RpgActivity.class));
            else mostrarInsignias();
        });
        return cartao;
    }

    private View cartaoTrilha(Config cfg, Dupla dupla, Config.Trilha t, boolean selecionada) {
        LinearLayout c = Ui.cartao(this, R.color.cartao,
                selecionada ? R.color.laranja : R.color.borda, selecionada ? 2 : 0);
        int pts = dupla.pontos(t.nome);
        Config.Patente pat = cfg.patente(pts);
        Config.Patente prox = cfg.proxima(pts);
        TextView patente = Ui.texto(this, 13, R.color.azul);
        patente.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        patente.setText(pat == null ? "Nova trilha" : pat.nome);
        LinearLayout direita = new LinearLayout(this);
        direita.setGravity(android.view.Gravity.CENTER_VERTICAL);
        if (pat != null) {
            View ins = Insignia.criar(this, Insignia.daPatente(cfg, pat), 26, true);
            ((LinearLayout.LayoutParams) ins.getLayoutParams()).rightMargin = Ui.dp(this, 6);
            direita.addView(ins);
        }
        direita.addView(patente);
        c.addView(Ui.linha(this, Ui.titulo(this, 18, t.nome), direita));

        int n = dados.questoes(t.nome).size();
        TextView sub = Ui.texto(this, 14, R.color.texto_suave);
        sub.setText(t.subtitulo + (t.subtitulo.isEmpty() ? "" : " · ") + n + (n == 1 ? " questão" : " questões")
                + (pts > 0 ? " · " + pts + " pts" : ""));
        c.addView(sub);
        c.addView(Ui.barra(this, prox == null ? 1 : pts / (float) prox.minimo, R.color.azul));
        c.setOnClickListener(v -> {
            dados.escolherTrilha(t.nome);
            montar();
        });
        c.setOnLongClickListener(v -> {
            dados.escolherTrilha(t.nome);
            abrir(JogoActivity.class);
            return true;
        });
        return c;
    }

    private void mostrarStatus() {
        TextView s = Ui.texto(this, 13, R.color.texto_suave);
        s.setText(textoStatus());
        s.setPadding(0, Ui.dp(this, 8), 0, 0);
        corpo.addView(s);
        status = s;
    }

    /** Atualiza só a linha de status; se a tela não tem uma (ainda sem banco), redesenha. */
    private void atualizarStatus() {
        if (status != null && status.getParent() != null && !dados.config.trilhas.isEmpty()) status.setText(textoStatus());
        else montar();
    }

    private String textoStatus() {
        StringBuilder b = new StringBuilder();
        if (dados.exemplo()) {
            b.append("Modo exemplo: questões de demonstração que vêm no app. "
                    + "Para usar o banco da turma, toque em ⋮ › Configurar planilha.");
        } else if (dados.atualizadoEm > 0) {
            b.append(dados.banco.size()).append(" questões validadas · atualizado em ")
                    .append(new SimpleDateFormat("dd/MM HH:mm", Locale.ROOT).format(new Date(dados.atualizadoEm)));
        }
        if (baixando) b.append(b.length() > 0 ? "\n" : "").append("Atualizando…");
        else if (!statusRede.isEmpty()) b.append(b.length() > 0 ? "\n" : "").append(statusRede);
        int pend = dados.exemplo() ? 0 : dados.pendentes();
        if (pend > 0) b.append("\n").append(pend).append(pend == 1 ? " resultado" : " resultados")
                .append(" esperando internet para ir ao professor.");
        return b.toString();
    }

    private String trilhaSelecionada() {
        String t = dados.trilhaEscolhida();
        if (dados.config.trilha(t) != null) return dados.config.trilha(t).nome;
        return dados.config.trilhas.isEmpty() ? "" : dados.config.trilhas.get(0).nome;
    }

    /** O professor desativou este celular na planilha Celulares: nada para jogar até reativar. */
    private void telaDesativada() {
        TextView menu = Ui.titulo(this, 22, "⋮");
        menu.setTextColor(getColor(R.color.texto_suave));
        menu.setPadding(Ui.dp(this, 16), 0, Ui.dp(this, 4), 0);
        menu.setOnClickListener(this::menu);
        corpo.addView(Ui.linha(this, Ui.rotulo(this, "Filósofos em Jogo", R.color.texto_suave), menu));
        boolean pendente = dados.esperandoLiberacao();
        boolean antiga = dados.versaoAntiga();
        TextView titulo = Ui.titulo(this, 26, antiga ? "Esta versão do app está desatualizada"
                : pendente ? "Este celular está esperando a liberação do professor"
                : "Este celular foi desativado pelo professor");
        titulo.setPadding(0, Ui.dp(this, 10), 0, Ui.dp(this, 14));
        corpo.addView(titulo);
        LinearLayout c = Ui.cartao(this, R.color.cartao, R.color.laranja, 1);
        TextView t = Ui.texto(this, 15, R.color.texto);
        t.setText(antiga
                ? "O professor pede a versão " + dados.versaoMinimaPedida() + " ou mais nova (esta é a "
                + dados.versaoDoApp() + "). Peça o arquivo novo ao professor e instale por cima: os pontos e as "
                + "conquistas das duplas continuam. Até lá, as questões foram apagadas deste celular."
                : pendente
                ? "O professor libera cada celular novo na planilha dele. Este já está registrado: peça a liberação "
                + "e toque em Verificar agora (precisa de internet)."
                : "As questões e os baralhos foram apagados deste celular. Os pontos e as conquistas das duplas "
                + "continuam guardados: quando o professor reativar o celular, o app baixa tudo de novo e a dupla "
                + "continua de onde parou.");
        c.addView(t);
        corpo.addView(c);
        Button verificar = Ui.botao(this, baixando ? "Verificando…" : "Verificar agora", false);
        verificar.setOnClickListener(v -> atualizar(true));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = Ui.dp(this, 6);
        corpo.addView(verificar, lp);
        if (!statusRede.isEmpty()) {
            TextView s = Ui.texto(this, 13, R.color.texto_suave);
            s.setText(statusRede);
            s.setPadding(0, Ui.dp(this, 10), 0, 0);
            corpo.addView(s);
        }
    }

    private void abrir(Class<?> tela) {
        if (dados.desativado()) return;
        if (dados.config.trilhas.isEmpty()) {
            Toast.makeText(this, "Ainda não há questões neste celular.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (dados.numeroDupla() == 0) {
            escolherDupla(false);
            return;
        }
        String t = trilhaSelecionada();
        if (tela == JogoActivity.class && dados.questoes(t).isEmpty()) {
            Ui.dialogo(this).setMessage("A trilha " + t + " ainda não tem questões validadas. "
                            + "Que tal criar a primeira?")
                    .setPositiveButton("Criar questão", (d, w) -> criarQuestao())
                    .setNegativeButton("Agora não", null).show();
            return;
        }
        dados.escolherTrilha(t);
        startActivity(new Intent(this, tela).putExtra(JogoActivity.EXTRA_TRILHA, t));
    }

    // ---------------------------------------------------------------- rede

    private void atualizar(boolean avisarSeExemplo) {
        if (dados.exemplo()) {
            if (avisarSeExemplo) {
                Toast.makeText(this, "No modo exemplo não há o que baixar.", Toast.LENGTH_SHORT).show();
            }
            return;
        }
        if (baixando) return;
        baixando = true;
        status = dados.desativado() ? null : status;   // na tela de desativado não há linha de status
        if (dados.desativado()) montar();
        else atualizarStatus();
        String antes = dados.assinatura();
        new Thread(() -> {
            String msg = "";
            try {
                dados.baixar();
            } catch (IOException e) {
                msg = "Sem atualizar agora: " + (e.getMessage() == null ? "sem internet?" : e.getMessage());
                if (e instanceof java.net.UnknownHostException || e instanceof java.net.SocketTimeoutException) {
                    msg = "Sem internet: usando as questões guardadas no celular.";
                }
            }
            int enviados = dados.enviarPendentes();
            String fim = msg;
            runOnUiThread(() -> {
                baixando = false;
                statusRede = fim;
                if (enviados > 0) {
                    Toast.makeText(this, enviados + (enviados == 1 ? " resultado enviado" : " resultados enviados")
                            + " ao professor.", Toast.LENGTH_SHORT).show();
                }
                if (!isFinishing()) {
                    dados.carregar();
                    // só redesenha a tela se a atualização trouxe algo novo (evita a "piscada")
                    if (dados.desativado() || !antes.equals(dados.assinatura())) montar();
                    else atualizarStatus();
                    if (dados.avisarZerado()) {
                        Ui.dialogo(this).setTitle("Pontuação zerada")
                                .setMessage("O professor zerou a pontuação. Todas as duplas recomeçam do zero neste "
                                        + "celular; as questões continuam.")
                                .setPositiveButton("OK", null).show();
                    }
                }
            });
        }).start();
    }

    // ---------------------------------------------------------------- menu e diálogos

    private void menu(View ancora) {
        PopupMenu p = new PopupMenu(this, ancora);
        p.getMenu().add(0, 1, 0, "Atualizar agora");
        if (dados.desativado()) {
            p.getMenu().add(0, 8, 100, "Sobre");
            p.setOnMenuItemClickListener(i -> {
                if (i.getItemId() == 1) atualizar(true);
                else sobre();
                return true;
            });
            p.show();
            return;
        }
        p.getMenu().add(0, 6, 0, "Conquistas");
        p.getMenu().add(0, 7, 0, "Banco de questões");
        p.getMenu().add(0, 8, 100, "Sobre");
        p.getMenu().add(0, 2, 0, "Criar questão");
        p.getMenu().add(0, 3, 0, "Trocar de dupla");
        p.getMenu().add(0, 4, 0, "Como funciona");
        p.getMenu().add(0, 5, 0, "Configurar planilha");
        p.setOnMenuItemClickListener(i -> {
            switch (i.getItemId()) {
                case 1: atualizar(true); break;
                case 2: criarQuestao(); break;
                case 3: escolherDupla(true); break;
                case 4: comoFunciona(); break;
                case 5: configurarPlanilha(); break;
                case 6: mostrarInsignias(); break;
                case 7: abrir(BancoActivity.class); break;
                case 8: sobre(); break;
                default: return false;
            }
            return true;
        });
        p.show();
    }

    private void criarQuestao() {
        Config cfg = dados.config;
        if (!cfg.temFormQuestoes()) {
            Ui.dialogo(this).setMessage("No modo exemplo não há formulário. Configure a planilha da turma "
                    + "em ⋮ › Configurar planilha.").setPositiveButton("OK", null).show();
            return;
        }
        abrirLink(this, cfg.linkCriarQuestao(dados.turma(), dados.numeroDupla(), trilhaSelecionada(), null));
    }

    static void abrirLink(Activity a, String url) {
        try {
            a.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(a, "Nenhum navegador encontrado.", Toast.LENGTH_LONG).show();
        }
    }

    private void escolherDupla(boolean cancelavel) {
        Config cfg = dados.config;
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        int p = Ui.dp(this, 22);
        l.setPadding(p, Ui.dp(this, 8), p, 0);

        l.addView(Ui.rotulo(this, "Turma", R.color.texto_suave));
        View turma;
        if (cfg.turmas.isEmpty()) {
            EditText e = new EditText(this);
            e.setText(dados.turma());
            e.setHint("ex.: 3º A");
            turma = e;
        } else {
            Spinner s = new Spinner(this);
            s.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, cfg.turmas));
            int i = cfg.turmas.indexOf(dados.turma());
            if (i >= 0) s.setSelection(i);
            turma = s;
        }
        l.addView(turma);

        TextView rd = Ui.rotulo(this, "Número da dupla", R.color.texto_suave);
        rd.setPadding(0, Ui.dp(this, 14), 0, 0);
        l.addView(rd);
        List<String> nums = new ArrayList<>();
        for (int i = 1; i <= Math.max(1, cfg.duplas); i++) nums.add("Dupla " + i);
        Spinner dupla = new Spinner(this);
        dupla.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, nums));
        if (dados.numeroDupla() > 0 && dados.numeroDupla() <= nums.size()) dupla.setSelection(dados.numeroDupla() - 1);
        l.addView(dupla);

        TextView obs = Ui.texto(this, 13, R.color.texto_suave);
        obs.setText("Os pontos ficam guardados para cada dupla. Num celular compartilhado, troque a dupla "
                + "no menu ⋮ antes de jogar.");
        obs.setPadding(0, Ui.dp(this, 14), 0, 0);
        l.addView(obs);

        perguntandoDupla = true;
        Ui.dialogo(this)
                .setOnDismissListener(d -> perguntandoDupla = false)
                .setTitle("Quem está jogando?")
                .setView(l)
                .setCancelable(cancelavel)
                .setPositiveButton("Pronto", (d, w) -> {
                    String t = turma instanceof Spinner ? String.valueOf(((Spinner) turma).getSelectedItem())
                            : ((EditText) turma).getText().toString().trim();
                    dados.escolherDupla(t, dupla.getSelectedItemPosition() + 1);
                    perguntandoDupla = false;
                    montar();
                })
                .setNegativeButton(cancelavel ? "Cancelar" : null, null)
                .show();
    }

    private void configurarPlanilha() {
        EditText e = new EditText(this);
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        e.setHint("https://docs.google.com/spreadsheets/d/…");
        if (!dados.exemplo()) e.setText("https://docs.google.com/spreadsheets/d/" + dados.planilhaId());
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        int p = Ui.dp(this, 22);
        l.setPadding(p, Ui.dp(this, 8), p, 0);
        TextView t = Ui.texto(this, 14, R.color.texto_suave);
        t.setText("Cole o link da planilha \"Filósofos em Jogo — Banco\" (a pública, criada pelo script). "
                + "O professor pode mandar o link pelo WhatsApp.");
        t.setPadding(0, 0, 0, Ui.dp(this, 8));
        l.addView(t);
        l.addView(e);
        Ui.dialogo(this)
                .setTitle("Planilha da turma")
                .setView(l)
                .setPositiveButton("Salvar", (d, w) -> {
                    if (e.getText().toString().trim().isEmpty()) return;
                    if (!dados.definirPlanilha(e.getText().toString())) {
                        Toast.makeText(this, "Não reconheci esse link.", Toast.LENGTH_LONG).show();
                        return;
                    }
                    statusRede = "";
                    dados.carregar();
                    montar();
                    atualizar(false);
                })
                .setNeutralButton("Usar exemplo", (d, w) -> {
                    dados.definirPlanilha("");
                    statusRede = "";
                    dados.carregar();
                    montar();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    /** Conquistas: a insígnia de cada patente (e onde a dupla já tem), a coruja de Minerva e a Ágora. */
    private void mostrarInsignias() {
        Config cfg = dados.config;
        if (cfg.patentes.isEmpty()) return;
        Dupla dupla = dados.dupla();
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        int p = Ui.dp(this, 22);
        l.setPadding(p, Ui.dp(this, 8), p, Ui.dp(this, 8));
        for (int i = 0; i < cfg.patentes.size(); i++) {
            Config.Patente pat = cfg.patentes.get(i);
            List<String> onde = new ArrayList<>();
            for (Config.Trilha t : cfg.trilhas) if (dupla.pontos(t.nome) >= pat.minimo) onde.add(t.nome);
            int tipo = Insignia.daPatente(cfg, pat);
            String txt = "**" + pat.nome + "** · " + pat.minimo + (pat.minimo == 1 ? " ponto" : " pontos")
                    + " numa trilha\n*" + Insignia.NOMES[tipo] + ".* " + Insignia.SENTIDOS[tipo]
                    + (onde.isEmpty() ? "\nA conquistar." : "\nConquistada em: " + String.join(", ", onde));
            l.addView(linhaInsignia(tipo, !onde.isEmpty(), txt));
        }
        boolean coruja = Insignia.coruja(cfg, dupla);
        l.addView(linhaInsignia(Insignia.CORUJA, coruja, "**Mestre em todas as trilhas**\n*"
                + Insignia.NOMES[Insignia.CORUJA] + ".* " + Insignia.SENTIDOS[Insignia.CORUJA]
                + (coruja ? "" : "\nMestre em " + Insignia.trilhasMestre(cfg, dupla) + " de " + cfg.trilhas.size()
                + (cfg.trilhas.size() == 1 ? " trilha." : " trilhas."))));
        boolean agora = Insignia.agora(cfg, dupla);
        l.addView(linhaInsignia(Insignia.AGORA, agora, "**Nível 2 · Ágora**\n*" + Insignia.NOMES[Insignia.AGORA]
                + ".* " + Insignia.SENTIDOS[Insignia.AGORA]
                + (agora ? "\nLiberada: toque em \"Entrar na Ágora\" na tela inicial."
                : "\nLiberada junto com a coruja de Minerva.")));
        boolean lab = Insignia.labirinto(cfg, dupla);
        l.addView(linhaInsignia(Insignia.LABIRINTO, lab, "**Nível 3 · Labirinto dos Sofistas**\n*"
                + Insignia.NOMES[Insignia.LABIRINTO] + ".* " + Insignia.SENTIDOS[Insignia.LABIRINTO]
                + (lab ? "\nLiberado: toque em \"Entrar no Labirinto dos Sofistas\" na tela inicial."
                : "\nLiberado depois de concluir " + cfg.duelosNivel3 + " duelos na Ágora ("
                + Math.min(dupla.duelosAgora, cfg.duelosNivel3) + " de " + cfg.duelosNivel3 + ").")));
        boolean esc = Insignia.escola(cfg, dupla);
        l.addView(linhaInsignia(Insignia.ESCOLA, esc, "**Nível 4 · Escola de Atenas**\n*"
                + Insignia.NOMES[Insignia.ESCOLA] + ".* " + Insignia.SENTIDOS[Insignia.ESCOLA]
                + (esc ? "\nLiberada: toque em \"Entrar na Escola de Atenas\" na tela inicial."
                : "\nLiberada depois de concluir " + cfg.duelosNivel4 + " duelos no Labirinto ("
                + Math.min(dupla.duelosLabirinto, cfg.duelosNivel4) + " de " + cfg.duelosNivel4 + ").")));
        ScrollView sv = new ScrollView(this);
        sv.addView(l);
        Ui.dialogo(this).setTitle("Conquistas da " + dupla.nome()).setView(sv).setPositiveButton("OK", null).show();
    }

    private View linhaInsignia(int tipo, boolean conquistada, String texto) {
        LinearLayout linha = new LinearLayout(this);
        linha.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 8));
        View ins = Insignia.criar(this, tipo, 52, conquistada);
        ((LinearLayout.LayoutParams) ins.getLayoutParams()).rightMargin = Ui.dp(this, 14);
        linha.addView(ins);
        TextView t = Ui.texto(this, 14, conquistada ? R.color.texto : R.color.texto_suave);
        t.setText(Ui.marcacao(texto));
        linha.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
        return linha;
    }

    /** Quem idealizou e criou o app. */
    private void sobre() {
        String versao = "";
        try {
            versao = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (android.content.pm.PackageManager.NameNotFoundException ignorado) {
            // sem versão
        }
        TextView t = Ui.texto(this, 15, R.color.texto);
        t.setText(Ui.marcacao("**Filósofos em Jogo**" + (versao.isEmpty() ? "" : " · versão " + versao)
                + "\nRevisão cooperativa de Filosofia, em dupla.\n\n"
                + "**Alexandre Ferreira** · ab4kzcmju@mozmail.com\n"
                + "Criação do jogo (mecânicas, questões, conquistas, Ágora, Labirinto dos Sofistas e o "
                + "RPG Escola de Atenas) e revisão de questões.\n\n"
                + "**Jesus Pearce** · jesuspearce55@gmail.com\n"
                + "Ideia do aplicativo, desenvolvimento da mecânica das trilhas, criação e revisão de questões. "
                + "Produto educacional da sua pesquisa de mestrado.\n\n"
                + "**Licença**\nCreative Commons Atribuição-NãoComercial (CC BY-NC): pode ser copiado, "
                + "adaptado e compartilhado, com crédito aos autores e sem fins comerciais.\n\n"
                + "*A lista de falácias do Labirinto dos Sofistas se baseia no projeto \"Your Logical Fallacy Is\" "
                + "(yourlogicalfallacyis.com, licença CC BY-NC).*"));
        android.text.util.Linkify.addLinks(t, android.text.util.Linkify.EMAIL_ADDRESSES);
        t.setLinkTextColor(getColor(R.color.azul));
        int p = Ui.dp(this, 22);
        t.setPadding(p, Ui.dp(this, 8), p, 0);
        Ui.dialogo(this).setTitle("Sobre").setView(t).setPositiveButton("OK", null).show();
    }

    private void comoFunciona() {
        Config cfg = dados.config;
        StringBuilder s = new StringBuilder();
        s.append("**Jogo em dupla.** Cada sessão tem ").append(cfg.rodadas)
                .append(" rodadas de uma trilha. Discutam a resposta antes de confirmar.\n\n");
        s.append("**Pontos por questão:**");
        for (int n : new int[]{1, 2, 3}) s.append(" nível ").append(n).append(" = ").append(cfg.pontos(n)).append(n < 3 ? ";" : ".");
        s.append("\n\n**O erro vira missão:** ao errar, aparecem uma pista e uma missão de retorno. "
                + "A nova tentativa vale ").append(cfg.novaTentativa).append("% dos pontos.\n\n");
        s.append("**Questão repetida** (que a dupla já respondeu antes) vale ").append(cfg.repetida)
                .append("% dos pontos.\n\n");
        s.append("**Patentes em cada trilha:**\n");
        for (Config.Patente p : cfg.patentes) s.append("- ").append(p.nome).append(": ").append(p.minimo).append(" pontos\n");
        s.append("Cada patente tem a sua insígnia. A máxima é a **coruja de Minerva**, para quem for Mestre "
                + "em todas as trilhas (⋮ › Conquistas).\n");
        s.append("\n**Nível 2: a Ágora.** A coruja libera a Ágora, um duelo de ideias entre duplas, num celular "
                + "só ou em rede (2 ou 4 celulares). Dá para voltar às trilhas a qualquer momento.\n");
        s.append("\n**Nível 3: o Labirinto dos Sofistas.** Depois de ").append(cfg.duelosNivel3)
                .append(" duelos concluídos na Ágora, abre o duelo de falácias: cada dupla esconde um truque num "
                        + "argumento e desmascara o da outra.\n");
        s.append("\n**Nível 4: a Escola de Atenas.** Depois de ").append(cfg.duelosNivel4)
                .append(" duelos concluídos no Labirinto, abre o RPG: batalhas por turnos entre filósofos, contra o "
                        + "computador (campanha) ou entre duplas.\n");
        s.append("\n**Questões da turma:** as questões são escritas pelas duplas no formulário (⋮ › Criar questão), "
                + "passam por revisão de outra dupla e só entram no jogo depois de validadas pelo professor.\n\n");
        s.append("**Resultados:** ao fim de cada sessão, o placar vai para a planilha do professor. "
                + "Sem internet, ele fica guardado e vai depois.");
        TextView t = Ui.texto(this, 15, R.color.texto);
        t.setText(Ui.marcacao(s.toString()));
        int p = Ui.dp(this, 22);
        t.setPadding(p, Ui.dp(this, 8), p, 0);
        ScrollView sv = new ScrollView(this);
        sv.addView(t);
        Ui.dialogo(this).setTitle("Como funciona").setView(sv).setPositiveButton("OK", null).show();
    }
}
