package com.alexandre.filosofos;

import android.content.Context;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * A conversa entre os celulares numa rede local (roteamento de um celular, roteador da turma ou
 * Wi-Fi da escola): mensagens JSON, uma por linha, por TCP. Quem cria o duelo abre o
 * {@link Servidor} e se anuncia na rede (NSD); quem entra usa a {@link Busca} e o {@link Cliente}.
 * Os avisos chegam sempre na linha da tela.
 */
final class Rede {
    private Rede() {
    }

    static final int PORTA = 47320;
    static final String SERVICO = "_agora._tcp.";

    private static final Handler TELA = new Handler(Looper.getMainLooper());

    // ---------------------------------------------------------------- servidor

    static final class Servidor {
        interface Ouvinte {
            void chegou(int conexao, JSONObject m);

            void saiu(int conexao);
        }

        private final Ouvinte ouvinte;
        private final ExecutorService envio = Executors.newSingleThreadExecutor();
        private final Map<Integer, Socket> conexoes = Collections.synchronizedMap(new HashMap<>());
        private ServerSocket servidor;
        private int proxima = 1;
        private volatile boolean fechado;

        Servidor(Ouvinte ouvinte) {
            this.ouvinte = ouvinte;
        }

        void abrir() throws IOException {
            servidor = new ServerSocket();
            servidor.setReuseAddress(true);
            servidor.bind(new InetSocketAddress(PORTA));
            new Thread(this::aceitar, "agora-aceitar").start();
        }

        private void aceitar() {
            while (!fechado) {
                try {
                    Socket s = servidor.accept();
                    s.setTcpNoDelay(true);
                    s.setKeepAlive(true);
                    int id;
                    synchronized (this) {
                        id = proxima++;
                    }
                    conexoes.put(id, s);
                    new Thread(() -> ler(id, s), "agora-ler-" + id).start();
                } catch (IOException e) {
                    if (fechado) return;   // fora isso, foi uma conexão que falhou ao chegar: segue aceitando
                }
            }
        }

        private void ler(int id, Socket s) {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8))) {
                String linha;
                while ((linha = in.readLine()) != null) {
                    JSONObject m = json(linha);
                    if (m != null) TELA.post(() -> ouvinte.chegou(id, m));
                }
            } catch (IOException ignorado) {
                // caiu
            }
            conexoes.remove(id);
            fecharQuieto(s);
            if (!fechado) TELA.post(() -> ouvinte.saiu(id));
        }

        void enviar(int conexao, JSONObject m) {
            Socket s = conexoes.get(conexao);
            if (s != null) envio.execute(() -> escrever(s, m));
        }

        void desligar(int conexao) {
            Socket s = conexoes.remove(conexao);
            if (s != null) envio.execute(() -> fecharQuieto(s));
        }

        void fechar() {
            fechado = true;
            envio.execute(() -> {
                synchronized (conexoes) {
                    for (Socket s : conexoes.values()) fecharQuieto(s);
                    conexoes.clear();
                }
                try {
                    if (servidor != null) servidor.close();
                } catch (IOException ignorado) {
                    // já fechado
                }
            });
            envio.shutdown();
        }
    }

    // ---------------------------------------------------------------- cliente

    static final class Cliente {
        interface Ouvinte {
            void conectou();

            void chegou(JSONObject m);

            void caiu(String motivo);
        }

        private final Ouvinte ouvinte;
        private final ExecutorService envio = Executors.newSingleThreadExecutor();
        private volatile Socket socket;
        private volatile boolean fechado;

        Cliente(Ouvinte ouvinte) {
            this.ouvinte = ouvinte;
        }

        void conectar(String host, int porta) {
            new Thread(() -> {
                Socket s = new Socket();
                try {
                    s.connect(new InetSocketAddress(host, porta), 6000);
                    s.setTcpNoDelay(true);
                    s.setKeepAlive(true);
                    socket = s;
                    TELA.post(ouvinte::conectou);
                    try (BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8))) {
                        String linha;
                        while ((linha = in.readLine()) != null) {
                            JSONObject m = json(linha);
                            if (m != null) TELA.post(() -> ouvinte.chegou(m));
                        }
                    }
                    if (!fechado) TELA.post(() -> ouvinte.caiu("O celular que criou o duelo saiu."));
                } catch (IOException e) {
                    if (!fechado) TELA.post(() -> ouvinte.caiu("Não consegui falar com " + host
                            + ". Os dois celulares estão na mesma rede?"));
                } finally {
                    fecharQuieto(s);
                }
            }, "agora-cliente").start();
        }

        void enviar(JSONObject m) {
            Socket s = socket;
            if (s != null) envio.execute(() -> escrever(s, m));
        }

        void fechar() {
            fechado = true;
            Socket s = socket;
            envio.execute(() -> fecharQuieto(s));
            envio.shutdown();
        }
    }

    // ---------------------------------------------------------------- anúncio e busca (NSD)

    /** Anuncia o duelo na rede, para os outros celulares acharem sem digitar endereço. */
    static final class Anuncio {
        private final NsdManager nsd;
        private NsdManager.RegistrationListener ouvinte;

        Anuncio(Context c) {
            nsd = (NsdManager) c.getSystemService(Context.NSD_SERVICE);
        }

        void anunciar(String nome) {
            NsdServiceInfo info = new NsdServiceInfo();
            info.setServiceName(nome);
            info.setServiceType(SERVICO);
            info.setPort(PORTA);
            ouvinte = new NsdManager.RegistrationListener() {
                @Override public void onRegistrationFailed(NsdServiceInfo s, int erro) { }
                @Override public void onUnregistrationFailed(NsdServiceInfo s, int erro) { }
                @Override public void onServiceRegistered(NsdServiceInfo s) { }
                @Override public void onServiceUnregistered(NsdServiceInfo s) { }
            };
            try {
                nsd.registerService(info, NsdManager.PROTOCOL_DNS_SD, ouvinte);
            } catch (RuntimeException e) {
                ouvinte = null;   // sem anúncio: ainda dá para entrar digitando o endereço
            }
        }

        void parar() {
            if (ouvinte == null) return;
            try {
                nsd.unregisterService(ouvinte);
            } catch (RuntimeException ignorado) {
                // já parado
            }
            ouvinte = null;
        }
    }

    /** Duelo encontrado na rede: nome e endereço. */
    static final class Achado {
        final String nome, host;

        Achado(String nome, String host) {
            this.nome = nome;
            this.host = host;
        }
    }

    /** Procura duelos anunciados na rede. Resolve um de cada vez (limite do Android). */
    static final class Busca {
        interface Ouvinte {
            void achou(Achado a);
        }

        private final NsdManager nsd;
        private final WifiManager.MulticastLock trava;
        private final Ouvinte ouvinte;
        private final List<NsdServiceInfo> fila = new ArrayList<>();
        private boolean resolvendo, ativa;
        private NsdManager.DiscoveryListener descoberta;

        Busca(Context c, Ouvinte ouvinte) {
            nsd = (NsdManager) c.getSystemService(Context.NSD_SERVICE);
            WifiManager w = (WifiManager) c.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            trava = w == null ? null : w.createMulticastLock("agora");
            this.ouvinte = ouvinte;
        }

        void comecar() {
            if (ativa) return;
            ativa = true;
            if (trava != null) trava.acquire();
            descoberta = new NsdManager.DiscoveryListener() {
                @Override public void onStartDiscoveryFailed(String t, int erro) { }
                @Override public void onStopDiscoveryFailed(String t, int erro) { }
                @Override public void onDiscoveryStarted(String t) { }
                @Override public void onDiscoveryStopped(String t) { }
                @Override public void onServiceLost(NsdServiceInfo s) { }

                @Override
                public void onServiceFound(NsdServiceInfo s) {
                    TELA.post(() -> {
                        fila.add(s);
                        resolverProximo();
                    });
                }
            };
            try {
                nsd.discoverServices(SERVICO, NsdManager.PROTOCOL_DNS_SD, descoberta);
            } catch (RuntimeException e) {
                descoberta = null;
            }
        }

        @SuppressWarnings("deprecation")
        private void resolverProximo() {
            if (resolvendo || fila.isEmpty() || !ativa) return;
            resolvendo = true;
            NsdServiceInfo s = fila.remove(0);
            try {
                nsd.resolveService(s, new NsdManager.ResolveListener() {
                    @Override
                    public void onResolveFailed(NsdServiceInfo i, int erro) {
                        TELA.post(() -> {
                            resolvendo = false;
                            resolverProximo();
                        });
                    }

                    @Override
                    public void onServiceResolved(NsdServiceInfo i) {
                        InetAddress h = i.getHost();
                        TELA.post(() -> {
                            resolvendo = false;
                            if (h != null && ativa) ouvinte.achou(new Achado(i.getServiceName(), h.getHostAddress()));
                            resolverProximo();
                        });
                    }
                });
            } catch (RuntimeException e) {
                resolvendo = false;
            }
        }

        void parar() {
            if (!ativa) return;
            ativa = false;
            if (descoberta != null) {
                try {
                    nsd.stopServiceDiscovery(descoberta);
                } catch (RuntimeException ignorado) {
                    // já parada
                }
            }
            if (trava != null && trava.isHeld()) trava.release();
        }
    }

    // ---------------------------------------------------------------- endereços

    /** Endereços IPv4 deste celular nas redes locais (para mostrar a quem vai digitar). */
    static List<String> enderecos() {
        List<String> l = new ArrayList<>();
        try {
            for (NetworkInterface n : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!n.isUp() || n.isLoopback() || dadosMoveis(n.getName())) continue;
                for (InetAddress a : Collections.list(n.getInetAddresses())) {
                    if (a instanceof Inet4Address && a.isSiteLocalAddress()) l.add(a.getHostAddress());
                }
            }
        } catch (IOException | RuntimeException ignorado) {
            // sem rede
        }
        return l;
    }

    /** Interfaces da rede do celular (dados móveis), VPN e túneis: não servem para o duelo local. */
    static boolean dadosMoveis(String nome) {
        return nome.matches("(rmnet|rev_rmnet|ccmni|pdp|v4-|clat|tun|ppp|dummy|ifb|sit|ip6tnl).*");
    }

    /** O "portão" do Wi-Fi: no roteamento, é o próprio celular que roteia (onde o duelo costuma estar). */
    @SuppressWarnings("deprecation")
    static String portao(Context c) {
        WifiManager w = (WifiManager) c.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        if (w == null || w.getDhcpInfo() == null) return null;
        int g = w.getDhcpInfo().gateway;
        if (g == 0) return null;
        return (g & 0xff) + "." + ((g >> 8) & 0xff) + "." + ((g >> 16) & 0xff) + "." + ((g >> 24) & 0xff);
    }

    // ---------------------------------------------------------------- miudezas

    private static JSONObject json(String linha) {
        try {
            return new JSONObject(linha);
        } catch (JSONException e) {
            return null;
        }
    }

    private static void escrever(Socket s, JSONObject m) {
        try {
            OutputStream out = s.getOutputStream();
            out.write((m.toString() + "\n").getBytes(StandardCharsets.UTF_8));
            out.flush();
        } catch (IOException ignorado) {
            // quem lê percebe a queda
        }
    }

    private static void fecharQuieto(Socket s) {
        if (s == null) return;
        try {
            s.close();
        } catch (IOException ignorado) {
            // já fechado
        }
    }

    static JSONObject msg(String tipo, Object... chavesEValores) {
        JSONObject o = new JSONObject();
        try {
            o.put("t", tipo);
            for (int i = 0; i + 1 < chavesEValores.length; i += 2) o.put((String) chavesEValores[i], chavesEValores[i + 1]);
        } catch (JSONException e) {
            throw new IllegalStateException(e);
        }
        return o;
    }
}
