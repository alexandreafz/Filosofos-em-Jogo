/**
 * Filósofos em Jogo — monta tudo no Google do professor e mantém o banco do app atualizado.
 *
 * COMO USAR (uma vez só):
 *   1. Entre em https://script.google.com com a sua conta Google (de preferência a pessoal, @gmail.com:
 *      contas institucionais costumam bloquear o compartilhamento "qualquer pessoa com o link").
 *   2. "Novo projeto" › apague o que estiver no editor › cole este arquivo inteiro › salve (Ctrl+S).
 *   3. Se quiser, ajuste CONFIG logo abaixo (turmas iniciais, número de duplas, conceitos, pontos).
 *   4. No alto, escolha a função "instalar" e clique em "Executar". O Google pede autorização:
 *      "Revisar permissões" › escolha a conta › "Avançado" › "Acessar Filósofos em Jogo (não seguro)" › "Permitir".
 *      (O aviso aparece porque o script é seu e não foi publicado; é normal.)
 *   5. Ao terminar, abra "Registro de execução": ele mostra os links. Os mesmos links ficam na aba
 *      "Leia-me" da planilha "Filósofos em Jogo — Gestão", na pasta "Filósofos em Jogo" do seu Drive.
 *   6. Cole no app (em ⋮ › Configurar planilha) o link da planilha
 *      "Filósofos em Jogo — Banco (público)".
 *
 * Depois de instalado:
 *   - questões novas chegam na aba "Questões" da Gestão com Status "Rascunho";
 *   - mude o Status para "Validada" e, em até 1 minuto, a questão entra no app;
 *   - os resultados das sessões chegam na aba "Resultados" e os resumos se atualizam sozinhos.
 *   - turmas e número de duplas: edite a aba "Turmas" da Gestão; o formulário e o app se atualizam sozinhos;
 *   - trilhas e conceitos: edite a aba "Trilhas" da Gestão (Ativa = Sim/Não); formulário e app se atualizam sozinhos;
 *   - a planilha "Filósofos em Jogo — Ranking da escola" (duplas e turmas) se refaz junto com os resumos;
 *   - zerar a pontuação ou zerar tudo: menu "Filósofos em Jogo" na Gestão (pede confirmação);
 *   - mudou pontos, patentes ou rodadas em CONFIG? Salve e execute "atualizarConfiguracao".
 *
 * JÁ INSTALOU UMA VERSÃO ANTERIOR? Cole esta versão por cima (apague tudo e cole), salve e execute
 * "atualizarInstalacao": ela cria só o que faltar (abas, formulários, planilhas), conserta exemplos
 * em Rascunho, confere os gatilhos e reaplica a configuração. As funções "adicionar…" abaixo fazem
 * cada parte separadamente, se preferir.
 *
 * (Detalhes, para quem instalou uma versão anterior sem a aba Turmas:) Cole esta versão por cima da antiga no mesmo
 * projeto, salve e execute "adicionarAbaTurmas" uma vez. Nada do que já existe é apagado.
 * JÁ INSTALOU SEM O RANKING? Cole esta versão, salve e execute "adicionarRanking" uma vez.
 * JÁ INSTALOU SEM A ABA TRILHAS? Cole esta versão, salve e execute "adicionarAbaTrilhas" uma vez.
 * JÁ INSTALOU SEM A ÁGORA NA PLANILHA? Cole esta versão, salve e execute "adicionarAgora" uma vez
 * (cria o formulário de confrontos e as abas Cartas, Confrontos e Sínteses, com os exemplos).
 * JÁ INSTALOU SEM O LABIRINTO DOS SOFISTAS (nível 3)? Cole esta versão, salve e execute
 * "adicionarLabirinto" uma vez (formulário de argumentos, abas Falácias e Argumentos, exemplos).
 * QUER SABER QUAIS CELULARES USAM O APP (E PODER DESATIVAR)? Cole esta versão, salve e execute
 * "adicionarCelulares" uma vez: cria a planilha "Filósofos em Jogo — Celulares".
 * QUESTÕES DE EXEMPLO QUE FICARAM EM RASCUNHO? Execute "adicionarQuestoesDeTeste" de novo: ela não
 * repete as que já estão lá e valida as de exemplo que ficaram para trás.
 */

const CONFIG = {
  turmas: ['1º A', '1º B', '2º A', '2º B', '3º A', '3º B'],   // só a lista inicial: depois, use a aba Turmas
  duplas: 20,                                                 // idem
  rodadas: 6,                 // questões por sessão
  pontosPorNivel: [40, 60, 80],
  novaTentativa: 50,          // % dos pontos que vale a nova tentativa depois de errar
  repetida: 50,               // % dos pontos que vale uma questão que a dupla já respondeu antes
  agoraLivre: false,          // true = a Ágora (nível 2) fica liberada para todas as duplas, sem a coruja
  duelosNivel3: 3,            // duelos concluídos na Ágora para liberar o Labirinto dos Sofistas (nível 3)
  labirintoLivre: false,      // true = o Labirinto (nível 3) fica liberado para todas as duplas
  duelosNivel4: 3,            // duelos concluídos no Labirinto para liberar a Escola de Atenas (nível 4, o RPG)
  nivel4Livre: false,         // true = a Escola de Atenas (nível 4) fica liberada para todas as duplas
  esperaGolpe: 3,             // Escola de Atenas: turnos de espera depois de um golpe simples (0 = sem espera)
  // celular que aparece pela primeira vez na planilha Celulares:
  //   'liberado' = entra como Sim e o app funciona na hora;
  //   'pendente' = entra como Pendente e o app só funciona depois que o professor mudar para Sim
  celularesNovos: 'liberado',
  // versão mínima do app (ex.: '1.4.3'; '' = qualquer uma). Celular com versão mais antiga apaga as questões
  // e para, com o aviso de atualizar (da 1.4.3 em diante; as 1.4.0–1.4.2 mostram "desativado pelo professor")
  versaoMinima: '',
  patentes: [['Curioso', 1], ['Aprendiz', 150], ['Avançado', 350], ['Mestre', 600]],
  trilhas: [
    {
      nome: 'Kant', subtitulo: 'Dever e autonomia', conceitos: [
        ['Imperativo categórico', 'Ordem moral incondicional da razão: age só segundo a máxima que possas querer que se torne lei universal.'],
        ['Dever e inclinação', 'A ação tem valor moral quando é feita por dever, e não só conforme ao dever ou movida por desejo e interesse (inclinação).'],
        ['Autonomia', 'A vontade dá a si mesma a lei moral pela razão. Heteronomia é agir por leis vindas de fora: desejo, medo, recompensa, opinião alheia.'],
        ['Dignidade da pessoa', 'Pessoas são fins em si mesmas e nunca podem ser tratadas apenas como meios. O que tem preço pode ser trocado; o que tem dignidade, não.'],
        ['Esclarecimento', 'Saída do ser humano da menoridade pela qual ele próprio é responsável. Lema: "Ousa saber! Tem coragem de servir-te do teu próprio entendimento".'],
      ],
    },
    {
      nome: 'Rousseau', subtitulo: 'Vontade geral', conceitos: [
        ['Estado de natureza', 'Condição hipotética anterior à sociedade, em que o ser humano é livre, autossuficiente e movido pelo amor de si e pela piedade.'],
        ['Desigualdade', 'A desigualdade natural (força, idade) é pequena; a desigualdade moral ou política nasce com a propriedade privada e as convenções sociais.'],
        ['Contrato social', 'Pacto em que cada um se une a todos, mas obedece apenas a si mesmo e permanece tão livre quanto antes.'],
        ['Vontade geral', 'Vontade do corpo político voltada ao bem comum. Não é a soma das vontades particulares, que Rousseau chama de vontade de todos.'],
        ['Soberania popular', 'A soberania pertence ao povo, é inalienável e indivisível; não pode ser representada, só exercida.'],
      ],
    },
    {
      nome: 'Marx', subtitulo: 'Trabalho e alienação', conceitos: [
        ['Trabalho e alienação', 'No capitalismo o trabalhador se torna estranho ao produto, ao processo de trabalho, à própria humanidade e aos outros trabalhadores.'],
        ['Mais-valia', 'Valor que o trabalhador produz além do que recebe como salário, apropriado pelo capitalista: trabalho não pago.'],
        ['Luta de classes', 'A história das sociedades é a história da luta entre classes com interesses opostos, como burguesia e proletariado.'],
        ['Materialismo histórico', 'As condições materiais de produção (infraestrutura) condicionam a política, o direito e as ideias (superestrutura).'],
        ['Ideologia', 'Conjunto de ideias que apresenta os interesses da classe dominante como se fossem de todos, ocultando a dominação.'],
      ],
    },
    {
      nome: 'Byung-Chul Han', subtitulo: 'Sociedade do cansaço', conceitos: [
        ['Sociedade do cansaço', 'O excesso de desempenho e de positividade produz esgotamento: depressão, burnout e déficit de atenção são as doenças típicas do século XXI.'],
        ['Sociedade do desempenho', 'Passagem da sociedade disciplinar ("você deve") para a do desempenho ("você pode"), em que cada um é empresário de si mesmo.'],
        ['Autoexploração', 'O sujeito do desempenho explora a si mesmo acreditando ser livre: agressor e vítima são a mesma pessoa.'],
        ['Excesso de positividade', 'Mais do que proibições, o que adoece hoje é o excesso de estímulos, informações, metas e possibilidades.'],
        ['Sociedade da transparência', 'A exigência de tudo expor e tornar visível elimina a distância, o mistério e o espaço do outro.'],
      ],
    },
  ],
};

// ------------------------------------------------------------------ nomes fixos

const T = {
  turma: 'Turma',
  dupla: 'Número da dupla',
  trilha: 'Trilha',
  conceito: nome => 'Conceito — ' + nome,
  nivel: 'Nível de dificuldade',
  enunciado: 'Enunciado',
  alternativa: l => 'Alternativa ' + l,
  gabarito: 'Gabarito (alternativa correta)',
  comentario: l => 'Comentário sobre a alternativa ' + l,
  pista: 'Pista (aparece quando a dupla erra)',
  missao: 'Missão de retorno',
  ia: 'Usaram IA para rascunhar a questão?',
  iaErro: 'Se usaram IA: qual erro encontraram e corrigiram?',
};
const LETRAS = ['A', 'B', 'C', 'D'];
const NIVEIS = ['1 — fácil', '2 — médio', '3 — difícil'];
const EXTRAS = ['ID', 'Status', 'Revisado por', 'Observação do professor'];
const STATUS = ['Rascunho', 'Em revisão', 'Validada', 'Rejeitada'];
const PAGINA_QUESTAO = 'A questão';
const AJUDA_CONCEITO = 'O conceito central que a questão cobra.';

/** campo usado pelo app → [título no formulário de resultados, é parágrafo?] */
const RESULTADOS = [
  ['codigo', 'Código', false],
  ['turma', 'Turma', false],
  ['dupla', 'Dupla', false],
  ['trilha', 'Trilha', false],
  ['acertos', 'Acertos de primeira', false],
  ['acertos_nova', 'Acertos na nova tentativa', false],
  ['erros', 'Erros', false],
  ['pontos_sessao', 'Pontos da sessão', false],
  ['pontos_trilha', 'Pontos totais na trilha', false],
  ['patente', 'Patente', false],
  ['conceitos', 'Conceitos (acertos de primeira/respondidas)', true],
  ['respondidas', 'Questões respondidas', true],
  ['erradas', 'Questões erradas de primeira', true],
  ['versao', 'Versão do app', false],
];

const CAB_BANCO = ['id', 'trilha', 'conceito', 'nivel', 'autor', 'enunciado', 'a', 'b', 'c', 'd', 'gabarito',
  'comentario_a', 'comentario_b', 'comentario_c', 'comentario_d', 'pista', 'missao'];

// ------------------------------------------------------------------ instalação

function instalar() {
  const props = PropertiesService.getScriptProperties();
  if (props.getProperty('GESTAO_ID')) {
    mostrarLinks();
    throw new Error('Já está instalado (links acima). Para mudar turmas, conceitos ou pontos, execute "atualizarConfiguracao".');
  }
  validarConfig();

  const pasta = DriveApp.createFolder('Filósofos em Jogo');
  const gestao = SpreadsheetApp.create('Filósofos em Jogo — Gestão');
  const publica = SpreadsheetApp.create('Filósofos em Jogo — Banco (público)');

  // planilha pública: Config precisa ser a primeira aba (gid 0), é por ela que o app começa
  const abaConfig = publica.getSheets()[0].setName('Config');
  const abaBanco = publica.insertSheet('Banco');
  const abaProgresso = publica.insertSheet('Progresso');
  if (abaConfig.getSheetId() !== 0) throw new Error('A aba Config não ficou com gid 0; apague as planilhas criadas e tente de novo.');

  // formulários ligados à planilha de gestão
  const fq = criarFormularioQuestoes();
  const fr = criarFormularioResultados();
  const abaQuestoes = ligar(fq, gestao.getId(), 'Questões');
  const abaResultados = ligar(fr, gestao.getId(), 'Resultados');
  prepararAbaQuestoes(abaQuestoes);

  const g = SpreadsheetApp.openById(gestao.getId());
  const leia = g.getSheets().filter(s => s.getSheetId() !== abaQuestoes.getSheetId() && s.getSheetId() !== abaResultados.getSheetId())[0];
  leia.setName('Leia-me');
  const resDuplas = g.insertSheet('Resumo das duplas');
  const resConceitos = g.insertSheet('Resumo dos conceitos');
  const resQuestoes = g.insertSheet('Resumo das questões');
  const abaTurmas = criarAbaTurmas(g, CONFIG.turmas, CONFIG.duplas);
  const abaTrilhas = criarAbaTrilhas(g, CONFIG.trilhas);

  props.setProperties({
    GESTAO_ID: gestao.getId(),
    PUBLICA_ID: publica.getId(),
    FORM_Q_ID: fq.getId(),
    FORM_R_ID: fr.getId(),
    ABA_QUESTOES: String(abaQuestoes.getSheetId()),
    ABA_RESULTADOS: String(abaResultados.getSheetId()),
    ABA_RES_DUPLAS: String(resDuplas.getSheetId()),
    ABA_RES_CONCEITOS: String(resConceitos.getSheetId()),
    ABA_RES_QUESTOES: String(resQuestoes.getSheetId()),
    ABA_BANCO: String(abaBanco.getSheetId()),
    ABA_PROGRESSO: String(abaProgresso.getSheetId()),
    ABA_TURMAS: String(abaTurmas.getSheetId()),
    ABA_TRILHAS: String(abaTrilhas.getSheetId()),
    CODIGO: Utilities.getUuid().replace(/-/g, '').slice(0, 10),
  });
  props.setProperties(criarRanking(pasta));
  guardarEntradas(fq, fr);
  props.setProperties(montarAgora(gestao.getId(), publica.getId(), pasta, CONFIG.turmas, CONFIG.duplas));
  props.setProperties(montarLabirinto(gestao.getId(), publica.getId(), pasta, CONFIG.turmas, CONFIG.duplas));

  // a pública fica legível por quem tiver o link (é assim que o app baixa); a de gestão fica só sua
  DriveApp.getFileById(publica.getId()).setSharing(DriveApp.Access.ANYONE_WITH_LINK, DriveApp.Permission.VIEW);
  [gestao.getId(), publica.getId(), fq.getId(), fr.getId()].forEach(id => DriveApp.getFileById(id).moveTo(pasta));

  escreverConfig();
  escreverLeiaMe(leia);
  [resDuplas, resConceitos, resQuestoes, abaBanco, abaProgresso].forEach(s => s.setFrozenRows(1));

  ScriptApp.getProjectTriggers().forEach(t => ScriptApp.deleteTrigger(t));
  ScriptApp.newTrigger('atualizar').forSpreadsheet(gestao.getId()).onFormSubmit().create();
  ScriptApp.newTrigger('aoEditar').forSpreadsheet(gestao.getId()).onEdit().create();
  ScriptApp.newTrigger('aoAbrir').forSpreadsheet(gestao.getId()).onOpen().create();
  ScriptApp.newTrigger('atualizar').timeBased().everyMinutes(10).create();
  montarCelulares(pasta);
  escreverConfig();

  atualizar();
  adicionarConfrontosDeExemplo();
  adicionarArgumentosDeExemplo();
  mostrarLinks();
}

function validarConfig() {
  if (!CONFIG.trilhas.length) throw new Error('CONFIG.trilhas está vazio.');
  CONFIG.trilhas.forEach(t => {
    if (!t.conceitos.length) throw new Error('A trilha ' + t.nome + ' não tem conceitos.');
  });
  if (!CONFIG.turmas.length) throw new Error('CONFIG.turmas está vazio.');
}

function criarFormularioQuestoes() {
  const f = FormApp.create('Filósofos em Jogo — Criar questão');
  f.setDescription('Questão original da dupla para o banco da turma.\n'
    + 'Caminho: Rascunho › Revisão por pares › Validada pelo professor.\n\n'
    + 'ANTES DE ENVIAR: questão original e justificativa completa. Se usaram IA para rascunhar, '
    + 'anotem no fim o erro que encontraram e corrigiram.');
  configurarFormulario(f);
  f.setShowLinkToRespondAgain(true);
  f.setProgressBar(true);
  f.setConfirmationMessage('Questão enviada para revisão! Ela entra no jogo depois de validada pelo professor.');

  f.addListItem().setTitle(T.turma).setChoiceValues(CONFIG.turmas).setRequired(true);
  f.addListItem().setTitle(T.dupla).setChoiceValues(numeros(CONFIG.duplas)).setRequired(true);
  const trilha = f.addMultipleChoiceItem().setTitle(T.trilha).setRequired(true);

  const paginas = CONFIG.trilhas.map(t => {
    const pg = f.addPageBreakItem().setTitle(t.nome).setHelpText(t.subtitulo);
    f.addListItem().setTitle(T.conceito(t.nome)).setChoiceValues(t.conceitos.map(c => c[0])).setRequired(true)
      .setHelpText(AJUDA_CONCEITO);
    return pg;
  });
  const questao = f.addPageBreakItem().setTitle(PAGINA_QUESTAO)
    .setHelpText('Quatro alternativas, uma correta. Os comentários aparecem no jogo para explicar cada escolha.');
  // ao terminar a página de uma trilha, pula direto para "A questão" (sem passar pelas outras trilhas).
  // setGoToPage vale para a página ANTERIOR à quebra, por isso começa da segunda.
  for (let i = 1; i < paginas.length; i++) paginas[i].setGoToPage(questao);
  trilha.setChoices(CONFIG.trilhas.map((t, i) => trilha.createChoice(t.nome, paginas[i])));

  f.addListItem().setTitle(T.nivel).setChoiceValues(NIVEIS).setRequired(true);
  f.addParagraphTextItem().setTitle(T.enunciado).setRequired(true)
    .setHelpText('Uma situação ou um trecho e a pergunta. Para negrito, use **assim**.');
  LETRAS.forEach(l => f.addTextItem().setTitle(T.alternativa(l)).setRequired(true));
  f.addMultipleChoiceItem().setTitle(T.gabarito).setChoiceValues(LETRAS).setRequired(true);
  LETRAS.forEach(l => f.addParagraphTextItem().setTitle(T.comentario(l)).setRequired(true)
    .setHelpText('Se for a correta, por que está certa. Se for errada, por que está errada (o distrator).'));
  f.addParagraphTextItem().setTitle(T.pista).setRequired(true)
    .setHelpText('Uma pergunta que ajude a pensar, sem dar a resposta. Ex.: "A regra poderia valer para todo mundo?"');
  f.addParagraphTextItem().setTitle(T.missao).setRequired(true)
    .setHelpText('Uma pequena tarefa para a dupla fazer antes de tentar de novo.');
  f.addMultipleChoiceItem().setTitle(T.ia).setChoiceValues(['Não', 'Sim']).setRequired(true);
  f.addParagraphTextItem().setTitle(T.iaErro);
  return f;
}

function criarFormularioResultados() {
  const f = FormApp.create('Filósofos em Jogo — Resultados (preenchido pelo app)');
  f.setDescription('Este formulário é preenchido automaticamente pelo app ao fim de cada sessão. Não precisa abrir nem divulgar.');
  configurarFormulario(f);
  RESULTADOS.forEach(([, titulo, paragrafo]) => (paragrafo ? f.addParagraphTextItem() : f.addTextItem()).setTitle(titulo));
  return f;
}

function configurarFormulario(f) {
  f.setCollectEmail(false);
  f.setLimitOneResponsePerUser(false);
  f.setAllowResponseEdits(false);
  f.setAcceptingResponses(true);
  try { f.setRequireLogin(false); } catch (e) { /* só existe em contas institucionais */ }
  try { if (typeof f.setPublished === 'function') f.setPublished(true); } catch (e) { /* versões antigas */ }
}

/** Liga o formulário à planilha e devolve a aba de respostas que ele criou, já renomeada. */
function ligar(form, planilhaId, nome) {
  const antes = SpreadsheetApp.openById(planilhaId).getSheets().map(s => s.getSheetId());
  form.setDestination(FormApp.DestinationType.SPREADSHEET, planilhaId);
  for (let i = 0; i < 20; i++) {
    SpreadsheetApp.flush();
    const nova = SpreadsheetApp.openById(planilhaId).getSheets().filter(s => antes.indexOf(s.getSheetId()) < 0)[0];
    if (nova) return nova.setName(nome);
    Utilities.sleep(1500);
  }
  throw new Error('O Google não criou a aba de respostas de "' + form.getTitle() + '". Tente de novo.');
}

function prepararAbaQuestoes(sh) {
  let ultima = sh.getLastColumn();
  for (let i = 0; i < 10 && ultima < 2; i++) { Utilities.sleep(1500); SpreadsheetApp.flush(); ultima = sh.getLastColumn(); }
  if (ultima < 2) throw new Error('A aba de respostas ainda não tem o cabeçalho do formulário. Apague o que foi criado e tente de novo.');
  // a aba de respostas nasce só com as colunas do formulário
  const faltam = ultima + EXTRAS.length - sh.getMaxColumns();
  if (faltam > 0) sh.insertColumnsAfter(sh.getMaxColumns(), faltam);
  sh.getRange(1, ultima + 1, 1, EXTRAS.length).setValues([EXTRAS]).setFontWeight('bold').setBackground('#fff2cc');
  const colStatus = ultima + 2;
  const regra = SpreadsheetApp.newDataValidation().requireValueInList(STATUS, true).build();
  const faixa = sh.getRange(2, colStatus, Math.max(1, sh.getMaxRows() - 1), 1);
  faixa.setDataValidation(regra);
  sh.setConditionalFormatRules([
    SpreadsheetApp.newConditionalFormatRule().whenTextEqualTo('Validada').setBackground('#d9ead3').setRanges([faixa]).build(),
    SpreadsheetApp.newConditionalFormatRule().whenTextEqualTo('Em revisão').setBackground('#fff2cc').setRanges([faixa]).build(),
    SpreadsheetApp.newConditionalFormatRule().whenTextEqualTo('Rejeitada').setBackground('#f4cccc').setRanges([faixa]).build(),
  ]);
  sh.setFrozenRows(1);
}

/** Descobre o "entry.NNN" de cada campo (é o que o app usa para preencher e enviar os formulários). */
function guardarEntradas(fq, fr) {
  const itens = fq.getItems();
  const porTitulo = t => itens.filter(i => i.getTitle() === t)[0];
  const q = {
    turma: entrada(fq, porTitulo(T.turma), CONFIG.turmas[0]),
    dupla: entrada(fq, porTitulo(T.dupla), '1'),
    trilha: entrada(fq, porTitulo(T.trilha), CONFIG.trilhas[0].nome),
  };
  const itensConceito = {};
  CONFIG.trilhas.forEach(t => {
    const it = porTitulo(T.conceito(t.nome));
    q['conceito:' + t.nome] = entrada(fq, it, t.conceitos[0][0]);
    itensConceito[t.nome] = it.getId();
  });
  const r = {};
  const itensR = fr.getItems();
  RESULTADOS.forEach(([campo, titulo]) => {
    r[campo] = entrada(fr, itensR.filter(i => i.getTitle() === titulo)[0], '1');
  });
  PropertiesService.getScriptProperties().setProperties({
    CAMPOS_Q: JSON.stringify(q),
    CAMPOS_R: JSON.stringify(r),
    ITEM_TURMA: String(porTitulo(T.turma).getId()),
    ITEM_DUPLA: String(porTitulo(T.dupla).getId()),
    ITENS_CONCEITO: JSON.stringify(itensConceito),
  });
}

function resposta(item, valor) {
  switch (item.getType()) {
    case FormApp.ItemType.LIST: return item.asListItem().createResponse(valor);
    case FormApp.ItemType.MULTIPLE_CHOICE: return item.asMultipleChoiceItem().createResponse(valor);
    case FormApp.ItemType.PARAGRAPH_TEXT: return item.asParagraphTextItem().createResponse(valor);
    default: return item.asTextItem().createResponse(valor);
  }
}

function entrada(form, item, valor) {
  const url = form.createResponse().withItemResponse(resposta(item, valor)).toPrefilledUrl();
  const m = url.match(/entry\.(\d+)=/);
  if (!m) throw new Error('Não achei o código do campo "' + item.getTitle() + '".');
  return 'entry.' + m[1];
}

function escreverConfig() {
  const p = PropertiesService.getScriptProperties().getProperties();
  const fq = FormApp.openById(p.FORM_Q_ID);
  const fr = FormApp.openById(p.FORM_R_ID);
  const linhas = [
    ['chave', 'valor1', 'valor2', 'valor3'],
    ['versao', '1'],
    ['codigo', p.CODIGO],
    ['banco_gid', p.ABA_BANCO],
    ['progresso_gid', p.ABA_PROGRESSO],
    ['form_questoes', fq.getPublishedUrl()],
    ['form_resultados', fr.getPublishedUrl().replace(/\/viewform.*$/, '/formResponse')],
    ['rodadas', CONFIG.rodadas],
    ['nova_tentativa', CONFIG.novaTentativa],
    ['repetida', CONFIG.repetida],
    ['agora_livre', CONFIG.agoraLivre ? 'sim' : 'não'],
    ['duelos_nivel3', CONFIG.duelosNivel3],
    ['labirinto_livre', CONFIG.labirintoLivre ? 'sim' : 'não'],
    ['duelos_nivel4', CONFIG.duelosNivel4],
    ['nivel4_livre', CONFIG.nivel4Livre ? 'sim' : 'não'],
    ['espera_golpe', CONFIG.esperaGolpe],
  ];
  const tt = turmasAtuais(p);
  linhas.push(['duplas', tt.duplas]);
  tt.turmas.forEach(t => linhas.push(['turma', t]));
  CONFIG.pontosPorNivel.forEach((pts, i) => linhas.push(['pontos_nivel', i + 1, pts]));
  CONFIG.patentes.forEach(([nome, min]) => linhas.push(['patente', nome, min]));
  trilhasDoJogo(p).forEach(t => {
    linhas.push(['trilha', t.nome, t.subtitulo]);
    t.conceitos.forEach(([c, d]) => linhas.push(['conceito', t.nome, c, d]));
  });
  const q = JSON.parse(p.CAMPOS_Q), r = JSON.parse(p.CAMPOS_R);
  Object.keys(q).forEach(k => linhas.push(['campo_questoes', k, q[k]]));
  Object.keys(r).forEach(k => linhas.push(['campo_resultados', k, r[k]]));
  if (p.FORM_C_ID) {
    linhas.push(['cartas_gid', p.ABA_PUB_CARTAS]);
    linhas.push(['confrontos_gid', p.ABA_PUB_CONFRONTOS]);
    linhas.push(['sinteses_gid', p.ABA_PUB_SINTESES]);
    linhas.push(['form_confrontos', FormApp.openById(p.FORM_C_ID).getPublishedUrl()]);
    const c = JSON.parse(p.CAMPOS_C);
    Object.keys(c).forEach(k => linhas.push(['campo_confrontos', k, c[k]]));
  }
  if (p.FORM_CEL_ID) {
    linhas.push(['form_registro', FormApp.openById(p.FORM_CEL_ID).getPublishedUrl().replace(/\/viewform.*$/, '/formResponse')]);
    const cel = JSON.parse(p.CAMPOS_CEL);
    Object.keys(cel).forEach(k => linhas.push(['campo_registro', k, cel[k]]));
    linhas.push(['versao_minima', CONFIG.versaoMinima || '']);
    // desativados pelo professor e, para as versões que não conhecem versao_minima, os desatualizados
    celularesDesativados(p).concat(celularesDesatualizados(p)).forEach(id => linhas.push(['bloqueado', id]));
    // modo pendente: só os liberados (Sim) funcionam; o resto, inclusive quem nunca se registrou, espera
    linhas.push(['celulares_novos', novosPendentes() ? 'pendente' : 'liberado']);
    celularesCom(p, /^p/i).forEach(id => linhas.push(['pendente', id]));   // Pendente espera em qualquer modo
    if (novosPendentes()) celularesLiberados(p).forEach(id => linhas.push(['liberado', id]));
  }
  if (p.FORM_A_ID) {
    linhas.push(['falacias_gid', p.ABA_PUB_FALACIAS]);
    linhas.push(['argumentos_gid', p.ABA_PUB_ARGUMENTOS]);
    linhas.push(['form_argumentos', FormApp.openById(p.FORM_A_ID).getPublishedUrl()]);
    const a = JSON.parse(p.CAMPOS_A);
    Object.keys(a).forEach(k => linhas.push(['campo_argumentos', k, a[k]]));
  }
  escreverTabela(abaPorId(SpreadsheetApp.openById(p.PUBLICA_ID), p.ABA_CONFIG || '0'), linhas);
}

/** Depois de mudar CONFIG (pontos, patentes, rodadas): leva para o formulário e para a Config do app. */
function atualizarConfiguracao() {
  const p = PropertiesService.getScriptProperties().getProperties();
  if (!p.GESTAO_ID) throw new Error('Ainda não instalado: execute "instalar".');
  validarConfig();
  const fq = FormApp.openById(p.FORM_Q_ID);
  const tt = turmasAtuais(p);
  fq.getItemById(Number(p.ITEM_TURMA)).asListItem().setChoiceValues(tt.turmas);
  fq.getItemById(Number(p.ITEM_DUPLA)).asListItem().setChoiceValues(numeros(tt.duplas));
  turmasNaAgora(p, tt);
  if (p.CELULARES_ID) refazerCelulares(p);
  aplicarTrilhas();   // também reescreve a Config e o banco
  Logger.log('Configuração atualizada. Os celulares pegam a mudança na próxima atualização.');
}

// ------------------------------------------------------------------ turmas

/** Aba "Turmas" da Gestão: uma turma por linha na coluna A; número de duplas em B2. */
function criarAbaTurmas(ss, turmas, duplas) {
  const sh = ss.insertSheet('Turmas');
  const linhas = [['Turma', 'Duplas por turma', '', 'Como usar']];
  const ajuda = [
    'Escreva uma turma por linha na coluna A (ex.: 3º C).',
    'Em B2, o número de duplas de cada turma.',
    'Ao editar, o formulário e o app se atualizam sozinhos',
    '(o app pega a mudança na próxima atualização).',
    'Apagar uma turma tira ela da lista; os resultados',
    'antigos dela continuam na aba Resultados.',
  ];
  const n = Math.max(turmas.length, ajuda.length);
  for (let i = 0; i < n; i++) linhas.push([turmas[i] || '', i === 0 ? duplas : '', '', ajuda[i] || '']);
  escreverTabela(sh, linhas);
  sh.setFrozenRows(1);
  sh.setColumnWidth(1, 160);
  sh.setColumnWidth(2, 140);
  sh.setColumnWidth(3, 30);
  sh.setColumnWidth(4, 380);
  return sh;
}

/** Turmas e duplas valendo agora: da aba Turmas; sem ela (ou vazia), as que estão no formulário. */
function turmasAtuais(p) {
  const fq = FormApp.openById(p.FORM_Q_ID);
  const doForm = {
    turmas: fq.getItemById(Number(p.ITEM_TURMA)).asListItem().getChoices().map(c => c.getValue()),
    duplas: fq.getItemById(Number(p.ITEM_DUPLA)).asListItem().getChoices().length,
  };
  if (!p.ABA_TURMAS) return doForm;
  const v = abaPorId(SpreadsheetApp.openById(p.GESTAO_ID), p.ABA_TURMAS).getDataRange().getValues();
  const turmas = [], vistas = {};
  for (let r = 1; r < v.length; r++) {
    const t = String(v[r][0]).trim().replace(/\s+/g, ' ');
    if (t && !vistas[t.toLowerCase()]) {
      vistas[t.toLowerCase()] = true;
      turmas.push(t);
    }
  }
  const d = parseInt(String(v.length > 1 ? v[1][1] : ''), 10);
  return {
    turmas: turmas.length ? turmas : doForm.turmas,
    duplas: d >= 1 && d <= 99 ? d : doForm.duplas,
  };
}

/** Leva a aba Turmas para o formulário e para a Config do app. */
function aplicarTurmas() {
  const trava = LockService.getScriptLock();
  if (!trava.tryLock(30000)) return;
  try {
    const p = PropertiesService.getScriptProperties().getProperties();
    const tt = turmasAtuais(p);
    const fq = FormApp.openById(p.FORM_Q_ID);
    fq.getItemById(Number(p.ITEM_TURMA)).asListItem().setChoiceValues(tt.turmas);
    fq.getItemById(Number(p.ITEM_DUPLA)).asListItem().setChoiceValues(numeros(tt.duplas));
    turmasNaAgora(p, tt);
    escreverConfig();
  } finally {
    trava.releaseLock();
  }
}

/** As turmas e o número de duplas também nos formulários da Ágora (confrontos) e do Labirinto (argumentos). */
function turmasNaAgora(p, tt) {
  [p.FORM_C_ID, p.FORM_A_ID].filter(Boolean).forEach(id => {
    const f = FormApp.openById(id);
    f.getItems().filter(i => i.getTitle() === TC.turma)[0].asListItem().setChoiceValues(tt.turmas);
    f.getItems().filter(i => i.getTitle() === TC.dupla)[0].asListItem().setChoiceValues(numeros(tt.duplas));
  });
}

/** Para quem instalou antes da aba Turmas: cria a aba com as turmas que já estão no formulário. */
function adicionarAbaTurmas() {
  const props = PropertiesService.getScriptProperties();
  const p = props.getProperties();
  if (!p.GESTAO_ID) throw new Error('Ainda não instalado: execute "instalar".');
  const g = SpreadsheetApp.openById(p.GESTAO_ID);
  if (p.ABA_TURMAS && g.getSheets().some(s => String(s.getSheetId()) === p.ABA_TURMAS)) {
    Logger.log('A aba Turmas já existe.');
    return;
  }
  const atual = turmasAtuais(Object.assign({}, p, { ABA_TURMAS: '' }));
  const sh = criarAbaTurmas(g, atual.turmas, atual.duplas);
  props.setProperty('ABA_TURMAS', String(sh.getSheetId()));
  const leia = g.getSheets().filter(s => s.getName() === 'Leia-me')[0];
  if (leia) escreverLeiaMe(leia);
  aplicarTurmas();
  Logger.log('Aba Turmas criada com: ' + atual.turmas.join(', ') + ' (' + atual.duplas + ' duplas).');
}

// ------------------------------------------------------------------ trilhas

/**
 * Aba "Trilhas" da Gestão: a trilha começa na linha com o nome (coluna A) e segue nas linhas de baixo
 * com a coluna A vazia, um conceito por linha. Ativa = "Sim" põe a trilha no jogo; "Não" tira (nada se apaga).
 */
function criarAbaTrilhas(ss, trilhas) {
  const sh = ss.insertSheet('Trilhas');
  const linhas = [['Trilha', 'Subtítulo', 'Ativa', 'Conceito', 'Definição (aparece no jogo em "Ver o conceito")', '', 'Como usar']];
  trilhas.forEach(t => t.conceitos.forEach((c, i) => linhas.push(i
    ? ['', '', '', c[0], c[1]]
    : [t.nome, t.subtitulo, t.ativa === false ? 'Não' : 'Sim', c[0], c[1]])));
  const ajuda = [
    'Trilha nova: escreva o nome na coluna A, o subtítulo em B',
    'e os conceitos (um por linha) em D e E, deixando A vazia',
    'nas linhas de baixo. Deixe "Ativa" vazia enquanto prepara.',
    'Quando estiver pronta, mude "Ativa" para Sim: a trilha',
    'entra no formulário e no app sozinha (em até 1 minuto).',
    '',
    'Desativar: mude para Não. A trilha some do formulário e do',
    'app, mas questões, pontos e resultados ficam guardados;',
    'mude para Sim para ela voltar.',
    '',
    'Não troque o nome de uma trilha que já está no jogo: o',
    'nome liga as questões e os pontos a ela.',
  ];
  ajuda.forEach((a, i) => {
    while (linhas.length < i + 2) linhas.push(['', '', '', '', '']);
    linhas[i + 1][6] = a;
  });
  escreverTabela(sh, linhas);
  sh.getRange(2, 3, sh.getMaxRows() - 1, 1)
    .setDataValidation(SpreadsheetApp.newDataValidation().requireValueInList(['Sim', 'Não'], true).build());
  sh.setFrozenRows(1);
  sh.setColumnWidth(1, 130);
  sh.setColumnWidth(2, 170);
  sh.setColumnWidth(3, 60);
  sh.setColumnWidth(4, 190);
  sh.setColumnWidth(5, 460);
  sh.setColumnWidth(6, 30);
  sh.setColumnWidth(7, 400);
  return sh;
}

/** Trilhas da aba Trilhas (sem ela, as de CONFIG): {nome, subtitulo, ativa, conceitos: [[nome, definição]]}. */
function trilhasAtuais(p) {
  const padrao = CONFIG.trilhas.map(t => ({ nome: t.nome, subtitulo: t.subtitulo, ativa: true, conceitos: t.conceitos }));
  if (!p.ABA_TRILHAS) return padrao;
  const v = abaPorId(SpreadsheetApp.openById(p.GESTAO_ID), p.ABA_TRILHAS).getDataRange().getValues();
  const limpo = x => String(x === null || x === undefined ? '' : x).trim().replace(/\s+/g, ' ');
  const lista = [];
  let atual = null;
  for (let r = 1; r < v.length; r++) {
    const nome = limpo(v[r][0]), conceito = limpo(v[r][3]);
    if (nome) {
      atual = lista.filter(t => t.nome.toLowerCase() === nome.toLowerCase())[0];
      if (!atual) {
        atual = { nome, subtitulo: limpo(v[r][1]), ativa: /^s/i.test(limpo(v[r][2])), conceitos: [] };
        lista.push(atual);
      }
    }
    if (atual && conceito && atual.conceitos.every(c => c[0].toLowerCase() !== conceito.toLowerCase())) {
      atual.conceitos.push([conceito, String(v[r][4] || '').trim()]);
    }
  }
  return lista.length ? lista : padrao;
}

/** As trilhas que estão no jogo: ativas, com conceitos e já com a sua seção no formulário. */
function trilhasDoJogo(p) {
  const itens = JSON.parse(p.ITENS_CONCEITO || '{}');
  return trilhasAtuais(p).filter(t => t.ativa && t.conceitos.length && itens[t.nome]);
}

/**
 * Leva a aba Trilhas para o formulário (seção nova para cada trilha nova, listas de conceitos, quais
 * aparecem na pergunta "Trilha") e para o app (Config e Banco).
 */
function aplicarTrilhas() {
  const trava = LockService.getScriptLock();
  if (!trava.tryLock(30000)) return;
  try {
    const props = PropertiesService.getScriptProperties();
    const p = props.getProperties();
    const ativas = trilhasAtuais(p).filter(t => t.ativa && t.conceitos.length);
    if (!ativas.length) throw new Error('Nenhuma trilha ativa com conceitos na aba Trilhas: nada mudou.');
    const fq = FormApp.openById(p.FORM_Q_ID);
    const itens = JSON.parse(p.ITENS_CONCEITO), campos = JSON.parse(p.CAMPOS_Q);
    const questao = fq.getItems(FormApp.ItemType.PAGE_BREAK).filter(i => i.getTitle() === PAGINA_QUESTAO)[0];
    if (!questao) throw new Error('O formulário perdeu a página "' + PAGINA_QUESTAO + '".');

    ativas.forEach(t => {
      const nomes = t.conceitos.map(c => c[0]);
      if (itens[t.nome]) {
        fq.getItemById(Number(itens[t.nome])).asListItem().setChoiceValues(nomes);
        paginaDaTrilha(fq, itens[t.nome]).setHelpText(t.subtitulo);
        return;
      }
      // trilha nova: a seção entra logo antes de "A questão"
      const pos = questao.getIndex();
      const pg = fq.addPageBreakItem().setTitle(t.nome).setHelpText(t.subtitulo);
      const lista = fq.addListItem().setTitle(T.conceito(t.nome)).setChoiceValues(nomes).setRequired(true)
        .setHelpText(AJUDA_CONCEITO);
      fq.moveItem(pg.getIndex(), pos);
      fq.moveItem(lista.getIndex(), pos + 1);
      // a seção que vinha antes (a da trilha que era a última) agora precisa pular esta
      pg.setGoToPage(questao.asPageBreakItem());
      itens[t.nome] = lista.getId();
      campos['conceito:' + t.nome] = entrada(fq, lista, nomes[0]);
    });

    const pergunta = fq.getItems(FormApp.ItemType.MULTIPLE_CHOICE).filter(i => i.getTitle() === T.trilha)[0]
      .asMultipleChoiceItem();
    pergunta.setChoices(ativas.map(t => pergunta.createChoice(t.nome, paginaDaTrilha(fq, itens[t.nome]))));
    props.setProperties({ ITENS_CONCEITO: JSON.stringify(itens), CAMPOS_Q: JSON.stringify(campos) });
    escreverConfig();
  } finally {
    trava.releaseLock();
  }
  atualizar();   // o banco ganha ou perde as questões das trilhas que mudaram
}

/** A quebra de página (seção) da trilha: o item logo antes da lista de conceitos. */
function paginaDaTrilha(fq, idLista) {
  const i = fq.getItemById(Number(idLista)).getIndex();
  return fq.getItems()[i - 1].asPageBreakItem();
}

function aplicarTrilhasAgora() {
  aplicarTrilhas();
  const nomes = trilhasDoJogo(PropertiesService.getScriptProperties().getProperties()).map(t => t.nome);
  SpreadsheetApp.getActive().toast('No jogo: ' + nomes.join(', '), 'Trilhas aplicadas');
}

/** Para quem instalou antes da aba Trilhas: cria a aba com as trilhas de CONFIG. */
function adicionarAbaTrilhas() {
  const props = PropertiesService.getScriptProperties();
  const p = props.getProperties();
  if (!p.GESTAO_ID) throw new Error('Ainda não instalado: execute "instalar".');
  const g = SpreadsheetApp.openById(p.GESTAO_ID);
  if (p.ABA_TRILHAS && g.getSheets().some(s => String(s.getSheetId()) === p.ABA_TRILHAS)) {
    Logger.log('A aba Trilhas já existe.');
    return;
  }
  const sh = criarAbaTrilhas(g, CONFIG.trilhas);
  props.setProperty('ABA_TRILHAS', String(sh.getSheetId()));
  const leia = g.getSheets().filter(s => s.getName() === 'Leia-me')[0];
  if (leia) escreverLeiaMe(leia);
  aplicarTrilhas();
  Logger.log('Aba Trilhas criada com: ' + CONFIG.trilhas.map(t => t.nome).join(', ') + '.');
}

// ------------------------------------------------------------------ zerar

/** Zera a pontuação: um código novo faz os resultados antigos pararem de contar e os celulares zerarem. */
function zerarPontuacao() {
  const ui = interfaceDaPlanilha();
  const ok = ui.alert('Zerar a pontuação',
    'Todas as duplas voltam a 0 ponto em todas as trilhas. O ranking e os resumos recomeçam do zero.\n\n'
    + 'As questões continuam. Os resultados antigos ficam guardados na aba Resultados, mas deixam de contar.\n\n'
    + 'Cada celular zera ao se atualizar (precisa de internet).\n\nZerar a pontuação agora?',
    ui.ButtonSet.YES_NO);
  if (ok !== ui.Button.YES) return;
  novoCodigo();
  atualizar();
  SpreadsheetApp.getActive().toast('Pontuação zerada. Os celulares zeram na próxima atualização.', 'Filósofos em Jogo');
}

/** Zera tudo: guarda uma cópia, apaga questões e resultados, zera a pontuação e põe as questões de exemplo. */
function zerarTudo() {
  const ui = interfaceDaPlanilha();
  const r = ui.prompt('Zerar tudo',
    'Apaga TODAS as questões e todos os resultados e zera a pontuação de todas as duplas. '
    + 'Depois entram só os exemplos: questões (6 por trilha ativa), confrontos da Ágora e argumentos do Labirinto.\n\n'
    + 'Antes, uma cópia das abas Questões e Resultados é guardada numa planilha "Arquivo", na mesma pasta do Drive. '
    + 'Turmas e trilhas continuam como estão.\n\nPara confirmar, escreva ZERAR:',
    ui.ButtonSet.OK_CANCEL);
  if (r.getSelectedButton() !== ui.Button.OK || r.getResponseText().trim().toUpperCase() !== 'ZERAR') {
    SpreadsheetApp.getActive().toast('Nada foi apagado.', 'Zerar tudo');
    return;
  }
  const p = PropertiesService.getScriptProperties().getProperties();
  const gestao = SpreadsheetApp.openById(p.GESTAO_ID);
  const questoes = abaPorId(gestao, p.ABA_QUESTOES), resultados = abaPorId(gestao, p.ABA_RESULTADOS);
  const confrontos = p.ABA_CONFRONTOS ? abaPorId(gestao, p.ABA_CONFRONTOS) : null;
  const argumentos = p.ABA_ARGUMENTOS ? abaPorId(gestao, p.ABA_ARGUMENTOS) : null;
  const arquivo = arquivar(p, [questoes, resultados].concat(confrontos ? [confrontos] : [], argumentos ? [argumentos] : []));

  const trava = LockService.getScriptLock();
  if (!trava.tryLock(30000)) throw new Error('O script está ocupado; tente de novo em um minuto. Nada foi apagado.');
  try {
    apagarRespostas(questoes);
    apagarRespostas(resultados);
    FormApp.openById(p.FORM_Q_ID).deleteAllResponses();
    FormApp.openById(p.FORM_R_ID).deleteAllResponses();
    if (confrontos) {
      apagarRespostas(confrontos);
      FormApp.openById(p.FORM_C_ID).deleteAllResponses();
    }
    if (argumentos) {
      apagarRespostas(argumentos);
      FormApp.openById(p.FORM_A_ID).deleteAllResponses();
    }
  } finally {
    trava.releaseLock();
  }
  novoCodigo();
  adicionarQuestoesDeTeste();
  if (confrontos) adicionarConfrontosDeExemplo();
  if (argumentos) adicionarArgumentosDeExemplo();
  ui.alert('Pronto', 'Tudo zerado; estão no jogo as questões de exemplo das trilhas ativas.\n\nCópia do que havia antes:\n'
    + arquivo, ui.ButtonSet.OK);
}

function interfaceDaPlanilha() {
  try {
    return SpreadsheetApp.getUi();
  } catch (e) {
    throw new Error('Use o menu "Filósofos em Jogo" na planilha de Gestão: lá ele pede confirmação antes de zerar.');
  }
}

function novoCodigo() {
  PropertiesService.getScriptProperties().setProperty('CODIGO', Utilities.getUuid().replace(/-/g, '').slice(0, 10));
  escreverConfig();
}

/** Copia as abas para uma planilha nova "Arquivo …" na pasta do jogo e devolve o link dela. */
function arquivar(p, abas) {
  const quando = Utilities.formatDate(new Date(), Session.getScriptTimeZone(), 'dd-MM-yyyy HH:mm');
  const ss = SpreadsheetApp.create('Filósofos em Jogo — Arquivo ' + quando);
  const vazia = ss.getSheets()[0];
  abas.forEach(a => a.copyTo(ss).setName(a.getName()));
  ss.deleteSheet(vazia);
  DriveApp.getFileById(ss.getId()).moveTo(DriveApp.getFileById(p.GESTAO_ID).getParents().next());
  return ss.getUrl();
}

/** Apaga as linhas de respostas, deixando o cabeçalho (a aba precisa de ao menos uma linha a mais). */
function apagarRespostas(sh) {
  const n = sh.getLastRow() - 1;
  if (n < 1) return;
  if (sh.getMaxRows() <= n + 1) sh.insertRowsAfter(sh.getMaxRows(), 1);
  sh.deleteRows(2, n);
}

// ------------------------------------------------------------------ questões de teste

const MARCA_TESTE = 'Questão de teste (pode rejeitar)';

/**
 * Questões de exemplo, 6 por trilha, para experimentar o jogo: Kant (a do mockup e outras no mesmo
 * formato), Rousseau, Marx e Byung-Chul Han. Sem "trilha", a questão é de Kant.
 */
const QUESTOES_TESTE = [
  {
    conceito: 'Imperativo categórico', nivel: 2,
    enunciado: 'Um estudante encontra a prova do colega e poderia usá-la sem ser descoberto. Para Kant, a ação só seria moralmente correta se',
    alternativas: ['Rendesse mais nota para a dupla', 'Pudesse ser desejada como regra universal', 'Fosse aprovada pela maioria da turma', 'Evitasse qualquer punição'],
    gabarito: 'B',
    comentarios: [
      'Buscar vantagem é agir por inclinação, por interesse. Para Kant, o resultado não dá valor moral à ação.',
      'É o imperativo categórico: agir só segundo a máxima que se possa querer como lei universal. Se todos usassem a prova alheia, a própria prova perderia o sentido.',
      'A aprovação da maioria não torna uma ação correta para Kant. A lei moral vem da razão, não da opinião.',
      'Evitar castigo é heteronomia: a ação seria movida pelo medo, e não pelo dever.',
    ],
    pista: 'Pensem: a regra por trás da ação poderia valer para todo mundo, sempre?',
    missao: 'Escrevam a regra da ação ("Posso usar a prova do colega quando...") e testem se ela funciona como regra universal.',
  },
  {
    conceito: 'Dever e inclinação', nivel: 1,
    enunciado: 'Um comerciante nunca engana os clientes, mas só porque teme perder a freguesia. Segundo Kant, essa ação',
    alternativas: ['Tem pleno valor moral, pois o resultado é bom', 'É conforme ao dever, mas não é feita por dever', 'É imoral, porque o comerciante quer lucrar', 'Tem valor moral, porque segue a vontade da maioria'],
    gabarito: 'B',
    comentarios: [
      'Para Kant, o valor moral não está nas consequências, mas no motivo da ação.',
      'É o exemplo do próprio Kant na Fundamentação da Metafísica dos Costumes: ser honesto por interesse é agir conforme ao dever, mas não por dever.',
      'Querer lucrar não torna a ação imoral: o comerciante não faz nada errado. A ação apenas não tem valor moral.',
      'A maioria não é critério moral para Kant.',
    ],
    pista: 'Separem o que o comerciante faz do motivo pelo qual ele faz.',
    missao: 'Imaginem o mesmo comerciante agindo por dever: o que mudaria no motivo, mesmo que a ação fosse igual?',
  },
  {
    conceito: 'Dignidade da pessoa', nivel: 2,
    enunciado: 'Uma empresa paga voluntários para testar um remédio arriscado sem contar a eles os perigos, porque o resultado pode salvar muitas vidas. Para Kant, o problema central é que',
    alternativas: ['O resultado do teste não é garantido', 'Os voluntários estão sendo usados apenas como meio', 'A empresa vai lucrar demais com o remédio', 'A maioria da população não foi consultada'],
    gabarito: 'B',
    comentarios: [
      'Para Kant, o erro não está na incerteza do resultado: mesmo com sucesso garantido, a ação seria errada.',
      'Ao esconder os riscos, a empresa trata as pessoas só como instrumento. Para Kant, a pessoa é fim em si mesma e tem dignidade, não preço.',
      'O lucro não é o centro do problema kantiano; o problema existiria mesmo sem lucro.',
      'Consultar a maioria não resolve: os voluntários continuariam enganados.',
    ],
    pista: 'Os voluntários sabem o que estão aceitando? Estão sendo tratados como fim ou como meio?',
    missao: 'Reescrevam a situação de um jeito que respeite a dignidade dos voluntários. O que precisa mudar?',
  },
  {
    conceito: 'Autonomia', nivel: 2,
    enunciado: 'Um aluno não cola na prova só porque o professor está olhando. Para Kant, ele age de modo',
    alternativas: ['Autônomo, pois segue uma regra', 'Heterônomo, pois o motivo vem de fora: o medo de ser pego', 'Autônomo, pois escolheu livremente não colar', 'Moral, pois o resultado é bom'],
    gabarito: 'B',
    comentarios: [
      'Seguir uma regra não basta: importa de onde ela vem. Aqui ela vem da vigilância do professor.',
      'Heteronomia é agir por leis vindas de fora (medo, castigo, recompensa). Autonomia é dar a si mesmo a lei pela razão.',
      'Ele não escolheu pela razão: sem o professor na sala, talvez colasse.',
      'Para Kant, o resultado não define o valor moral da ação.',
    ],
    pista: 'De onde vem a regra que ele está seguindo: da própria razão ou do medo?',
    missao: 'Descrevam o mesmo aluno agindo com autonomia: o que ele pensaria sozinho, sem o professor na sala?',
  },
  {
    conceito: 'Esclarecimento', nivel: 1,
    enunciado: 'No texto "Resposta à pergunta: o que é o Esclarecimento?", Kant chama de "menoridade"',
    alternativas: ['A idade antes dos 18 anos', 'A incapacidade de usar o próprio entendimento sem a direção de outro', 'A falta de estudo formal', 'A obediência às leis do Estado'],
    gabarito: 'B',
    comentarios: [
      'Não é idade: um adulto pode viver na menoridade, e Kant diz que muitos vivem por preguiça e covardia.',
      'É a definição de Kant. Esclarecimento é sair dessa menoridade: "Sapere aude! Tem coragem de servir-te do teu próprio entendimento."',
      'Estudar não basta: alguém instruído pode continuar deixando que outros pensem por ele.',
      'Kant defende obedecer às leis no uso privado da razão; menoridade é outra coisa.',
    ],
    pista: 'Kant está falando de idade ou de coragem de pensar por conta própria?',
    missao: 'Deem um exemplo atual de alguém que "terceiriza" o próprio pensamento (um influenciador, um app, uma IA...).',
  },
  {
    conceito: 'Imperativo categórico', nivel: 3,
    enunciado: 'Alguém pensa: "Posso fazer uma promessa falsa para conseguir um empréstimo quando estiver em apuros". Segundo Kant, ao universalizar essa máxima',
    alternativas: ['Ela funciona, porque todos às vezes estão em apuros', 'Ela se destrói, pois ninguém mais acreditaria em promessas', 'Ela é válida se o dinheiro for devolvido depois', 'Ela depende das consequências para cada pessoa'],
    gabarito: 'B',
    comentarios: [
      'Estar em apuros não justifica: o teste é se a regra pode valer para todos sem se contradizer.',
      'É o exemplo da Fundamentação: se todos prometessem falsamente, a própria promessa perderia o sentido. A máxima se contradiz.',
      'Devolver depois não muda a máxima, que já começa com uma mentira.',
      'O imperativo categórico não depende das consequências; isso seria um imperativo hipotético.',
    ],
    pista: 'Se todo mundo fizesse promessas falsas, alguém ainda acreditaria numa promessa?',
    missao: 'Escrevam a máxima como lei universal ("Todos podem prometer falsamente quando...") e mostrem onde ela se contradiz.',
  },

  // ---------------------------------------------------------------- Rousseau
  {
    trilha: 'Rousseau', conceito: 'Estado de natureza', nivel: 1,
    enunciado: 'Para Rousseau, no estado de natureza, antes da vida em sociedade, o ser humano',
    alternativas: ['Vivia em guerra de todos contra todos, movido pelo medo', 'Era livre, tinha poucas necessidades e era movido pelo amor de si e pela piedade', 'Já era dono de terras e precisava de leis para protegê-las', 'Era mau por natureza, e só a sociedade o tornou bom'],
    gabarito: 'B',
    comentarios: [
      'Essa é a visão de Hobbes. Rousseau critica justamente a ideia de que o homem natural seria violento.',
      'Para Rousseau, o homem natural é livre e autossuficiente, guiado pelo amor de si (cuidar da própria vida) e pela piedade (não gostar de ver o outro sofrer).',
      'Para Rousseau, a propriedade surge depois, e é com ela que começa a desigualdade.',
      'É o contrário: para Rousseau, o homem nasce bom e a sociedade o corrompe.',
    ],
    pista: 'Rousseau concorda com Hobbes que o homem natural é violento?',
    missao: 'Escrevam duas diferenças entre o homem natural de Hobbes e o de Rousseau.',
  },
  {
    trilha: 'Rousseau', conceito: 'Desigualdade', nivel: 2,
    enunciado: '"O primeiro que, tendo cercado um terreno, lembrou-se de dizer: isto é meu, e encontrou pessoas simples o bastante para acreditar nele, foi o verdadeiro fundador da sociedade civil." Com essa frase, Rousseau quer mostrar que',
    alternativas: ['A propriedade privada é um direito natural, anterior à sociedade', 'A grande desigualdade entre as pessoas nasce de convenções, como a propriedade, e não da natureza', 'A sociedade civil surgiu para acabar com a desigualdade natural', 'Quem cercou o terreno agiu certo, porque trabalhou mais'],
    gabarito: 'B',
    comentarios: [
      'Rousseau diz o contrário: a propriedade é uma invenção social, não um direito natural (essa é mais a posição de Locke).',
      'No Discurso sobre a origem da desigualdade, a desigualdade natural (força, idade) é pequena; a moral ou política nasce com a propriedade e as convenções.',
      'Para Rousseau, a sociedade civil consolidou a desigualdade em vez de acabar com ela.',
      'O texto critica quem cercou o terreno e quem acreditou nele; não há elogio ao mérito.',
    ],
    pista: 'A frase elogia ou critica quem disse "isto é meu"?',
    missao: 'Deem um exemplo atual de desigualdade que vem de convenções sociais, e não da natureza.',
  },
  {
    trilha: 'Rousseau', conceito: 'Contrato social', nivel: 2,
    enunciado: 'Rousseau procura uma forma de associação em que cada um, unindo-se a todos, "obedeça apenas a si mesmo e permaneça tão livre quanto antes". Isso é possível porque',
    alternativas: ['Cada um entrega todos os seus direitos a um rei, que garante a paz', 'Cada um se entrega à comunidade inteira e passa a obedecer às leis que ajudou a fazer', 'Cada um continua vivendo como no estado de natureza, sem leis', 'Só os mais sábios fazem as leis, e os outros obedecem'],
    gabarito: 'B',
    comentarios: [
      'Essa é a solução de Hobbes, o soberano absoluto. Para Rousseau, obedecer a um senhor é perder a liberdade.',
      'No contrato social, cada um se dá a todos e não se dá a ninguém em particular. Obedecer à lei que eu mesmo, como cidadão, ajudei a fazer é ser livre.',
      'O contrato cria leis e um corpo político; não é a volta ao estado de natureza.',
      'Para Rousseau, o poder de fazer as leis é do povo inteiro, não de um grupo.',
    ],
    pista: 'Se a lei vem de mim mesmo, como cidadão, obedecer a ela é perder a liberdade?',
    missao: 'Expliquem com as palavras de vocês a diferença entre obedecer a um senhor e obedecer a uma lei que vocês ajudaram a criar.',
  },
  {
    trilha: 'Rousseau', conceito: 'Vontade geral', nivel: 3,
    enunciado: 'Numa votação sobre o uso do pátio, cada aluno vota pensando só no que é melhor para si. Para Rousseau, a soma desses votos expressa',
    alternativas: ['A vontade geral, porque representa a maioria', 'A vontade de todos, que é só a soma dos interesses particulares', 'A soberania popular na sua forma mais perfeita', 'O estado de natureza dentro da escola'],
    gabarito: 'B',
    comentarios: [
      'Maioria não basta. A vontade geral visa o bem comum; se cada um pensa só em si, o resultado não é vontade geral.',
      'Rousseau distingue a vontade de todos (a soma das vontades particulares) da vontade geral (voltada para o bem comum).',
      'A soberania popular pede que o povo decida como corpo político, pensando no bem comum.',
      'Há regras e votação: não é estado de natureza.',
    ],
    pista: 'Votar pensando em si é o mesmo que votar pensando no bem comum?',
    missao: 'Reescrevam a pergunta da votação de um jeito que leve cada aluno a pensar no bem comum.',
  },
  {
    trilha: 'Rousseau', conceito: 'Soberania popular', nivel: 2,
    enunciado: 'Para Rousseau, a soberania não pode ser representada. Isso significa que',
    alternativas: ['O povo escolhe representantes e deixa que eles decidam tudo', 'A soberania é do povo, que não pode entregá-la a ninguém: as leis precisam ser aprovadas pelo próprio povo', 'O rei é o único soberano legítimo', 'A soberania pode ser dividida entre vários grupos'],
    gabarito: 'B',
    comentarios: [
      'Rousseau critica isso. Sobre os ingleses, disse que eram livres só durante a eleição dos membros do parlamento; depois, voltavam a ser escravos.',
      'Para Rousseau, a soberania é inalienável e indivisível. O povo pode ter quem execute as leis, mas a lei precisa vir do próprio povo.',
      'O soberano, para Rousseau, é o povo, não o rei.',
      'Rousseau afirma que a soberania é indivisível.',
    ],
    pista: 'Quem faz a lei pode passar esse poder para outra pessoa?',
    missao: 'Leiam o que Rousseau disse sobre os ingleses e as eleições e expliquem a crítica dele.',
  },
  {
    trilha: 'Rousseau', conceito: 'Contrato social', nivel: 1,
    enunciado: 'O livro "Do contrato social" começa assim: "O homem nasce livre, e por toda parte encontra-se a ferros." Com isso, Rousseau quer',
    alternativas: ['Defender que a escravidão é natural', 'Entender o que pode tornar legítima a vida em sociedade, já que ela tira a liberdade natural', 'Mostrar que a liberdade é impossível', 'Pedir a volta ao estado de natureza'],
    gabarito: 'B',
    comentarios: [
      'Rousseau combate a escravidão: nenhum ser humano tem autoridade natural sobre outro.',
      'A pergunta do livro é: o que torna legítimas as "correntes" da vida social? A resposta é o contrato social, que troca a liberdade natural pela liberdade civil.',
      'O livro busca justamente uma liberdade possível dentro da sociedade.',
      'Rousseau não propõe voltar à natureza; propõe uma sociedade legítima.',
    ],
    pista: 'Ele quer quebrar as correntes, aceitá-las ou entender quando elas são legítimas?',
    missao: 'Expliquem a diferença entre liberdade natural e liberdade civil, com um exemplo da escola.',
  },

  // ---------------------------------------------------------------- Marx
  {
    trilha: 'Marx', conceito: 'Trabalho e alienação', nivel: 1,
    enunciado: 'Um operário passa o dia apertando o mesmo parafuso numa linha de montagem, não sabe para onde vai o carro e não decide nada sobre o próprio trabalho. Para Marx, isso é um exemplo de',
    alternativas: ['Trabalho alienado: o trabalhador fica estranho ao produto e ao próprio trabalho', 'Realização plena do ser humano pelo trabalho', 'Liberdade de escolha no mercado', 'Ideologia religiosa'],
    gabarito: 'A',
    comentarios: [
      'Para Marx, no capitalismo o trabalhador se torna estranho (alienado) ao produto, ao processo de trabalho, à própria humanidade e aos outros trabalhadores.',
      'Marx vê o trabalho como a atividade que poderia realizar o ser humano, mas não nessas condições.',
      'O operário não escolhe nada: a cena mostra o contrário da liberdade.',
      'A religião não aparece na cena; o tema é o trabalho.',
    ],
    pista: 'O operário se reconhece no que produz?',
    missao: 'Listem três trabalhos em que a pessoa se reconhece no que faz e três em que não se reconhece.',
  },
  {
    trilha: 'Marx', conceito: 'Mais-valia', nivel: 2,
    enunciado: 'Uma trabalhadora tem uma jornada de 8 horas, mas em 4 horas já produz o equivalente ao seu salário. Para Marx, o valor produzido nas outras 4 horas',
    alternativas: ['É mais-valia: trabalho não pago, que fica com o dono dos meios de produção', 'Fica com a trabalhadora, que recebe tudo no fim do mês', 'Desaparece, porque não tem valor', 'Vai para o Estado na forma de impostos'],
    gabarito: 'A',
    comentarios: [
      'É a definição de mais-valia: a diferença entre o valor que o trabalho produz e o que o trabalhador recebe como salário.',
      'Ela recebe o salário, que equivale ao que produziu nas 4 primeiras horas.',
      'Para Marx, o trabalho é a fonte do valor: essas horas produzem valor.',
      'Imposto é outra coisa; a mais-valia fica com o capitalista.',
    ],
    pista: 'Quem fica com o que foi produzido depois que o salário já foi "pago"?',
    missao: 'Desenhem a jornada de trabalho: quantas horas pagam o salário e quantas geram mais-valia.',
  },
  {
    trilha: 'Marx', conceito: 'Luta de classes', nivel: 1,
    enunciado: '"A história de todas as sociedades até hoje é a história da luta de classes." Nessa frase do Manifesto Comunista, Marx e Engels afirmam que',
    alternativas: ['A história é feita pelas ideias dos grandes homens', 'A história é movida pelo conflito entre grupos com interesses opostos, como senhores e servos, burgueses e proletários', 'As classes sociais sempre viveram em harmonia', 'A luta de classes começou só no século XX'],
    gabarito: 'B',
    comentarios: [
      'Marx critica a ideia de que a história é feita por ideias ou heróis: ela é movida pelas condições materiais e pelos conflitos sociais.',
      'Para Marx e Engels, livres e escravos, senhores e servos, burgueses e proletários sempre estiveram em oposição.',
      'Contradiz a frase: a história é de luta, não de harmonia.',
      'A frase fala de "todas as sociedades até hoje".',
    ],
    pista: 'A frase fala de harmonia ou de conflito?',
    missao: 'Escolham um período da história e identifiquem quais classes estavam em conflito, e por quê.',
  },
  {
    trilha: 'Marx', conceito: 'Luta de classes', nivel: 2,
    enunciado: 'Para Marx, a burguesia e o proletariado se diferenciam principalmente',
    alternativas: ['Pela renda: quem ganha mais é burguês', 'Pela posição na produção: a burguesia é dona dos meios de produção, e o proletariado vende a sua força de trabalho', 'Pela religião que seguem', 'Pelo nível de estudo'],
    gabarito: 'B',
    comentarios: [
      'A renda importa, mas o critério de Marx é a relação com os meios de produção.',
      'Para Marx, as classes se definem pelo lugar na produção: quem possui fábricas, terras e máquinas, e quem só tem a força de trabalho para vender.',
      'A religião não define a classe para Marx.',
      'O estudo pode mudar a renda, mas não define a classe na teoria de Marx.',
    ],
    pista: 'Quem é dono das máquinas e quem precisa vender o próprio trabalho?',
    missao: 'Classifiquem cinco profissões pelo critério de Marx e discutam os casos difíceis.',
  },
  {
    trilha: 'Marx', conceito: 'Materialismo histórico', nivel: 3,
    enunciado: '"Não é a consciência dos homens que determina o seu ser; ao contrário, é o seu ser social que determina a sua consciência." Segundo Marx, isso significa que',
    alternativas: ['As ideias de uma época dependem das condições materiais de vida, como a forma de produzir', 'Cada pessoa escolhe livremente o que pensa, sem influência da sociedade', 'A consciência cria o mundo material', 'As leis e a política não têm relação com a economia'],
    gabarito: 'A',
    comentarios: [
      'É o materialismo histórico: a base econômica (infraestrutura) condiciona a política, o direito e as ideias (superestrutura).',
      'Marx não nega o pensamento, mas mostra que ele é condicionado pela vida social.',
      'Essa é uma posição idealista, que Marx inverte.',
      'Para Marx, a política e o direito fazem parte da superestrutura, ligada à base econômica.',
    ],
    pista: 'Para Marx, o que vem primeiro: as ideias ou o modo de viver e de produzir?',
    missao: 'Deem um exemplo de ideia que mudou porque a forma de trabalhar ou de produzir mudou.',
  },
  {
    trilha: 'Marx', conceito: 'Ideologia', nivel: 2,
    enunciado: 'Uma propaganda diz que "quem se esforça sempre vence", sem falar das diferenças de oportunidade entre as pessoas. Na perspectiva de Marx, essa mensagem pode funcionar como',
    alternativas: ['Ciência neutra sobre a sociedade', 'Ideologia: apresenta o interesse de uma classe como se fosse verdade para todos e esconde a desigualdade', 'Crítica à exploração do trabalho', 'Prova de que não existem classes sociais'],
    gabarito: 'B',
    comentarios: [
      'Para Marx, as ideias sobre a sociedade não são neutras: costumam refletir a posição de quem as produz.',
      'Marx chama de ideologia o conjunto de ideias que faz a situação da classe dominante parecer natural e justa para todos.',
      'A mensagem não critica a exploração; ela a esconde.',
      'A mensagem esconde as classes, mas isso não prova que elas não existam.',
    ],
    pista: 'A frase mostra ou esconde as diferenças de ponto de partida?',
    missao: 'Encontrem outra frase do dia a dia que naturaliza uma desigualdade e expliquem o que ela esconde.',
  },

  // ---------------------------------------------------------------- Byung-Chul Han
  {
    trilha: 'Byung-Chul Han', conceito: 'Sociedade do cansaço', nivel: 1,
    enunciado: 'Para Byung-Chul Han, as doenças típicas do nosso tempo, como depressão, burnout e déficit de atenção, são causadas principalmente',
    alternativas: ['Por vírus e bactérias, como nas epidemias antigas', 'Pelo excesso de desempenho e de positividade, que esgota as pessoas', 'Pela falta de estímulos e de informação', 'Pelas proibições rígidas da sociedade disciplinar'],
    gabarito: 'B',
    comentarios: [
      'Han faz o contraste: o século passado foi "imunológico" (combater o que vem de fora); o nosso é neuronal.',
      'Em "Sociedade do cansaço", Han diz que o excesso, e não a falta, produz o esgotamento.',
      'É o contrário: há estímulos demais.',
      'As proibições marcavam a sociedade disciplinar, que Han diz estar ficando para trás.',
    ],
    pista: 'O problema de hoje é ter de menos ou ter demais?',
    missao: 'Anotem por um dia quantas notificações e tarefas vocês recebem e discutam se isso cansa.',
  },
  {
    trilha: 'Byung-Chul Han', conceito: 'Sociedade do desempenho', nivel: 2,
    enunciado: 'Han diz que passamos de uma sociedade do "você deve" para uma sociedade do "você pode". Na sociedade do desempenho,',
    alternativas: ['As pessoas são controladas principalmente por muros, prisões e proibições', 'Cada um se vê como empresário de si mesmo e se cobra produzir sempre mais', 'Ninguém mais trabalha, porque tudo é permitido', 'O Estado decide tudo o que cada pessoa deve fazer'],
    gabarito: 'B',
    comentarios: [
      'Essa é a sociedade disciplinar, descrita por Foucault, que Han considera superada.',
      'O "você pode" parece liberdade, mas vira uma cobrança sem limite: sempre dá para render mais.',
      'Trabalha-se mais, e não menos.',
      'O controle não vem de fora, do Estado, mas de dentro de cada um.',
    ],
    pista: 'Quem cobra mais: o chefe que proíbe ou a pessoa que acha que sempre pode mais?',
    missao: 'Encontrem três frases motivacionais nas redes e discutam se elas libertam ou cobram.',
  },
  {
    trilha: 'Byung-Chul Han', conceito: 'Autoexploração', nivel: 2,
    enunciado: 'Uma estudante faz cursos à noite, estuda no fim de semana e se sente culpada quando descansa, embora ninguém a obrigue. Para Han, ela vive',
    alternativas: ['Uma autoexploração: ela é, ao mesmo tempo, quem explora e quem é explorada', 'Uma exploração clássica, imposta por um patrão', 'Uma vida contemplativa', 'Um estado de natureza'],
    gabarito: 'A',
    comentarios: [
      'Para Han, o sujeito do desempenho explora a si mesmo acreditando ser livre: agressor e vítima são a mesma pessoa.',
      'Não há patrão obrigando; a cobrança vem dela mesma.',
      'A contemplação é o oposto: parar, demorar-se, não produzir.',
      'Conceito de Hobbes e de Rousseau, sem relação com a cena.',
    ],
    pista: 'Quem está cobrando a estudante?',
    missao: 'Escrevam um "direito ao descanso" para a turma e expliquem por que ele seria importante para Han.',
  },
  {
    trilha: 'Byung-Chul Han', conceito: 'Excesso de positividade', nivel: 3,
    enunciado: 'Segundo Han, o que mais adoece hoje não é a "negatividade" (o proibido, o estranho, o inimigo), mas o excesso de positividade. Um exemplo de excesso de positividade é',
    alternativas: ['Uma lei que proíbe circular à noite', 'Um vírus que ataca o corpo', 'Uma rotina sem pausa de metas, estímulos, informações e possibilidades', 'Um muro que separa dois países'],
    gabarito: 'C',
    comentarios: [
      'A proibição é negatividade: diz "não".',
      'O vírus é o modelo imunológico: o outro que ataca, a negatividade.',
      'É o "sim" sem limite: mais metas, mais conteúdo, mais opções. Não há inimigo, e mesmo assim esgota.',
      'O muro é barreira, negatividade.',
    ],
    pista: 'Procurem a alternativa em que ninguém diz "não".',
    missao: 'Listem coisas "positivas" (metas, vídeos, opções) que em excesso fazem mal e proponham um limite para uma delas.',
  },
  {
    trilha: 'Byung-Chul Han', conceito: 'Sociedade da transparência', nivel: 2,
    enunciado: 'Nas redes sociais, muitas pessoas expõem tudo: onde estão, o que comem, o que sentem. Para Han, essa exigência de transparência total',
    alternativas: ['Aumenta a confiança e aproxima as pessoas de verdade', 'Elimina a distância, o mistério e o espaço do outro, e transforma tudo em exposição e controle', 'É uma forma de esclarecimento, como em Kant', 'Não tem relação com o poder'],
    gabarito: 'B',
    comentarios: [
      'Han diz que, onde tudo é transparente, a confiança se torna desnecessária: tudo é controlado.',
      'Em "Sociedade da transparência", Han mostra que expor tudo apaga o mistério e a privacidade e serve ao controle.',
      'O esclarecimento kantiano é usar o próprio entendimento, não se expor.',
      'Para Han, a exposição voluntária é uma forma de controle mais eficiente que a vigilância imposta.',
    ],
    pista: 'Mostrar tudo deixa espaço para o mistério e para a confiança?',
    missao: 'Discutam o que vocês preferem não mostrar nas redes e por que isso também é liberdade.',
  },
  {
    trilha: 'Byung-Chul Han', conceito: 'Sociedade do cansaço', nivel: 2,
    enunciado: 'Contra o cansaço da sociedade do desempenho, Han valoriza',
    alternativas: ['Trabalhar mais horas para terminar logo as tarefas', 'A vida contemplativa: saber parar, demorar-se e dar atenção profunda às coisas', 'Fazer várias tarefas ao mesmo tempo (multitarefa)', 'Ficar mais tempo nas redes para relaxar'],
    gabarito: 'B',
    comentarios: [
      'É mais desempenho, o que alimenta o cansaço.',
      'Han defende a atenção profunda e a contemplação: o tédio que cria, o tempo demorado, o cuidado com um jardim (tema do seu livro "Louvor à Terra").',
      'Para Han, a multitarefa é sinal de regressão da atenção, e não de progresso.',
      'Rolar a tela é mais estímulo, e não descanso.',
    ],
    pista: 'O remédio para o excesso é mais atividade ou outra relação com o tempo?',
    missao: 'Façam 10 minutos de atenção profunda numa coisa só (uma música, uma paisagem, um texto) e contem como foi.',
  },
];

/**
 * Envia as questões de exemplo pelo formulário (turma da 1ª linha, dupla 1) e já as valida. Só das
 * trilhas ativas, e só as que ainda não estão na aba Questões: pode rodar de novo sem repetir.
 */
function adicionarQuestoesDeTeste() {
  const p = PropertiesService.getScriptProperties().getProperties();
  if (!p.GESTAO_ID) throw new Error('Ainda não instalado: execute "instalar".');
  const jogo = trilhasDoJogo(p);
  const sh = abaPorId(SpreadsheetApp.openById(p.GESTAO_ID), p.ABA_QUESTOES);
  const cab0 = sh.getDataRange().getValues()[0].map(String);
  const jaTem = {};
  sh.getDataRange().getValues().slice(1).forEach(l => { jaTem[String(l[cab0.indexOf(T.enunciado)]).trim()] = true; });
  const fora = [];
  const enviar = QUESTOES_TESTE.filter(q => {
    const trilha = q.trilha || 'Kant';
    const t = jogo.filter(x => x.nome === trilha)[0];
    if (!t) { if (fora.indexOf(trilha) < 0) fora.push(trilha); return false; }
    if (t.conceitos.every(c => c[0] !== q.conceito)) { Logger.log('Conceito fora da aba Trilhas, pulei: ' + trilha + ' · ' + q.conceito); return false; }
    return !jaTem[q.enunciado];
  });

  const fq = FormApp.openById(p.FORM_Q_ID);
  const itens = fq.getItems();
  const item = t => {
    const i = itens.filter(x => x.getTitle() === t)[0];
    if (!i) throw new Error('O formulário não tem o campo "' + t + '".');
    return i;
  };
  const turma = turmasAtuais(p).turmas[0];
  enviar.forEach(q => {
    const trilha = q.trilha || 'Kant';
    const r = fq.createResponse();
    const pôr = (titulo, valor) => r.withItemResponse(resposta(item(titulo), valor));
    pôr(T.turma, turma);
    pôr(T.dupla, '1');
    pôr(T.trilha, trilha);
    pôr(T.conceito(trilha), q.conceito);
    pôr(T.nivel, NIVEIS[q.nivel - 1]);
    pôr(T.enunciado, q.enunciado);
    LETRAS.forEach((l, i) => pôr(T.alternativa(l), q.alternativas[i]));
    pôr(T.gabarito, q.gabarito);
    LETRAS.forEach((l, i) => pôr(T.comentario(l), q.comentarios[i]));
    pôr(T.pista, q.pista);
    pôr(T.missao, q.missao);
    pôr(T.ia, 'Não');
    r.submit();
  });

  const marcadas = validarExemplos(sh, T.enunciado, enviar.map(q => q.enunciado), MARCA_TESTE);
  Logger.log(marcadas + ' questões de exemplo novas validadas (' + (QUESTOES_TESTE.length - enviar.length)
    + ' já estavam na planilha ou ficaram de fora)'
    + (fora.length ? '. Trilhas inativas, sem questões: ' + fora.join(', ') : '') + '. No app: ⋮ › Atualizar agora.');
}

/** Tira do jogo as questões de teste (Status "Rejeitada"); as linhas continuam na aba Questões. */
function removerQuestoesDeTeste() {
  const p = PropertiesService.getScriptProperties().getProperties();
  const sh = abaPorId(SpreadsheetApp.openById(p.GESTAO_ID), p.ABA_QUESTOES);
  const v = sh.getDataRange().getValues();
  const cab = v[0].map(String);
  const cStatus = cab.indexOf('Status'), cObs = cab.indexOf('Observação do professor');
  let n = 0;
  for (let r = 1; r < v.length; r++) {
    if (String(v[r][cObs]) === MARCA_TESTE) {
      sh.getRange(r + 1, cStatus + 1).setValue('Rejeitada');
      n++;
    }
  }
  atualizar();
  Logger.log(n + ' questões de teste rejeitadas (fora do jogo).');
}

// ------------------------------------------------------------------ Ágora (nível 2)
//
// O mesmo caminho das questões: os alunos escrevem CONFRONTOS no formulário "Ágora: criar confronto",
// o professor valida na aba "Confrontos" da Gestão (Rascunho › Em revisão › Validada), e o app baixa
// as abas públicas Cartas, Confrontos e Sínteses. As CARTAS (filósofo e tese) e as SÍNTESES do empate
// são do professor: abas "Cartas" e "Sínteses" da Gestão.

const TC = {
  turma: 'Turma',
  dupla: 'Número da dupla',
  de: 'Filósofo que faz a objeção',
  para: 'Filósofo que recebe a objeção',
  pergunta: 'A pergunta do duelo',
  certa: 'Alternativa certa (a objeção que o filósofo faria)',
  errada: n => 'Alternativa errada ' + n,
  explicacao: 'Explicação (aparece depois da resposta)',
  sintese: 'Síntese (opcional): o que dizer se as duas duplas empatarem',
  ia: 'Usaram IA para rascunhar o confronto?',
  iaErro: 'Se usaram IA: qual erro encontraram e corrigiram?',
};
const CAB_CARTAS_GESTAO = ['Filósofo', 'Tese', 'Corrente', 'Resumo', 'Afirmação típica 1', 'Afirmação típica 2',
  'Tem vantagem contra (filósofos, separados por vírgula)', 'Ativa', 'Cor (opcional)'];
const CAB_PUB_CARTAS = ['id', 'filosofo', 'tese', 'corrente', 'cor', 'resumo', 'afirmacao1', 'afirmacao2', 'forte_contra'];
const CAB_PUB_CONFRONTOS = ['de', 'para', 'pergunta', 'a', 'b', 'c', 'd', 'explicacao', 'id', 'autor'];
const CAB_PUB_SINTESES = ['carta1', 'carta2', 'texto'];
const CORES_CARTAS = ['#E9C46A', '#F4A261', '#4FC3F7', '#7BC67E', '#2A9D8F', '#B39DDB', '#F28482', '#90BE6D'];
const MARCA_EXEMPLO_AGORA = 'Confronto de exemplo (pode rejeitar)';

// BARALHO_EXEMPLO: gerado por ferramentas/agora/baralho.py (não edite à mão)
const BARALHO_EXEMPLO = {
  "cartas": [
    {
      "filosofo": "Platão",
      "tese": "O verdadeiro conhecimento é das Ideias",
      "corrente": "Idealismo platônico",
      "cor": "#E9C46A",
      "resumo": "Os sentidos mostram só sombras que mudam. Conhecer é alcançar, pela razão, as Ideias eternas: o Belo, o Justo, o Triângulo perfeito. Aprender é recordar (reminiscência).",
      "afirmacao1": "Aprender é recordar o que a alma já contemplou.",
      "afirmacao2": "As coisas que vemos são cópias imperfeitas de modelos eternos.",
      "forteContra": [
        "John Locke",
        "Immanuel Kant"
      ]
    },
    {
      "filosofo": "Aristóteles",
      "tese": "A forma está nas coisas, e o conhecimento começa pelos sentidos",
      "corrente": "Realismo aristotélico",
      "cor": "#F4A261",
      "resumo": "Não há um mundo separado das Ideias: a forma está em cada coisa. O conhecimento começa pela percepção, passa pela memória e pela experiência e chega às causas e aos princípios.",
      "afirmacao1": "A forma está na própria coisa, não num mundo à parte.",
      "afirmacao2": "Conhecer de verdade é conhecer as causas.",
      "forteContra": [
        "Platão",
        "René Descartes"
      ]
    },
    {
      "filosofo": "René Descartes",
      "tese": "Penso, logo existo: a razão é a base do conhecimento",
      "corrente": "Racionalismo",
      "cor": "#4FC3F7",
      "resumo": "Os sentidos às vezes enganam, e posso estar sonhando. Duvidando de tudo, encontro uma certeza: penso, logo existo. Ideias claras e distintas, como as da matemática, são inatas.",
      "afirmacao1": "Posso duvidar de tudo, menos de que estou pensando.",
      "afirmacao2": "Ideias claras e distintas, como as da matemática, são inatas.",
      "forteContra": [
        "John Locke",
        "David Hume"
      ]
    },
    {
      "filosofo": "John Locke",
      "tese": "A mente nasce como uma folha em branco",
      "corrente": "Empirismo",
      "cor": "#7BC67E",
      "resumo": "Não há ideias inatas: a mente é uma tábula rasa. Todas as ideias vêm da experiência, pela sensação (o mundo de fora) e pela reflexão (as operações da própria mente).",
      "afirmacao1": "A mente nasce como uma folha em branco.",
      "afirmacao2": "As ideias vêm da sensação e da reflexão.",
      "forteContra": [
        "René Descartes",
        "Platão"
      ]
    },
    {
      "filosofo": "David Hume",
      "tese": "Todo conhecimento vem da experiência",
      "corrente": "Empirismo cético",
      "cor": "#2A9D8F",
      "resumo": "Todas as ideias são cópias de impressões. Não percebemos a conexão necessária entre causa e efeito, só que um fato costuma vir depois do outro: a causalidade é hábito.",
      "afirmacao1": "Toda ideia é cópia de uma impressão dos sentidos.",
      "afirmacao2": "Esperamos que o sol nasça amanhã por hábito, não por prova.",
      "forteContra": [
        "René Descartes",
        "Aristóteles"
      ]
    },
    {
      "filosofo": "Immanuel Kant",
      "tese": "Pensamentos sem conteúdo são vazios; intuições sem conceitos são cegas",
      "corrente": "Criticismo",
      "cor": "#B39DDB",
      "resumo": "Todo conhecimento começa com a experiência, mas nem todo deriva dela. A mente traz formas (espaço e tempo) e categorias (como a de causa) que organizam o que os sentidos dão. Conhecemos os fenômenos, não as coisas em si.",
      "afirmacao1": "Espaço e tempo são formas da nossa sensibilidade.",
      "afirmacao2": "Conhecemos os fenômenos, não as coisas em si.",
      "forteContra": [
        "David Hume",
        "Platão"
      ]
    }
  ],
  "confrontos": [
    {
      "de": "Platão",
      "para": "John Locke",
      "pergunta": "Platão enfrenta Locke (\"a mente nasce como uma folha em branco\"). Qual objeção Platão faria?",
      "certa": "Os sentidos só mostram coisas particulares e que mudam; nunca vimos um triângulo perfeito e, mesmo assim, sabemos o que ele é.",
      "erradas": [
        "Se a mente nascesse em branco, ninguém conseguiria aprender a falar.",
        "A causalidade é só um hábito, então a experiência não prova nada.",
        "A mente traz formas, como espaço e tempo, que organizam a experiência."
      ],
      "explicacao": "Para Platão, o conhecimento verdadeiro é universal e imutável, e a experiência só oferece cópias imperfeitas: a ideia de perfeição não pode vir dela. Locke responderia que formamos ideias gerais abstraindo o que há de comum em muitas experiências."
    },
    {
      "de": "Platão",
      "para": "Immanuel Kant",
      "pergunta": "Platão enfrenta Kant (\"conhecemos os fenômenos, não as coisas em si\"). Qual objeção Platão faria?",
      "certa": "Conhecer só o que aparece não é conhecer de verdade: a ciência é do que é, não do que aparece.",
      "erradas": [
        "Tudo o que sabemos vem de impressões dos sentidos.",
        "A mente nasce como uma folha em branco.",
        "Penso, logo existo."
      ],
      "explicacao": "Platão separa a opinião, sobre o que aparece, da ciência, sobre o que é. Se só alcançamos fenômenos, para ele ficaríamos na opinião. Kant responderia que há conhecimento necessário dos fenômenos, como na matemática e na física."
    },
    {
      "de": "Aristóteles",
      "para": "Platão",
      "pergunta": "Aristóteles enfrenta Platão (\"o verdadeiro conhecimento é das Ideias\"). Qual objeção Aristóteles faria?",
      "certa": "Ideias separadas das coisas não explicam as coisas: a forma do cavalo está nos cavalos, não em outro mundo.",
      "erradas": [
        "As Ideias são inatas e basta recordá-las.",
        "A causalidade é só um hábito da mente.",
        "Duvidando de tudo, chego a uma certeza."
      ],
      "explicacao": "Aristóteles, que foi aluno de Platão, critica a separação entre o mundo sensível e o das Ideias: duplicar o mundo não explica nada. Para ele, a forma está na matéria, e chegamos a ela partindo da percepção."
    },
    {
      "de": "Aristóteles",
      "para": "René Descartes",
      "pergunta": "Um aristotélico enfrenta Descartes (\"há ideias inatas; a razão é a base\"). Qual objeção ele faria?",
      "certa": "O conhecimento começa pela percepção: da memória de muitas percepções nasce a experiência, e dela chegamos aos princípios.",
      "erradas": [
        "O mundo verdadeiro é o das Ideias, além dos sentidos.",
        "A mente traz categorias que valem antes de qualquer experiência.",
        "Penso, logo existo."
      ],
      "explicacao": "Aristóteles descreve o caminho percepção → memória → experiência → ciência. Para ele, um princípio que não passou por esse caminho não seria conhecimento. Descartes responderia que os sentidos não dão certeza nenhuma."
    },
    {
      "de": "René Descartes",
      "para": "John Locke",
      "pergunta": "Descartes enfrenta Locke (\"todas as ideias vêm da experiência\"). Qual objeção Descartes faria?",
      "certa": "Os sentidos às vezes enganam, e nos sonhos tudo parece real: o que vem só da experiência não é certo.",
      "erradas": [
        "A forma está na própria coisa.",
        "As ideias são cópias de impressões.",
        "Conhecemos só fenômenos, não coisas em si."
      ],
      "explicacao": "Descartes usa a dúvida (os sentidos enganam; posso estar sonhando) para mostrar que a experiência não dá certeza. A certeza vem da razão: penso, logo existo."
    },
    {
      "de": "René Descartes",
      "para": "David Hume",
      "pergunta": "Descartes enfrenta Hume (\"todo conhecimento vem da experiência\"). Qual objeção Descartes faria?",
      "certa": "Há verdades certas que não dependem da experiência, como \"penso, logo existo\" e as da matemática.",
      "erradas": [
        "A mente nasce como uma folha em branco.",
        "A causalidade é só um hábito.",
        "A forma está nas coisas."
      ],
      "explicacao": "Para Descartes, a razão chega a certezas sem os sentidos. Hume aceita que a matemática não depende da experiência (são \"relações de ideias\"), mas diz que ela nada afirma sobre os fatos do mundo."
    },
    {
      "de": "John Locke",
      "para": "René Descartes",
      "pergunta": "Locke enfrenta Descartes (\"há ideias inatas\"). Qual objeção Locke faria?",
      "certa": "Se houvesse ideias inatas, todos as teriam desde o nascimento, mas as crianças e muitos adultos não conhecem esses princípios.",
      "erradas": [
        "Duvidando de tudo, chego a uma certeza.",
        "Só conhecemos fenômenos, não as coisas em si.",
        "Conhecer é recordar o que a alma já viu."
      ],
      "explicacao": "No Ensaio sobre o entendimento humano, Locke argumenta que não há acordo universal sobre as supostas ideias inatas: crianças não as conhecem. Logo, as ideias vêm da experiência."
    },
    {
      "de": "John Locke",
      "para": "Platão",
      "pergunta": "Locke enfrenta Platão (\"aprender é recordar as Ideias\"). Qual objeção Locke faria?",
      "certa": "Não há ideias anteriores à experiência: a mente nasce em branco, e tudo o que ela contém veio da sensação e da reflexão.",
      "erradas": [
        "A razão chega a certezas sem precisar dos sentidos.",
        "Pensamentos sem conteúdo são vazios.",
        "A causalidade é só um hábito."
      ],
      "explicacao": "A reminiscência supõe que a alma já tinha as Ideias antes de nascer. Para Locke não há nada escrito na mente antes da experiência: é uma tábula rasa."
    },
    {
      "de": "David Hume",
      "para": "René Descartes",
      "pergunta": "Hume enfrenta Descartes (\"há ideias inatas\"). Qual objeção Hume faria?",
      "certa": "De que impressão vem essa ideia? Toda ideia é cópia de uma impressão; se não há impressão, a ideia não tem sentido.",
      "erradas": [
        "Penso, logo existo.",
        "A mente traz espaço e tempo como formas.",
        "A forma está na própria coisa."
      ],
      "explicacao": "Hume propõe um teste: para saber se uma ideia tem sentido, procure a impressão de onde ela veio. Ideias que não passam no teste, como as supostas ideias inatas, são palavras vazias."
    },
    {
      "de": "David Hume",
      "para": "Aristóteles",
      "pergunta": "Hume enfrenta Aristóteles (\"conhecer de verdade é conhecer as causas\"). Qual objeção Hume faria?",
      "certa": "Nunca percebemos a conexão necessária entre causa e efeito, só que um fato costuma vir depois do outro: a ideia de causa vem do hábito.",
      "erradas": [
        "As Ideias são eternas e imutáveis.",
        "Ideias claras e distintas são inatas.",
        "Pensamentos sem conteúdo são vazios."
      ],
      "explicacao": "Para Aristóteles, a ciência é conhecimento pelas causas. Hume mostra que da experiência só tiramos a sucessão constante (bola bate, outra bola anda), não a necessidade: esperar o efeito é costume."
    },
    {
      "de": "Immanuel Kant",
      "para": "David Hume",
      "pergunta": "Kant enfrenta Hume (\"a causalidade é só hábito\"). Qual objeção Kant faria?",
      "certa": "A causalidade não vem do hábito: é uma categoria que a mente usa para organizar a experiência, e por isso vale de modo necessário.",
      "erradas": [
        "Os sentidos enganam; só a razão dá certeza.",
        "A forma está na própria coisa.",
        "Aprender é recordar."
      ],
      "explicacao": "Kant disse que Hume o despertou do \"sono dogmático\". Sua resposta: há juízos sintéticos a priori; a causa não é tirada da experiência, é condição para que haja experiência organizada."
    },
    {
      "de": "Immanuel Kant",
      "para": "Platão",
      "pergunta": "Kant enfrenta Platão (\"o verdadeiro conhecimento é das Ideias\"). Qual objeção Kant faria?",
      "certa": "Sem intuições sensíveis os conceitos são vazios: a razão sozinha não conhece o que está além de toda experiência possível.",
      "erradas": [
        "A mente nasce como uma folha em branco.",
        "A causalidade é só um hábito.",
        "Duvidando de tudo, chego a uma certeza."
      ],
      "explicacao": "Para Kant, a razão que tenta conhecer o que está além da experiência (Deus, a alma, o mundo como um todo) cai em contradições. O conhecimento fica nos limites dos fenômenos."
    }
  ],
  "sinteses": [
    {
      "filosofo1": "René Descartes",
      "filosofo2": "David Hume",
      "texto": "Racionalismo e empirismo empataram. Foi o que Kant percebeu: todo conhecimento começa com a experiência, mas nem todo deriva dela. A razão organiza o que os sentidos dão."
    },
    {
      "filosofo1": "René Descartes",
      "filosofo2": "John Locke",
      "texto": "Racionalismo e empirismo empataram. Kant tentaria juntar os dois: os sentidos dão o conteúdo, a razão dá a forma."
    },
    {
      "filosofo1": "Platão",
      "filosofo2": "John Locke",
      "texto": "A razão e a experiência empataram. Talvez as duas sejam necessárias: Kant diria que pensamentos sem conteúdo são vazios e intuições sem conceitos são cegas."
    },
    {
      "filosofo1": "Platão",
      "filosofo2": "David Hume",
      "texto": "A razão e a experiência empataram. Kant diria que pensamentos sem conteúdo são vazios e intuições sem conceitos são cegas."
    },
    {
      "filosofo1": "Platão",
      "filosofo2": "Aristóteles",
      "texto": "Na \"Escola de Atenas\", Rafael pintou os dois lado a lado: Platão aponta para o alto, as Ideias; Aristóteles, para a terra, as coisas. A filosofia continua essa conversa."
    },
    {
      "filosofo1": "David Hume",
      "filosofo2": "Immanuel Kant",
      "texto": "Kant disse que Hume o despertou do \"sono dogmático\". Sem a dúvida de Hume, não haveria a Crítica da razão pura: o empate é o próprio diálogo entre os dois."
    },
    {
      "filosofo1": "Aristóteles",
      "filosofo2": "John Locke",
      "texto": "Os dois partem da experiência: \"nada está no intelecto sem antes ter estado nos sentidos\", diziam os aristotélicos medievais. Empate de aliados."
    },
    {
      "filosofo1": "René Descartes",
      "filosofo2": "Platão",
      "texto": "Os dois confiam na razão mais que nos sentidos. Empate de aliados: falta alguém da experiência para desafiá-los."
    },
    {
      "filosofo1": "David Hume",
      "filosofo2": "John Locke",
      "texto": "Os dois são empiristas: Hume leva a ideia de Locke até o fim e chega à dúvida sobre a causalidade. Empate de aliados."
    }
  ]
};
// FIM BARALHO_EXEMPLO

/** "René Descartes" → "rene-descartes": o id da carta no app. */
function idCarta(nome) {
  return String(nome).normalize('NFD').replace(/[̀-ͯ]/g, '').toLowerCase()
    .replace(/[^a-z0-9]+/g, '-').replace(/^-|-$/g, '');
}

function criarFormularioConfrontos(cartas, turmas, duplas) {
  const f = FormApp.create('Filósofos em Jogo — Ágora: criar confronto');
  f.setDescription('Confronto original da dupla para a Ágora, o nível 2 do jogo: a objeção que um filósofo '
    + 'faria à tese de outro.\nCaminho: Rascunho › Revisão por pares › Validado pelo professor.\n\n'
    + 'ANTES DE ENVIAR: confiram a objeção nos textos. Se usaram IA para rascunhar, anotem no fim o erro '
    + 'que encontraram e corrigiram.');
  configurarFormulario(f);
  f.setShowLinkToRespondAgain(true);
  f.setConfirmationMessage('Confronto enviado para revisão! Ele entra na Ágora depois de validado pelo professor.');
  const nomes = cartas.map(c => c.filosofo);
  f.addListItem().setTitle(TC.turma).setChoiceValues(turmas).setRequired(true);
  f.addListItem().setTitle(TC.dupla).setChoiceValues(numeros(duplas)).setRequired(true);
  f.addListItem().setTitle(TC.de).setChoiceValues(nomes).setRequired(true)
    .setHelpText('A carta da dupla que vai argumentar.');
  f.addListItem().setTitle(TC.para).setChoiceValues(nomes).setRequired(true)
    .setHelpText('A carta da outra dupla: a tese que recebe a objeção.');
  f.addParagraphTextItem().setTitle(TC.pergunta).setRequired(true)
    .setHelpText('Ex.: Hume enfrenta Descartes ("há ideias inatas"). Qual objeção Hume faria?');
  f.addParagraphTextItem().setTitle(TC.certa).setRequired(true);
  [1, 2, 3].forEach(n => f.addParagraphTextItem().setTitle(TC.errada(n)).setRequired(true)
    .setHelpText(n === 1 ? 'Boas alternativas erradas costumam ser teses de outros filósofos.' : ''));
  f.addParagraphTextItem().setTitle(TC.explicacao).setRequired(true)
    .setHelpText('Por que a objeção funciona, e como o outro filósofo poderia responder.');
  f.addParagraphTextItem().setTitle(TC.sintese);
  f.addMultipleChoiceItem().setTitle(TC.ia).setChoiceValues(['Não', 'Sim']).setRequired(true);
  f.addParagraphTextItem().setTitle(TC.iaErro);
  return f;
}

/** Aba "Cartas" da Gestão: uma carta por linha; Ativa = Sim põe a carta na Ágora e no formulário. */
function criarAbaCartas(ss, cartas) {
  const sh = ss.insertSheet('Cartas');
  const linhas = [CAB_CARTAS_GESTAO.concat(['', 'Como usar'])];
  cartas.forEach(c => linhas.push([c.filosofo, c.tese, c.corrente, c.resumo, c.afirmacao1, c.afirmacao2,
    c.forteContra.join(', '), 'Sim', c.cor]));
  const ajuda = [
    'Uma carta por linha: o filósofo e a tese que ele defende na Ágora.',
    'As duas afirmações típicas aparecem quando não há confronto escrito',
    '(a dupla precisa reconhecer a tese do próprio filósofo).',
    '"Tem vantagem contra": nomes de outras cartas; quem tem vantagem',
    'ganha +1 ponto se acertar a objeção.',
    'Ativa = Sim: a carta entra na Ágora e nas listas do formulário',
    'de confrontos (em até 1 minuto). Para tirar, Não; não apague.',
    'Não troque o nome de um filósofo que já tem confrontos.',
  ];
  ajuda.forEach((a, i) => {
    while (linhas.length < i + 2) linhas.push(CAB_CARTAS_GESTAO.map(() => ''));
    linhas[i + 1][10] = a;
  });
  escreverTabela(sh, linhas);
  sh.getRange(2, 8, sh.getMaxRows() - 1, 1)
    .setDataValidation(SpreadsheetApp.newDataValidation().requireValueInList(['Sim', 'Não'], true).build());
  sh.setFrozenRows(1);
  [130, 260, 150, 360, 240, 240, 220, 60, 90, 30, 420].forEach((w, i) => sh.setColumnWidth(i + 1, w));
  return sh;
}

/** Aba "Sínteses" da Gestão: o texto do empate entre duas cartas (os nomes dos filósofos). */
function criarAbaSinteses(ss, sinteses) {
  const sh = ss.insertSheet('Sínteses');
  const linhas = [['Filósofo 1', 'Filósofo 2', 'Síntese (aparece quando as duas duplas empatam)']];
  sinteses.forEach(s => linhas.push([s.filosofo1, s.filosofo2, s.texto]));
  escreverTabela(sh, linhas);
  sh.setFrozenRows(1);
  [160, 160, 700].forEach((w, i) => sh.setColumnWidth(i + 1, w));
  return sh;
}

/** As cartas da aba Cartas: {id, filosofo, tese, corrente, cor, resumo, afirmacao1, afirmacao2, forteContra, ativa}. */
function cartasAtuais(p) {
  if (!p.ABA_CARTAS) return [];
  const v = abaPorId(SpreadsheetApp.openById(p.GESTAO_ID), p.ABA_CARTAS).getDataRange().getValues();
  const t = x => String(x === null || x === undefined ? '' : x).trim();
  const lista = [];
  for (let r = 1; r < v.length; r++) {
    const nome = t(v[r][0]);
    if (!nome || lista.some(c => c.id === idCarta(nome))) continue;
    lista.push({
      id: idCarta(nome), filosofo: nome, tese: t(v[r][1]), corrente: t(v[r][2]), resumo: t(v[r][3]),
      afirmacao1: t(v[r][4]), afirmacao2: t(v[r][5]),
      forteContra: t(v[r][6]).split(/[,;]/).map(x => x.trim()).filter(String),
      ativa: !/^n/i.test(t(v[r][7])), cor: t(v[r][8]) || CORES_CARTAS[lista.length % CORES_CARTAS.length],
    });
  }
  return lista;
}

/** Leva a aba Cartas para as listas do formulário de confrontos e para a planilha pública. */
function aplicarCartas() {
  const p = PropertiesService.getScriptProperties().getProperties();
  if (!p.FORM_C_ID) return;
  const nomes = cartasAtuais(p).filter(c => c.ativa).map(c => c.filosofo);
  if (nomes.length < 2) throw new Error('A Ágora precisa de pelo menos 2 cartas ativas na aba Cartas.');
  const fc = FormApp.openById(p.FORM_C_ID);
  [TC.de, TC.para].forEach(t => fc.getItems().filter(i => i.getTitle() === t)[0].asListItem().setChoiceValues(nomes));
  atualizar();
}

/** Copia cartas ativas, confrontos validados e sínteses para a planilha pública (o app baixa daí). */
function atualizarAgoraPublica(p, gestao, publica) {
  if (!p.ABA_CONFRONTOS) return;
  const cartas = cartasAtuais(p).filter(c => c.ativa);
  const porNome = {};
  cartas.forEach(c => { porNome[c.filosofo.toLowerCase()] = c; porNome[c.id] = c; });
  const carta = nome => porNome[String(nome).trim().toLowerCase()] || porNome[idCarta(nome)];

  escreverTabela(abaPorId(publica, p.ABA_PUB_CARTAS), [CAB_PUB_CARTAS].concat(cartas.map(c => [c.id, c.filosofo, c.tese,
    c.corrente, c.cor, c.resumo, c.afirmacao1, c.afirmacao2,
    c.forteContra.map(carta).filter(Boolean).map(o => o.id).join(' ')])));

  const sh = abaPorId(gestao, p.ABA_CONFRONTOS);
  const dados = sh.getDataRange().getValues();
  const cab = dados[0].map(String);
  const col = nome => cab.indexOf(nome);
  const cId = col('ID'), cStatus = col('Status');
  if (cId < 0 || cStatus < 0) throw new Error('A aba Confrontos perdeu as colunas ID/Status.');
  numerarRespostas(sh, dados, cId, cStatus, 'C');
  const v = (l, t) => { const i = col(t); return i < 0 ? '' : String(l[i]).trim(); };
  const confrontos = [], sinteses = [];
  for (let r = 1; r < dados.length; r++) {
    const l = dados[r];
    if (l[0] === '' || l[0] === null || String(l[cStatus]).trim() !== 'Validada') continue;
    const de = carta(v(l, TC.de)), para = carta(v(l, TC.para));
    if (!de || !para || de === para || !v(l, TC.pergunta) || !v(l, TC.certa)) continue;
    confrontos.push([de.id, para.id, v(l, TC.pergunta), v(l, TC.certa), v(l, TC.errada(1)), v(l, TC.errada(2)),
      v(l, TC.errada(3)), v(l, TC.explicacao), String(l[cId]), 'Dupla ' + v(l, TC.dupla) + (v(l, TC.turma) ? ' · ' + v(l, TC.turma) : '')]);
    if (v(l, TC.sintese)) sinteses.push([de.id, para.id, v(l, TC.sintese)]);
  }
  escreverTabela(abaPorId(publica, p.ABA_PUB_CONFRONTOS), [CAB_PUB_CONFRONTOS].concat(confrontos));

  if (p.ABA_SINTESES) {
    const vs = abaPorId(gestao, p.ABA_SINTESES).getDataRange().getValues();
    for (let r = 1; r < vs.length; r++) {
      const a = carta(vs[r][0]), b = carta(vs[r][1]), texto = String(vs[r][2]).trim();
      if (a && b && texto) sinteses.unshift([a.id, b.id, texto]);   // as do professor vêm primeiro
    }
  }
  escreverTabela(abaPorId(publica, p.ABA_PUB_SINTESES), [CAB_PUB_SINTESES].concat(sinteses));
}

/**
 * Monta a Ágora: formulário de confrontos ligado à Gestão, abas Cartas, Confrontos e Sínteses na
 * Gestão e Cartas, Confrontos e Sínteses na pública. Devolve as propriedades a guardar.
 */
function montarAgora(gestaoId, publicaId, pasta, turmas, duplas) {
  const cartas = BARALHO_EXEMPLO.cartas;
  const fc = criarFormularioConfrontos(cartas, turmas, duplas);
  const abaConfrontos = ligar(fc, gestaoId, 'Confrontos');
  prepararAbaQuestoes(abaConfrontos);
  const g = SpreadsheetApp.openById(gestaoId);
  const abaCartas = criarAbaCartas(g, cartas);
  const abaSinteses = criarAbaSinteses(g, BARALHO_EXEMPLO.sinteses);
  const pub = SpreadsheetApp.openById(publicaId);
  const pc = pub.insertSheet('Cartas'), pf = pub.insertSheet('Confrontos'), ps = pub.insertSheet('Sínteses');
  [pc, pf, ps].forEach(s => s.setFrozenRows(1));
  DriveApp.getFileById(fc.getId()).moveTo(pasta);
  const itens = fc.getItems();
  const porTitulo = t => itens.filter(i => i.getTitle() === t)[0];
  return {
    FORM_C_ID: fc.getId(),
    ABA_CONFRONTOS: String(abaConfrontos.getSheetId()),
    ABA_CARTAS: String(abaCartas.getSheetId()),
    ABA_SINTESES: String(abaSinteses.getSheetId()),
    ABA_PUB_CARTAS: String(pc.getSheetId()),
    ABA_PUB_CONFRONTOS: String(pf.getSheetId()),
    ABA_PUB_SINTESES: String(ps.getSheetId()),
    CAMPOS_C: JSON.stringify({
      turma: entrada(fc, porTitulo(TC.turma), turmas[0]),
      dupla: entrada(fc, porTitulo(TC.dupla), '1'),
      de: entrada(fc, porTitulo(TC.de), cartas[0].filosofo),
      para: entrada(fc, porTitulo(TC.para), cartas[0].filosofo),
    }),
  };
}

/** Para quem instalou antes da Ágora pela planilha: cria formulário e abas e envia os confrontos de exemplo. */
function adicionarAgora() {
  const props = PropertiesService.getScriptProperties();
  const p = props.getProperties();
  if (!p.GESTAO_ID) throw new Error('Ainda não instalado: execute "instalar".');
  if (p.FORM_C_ID) {
    Logger.log('A Ágora já está na planilha. Para (re)enviar os exemplos: adicionarConfrontosDeExemplo.');
    return;
  }
  const tt = turmasAtuais(p);
  const pasta = DriveApp.getFileById(p.GESTAO_ID).getParents().next();
  props.setProperties(montarAgora(p.GESTAO_ID, p.PUBLICA_ID, pasta, tt.turmas, tt.duplas));
  const leia = SpreadsheetApp.openById(p.GESTAO_ID).getSheets().filter(s => s.getName() === 'Leia-me')[0];
  if (leia) escreverLeiaMe(leia);
  escreverConfig();
  adicionarConfrontosDeExemplo();
  Logger.log('Ágora pronta. Formulário dos alunos: ' + links().formConfrontos);
}

/** Envia os confrontos de exemplo pelo formulário e já os valida (não repete os que já estão lá). */
function adicionarConfrontosDeExemplo() {
  const p = PropertiesService.getScriptProperties().getProperties();
  if (!p.FORM_C_ID) throw new Error('A Ágora ainda não está na planilha: execute "adicionarAgora".');
  const sh = abaPorId(SpreadsheetApp.openById(p.GESTAO_ID), p.ABA_CONFRONTOS);
  const cab0 = sh.getDataRange().getValues()[0].map(String);
  const jaTem = {};
  sh.getDataRange().getValues().slice(1).forEach(l => { jaTem[String(l[cab0.indexOf(TC.pergunta)]).trim()] = true; });
  const ativas = cartasAtuais(p).filter(c => c.ativa).map(c => c.filosofo);
  const enviar = BARALHO_EXEMPLO.confrontos.filter(c => !jaTem[c.pergunta] && ativas.indexOf(c.de) >= 0
    && ativas.indexOf(c.para) >= 0);
  const fc = FormApp.openById(p.FORM_C_ID);
  const itens = fc.getItems();
  const item = t => itens.filter(x => x.getTitle() === t)[0];
  const turma = turmasAtuais(p).turmas[0];
  enviar.forEach(c => {
    const r = fc.createResponse();
    const pôr = (titulo, valor) => { if (valor) r.withItemResponse(resposta(item(titulo), valor)); };
    pôr(TC.turma, turma);
    pôr(TC.dupla, '1');
    pôr(TC.de, c.de);
    pôr(TC.para, c.para);
    pôr(TC.pergunta, c.pergunta);
    pôr(TC.certa, c.certa);
    c.erradas.forEach((e, i) => pôr(TC.errada(i + 1), e));
    pôr(TC.explicacao, c.explicacao);
    pôr(TC.ia, 'Não');
    r.submit();
  });
  const n = validarExemplos(sh, TC.pergunta, enviar.map(c => c.pergunta), MARCA_EXEMPLO_AGORA);
  Logger.log(n + ' confrontos de exemplo validados (' + (BARALHO_EXEMPLO.confrontos.length - enviar.length)
    + ' já estavam na planilha ou têm carta inativa). No app: ⋮ › Atualizar agora.');
}

// ------------------------------------------------------------------ Labirinto dos Sofistas (nível 3)
//
// Como a Ágora: os alunos escrevem ARGUMENTOS FALACIOSOS no formulário "Labirinto: criar argumento",
// o professor valida na aba "Argumentos" da Gestão, e o app baixa as abas públicas Falácias e
// Argumentos. As FALÁCIAS (nome, definição, categoria) são do professor: aba "Falácias" da Gestão.

const TL = {
  turma: 'Turma',
  dupla: 'Número da dupla',
  falacia: 'Falácia que o argumento comete',
  argumento: 'O argumento (a fala de quem usa o truque)',
  explicacao: 'Por que é essa falácia (aparece depois da resposta)',
  ia: 'Usaram IA para rascunhar o argumento?',
  iaErro: 'Se usaram IA: qual erro encontraram e corrigiram?',
};
const CAB_FALACIAS_GESTAO = ['Falácia', 'Definição', 'Categoria', 'Explicação', 'Ativa', 'Cor (opcional)'];
const CAB_PUB_FALACIAS = ['id', 'nome', 'definicao', 'categoria', 'cor', 'explicacao'];
const CAB_PUB_ARGUMENTOS = ['falacia', 'argumento', 'explicacao', 'id', 'autor'];
const MARCA_EXEMPLO_LABIRINTO = 'Argumento de exemplo (pode rejeitar)';

// FALACIAS_EXEMPLO: gerado por ferramentas/labirinto/falacias.py (não edite à mão)
const FALACIAS_EXEMPLO = {
  "falacias": [
    {
      "nome": "Espantalho",
      "categoria": "Truque de debate",
      "definicao": "Distorcer o argumento do outro para atacar uma versão mais fraca dele.",
      "explicacao": "Em vez de responder ao que a pessoa disse, monta-se uma caricatura do argumento e derruba-se a caricatura, como quem bate num espantalho no lugar do adversário.",
      "cor": "#B39DDB"
    },
    {
      "nome": "Falsa causa",
      "categoria": "Causa e acaso",
      "definicao": "Concluir que uma coisa causou a outra só porque aconteceram juntas ou uma depois da outra.",
      "explicacao": "Acontecer junto ou em seguida não basta para provar causa: pode ser coincidência, ou as duas coisas podem ter uma terceira causa em comum.",
      "cor": "#4FC3F7"
    },
    {
      "nome": "Apelo à emoção",
      "categoria": "Apelo indevido",
      "definicao": "Tentar convencer mexendo com os sentimentos, em vez de dar boas razões.",
      "explicacao": "Medo, pena, culpa ou carinho podem ser usados para tirar a atenção das razões. Emoção não é proibida, mas não substitui o argumento.",
      "cor": "#F7A928"
    },
    {
      "nome": "Falácia da falácia",
      "categoria": "Truque de debate",
      "definicao": "Concluir que uma ideia é falsa só porque alguém a defendeu com um argumento ruim.",
      "explicacao": "Um argumento mal feito não torna a conclusão falsa: ela pode ser verdadeira por outras razões. Achar uma falácia não encerra o debate.",
      "cor": "#B39DDB"
    },
    {
      "nome": "Ladeira escorregadia",
      "categoria": "Causa e acaso",
      "definicao": "Dizer, sem provas, que um primeiro passo vai levar a uma série de consequências cada vez piores.",
      "explicacao": "Cada passo da cadeia é apenas suposto. Escorrega-se do pequeno para o catastrófico sem mostrar por que uma coisa levaria à outra.",
      "cor": "#4FC3F7"
    },
    {
      "nome": "Ad hominem",
      "categoria": "Ataque à pessoa",
      "definicao": "Atacar a pessoa (o jeito, a aparência, a origem) em vez de responder ao argumento dela.",
      "explicacao": "\"Ad hominem\" quer dizer \"contra o homem\": em vez de discutir a ideia, desqualifica-se quem a defende.",
      "cor": "#F28482"
    },
    {
      "nome": "Tu quoque",
      "categoria": "Ataque à pessoa",
      "definicao": "Rejeitar uma crítica apontando que quem critica também faz o mesmo.",
      "explicacao": "\"Tu quoque\" é \"você também\", em latim. A incoerência de quem critica não responde à crítica.",
      "cor": "#F28482"
    },
    {
      "nome": "Incredulidade pessoal",
      "categoria": "Truque de debate",
      "definicao": "Achar que algo é falso só porque é difícil de entender ou de acreditar.",
      "explicacao": "O limite da nossa imaginação não é o limite do mundo. Não entender como algo funciona não prova que seja falso.",
      "cor": "#B39DDB"
    },
    {
      "nome": "Alegação especial",
      "categoria": "Truque de debate",
      "definicao": "Abrir uma exceção para si (ou para a própria ideia) quando a regra mostra que se está errado.",
      "explicacao": "Quando a ideia falha, inventa-se uma desculpa que só vale para ela, e assim ela nunca pode ser testada de verdade.",
      "cor": "#B39DDB"
    },
    {
      "nome": "Pergunta capciosa",
      "categoria": "Truque de debate",
      "definicao": "Fazer uma pergunta que já traz uma acusação embutida, para que qualquer resposta pareça culpada.",
      "explicacao": "Também chamada de pergunta rasteira: ela parte de algo que não foi provado, e quem responde \"sim\" ou \"não\" acaba confirmando a acusação.",
      "cor": "#B39DDB"
    },
    {
      "nome": "Inversão do ônus da prova",
      "categoria": "Truque de debate",
      "definicao": "Exigir que o outro prove que você está errado, em vez de provar o que você afirma.",
      "explicacao": "Quem afirma é quem precisa apresentar as provas. A falta de prova contra uma ideia não é prova a favor dela.",
      "cor": "#B39DDB"
    },
    {
      "nome": "Ambiguidade",
      "categoria": "Truque de debate",
      "definicao": "Usar uma palavra ou frase de duplo sentido para enganar ou fugir da questão.",
      "explicacao": "Troca-se o sentido de uma palavra no meio do caminho, ou usa-se uma frase vaga que permite escapar depois.",
      "cor": "#B39DDB"
    },
    {
      "nome": "Falácia do apostador",
      "categoria": "Causa e acaso",
      "definicao": "Achar que resultados passados mudam a chance de um evento aleatório.",
      "explicacao": "Moedas, dados e sorteios não têm memória: cada vez é uma chance nova, igual à anterior.",
      "cor": "#4FC3F7"
    },
    {
      "nome": "Apelo ao povo",
      "categoria": "Apelo indevido",
      "definicao": "Dizer que algo é verdadeiro ou bom só porque muita gente acredita ou faz.",
      "explicacao": "Também chamado de efeito manada: a popularidade de uma ideia não diz se ela é verdadeira.",
      "cor": "#F7A928"
    },
    {
      "nome": "Apelo à autoridade",
      "categoria": "Apelo indevido",
      "definicao": "Aceitar algo como verdadeiro só porque alguém famoso ou poderoso disse, sem outras razões.",
      "explicacao": "Especialistas merecem atenção no assunto deles, mas fama, cargo ou poder não tornam alguém autoridade em qualquer tema, e até especialistas precisam de razões.",
      "cor": "#F7A928"
    },
    {
      "nome": "Composição e divisão",
      "categoria": "Causa e acaso",
      "definicao": "Achar que o que vale para as partes vale para o todo (composição), ou o contrário (divisão).",
      "explicacao": "O todo pode ter qualidades que as partes não têm, e as partes podem não ter as qualidades do todo.",
      "cor": "#4FC3F7"
    },
    {
      "nome": "Nenhum escocês de verdade",
      "categoria": "Truque de debate",
      "definicao": "Mudar a definição de um grupo para excluir quem contradiz a sua afirmação.",
      "explicacao": "Diante de um contraexemplo, em vez de rever a afirmação, decide-se que o contraexemplo \"não conta\" (\"nenhum escocês de verdade faria isso\").",
      "cor": "#B39DDB"
    },
    {
      "nome": "Falácia genética",
      "categoria": "Ataque à pessoa",
      "definicao": "Julgar uma ideia boa ou ruim pela origem dela, e não pelos seus méritos.",
      "explicacao": "De onde a ideia veio (quem a teve, quando, como) não decide se ela é boa ou verdadeira.",
      "cor": "#F28482"
    },
    {
      "nome": "Falso dilema",
      "categoria": "Truque de debate",
      "definicao": "Apresentar só duas opções quando existem outras.",
      "explicacao": "Esconder as alternativas obriga o outro a escolher entre dois extremos.",
      "cor": "#B39DDB"
    },
    {
      "nome": "Raciocínio circular",
      "categoria": "Truque de debate",
      "definicao": "Usar a própria conclusão como prova dela.",
      "explicacao": "Também chamado de petição de princípio: o argumento anda em círculo e volta ao ponto de partida sem ter dado nenhuma razão.",
      "cor": "#B39DDB"
    },
    {
      "nome": "Apelo à natureza",
      "categoria": "Apelo indevido",
      "definicao": "Dizer que algo é bom ou certo só porque é natural, ou ruim porque é artificial.",
      "explicacao": "Há coisas naturais que fazem mal (veneno de cobra, cogumelos tóxicos) e coisas artificiais que fazem bem (óculos, vacinas).",
      "cor": "#F7A928"
    },
    {
      "nome": "Falácia anedótica",
      "categoria": "Causa e acaso",
      "definicao": "Usar uma experiência pessoal ou um caso isolado no lugar de dados e evidências.",
      "explicacao": "Um caso marcante é fácil de lembrar, mas não vale como regra: é preciso olhar para muitos casos.",
      "cor": "#4FC3F7"
    },
    {
      "nome": "Atirador do Texas",
      "categoria": "Causa e acaso",
      "definicao": "Escolher só os dados que confirmam a ideia e ignorar o resto.",
      "explicacao": "É como atirar num muro e depois desenhar o alvo em volta dos tiros: os \"acertos\" foram escolhidos depois.",
      "cor": "#4FC3F7"
    },
    {
      "nome": "Meio-termo",
      "categoria": "Truque de debate",
      "definicao": "Achar que o ponto do meio entre duas posições é sempre a verdade.",
      "explicacao": "Às vezes uma das posições está simplesmente errada, e o meio do caminho entre a verdade e o erro continua errado.",
      "cor": "#B39DDB"
    }
  ],
  "argumentos": [
    {
      "falacia": "Espantalho",
      "argumento": "— A professora disse que devemos usar menos o celular. — Então ela quer que a gente viva sem tecnologia, como no século passado? Que absurdo!",
      "explicacao": "Ninguém propôs viver sem tecnologia: a proposta foi exagerada para ficar fácil de atacar."
    },
    {
      "falacia": "Espantalho",
      "argumento": "— Acho que o grêmio deveria gastar menos com festas. — Ah, então você odeia diversão e quer uma escola triste!",
      "explicacao": "Gastar menos com festas não é odiar diversão: o argumento foi distorcido."
    },
    {
      "falacia": "Falsa causa",
      "argumento": "Toda vez que uso meu tênis azul, meu time ganha. Esse tênis dá sorte.",
      "explicacao": "Acontecer junto não prova causa: o resultado do jogo não depende do tênis."
    },
    {
      "falacia": "Falsa causa",
      "argumento": "Depois que a cantina passou a vender suco natural, as notas da turma caíram. O suco atrapalha os estudos.",
      "explicacao": "Uma coisa veio depois da outra, mas nada mostra que uma causou a outra."
    },
    {
      "falacia": "Apelo à emoção",
      "argumento": "Se você não me emprestar o trabalho para copiar, eu vou ficar arrasado, e a culpa vai ser sua.",
      "explicacao": "A tristeza ameaçada não é uma razão para que copiar seja certo."
    },
    {
      "falacia": "Apelo à emoção",
      "argumento": "Pense nos gatinhos abandonados! Por isso, compre este refrigerante, que tem um gatinho no rótulo.",
      "explicacao": "O carinho pelos gatinhos não diz nada sobre o refrigerante."
    },
    {
      "falacia": "Falácia da falácia",
      "argumento": "Seu argumento para reciclar foi um apelo à emoção. Logo, reciclar não serve para nada.",
      "explicacao": "O argumento ruim não torna falso que reciclar pode ser bom por outras razões."
    },
    {
      "falacia": "Falácia da falácia",
      "argumento": "O colega citou um site errado para dizer que a Terra gira em torno do Sol. Então a Terra não gira em torno do Sol.",
      "explicacao": "Errar a fonte não torna a afirmação falsa."
    },
    {
      "falacia": "Ladeira escorregadia",
      "argumento": "Se deixarmos usar boné na sala, logo vão querer vir de pijama, depois vão dormir na aula, e a escola vai acabar.",
      "explicacao": "Nada mostra que o boné levaria a essa cadeia de desastres."
    },
    {
      "falacia": "Ladeira escorregadia",
      "argumento": "Se eu deixar meu irmão jogar videogame uma hora por dia, ele vai largar a escola e nunca vai arrumar emprego.",
      "explicacao": "Cada passo da cadeia é suposto, não demonstrado."
    },
    {
      "falacia": "Ad hominem",
      "argumento": "Por que ouvir a opinião do João sobre a horta da escola? Ele nem sabe se vestir direito.",
      "explicacao": "O jeito de se vestir não tem nada a ver com a qualidade da proposta."
    },
    {
      "falacia": "Ad hominem",
      "argumento": "Ela defende mais ciclovias, mas é muito chata. Então está errada.",
      "explicacao": "Ser chata ou não, não muda se o argumento é bom."
    },
    {
      "falacia": "Tu quoque",
      "argumento": "— Você não devia jogar lixo no chão. — Ah, mas você também jogou ontem!",
      "explicacao": "Mesmo que o outro tenha jogado, jogar lixo no chão continua errado."
    },
    {
      "falacia": "Tu quoque",
      "argumento": "Meu tio diz que fumar faz mal, mas ele fuma. Então não deve fazer tão mal assim.",
      "explicacao": "A atitude do tio não muda os fatos sobre o cigarro."
    },
    {
      "falacia": "Incredulidade pessoal",
      "argumento": "Não consigo imaginar como um avião tão pesado voa. Deve ser algum truque.",
      "explicacao": "Não entender como algo funciona não prova que é falso."
    },
    {
      "falacia": "Incredulidade pessoal",
      "argumento": "É impossível que as estrelas estejam tão longe: eu não consigo nem imaginar essa distância.",
      "explicacao": "A dificuldade de imaginar não é argumento contra as evidências."
    },
    {
      "falacia": "Alegação especial",
      "argumento": "Eu sei que a regra é entregar no prazo, mas no meu caso é diferente, porque eu sou criativo.",
      "explicacao": "Criar uma exceção sem razão válida é fugir da regra que vale para todos."
    },
    {
      "falacia": "Alegação especial",
      "argumento": "O vidente errou de novo, mas foi porque havia gente descrente na sala atrapalhando a energia.",
      "explicacao": "A desculpa inventada protege a ideia de qualquer teste."
    },
    {
      "falacia": "Pergunta capciosa",
      "argumento": "Você já parou de colar nas provas?",
      "explicacao": "Responder \"sim\" ou \"não\" admite que a pessoa colava."
    },
    {
      "falacia": "Pergunta capciosa",
      "argumento": "Por que você sempre chega atrasado de propósito?",
      "explicacao": "A pergunta já supõe que é sempre e que é de propósito."
    },
    {
      "falacia": "Inversão do ônus da prova",
      "argumento": "Existe um fantasma no laboratório de ciências. Prove que não existe!",
      "explicacao": "Quem afirma que existe é quem precisa provar."
    },
    {
      "falacia": "Inversão do ônus da prova",
      "argumento": "Ninguém provou que esse chá não cura gripe. Então ele cura.",
      "explicacao": "Falta de prova contra não é prova a favor."
    },
    {
      "falacia": "Ambiguidade",
      "argumento": "O anúncio diz \"até 70% de desconto\". Só um produto tinha 70%; o resto, 5%.",
      "explicacao": "O \"até\" esconde que quase tudo tem desconto pequeno."
    },
    {
      "falacia": "Ambiguidade",
      "argumento": "— Você prometeu que ia arrumar o quarto. — E arrumei: arrumei um jeito de deixar para amanhã.",
      "explicacao": "Joga-se com o sentido de \"arrumar\" para fugir da promessa."
    },
    {
      "falacia": "Falácia do apostador",
      "argumento": "Deu cara cinco vezes seguidas na moeda. Agora tem que dar coroa!",
      "explicacao": "Cada lançamento é independente: a chance continua sendo de 50%."
    },
    {
      "falacia": "Falácia do apostador",
      "argumento": "Esse número não sai na loteria há meses, então está quase saindo.",
      "explicacao": "O sorteio não \"lembra\" dos anteriores."
    },
    {
      "falacia": "Apelo ao povo",
      "argumento": "Esse vídeo tem milhões de visualizações, então tudo o que ele diz é verdade.",
      "explicacao": "Popularidade não é prova de verdade."
    },
    {
      "falacia": "Apelo ao povo",
      "argumento": "Todo mundo da turma cola, então colar não é errado.",
      "explicacao": "Muita gente fazer algo não torna isso certo."
    },
    {
      "falacia": "Apelo à autoridade",
      "argumento": "Um jogador de futebol famoso disse que esse suplemento acaba com a ansiedade. Então acaba.",
      "explicacao": "O jogador não é especialista no assunto, e fama não é prova."
    },
    {
      "falacia": "Apelo à autoridade",
      "argumento": "O apresentador de TV disse que a vacina não funciona, e ele é muito inteligente.",
      "explicacao": "Ser inteligente ou famoso não substitui as pesquisas sobre a vacina."
    },
    {
      "falacia": "Composição e divisão",
      "argumento": "Cada jogador do time é ótimo, então o time vai ser ótimo.",
      "explicacao": "Ótimos jogadores podem formar um time ruim, se não jogam juntos."
    },
    {
      "falacia": "Composição e divisão",
      "argumento": "Essa escola é a melhor da cidade, então todo aluno dela é ótimo em tudo.",
      "explicacao": "O que vale para a escola não vale necessariamente para cada aluno."
    },
    {
      "falacia": "Nenhum escocês de verdade",
      "argumento": "— Nenhum gamer de verdade joga no celular. — Meu primo é gamer e joga no celular. — Então ele não é gamer de verdade.",
      "explicacao": "A definição de \"gamer\" foi mudada só para salvar a afirmação."
    },
    {
      "falacia": "Nenhum escocês de verdade",
      "argumento": "Nenhum brasileiro de verdade deixa de gostar de futebol.",
      "explicacao": "Quem não gosta é excluído do grupo sem razão, só para a frase continuar verdadeira."
    },
    {
      "falacia": "Falácia genética",
      "argumento": "Essa ideia de fazer uma horta veio da turma do 2º B, então deve ser ruim.",
      "explicacao": "De onde a ideia veio não diz se ela é boa."
    },
    {
      "falacia": "Falácia genética",
      "argumento": "Esse remédio foi descoberto por acaso, então não pode ser confiável.",
      "explicacao": "A origem acidental não muda a eficácia comprovada."
    },
    {
      "falacia": "Falso dilema",
      "argumento": "Ou você está comigo, ou está contra mim.",
      "explicacao": "Há outras posições possíveis: concordar em parte, ficar neutro…"
    },
    {
      "falacia": "Falso dilema",
      "argumento": "Ou a gente proíbe o celular na escola, ou ninguém vai aprender nada.",
      "explicacao": "Existem regras intermediárias, como usar o celular só em atividades."
    },
    {
      "falacia": "Raciocínio circular",
      "argumento": "Esse livro é o mais confiável de todos, porque está escrito nele que ele é o mais confiável.",
      "explicacao": "A conclusão aparece escondida na prova."
    },
    {
      "falacia": "Raciocínio circular",
      "argumento": "Ele é o melhor líder porque ninguém lidera melhor do que ele.",
      "explicacao": "Repete-se a conclusão com outras palavras, sem dar razão."
    },
    {
      "falacia": "Apelo à natureza",
      "argumento": "Esse chá é natural, então não pode fazer mal.",
      "explicacao": "Muita coisa natural faz mal: ser natural não garante ser seguro."
    },
    {
      "falacia": "Apelo à natureza",
      "argumento": "Óculos são artificiais, então não deveríamos usar.",
      "explicacao": "Ser artificial não torna algo ruim."
    },
    {
      "falacia": "Falácia anedótica",
      "argumento": "Meu avô fumou a vida inteira e viveu até os 95 anos. Então cigarro não faz mal.",
      "explicacao": "Um caso isolado não derruba estudos feitos com milhares de pessoas."
    },
    {
      "falacia": "Falácia anedótica",
      "argumento": "Uma amiga estudou só na véspera e passou. Então não precisa estudar antes.",
      "explicacao": "Uma experiência não vale como regra."
    },
    {
      "falacia": "Atirador do Texas",
      "argumento": "Essa bala de goma deixa as pessoas saudáveis: veja estas três pessoas saudáveis que comem a bala!",
      "explicacao": "Escolheram só os casos que combinam e ignoraram todos os outros."
    },
    {
      "falacia": "Atirador do Texas",
      "argumento": "Meu horóscopo acertou que eu teria uma surpresa esta semana: ganhei um lanche!",
      "explicacao": "Lembra-se só do \"acerto\" vago e esquece-se tudo o que não aconteceu."
    },
    {
      "falacia": "Meio-termo",
      "argumento": "Uma pessoa diz que 2 + 2 = 4; outra, que é 6. Então a verdade deve ser 5.",
      "explicacao": "O meio entre uma verdade e um erro não é verdade."
    },
    {
      "falacia": "Meio-termo",
      "argumento": "Uns dizem que as vacinas são seguras, outros que são perigosas. Então elas devem ser mais ou menos seguras.",
      "explicacao": "O meio-termo não substitui as evidências."
    }
  ]
};
// FIM FALACIAS_EXEMPLO

function criarFormularioArgumentos(falacias, turmas, duplas) {
  const f = FormApp.create('Filósofos em Jogo — Labirinto: criar argumento');
  f.setDescription('Argumento falacioso original da dupla para o Labirinto dos Sofistas, o nível 3 do jogo: '
    + 'uma fala que comete uma falácia, para a outra dupla desmascarar.\nCaminho: Rascunho › Revisão por '
    + 'pares › Validado pelo professor.\n\nDICA: situações do dia a dia (escola, redes, propaganda) funcionam '
    + 'bem. Se usaram IA para rascunhar, anotem no fim o erro que encontraram e corrigiram.');
  configurarFormulario(f);
  f.setShowLinkToRespondAgain(true);
  f.setConfirmationMessage('Argumento enviado para revisão! Ele entra no Labirinto depois de validado pelo professor.');
  f.addListItem().setTitle(TL.turma).setChoiceValues(turmas).setRequired(true);
  f.addListItem().setTitle(TL.dupla).setChoiceValues(numeros(duplas)).setRequired(true);
  f.addListItem().setTitle(TL.falacia).setChoiceValues(falacias.map(x => x.nome)).setRequired(true);
  f.addParagraphTextItem().setTitle(TL.argumento).setRequired(true)
    .setHelpText('Ex.: "Todo mundo da turma cola, então colar não é errado."');
  f.addParagraphTextItem().setTitle(TL.explicacao).setRequired(true)
    .setHelpText('Ex.: "Muita gente fazer algo não torna isso certo."');
  f.addMultipleChoiceItem().setTitle(TL.ia).setChoiceValues(['Não', 'Sim']).setRequired(true);
  f.addParagraphTextItem().setTitle(TL.iaErro);
  return f;
}

/** Aba "Falácias" da Gestão: uma falácia por linha; Ativa = Sim põe no Labirinto e no formulário. */
function criarAbaFalacias(ss, falacias) {
  const sh = ss.insertSheet('Falácias');
  const linhas = [CAB_FALACIAS_GESTAO.concat(['', 'Como usar'])];
  falacias.forEach(x => linhas.push([x.nome, x.definicao, x.categoria, x.explicacao, 'Sim', x.cor]));
  const ajuda = [
    'Uma falácia por linha: o nome, uma definição curta (aparece na carta)',
    'e uma explicação mais longa (aparece no resultado).',
    'A categoria dá a cor da carta; Cor (opcional) troca a cor.',
    'Ativa = Sim: entra no Labirinto e na lista do formulário de',
    'argumentos (em até 1 minuto). Para tirar, Não; não apague.',
    'Não troque o nome de uma falácia que já tem argumentos.',
  ];
  ajuda.forEach((a, i) => {
    while (linhas.length < i + 2) linhas.push(CAB_FALACIAS_GESTAO.map(() => ''));
    linhas[i + 1][7] = a;
  });
  escreverTabela(sh, linhas);
  sh.getRange(2, 5, sh.getMaxRows() - 1, 1)
    .setDataValidation(SpreadsheetApp.newDataValidation().requireValueInList(['Sim', 'Não'], true).build());
  sh.setFrozenRows(1);
  [200, 360, 140, 420, 60, 90, 30, 420].forEach((w, i) => sh.setColumnWidth(i + 1, w));
  return sh;
}

/** As falácias da aba Falácias: {id, nome, definicao, categoria, cor, explicacao, ativa}. */
function falaciasAtuais(p) {
  if (!p.ABA_FALACIAS) return [];
  const v = abaPorId(SpreadsheetApp.openById(p.GESTAO_ID), p.ABA_FALACIAS).getDataRange().getValues();
  const t = x => String(x === null || x === undefined ? '' : x).trim();
  const lista = [];
  for (let r = 1; r < v.length; r++) {
    const nome = t(v[r][0]);
    if (!nome || lista.some(x => x.id === idCarta(nome))) continue;
    lista.push({
      id: idCarta(nome), nome, definicao: t(v[r][1]), categoria: t(v[r][2]), explicacao: t(v[r][3]),
      ativa: !/^n/i.test(t(v[r][4])), cor: t(v[r][5]) || CORES_CARTAS[lista.length % CORES_CARTAS.length],
    });
  }
  return lista;
}

/** Leva a aba Falácias para a lista do formulário de argumentos e para a planilha pública. */
function aplicarFalacias() {
  const p = PropertiesService.getScriptProperties().getProperties();
  if (!p.FORM_A_ID) return;
  const nomes = falaciasAtuais(p).filter(x => x.ativa).map(x => x.nome);
  if (nomes.length < 2) throw new Error('O Labirinto precisa de pelo menos 2 falácias ativas na aba Falácias.');
  const fa = FormApp.openById(p.FORM_A_ID);
  fa.getItems().filter(i => i.getTitle() === TL.falacia)[0].asListItem().setChoiceValues(nomes);
  atualizar();
}

/** Copia falácias ativas e argumentos validados para a planilha pública. */
function atualizarLabirintoPublica(p, gestao, publica) {
  if (!p.ABA_ARGUMENTOS) return;
  const falacias = falaciasAtuais(p).filter(x => x.ativa);
  const porNome = {};
  falacias.forEach(x => { porNome[x.nome.toLowerCase()] = x; porNome[x.id] = x; });
  const falacia = nome => porNome[String(nome).trim().toLowerCase()] || porNome[idCarta(nome)];
  escreverTabela(abaPorId(publica, p.ABA_PUB_FALACIAS), [CAB_PUB_FALACIAS].concat(falacias.map(x =>
    [x.id, x.nome, x.definicao, x.categoria, x.cor, x.explicacao])));

  const sh = abaPorId(gestao, p.ABA_ARGUMENTOS);
  const dados = sh.getDataRange().getValues();
  const cab = dados[0].map(String);
  const col = nome => cab.indexOf(nome);
  const cId = col('ID'), cStatus = col('Status');
  if (cId < 0 || cStatus < 0) throw new Error('A aba Argumentos perdeu as colunas ID/Status.');
  numerarRespostas(sh, dados, cId, cStatus, 'A');
  const v = (l, t) => { const i = col(t); return i < 0 ? '' : String(l[i]).trim(); };
  const argumentos = [];
  for (let r = 1; r < dados.length; r++) {
    const l = dados[r];
    if (l[0] === '' || l[0] === null || String(l[cStatus]).trim() !== 'Validada') continue;
    const x = falacia(v(l, TL.falacia));
    if (!x || !v(l, TL.argumento)) continue;
    argumentos.push([x.id, v(l, TL.argumento), v(l, TL.explicacao), String(l[cId]),
      'Dupla ' + v(l, TL.dupla) + (v(l, TL.turma) ? ' · ' + v(l, TL.turma) : '')]);
  }
  escreverTabela(abaPorId(publica, p.ABA_PUB_ARGUMENTOS), [CAB_PUB_ARGUMENTOS].concat(argumentos));
}

/** Monta o Labirinto: formulário de argumentos, abas Falácias e Argumentos (Gestão) e as públicas. */
function montarLabirinto(gestaoId, publicaId, pasta, turmas, duplas) {
  const falacias = FALACIAS_EXEMPLO.falacias;
  const fa = criarFormularioArgumentos(falacias, turmas, duplas);
  const abaArgumentos = ligar(fa, gestaoId, 'Argumentos');
  prepararAbaQuestoes(abaArgumentos);
  const g = SpreadsheetApp.openById(gestaoId);
  const abaFalacias = criarAbaFalacias(g, falacias);
  const pub = SpreadsheetApp.openById(publicaId);
  const pf = pub.insertSheet('Falácias'), pa = pub.insertSheet('Argumentos');
  [pf, pa].forEach(s => s.setFrozenRows(1));
  DriveApp.getFileById(fa.getId()).moveTo(pasta);
  const itens = fa.getItems();
  const porTitulo = t => itens.filter(i => i.getTitle() === t)[0];
  return {
    FORM_A_ID: fa.getId(),
    ABA_ARGUMENTOS: String(abaArgumentos.getSheetId()),
    ABA_FALACIAS: String(abaFalacias.getSheetId()),
    ABA_PUB_FALACIAS: String(pf.getSheetId()),
    ABA_PUB_ARGUMENTOS: String(pa.getSheetId()),
    CAMPOS_A: JSON.stringify({
      turma: entrada(fa, porTitulo(TL.turma), turmas[0]),
      dupla: entrada(fa, porTitulo(TL.dupla), '1'),
      falacia: entrada(fa, porTitulo(TL.falacia), falacias[0].nome),
    }),
  };
}

/** Para quem instalou antes do Labirinto pela planilha: cria formulário e abas e envia os exemplos. */
function adicionarLabirinto() {
  const props = PropertiesService.getScriptProperties();
  const p = props.getProperties();
  if (!p.GESTAO_ID) throw new Error('Ainda não instalado: execute "instalar".');
  if (p.FORM_A_ID) {
    Logger.log('O Labirinto já está na planilha. Para (re)enviar os exemplos: adicionarArgumentosDeExemplo.');
    return;
  }
  const tt = turmasAtuais(p);
  const pasta = DriveApp.getFileById(p.GESTAO_ID).getParents().next();
  props.setProperties(montarLabirinto(p.GESTAO_ID, p.PUBLICA_ID, pasta, tt.turmas, tt.duplas));
  const leia = SpreadsheetApp.openById(p.GESTAO_ID).getSheets().filter(s => s.getName() === 'Leia-me')[0];
  if (leia) escreverLeiaMe(leia);
  escreverConfig();
  adicionarArgumentosDeExemplo();
  Logger.log('Labirinto pronto. Formulário dos alunos: ' + links().formArgumentos);
}

/** Envia os argumentos de exemplo pelo formulário e já os valida (não repete os que já estão lá). */
function adicionarArgumentosDeExemplo() {
  const p = PropertiesService.getScriptProperties().getProperties();
  if (!p.FORM_A_ID) throw new Error('O Labirinto ainda não está na planilha: execute "adicionarLabirinto".');
  const sh = abaPorId(SpreadsheetApp.openById(p.GESTAO_ID), p.ABA_ARGUMENTOS);
  const cab0 = sh.getDataRange().getValues()[0].map(String);
  const jaTem = {};
  sh.getDataRange().getValues().slice(1).forEach(l => { jaTem[String(l[cab0.indexOf(TL.argumento)]).trim()] = true; });
  const ativas = falaciasAtuais(p).filter(x => x.ativa).map(x => x.nome);
  const enviar = FALACIAS_EXEMPLO.argumentos.filter(a => !jaTem[a.argumento] && ativas.indexOf(a.falacia) >= 0);
  const fa = FormApp.openById(p.FORM_A_ID);
  const itens = fa.getItems();
  const item = t => itens.filter(x => x.getTitle() === t)[0];
  const turma = turmasAtuais(p).turmas[0];
  enviar.forEach(a => {
    const r = fa.createResponse();
    const pôr = (titulo, valor) => { if (valor) r.withItemResponse(resposta(item(titulo), valor)); };
    pôr(TL.turma, turma);
    pôr(TL.dupla, '1');
    pôr(TL.falacia, a.falacia);
    pôr(TL.argumento, a.argumento);
    pôr(TL.explicacao, a.explicacao);
    pôr(TL.ia, 'Não');
    r.submit();
  });
  const n = validarExemplos(sh, TL.argumento, enviar.map(a => a.argumento), MARCA_EXEMPLO_LABIRINTO);
  Logger.log(n + ' argumentos de exemplo validados (' + (FALACIAS_EXEMPLO.argumentos.length - enviar.length)
    + ' já estavam na planilha ou têm falácia inativa). No app: ⋮ › Atualizar agora.');
}

// ------------------------------------------------------------------ celulares (registro e desativação)
//
// Planilha à parte, só do professor: "Filósofos em Jogo — Celulares". Cada celular se registra pelo
// formulário "Registro de celulares" (o app preenche sozinho, no máximo a cada 6 horas). A aba
// "Celulares" junta uma linha por aparelho; Ativo = Não manda o código para a Config pública
// (linhas "bloqueado"), e o app daquele celular apaga questões e baralhos e para; Sim de novo, ele
// baixa tudo e volta a funcionar (os pontos das duplas ficam guardados no celular).
// Com CONFIG.celularesNovos = 'pendente', a Config publica a lista dos liberados (Sim) e todo celular
// fora dela espera: os novos entram como "Pendente" até o professor mudar para Sim.

const REGISTRO = [
  ['celular', 'Celular (código)'],
  ['modelo', 'Modelo'],
  ['android', 'Android'],
  ['versao', 'Versão do app'],
  ['turma', 'Turma'],
  ['dupla', 'Dupla'],
  ['estado', 'Estado'],
];
const CAB_CELULARES = ['Celular (código)', 'Ativo', 'Modelo', 'Android', 'Versão do app', 'Turma', 'Dupla',
  'Primeiro registro', 'Último contato', 'Registros', 'Observação do professor'];
const LINHA_CAB_CELULARES = 5;   // linhas 1–4: título e resumo

function criarFormularioRegistro() {
  const f = FormApp.create('Filósofos em Jogo — Registro de celulares (preenchido pelo app)');
  f.setDescription('Preenchido automaticamente pelo app para o professor saber quais celulares usam o jogo. '
    + 'Não precisa abrir nem divulgar.');
  configurarFormulario(f);
  REGISTRO.forEach(([, titulo]) => f.addTextItem().setTitle(titulo));
  return f;
}

/** Cria a planilha Celulares com o formulário de registro e os gatilhos. Devolve as propriedades. */
function montarCelulares(pasta) {
  const ss = SpreadsheetApp.create('Filósofos em Jogo — Celulares');
  const aba = ss.getSheets()[0].setName('Celulares');
  const fr = criarFormularioRegistro();
  const registros = ligar(fr, ss.getId(), 'Registros');
  [ss.getId(), fr.getId()].forEach(id => DriveApp.getFileById(id).moveTo(pasta));
  ScriptApp.newTrigger('atualizarCelulares').forSpreadsheet(ss.getId()).onFormSubmit().create();
  ScriptApp.newTrigger('aoEditarCelulares').forSpreadsheet(ss.getId()).onEdit().create();
  const itens = fr.getItems();
  const campos = {};
  REGISTRO.forEach(([campo, titulo]) => {
    campos[campo] = entrada(fr, itens.filter(i => i.getTitle() === titulo)[0], 'x');
  });
  const props = {
    CELULARES_ID: ss.getId(),
    FORM_CEL_ID: fr.getId(),
    ABA_CELULARES: String(aba.getSheetId()),
    ABA_REGISTROS: String(registros.getSheetId()),
    CAMPOS_CEL: JSON.stringify(campos),
  };
  PropertiesService.getScriptProperties().setProperties(props);
  refazerCelulares(Object.assign(PropertiesService.getScriptProperties().getProperties(), props));
  return props;
}

/** Para quem instalou antes: cria a planilha Celulares e passa a pedir o registro aos celulares. */
function adicionarCelulares() {
  const p = PropertiesService.getScriptProperties().getProperties();
  if (!p.GESTAO_ID) throw new Error('Ainda não instalado: execute "instalar".');
  if (p.CELULARES_ID) {
    Logger.log('A planilha Celulares já existe: ' + SpreadsheetApp.openById(p.CELULARES_ID).getUrl());
    return;
  }
  montarCelulares(DriveApp.getFileById(p.GESTAO_ID).getParents().next());
  escreverConfig();
  const leia = SpreadsheetApp.openById(p.GESTAO_ID).getSheets().filter(s => s.getName() === 'Leia-me')[0];
  if (leia) escreverLeiaMe(leia);
  Logger.log('Planilha Celulares criada: ' + links().celulares
    + '\nOs celulares aparecem nela quando o app se atualizar com internet.');
}

/** Gatilho: chegou um registro. Refaz a aba Celulares (e a Config, se mudou quem está desativado). */
function atualizarCelulares() {
  const trava = LockService.getScriptLock();
  if (!trava.tryLock(30000)) return;
  try {
    const p = PropertiesService.getScriptProperties().getProperties();
    if (!p.CELULARES_ID) return;
    const situacao = () => celularesDesativados(p).join(' ') + '|' + celularesLiberados(p).join(' ') + '|'
      + celularesCom(p, /^p/i).join(' ') + '|' + celularesDesatualizados(p).join(' ');
    const antes = situacao();
    refazerCelulares(p);
    if (situacao() !== antes) escreverConfig();
  } finally {
    trava.releaseLock();
  }
}

/** Gatilho: o professor mexeu na planilha Celulares (Ativo Sim/Não). */
function aoEditarCelulares() {
  const trava = LockService.getScriptLock();
  if (!trava.tryLock(30000)) return;
  try {
    const p = PropertiesService.getScriptProperties().getProperties();
    if (!p.CELULARES_ID) return;
    refazerCelulares(p);
    escreverConfig();
  } finally {
    trava.releaseLock();
  }
}

/** Os códigos dos celulares com Ativo = Não. */
function celularesDesativados(p) {
  return celularesCom(p, /^n/i);
}

/** Os códigos dos celulares com Ativo = Sim. */
function celularesLiberados(p) {
  return celularesCom(p, /^s/i);
}

function celularesCom(p, re) {
  if (!p.CELULARES_ID) return [];
  const v = abaPorId(SpreadsheetApp.openById(p.CELULARES_ID), p.ABA_CELULARES).getDataRange().getValues();
  const lista = [];
  for (let r = LINHA_CAB_CELULARES; r < v.length; r++) {
    const id = String(v[r][0]).trim();
    if (id && re.test(String(v[r][1]).trim())) lista.push(id);
  }
  return lista.sort();
}

/** Compara versões como '1.4.10' e '1.4.3', número a número; negativo se a for mais antiga. */
function compararVersoes(a, b) {
  const x = String(a).split('.'), y = String(b).split('.');
  for (let i = 0; i < Math.max(x.length, y.length); i++) {
    const u = parseInt(String(x[i] || '0').replace(/\D/g, ''), 10) || 0;
    const v = parseInt(String(y[i] || '0').replace(/\D/g, ''), 10) || 0;
    if (u !== v) return u - v;
  }
  return 0;
}

/**
 * Celulares cuja última versão registrada é mais antiga que CONFIG.versaoMinima e que não sabem ler a
 * versão mínima (antes da 1.4.3): vão para a lista "bloqueado", que eles entendem.
 */
function celularesDesatualizados(p) {
  if (!CONFIG.versaoMinima || !p.CELULARES_ID) return [];
  const v = abaPorId(SpreadsheetApp.openById(p.CELULARES_ID), p.ABA_CELULARES).getDataRange().getValues();
  const lista = [];
  for (let r = LINHA_CAB_CELULARES; r < v.length; r++) {
    const id = String(v[r][0]).trim(), versao = String(v[r][4]).trim();
    if (id && versao && compararVersoes(versao, CONFIG.versaoMinima) < 0 && compararVersoes(versao, '1.4.3') < 0) lista.push(id);
  }
  return lista.sort();
}

function novosPendentes() {
  return /^p/i.test(String(CONFIG.celularesNovos));
}

/**
 * Junta os registros numa linha por celular, guardando o que o professor escreveu (Ativo e
 * Observação). Celular novo entra como Ativo = Sim. No topo, quantos celulares usam o app.
 */
function refazerCelulares(p) {
  const ss = SpreadsheetApp.openById(p.CELULARES_ID);
  const aba = abaPorId(ss, p.ABA_CELULARES);
  const antes = {};
  const atual = aba.getDataRange().getValues();
  for (let r = LINHA_CAB_CELULARES; r < atual.length; r++) {
    const id = String(atual[r][0]).trim();
    if (id) antes[id] = { ativo: String(atual[r][1]).trim(), obs: String(atual[r][10] || '').trim() };
  }

  const reg = abaPorId(ss, p.ABA_REGISTROS).getDataRange().getValues();
  const cab = reg[0].map(String);
  const col = {};
  REGISTRO.forEach(([campo, titulo]) => { col[campo] = cab.indexOf(titulo); });
  const v = (l, campo) => col[campo] < 0 ? '' : String(l[col[campo]]).trim();
  const celulares = {};
  for (let r = 1; r < reg.length; r++) {
    const l = reg[r], id = v(l, 'celular');
    if (!id || !l[0]) continue;
    const quando = l[0] instanceof Date ? l[0] : new Date(l[0]);
    const c = celulares[id] = celulares[id] || { id, primeiro: quando, ultimo: quando, n: 0 };
    c.n++;
    if (quando < c.primeiro) c.primeiro = quando;
    if (quando >= c.ultimo) {
      c.ultimo = quando;
      ['modelo', 'android', 'versao', 'turma', 'dupla'].forEach(k => { c[k] = v(l, k); });
    }
  }
  Object.keys(antes).forEach(id => { if (!celulares[id]) celulares[id] = { id, n: 0 }; });   // linha sem registro: fica

  const lista = Object.keys(celulares).map(k => celulares[k])
    .sort((a, b) => (b.ultimo ? b.ultimo.getTime() : 0) - (a.ultimo ? a.ultimo.getTime() : 0));
  const agora = new Date();
  // o que o professor escolheu fica; celular novo entra como Sim ou Pendente (CONFIG.celularesNovos)
  const ativo = c => {
    const a = antes[c.id] ? antes[c.id].ativo : '';
    if (/^n/i.test(a)) return 'Não';
    if (/^s/i.test(a)) return 'Sim';
    if (/^p/i.test(a)) return 'Pendente';
    return novosPendentes() ? 'Pendente' : 'Sim';
  };
  const recentes = lista.filter(c => c.ultimo && agora - c.ultimo < 30 * 24 * 3600 * 1000).length;
  const desativados = lista.filter(c => ativo(c) === 'Não').length;
  const pendentes = lista.filter(c => ativo(c) === 'Pendente').length;
  const antigos = CONFIG.versaoMinima
    ? lista.filter(c => c.versao && compararVersoes(c.versao, CONFIG.versaoMinima) < 0).length : 0;

  const linhas = [
    ['Celulares com o Filósofos em Jogo'],
    [lista.length + (lista.length === 1 ? ' celular registrado' : ' celulares registrados') + ' · '
      + (lista.length - desativados - pendentes) + ' ativos · ' + desativados + ' desativados · '
      + pendentes + ' pendentes · ' + recentes + ' usaram o app nos últimos 30 dias'
      + (CONFIG.versaoMinima ? ' · ' + antigos + ' com versão abaixo da ' + CONFIG.versaoMinima + ' (param até atualizar)' : '')],
    ['Ativo: Sim = funciona; Não = na próxima atualização (com internet) o app apaga as questões e para; Pendente = '
      + 'esperando o professor (mude para Sim). Celular novo entra como '
      + (novosPendentes() ? 'Pendente' : 'Sim') + ' (CONFIG.celularesNovos = \'' + CONFIG.celularesNovos + '\').'],
    [''],
    CAB_CELULARES,
  ].concat(lista.map(c => [c.id, ativo(c), c.modelo || '', c.android || '', c.versao || '', c.turma || '',
    c.dupla || '', c.primeiro || '', c.ultimo || '', c.n, antes[c.id] ? antes[c.id].obs : '']));
  escreverTabela(aba, linhas);
  aba.getRange('A1').setFontSize(14);
  aba.getRange(LINHA_CAB_CELULARES, 1, 1, CAB_CELULARES.length).setFontWeight('bold').setBackground('#fff2cc');
  if (lista.length) {
    const faixa = aba.getRange(LINHA_CAB_CELULARES + 1, 2, lista.length, 1);
    faixa.setDataValidation(SpreadsheetApp.newDataValidation().requireValueInList(['Sim', 'Não', 'Pendente'], true).build());
    aba.setConditionalFormatRules([
      SpreadsheetApp.newConditionalFormatRule().whenTextEqualTo('Pendente').setBackground('#fff2cc').setRanges([faixa]).build(),
      SpreadsheetApp.newConditionalFormatRule().whenTextEqualTo('Não').setBackground('#f4cccc').setRanges([faixa]).build(),
      SpreadsheetApp.newConditionalFormatRule().whenTextEqualTo('Sim').setBackground('#d9ead3').setRanges([faixa]).build(),
    ]);
  }
  aba.setFrozenRows(LINHA_CAB_CELULARES);
  [300, 60, 170, 70, 100, 70, 60, 140, 140, 80, 260].forEach((w, i) => aba.setColumnWidth(i + 1, w));
}

// ------------------------------------------------------------------ atualizar a instalação

/**
 * Depois de colar uma versão nova do script: cria o que ainda falta na instalação (abas, formulários e
 * planilhas das partes novas), conserta exemplos que ficaram em Rascunho, confere os gatilhos e
 * reaplica a configuração. Pode executar quantas vezes quiser: o que já existe não é duplicado. Se o
 * Google cortar a execução por tempo (6 minutos), execute de novo: ela continua de onde parou.
 */
function atualizarInstalacao() {
  const p0 = PropertiesService.getScriptProperties().getProperties();
  if (!p0.GESTAO_ID) throw new Error('Ainda não instalado: execute "instalar".');
  const inicio = Date.now();
  const feito = [];
  const etapas = [
    ['aba Turmas', p => !p.ABA_TURMAS || !existeAba(p.GESTAO_ID, p.ABA_TURMAS), adicionarAbaTurmas],
    ['aba Trilhas', p => !p.ABA_TRILHAS || !existeAba(p.GESTAO_ID, p.ABA_TRILHAS), adicionarAbaTrilhas],
    ['ranking da escola', p => !p.RANKING_ID, adicionarRanking],
    ['Ágora (nível 2): formulário, abas e confrontos de exemplo', p => !p.FORM_C_ID, adicionarAgora],
    ['Labirinto dos Sofistas (nível 3): formulário, abas e argumentos de exemplo', p => !p.FORM_A_ID, adicionarLabirinto],
    ['planilha Celulares', p => !p.CELULARES_ID, adicionarCelulares],
    ['gatilhos (regras automáticas)', () => gatilhosQueFaltam().length > 0, criarGatilhosQueFaltam],
    ['exemplos que ficaram em Rascunho', () => true, consertarExemplos],
    ['configuração (turmas, trilhas, regras do CONFIG, celulares)', () => true, atualizarConfiguracao],
  ];
  for (const [nome, falta, fazer] of etapas) {
    if (!falta(PropertiesService.getScriptProperties().getProperties())) continue;
    if (Date.now() - inicio > 4.5 * 60 * 1000) {
      Logger.log('Parei para não estourar o tempo do Google. Feito até aqui: ' + (feito.join('; ') || 'nada')
        + '.\nExecute "atualizarInstalacao" de novo para continuar.');
      return;
    }
    fazer();
    feito.push(nome);
  }
  const p = PropertiesService.getScriptProperties().getProperties();
  const leia = SpreadsheetApp.openById(p.GESTAO_ID).getSheets().filter(s => s.getName() === 'Leia-me')[0];
  if (leia) escreverLeiaMe(leia);
  Logger.log('Instalação atualizada. Feito: ' + feito.join('; ') + '.\n'
    + 'Feche e abra a planilha de Gestão para ver o menu novo; no app, ⋮ › Atualizar agora.');
  mostrarLinks();
}

function existeAba(planilhaId, abaId) {
  return SpreadsheetApp.openById(planilhaId).getSheets().some(s => String(s.getSheetId()) === String(abaId));
}

/** Os gatilhos que a instalação precisa e que não estão no projeto: [função, tipo, planilha]. */
function gatilhosQueFaltam() {
  const p = PropertiesService.getScriptProperties().getProperties();
  const precisa = [['atualizar', 'ON_FORM_SUBMIT', p.GESTAO_ID], ['aoEditar', 'ON_EDIT', p.GESTAO_ID],
    ['aoAbrir', 'ON_OPEN', p.GESTAO_ID], ['atualizar', 'CLOCK', '']];
  if (p.CELULARES_ID) {
    precisa.push(['atualizarCelulares', 'ON_FORM_SUBMIT', p.CELULARES_ID], ['aoEditarCelulares', 'ON_EDIT', p.CELULARES_ID]);
  }
  const tem = ScriptApp.getProjectTriggers().map(t => t.getHandlerFunction() + '|' + String(t.getEventType())
    + '|' + (String(t.getEventType()) === 'CLOCK' ? '' : t.getTriggerSourceId()));
  return precisa.filter(([f, tipo, id]) => tem.indexOf(f + '|' + tipo + '|' + id) < 0);
}

function criarGatilhosQueFaltam() {
  gatilhosQueFaltam().forEach(([f, tipo, id]) => {
    const g = ScriptApp.newTrigger(f);
    if (tipo === 'CLOCK') g.timeBased().everyMinutes(10).create();
    else if (tipo === 'ON_FORM_SUBMIT') g.forSpreadsheet(id).onFormSubmit().create();
    else if (tipo === 'ON_EDIT') g.forSpreadsheet(id).onEdit().create();
    else g.forSpreadsheet(id).onOpen().create();
  });
}

/** Valida de novo os exemplos (questões, confrontos, argumentos) que ficaram em Rascunho. Não envia nada. */
function consertarExemplos() {
  const p = PropertiesService.getScriptProperties().getProperties();
  const g = SpreadsheetApp.openById(p.GESTAO_ID);
  [[p.ABA_QUESTOES, T.enunciado, MARCA_TESTE], [p.ABA_CONFRONTOS, TC.pergunta, MARCA_EXEMPLO_AGORA],
    [p.ABA_ARGUMENTOS, TL.argumento, MARCA_EXEMPLO_LABIRINTO]].forEach(([aba, chave, marca]) => {
    if (aba && existeAba(p.GESTAO_ID, aba)) validarExemplos(abaPorId(g, aba), chave, [], marca);
  });
}

// ------------------------------------------------------------------ respostas dos formulários

/**
 * Dá ID (Q0001, C0001…) e Status "Rascunho" às respostas novas. Cada célula é relida na hora de
 * gravar e só é escrita se continuar vazia: o professor ou outra função pode ter acabado de mexer.
 * Atualiza "dados" com o que ficou na planilha.
 */
function numerarRespostas(sh, dados, cId, cStatus, prefixo) {
  const re = new RegExp('^' + prefixo + '(\\d+)$');
  let maior = 0;
  for (let r = 1; r < dados.length; r++) {
    const m = String(dados[r][cId]).match(re);
    if (m) maior = Math.max(maior, Number(m[1]));
  }
  for (let r = 1; r < dados.length; r++) {
    const l = dados[r];
    if (l[0] === '' || l[0] === null) continue;   // linha sem carimbo de data/hora: não veio do formulário
    if (!String(l[cId]).trim()) {
      const cel = sh.getRange(r + 1, cId + 1);
      const agora = String(cel.getValue()).trim();
      if (agora) l[cId] = agora;
      else { l[cId] = prefixo + String(++maior).padStart(4, '0'); cel.setValue(l[cId]); }
    }
    if (!String(l[cStatus]).trim()) {
      const cel = sh.getRange(r + 1, cStatus + 1);
      const agora = String(cel.getValue()).trim();
      if (agora) l[cStatus] = agora;
      else { l[cStatus] = 'Rascunho'; cel.setValue('Rascunho'); }
    }
  }
}

/**
 * Espera as respostas de exemplo chegarem na aba e as marca como Validada (e a marca na Observação).
 * Marca segurando a trava do script, para nenhuma atualização em andamento gravar "Rascunho" por
 * cima, e conserta exemplos que ficaram em Rascunho numa execução anterior. Devolve quantas novas.
 */
function validarExemplos(sh, tituloChave, chaves, marca) {
  const faltam = {};
  chaves.forEach(k => { faltam[k] = true; });
  let marcadas = 0;
  for (let tentativa = 0; tentativa < 45; tentativa++) {
    if (tentativa > 0) Utilities.sleep(2000);
    SpreadsheetApp.flush();
    atualizar();   // dá ID e Status às linhas novas
    const trava = LockService.getScriptLock();
    trava.waitLock(60000);
    try {
      const v = sh.getDataRange().getValues();
      const cab = v[0].map(String);
      const cChave = cab.indexOf(tituloChave), cStatus = cab.indexOf('Status'), cObs = cab.indexOf('Observação do professor');
      for (let r = 1; r < v.length; r++) {
        const chave = String(v[r][cChave]).trim();
        if (!faltam[chave] && String(v[r][cObs]) !== marca) continue;
        const st = String(v[r][cStatus]).trim();
        if (st === '' || st === 'Rascunho') sh.getRange(r + 1, cStatus + 1).setValue('Validada');
        if (String(v[r][cObs]) !== marca) sh.getRange(r + 1, cObs + 1).setValue(marca);
        if (faltam[chave]) {
          delete faltam[chave];
          marcadas++;
        }
      }
      SpreadsheetApp.flush();
    } finally {
      trava.releaseLock();
    }
    if (!Object.keys(faltam).length) break;
  }
  atualizar();
  return marcadas;
}

// ------------------------------------------------------------------ gatilhos

function aoAbrir() {
  SpreadsheetApp.getUi().createMenu('Filósofos em Jogo')
    .addItem('Atualizar o banco agora', 'atualizarAgora')
    .addItem('Aplicar as turmas agora', 'aplicarTurmasAgora')
    .addItem('Aplicar as trilhas agora', 'aplicarTrilhasAgora')
    .addItem('Aplicar as cartas da Ágora agora', 'aplicarCartas')
    .addItem('Aplicar as falácias do Labirinto agora', 'aplicarFalacias')
    .addItem('Ver os links', 'mostrarLinksNaTela')
    .addSeparator()
    .addItem('Zerar a pontuação…', 'zerarPontuacao')
    .addItem('Zerar tudo (deixa só as questões de exemplo)…', 'zerarTudo')
    .addToUi();
}

function aoEditar(e) {
  const p = PropertiesService.getScriptProperties().getProperties();
  const aba = e && e.range ? String(e.range.getSheet().getSheetId()) : '';
  if (aba && aba === p.ABA_TURMAS) {
    aplicarTurmas();
    return;
  }
  if (aba && aba === p.ABA_TRILHAS) {
    aplicarTrilhas();
    return;
  }
  if (aba && aba === p.ABA_CARTAS) {
    aplicarCartas();
    return;
  }
  if (aba && aba === p.ABA_FALACIAS) {
    aplicarFalacias();
    return;
  }
  if (aba && [p.ABA_QUESTOES, p.ABA_CONFRONTOS, p.ABA_SINTESES, p.ABA_ARGUMENTOS].indexOf(aba) < 0) return;
  atualizar();
}

function aplicarTurmasAgora() {
  aplicarTurmas();
  const tt = turmasAtuais(PropertiesService.getScriptProperties().getProperties());
  SpreadsheetApp.getActive().toast(tt.turmas.join(', ') + ' · ' + tt.duplas + ' duplas', 'Turmas aplicadas');
}

function atualizarAgora() {
  atualizar();
  SpreadsheetApp.getActive().toast('Banco e resumos atualizados.', 'Filósofos em Jogo');
}

// ------------------------------------------------------------------ sincronização

/** Copia as questões validadas para a planilha pública e refaz progresso e resumos. */
function atualizar() {
  const trava = LockService.getScriptLock();
  if (!trava.tryLock(30000)) return;
  try {
    const p = PropertiesService.getScriptProperties().getProperties();
    if (!p.GESTAO_ID) return;
    const gestao = SpreadsheetApp.openById(p.GESTAO_ID);
    const publica = SpreadsheetApp.openById(p.PUBLICA_ID);
    const jogo = trilhasDoJogo(p);
    const banco = atualizarQuestoes(p, gestao, publica, jogo);
    atualizarResultados(p, gestao, publica, banco, jogo);
    atualizarAgoraPublica(p, gestao, publica);
    atualizarLabirintoPublica(p, gestao, publica);
  } finally {
    trava.releaseLock();
  }
}

function atualizarQuestoes(p, gestao, publica, jogo) {
  const noJogo = jogo.map(t => t.nome);
  const todas = Object.keys(JSON.parse(p.ITENS_CONCEITO || '{}'));
  const sh = abaPorId(gestao, p.ABA_QUESTOES);
  const dados = sh.getDataRange().getValues();
  const cab = dados[0].map(String);
  const col = nome => cab.indexOf(nome);
  const cId = col('ID'), cStatus = col('Status');
  if (cId < 0 || cStatus < 0) throw new Error('A aba Questões perdeu as colunas ID/Status.');

  numerarRespostas(sh, dados, cId, cStatus, 'Q');
  const banco = [];
  for (let r = 1; r < dados.length; r++) {
    const l = dados[r];
    if (l[0] === '' || l[0] === null) continue;   // linha sem carimbo de data/hora: não veio do formulário
    const id = String(l[cId]).trim(), st = String(l[cStatus]).trim();
    if (st === 'Validada') {
      const q = linhaDoBanco(l, col, id, todas);
      if (q && noJogo.indexOf(q[1]) >= 0) banco.push(q);   // trilha desativada: fica fora do app
    }
  }
  escreverTabela(abaPorId(publica, p.ABA_BANCO), [CAB_BANCO].concat(banco));
  return banco;
}

function linhaDoBanco(l, col, id, trilhas) {
  const v = titulo => { const i = col(titulo); return i < 0 ? '' : String(l[i]).trim(); };
  const trilha = v(T.trilha);
  let conceito = v(T.conceito(trilha));
  if (!conceito) trilhas.forEach(t => { conceito = conceito || v(T.conceito(t)); });
  const nivel = (v(T.nivel).match(/\d/) || ['1'])[0];
  const gabarito = v(T.gabarito).charAt(0).toUpperCase();
  if (!trilha || !v(T.enunciado) || LETRAS.indexOf(gabarito) < 0) return null;
  const autor = 'Dupla ' + v(T.dupla) + (v(T.turma) ? ' · ' + v(T.turma) : '');
  return [id, trilha, conceito, nivel, autor, v(T.enunciado)]
    .concat(LETRAS.map(x => v(T.alternativa(x))))
    .concat([gabarito])
    .concat(LETRAS.map(x => v(T.comentario(x))))
    .concat([v(T.pista), v(T.missao)]);
}

function atualizarResultados(p, gestao, publica, banco, jogo) {
  const sh = abaPorId(gestao, p.ABA_RESULTADOS);
  const dados = sh.getDataRange().getValues();
  const cab = dados[0].map(String);
  const titulo = {};
  RESULTADOS.forEach(([campo, t]) => { titulo[campo] = cab.indexOf(t); });
  const v = (l, campo) => titulo[campo] < 0 ? '' : String(l[titulo[campo]]).trim();
  const n = (l, campo) => Number(v(l, campo)) || 0;

  const progresso = {}, duplas = {}, conceitos = {}, questoes = {};
  for (let r = 1; r < dados.length; r++) {
    const l = dados[r];
    if (v(l, 'codigo') !== p.CODIGO) continue;   // envio que não veio do app desta turma
    const turma = v(l, 'turma'), dupla = v(l, 'dupla'), trilha = v(l, 'trilha');
    const quando = l[0];

    const kp = [turma, dupla, trilha].join('|');
    progresso[kp] = Math.max(progresso[kp] || 0, n(l, 'pontos_trilha'));

    const kd = turma + '|' + dupla;
    const d = duplas[kd] = duplas[kd] || { turma, dupla, sessoes: 0, acertos: 0, nova: 0, erros: 0, pontos: 0, trilhas: {}, ultima: '' };
    d.sessoes++;
    d.acertos += n(l, 'acertos');
    d.nova += n(l, 'acertos_nova');
    d.erros += n(l, 'erros');
    d.pontos += n(l, 'pontos_sessao');
    d.respondidas = (d.respondidas || 0) + v(l, 'respondidas').split(/\s+/).filter(String).length;
    if (v(l, 'patente')) d.trilhas[trilha] = v(l, 'patente') + ' (' + n(l, 'pontos_trilha') + ')';
    if (quando) d.ultima = quando;

    v(l, 'conceitos').split(';').forEach(parte => {
      const m = parte.trim().match(/^(.*)=(\d+)\/(\d+)$/);
      if (!m) return;
      const kc = [turma, trilha, m[1].trim()].join('|');
      const c = conceitos[kc] = conceitos[kc] || [0, 0];
      c[0] += Number(m[2]);
      c[1] += Number(m[3]);
    });
    v(l, 'respondidas').split(/\s+/).filter(String).forEach(id => {
      questoes[id] = questoes[id] || [0, 0];
      questoes[id][0]++;
    });
    v(l, 'erradas').split(/\s+/).filter(String).forEach(id => {
      questoes[id] = questoes[id] || [0, 0];
      questoes[id][1]++;
    });
  }

  const prog = [['turma', 'dupla', 'trilha', 'pontos']];
  Object.keys(progresso).sort().forEach(k => prog.push(k.split('|').concat([progresso[k]])));
  escreverTabela(abaPorId(publica, p.ABA_PROGRESSO), prog);

  const nomes = jogo.map(t => t.nome);
  const resD = [['Turma', 'Dupla', 'Sessões', 'Acertos de primeira', 'Acertos na nova tentativa', 'Erros', 'Pontos ganhos']
    .concat(nomes.map(t => 'Patente em ' + t)).concat(['Última sessão'])];
  Object.keys(duplas).sort(ordemNatural).forEach(k => {
    const d = duplas[k];
    resD.push([d.turma, d.dupla, d.sessoes, d.acertos, d.nova, d.erros, d.pontos]
      .concat(nomes.map(t => d.trilhas[t] || '')).concat([d.ultima]));
  });
  escreverTabela(abaPorId(gestao, p.ABA_RES_DUPLAS), resD);

  const resC = [['Turma', 'Trilha', 'Conceito', 'Acertos de primeira', 'Respondidas', '% de acerto']];
  Object.keys(conceitos).sort().forEach(k => {
    const c = conceitos[k];
    resC.push(k.split('|').concat([c[0], c[1], c[1] ? Math.round(100 * c[0] / c[1]) + '%' : '']));
  });
  escreverTabela(abaPorId(gestao, p.ABA_RES_CONCEITOS), resC);

  const porId = {};
  banco.forEach(q => { porId[q[0]] = q; });
  const linhasQ = Object.keys(questoes).map(id => {
    const q = porId[id] || [id, '', '', '', '', '(não está mais no banco)'];
    const c = questoes[id];
    return [id, q[1], q[2], q[4], c[0], c[1], c[0] ? Math.round(100 * c[1] / c[0]) : 0, q[5]];
  }).sort((a, b) => b[6] - a[6] || b[4] - a[4]);
  const resQ = [['ID', 'Trilha', 'Conceito', 'Autor', 'Vezes respondida', 'Erros de primeira', '% de erro', 'Enunciado']]
    .concat(linhasQ.map(l => l.slice(0, 6).concat([l[6] + '%', l[7]])));
  escreverTabela(abaPorId(gestao, p.ABA_RES_QUESTOES), resQ);

  atualizarRanking(p, progresso, duplas, nomes);
}

// ------------------------------------------------------------------ ranking da escola

/** As cores do app (azul-noite e laranja), com linhas claras para ler bem na tela e no projetor. */
const CORES = {
  noite: '#141A33', cabecalho: '#273160', texto: '#F2F4FF', suave: '#A3ABD1', laranja: '#F7A928',
  escuro: '#1E2648', linha: '#F4F6FC', branco: '#FFFFFF', borda: '#D5DAEA',
  ouro: '#FFF1C2', prata: '#E9ECF3', bronze: '#F8E1CC',
};
const MEDALHAS = ['🥇', '🥈', '🥉'];
const NOMES_INSIGNIAS = ['Ponto de interrogação', 'Lanterna de Diógenes', 'Tocha', 'Coroa de louros', 'Coruja de Minerva', 'Ágora', 'Labirinto dos Sofistas', 'Escola de Atenas'];
/** se o Google não aceitar a imagem na célula, a coluna mostra estes símbolos */
const EMOJIS_INSIGNIAS = ['❓', '🏮', '🔥', '🌿', '🦉', '🏛️', '🌀', '🪶'];
// INSIGNIAS_PNG: gerado por ferramentas/insignias/gerar.py (não edite à mão)
const INSIGNIAS_PNG = [
  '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',   // curioso
  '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',   // aprendiz
  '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',   // avancado
  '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',   // mestre
  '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',   // coruja
  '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',   // agora
  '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',   // labirinto
  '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',   // escola
];
// FIM INSIGNIAS_PNG

/** Planilha "Ranking da escola", com as abas Duplas e Turmas. Devolve as propriedades a guardar. */
function criarRanking(pasta) {
  const ss = SpreadsheetApp.create('Filósofos em Jogo — Ranking da escola');
  const duplas = ss.getSheets()[0].setName('Duplas');
  const turmas = ss.insertSheet('Turmas');
  DriveApp.getFileById(ss.getId()).moveTo(pasta);
  return {
    RANKING_ID: ss.getId(),
    ABA_RANK_DUPLAS: String(duplas.getSheetId()),
    ABA_RANK_TURMAS: String(turmas.getSheetId()),
  };
}

/** Para quem instalou antes do ranking: cria a planilha na mesma pasta e já preenche. */
function adicionarRanking() {
  const props = PropertiesService.getScriptProperties();
  const p = props.getProperties();
  if (!p.GESTAO_ID) throw new Error('Ainda não instalado: execute "instalar".');
  if (p.RANKING_ID) {
    Logger.log('O ranking já existe: ' + SpreadsheetApp.openById(p.RANKING_ID).getUrl());
    return;
  }
  const pasta = DriveApp.getFileById(p.GESTAO_ID).getParents().next();
  props.setProperties(criarRanking(pasta));
  const leia = SpreadsheetApp.openById(p.GESTAO_ID).getSheets().filter(s => s.getName() === 'Leia-me')[0];
  if (leia) escreverLeiaMe(leia);
  atualizar();
  Logger.log('Ranking criado: ' + links().ranking);
}

/** Refaz o ranking. Um problema aqui (planilha apagada, por exemplo) não pode parar o banco do app. */
function atualizarRanking(p, progresso, duplas, nomes) {
  if (!p.RANKING_ID) return;
  try {
    const ss = SpreadsheetApp.openById(p.RANKING_ID);
    const lista = rankingDasDuplas(progresso, duplas, nomes);
    escreverRankingDuplas(abaPorId(ss, p.ABA_RANK_DUPLAS), lista, nomes);
    escreverRankingTurmas(abaPorId(ss, p.ABA_RANK_TURMAS), lista);
  } catch (e) {
    Logger.log('Ranking não atualizado: ' + e);
  }
}

/** Pontos de cada dupla = soma dos pontos nas trilhas do jogo (os mesmos que o app mostra). */
function rankingDasDuplas(progresso, duplas, nomes) {
  const mestre = CONFIG.patentes[CONFIG.patentes.length - 1][1];
  const lista = Object.keys(duplas).map(k => {
    const d = duplas[k];
    const porTrilha = nomes.map(t => progresso[[d.turma, d.dupla, t].join('|')] || 0);
    const total = porTrilha.reduce((a, b) => a + b, 0);
    // a insígnia máxima do app: Mestre em todas as trilhas do jogo
    const coruja = nomes.length > 0 && porTrilha.every(x => x >= mestre);
    const melhor = Math.max.apply(null, porTrilha.concat([0]));
    return {
      turma: d.turma, dupla: d.dupla, total, porTrilha, sessoes: d.sessoes,
      insignia: coruja ? 4 : insigniaDe(melhor),
      titulo: coruja ? '🦉 Coruja de Minerva' : patenteDe(Math.max.apply(null, porTrilha.concat([0]))),
      acerto: d.respondidas ? Math.min(1, Math.round(100 * d.acertos / d.respondidas) / 100) : '',
    };
  });
  lista.sort((a, b) => b.total - a.total || ordemNatural(a.turma, b.turma) || ordemNatural(a.dupla, b.dupla));
  lista.forEach((x, i) => { x.posicao = i > 0 && x.total === lista[i - 1].total ? lista[i - 1].posicao : i + 1; });
  return lista;
}

/** Como no app (Insignia.java): uma por patente, a última é sempre a dos louros; -1 sem patente. */
function insigniaDe(pontos) {
  let i = -1;
  CONFIG.patentes.forEach(([, minimo], k) => { if (pontos >= minimo) i = k; });
  if (i < 0) return -1;
  return i === CONFIG.patentes.length - 1 ? 3 : Math.min(i, 2);
}

function patenteDe(pontos) {
  let nome = '';
  CONFIG.patentes.forEach(([n, minimo]) => { if (pontos >= minimo) nome = n; });
  return nome;
}

function posicao(n) {
  return (n <= 3 ? MEDALHAS[n - 1] + '  ' : '') + n + 'º';
}

function escreverRankingDuplas(sh, lista, nomes) {
  const cab = ['Posição', 'Turma', 'Dupla', 'Insígnia', 'Título', 'Pontos'].concat(nomes)
    .concat(['Sessões', 'Acertos de primeira']);
  const linhas = lista.map(x => [posicao(x.posicao), x.turma, 'Dupla ' + x.dupla, '', x.titulo, x.total]
    .concat(x.porTrilha.map(n => n || '—')).concat([x.sessoes, x.acerto]));
  const fundo = lista.map(x => x.posicao <= 3 ? [CORES.ouro, CORES.prata, CORES.bronze][x.posicao - 1] : null);
  escreverRanking(sh, '🏆  Ranking da escola', lista.length + ' dupla' + (lista.length === 1 ? '' : 's') + ' no jogo',
    cab, linhas, fundo, {
      larguras: [96, 80, 92, 76, 150, 86].concat(nomes.map(() => 104)).concat([78, 132]),
      destaque: 6, porcento: cab.length, altura: 46,
    });
  porInsignias(sh, lista, 4);
}

/** A insígnia de cada dupla como imagem na célula; se o Google recusar a imagem, um símbolo parecido. */
function porInsignias(sh, lista, coluna) {
  try {
    if (!INSIGNIAS_PNG.length) throw new Error('INSIGNIAS_PNG vazio');
    const imagens = INSIGNIAS_PNG.map((png, i) => SpreadsheetApp.newCellImage()
      .setSourceUrl('data:image/png;base64,' + png)
      .setAltTextTitle(NOMES_INSIGNIAS[i]).build());
    lista.forEach((x, r) => { if (x.insignia >= 0) sh.getRange(4 + r, coluna).setValue(imagens[x.insignia]); });
    SpreadsheetApp.flush();   // um erro do Google ao gravar a imagem aparece aqui, ainda dentro do try
  } catch (e) {
    Logger.log('Insígnias como imagem não entraram no ranking (' + e + '); usando símbolos.');
    lista.forEach((x, r) => {
      if (x.insignia >= 0) sh.getRange(4 + r, coluna).setValue(EMOJIS_INSIGNIAS[x.insignia]).setFontSize(20);
    });
  }
}

/** Turmas pela soma dos pontos das suas duplas; a média ajuda a comparar turmas de tamanhos diferentes. */
function escreverRankingTurmas(sh, lista) {
  const turmas = {};
  lista.forEach(x => {
    const t = turmas[x.turma] = turmas[x.turma] || { turma: x.turma, total: 0, duplas: 0, melhor: x };
    t.total += x.total;
    t.duplas++;
  });
  const ord = Object.keys(turmas).map(k => turmas[k])
    .sort((a, b) => b.total - a.total || ordemNatural(a.turma, b.turma));
  ord.forEach((t, i) => { t.posicao = i > 0 && t.total === ord[i - 1].total ? ord[i - 1].posicao : i + 1; });
  const cab = ['Posição', 'Turma', 'Pontos da turma', 'Duplas que jogaram', 'Média por dupla', 'Melhor dupla'];
  const linhas = ord.map(t => [posicao(t.posicao), t.turma, t.total, t.duplas, Math.round(t.total / t.duplas),
    'Dupla ' + t.melhor.dupla + ' (' + t.melhor.total + ' pts)']);
  const fundo = ord.map(t => t.posicao <= 3 ? [CORES.ouro, CORES.prata, CORES.bronze][t.posicao - 1] : null);
  escreverRanking(sh, '🏆  Ranking das turmas', ord.length + ' turma' + (ord.length === 1 ? '' : 's') + ' no jogo',
    cab, linhas, fundo, { larguras: [96, 80, 130, 150, 130, 180], destaque: 3 });
}

/**
 * Título, subtítulo com a hora, cabeçalho e linhas (pódio colorido, as outras listradas).
 * op.destaque: coluna (1 = A) dos pontos, em negrito; op.porcento: coluna mostrada como %.
 */
function escreverRanking(sh, titulo, resumo, cab, linhas, fundo, op) {
  const cols = cab.length;
  const quando = Utilities.formatDate(new Date(), Session.getScriptTimeZone(), "dd/MM/yyyy 'às' HH:mm");
  const corpo = linhas.length ? linhas : [['Nenhuma sessão registrada ainda.'].concat(cab.slice(1).map(() => ''))];
  const total = 3 + corpo.length;

  sh.clear();
  sh.getRange(1, 1, sh.getMaxRows(), sh.getMaxColumns()).breakApart();
  if (sh.getMaxRows() < total) sh.insertRowsAfter(sh.getMaxRows(), total - sh.getMaxRows());
  if (sh.getMaxColumns() < cols) sh.insertColumnsAfter(sh.getMaxColumns(), cols - sh.getMaxColumns());
  sh.setHiddenGridlines(true);

  const topo = [[titulo].concat(cab.slice(1).map(() => '')),
    ['Filósofos em Jogo · ' + resumo + ' · atualizado em ' + quando].concat(cab.slice(1).map(() => ''))];
  sh.getRange(1, 1, 2, cols).setValues(topo).setBackground(CORES.noite).setFontFamily('Montserrat');
  sh.getRange(1, 1, 1, cols).merge().setFontSize(20).setFontWeight('bold').setFontColor(CORES.laranja)
    .setVerticalAlignment('middle');
  sh.getRange(2, 1, 1, cols).merge().setFontSize(10).setFontColor(CORES.suave).setVerticalAlignment('top');
  sh.setRowHeight(1, 52);
  sh.setRowHeight(2, 28);

  sh.getRange(3, 1, 1, cols).setValues([cab]).setBackground(CORES.cabecalho).setFontColor(CORES.texto)
    .setFontWeight('bold').setFontFamily('Montserrat').setFontSize(10)
    .setHorizontalAlignment('center').setVerticalAlignment('middle').setWrap(true);
  sh.setRowHeight(3, 40);

  const r = sh.getRange(4, 1, corpo.length, cols);
  r.setValues(corpo).setFontFamily('Montserrat').setFontSize(11).setFontColor(CORES.escuro)
    .setVerticalAlignment('middle').setHorizontalAlignment('center')
    .setBackgrounds(corpo.map((_, i) => cab.map(() => fundo[i] || (i % 2 ? CORES.linha : CORES.branco))))
    .setBorder(null, null, true, null, null, true, CORES.borda, SpreadsheetApp.BorderStyle.SOLID);
  sh.setRowHeights(4, corpo.length, op.altura || 32);
  if (!linhas.length) {
    sh.getRange(4, 1, 1, cols).merge().setFontColor(CORES.suave).setFontStyle('italic');
  } else {
    sh.getRange(4, 1, corpo.length, 1).setFontWeight('bold').setHorizontalAlignment('left');
    sh.getRange(4, op.destaque, corpo.length, 1).setFontWeight('bold').setFontSize(13);
    fundo.forEach((f, i) => { if (f) sh.getRange(4 + i, 1, 1, cols).setFontWeight('bold'); });
    if (op.porcento) sh.getRange(4, op.porcento, corpo.length, 1).setNumberFormat('0%');
  }

  op.larguras.forEach((w, i) => sh.setColumnWidth(i + 1, w));
  sh.setFrozenRows(3);
  // tira as linhas e colunas que sobram, para a planilha terminar junto com o ranking
  if (sh.getMaxRows() > total + 1) sh.deleteRows(total + 2, sh.getMaxRows() - total - 1);
  if (sh.getMaxColumns() > cols) sh.deleteColumns(cols + 1, sh.getMaxColumns() - cols);
}

// ------------------------------------------------------------------ utilidades

function abaPorId(ss, id) {
  const sh = ss.getSheets().filter(s => String(s.getSheetId()) === String(id))[0];
  if (!sh) throw new Error('Não achei a aba ' + id + ' em ' + ss.getName() + ' (foi apagada?).');
  return sh;
}

/** Substitui todo o conteúdo da aba pela tabela (texto puro: nada vira fórmula). */
function escreverTabela(sh, linhas) {
  sh.clearContents();
  if (!linhas.length) return;
  const cols = Math.max.apply(null, linhas.map(l => l.length));
  const tabela = linhas.map(l => {
    const c = l.map(texto);
    while (c.length < cols) c.push('');
    return c;
  });
  if (sh.getMaxRows() < tabela.length) sh.insertRowsAfter(sh.getMaxRows(), tabela.length - sh.getMaxRows());
  if (sh.getMaxColumns() < cols) sh.insertColumnsAfter(sh.getMaxColumns(), cols - sh.getMaxColumns());
  sh.getRange(1, 1, tabela.length, cols).setValues(tabela);
  sh.getRange(1, 1, 1, cols).setFontWeight('bold');
}

function texto(v) {
  if (v instanceof Date) return Utilities.formatDate(v, Session.getScriptTimeZone(), 'dd/MM/yyyy HH:mm');
  const s = v === null || v === undefined ? '' : String(v);
  // começar com = + - @ faria a planilha tentar calcular; o apóstrofo guarda como texto
  return /^[=+\-@]/.test(s) ? "'" + s : s;
}

function numeros(n) {
  const l = [];
  for (let i = 1; i <= n; i++) l.push(String(i));
  return l;
}

function ordemNatural(a, b) {
  return a.localeCompare(b, 'pt', { numeric: true });
}

function links() {
  const p = PropertiesService.getScriptProperties().getProperties();
  if (!p.GESTAO_ID) return null;
  const fq = FormApp.openById(p.FORM_Q_ID);
  return {
    publica: SpreadsheetApp.openById(p.PUBLICA_ID).getUrl(),
    gestao: SpreadsheetApp.openById(p.GESTAO_ID).getUrl(),
    formAlunos: fq.getPublishedUrl(),
    formEditar: fq.getEditUrl(),
    formResultados: FormApp.openById(p.FORM_R_ID).getEditUrl(),
    ranking: p.RANKING_ID ? SpreadsheetApp.openById(p.RANKING_ID).getUrl() : '',
    formConfrontos: p.FORM_C_ID ? FormApp.openById(p.FORM_C_ID).getPublishedUrl() : '',
    formArgumentos: p.FORM_A_ID ? FormApp.openById(p.FORM_A_ID).getPublishedUrl() : '',
    celulares: p.CELULARES_ID ? SpreadsheetApp.openById(p.CELULARES_ID).getUrl() : '',
  };
}

function mostrarLinks() {
  const l = links();
  if (!l) { Logger.log('Ainda não instalado.'); return; }
  Logger.log('\n'
    + 'PLANILHA PÚBLICA (vai no app):   ' + l.publica + '\n'
    + 'Planilha de gestão (só sua):     ' + l.gestao + '\n'
    + 'Formulário para os alunos:       ' + l.formAlunos + '\n'
    + 'Editar o formulário de questões: ' + l.formEditar + '\n'
    + 'Formulário de resultados:        ' + l.formResultados + '\n'
    + 'Ranking da escola:               ' + (l.ranking || '(execute "adicionarRanking")') + '\n'
    + 'Ágora, criar confronto (alunos): ' + (l.formConfrontos || '(execute "adicionarAgora")') + '\n'
    + 'Labirinto, criar argumento:      ' + (l.formArgumentos || '(execute "adicionarLabirinto")') + '\n'
    + 'Celulares (só sua):              ' + (l.celulares || '(execute "adicionarCelulares")'));
}

function mostrarLinksNaTela() {
  const l = links();
  SpreadsheetApp.getUi().alert('Links do Filósofos em Jogo',
    'Planilha pública (vai no app):\n' + l.publica + '\n\nFormulário para os alunos:\n' + l.formAlunos,
    SpreadsheetApp.getUi().ButtonSet.OK);
}

function escreverLeiaMe(sh) {
  const l = links();
  const linhas = [
    ['Filósofos em Jogo — planilha de gestão (só o professor)'],
    [''],
    ['Planilha pública, que vai no app (Configurar planilha):', l.publica],
    ['Formulário para os alunos criarem questões:', l.formAlunos],
    ['Editar o formulário de questões:', l.formEditar],
    ['Formulário de resultados (o app preenche sozinho):', l.formResultados],
    ['Ranking da escola (atualiza sozinho; compartilhe se quiser):', l.ranking || 'execute "adicionarRanking" no script'],
    [''],
    ['Como validar uma questão'],
    ['1.', 'As questões chegam na aba "Questões" com Status "Rascunho" e um ID (Q0001, Q0002…).'],
    ['2.', 'Para a revisão por pares, mude para "Em revisão" e anote a dupla revisora em "Revisado por".'],
    ['3.', 'Corrija o texto direto na célula, se precisar. A correção vale para o jogo.'],
    ['4.', 'Mude o Status para "Validada": em até 1 minuto a questão entra no banco público e no app.'],
    ['5.', 'Para tirar do jogo, mude para "Rejeitada" (ou de volta para "Rascunho").'],
    [''],
    ['Cuidados'],
    ['-', 'Não ordene nem apague colunas da aba "Questões" ou da aba "Resultados": use filtros.'],
    ['-', 'As abas "Resumo…" e a planilha pública são reescritas pelo script: não edite à mão.'],
    ['-', 'Turmas e número de duplas: edite a aba "Turmas"; o formulário e o app se atualizam sozinhos.'],
    ['-', 'Trilhas e conceitos: edite a aba "Trilhas" (Ativa = Sim/Não); nunca apague uma trilha, desative.'],
    ['-', 'Menu Filósofos em Jogo › Zerar a pontuação / Zerar tudo: pedem confirmação; "tudo" guarda uma cópia antes.'],
    ['-', 'Menu Filósofos em Jogo › Atualizar o banco agora: força a atualização.'],
    ['-', 'A planilha pública pode ser lida por quem tiver o link (inclui os gabaritos das questões validadas).'],
    [''],
    ['Ágora (nível 2)'],
    ['Formulário para os alunos criarem confrontos:', l.formConfrontos || 'execute "adicionarAgora" no script'],
    ['-', 'Os confrontos chegam na aba "Confrontos" e são validados como as questões (Status "Validada").'],
    ['-', 'As cartas (filósofo e tese) ficam na aba "Cartas" (Ativa = Sim/Não); as sínteses do empate, na aba "Sínteses".'],
    [''],
    ['Labirinto dos Sofistas (nível 3)'],
    ['Formulário para os alunos criarem argumentos falaciosos:', l.formArgumentos || 'execute "adicionarLabirinto" no script'],
    ['-', 'Os argumentos chegam na aba "Argumentos" e são validados como as questões (Status "Validada").'],
    ['-', 'As falácias (nome, definição, categoria) ficam na aba "Falácias" (Ativa = Sim/Não).'],
    ['-', 'Liberado depois de ' + CONFIG.duelosNivel3 + ' duelos concluídos na Ágora (ou para todos: CONFIG.labirintoLivre).'],
    [''],
    ['Celulares'],
    ['Planilha dos celulares que usam o app (só sua):', l.celulares || 'execute "adicionarCelulares" no script'],
    ['-', 'Cada celular se registra sozinho quando o app se atualiza com internet; no topo, quantos usam o app.'],
    ['-', 'Ativo = Não: na próxima atualização o app daquele celular apaga as questões e para. Sim: volta, com os pontos.'],
    ['-', 'Celular novo entra como ' + (novosPendentes() ? 'Pendente (só funciona depois do seu Sim)' : 'Sim (funciona na hora)')
      + ': mude CONFIG.celularesNovos para \'liberado\' ou \'pendente\' e execute atualizarConfiguracao.'],
  ];
  escreverTabela(sh, linhas);
  sh.getRange('A1').setFontSize(14);
  // títulos das seções em negrito (procurados pelo texto, para não depender da posição)
  const titulos = ['Como validar uma questão', 'Cuidados', 'Ágora (nível 2)', 'Labirinto dos Sofistas (nível 3)', 'Celulares'];
  linhas.forEach((l, i) => { if (titulos.indexOf(l[0]) >= 0) sh.getRange(i + 1, 1).setFontWeight('bold'); });
  sh.setColumnWidth(1, 420);
  sh.setColumnWidth(2, 640);
}
