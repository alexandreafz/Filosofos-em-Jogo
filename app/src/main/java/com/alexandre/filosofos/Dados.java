package com.alexandre.filosofos;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Onde o app guarda e busca as coisas: a planilha pública (Config, Banco, Progresso) baixada
 * como CSV e guardada em cache, o progresso de cada dupla e a fila de resultados a enviar.
 * Sem planilha configurada, usa o exemplo que vem em assets/exemplo.
 */
public final class Dados {

    private static final String EXPORTAR = "https://docs.google.com/spreadsheets/d/%s/export?format=csv&gid=%s";
    private static final Pattern ID_PLANILHA = Pattern.compile("/spreadsheets/d/([A-Za-z0-9_-]{20,})");

    private final Context ctx;
    private final SharedPreferences prefs;

    public Config config = new Config();
    public List<Questao> banco = new ArrayList<>();
    /** "turma|dupla|trilha" → pontos guardados na planilha */
    public final Map<String, Integer> progressoDaPlanilha = new HashMap<>();
    /** quando o banco foi baixado pela última vez (0 = nunca) */
    public long atualizadoEm;

    public Dados(Context ctx) {
        this.ctx = ctx.getApplicationContext();
        prefs = this.ctx.getSharedPreferences("prefs", Context.MODE_PRIVATE);
    }

    // ---------------------------------------------------------------- planilha

    public String planilhaId() {
        String p = prefs.getString("planilha", null);
        return p != null ? p : ctx.getString(R.string.planilha_id).trim();
    }

    public boolean exemplo() {
        return planilhaId().isEmpty();
    }

    /** Aceita o link inteiro da planilha ou só o ID. Devolve false se não reconheceu. */
    public boolean definirPlanilha(String link) {
        String s = link.trim();
        Matcher m = ID_PLANILHA.matcher(s);
        String id = m.find() ? m.group(1) : s.matches("[A-Za-z0-9_-]{20,}") ? s : null;
        if (id == null && !s.isEmpty()) return false;
        prefs.edit().putString("planilha", id == null ? "" : id).apply();
        for (String f : new String[]{"config.csv", "banco.csv", "progresso.csv", "cartas.csv", "confrontos.csv",
                "sinteses.csv", "falacias.csv", "argumentos.csv"}) {
            new File(ctx.getFilesDir(), f).delete();
        }
        atualizadoEm = 0;
        prefs.edit().remove("atualizado").apply();
        return true;
    }

    /**
     * Um resumo do que está guardado (arquivos baixados e estado do celular), para a tela saber se a
     * atualização trouxe algo novo e só então se redesenhar.
     */
    public String assinatura() {
        StringBuilder s = new StringBuilder();
        for (String f : new String[]{"config.csv", "banco.csv", "progresso.csv", "cartas.csv", "confrontos.csv",
                "sinteses.csv", "falacias.csv", "argumentos.csv"}) {
            String c = lerArquivo(f);
            s.append(c == null ? 0 : c.hashCode()).append('|');
        }
        return s.append(desativado()).append(prefs.getString("parado", "")).toString();
    }

    /** Lê o que já está no celular (cache ou exemplo). Rápido; pode rodar na tela. */
    public void carregar() {
        if (desativado()) {
            config = new Config();
            banco = new ArrayList<>();
            progressoDaPlanilha.clear();
            atualizadoEm = 0;
            return;
        }
        if (exemplo()) {
            config = Config.ler(asset("exemplo/config.csv"));
            banco = Questao.lerBanco(asset("exemplo/banco.csv"));
            progressoDaPlanilha.clear();
            atualizadoEm = 0;
            return;
        }
        config = Config.ler(lerArquivo("config.csv"));
        banco = Questao.lerBanco(lerArquivo("banco.csv"));
        lerProgresso(lerArquivo("progresso.csv"));
        atualizadoEm = prefs.getLong("atualizado", 0);
    }

    /**
     * Baixa Config, Banco e Progresso da planilha. Rede: rodar fora da tela. Se o professor desativou
     * este celular (planilha Celulares, Ativo = Não), apaga o conteúdo baixado e não baixa mais nada;
     * os pontos das duplas ficam guardados para quando ele for reativado.
     */
    public void baixar() throws IOException {
        if (exemplo()) return;
        String id = planilhaId();
        String cfg = baixar(String.format(EXPORTAR, id, "0"));
        Config c = Config.ler(cfg);
        String parado = c.versaoAntiga(versaoDoApp()) ? "versao" : bloqueado(c, idCelular()) ? "desativado"
                : pendente(c, idCelular()) ? "pendente" : null;
        if (parado != null) {
            apagarConteudo();
            prefs.edit().putBoolean("desativado", true).putString("parado", parado)
                    .putString("versao_minima", c.versaoMinima).apply();
            registrar(c);
            carregar();
            return;
        }
        if (c.trilhas.isEmpty() || c.bancoGid.isEmpty()) {
            throw new IOException("A planilha não tem a aba Config do Filósofos em Jogo. Confira o link.");
        }
        prefs.edit().remove("desativado").remove("parado").apply();
        String b = baixar(String.format(EXPORTAR, id, c.bancoGid));
        String p = c.progressoGid.isEmpty() ? "" : baixar(String.format(EXPORTAR, id, c.progressoGid));
        gravarArquivo("config.csv", cfg);
        gravarArquivo("banco.csv", b);
        gravarArquivo("progresso.csv", p);
        // Ágora: o baralho da turma (cartas do professor, confrontos validados, sínteses)
        if (!c.cartasGid.isEmpty() && !c.confrontosGid.isEmpty()) {
            String ca = baixar(String.format(EXPORTAR, id, c.cartasGid));
            String co = baixar(String.format(EXPORTAR, id, c.confrontosGid));
            String si = c.sintesesGid.isEmpty() ? "" : baixar(String.format(EXPORTAR, id, c.sintesesGid));
            gravarArquivo("cartas.csv", ca);
            gravarArquivo("confrontos.csv", co);
            gravarArquivo("sinteses.csv", si);
        }
        // Labirinto: as falácias (do professor) e os argumentos validados
        if (!c.falaciasGid.isEmpty() && !c.argumentosGid.isEmpty()) {
            gravarArquivo("falacias.csv", baixar(String.format(EXPORTAR, id, c.falaciasGid)));
            gravarArquivo("argumentos.csv", baixar(String.format(EXPORTAR, id, c.argumentosGid)));
        }
        if (deveZerar(prefs.getString("codigo", null), c.codigo)) zerarDuplas();
        prefs.edit().putLong("atualizado", System.currentTimeMillis()).putString("codigo", c.codigo).apply();
        registrar(c);
        carregar();
    }

    // ---------------------------------------------------------------- celular (registro e desativação)

    static boolean bloqueado(Config c, String idCelular) {
        return c.bloqueados.contains(idCelular);
    }

    /** Modo pendente da planilha Celulares: o celular ainda não foi liberado (Sim) pelo professor. */
    static boolean pendente(Config c, String idCelular) {
        return c.pendentes.contains(idCelular) || (c.celularesPendentes && !c.liberados.contains(idCelular));
    }

    /** Parado porque esta versão do app é mais antiga que a mínima pedida pelo professor. */
    public boolean versaoAntiga() {
        return "versao".equals(prefs.getString("parado", ""));
    }

    public String versaoMinimaPedida() {
        return prefs.getString("versao_minima", "");
    }

    public String versaoDoApp() {
        try {
            return ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0).versionName;
        } catch (android.content.pm.PackageManager.NameNotFoundException e) {
            return "";
        }
    }

    /** true se está parado esperando a liberação (pendente); false se foi desativado. */
    public boolean esperandoLiberacao() {
        return "pendente".equals(prefs.getString("parado", ""));
    }

    /** O professor desativou este celular (até ele reativar e o app se atualizar). */
    public boolean desativado() {
        return prefs.getBoolean("desativado", false);
    }

    /** Identificação do celular: o ANDROID_ID (fica igual se o app for reinstalado; muda se formatar). */
    public String idCelular() {
        String id = null;
        try {
            id = android.provider.Settings.Secure.getString(ctx.getContentResolver(),
                    android.provider.Settings.Secure.ANDROID_ID);
        } catch (RuntimeException ignorado) {
            // sem acesso: usa um código guardado
        }
        if (id == null || id.isEmpty()) {
            id = prefs.getString("celular", null);
            if (id == null) {
                id = java.util.UUID.randomUUID().toString();
                prefs.edit().putString("celular", id).apply();
            }
        }
        return id;
    }

    /** Apaga o que veio da planilha (questões, Config, baralhos). Os pontos das duplas ficam. */
    private void apagarConteudo() {
        for (String f : new String[]{"config.csv", "banco.csv", "progresso.csv", "cartas.csv", "confrontos.csv",
                "sinteses.csv", "falacias.csv", "argumentos.csv"}) {
            new File(ctx.getFilesDir(), f).delete();
        }
        prefs.edit().remove("atualizado").apply();
    }

    /**
     * Avisa a planilha Celulares que este celular usa o app (no máximo a cada 6 horas, ou quando muda
     * a versão, a dupla ou o estado). Sem dados pessoais: código, modelo, versões, turma e dupla.
     */
    private void registrar(Config c) {
        if (!c.temFormRegistro()) return;
        String versao = versaoDoApp();
        String estado = !desativado() ? "ativo" : versaoAntiga() ? "versao antiga" : esperandoLiberacao() ? "pendente"
                : "desativado";
        String chave = versao + "|" + turma() + "|" + numeroDupla() + "|" + estado;
        long ultimo = prefs.getLong("registrado", 0);
        if (chave.equals(prefs.getString("registro", "")) && System.currentTimeMillis() - ultimo < 6 * 3600 * 1000L) return;
        Map<String, String> v = new LinkedHashMap<>();
        v.put("celular", idCelular());
        v.put("modelo", android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL);
        v.put("android", android.os.Build.VERSION.RELEASE);
        v.put("versao", versao);
        v.put("turma", turma());
        v.put("dupla", numeroDupla() == 0 ? "" : String.valueOf(numeroDupla()));
        v.put("estado", estado);
        Map<String, String> campos = new LinkedHashMap<>();
        for (Map.Entry<String, String> e : v.entrySet()) {
            String entrada = c.camposRegistro.get(e.getKey());
            if (entrada != null && !entrada.isEmpty()) campos.put(entrada, e.getValue());
        }
        try {
            postar(c.formRegistro, campos);
            prefs.edit().putLong("registrado", System.currentTimeMillis()).putString("registro", chave).apply();
        } catch (IOException ignorado) {
            // tenta na próxima atualização
        }
    }

    /**
     * O professor zerou a pontuação (menu do script): a Config chega com outro código. Na primeira
     * vez que o celular vê um código, só guarda.
     */
    static boolean deveZerar(String codigoGuardado, String codigoNovo) {
        return codigoGuardado != null && !codigoNovo.isEmpty() && !codigoGuardado.equals(codigoNovo);
    }

    /** Apaga os pontos e o histórico de todas as duplas deste celular e a fila (de antes de zerar). */
    private void zerarDuplas() {
        File[] arquivos = ctx.getFilesDir().listFiles();
        if (arquivos != null) {
            for (File f : arquivos) if (f.getName().startsWith("dupla-")) f.delete();
        }
        synchronized (Dados.class) {
            new File(ctx.getFilesDir(), "pendentes.json").delete();
        }
        prefs.edit().putBoolean("zerado", true).apply();
    }

    /** true uma vez depois de zerar, para a tela avisar a dupla. */
    public boolean avisarZerado() {
        if (!prefs.getBoolean("zerado", false)) return false;
        prefs.edit().remove("zerado").apply();
        return true;
    }

    private void lerProgresso(String csv) {
        progressoDaPlanilha.clear();
        List<List<String>> linhas = Csv.ler(csv);
        for (int i = 1; i < linhas.size(); i++) {
            List<String> l = linhas.get(i);
            try {
                int pts = Integer.parseInt(Csv.campo(l, 3));
                progressoDaPlanilha.put(Csv.campo(l, 0) + "|" + Csv.campo(l, 1) + "|" + Csv.campo(l, 2), pts);
            } catch (NumberFormatException ignorado) {
                // linha sem pontos
            }
        }
    }

    /**
     * O baralho da Ágora: o da turma, baixado da planilha, se tiver pelo menos 2 cartas; senão, o
     * que vem no app (assets/baralho). {@link Baralho#daTurma} diz qual dos dois.
     */
    public Baralho baralho() {
        if (!exemplo()) {
            Baralho b = Baralho.ler(lerArquivo("cartas.csv"), lerArquivo("confrontos.csv"), lerArquivo("sinteses.csv"));
            if (b.cartas.size() >= 2) {
                b.daTurma = true;
                return b;
            }
        }
        return Baralho.ler(asset("baralho/cartas.csv"), asset("baralho/confrontos.csv"), asset("baralho/sinteses.csv"));
    }

    /** O baralho do Labirinto dos Sofistas: o da turma (2 falácias ou mais) ou o que vem no app. */
    public Baralho falacias() {
        if (!exemplo()) {
            Baralho b = Baralho.lerFalacias(lerArquivo("falacias.csv"), lerArquivo("argumentos.csv"));
            if (b.cartas.size() >= 2) {
                b.daTurma = true;
                return b;
            }
        }
        return Baralho.lerFalacias(asset("falacias/falacias.csv"), asset("falacias/argumentos.csv"));
    }

    /** O baralho do nível: 2 = Ágora, 3 = Labirinto dos Sofistas. */
    public Baralho baralho(int nivel) {
        return nivel == 3 ? falacias() : baralho();
    }

    public List<Questao> questoes(String trilha) {
        List<Questao> l = new ArrayList<>();
        for (Questao q : banco) if (q.trilha.equalsIgnoreCase(trilha)) l.add(q);
        return l;
    }

    // ---------------------------------------------------------------- dupla

    public String turma() {
        return prefs.getString("turma", "");
    }

    public int numeroDupla() {
        return prefs.getInt("dupla", 0);
    }

    public void escolherDupla(String turma, int numero) {
        prefs.edit().putString("turma", turma).putInt("dupla", numero).apply();
    }

    public String trilhaEscolhida() {
        return prefs.getString("trilha", "");
    }

    public void escolherTrilha(String t) {
        prefs.edit().putString("trilha", t).apply();
    }

    /** A dupla escolhida, já com os pontos que estiverem maiores na planilha. */
    public Dupla dupla() {
        String turma = turma();
        int n = numeroDupla();
        Dupla d = Dupla.deJson(lerArquivo(arquivoDupla(turma, n)), turma, n);
        boolean mudou = false;
        for (Config.Trilha t : config.trilhas) {
            Integer p = progressoDaPlanilha.get(turma + "|" + n + "|" + t.nome);
            if (p != null) mudou |= d.juntarPontos(t.nome, p);
        }
        if (mudou) salvar(d);
        return d;
    }

    public void salvar(Dupla d) {
        gravarArquivo(arquivoDupla(d.turma, d.numero), d.paraJson());
    }

    private static String arquivoDupla(String turma, int n) {
        return "dupla-" + turma.replaceAll("[^\\p{L}\\d]+", "_") + "-" + n + ".json";
    }

    // ---------------------------------------------------------------- resultados

    /** Põe o resultado de uma sessão na fila; ele é enviado agora ou quando houver internet. */
    public void enfileirar(Map<String, String> campos) {
        if (exemplo() || !config.temFormResultados() || campos.isEmpty()) return;
        synchronized (Dados.class) {
            JSONArray fila = fila();
            JSONObject o = new JSONObject();
            try {
                o.put("url", config.formResultados);
                o.put("campos", new JSONObject(campos));
            } catch (JSONException e) {
                throw new IllegalStateException(e);
            }
            fila.put(o);
            gravarArquivo("pendentes.json", fila.toString());
        }
    }

    public int pendentes() {
        synchronized (Dados.class) {
            return fila().length();
        }
    }

    /** Envia o que estiver na fila. Devolve quantos foram. Rede: rodar fora da tela. */
    public int enviarPendentes() {
        synchronized (Dados.class) {
            JSONArray fila = fila();
            JSONArray sobra = new JSONArray();
            int enviados = 0;
            for (int i = 0; i < fila.length(); i++) {
                JSONObject o = fila.optJSONObject(i);
                if (o == null) continue;
                try {
                    Map<String, String> campos = new LinkedHashMap<>();
                    JSONObject c = o.getJSONObject("campos");
                    for (Iterator<String> it = c.keys(); it.hasNext(); ) {
                        String k = it.next();
                        campos.put(k, c.optString(k));
                    }
                    postar(o.getString("url"), campos);
                    enviados++;
                } catch (IOException | JSONException e) {
                    sobra.put(o);
                }
            }
            gravarArquivo("pendentes.json", sobra.toString());
            return enviados;
        }
    }

    private JSONArray fila() {
        String s = lerArquivo("pendentes.json");
        try {
            return s == null ? new JSONArray() : new JSONArray(s);
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    // ---------------------------------------------------------------- rede

    private static String baixar(String url) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(15000);
        c.setReadTimeout(20000);
        c.setInstanceFollowRedirects(true);
        try {
            int cod = c.getResponseCode();
            if (cod != 200) throw new IOException("A planilha respondeu com erro " + cod + ".");
            String s = lerTudo(c.getInputStream());
            String tipo = c.getContentType() == null ? "" : c.getContentType();
            if (tipo.contains("html") || s.trim().startsWith("<")) {
                throw new IOException("A planilha não está aberta para leitura. No Google, ela precisa estar "
                        + "compartilhada como \"Qualquer pessoa com o link: leitor\".");
            }
            return s;
        } finally {
            c.disconnect();
        }
    }

    private static void postar(String url, Map<String, String> campos) throws IOException {
        StringBuilder corpo = new StringBuilder();
        for (Map.Entry<String, String> e : campos.entrySet()) {
            if (corpo.length() > 0) corpo.append('&');
            corpo.append(Config.codificar(e.getKey())).append('=').append(Config.codificar(e.getValue()));
        }
        byte[] bytes = corpo.toString().getBytes(StandardCharsets.UTF_8);
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(15000);
        c.setReadTimeout(20000);
        c.setDoOutput(true);
        c.setRequestMethod("POST");
        c.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
        c.setFixedLengthStreamingMode(bytes.length);
        try {
            try (OutputStream out = c.getOutputStream()) {
                out.write(bytes);
            }
            int cod = c.getResponseCode();
            if (cod != 200) throw new IOException("O formulário respondeu com erro " + cod + ".");
        } finally {
            c.disconnect();
        }
    }

    // ---------------------------------------------------------------- arquivos

    private String asset(String nome) {
        try (InputStream in = ctx.getAssets().open(nome)) {
            return lerTudo(in);
        } catch (IOException e) {
            return "";
        }
    }

    private String lerArquivo(String nome) {
        File f = new File(ctx.getFilesDir(), nome);
        if (!f.exists()) return null;
        try {
            return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
        } catch (IOException e) {
            return null;
        }
    }

    private void gravarArquivo(String nome, String conteudo) {
        File f = new File(ctx.getFilesDir(), nome);
        File tmp = new File(ctx.getFilesDir(), nome + ".tmp");
        try (OutputStream out = new FileOutputStream(tmp)) {
            out.write(conteudo.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            return;
        }
        tmp.renameTo(f);
    }

    private static String lerTudo(InputStream in) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        byte[] buf = new byte[16384];
        int n;
        while ((n = in.read(buf)) > 0) b.write(buf, 0, n);
        return b.toString("UTF-8");
    }
}
