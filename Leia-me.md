# Filósofos em Jogo

Jogo Android de revisão **cooperativo em dupla** (uma dupla por celular). As questões são escritas
pelos alunos num **Google Formulário**, validadas pelo professor numa **Planilha Google** e baixadas
pelo app como CSV. Ao fim de cada sessão, o app envia o placar para outro formulário, o de resultados.
Não há servidor próprio nem custo.

Base: `filosofos-em-jogo-telas-do-quiz-mockup-.pdf` e `resumo_produto_educacional_filosofos_em_jogo.pdf`.
A análise de pré-requisitos está em `analise-prerequisitos-filosofos-em-jogo.odt`.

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

## Passo a passo para colocar no ar (professor)

1. **Google:** abra `planilha/FilosofosEmJogo.gs` e siga as instruções do topo do arquivo:
   script.google.com › Novo projeto › colar › Executar `instalar` › autorizar.
   Use a conta pessoal (@gmail.com), porque contas institucionais costumam bloquear o
   compartilhamento por link.
2. O script cria, na pasta **Filósofos em Jogo** do Drive:
   - **Filósofos em Jogo — Gestão**, só sua. Abas: Leia-me, Questões, Resultados, Resumo das
     duplas, Resumo dos conceitos, Resumo das questões, Turmas, Trilhas. Tem também o menu
     "Filósofos em Jogo".
   - **Filósofos em Jogo — Banco (público)**: Config, Banco e Progresso, legível por quem tem o link.
   - formulário **Criar questão**, com uma seção por trilha e a lista de conceitos de cada uma;
   - formulário **Resultados**, preenchido pelo app;
   - **Filósofos em Jogo — Ranking da escola**, só sua até você compartilhar. Abas **Duplas** e
     **Turmas**; se refaz sozinha a cada resultado (e a cada 10 min).
3. **Ligar o app à planilha:** mande o link da planilha pública para recompilar o app
   com ela embutida (`app/src/main/res/values/strings.xml`, `planilha_id`). Ou, no próprio app:
   ⋮ › Configurar planilha › colar o link.
4. **Alunos:** recebem o APK (`dist/filosofos-em-jogo-<versão>.apk`) por WhatsApp ou Drive e
   instalam, permitindo "instalar apps desconhecidos". Recebem também o link do formulário
   (ou usam ⋮ › Criar questão no app, que já preenche turma, dupla, trilha e conceito).
5. **Validar questões:** na aba Questões, Status `Rascunho` → `Em revisão` (revisão por pares,
   anotando a dupla em "Revisado por") → `Validada`. Corrija o texto direto na célula, se precisar.

**Turmas e número de duplas:** aba **Turmas** da planilha de gestão (uma turma por linha na
coluna A; duplas por turma em B2). Ao editar, o formulário e a Config do app se atualizam sozinhos
(também pelo menu Filósofos em Jogo › Aplicar as turmas agora).
Mudou pontos, patentes ou rodadas? Edite `CONFIG` no script e execute `atualizarConfiguracao`.

**Trilhas e conceitos:** aba **Trilhas** da gestão. A trilha começa na linha com o nome (coluna A)
e segue nas linhas de baixo, com A vazia, um conceito por linha (D = conceito, E = definição).
- **Nova trilha:** escreva nome, subtítulo e conceitos com "Ativa" vazia. Quando estiver pronta,
  mude "Ativa" para **Sim**: o script cria a seção dela no formulário (antes de "A questão"),
  põe na pergunta "Trilha" e na Config do app, sozinho e em até 1 minuto.
- **Desativar:** "Ativa" = **Não**. Sai do formulário, do app, do banco e do ranking; questões,
  pontos e resultados ficam guardados. **Sim** de novo traz de volta. Não se apaga trilha.
- Não troque o nome de uma trilha que já está no jogo: o nome liga questões e pontos a ela.
- Instalou antes da aba Trilhas? Cole o script novo e execute `adicionarAbaTrilhas` uma vez.

**Zerar** (menu Filósofos em Jogo da gestão; os dois pedem confirmação):
- **Zerar a pontuação…**: o script troca o `codigo` da Config. Resultados com o código velho
  deixam de contar (ficam na aba Resultados), então Progresso, resumos e ranking recomeçam. Cada
  celular, ao se atualizar, vê o código novo e apaga os pontos e o histórico das duplas e a fila
  de envio (avisa "Pontuação zerada"). Questões continuam.
- **Zerar tudo…** (é preciso escrever ZERAR): guarda uma cópia das abas Questões e Resultados
  numa planilha "Filósofos em Jogo — Arquivo <data>" na mesma pasta, apaga as linhas das duas
  abas e as respostas dos dois formulários, zera a pontuação e envia de novo as 6 questões de
  exemplo de Kant (Q0001–Q0006, já validadas). Turmas e trilhas continuam. Kant precisa estar ativa.
- Rodados pelo editor do script, os dois param com aviso: só funcionam pelo menu.

**Ranking da escola:** pontos de cada dupla = soma dos pontos nas trilhas (os mesmos do app).
Aba Duplas: posição (🥇🥈🥉 e pódio colorido; empate divide a posição), turma, dupla, **insígnia**
(imagem na célula, a mesma do app; os PNG ficam embutidos no script em `INSIGNIAS_PNG`, gerados
por `ferramentas/insignias/gerar.py`; se o Google recusar a imagem, entram os símbolos ❓ 🏮 🔥 🌿 🦉
e o motivo vai para o registro de execução), título,
pontos, pontos por trilha, sessões e % de acertos de primeira. Aba Turmas: soma dos pontos das
duplas, duplas que jogaram, média por dupla e melhor dupla. Cores do app (azul-noite e laranja).
Para mostrar aos alunos: Compartilhar › "Qualquer pessoa com o link" › Leitor.
Instalou antes do ranking? Cole o script novo e execute `adicionarRanking` uma vez.

**Ágora (nível 2) pela planilha:** o mesmo caminho das questões. Os alunos escrevem **confrontos**
(a objeção que um filósofo faria à tese de outro: pergunta, alternativa certa, 3 erradas, explicação
e, se quiserem, a síntese do empate) no formulário **"Ágora: criar confronto"**, aberto pelo botão
"Criar um confronto" dentro da Ágora, com turma e dupla preenchidas. Eles chegam na aba
**Confrontos** da Gestão como Rascunho e são validados igual às questões (IDs C0001…). O
professor cuida das **cartas** (aba **Cartas**: filósofo, tese, corrente, resumo, duas afirmações
típicas, contra quem tem vantagem, Ativa Sim/Não; editar atualiza as listas do formulário) e das
**sínteses** (aba **Sínteses**). A planilha pública ganha as abas Cartas, Confrontos e Sínteses, que
o app baixa junto com o banco. Sem baralho da turma (menos de 2 cartas), a Ágora usa o que vem no
app. Os 12 confrontos e as 9 sínteses de hoje entram como exemplo (`adicionarConfrontosDeExemplo`,
sem repetir). Instalação existente: colar o script e executar **`adicionarAgora`** uma vez.

**Labirinto dos Sofistas (nível 3) pela planilha:** o mesmo caminho. Os alunos escrevem
**argumentos falaciosos** (uma fala que comete uma falácia, e por que é essa falácia) no formulário
**"Labirinto: criar argumento"**, aberto pelo botão "Criar um argumento falacioso" dentro do
Labirinto. Eles chegam na aba **Argumentos** da Gestão (IDs A0001…) e são validados como as
questões. O professor cuida das **falácias** na aba **Falácias** (nome, definição, categoria,
explicação, Ativa Sim/Não). A planilha pública ganha as abas Falácias e Argumentos. Os 48
argumentos de exemplo entram por `adicionarArgumentosDeExemplo`, sem repetir. Instalação
existente: colar o script e executar **`adicionarLabirinto`** uma vez.

**Celulares (registro e desativação):** a planilha separada **"Filósofos em Jogo — Celulares"**
(só do professor) responde a duas coisas: **quantos celulares usam o app** e **como desligar um
deles**.
- **Registro:** cada celular se registra sozinho pelo formulário "Registro de celulares
  (preenchido pelo app)", quando o app se atualiza com internet, no máximo a cada 6 horas. Vão o
  código do aparelho (o ANDROID_ID, que fica igual se o app for reinstalado), o modelo, o Android,
  a versão do app, a turma, a dupla e o estado. Nada pessoal.
- **Aba Celulares:** uma linha por aparelho, com primeiro registro, último contato e número de
  registros. No topo, o resumo: registrados, ativos, desativados e quantos usaram o app nos últimos
  30 dias.
- **Ativo = Não:** o código vai para a Config pública (linhas `bloqueado`). Na próxima atualização,
  o app daquele celular **apaga questões, Config e baralhos** e mostra "Este celular foi desativado
  pelo professor". Os **pontos e as conquistas ficam**.
- **Ativo = Sim de novo:** o app baixa tudo e a dupla continua de onde parou.
- **Celular novo:** o script escolhe pelo `CONFIG.celularesNovos`:
  - `'liberado'` (padrão): entra como **Sim** e funciona na hora;
  - `'pendente'`: entra como **Pendente** e só funciona depois do seu **Sim**. A Config publica a
    lista dos liberados, e qualquer celular fora dela, inclusive um formatado ou um que nunca se
    registrou, mostra "Este celular está esperando a liberação do professor", mas se registra
    para aparecer na planilha.
  - Para trocar: mudar o `CONFIG` e executar `atualizarConfiguracao`.
  - "Pendente" na planilha faz o celular esperar em qualquer modo.
- A coluna "Observação do professor" é preservada.
- **Instalação existente:** colar o script e executar **`adicionarCelulares`** uma vez.

**Questões de exemplo:** a função `adicionarQuestoesDeTeste` envia **6 questões completas por
trilha** (Kant, Rousseau, Marx e Byung-Chul Han; 24 ao todo, com comentários, pista e missão,
cobrindo os 5 conceitos de cada trilha) pelo formulário e já as valida (marcadas "Questão de
teste" na coluna Observação). Só manda as das trilhas ativas e **não repete** as que já estão na
aba Questões: quem já tinha as 6 de Kant pode executar de novo e recebe só as 18 novas.
`removerQuestoesDeTeste` muda todas as de exemplo para "Rejeitada" (saem do jogo). As de
Rousseau, Marx e Han foram escritas em 22/10/2026: **revisar antes de usar**.
Se alguma de exemplo ficar em Rascunho, basta executar `adicionarQuestoesDeTeste` de novo: ela
valida as que ficaram para trás.

## Regras do jogo (valores padrão; ficam em CONFIG e chegam ao app pela aba Config)

- Sessão de **6 rodadas** numa trilha. O app escolhe primeiro as questões que a dupla nunca viu,
  depois as que errou, depois as que acertou.
- Pontos: nível 1 = **40**, nível 2 = **60**, nível 3 = **80**.
- Errou de primeira: aparece **"O erro virou uma missão"**, com o comentário da alternativa
  escolhida, a **pista** e a **missão de retorno**. A **nova tentativa vale 50%**. "Ver o conceito"
  mostra a definição e permite revelar a resposta.
- Patentes por trilha: **Curioso** (1), **Aprendiz** (150), **Avançado** (350), **Mestre** (600).
  O "Título atual" é o da trilha com mais pontos.
- **Questão repetida** (que a dupla já respondeu numa sessão anterior) vale **50%** dos pontos
  (`CONFIG.repetida`, linha `repetida` da Config); a nova tentativa vale metade disso. O app mostra
  "· repetida" no alto da questão e quanto ela vale.
- **Insígnias** (por dupla): uma por patente, em medalhas de metal: Curioso = ponto de interrogação
  e Aprendiz = lanterna de Diógenes (**bronze**), Avançado = tocha e Mestre = coroa de louros
  (**prata**; a de Mestre mais clara). A máxima é a **coruja de Minerva**, a única de **ouro**, com
  raios de sol, aro em relevo, coroa de louros gravada e brilhos (e 15% maior), para quem for
  Mestre em **todas as trilhas ativas**; no ranking o título vira "🦉 Coruja de Minerva".
  Aparecem no cartão do título (tocar abre a lista), ao lado da patente de cada trilha, no cartão
  "Nova patente" e em **⋮ › Conquistas** (antes "Insígnias"). Com mais de 4 patentes, a última
  é sempre a dos louros.
- **Nível 2: a Ágora.** Depois da coruja, a lista de Conquistas mostra a insígnia da **Ágora**
  (templo grego de mármore num disco azul com aro de ouro e os balões azul e laranja das duplas),
  com cadeado até ser liberada. A Ágora é **liberada junto com a coruja** (Mestre em todas as
  trilhas). Na tela inicial, abaixo das trilhas, há o cartão "Nível 2 · Ágora": com cadeado,
  mostra "Mestre em X de N trilhas"; liberado, abre a **Ágora** (`AgoraActivity`), o antigo app
  Ágora: Duelo de Ideias fundido a este, com duelo num celular só ou em rede (2 ou 4 celulares).
  **A qualquer momento a dupla volta às trilhas** ("‹ Voltar às trilhas (nível 1)" ou o botão
  voltar do celular). O professor pode liberar a Ágora para todas as duplas: `CONFIG.agoraLivre =
  true` e executar `atualizarConfiguracao` (linha `agora_livre` da Config).
- **Nível 3: o Labirinto dos Sofistas** (nome escolhido pelo professor). É um duelo de
  **falácias**, com a mesma estrutura da Ágora: num celular só ou em rede (2 ou 4 celulares, com
  consenso).
  - **Liberação:** depois de **concluir 3 duelos na Ágora**, vencendo ou não
    (`CONFIG.duelosNivel3`). Cada celular conta os duelos da dupla dele (`Dupla.duelosAgora`).
    O professor pode liberar para todos: `CONFIG.labirintoLivre = true`.
  - **Regras:** cada dupla recebe 3 cartas de falácia e escolhe, escondida, qual vai usar. A outra
    dupla recebe um **argumento** que comete essa falácia e precisa **desmascará-la** entre 4
    nomes: desmascarar vale **2**, e enganar a outra dupla (ela errar) vale **+1**. As cartas
    **só aparecem no resultado**, porque são a resposta.
  - **Cartas:** 24 falácias, das cartas em `jogo-das-falacias/`, do projeto "Your Logical Fallacy
    Is" (CC BY-NC; o crédito está em ⋮ › Sobre). Definições, explicações e **48 argumentos** foram
    reescritos para a escola. Cada carta tem um **ícone próprio** (`falacia_<id>.xml`) num disco
    da cor da categoria: coral para ataque à pessoa, laranja para apelo indevido, azul para causa e
    acaso, lilás para truque de debate.
  - **Na tela inicial e em Conquistas:** a insígnia do **Labirinto** (labirinto circular de ouro em
    disco verde-esmeralda) e o cartão "Nível 3", com cadeado e "X de 3 duelos".
- **Nível 4: a Escola de Atenas** (nome provisório; é o quadro de Rafael que reúne os filósofos). É um
  **RPG por turnos** em que cada filósofo luta com os poderes da própria teoria. Ideia do professor;
  criação do Alexandre.
  - **Liberação:** depois de **concluir 3 duelos no Labirinto** (`CONFIG.duelosNivel4`; cada celular
    conta em `Dupla.duelosLabirinto`). O professor pode liberar para todos: `CONFIG.nivel4Livre = true`.
  - **Personagens (a partir da 1.6.0):** só **filósofos antigos**, 9, em ordem cronológica (é a
    ordem da campanha): Tales, Pitágoras, Heráclito, Parmênides, Empédocles, Demócrito, Sócrates,
    Platão e Aristóteles (`ferramentas/rpg/personagens.py` → `assets/rpg/personagens.csv`). Cada um
    tem escola, ataque especial, habilidade, vantagem histórica e 6 afirmações (as perguntas). Na
    1.5.x, o elenco era Sócrates, Platão, Aristóteles, Descartes, Hume e Nietzsche.
  - **Jogadas:**
    - **golpe simples:** depois dele, espera **3 turnos** (`CONFIG.esperaGolpe`; 0 = sem espera),
      para a dupla usar o especial, ou seja, responder perguntas;
    - **ataque especial:** antes dele, a dupla responde "qual destas afirmações é de…". Se houver
      questões de uma trilha com o nome do filósofo (por exemplo, uma trilha "Platão"), metade das
      vezes vem uma delas. Acertou, o golpe sai inteiro, com o efeito; errou, sai fraco;
    - **habilidade:** sem pergunta, depois espera 3 turnos.
  - **Escolas:** **Physis**, os que buscam o princípio na natureza (Tales, Heráclito, Empédocles,
    Demócrito); **Logos**, os que confiam na razão acima dos sentidos (Pitágoras, Parmênides, Platão);
    **Ágora**, a filosofia das coisas humanas (Sócrates, Aristóteles).
  - **Vantagens** (×1,5):
    - de escola: Logos > Physis > Ágora > Logos;
    - históricas: Pitágoras × Tales, Heráclito × Pitágoras (que ele criticou), Parmênides ×
      Heráclito, Empédocles × Tales, Demócrito × Parmênides, Platão × Heráclito e Aristóteles ×
      Platão.
  - **Efeitos:** cego, confuso, escudo, defesa, força e resistência (fica com 1 ponto uma vez: a
    habilidade de Parmênides). O ataque de Demócrito atravessa escudo e defesa. As
    regras estão em `Batalha.java`.
  - **Modos:**
    - **Campanha:** a dupla contra o computador, um adversário por vez, em ordem cronológica
      (progresso em `Dupla.rpgCampanha`).
    - **Duelo entre duplas:** num celular só (`BatalhaActivity`) ou em rede, com 2 ou 4 celulares e
      consenso (`PartidaRpg` + `RpgRedeActivity`, a mesma rede da Ágora). Em rede, cada dupla escolhe
      o filósofo no próprio celular e só a dupla da vez vê a pergunta.
  - **Insígnia de ouro** da Escola de Atenas: arco clássico com duas penas cruzadas, disco bordô.
- **Banco de questões** saiu da tela inicial: agora fica em **⋮ › Banco de questões**. Na tela
  inicial ficou só o botão Jogar.
- **Mapa de acertos e erros** no fim: acertos, erros, pontos, domínio por conceito (acertos de
  primeira em todas as sessões da dupla) e o conceito para revisar, com "Criar questão sobre este conceito".
- Progresso fica no celular, por dupla. Celular compartilhado: ⋮ › Trocar de dupla. Se a dupla
  trocar de celular, os pontos voltam pela aba Progresso (o app fica com o maior valor).
- Sem internet: joga com a última cópia do banco, e os resultados esperam numa fila.

## Estrutura

| Caminho | O que é |
|---|---|
| `app/src/main/java/com/alexandre/filosofos/` | app em Java puro, sem AndroidX (como o Testes) |
| ↳ `MainActivity` | tela inicial: título atual, trilhas, menu ⋮ |
| ↳ `JogoActivity` | sessão: pergunta, acerto, missão, mapa |
| ↳ `BancoActivity` | banco da turma por conceito, com gabarito comentado |
| ↳ `Config`, `Questao`, `Csv` | leitura das abas Config e Banco |
| ↳ `Sessao`, `Dupla` | regras, pontos, patentes, histórico da dupla |
| ↳ `Dados` | download, cache, fila de envio de resultados, zerar quando o código muda |
| ↳ `Insignia` | conquistas: insígnia de cada patente, coruja de Minerva, Ágora (nível 2) |
| ↳ `AgoraActivity` | Ágora, nível 2: nomes das duplas, cartas, duelo num celular só ou em rede, voltar às trilhas |
| ↳ `Baralho`, `Duelo`, `CartaView`, `DueloActivity` | o duelo de ideias (vindo do projeto Ágora) |
| ↳ `Partida`, `Rede`, `RedeActivity`, `PartidaActivity` | duelo em rede local, com 2 ou 4 celulares e consenso |
| `app/src/main/assets/baralho/` | baralho Teoria do conhecimento (`cartas`, `confrontos`, `sinteses`.csv) |
| ↳ `Personagem`, `Batalha` | RPG (nível 4): os filósofos e o motor da batalha por turnos (sem Android, testável) |
| ↳ `RpgActivity`, `BatalhaActivity`, `PersonagemView` | Escola de Atenas: entrada (campanha e duelo), batalha num celular só, cartão do filósofo |
| ↳ `PartidaRpg`, `RpgRedeActivity` | o RPG em rede (2 ou 4 celulares, consenso) |
| `ferramentas/rpg/personagens.py` | os filósofos do RPG; regrava `assets/rpg/personagens.csv` |
| `ferramentas/labirinto/falacias.py` | as 24 falácias e os 48 argumentos; regrava `assets/falacias/` e o `FALACIAS_EXEMPLO` do script |
| `limites.txt` | estimativa de quantos usuários o sistema suporta (limites do Google) e o que fazer se precisar de mais |
| `guia-do-professor.pdf` | guia para leigos (11 páginas): cada planilha, o script, tarefas do dia a dia, instalar numa conta nova, versões novas, lista das funções, problemas comuns, glossário; fonte `ferramentas/guia/guia-do-professor.html`, gerar com `ferramentas/guia/gerar.sh` |
| `labirinto-dos-sofistas-falacias.odt` / `.pdf` | documento para o professor: as 24 falácias (ícone, categoria, definição, explicação) e os 48 argumentos com as respostas; gerado por `ferramentas/labirinto/documento.py` |
| `ferramentas/labirinto/icones.py` | desenha os 24 ícones das falácias (`res/drawable/falacia_*.xml`) |
| `jogo-das-falacias/` | as 24 cartas originais (PNG), fonte do nível 3 |
| `ferramentas/agora/baralho.py` | o baralho de exemplo; regrava os CSV do app e o `BARALHO_EXEMPLO` do script |
| `app/src/main/assets/exemplo/` | 8 questões de demonstração (modo exemplo, sem planilha) |
| `planilha/FilosofosEmJogo.gs` | Apps Script que monta formulários e planilhas e sincroniza |
| `ferramentas/simular-planilha.js` | roda o Apps Script contra uma imitação do Google e grava os CSV em `app/src/test/resources/simulado/` |
| `ferramentas/insignias/gerar.py` | desenha os símbolos das insígnias → `res/drawable/insignia_*.xml` (e uma prévia SVG) |
| `ferramentas/exemplo/` | `dados.py` (conceitos e questões de exemplo) e `gerar.py` |
| `keystore/` | chave de assinatura própria (fora do git; **guarde uma cópia**) |
| `dist/` | APKs prontos |

## Compilar e testar

```sh
node ferramentas/simular-planilha.js          # depois de mexer no .gs
./gradlew --offline testDebugUnitTest         # 56 testes (CSV, Config, Banco, Sessão, insígnias, planilha simulada, duelo, partida em rede)
./gradlew --offline assembleRelease           # app/build/outputs/apk/release/app-release.apk
cp app/build/outputs/apk/release/app-release.apk dist/filosofos-em-jogo-<versão>.apk
```

Para uma nova versão, aumente `versionCode` e `versionName` em `app/build.gradle.kts`.
Perder a chave em `keystore/` impede atualizar o app já instalado nos celulares.

## Limites conhecidos

- O Apps Script foi testado só contra uma **imitação** do Google (`ferramentas/simular-planilha.js`).
  A primeira execução real pode precisar de ajuste.
- O envio de resultados usa o endereço `formResponse` do Google Forms. Funciona há anos, mas não é
  uma API oficial.
- A planilha pública (com os gabaritos das questões validadas) pode ser lida por quem tiver o link.
- Até o app ser ligado à planilha, ele roda no **modo exemplo** e não envia resultados.

## Ideia em discussão: percurso por períodos da história da filosofia (só ideia, nada feito)

Também em **`ideias.txt`**, na pasta do projeto: o arquivo separado das ideias guardadas.

Proposta do professor (24/10/2026): organizar as trilhas em **períodos**, em sequência, com um
**jogo de passagem** entre um período e o seguinte, do tipo da Ágora (nível 2) e do Labirinto
(nível 3). A **coruja de Minerva** só viria com a pontuação em **todas** as trilhas de todos os
períodos.

**Períodos:**
1. Pré-socráticos
2. Filosofia antiga
3. **Filosofia medieval**: o professor acrescentou e colocou ali as **falácias** (o Labirinto dos
   Sofistas). Combina com a lógica escolástica e a *disputatio* medievais, que estudavam as falácias
   (por exemplo, o tratado *De fallaciis*).
4. Filosofia moderna
5. Contemporânea 1
6. Contemporânea 2

**Encaixe com o que já existe**:
- Kant e Rousseau na moderna, Marx na contemporânea 1, Byung-Chul Han na contemporânea 2.
- O baralho atual da Ágora, "Teoria do conhecimento", serve de passagem da moderna.
- A Ágora com um baralho antigo (Sócrates, Platão, Aristóteles, helenísticos) pode ser a passagem
  da antiga.
- Na medieval, além das falácias, cabe um duelo de fé e razão: Agostinho, Tomás, Anselmo × Gaunilo,
  Ockham.

**Cuidados levantados:**
- O volume de conteúdo é grande; talvez o percurso dure mais de um ano letivo, ou seja liberado
  aos poucos.
- O currículo do professor nem sempre é cronológico: liberar cada período pelos pontos **ou pelo
  professor**, numa coluna na planilha.
- **Uma insígnia por período concluído**, para a coruja não ficar distante demais. Ideias: Arché
  (pré-socráticos), Academia (antiga), navalha de Ockham ou manuscrito (medieval).
  **Decisão do professor (24/10):** sim. Ao passar por cada período, o estudante recebe uma insígnia
  **bem bonita, de ouro** (no nível da coruja, da Ágora e do Labirinto, não de bronze ou prata).
- Mestre em todas as trilhas fica difícil com poucas questões: rever a exigência da coruja ou os
  limites das patentes.
- Parte técnica:
  - coluna **Período** na aba Trilhas e uma aba de períodos (ordem, nome, jogo de passagem,
    liberação);
  - um baralho por passagem (planilha e alunos);
  - tela inicial como **mapa por períodos**. Hoje os níveis 2 e 3 são fixos: seria uma
    reorganização média.
- Sugestão: começar com 2 períodos completos, testar com uma turma e ir acrescentando.

## Ideia em discussão: insígnias (seções 1 e a coruja já feitas; 2, 3 e 4 não)

Proposta do professor: uma insígnia para cada patente. A máxima é a **coruja**, para quem
for **Mestre em todas as trilhas**. É a coruja de Minerva, símbolo da sabedoria (Hegel: "a coruja
de Minerva só alça voo ao entardecer", isto é, depois do percurso inteiro).

**1. Insígnias das patentes (iguais em todas as trilhas)**

| Patente | Insígnia | Por quê |
|---|---|---|
| Curioso | ponto de interrogação ou olho aberto | Platão e Aristóteles: a filosofia começa com o espanto (*thaumazein*) |
| Aprendiz | lanterna de Diógenes | quem procura, ainda no caminho |
| Avançado | tocha | a luz do esclarecimento; também lembra a saída da caverna |
| Mestre | coroa de louros | o prêmio grego dos vencedores |
| Mestre em todas | **coruja de Minerva** | ideia do professor |

**2. Insígnias de Mestre de cada trilha (alternativa mais pessoal)**

- **Kant:** céu estrelado ("O céu estrelado acima de mim e a lei moral dentro de mim").
- **Rousseau:** corrente partida ("O homem nasce livre, e por toda parte encontra-se a ferros").
- **Marx:** engrenagem (trabalho e produção; mais neutra que outros símbolos, que podem gerar
  polêmica na escola).
- **Byung-Chul Han:** jardim ou flor (*Louvor à Terra*; o contrário do cansaço, a vida contemplativa).

**3. Conquistas pelo jeito de jogar** (premiam a atitude, não só o acerto)

- **Fênix:** acertar na nova tentativa depois de errar (por exemplo, 5 vezes). O "erro virou
  missão" em forma de prêmio.
- **Sapere aude:** 5 acertos de primeira seguidos.
- **Saída da caverna:** completar a primeira sessão.
- **Sísifo:** jogar 10 sessões (a persistência, à la Camus).
- **Lanterna acesa:** responder todas as questões do banco de uma trilha.

**4. Conquistas de autoria** (o pilar do banco de questões)

- **Parteira de ideias** (a maiêutica de Sócrates): ter uma questão validada pelo professor.
- **Ágora:** revisar questões de outras duplas.
- **Navalha de Ockham:** registrar no formulário um erro de IA encontrado e corrigido (a auditoria
  crítica de IA do resumo do produto).

**Pontos a decidir antes de implementar**

- **Dupla ou aluno?** Hoje o progresso é **por dupla**, então a coruja seria da dupla. Premiar
  cada aluno exige identificação individual, o que muda bastante coisa.
- **De onde vêm os dados:** as insígnias das seções 1 a 3 o app calcula sozinho. As da seção 4
  dependem da planilha (validação e revisões marcadas pelo professor), e o script teria que
  mandá-las ao app, como já faz com os pontos (aba Progresso).
- **Visual:** o mesmo formato para todas, um círculo com o símbolo. A cor segue a patente: bronze
  (Curioso), prata (Aprendiz), ouro (Avançado e Mestre) e um tom especial para a coruja.

## Ágora (antigo projeto irmão)

**Ágora: Duelo de Ideias** (`../Agora-Duelo-de-Ideias`) foi criado à parte em 21/10/2026 e, em
22/10/2026, **fundido a este app** como o nível 2 (pedido do professor: "vão ser um só"). O
código e o baralho foram copiados para cá; **a partir de agora, o desenvolvimento é aqui**. A
pasta de lá fica como registro, e o app Ágora separado pode ser desinstalado dos celulares.

## Histórico

- **20/10/2026** — análise e pré-requisitos (`analise-prerequisitos-filosofos-em-jogo.odt`);
  decidido: dupla num celular só, Google Forms + Planilha publicada como CSV, formulário de resultados.
- **21/10/2026** — pasta limpa dos restos do Testes (originais seguem em `../Testes`; cópias na
  lixeira). App novo `com.alexandre.filosofos` 1.0.0, com chave própria. Apps Script
  `planilha/FilosofosEmJogo.gs`, simulador, 16 testes passando. Telas conferidas no emulador
  Pixel_7: início, pergunta, missão, conceito, nova tentativa, nova patente, mapa, banco.
- **21/10/2026** — professor executou `instalar`. Links:
  - planilha pública (embutida no app): https://docs.google.com/spreadsheets/d/1_Xc83HaQ2iB21-9MsFtDJOFhRP9qaygWc4KGVZtddNQ/edit
  - planilha de gestão: https://docs.google.com/spreadsheets/d/1IO9FHnFsQsZw33ltm6x_d4Wzg416EaJtgYI2mClu-MI/edit
  - formulário dos alunos: https://docs.google.com/forms/d/e/1FAIpQLSf3JrYJUfrQahlDSdLa2sYyNPjJAjyjKQtvK3BREl_-vinbuA/viewform
  - editar formulário de questões: https://docs.google.com/forms/d/1p68w76b2SnQQ3CyZNOjO2loIb7hZrjTi0GidHW-4QN0/edit
  - formulário de resultados: https://docs.google.com/forms/d/1PUPg6z2-L5CfnRZ8iW_FXlG40KN1ezCUlGlntrI9cTk/edit

  Conferido de verdade: Config, Banco e Progresso baixam como CSV; os dois formulários abrem sem
  login; um envio de teste ao formulário de resultados foi aceito (HTTP 200). App **1.0.2**
  (planilha embutida): baixa sozinho na 1ª abertura, pede a dupla de novo se a turma não existir,
  botões encolhem o texto com fonte grande. Instalado no celular SM-G780G (autorizado pelo user).

- **21/10/2026** — aba **Turmas** na gestão (`criarAbaTurmas`, `aplicarTurmas`, gatilho na edição;
  para a instalação existente: `adicionarAbaTurmas`). `adicionarQuestoesDeTeste` /
  `removerQuestoesDeTeste` (6 questões de Kant). App **1.0.3**: botões da barra de baixo alinhados
  (`setBaselineAligned(false)`). Instalado no celular. Simulador cobre Turmas e questões de teste.
- **21/10/2026** — conversa sobre **insígnias** das patentes (coruja = Mestre em todas as trilhas).
  As sugestões estão na seção "Ideia em discussão: insígnias". Nada foi implementado.
- **21/10/2026** — professor colou o script novo: **as medalhas aparecem no ranking** (CellImage com
  PNG em base64 funciona no Google de verdade).
- **21/10/2026** — App **1.0.7**: nada esmaecido: insígnia que falta conquistar aparece em cor cheia
  com um **cadeado** no canto (`insignia_cadeado.xml`). **Coruja redesenhada**, a mais rica:
  32 raios de sol, aro de ouro em relevo, coroa de louros gravada em volta, coruja maior com olhos
  de ouro e brilhos; no app sai 15% maior que as outras. PNG do ranking atualizado no script.
- **21/10/2026** — App **1.0.6**: insígnias que faltam conquistar aparecem com o desenho e as cores
  verdadeiros, **esmaecidas** (35%), como vitrine de medalhas (a coruja de ouro já à vista); "A
  conquistar." na lista. Saíram os desenhos só-símbolo (`insignia_<nome>.xml`).
- **21/10/2026** — App **1.0.5**: **questão repetida vale 50%** (`Sessao.repetida`, Config `repetida`);
  insígnias redesenhadas: bronze, prata e a **coruja de ouro** (raios, aro duplo, brilhos), cada uma
  num desenho completo `insignia_<nome>_cor.xml` (gradientes); ranking com símbolos se a imagem
  falhar. Professor relatou que as imagens ainda não apareciam no ranking. 21 testes passando.
- **21/10/2026** — coluna **Insígnia** no ranking das duplas (CellImage com PNG em base64 embutido no
  script; `insigniaDe`, `porInsignias`). Ainda não conferido no Google de verdade.
- **21/10/2026** — **trilhas pela aba Trilhas** (`criarAbaTrilhas`, `trilhasAtuais`, `trilhasDoJogo`,
  `aplicarTrilhas`, `adicionarAbaTrilhas`; nova trilha ganha seção no formulário; desativar em vez
  de apagar), **Zerar a pontuação** e **Zerar tudo** no menu (código novo; arquivo antes de
  apagar). App **1.0.4**: **insígnias** (`Insignia`, `ferramentas/insignias/gerar.py`, coruja de
  Minerva) e zera os pontos quando o código da Config muda. Simulador cobre trilha nova,
  desativar/reativar, os dois zerar e `adicionarAbaTrilhas`. 20 testes passando.
- **21/10/2026** — **Ranking da escola**: planilha nova (`criarRanking`, `adicionarRanking`,
  `atualizarRanking`), refeita junto com os resumos; erro nela não para o banco do app.
  Simulador confere o ranking e o `adicionarRanking`. 16 testes passando. App sem mudança.

- **22/10/2026** — App **1.1.0** (pedido do professor, quatro partes):
  1. **18 questões de exemplo novas** (6 de Rousseau, 6 de Marx e 6 de Byung-Chul Han), completas,
     em `QUESTOES_TESTE`. `adicionarQuestoesDeTeste` cobre as trilhas ativas e não repete.
     `zerarTudo` deixa as de exemplo de todas as trilhas ativas.
  2. **Banco de questões** foi para o menu ⋮. O professor escreveu "canto superior esquerdo", mas o
     ⋮ fica à direita; mantido onde está.
  3. Menu **Insígnias → Conquistas**.
  4. **Insígnia da Ágora** depois da coruja, com cadeado. **Ágora fundida** como nível 2, liberada
     com a coruja (ou por `CONFIG.agoraLivre`), com volta às trilhas a qualquer momento.
  Simulador cobre as 24 questões, sem repetir. 32 testes passando. **Não conferido na tela**:
  nenhum celular conectado.

- **22/10/2026** — **Correção:** das 18 questões novas, 10 (Rousseau e Marx) ficaram em Rascunho.
  - Causa: cada envio do formulário dispara uma atualização. Uma atualização que tinha lido a
    planilha antes da validação gravava "Rascunho" por cima, e a marca "Questão de teste" impedia
    nova tentativa.
  - Conserto:
    - `numerarRespostas` relê cada célula antes de gravar;
    - `validarExemplos` marca segurando a trava do script e conserta exemplos que ficaram em
      Rascunho;
    - `adicionarQuestoesDeTeste` usa as duas.
- **22/10/2026** — App **1.2.0: Ágora pela planilha** (pedido do professor: "também devem seguir o
  padrão da fase 1"):
  - formulário de confrontos e abas Cartas, Confrontos e Sínteses (Gestão e pública), com
    `montarAgora`, `adicionarAgora`, `adicionarConfrontosDeExemplo`, `aplicarCartas` e
    `atualizarAgoraPublica`;
  - `BARALHO_EXEMPLO` no script, gerado por `ferramentas/agora/baralho.py`;
  - o app baixa o baralho (`Dados.baralho`), tem o botão "Criar um confronto" e, no duelo em rede,
    as cartas vão no estado.
  - "Zerar tudo" também arquiva e zera os confrontos e reenvia os exemplos.
  - Duelo com no máximo 3 cartas por dupla.
  - Simulador cobre a disputa, o conserto, a Ágora inteira e `adicionarAgora`. 33 testes passando.

- **22/10/2026** — App **1.2.1**: item **⋮ › Sobre** (último do menu), com o nome do app, a versão e
  os idealizadores e criadores: **Alexandre Ferreira** (ab4kzcmju@mozmail.com, o e-mail é tocável)
  e **Jesus Peace**. Pedido do professor.
- **22/10/2026** — App **1.2.2**: no ⋮ › Sobre, nome corrigido para **Jesus Pearce**, com o e-mail
  jesuspearce55@gmail.com, e e-mail do Alexandre trocado para **ab4kzcmju@mozmail.com** (os dois tocáveis).

- **22/10/2026** — **Versão 1.2.2 salva** antes do nível 3 (pedido do professor: "caso queira ficar com
  essa versão"): primeiro commit do git com a marca **`v1.2.2`** (`git checkout v1.2.2`), o APK em
  `dist/filosofos-em-jogo-1.2.2.apk` e a cópia
  `~/Android/AndroidStudioProjects/Filosofos-em-Jogo-backups/filosofos-em-jogo-1.2.2.tar.gz`
  (com a chave de assinatura).
- **22/10/2026** — App **1.3.0: nível 3, Labirinto dos Sofistas**.
  - Baralho de falácias: `Baralho.lerFalacias`, pergunta "desmascarar" e pontos de engano no `Duelo`.
  - Liberação pela contagem de duelos da Ágora.
  - Mesa escondida até o resultado, nos dois modos (num celular só e em rede).
  - `AgoraActivity` serve aos dois níveis (`EXTRA_NIVEL`).
  - Planilha: `montarLabirinto`, `adicionarLabirinto`, `adicionarArgumentosDeExemplo`,
    `aplicarFalacias` e `atualizarLabirintoPublica`.
  - Os ids das falácias são o nome sem acentos, para casar com a planilha.
  - Simulador cobre o Labirinto inteiro. 39 testes passando. **Telas não conferidas no celular.**

- **22/10/2026** — Documento **`labirinto-dos-sofistas-falacias.odt`** (e `.pdf`, 10 páginas), pedido do
  professor: as 24 falácias por categoria, com ícone, definição, explicação e os 2 argumentos de cada uma
  com a resposta. Gerador: `ferramentas/labirinto/documento.py` (rodar de novo se mudar `falacias.py`).

- **22/10/2026** — App **1.4.0: celulares**, a pedido do professor: "só quero saber quantos celulares
  estão com o app e poder desativar". Desativar apaga o conteúdo e guarda os pontos (escolha do
  professor).
  - Script: `montarCelulares`, `adicionarCelulares`, `atualizarCelulares`, `aoEditarCelulares`,
    `refazerCelulares` e `celularesDesativados`.
  - App: `Dados.idCelular`, `registrar` e `apagarConteudo`, mais a tela de desativado no início.
  - Simulador cobre registro, contagem, desativar, reativar e `adicionarCelulares`. 40 testes
    passando. Instalado no SM-G780G (autorizado pelo user).

- **22/10/2026** — App **1.4.1**: opção do professor `CONFIG.celularesNovos = 'liberado' | 'pendente'` (pedido:
  "optar no script por liberado por padrão e pendente por padrão"). Config ganha `celulares_novos`,
  `liberado` e `pendente`; o app mostra a tela de espera quando está pendente. Simulador e teste cobrem os
  dois modos. 40 testes passando.

- **22/10/2026** — App **1.4.2**: ⋮ › Sobre mostra a **licença do app: Creative Commons
  Atribuição-NãoComercial (CC BY-NC)**, ou seja, pode copiar, adaptar e compartilhar, com crédito aos autores e
  sem fins comerciais. Pedido do professor. Instalado no SM-G780G.

- **22/10/2026** — **`guia-do-professor.pdf`**, pedido do professor: "documentar… para que serve cada
  planilha, como usá-las, para que serve o script e como usá-lo, como instalar em um novo Google Drive…
  linguagem para leigos". São 11 páginas. Fonte em HTML (`ferramentas/guia/`), gerada pelo Chrome sem
  janela. **Atualizar o guia quando mudar o script ou o app.**

- **24/10/2026** — App **1.4.3** (pedidos do professor):
  - **Sobre:** cada um com o seu papel. Alexandre: criação do jogo (mecânicas, trilhas, questões,
    conquistas, Ágora e Labirinto) e revisão das questões. Jesus: ideia do aplicativo e revisão das
    questões; produto educacional do mestrado dele.
  - **Versão mínima:** `CONFIG.versaoMinima` (vazia = qualquer versão).
    - Da 1.4.3 em diante, o app lê `versao_minima` na Config, apaga as questões e mostra "Esta versão
      do app está desatualizada", com a versão pedida. Os pontos ficam.
    - As versões 1.4.0 a 1.4.2 não conhecem o aviso. O script põe esses celulares na lista
      `bloqueado`, pela versão registrada na planilha Celulares (`celularesDesatualizados`), e eles
      mostram "desativado pelo professor".
    - Versões anteriores à 1.4.0 não têm controle.
    - O resumo da planilha Celulares conta os celulares com versão antiga.
  - Guia do professor: nova seção 5.9 e os papéis no rodapé.
  - Simulador e teste (`compararVersoes`) cobrem a versão mínima. O celular não estava conectado:
    **1.4.3 não instalada**.

- **24/10/2026** — Script: **`atualizarInstalacao`**, pedido do professor: "Pq tenho que executar tudo isso de
  novo?". Depois de colar uma versão nova, é a única função a executar.
  - Cria o que falta: Turmas, Trilhas, Ranking, Ágora, Labirinto e Celulares.
  - Recria os gatilhos que faltam (`gatilhosQueFaltam`) e valida de novo os exemplos em Rascunho
    (`consertarExemplos`, sem enviar nada).
  - Executa `atualizarConfiguracao` e reescreve o Leia-me da planilha.
  - Para antes de 4,5 minutos e continua se executada de novo. Nada duplica.
  - Simulador cobre o cenário. Guia do professor atualizado (seções 7 e 8).
- **24/10/2026** — Sobre: o Jesus também **cria** questões ("Ideia do aplicativo, criação e revisão das
  questões"). App continua **1.4.3** (ainda não instalado), recompilado.

- **24/10/2026** — Combinado com o professor: **a cada mudança, dizer se o script mudou** e, se mudou, lembrar de
  colar o `planilha/FilosofosEmJogo.gs` novo e executar `atualizarInstalacao`. O professor já executou
  `atualizarInstalacao` com o script de 24/10.

- **24/10/2026** — Licença: a 1.4.4 trocou o Sobre por "© … Todos os direitos reservados. Uso gratuito…"
  (com a exceção das falácias), mas o professor desistiu ("deixe como está; apenas não vou distribuir o código").
  App **1.4.5** volta ao texto **CC BY-NC** (Sobre e rodapé do guia) e foi instalado no SM-G780G. O APK
  1.4.4 foi apagado de `dist/`. Entregar só o APK, sem o código-fonte, é compatível com a CC BY-NC.

- **24/10/2026** — Guardada a ideia do **percurso por períodos** (pré-socráticos → antiga → medieval, com
  as falácias → moderna → contemporânea 1 e 2), com jogos de passagem e a coruja no fim. Seção "Ideia em
  discussão: percurso por períodos". **Nada implementado**, a pedido do professor.

- **24/10/2026** — App **1.5.0: nível 4, Escola de Atenas** (o RPG dos filósofos), a partir da ideia trazida pelo
  professor: "Platão tem o poder do mundo das ideias…".
  - Decisões do professor: novo nível no app; dupla × computador e dupla × dupla; liberado depois do
    Labirinto.
  - Ver as regras acima.
  - Sobre: o Alexandre criou o RPG.
  - Script: `CONFIG.duelosNivel4` e `nivel4Livre` (linhas `duelos_nivel4` e `nivel4_livre` da Config).
  - Testes novos: `BatalhaTest` (vantagens, pergunta, escudo, especial errado, cogito, martelo e 30
    batalhas entre computadores até o fim), `PartidaRpgTest` (escolha com consenso, só a dupla da vez
    vê a pergunta, batalha até o fim, queda) e a liberação. 53 testes passando. **Telas não
    conferidas no celular.**

- **24/10/2026** — App **1.5.1**: no RPG num celular só, cada jogada (da dupla ou do computador) mostra um **cartão
  com o resultado** e o botão "Continuar: vez de…". Antes, a jogada do computador vinha em 1 segundo e a tela
  mudava rápido demais para ler (relato do professor). O computador só joga depois do Continuar.

- **24/10/2026** — App **1.6.0**: a Escola de Atenas passou a ter **só filósofos antigos** (pedido do professor:
  "apenas com filósofos antigos… e pré-socráticos").
  - 9 personagens e as escolas Physis, Logos e Ágora.
  - Vantagens históricas novas.
  - Poderes novos: o eclipse de Tales, a harmonia de Pitágoras, o "tudo flui" de Heráclito, a
    resistência de Parmênides, o Amor e o Ódio de Empédocles, os átomos que atravessam o escudo
    (Demócrito).
  - Perguntas novas: as afirmações de cada um.
  - Testes reescritos: 54 passando. Inclui a 1.5.1 (cartão de resultado), que não chegou a ser
    instalada; APK 1.5.1 apagado.

- **24/10/2026** — Sobre e rodapé do guia: "revisão **de** questões" no lugar de "das questões", porque a
  atividade não é exclusiva deles nem abrange todas as questões (pedido do professor). App continua 1.6.0
  (não instalado), recompilado.

- **24/10/2026** — App **1.6.1**, pedido do professor: "golpe simples a cada 3 turnos e o resto das sugestões".
  - Golpe simples com espera de 3 turnos, configurável em `CONFIG.esperaGolpe` (linha `espera_golpe`).
    O botão mostra "(espera N)", e o computador segue a mesma regra.
  - **6 afirmações** por filósofo, sem repetição.
  - Questões das trilhas com o nome do filósofo entram nas perguntas do especial.
  - Também em rede. 56 testes passando.
  - **Script mudou** (linha `espera_golpe`).

- **24/10/2026** — App **1.6.2**: fim das telas que "piscavam" (relato do professor).
  - **RPG:** sem a tela intermediária "está pensando…". O Continuar já mostra o cartão com a jogada do
    computador.
  - **Tela inicial:** a atualização automática (a cada 10 minutos, ao voltar ao app) só muda a linha de
    status ("Atualizando…" e depois "atualizado em…"). A tela inteira só se redesenha se a atualização
    trouxe algo novo (`Dados.assinatura`) ou se o celular foi desativado.
  - Instalado no SM-G780G (autorizado pelo user).

- **24/10/2026** — App **1.6.3**: créditos do ⋮ › Sobre (e rodapé do guia), Alexandre primeiro (pedido do
  professor).
  - **Alexandre Ferreira:** idealização de todos os níveis do jogo e das suas mecânicas (patentes,
    conquistas e insígnias, Ágora, Labirinto dos Sofistas, RPG Escola de Atenas e duelos em rede) e
    desenvolvimento do jogo; criação e revisão das questões. Versão **1.6.4**, que substituiu a 1.6.3
    ("idealizei todos os níveis").
  - **Jesus Pearce:** ideia do aplicativo e da mecânica das trilhas (cooperativo, dicas, missão);
    criação e revisão das questões; produto educacional da sua pesquisa de mestrado.
  - Instalado no SM-G780G.

- **24/10/2026** — App **1.6.5**: a pedido do professor, o Sobre voltou **exatamente** ao texto da 1.6.2, só com o
  acréscimo, na linha do Jesus, de "desenvolvimento da mecânica das trilhas". Alexandre: "Criação do jogo
  (mecânicas, trilhas, questões, conquistas, Ágora, Labirinto dos Sofistas e o RPG Escola de Atenas) e revisão de
  questões." Jesus: "Ideia do aplicativo, desenvolvimento da mecânica das trilhas, criação e revisão de questões.
  Produto educacional da sua pesquisa de mestrado." O rodapé do guia ficou igual. Os textos da 1.6.3 e da 1.6.4
  foram descartados. Instalado no SM-G780G.

- **24/10/2026** — App **1.6.6**: no Sobre (e no rodapé do guia), a palavra "trilhas" saiu da linha do Alexandre
  (pedido do professor: "as trilhas não fui eu quem criou"). Ficou: "Criação do jogo (mecânicas, questões,
  conquistas, Ágora, Labirinto dos Sofistas e o RPG Escola de Atenas) e revisão de questões." A linha do Jesus
  continua com "desenvolvimento da mecânica das trilhas". Instalado no SM-G780G.

- **25/10/2026** — **Versão 1.6.6 guardada** (pedido do professor: "guarde o que tem hoje para caso eu queira
  voltar atrás"): commit com a marca **`v1.6.6`** (`git checkout v1.6.6`), o APK
  `dist/filosofos-em-jogo-1.6.6.apk` e a cópia
  `~/Android/AndroidStudioProjects/Filosofos-em-Jogo-backups/filosofos-em-jogo-1.6.6.tar.gz`.
- **25/10/2026** — App **1.6.7**: créditos do Sobre (e do rodapé do guia) com o texto do professor, grafia corrigida.
  - **Alexandre:** "Criação do jogo, mecânicas, criação e revisão de questões."
  - **Jesus:** "Ideia do aplicativo, desenvolvimento de mecânicas, criação e revisão de questões. Produto
    educacional da sua pesquisa de mestrado."
  - Instalado no SM-G780G em 25/10 (autorizado pelo user).

- **25/10/2026** — Combinado com o professor: **cada mudança vai para o git** (commit + marca `vX.Y.Z` da versão),
  sem esperar o pedido, e os APKs antigos ficam em `dist/`. Marcas: `v1.2.2`, `v1.6.2`, `v1.6.6`, `v1.6.7`
  em diante. As versões 1.3 a 1.6.1 entraram juntas no commit "Modo RPG, Labirinto…" e não têm marca própria.
  Ver com `git log --oneline --decorate`; voltar com `git checkout vX.Y.Z`. Os APKs 1.4.4, 1.6.3, 1.6.4 e 1.6.5
  foram apagados de `dist/` antes desse combinado.
- **25/10/2026** — App **1.6.8**: créditos do Alexandre com "Criação do jogo, desenvolvimento de mecânicas,
  criação e revisão de questões." (antes só "mecânicas"). Rodapé do guia igual. Instalado no SM-G780G.

## Onde parou / pendências

**Estado em 24/10/2026:**
- **No celular do professor** (SM-G780G): app **1.6.2**, também em `dist/filosofos-em-jogo-1.6.2.apk`.
- **Níveis do app:**
  1. Trilhas: Kant, Rousseau, Marx e Byung-Chul Han.
  2. Ágora.
  3. Labirinto dos Sofistas.
  4. Escola de Atenas: o RPG com 9 filósofos antigos.
- **Planilha:** Gestão, pública, Ranking, Celulares e os formulários de questões, confrontos,
  argumentos, resultados e registro.
- **Licença:** CC BY-NC; o código-fonte não é distribuído.
- **Versão salva:** `v1.2.2` no git, mais uma cópia em `../Filosofos-em-Jogo-backups/`.
- **Ideias guardadas:** `ideias.txt`.

**Para fazer:**
- [ ] **Script (mudou em 24/10 com o RPG e `espera_golpe`):** colar o `planilha/FilosofosEmJogo.gs`
      novo, substituindo tudo, e executar **`atualizarInstalacao`**. É a única função necessária.
- [ ] **Conferir no celular as telas da 1.6.2:** Ágora, Labirinto e Escola de Atenas. Para abrir sem
      jogar: `agoraLivre`, `labirintoLivre` e `nivel4Livre` = `true`, depois `atualizarConfiguracao`
      e, no app, ⋮ › Atualizar agora. Depois voltar para `false`.
- [ ] **Revisar o conteúdo novo:**
  - as questões de exemplo de Rousseau, Marx e Han (`QUESTOES_TESTE` no script);
  - o baralho da Ágora (`ferramentas/agora/baralho.py`, ou as abas Cartas e Sínteses);
  - as 24 falácias e os 48 argumentos (`ferramentas/labirinto/falacias.py`; documento
    `labirinto-dos-sofistas-falacias.pdf`);
  - os 9 personagens do RPG (`ferramentas/rpg/personagens.py`).
- [ ] **Decidir o nome definitivo** do nível 4 (hoje "Escola de Atenas").
- [ ] **Testar os duelos em rede com dois celulares:** Ágora, Labirinto e RPG, com o Moto
      desbloqueado e a tela ligada.
- [ ] **Planilha:** apagar na aba Resultados a linha de teste "TESTE (pode apagar)".
- [ ] **Fazer o ciclo completo uma vez:** questão pelo formulário → Validada → ⋮ › Atualizar agora →
      jogar → linha em Resultados, nos resumos e no ranking.
- [ ] **Mandar o APK 1.6.2 aos alunos.** Se quiser obrigar a versão nova: `versaoMinima: '1.6.2'` e
      `atualizarConfiguracao`.
- [ ] **Revisar pontos e patentes no `CONFIG`:** com poucas questões por trilha, chegar a Mestre exige
      muitas repetições.
- [ ] **Em aberto:**
  - o percurso por períodos, com uma insígnia de ouro por período (`ideias.txt`);
  - conquistas pelo jeito de jogar e de autoria (seção "Ideia em discussão: insígnias");
  - se o mestrado exigir uma licença específica, rever o texto do Sobre.
