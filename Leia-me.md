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
./gradlew --offline testDebugUnitTest         # 33 testes (CSV, Config, Banco, Sessão, insígnias, planilha simulada, duelo, partida em rede)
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

## Onde parou / pendências

- [ ] **Professor, na planilha** (colar o `planilha/FilosofosEmJogo.gs` novo, substituindo tudo, e salvar):
      1. executar **`adicionarQuestoesDeTeste`**: valida as 10 de Rousseau e Marx que ficaram em Rascunho;
      2. executar **`adicionarAgora`**: cria o formulário de confrontos, as abas Cartas, Confrontos e
         Sínteses, e envia os 12 confrontos de exemplo;
      3. reabrir a Gestão (menu com "Aplicar as cartas da Ágora agora") e, no app, ⋮ › Atualizar agora.
- [ ] Conferir no celular o app **1.2.2** (instalado no SM-G780G em 22/10, autorizado pelo user) e mandar aos alunos.

- [ ] Conferir no celular o app **1.1.0** (instalado no SM-G780G em 22/10, autorizado pelo user; telas ainda não
      vistas, celular estava bloqueado): ⋮ (Conquistas, Banco de questões), cartão da Ágora com cadeado, e a
      Ágora liberada (para testar: `agoraLivre`). Depois mandar o APK aos alunos.
- [ ] Professor: colar o `planilha/FilosofosEmJogo.gs` novo e executar **`adicionarQuestoesDeTeste`**
      (manda só as 18 novas de Rousseau, Marx e Han); revisar essas questões.
- [ ] Testar o duelo em rede da Ágora com dois celulares (Moto desbloqueado e com a tela ligada).
- [ ] (Ágora) Baralho numa planilha do Google que o app baixa: pedido em 21/10, "depois fazemos" (plano no
      Leia-me de `../Agora-Duelo-de-Ideias`; aqui a planilha pública ganharia as abas Cartas, Confrontos e Sínteses).

- [ ] Conferir se a Gestão já tem a aba **Trilhas**; se não, executar `adicionarAbaTrilhas` uma vez.
- [ ] Professor: apagar na aba **Resultados** a linha de teste "TESTE (pode apagar)"
      (enviada em 21/10 para conferir o envio; o script já a ignora nos resumos).
- [ ] Professor: fazer o ciclo completo uma vez: enviar uma questão pelo formulário → mudar Status
      para "Validada" → no app, ⋮ › Atualizar agora → jogar → ver a linha em Resultados e os resumos.
- [ ] Conquistas: patentes, coruja e Ágora feitas (por dupla). Decidir se entram as conquistas
      pelo jeito de jogar e as de autoria (seções 3 e 4 da ideia abaixo).
- [ ] Professor: revisar conceitos (aba Trilhas) e pontos em `CONFIG` (os atuais são uma proposta);
      se mudar `CONFIG`, executar `atualizarConfiguracao`.
