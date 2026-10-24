#!/usr/bin/env node
/*
 * Roda planilha/FilosofosEmJogo.gs contra uma imitação do Google (Sheets, Forms, Drive) e grava
 * as abas públicas Config, Banco e Progresso como o Google exportaria em CSV.
 * Serve para conferir, sem conta Google, que o que o script escreve é o que o app lê:
 *
 *   node ferramentas/simular-planilha.js app/src/test/resources/simulado
 *   ./gradlew --offline testDebugUnitTest      (o PlanilhaSimuladaTest lê esses arquivos)
 */
'use strict';
const fs = require('fs');
const path = require('path');
const vm = require('vm');

const raiz = path.join(__dirname, '..');
const destino = path.resolve(process.argv[2] || path.join(raiz, 'app/src/test/resources/simulado'));

// ------------------------------------------------------------------ imitação do Google

let proximoId = 1;
const planilhas = {}, formularios = {};

function letraParaColuna(a1) {
  const m = a1.match(/^([A-Z]+)(\d+)$/);
  let c = 0;
  for (const ch of m[1]) c = c * 26 + (ch.charCodeAt(0) - 64);
  return [Number(m[2]), c];
}

class Faixa {
  constructor(aba, r, c, nr, nc) { Object.assign(this, { aba, r, c, nr, nc }); }
  setValues(v) {
    if (v.length !== this.nr || v.some(l => l.length !== this.nc)) throw new Error('setValues: tamanho errado');
    if (this.r + this.nr - 1 > this.aba.maxRows || this.c + this.nc - 1 > this.aba.maxCols) throw new Error('fora da planilha');
    v.forEach((l, i) => l.forEach((x, j) => this.aba.pôr(this.r + i, this.c + j, x)));
    return this;
  }
  setValue(x) { this.aba.pôr(this.r, this.c, x); return this; }
  getValue() { return this.aba.pegar(this.r, this.c); }
  setFontWeight() { return this; }
  setFontSize() { return this; }
  setBackground() { return this; }
  setDataValidation() { return this; }
  // formatação do ranking: não muda os valores
  setFontColor() { return this; }
  setFontFamily() { return this; }
  setFontStyle() { return this; }
  setHorizontalAlignment() { return this; }
  setVerticalAlignment() { return this; }
  setWrap() { return this; }
  setBackgrounds(m) {
    if (m.length !== this.nr || m.some(l => l.length !== this.nc)) throw new Error('setBackgrounds: tamanho errado');
    return this;
  }
  setBorder() { return this; }
  setNumberFormat() { return this; }
  merge() { return this; }
  breakApart() { return this; }
  getValues() {
    const out = [];
    for (let i = 0; i < this.nr; i++) {
      const l = [];
      for (let j = 0; j < this.nc; j++) l.push(this.aba.pegar(this.r + i, this.c + j));
      out.push(l);
    }
    return out;
  }
}

class Aba {
  constructor(planilha, nome, id) {
    Object.assign(this, { planilha, nome, id, celulas: {}, maxRows: 1000, maxCols: 26, formUrl: null });
  }
  pôr(r, c, x) { this.celulas[r + ',' + c] = x; }
  pegar(r, c) { const v = this.celulas[r + ',' + c]; return v === undefined ? '' : v; }
  getLastRow() { let m = 0; for (const k in this.celulas) if (this.celulas[k] !== '') m = Math.max(m, Number(k.split(',')[0])); return m; }
  getLastColumn() { let m = 0; for (const k in this.celulas) if (this.celulas[k] !== '') m = Math.max(m, Number(k.split(',')[1])); return m; }
  getDataRange() { return new Faixa(this, 1, 1, Math.max(1, this.getLastRow()), Math.max(1, this.getLastColumn())); }
  getRange(a, b, c, d) {
    if (typeof a === 'string') { const [r, col] = letraParaColuna(a); return new Faixa(this, r, col, 1, 1); }
    return new Faixa(this, a, b, c || 1, d || 1);
  }
  setName(n) { this.nome = n; return this; }
  getName() { return this.nome; }
  getSheetId() { return this.id; }
  getMaxRows() { return this.maxRows; }
  getMaxColumns() { return this.maxCols; }
  insertRowsAfter(_, n) { this.maxRows += n; }
  insertColumnsAfter(_, n) { this.maxCols += n; }
  clearContents() { this.celulas = {}; }
  clear() { this.celulas = {}; }
  setHiddenGridlines() {}
  setRowHeight() {}
  setRowHeights() {}
  /** apaga as linhas (ou colunas) e sobe (ou puxa) as de depois, como no Google */
  apagar(eixo, de, n) {
    const novas = {};
    for (const [k, v] of Object.entries(this.celulas)) {
      const rc = k.split(',').map(Number);
      if (rc[eixo] >= de && rc[eixo] < de + n) continue;
      if (rc[eixo] >= de + n) rc[eixo] -= n;
      novas[rc.join(',')] = v;
    }
    this.celulas = novas;
  }
  deleteRows(r, n) {
    if (r < 1 || r + n - 1 > this.maxRows || n >= this.maxRows) throw new Error('deleteRows fora da planilha');
    this.apagar(0, r, n);
    this.maxRows -= n;
  }
  deleteColumns(c, n) {
    if (c < 1 || c + n - 1 > this.maxCols || n >= this.maxCols) throw new Error('deleteColumns fora da planilha');
    this.apagar(1, c, n);
    this.maxCols -= n;
  }
  setConditionalFormatRules() {}
  setFrozenRows() {}
  setColumnWidth() {}
  getFormUrl() { return this.formUrl; }
  copyTo(planilha) {
    const a = planilha.insertSheet('Cópia de ' + this.nome);
    Object.assign(a, { celulas: Object.assign({}, this.celulas), maxRows: this.maxRows, maxCols: this.maxCols });
    return a;
  }
  /** o que "Arquivo › Fazer download › CSV" (ou export?format=csv) devolveria */
  csv() {
    const linhas = this.getDataRange().getValues();
    return linhas.map(l => l.map(v => {
      let s = String(v);
      if (s.startsWith("'")) s = s.slice(1);   // o apóstrofo do texto não sai no export
      return /[",\r\n]/.test(s) ? '"' + s.replace(/"/g, '""') + '"' : s;
    }).join(',')).join('\r\n');
  }
}

class Planilha {
  constructor(nome) {
    this.id = 'PLANILHA' + (proximoId++) + 'xxxxxxxxxxxxxxxxxxxxxxxx';
    this.nome = nome;
    this.proximaAba = 0;
    this.abas = [new Aba(this, 'Página1', this.proximaAba++)];
    this.proximaAba = 1000 + proximoId * 7;
    planilhas[this.id] = this;
  }
  getId() { return this.id; }
  getName() { return this.nome; }
  getUrl() { return 'https://docs.google.com/spreadsheets/d/' + this.id + '/edit'; }
  getSheets() { return this.abas.slice(); }
  insertSheet(nome) { const a = new Aba(this, nome, this.proximaAba++); this.abas.push(a); return a; }
  deleteSheet(a) { this.abas = this.abas.filter(x => x !== a); }
  toast() {}
}

const ItemType = { LIST: 'LIST', MULTIPLE_CHOICE: 'MULTIPLE_CHOICE', PARAGRAPH_TEXT: 'PARAGRAPH_TEXT', TEXT: 'TEXT', PAGE_BREAK: 'PAGE_BREAK' };

class Item {
  constructor(form, tipo) { Object.assign(this, { form, tipo, id: 500000 + (proximoId++), titulo: '', escolhas: [] }); }
  setTitle(t) {
    if (this.form.novoTitulo === this) {
      const aba = this.form.aba, cab = aba.getDataRange().getValues()[0];
      aba.pôr(1, cab.length + 1, t);
      this.form.novoTitulo = null;
    }
    this.titulo = t;
    return this;
  }
  getTitle() { return this.titulo; }
  getId() { return this.id; }
  getType() { return this.tipo; }
  setRequired() { return this; }
  setHelpText() { return this; }
  setChoiceValues(v) { this.escolhas = v.slice(); return this; }
  getChoices() { return this.escolhas.map(v => ({ getValue: () => v })); }
  createChoice(v, pagina) { return { v, pagina }; }
  setChoices(c) { this.escolhas = c.map(x => x.v); this.navegacao = c; return this; }
  setGoToPage(p) { this.vaiPara = p; return this; }
  getIndex() { return this.form.itens.indexOf(this); }
  asPageBreakItem() { if (this.tipo !== ItemType.PAGE_BREAK) throw new Error('não é quebra de página'); return this; }
  asListItem() { return this; }
  asMultipleChoiceItem() { return this; }
  asParagraphTextItem() { return this; }
  asTextItem() { return this; }
  createResponse(v) {
    if ((this.tipo === ItemType.LIST || this.tipo === ItemType.MULTIPLE_CHOICE) && this.escolhas.indexOf(v) < 0) {
      throw new Error('valor fora da lista: ' + v);
    }
    return { item: this, v };
  }
}

class Formulario {
  constructor(titulo) {
    this.id = 'FORM' + (proximoId++);
    this.titulo = titulo;
    this.itens = [];
    formularios[this.id] = this;
  }
  getId() { return this.id; }
  getTitle() { return this.titulo; }
  getPublishedUrl() { return 'https://docs.google.com/forms/d/e/1FAIpQL' + this.id + '/viewform'; }
  getEditUrl() { return 'https://docs.google.com/forms/d/' + this.id + '/edit'; }
  novo(tipo) {
    const i = new Item(this, tipo);
    this.itens.push(i);
    // como no Google: pergunta nova num formulário já ligado ganha coluna no fim da aba de respostas
    if (this.aba && tipo !== ItemType.PAGE_BREAK) {
      const cab = this.aba.getDataRange().getValues()[0];
      if (this.aba.maxCols <= cab.length) this.aba.maxCols = cab.length + 1;
      this.novoTitulo = i;
    }
    return i;
  }
  moveItem(de, para) { const [i] = this.itens.splice(de, 1); this.itens.splice(para, 0, i); return i; }
  deleteAllResponses() { this.respostasApagadas = true; return this; }
  addListItem() { return this.novo(ItemType.LIST); }
  addMultipleChoiceItem() { return this.novo(ItemType.MULTIPLE_CHOICE); }
  addParagraphTextItem() { return this.novo(ItemType.PARAGRAPH_TEXT); }
  addTextItem() { return this.novo(ItemType.TEXT); }
  addPageBreakItem() { return this.novo(ItemType.PAGE_BREAK); }
  getItems(tipo) { return this.itens.filter(i => !tipo || i.tipo === tipo); }
  getItemById(id) { return this.itens.filter(i => i.id === id)[0]; }
  setDestination(_, planilhaId) {
    const p = planilhas[planilhaId];
    const aba = p.insertSheet('Respostas ao formulário ' + p.abas.length);
    const cab = ['Carimbo de data/hora'].concat(this.itens.filter(i => i.tipo !== ItemType.PAGE_BREAK).map(i => i.titulo));
    aba.maxCols = cab.length;   // como no Google: só as colunas do formulário
    aba.getRange(1, 1, 1, cab.length).setValues([cab]);
    aba.formUrl = this.getPublishedUrl();
    this.aba = aba;
    return this;
  }
  createResponse() {
    const respostas = [];
    const f = this;
    return {
      withItemResponse(r) { respostas.push(r); return this; },
      submit() {
        const campos = {};
        respostas.forEach(r => { campos['entry.' + r.item.id] = r.v; });
        f.responder(campos, new Date('2026-10-21T13:00:00Z'));
      },
      toPrefilledUrl() {
        return f.getPublishedUrl() + '?usp=pp_url&' + respostas.map(r => 'entry.' + r.item.id + '=' + encodeURIComponent(r.v)).join('&');
      },
    };
  }
  /** imita alguém (ou o app) enviando o formulário: entry.NNN → valor */
  responder(campos, quando) {
    const cab = this.aba.getDataRange().getValues()[0];
    const linha = cab.map(() => '');
    linha[0] = quando;
    for (const [entrada, valor] of Object.entries(campos)) {
      const item = this.itens.filter(i => 'entry.' + i.id === entrada)[0];
      if (!item) throw new Error('campo desconhecido no formulário ' + this.titulo + ': ' + entrada);
      linha[cab.indexOf(item.titulo)] = valor;
    }
    const r = this.aba.getLastRow() + 1;
    this.aba.getRange(r, 1, 1, linha.length).setValues([linha]);
  }
  setDescription() { return this; }
  setCollectEmail() { return this; }
  setLimitOneResponsePerUser() { return this; }
  setAllowResponseEdits() { return this; }
  setAcceptingResponses() { return this; }
  setRequireLogin() { throw new Error('só em contas institucionais'); }
  setPublished() { return this; }
  setShowLinkToRespondAgain() { return this; }
  setProgressBar() { return this; }
  setConfirmationMessage() { return this; }
}

const propriedades = {};
const encadeado = () => new Proxy({}, { get: (_, k) => (k === 'build' ? () => ({}) : () => encadeado()) });
const gatilhos = [];
let respostaUi = { botao: 'OK', texto: '' };
let uuids = 0;

const google = {
  SpreadsheetApp: {
    create: n => new Planilha(n),
    openById: id => planilhas[id],
    flush() {},
    newDataValidation: encadeado,
    newConditionalFormatRule: encadeado,
    newCellImage: () => ({ setSourceUrl: u => ({ setAltTextTitle: t => ({ build: () => ({ imagem: t, u }) }) }) }),
    // quem "clica" nos diálogos é a variável respostaUi (o simulador confirma ou cancela)
    getUi: () => ({
      createMenu: encadeado,
      alert: () => respostaUi.botao,
      prompt: () => ({ getSelectedButton: () => respostaUi.botao, getResponseText: () => respostaUi.texto }),
      ButtonSet: { YES_NO: 'YES_NO', OK_CANCEL: 'OK_CANCEL', OK: 'OK' },
      Button: { YES: 'YES', NO: 'NO', OK: 'OK', CANCEL: 'CANCEL' },
    }),
    BorderStyle: { SOLID: 'SOLID' },
    getActive: () => ({ toast() {} }),
  },
  FormApp: {
    create: t => new Formulario(t),
    openById: id => formularios[id],
    DestinationType: { SPREADSHEET: 'SPREADSHEET' },
    ItemType,
  },
  DriveApp: {
    createFolder: () => ({}),
    getFileById: () => ({ setSharing() {}, moveTo() {}, getParents: () => ({ next: () => ({}) }) }),
    Access: { ANYONE_WITH_LINK: 'ANYONE_WITH_LINK' },
    Permission: { VIEW: 'VIEW' },
  },
  PropertiesService: {
    getScriptProperties: () => ({
      getProperty: k => (k in propriedades ? propriedades[k] : null),
      getProperties: () => Object.assign({}, propriedades),
      setProperties: o => Object.keys(o).forEach(k => { propriedades[k] = String(o[k]); }),
      setProperty: (k, v) => { propriedades[k] = String(v); },
    }),
  },
  ScriptApp: {
    getProjectTriggers: () => gatilhos.slice(),
    deleteTrigger: t => { const i = gatilhos.indexOf(t); if (i >= 0) gatilhos.splice(i, 1); },
    newTrigger: nome => {
      const g = { nome, tipo: '', fonte: '' };
      Object.assign(g, { getHandlerFunction: () => g.nome, getEventType: () => g.tipo, getTriggerSourceId: () => g.fonte });
      const tipos = { onFormSubmit: 'ON_FORM_SUBMIT', onEdit: 'ON_EDIT', onOpen: 'ON_OPEN', timeBased: 'CLOCK' };
      const cadeia = new Proxy({}, { get: (_, k) => (k === 'create' ? () => { gatilhos.push(g); return g; }
        : k === 'forSpreadsheet' ? id => { g.fonte = id; return cadeia; }
          : (...args) => { if (tipos[k]) g.tipo = tipos[k]; return cadeia; }) });
      return cadeia;
    },
  },
  LockService: { getScriptLock: () => ({ tryLock: () => true, waitLock() {}, releaseLock() {} }) },
  Utilities: {
    getUuid: () => (uuids++).toString(16).padStart(8, '0') + '-5678-90ef-1234-567890abcdef',
    sleep() {},
    formatDate: d => d.toISOString().slice(0, 16).replace('T', ' '),
  },
  Session: { getScriptTimeZone: () => 'America/Sao_Paulo' },
  Logger: { log: s => console.log(s) },
};

// ------------------------------------------------------------------ roda o script

const codigo = fs.readFileSync(path.join(raiz, 'planilha/FilosofosEmJogo.gs'), 'utf8');
const ctx = vm.createContext(Object.assign({ console }, google));
vm.runInContext(codigo + '\n;this.CONFIG = CONFIG; this.T = T; this.TC = TC; this.TL = TL;', ctx);
ctx.instalar();

const p = propriedades;
const fq = formularios[p.FORM_Q_ID], fr = formularios[p.FORM_R_ID];
const gestao = planilhas[p.GESTAO_ID], publica = planilhas[p.PUBLICA_ID];
const camposQ = JSON.parse(p.CAMPOS_Q), camposR = JSON.parse(p.CAMPOS_R);
const porTitulo = t => 'entry.' + fq.itens.filter(i => i.titulo === t)[0].id;
const T = ctx.T;

// duas questões de alunos: uma validada (com texto que começa com "-" e "="), outra em rascunho
function questao(trilha, conceito, enunciado, gabarito) {
  const c = {};
  c[camposQ.turma] = '3º A';
  c[camposQ.dupla] = '5';
  c[camposQ.trilha] = trilha;
  c[camposQ['conceito:' + trilha]] = conceito;
  c[porTitulo(T.nivel)] = '2 — médio';
  c[porTitulo(T.enunciado)] = enunciado;
  ['A', 'B', 'C', 'D'].forEach(l => {
    c[porTitulo(T.alternativa(l))] = (l === 'C' ? '= ' : '') + 'Alternativa ' + l + ', com "aspas"';
    c[porTitulo(T.comentario(l))] = '- comentário ' + l + '\n- segunda linha';
  });
  c[porTitulo(T.gabarito)] = gabarito;
  c[porTitulo(T.pista)] = 'Pista de ' + conceito;
  c[porTitulo(T.missao)] = 'Missão de ' + conceito;
  c[porTitulo(T.ia)] = 'Não';
  return c;
}
fq.responder(questao('Kant', 'Autonomia', 'Enunciado da dupla 5,\ncom quebra de linha.', 'C'), new Date('2026-10-21T10:00:00Z'));
fq.responder(questao('Marx', 'Ideologia', 'Questão ainda em rascunho.', 'A'), new Date('2026-10-21T10:05:00Z'));
ctx.atualizar();

// o professor valida a primeira
const abaQ = gestao.abas.filter(a => String(a.id) === p.ABA_QUESTOES)[0];
const cabQ = abaQ.getDataRange().getValues()[0];
if (abaQ.pegar(2, cabQ.indexOf('ID') + 1) !== 'Q0001' || abaQ.pegar(3, cabQ.indexOf('Status') + 1) !== 'Rascunho') {
  throw new Error('ID/Status não foram preenchidos');
}
abaQ.pôr(2, cabQ.indexOf('Status') + 1, 'Validada');

// o app envia dois resultados (com os campos que a Config publica) e alguém envia um sem código
function resultado(cod, pontosTrilha) {
  const v = { codigo: cod, turma: '3º A', dupla: '5', trilha: 'Kant', acertos: '4', acertos_nova: '1', erros: '2',
    pontos_sessao: '230', pontos_trilha: String(pontosTrilha), patente: 'Aprendiz',
    conceitos: 'Autonomia=1/2; Imperativo categórico=3/3', respondidas: 'Q0001 EX01', erradas: 'Q0001', versao: '1.0.0' };
  const c = {};
  Object.keys(v).forEach(k => { c[camposR[k]] = v[k]; });
  return c;
}
fr.responder(resultado(p.CODIGO, 230), new Date('2026-10-21T11:00:00Z'));
fr.responder(resultado(p.CODIGO, 460), new Date('2026-10-21T12:00:00Z'));
fr.responder(resultado('falso', 9999), new Date('2026-10-21T12:30:00Z'));
ctx.atualizar();

// aba Turmas: o professor acrescenta "3º C" (com espaços a mais e uma repetida) e muda para 25 duplas
const abaT = gestao.abas.filter(a => String(a.id) === p.ABA_TURMAS)[0];
if (!abaT || abaT.nome !== 'Turmas') throw new Error('instalar não criou a aba Turmas');
abaT.pôr(8, 1, '  3º   C ');
abaT.pôr(9, 1, '3º a');
abaT.pôr(2, 2, '25');
ctx.aoEditar({ range: { getSheet: () => abaT } });
const itemTurma = fq.getItemById(Number(p.ITEM_TURMA));
if (itemTurma.escolhas.join('|') !== '1º A|1º B|2º A|2º B|3º A|3º B|3º C') throw new Error('formulário: ' + itemTurma.escolhas);
if (fq.getItemById(Number(p.ITEM_DUPLA)).escolhas.length !== 25) throw new Error('duplas não mudaram');

// quem instalou antes da aba Turmas: sem a aba, adicionarAbaTurmas cria com o que está no formulário
gestao.abas = gestao.abas.filter(a => a !== abaT);
delete propriedades.ABA_TURMAS;
ctx.adicionarAbaTurmas();
const abaT2 = gestao.abas.filter(a => String(a.id) === propriedades.ABA_TURMAS)[0];
if (!abaT2 || abaT2.pegar(8, 1) !== '3º C' || String(abaT2.pegar(2, 2)) !== '25') throw new Error('adicionarAbaTurmas não copiou o formulário');
ctx.adicionarAbaTurmas();   // de novo: não deve duplicar
if (gestao.abas.filter(a => a.nome === 'Turmas').length !== 1) throw new Error('aba Turmas duplicada');

// questões de teste da trilha Kant: entram pelo formulário e já validadas
ctx.adicionarQuestoesDeTeste();
const qTeste = abaQ.getDataRange().getValues().filter(l => l[cabQ.indexOf('Observação do professor')] === 'Questão de teste (pode rejeitar)');
if (qTeste.length !== 24 || qTeste.some(l => l[cabQ.indexOf('Status')] !== 'Validada')) throw new Error('questões de teste: ' + qTeste.length);
ctx.adicionarQuestoesDeTeste();   // de novo: não repete
if (abaQ.getDataRange().getValues().filter(l => l[cabQ.indexOf('Observação do professor')] === 'Questão de teste (pode rejeitar)').length !== 24) {
  throw new Error('questões de exemplo repetidas');
}

// ranking: a dupla 5 do 3º A tem 460 pontos em Kant; uma segunda dupla com menos pontos fica em 2º
fr.responder(Object.assign(resultado(p.CODIGO, 120), { [camposR.turma]: '2º B', [camposR.dupla]: '1', [camposR.trilha]: 'Rousseau' }),
  new Date('2026-10-21T13:00:00Z'));
ctx.atualizar();
const ranking = planilhas[p.RANKING_ID];
const rd = ranking.abas.filter(a => String(a.id) === p.ABA_RANK_DUPLAS)[0].getDataRange().getValues();
const rt = ranking.abas.filter(a => String(a.id) === p.ABA_RANK_TURMAS)[0].getDataRange().getValues();
console.log('\nRanking das duplas:\n' + rd.map(l => l.map(x => x && x.imagem ? '[' + x.imagem + ']' : x).join(' | ')).join('\n'));
console.log('\nRanking das turmas:\n' + rt.map(l => l.join(' | ')).join('\n'));
if (rd[3][1] !== '3º A' || rd[3][5] !== 460 || rd[4][1] !== '2º B' || rd[4][5] !== 120) throw new Error('ranking das duplas errado');
if (!/^🥇/.test(rd[3][0]) || !/^🥈/.test(rd[4][0])) throw new Error('medalhas');
if (rd[3][3].imagem !== 'Tocha' || rd[4][3].imagem !== 'Ponto de interrogação') throw new Error('insígnias no ranking: ' + JSON.stringify([rd[3][3].imagem, rd[4][3].imagem]));

// quem instalou sem o ranking: adicionarRanking cria e preenche; de novo, não duplica
delete propriedades.RANKING_ID;
ctx.adicionarRanking();
const ranking2 = planilhas[propriedades.RANKING_ID];
if (!ranking2 || ranking2 === ranking) throw new Error('adicionarRanking não criou a planilha');
if (ranking2.abas.filter(a => String(a.id) === propriedades.ABA_RANK_DUPLAS)[0].pegar(4, 6) !== 460) throw new Error('ranking novo vazio');
const qtd = Object.keys(planilhas).length;
ctx.adicionarRanking();
if (Object.keys(planilhas).length !== qtd) throw new Error('ranking duplicado');

// ------------------------------------------------------------------ aba Trilhas
const abaTr = gestao.abas.filter(a => String(a.id) === propriedades.ABA_TRILHAS)[0];
if (!abaTr || abaTr.nome !== 'Trilhas') throw new Error('instalar não criou a aba Trilhas');
const editarTrilhas = () => ctx.aoEditar({ range: { getSheet: () => abaTr } });
const configAgora = () => ctx.trilhasDoJogo(propriedades).map(t => t.nome).join(',');
const linhaDaTrilha = nome => abaTr.getDataRange().getValues().findIndex(l => l[0] === nome) + 1;
let fim = 0;
abaTr.getDataRange().getValues().forEach((l, i) => { if (l[3] !== '') fim = i + 1; });

// trilha nova sendo preparada (Ativa vazia): ainda fora do formulário e do app
[['Sartre', 'Existencialismo', '', 'Liberdade', 'Estamos condenados a ser livres.'],
  ['', '', '', 'Má-fé', 'Fingir para si mesmo que não é livre.'],
  ['', '', '', 'Angústia', 'A consciência da própria liberdade.']]
  .forEach((l, i) => l.forEach((x, j) => abaTr.pôr(fim + 1 + i, j + 1, x)));
editarTrilhas();
if (configAgora() !== 'Kant,Rousseau,Marx,Byung-Chul Han') throw new Error('trilha em preparo entrou: ' + configAgora());
if (fq.itens.some(i => i.titulo === 'Sartre')) throw new Error('seção criada antes de ativar');

// ativada: ganha seção antes de "A questão", entra na pergunta Trilha e na Config
abaTr.pôr(fim + 1, 3, 'Sim');
editarTrilhas();
if (configAgora() !== 'Kant,Rousseau,Marx,Byung-Chul Han,Sartre') throw new Error('Sartre não entrou: ' + configAgora());
const pgSartre = fq.itens.filter(i => i.titulo === 'Sartre')[0];
const pgQuestao = fq.itens.filter(i => i.titulo === 'A questão')[0];
if (pgSartre.getIndex() !== pgQuestao.getIndex() - 2 || fq.itens[pgSartre.getIndex() + 1].titulo !== T.conceito('Sartre')) {
  throw new Error('seção do Sartre fora do lugar');
}
if (pgSartre.vaiPara !== pgQuestao) throw new Error('a seção anterior não pula para "A questão"');
const perguntaTrilha = fq.itens.filter(i => i.titulo === T.trilha)[0];
if (perguntaTrilha.navegacao.filter(c => c.v === 'Sartre')[0].pagina !== pgSartre) throw new Error('escolha Sartre não leva à seção');
if (fq.getItemById(pgSartre.getIndex() >= 0 && fq.itens[pgSartre.getIndex() + 1].id).escolhas.join('|') !== 'Liberdade|Má-fé|Angústia') {
  throw new Error('conceitos do Sartre');
}

// uma questão de Sartre pelo formulário, validada
Object.assign(camposQ, JSON.parse(propriedades.CAMPOS_Q));
fq.responder(questao('Sartre', 'Má-fé', 'Questão sobre Sartre.', 'B'), new Date('2026-10-21T14:00:00Z'));
ctx.atualizar();
const linhaSartre = abaQ.getDataRange().getValues().findIndex(l => l[cabQ.indexOf(T.enunciado)] === 'Questão sobre Sartre.') + 1;
abaQ.pôr(linhaSartre, cabQ.indexOf('Status') + 1, 'Validada');
ctx.atualizar();
const noBanco = () => publica.abas.filter(a => String(a.id) === propriedades.ABA_BANCO)[0].getDataRange().getValues().map(l => l[1]);
if (noBanco().indexOf('Sartre') < 0) throw new Error('questão do Sartre fora do banco');

// desativar tira do formulário, da Config e do banco; reativar devolve (sem seção nova)
abaTr.pôr(fim + 1, 3, 'Não');
editarTrilhas();
if (noBanco().indexOf('Sartre') >= 0 || perguntaTrilha.escolhas.indexOf('Sartre') >= 0) throw new Error('Sartre desativado continua');
abaTr.pôr(fim + 1, 3, 'Sim');
editarTrilhas();
if (noBanco().indexOf('Sartre') < 0 || fq.itens.filter(i => i.titulo === 'Sartre').length !== 1) throw new Error('reativar Sartre');

// Marx desativado: é assim que a Config fica para os testes do app
abaTr.pôr(linhaDaTrilha('Marx'), 3, 'Não');
editarTrilhas();
if (configAgora() !== 'Kant,Rousseau,Byung-Chul Han,Sartre') throw new Error('Marx não saiu: ' + configAgora());
console.log('Trilhas no jogo: ' + configAgora().replace(/,/g, ', '));

// ------------------------------------------------------------------ disputa: atualizar com dados velhos
// (foi o que deixou questões de exemplo em Rascunho: uma atualização que leu a planilha antes de a
// questão ser validada gravava "Rascunho" por cima)
{
  const dados = abaQ.getDataRange().getValues();
  const cId = cabQ.indexOf('ID'), cSt = cabQ.indexOf('Status');
  const r = dados.length - 1;
  dados[r][cSt] = '';                        // a atualização leu a linha ainda sem Status…
  abaQ.pôr(r + 1, cSt + 1, 'Validada');      // …e enquanto isso a questão foi validada
  ctx.numerarRespostas(abaQ, dados, cId, cSt, 'Q');
  if (abaQ.pegar(r + 1, cSt + 1) !== 'Validada') throw new Error('numerarRespostas gravou Rascunho por cima de Validada');
  // um exemplo que ficou em Rascunho numa execução anterior volta a Validada
  const linhaEx = abaQ.getDataRange().getValues().findIndex(l => l[cabQ.indexOf('Observação do professor')] === 'Questão de teste (pode rejeitar)') + 1;
  abaQ.pôr(linhaEx, cSt + 1, 'Rascunho');
  ctx.adicionarQuestoesDeTeste();
  if (abaQ.pegar(linhaEx, cSt + 1) !== 'Validada') throw new Error('o exemplo em Rascunho não foi consertado');
}

// ------------------------------------------------------------------ Ágora pela planilha
const abaPub = id => publica.abas.filter(a => String(a.id) === String(id))[0];
const fc = formularios[propriedades.FORM_C_ID];
if (!fc) throw new Error('instalar não criou o formulário de confrontos');
const linhasPub = id => abaPub(id).getDataRange().getValues().length - 1;
if (linhasPub(propriedades.ABA_PUB_CARTAS) !== 6 || linhasPub(propriedades.ABA_PUB_CONFRONTOS) !== 12
    || linhasPub(propriedades.ABA_PUB_SINTESES) !== 9) {
  throw new Error('Ágora pública: ' + [linhasPub(propriedades.ABA_PUB_CARTAS), linhasPub(propriedades.ABA_PUB_CONFRONTOS), linhasPub(propriedades.ABA_PUB_SINTESES)]);
}
const cfgCsv = abaPub(0).getDataRange().getValues();
['cartas_gid', 'confrontos_gid', 'sinteses_gid', 'form_confrontos'].forEach(k => {
  if (!cfgCsv.some(l => l[0] === k)) throw new Error('Config sem ' + k);
});

// um confronto escrito por uma dupla (com síntese), primeiro em Rascunho, depois validado
const camposC = JSON.parse(propriedades.CAMPOS_C);
const porTituloC = t => 'entry.' + fc.itens.filter(i => i.titulo === t)[0].id;
const TC = ctx.TC;
const novo = {};
novo[camposC.turma] = '3º A';
novo[camposC.dupla] = '5';
novo[camposC.de] = 'Immanuel Kant';
novo[camposC.para] = 'John Locke';
novo[porTituloC(TC.pergunta)] = 'Kant enfrenta Locke. Qual objeção Kant faria?';
novo[porTituloC(TC.certa)] = 'Nem todo conhecimento deriva da experiência.';
[1, 2, 3].forEach(n => { novo[porTituloC(TC.errada(n))] = 'Errada ' + n; });
novo[porTituloC(TC.explicacao)] = 'Explicação da dupla 5.';
novo[porTituloC(TC.sintese)] = 'Síntese da dupla 5.';
novo[porTituloC(TC.ia)] = 'Não';
fc.responder(novo, new Date('2026-10-22T10:00:00Z'));
ctx.atualizar();
const abaC = gestao.abas.filter(a => String(a.id) === propriedades.ABA_CONFRONTOS)[0];
const cabC = abaC.getDataRange().getValues()[0];
const linhaC = abaC.getDataRange().getValues().findIndex(l => l[cabC.indexOf(TC.pergunta)] === 'Kant enfrenta Locke. Qual objeção Kant faria?') + 1;
if (abaC.pegar(linhaC, cabC.indexOf('Status') + 1) !== 'Rascunho' || abaC.pegar(linhaC, cabC.indexOf('ID') + 1) !== 'C0013') {
  throw new Error('confronto novo: ' + abaC.pegar(linhaC, cabC.indexOf('ID') + 1) + ' ' + abaC.pegar(linhaC, cabC.indexOf('Status') + 1));
}
if (linhasPub(propriedades.ABA_PUB_CONFRONTOS) !== 12) throw new Error('rascunho foi para o app');
abaC.pôr(linhaC, cabC.indexOf('Status') + 1, 'Validada');
ctx.aoEditar({ range: { getSheet: () => abaC } });
if (linhasPub(propriedades.ABA_PUB_CONFRONTOS) !== 13 || linhasPub(propriedades.ABA_PUB_SINTESES) !== 10) throw new Error('confronto validado não chegou');
const ultimo = abaPub(propriedades.ABA_PUB_CONFRONTOS).getDataRange().getValues()[13];
if (ultimo[0] !== 'immanuel-kant' || ultimo[1] !== 'john-locke' || ultimo[9] !== 'Dupla 5 · 3º A') throw new Error('confronto público: ' + ultimo);

// carta desativada: sai das listas do formulário e da Ágora, com os confrontos dela; reativar devolve
const abaCartas = gestao.abas.filter(a => String(a.id) === propriedades.ABA_CARTAS)[0];
const linhaHume = abaCartas.getDataRange().getValues().findIndex(l => l[0] === 'David Hume') + 1;
abaCartas.pôr(linhaHume, 8, 'Não');
ctx.aoEditar({ range: { getSheet: () => abaCartas } });
const listaDe = fc.itens.filter(i => i.titulo === TC.de)[0];
if (listaDe.escolhas.indexOf('David Hume') >= 0 || linhasPub(propriedades.ABA_PUB_CARTAS) !== 5) throw new Error('Hume desativado continua');
if (abaPub(propriedades.ABA_PUB_CONFRONTOS).getDataRange().getValues().some(l => l[0] === 'david-hume' || l[1] === 'david-hume')) {
  throw new Error('confronto com carta desativada foi para o app');
}
abaCartas.pôr(linhaHume, 8, 'Sim');
ctx.aoEditar({ range: { getSheet: () => abaCartas } });
if (linhasPub(propriedades.ABA_PUB_CARTAS) !== 6 || linhasPub(propriedades.ABA_PUB_CONFRONTOS) !== 13) throw new Error('reativar Hume');
ctx.adicionarConfrontosDeExemplo();   // de novo: não repete
if (abaC.getDataRange().getValues().length - 1 !== 13) throw new Error('confrontos de exemplo repetidos');
console.log('Ágora pela planilha: 6 cartas, 13 confrontos (12 de exemplo + 1 de dupla), 10 sínteses');

// ------------------------------------------------------------------ Labirinto dos Sofistas pela planilha
const fa = formularios[propriedades.FORM_A_ID];
if (!fa) throw new Error('instalar não criou o formulário de argumentos');
if (linhasPub(propriedades.ABA_PUB_FALACIAS) !== 24 || linhasPub(propriedades.ABA_PUB_ARGUMENTOS) !== 48) {
  throw new Error('Labirinto público: ' + [linhasPub(propriedades.ABA_PUB_FALACIAS), linhasPub(propriedades.ABA_PUB_ARGUMENTOS)]);
}
['falacias_gid', 'argumentos_gid', 'form_argumentos', 'duelos_nivel3', 'labirinto_livre'].forEach(k => {
  if (!abaPub(0).getDataRange().getValues().some(l => l[0] === k)) throw new Error('Config sem ' + k);
});
const camposA = JSON.parse(propriedades.CAMPOS_A);
const porTituloA = t => 'entry.' + fa.itens.filter(i => i.titulo === t)[0].id;
const TL = ctx.TL;
const arg = {};
arg[camposA.turma] = '3º A';
arg[camposA.dupla] = '5';
arg[camposA.falacia] = 'Apelo ao povo';
arg[porTituloA(TL.argumento)] = 'Todo mundo no grupo da sala acha isso, então é verdade.';
arg[porTituloA(TL.explicacao)] = 'Muita gente acreditar não torna verdade.';
arg[porTituloA(TL.ia)] = 'Não';
fa.responder(arg, new Date('2026-10-22T11:00:00Z'));
ctx.atualizar();
const abaA = gestao.abas.filter(a => String(a.id) === propriedades.ABA_ARGUMENTOS)[0];
const cabA = abaA.getDataRange().getValues()[0];
const linhaA = abaA.getDataRange().getValues().findIndex(l => l[cabA.indexOf(TL.argumento)] === 'Todo mundo no grupo da sala acha isso, então é verdade.') + 1;
if (abaA.pegar(linhaA, cabA.indexOf('ID') + 1) !== 'A0049' || abaA.pegar(linhaA, cabA.indexOf('Status') + 1) !== 'Rascunho') throw new Error('argumento novo');
abaA.pôr(linhaA, cabA.indexOf('Status') + 1, 'Validada');
ctx.aoEditar({ range: { getSheet: () => abaA } });
const ultimoA = abaPub(propriedades.ABA_PUB_ARGUMENTOS).getDataRange().getValues()[49];
if (linhasPub(propriedades.ABA_PUB_ARGUMENTOS) !== 49 || ultimoA[0] !== 'apelo-ao-povo' || ultimoA[4] !== 'Dupla 5 · 3º A') throw new Error('argumento validado: ' + ultimoA);
// falácia desativada sai da lista do formulário, do app e leva junto os argumentos dela
const abaF = gestao.abas.filter(a => String(a.id) === propriedades.ABA_FALACIAS)[0];
const linhaF = abaF.getDataRange().getValues().findIndex(l => l[0] === 'Meio-termo') + 1;
abaF.pôr(linhaF, 5, 'Não');
ctx.aoEditar({ range: { getSheet: () => abaF } });
if (fa.itens.filter(i => i.titulo === TL.falacia)[0].escolhas.indexOf('Meio-termo') >= 0 || linhasPub(propriedades.ABA_PUB_FALACIAS) !== 23
    || linhasPub(propriedades.ABA_PUB_ARGUMENTOS) !== 47) throw new Error('Meio-termo desativado continua');
abaF.pôr(linhaF, 5, 'Sim');
ctx.aoEditar({ range: { getSheet: () => abaF } });
ctx.adicionarArgumentosDeExemplo();   // de novo: não repete
if (abaA.getDataRange().getValues().length - 1 !== 49) throw new Error('argumentos de exemplo repetidos');
console.log('Labirinto pela planilha: 24 falácias, 49 argumentos (48 de exemplo + 1 de dupla)');

// ------------------------------------------------------------------ planilha Celulares
const cel = planilhas[propriedades.CELULARES_ID];
const fcel = formularios[propriedades.FORM_CEL_ID];
if (!cel || !fcel) throw new Error('instalar não criou a planilha Celulares');
const camposCel = JSON.parse(propriedades.CAMPOS_CEL);
const registrar = (id, quando, extra) => {
  const c = {};
  const v = Object.assign({ celular: id, modelo: 'samsung SM-G780G', android: '13', versao: '1.4.0', turma: '2º A',
    dupla: '1', estado: 'ativo' }, extra || {});
  Object.keys(v).forEach(k => { c[camposCel[k]] = v[k]; });
  fcel.responder(c, new Date(quando));
  ctx.atualizarCelulares();
};
registrar('aaa111', '2026-10-22T10:00:00Z');
registrar('bbb222', '2026-10-22T10:05:00Z', { modelo: 'motorola moto g(5s) plus', android: '8.1.0', turma: '3º B' });
registrar('aaa111', '2026-10-22T11:00:00Z', { versao: '1.4.1' });
const abaCel = cel.abas.filter(a => String(a.id) === propriedades.ABA_CELULARES)[0];
const linhasCel = () => abaCel.getDataRange().getValues();
if (!/^2 celulares registrados · 2 ativos · 0 desativados/.test(linhasCel()[1][0])) throw new Error('resumo: ' + linhasCel()[1][0]);
const lAaa = () => linhasCel().findIndex(l => l[0] === 'aaa111') + 1;
if (abaCel.pegar(lAaa(), 5) !== '1.4.1' || String(abaCel.pegar(lAaa(), 10)) !== '2' || abaCel.pegar(lAaa(), 2) !== 'Sim') throw new Error('linha do aaa111');
const bloqueados = () => abaPub(0).getDataRange().getValues().filter(l => l[0] === 'bloqueado').map(l => l[1]);
if (bloqueados().length) throw new Error('ninguém deveria estar bloqueado');
if (!abaPub(0).getDataRange().getValues().some(l => l[0] === 'form_registro' && /formResponse$/.test(l[1]))) throw new Error('Config sem form_registro');
// o professor desativa o aaa111 (e anota algo): a Config ganha "bloqueado"; um registro novo não desfaz
abaCel.pôr(lAaa(), 2, 'Não');
abaCel.pôr(lAaa(), 11, 'celular emprestado');
ctx.aoEditarCelulares();
if (bloqueados().join() !== 'aaa111') throw new Error('bloqueado: ' + bloqueados());
registrar('aaa111', '2026-10-22T12:00:00Z', { estado: 'desativado' });
if (abaCel.pegar(lAaa(), 2) !== 'Não' || abaCel.pegar(lAaa(), 11) !== 'celular emprestado' || bloqueados().join() !== 'aaa111') {
  throw new Error('o registro desfez o Não do professor');
}
if (!/1 desativados/.test(linhasCel()[1][0])) throw new Error('resumo depois de desativar');
abaCel.pôr(lAaa(), 2, 'Sim');
ctx.aoEditarCelulares();
if (bloqueados().length) throw new Error('reativar');
// modo pendente: celular novo entra como Pendente; a Config publica os liberados
ctx.CONFIG.celularesNovos = 'pendente';
registrar('ccc333', '2026-10-22T12:30:00Z', { estado: 'pendente' });
const lCcc = linhasCel().findIndex(l => l[0] === 'ccc333') + 1;
if (abaCel.pegar(lCcc, 2) !== 'Pendente' || abaCel.pegar(lAaa(), 2) !== 'Sim') throw new Error('modo pendente: ' + abaCel.pegar(lCcc, 2));
const cfgCel = () => abaPub(0).getDataRange().getValues();
if (!cfgCel().some(l => l[0] === 'celulares_novos' && l[1] === 'pendente') || !cfgCel().some(l => l[0] === 'pendente' && l[1] === 'ccc333')
    || !cfgCel().some(l => l[0] === 'liberado' && l[1] === 'aaa111')) throw new Error('Config do modo pendente');
abaCel.pôr(lCcc, 2, 'Sim');
ctx.aoEditarCelulares();
if (!cfgCel().some(l => l[0] === 'liberado' && l[1] === 'ccc333') || cfgCel().some(l => l[0] === 'pendente')) throw new Error('liberar o pendente');
ctx.CONFIG.celularesNovos = 'liberado';
ctx.aoEditarCelulares();
// versão mínima 1.4.3: os três celulares (1.4.0 e 1.4.1) ficam abaixo e entram em "bloqueado"
ctx.CONFIG.versaoMinima = '1.4.3';
ctx.aoEditarCelulares();
if (bloqueados().join() !== 'aaa111,bbb222,ccc333' || !cfgCel().some(l => l[0] === 'versao_minima' && l[1] === '1.4.3')) {
  throw new Error('versão mínima: ' + bloqueados());
}
if (!/3 com versão abaixo da 1.4.3/.test(linhasCel()[1][0])) throw new Error('resumo da versão: ' + linhasCel()[1][0]);
registrar('bbb222', '2026-10-22T13:00:00Z', { versao: '1.4.3' });   // atualizou o app: sai da lista
if (bloqueados().join() !== 'aaa111,ccc333') throw new Error('atualizado continua bloqueado: ' + bloqueados());
ctx.CONFIG.versaoMinima = '';
ctx.aoEditarCelulares();
abaCel.pôr(lAaa(), 2, 'Não');   // fica desativado para o teste do app (config.csv)
ctx.aoEditarCelulares();
console.log('Celulares: registro, contagem, desativar e reativar ok');

fs.mkdirSync(destino, { recursive: true });
const aba = id => publica.abas.filter(a => String(a.id) === String(id))[0];
fs.writeFileSync(path.join(destino, 'config.csv'), aba(0).csv());
fs.writeFileSync(path.join(destino, 'banco.csv'), aba(p.ABA_BANCO).csv());
fs.writeFileSync(path.join(destino, 'progresso.csv'), aba(p.ABA_PROGRESSO).csv());
fs.writeFileSync(path.join(destino, 'cartas.csv'), aba(propriedades.ABA_PUB_CARTAS).csv());
fs.writeFileSync(path.join(destino, 'confrontos.csv'), aba(propriedades.ABA_PUB_CONFRONTOS).csv());
fs.writeFileSync(path.join(destino, 'sinteses.csv'), aba(propriedades.ABA_PUB_SINTESES).csv());
fs.writeFileSync(path.join(destino, 'falacias.csv'), aba(propriedades.ABA_PUB_FALACIAS).csv());
fs.writeFileSync(path.join(destino, 'argumentos.csv'), aba(propriedades.ABA_PUB_ARGUMENTOS).csv());
const resumo = gestao.abas.filter(a => String(a.id) === p.ABA_RES_QUESTOES)[0];
fs.writeFileSync(path.join(destino, 'resumo-questoes.csv'), resumo.csv());

 // ------------------------------------------------------------------ zerar (depois de gravar os CSV dos testes)
const cod0 = propriedades.CODIGO;
respostaUi = { botao: 'NO' };
ctx.zerarPontuacao();
if (propriedades.CODIGO !== cod0) throw new Error('zerou sem confirmar');
respostaUi = { botao: 'YES' };
ctx.zerarPontuacao();
if (propriedades.CODIGO === cod0) throw new Error('o código não mudou');
if (aba(0).getDataRange().getValues().filter(l => l[0] === 'codigo')[0][1] !== propriedades.CODIGO) throw new Error('Config com o código velho');
if (aba(p.ABA_PROGRESSO).getDataRange().getValues().length !== 1) throw new Error('Progresso não zerou');
const rankDuplas = () => planilhas[propriedades.RANKING_ID].abas.filter(a => String(a.id) === propriedades.ABA_RANK_DUPLAS)[0];
if (rankDuplas().pegar(4, 1) !== 'Nenhuma sessão registrada ainda.') throw new Error('ranking não zerou');
const qtdQuestoes = abaQ.getLastRow();
if (qtdQuestoes < 10) throw new Error('deveria haver questões antes de zerar tudo');

respostaUi = { botao: 'OK', texto: 'quero' };
ctx.zerarTudo();
if (abaQ.getLastRow() !== qtdQuestoes) throw new Error('zerou tudo sem a palavra ZERAR');
const antes = Object.keys(planilhas).length;
respostaUi = { botao: 'OK', texto: ' zerar ' };
ctx.zerarTudo();
const arquivo = Object.values(planilhas).filter(x => /Arquivo/.test(x.nome))[0];
if (!arquivo || Object.keys(planilhas).length !== antes + 1) throw new Error('sem arquivo');
if (arquivo.abas.map(a => a.nome).join(',') !== 'Questões,Resultados,Confrontos,Argumentos' || arquivo.abas[0].getLastRow() !== qtdQuestoes) {
  throw new Error('arquivo incompleto');
}
const sobra = abaQ.getDataRange().getValues().slice(1);
// trilhas ativas agora: Kant, Rousseau, Byung-Chul Han e Sartre (sem exemplos); Marx desativado
if (sobra.length !== 18 || sobra.some(l => l[cabQ.indexOf('Status')] !== 'Validada')) throw new Error('questões depois de zerar: ' + sobra.length);
if (sobra[0][cabQ.indexOf('ID')] !== 'Q0001' || sobra[17][cabQ.indexOf('ID')] !== 'Q0018') throw new Error('IDs não recomeçaram');
const resAba = gestao.abas.filter(a => String(a.id) === p.ABA_RESULTADOS)[0];
if (resAba.getLastRow() !== 1 || !fq.respostasApagadas || !fr.respostasApagadas) throw new Error('resultados não zeraram');
const porTrilha = {};
noBanco().slice(1).forEach(t => { porTrilha[t] = (porTrilha[t] || 0) + 1; });
if (JSON.stringify(porTrilha) !== JSON.stringify({ Kant: 6, Rousseau: 6, 'Byung-Chul Han': 6 })) throw new Error('banco depois de zerar: ' + JSON.stringify(porTrilha));
if (abaC.getDataRange().getValues().length - 1 !== 12 || !fc.respostasApagadas) throw new Error('zerar tudo: confrontos');
if (abaA.getDataRange().getValues().length - 1 !== 48 || !fa.respostasApagadas) throw new Error('zerar tudo: argumentos');

// ------------------------------------------------------------------ atualizarInstalacao
// uma instalação "antiga": sem Ágora, Labirinto e Celulares na planilha, sem um gatilho, e um exemplo em Rascunho
['FORM_C_ID', 'FORM_A_ID', 'CELULARES_ID'].forEach(k => delete propriedades[k]);
gatilhos.splice(gatilhos.findIndex(g => g.nome === 'aoEditar'), 1);
const linhaEx2 = abaQ.getDataRange().getValues().findIndex(l => l[cabQ.indexOf('Observação do professor')] === 'Questão de teste (pode rejeitar)') + 1;
abaQ.pôr(linhaEx2, cabQ.indexOf('Status') + 1, 'Rascunho');
const qtdQ = abaQ.getLastRow();
ctx.atualizarInstalacao();
if (!propriedades.FORM_C_ID || !propriedades.FORM_A_ID || !propriedades.CELULARES_ID) throw new Error('atualizarInstalacao não criou as partes');
if (!gatilhos.some(g => g.nome === 'aoEditar' && g.tipo === 'ON_EDIT')) throw new Error('atualizarInstalacao não recriou o gatilho');
if (abaQ.pegar(linhaEx2, cabQ.indexOf('Status') + 1) !== 'Validada') throw new Error('atualizarInstalacao não consertou o exemplo');
if (abaQ.getLastRow() !== qtdQ) throw new Error('atualizarInstalacao mandou questões de novo');
const antesDeRepetir = [Object.keys(planilhas).length, Object.keys(formularios).length, gatilhos.length];
ctx.atualizarInstalacao();
if ([Object.keys(planilhas).length, Object.keys(formularios).length, gatilhos.length].join() !== antesDeRepetir.join()) {
  throw new Error('atualizarInstalacao duplicou algo: ' + antesDeRepetir + ' → ' + [Object.keys(planilhas).length, Object.keys(formularios).length, gatilhos.length]);
}
console.log('atualizarInstalacao: cria o que falta, conserta exemplos, recria gatilhos e não duplica');

// quem instalou antes da planilha Celulares: adicionarCelulares; de novo, não duplica
['CELULARES_ID', 'FORM_CEL_ID', 'ABA_CELULARES', 'ABA_REGISTROS', 'CAMPOS_CEL'].forEach(k => delete propriedades[k]);
ctx.adicionarCelulares();
const qtdPlanilhas = Object.keys(planilhas).length;
ctx.adicionarCelulares();
if (!propriedades.CELULARES_ID || planilhas[propriedades.CELULARES_ID] === cel || Object.keys(planilhas).length !== qtdPlanilhas) {
  throw new Error('adicionarCelulares');
}

// quem instalou antes do Labirinto pela planilha: adicionarLabirinto; de novo, não duplica
['FORM_A_ID', 'ABA_ARGUMENTOS', 'ABA_FALACIAS', 'ABA_PUB_FALACIAS', 'ABA_PUB_ARGUMENTOS', 'CAMPOS_A'].forEach(k => delete propriedades[k]);
ctx.adicionarLabirinto();
ctx.adicionarLabirinto();
if (!formularios[propriedades.FORM_A_ID] || formularios[propriedades.FORM_A_ID] === fa || linhasPub(propriedades.ABA_PUB_ARGUMENTOS) !== 48) {
  throw new Error('adicionarLabirinto');
}
console.log('Zerar a pontuação e zerar tudo: ok (arquivo "' + arquivo.nome + '")');

// quem instalou antes da Ágora pela planilha: adicionarAgora cria o formulário e as abas; de novo, não duplica
['FORM_C_ID', 'ABA_CONFRONTOS', 'ABA_CARTAS', 'ABA_SINTESES', 'ABA_PUB_CARTAS', 'ABA_PUB_CONFRONTOS', 'ABA_PUB_SINTESES', 'CAMPOS_C']
  .forEach(k => delete propriedades[k]);
ctx.adicionarAgora();
ctx.adicionarAgora();
const fc2 = formularios[propriedades.FORM_C_ID];
if (!fc2 || fc2 === fc || linhasPub(propriedades.ABA_PUB_CONFRONTOS) !== 12) throw new Error('adicionarAgora');

// quem instalou antes da aba Trilhas: adicionarAbaTrilhas cria com as de CONFIG; de novo, não duplica
gestao.abas = gestao.abas.filter(a => a !== abaTr);
delete propriedades.ABA_TRILHAS;
ctx.adicionarAbaTrilhas();
ctx.adicionarAbaTrilhas();
if (gestao.abas.filter(a => a.nome === 'Trilhas').length !== 1) throw new Error('aba Trilhas duplicada');
if (configAgora() !== 'Kant,Rousseau,Marx,Byung-Chul Han') throw new Error('adicionarAbaTrilhas: ' + configAgora());

console.log('\nAbas da gestão: ' + gestao.abas.map(a => a.nome).join(', '));
console.log('Abas da pública: ' + publica.abas.map(a => a.nome + ' (gid ' + a.id + ')').join(', '));
console.log('Gatilhos: ' + gatilhos.map(g => g.nome).join(', '));
console.log('Navegação das trilhas: ' + fq.itens.filter(i => i.navegacao)[0].navegacao.map(c => c.v + '→' + c.pagina.titulo).join(', '));
console.log('Quebras que pulam para "A questão": ' + fq.itens.filter(i => i.vaiPara).map(i => i.titulo).join(', '));
console.log('Gravado em ' + destino);
