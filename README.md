# Filósofos em Jogo

Jogo Android de revisão de Filosofia, **cooperativo em dupla** (uma dupla por celular). As questões
são escritas pelos alunos num **Google Formulário**, validadas pelo professor numa **Planilha
Google** e baixadas pelo app. Ao fim de cada sessão, o app envia o placar para a planilha.

### Por que formulários e planilhas do Google?

Para **não precisar pagar um servidor de rede**. Um jogo assim normalmente precisaria de um
servidor na internet, com banco de dados, para receber as questões, guardar os pontos e entregar
tudo aos celulares. Isso custa uma mensalidade, exige alguém para manter o servidor no ar e pesa
no orçamento de uma escola pública.

Com o Google, esse trabalho fica com ferramentas **gratuitas** que o professor já conhece:

- o **Formulário** recebe as questões dos alunos e os resultados enviados pelo app;
- a **Planilha** guarda tudo e é onde o professor valida as questões;
- o **Apps Script**, que roda de graça na conta do professor, publica as questões validadas numa
  planilha pública, de onde o app as baixa.

Assim, o jogo funciona **sem servidor próprio e sem custo**, só com uma conta Google.

```
Alunos ──► Formulário "Criar questão" ──► Planilha Gestão (aba Questões)
                                            │  professor muda Status → "Validada"
                                            ▼  (Apps Script, em até 1 min)
                                     Planilha Banco (pública): Config · Banco · Progresso
                                            │  CSV
                                            ▼
                               App Android (guarda cópia, joga offline)
                                            │  fim da sessão
                                            ▼
                       Formulário "Resultados" ──► Planilha Gestão (Resultados + Resumos)
```

Níveis do jogo: **1 · Trilhas** (questões por conceito), **2 · Ágora** (duelo de ideias),
**3 · Labirinto dos Sofistas** (duelo de falácias) e **4 · Escola de Atenas** (RPG por turnos com
os filósofos antigos).

📘 **Manual do professor:** [`guia-do-professor.pdf`](guia-do-professor.pdf) (planilhas, script,
tarefas do dia a dia, problemas comuns e glossário).

## Telas do jogo

<table>
<tr><td align="center"><img src="docs/telas/01-inicio.jpg" width="200" alt="Tela inicial: título e trilhas"><br><sub>Tela inicial: título e trilhas</sub></td><td align="center"><img src="docs/telas/02-questao.jpg" width="200" alt="Questão da trilha"><br><sub>Questão da trilha</sub></td><td align="center"><img src="docs/telas/03-missao.jpg" width="200" alt="O erro virou uma missão"><br><sub>O erro virou uma missão</sub></td><td align="center"><img src="docs/telas/04-banco.jpg" width="200" alt="Banco de questões da turma"><br><sub>Banco de questões da turma</sub></td></tr>
<tr><td align="center"><img src="docs/telas/05-conquistas.jpg" width="200" alt="Conquistas da dupla"><br><sub>Conquistas da dupla</sub></td><td align="center"><img src="docs/telas/06-niveis.jpg" width="200" alt="Níveis 2, 3 e 4"><br><sub>Níveis 2, 3 e 4</sub></td><td align="center"><img src="docs/telas/07-agora-cartas.jpg" width="200" alt="Ágora: escolher a tese"><br><sub>Ágora: escolher a tese</sub></td><td align="center"><img src="docs/telas/08-agora-objecao.jpg" width="200" alt="Ágora: a objeção"><br><sub>Ágora: a objeção</sub></td></tr>
<tr><td align="center"><img src="docs/telas/09-falacias.jpg" width="200" alt="Labirinto: as falácias"><br><sub>Labirinto: as falácias</sub></td><td align="center"><img src="docs/telas/10-labirinto-desmascarar.jpg" width="200" alt="Labirinto: desmascarar o truque"><br><sub>Labirinto: desmascarar o truque</sub></td><td align="center"><img src="docs/telas/11-rpg-pergunta.jpg" width="200" alt="Escola de Atenas: ataque especial"><br><sub>Escola de Atenas: ataque especial</sub></td></tr>
</table>

---

## Sumário

1. [Instalar o app no celular (alunos)](#1-instalar-o-app-no-celular-alunos)
2. [Montar as planilhas e formulários no Google (professor)](#2-montar-as-planilhas-e-formulários-no-google-professor)
3. [Ligar o app à planilha](#3-ligar-o-app-à-planilha)
4. [Uso no dia a dia](#4-uso-no-dia-a-dia)
5. [Compilar o app a partir do código](#5-compilar-o-app-a-partir-do-código)
6. [Executar os scripts de `ferramentas/`](#6-executar-os-scripts-de-ferramentas)
7. [Estrutura do projeto](#7-estrutura-do-projeto)

---

## 1. Instalar o app no celular (alunos)

Requisito: Android 8.0 ou mais novo.

1. Baixe o arquivo `.apk` na página **[Releases](../../releases)** deste repositório (ou receba-o
   do professor por WhatsApp ou Google Drive).
2. Toque no arquivo baixado.
3. Se o Android avisar que a instalação está bloqueada, toque em **Configurações** e ative
   **"Permitir desta fonte"** (instalar apps desconhecidos) para o navegador, o WhatsApp ou o
   Drive, o que você usou para baixar.
4. Volte e toque em **Instalar**. Se o Play Protect avisar, toque em **Instalar mesmo assim**.
5. Abra **Filósofos em Jogo**, escolha a turma e a dupla, e toque em **Jogar**.

> Sem planilha ligada, o app abre no **modo exemplo** (8 questões de demonstração) e não envia
> resultados.

Para atualizar, instale o APK novo por cima do antigo: os pontos continuam.

## 2. Montar as planilhas e formulários no Google (professor)

Feito uma vez só, em uns 5 minutos. Use, de preferência, uma conta **pessoal (@gmail.com)**:
contas institucionais costumam bloquear o compartilhamento por link.

1. Abra o arquivo [`planilha/FilosofosEmJogo.gs`](planilha/FilosofosEmJogo.gs) aqui no GitHub,
   clique em **Raw** e copie todo o texto (Ctrl+A, Ctrl+C).
2. Entre em <https://script.google.com> e clique em **Novo projeto**.
3. Apague o que estiver no editor, **cole** o script e salve (Ctrl+S).
4. (Opcional) Ajuste o bloco `CONFIG` no começo do arquivo: turmas, número de duplas, pontos.
5. No alto, escolha a função **`instalar`** e clique em **Executar**.
6. O Google pede autorização: **Revisar permissões** › escolha a conta › **Avançado** ›
   **Acessar Filósofos em Jogo (não seguro)** › **Permitir**. O aviso aparece porque o script é
   seu e não foi publicado; é normal.
7. Ao terminar, abra o **Registro de execução**: lá estão os links. Na pasta **Filósofos em
   Jogo** do seu Drive ficam:
   - **Filósofos em Jogo — Gestão** (só sua): questões, resultados, resumos, turmas e trilhas,
     com o menu "Filósofos em Jogo";
   - **Filósofos em Jogo — Banco (público)**: o que o app baixa;
   - os formulários **Criar questão** e **Resultados** (e os da Ágora e do Labirinto);
   - **Filósofos em Jogo — Ranking da escola**.

**Já instalou uma versão anterior do script?** Cole a versão nova por cima (apague tudo e cole),
salve e execute **`atualizarInstalacao`**. Ela cria só o que faltar; nada é apagado.

## 3. Ligar o app à planilha

Escolha um dos dois jeitos:

- **No celular:** no app, toque em **⋮ › Configurar planilha** e cole o link da planilha
  **Filósofos em Jogo — Banco (público)**.
- **No código (vale para todos os celulares):** coloque o ID da planilha pública em
  `app/src/main/res/values/strings.xml`, na linha `planilha_id`, e compile o app de novo
  ([seção 5](#5-compilar-o-app-a-partir-do-código)). O ID é a parte do link entre `/d/` e `/edit`.

## 4. Uso no dia a dia

- **Questões novas** chegam na aba **Questões** da Gestão com Status `Rascunho`. Mude para
  `Em revisão` (revisão por pares) e depois para **`Validada`**: em até 1 minuto ela entra no app.
- **Turmas e duplas:** aba **Turmas** da Gestão (uma turma por linha na coluna A; número de duplas
  em B2). O formulário e o app se atualizam sozinhos.
- **Trilhas e conceitos:** aba **Trilhas** da Gestão. Coluna "Ativa" = **Sim** põe a trilha no
  jogo; **Não** tira (sem apagar pontos nem questões).
- **Ranking:** a planilha "Ranking da escola" se refaz sozinha. Para mostrar aos alunos:
  Compartilhar › "Qualquer pessoa com o link" › Leitor.
- **Zerar a pontuação** ou **zerar tudo:** menu **Filósofos em Jogo** da Gestão (pede confirmação).
- **Mudou pontos, patentes ou rodadas no `CONFIG`?** Salve e execute `atualizarConfiguracao`.
- **Sem internet**, o app joga com a última cópia do banco e guarda os resultados para enviar depois.

Os detalhes de cada tarefa estão no [manual do professor](guia-do-professor.pdf).

## 5. Compilar o app a partir do código

### Requisitos

- **JDK 17** (no Debian/Ubuntu: `sudo apt install openjdk-17-jdk`)
- **Android SDK** com a plataforma 35. O jeito mais simples é instalar o
  [Android Studio](https://developer.android.com/studio), que já traz o SDK.
- **Git**

### Passo a passo

1. Baixe o código:
   ```sh
   git clone https://github.com/alexandreafz/Filosofos-em-Jogo.git
   cd Filosofos-em-Jogo
   ```
2. Diga ao Gradle onde está o SDK. Crie o arquivo `local.properties` na pasta do projeto com a
   linha (troque pelo seu caminho; o Android Studio cria este arquivo sozinho):
   ```properties
   sdk.dir=/home/SEU_USUARIO/Android/Sdk
   ```
3. Rode os testes (opcional):
   ```sh
   ./gradlew testDebugUnitTest
   ```
4. Gere o APK:
   ```sh
   ./gradlew assembleDebug
   ```
   O arquivo sai em `app/build/outputs/apk/debug/app-debug.apk`.
5. Instale no celular: copie o APK para ele e siga a [seção 1](#1-instalar-o-app-no-celular-alunos),
   ou, com o celular ligado por USB e a depuração USB ativada:
   ```sh
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

No Windows, use `gradlew.bat` no lugar de `./gradlew`. Pelo Android Studio: **File › Open**, escolha
a pasta do projeto e clique em **Run ▶**.

### Versão para distribuir (assinada)

A chave de assinatura fica em `keystore/` e **não** está no GitHub. Com ela no lugar
(`keystore/filosofos.jks` e `keystore/keystore.properties`):

```sh
./gradlew assembleRelease
cp app/build/outputs/apk/release/app-release.apk dist/filosofos-em-jogo-<versão>.apk
```

Antes, aumente `versionCode` e `versionName` em `app/build.gradle.kts`. Guarde uma cópia da chave:
sem ela, não dá para atualizar o app já instalado nos celulares (seria preciso desinstalar, e os
pontos guardados no celular se perderiam).

## 6. Executar os scripts de `ferramentas/`

Os scripts regravam o conteúdo que vem dentro do app (CSV, ícones) e os exemplos embutidos no
Apps Script. **Só é preciso rodá-los se você mudar esse conteúdo.** Rode todos **a partir da pasta
do projeto**.

### Requisitos

| Programa | Para quê | Instalar (Debian/Ubuntu) |
|---|---|---|
| Python 3 | todos os `.py` | `sudo apt install python3` |
| Node.js | simulador da planilha | `sudo apt install nodejs` |
| Inkscape | PNG das insígnias e dos ícones | `sudo apt install inkscape` |
| LibreOffice | PDF do documento das falácias | `sudo apt install libreoffice` |
| Google Chrome | PDF do manual do professor | <https://www.google.com/chrome> |

Os scripts Python usam só a biblioteca padrão: não é preciso `pip install`.

### Os scripts

| Comando | O que faz |
|---|---|
| `python3 ferramentas/agora/baralho.py` | Regrava o baralho da **Ágora** (`app/src/main/assets/baralho/*.csv`) e o `BARALHO_EXEMPLO` do script. |
| `python3 ferramentas/labirinto/falacias.py` | Regrava as 24 falácias e os 48 argumentos do **Labirinto** (`app/src/main/assets/falacias/`) e o `FALACIAS_EXEMPLO` do script. |
| `python3 ferramentas/labirinto/icones.py [pasta]` | Desenha os ícones das falácias (`res/drawable/falacia_*.xml`). Com `pasta`, grava uma prévia `falacias.svg` nela. |
| `python3 ferramentas/labirinto/documento.py` | Gera o documento do professor com as falácias e as respostas (`labirinto-dos-sofistas-falacias.pdf`). Use `--sem-pdf` para não chamar o LibreOffice. |
| `python3 ferramentas/insignias/gerar.py [pasta]` | Desenha as insígnias (`res/drawable/insignia_*.xml`) e o PNG delas no script (para o ranking). Com `pasta`, grava a prévia `insignias.svg`. |
| `python3 ferramentas/rpg/personagens.py` | Regrava os filósofos do RPG **Escola de Atenas** (`app/src/main/assets/rpg/personagens.csv`). |
| `python3 ferramentas/exemplo/gerar.py ferramentas/exemplo app/src/main/assets/exemplo` | Regrava as questões do **modo exemplo** a partir de `ferramentas/exemplo/dados.py`. |
| `node ferramentas/simular-planilha.js app/src/test/resources/simulado` | Roda o Apps Script contra uma imitação do Google e grava os CSV que ele produziria, usados pelos testes. Rode depois de mudar o `.gs`. |
| `bash ferramentas/guia/gerar.sh` | Gera `guia-do-professor.pdf` a partir de `ferramentas/guia/guia-do-professor.html`. |

### Exemplo: mudar uma falácia

```sh
# 1. edite o texto em ferramentas/labirinto/falacias.py
python3 ferramentas/labirinto/falacias.py        # regrava os CSV do app e o script
python3 ferramentas/labirinto/documento.py       # refaz o PDF do professor
node ferramentas/simular-planilha.js app/src/test/resources/simulado
./gradlew testDebugUnitTest                      # confere se está tudo certo
./gradlew assembleDebug                          # novo APK
```

Se o script `.gs` mudou, cole a versão nova no Apps Script e execute `atualizarInstalacao`
([seção 2](#2-montar-as-planilhas-e-formulários-no-google-professor)).

## 7. Estrutura do projeto

| Caminho | O que é |
|---|---|
| `app/src/main/java/com/alexandre/filosofos/` | o app, em Java puro (sem AndroidX) |
| `app/src/main/assets/` | conteúdo embutido: exemplo, baralho da Ágora, falácias, personagens do RPG |
| `app/src/test/` | testes de unidade e os CSV da planilha simulada |
| `planilha/FilosofosEmJogo.gs` | Apps Script que monta formulários e planilhas e sincroniza |
| `ferramentas/` | scripts que geram conteúdo, ícones e documentos ([seção 6](#6-executar-os-scripts-de-ferramentas)) |
| `jogo-das-falacias/` | as 24 cartas originais (PNG), fonte do nível 3 |
| `guia-do-professor.pdf` | manual do professor |
| `labirinto-dos-sofistas-falacias.pdf` | as falácias e os argumentos, com as respostas, para o professor |

## Limites conhecidos

- O envio de resultados usa o endereço `formResponse` do Google Forms. Funciona há anos, mas não é
  uma API oficial.
- A planilha pública (com os gabaritos das questões validadas) pode ser lida por quem tiver o link.

## Autores e licença

Feito por:

- **Alexandre Ferreira:** criação do jogo, desenvolvimento de mecânicas, criação e revisão de
  questões — <https://github.com/alexandreafz/alexandreafz>.
  Contato: [ab4kzcmju@mozmail.com](mailto:ab4kzcmju@mozmail.com).
- **Jesus Pearce:** idealizador, desenvolvimento de mecânicas, criação e revisão de questões.
  Produto educacional da sua pesquisa de mestrado.

Os créditos também aparecem no app, em **⋮ › Sobre**.

Distribuído sob a [Licença Creative Commons Atribuição-NãoComercial 4.0 (CC BY-NC 4.0)](LICENSE):
pode usar, copiar e adaptar, citando os autores e sem fins comerciais.

*As cartas de falácias vêm do projeto [Your Logical Fallacy Is](https://yourlogicalfallacyis.com)
(licença CC BY-NC). As definições, as explicações e os argumentos foram reescritos para a escola.*
