#!/usr/bin/env python3
"""
Baralho "Teoria do conhecimento" da Ágora (nível 2 do Filósofos em Jogo). Grava:

    python3 ferramentas/agora/baralho.py

- app/src/main/assets/baralho/*.csv: o baralho que vem no app (reserva, quando a planilha ainda
  não tem cartas);
- planilha/FilosofosEmJogo.gs, entre as marcas BARALHO_EXEMPLO: o mesmo conteúdo, que o script
  põe nas abas Cartas e Sínteses e envia como confrontos de exemplo pelo formulário.

- cartas.csv     uma carta por filósofo: tese, corrente, resumo, duas afirmações típicas e contra
                 quem a carta tem vantagem (ids separados por espaço)
- confrontos.csv a objeção que uma carta faz a outra (pergunta, 4 alternativas, a certa é a "a")
- sinteses.csv   o que mostrar quando duas cartas empatam

Na planilha, os alunos escrevem novos confrontos pelo formulário e o professor cuida das cartas.
O conteúdo é uma proposta: revisar antes de levar para a turma.
"""
import csv
import json
import os
import re

DESTINO = os.path.join(os.path.dirname(__file__), '..', '..', 'app', 'src', 'main', 'assets', 'baralho')

# id, filósofo, tese, corrente, cor, resumo, afirmação 1, afirmação 2, forte contra
CARTAS = [
    ('platao', 'Platão', 'O verdadeiro conhecimento é das Ideias',
     'Idealismo platônico', '#E9C46A',
     'Os sentidos mostram só sombras que mudam. Conhecer é alcançar, pela razão, as Ideias eternas: '
     'o Belo, o Justo, o Triângulo perfeito. Aprender é recordar (reminiscência).',
     'Aprender é recordar o que a alma já contemplou.',
     'As coisas que vemos são cópias imperfeitas de modelos eternos.',
     'locke kant'),
    ('aristoteles', 'Aristóteles', 'A forma está nas coisas, e o conhecimento começa pelos sentidos',
     'Realismo aristotélico', '#F4A261',
     'Não há um mundo separado das Ideias: a forma está em cada coisa. O conhecimento começa pela '
     'percepção, passa pela memória e pela experiência e chega às causas e aos princípios.',
     'A forma está na própria coisa, não num mundo à parte.',
     'Conhecer de verdade é conhecer as causas.',
     'platao descartes'),
    ('descartes', 'René Descartes', 'Penso, logo existo: a razão é a base do conhecimento',
     'Racionalismo', '#4FC3F7',
     'Os sentidos às vezes enganam, e posso estar sonhando. Duvidando de tudo, encontro uma certeza: '
     'penso, logo existo. Ideias claras e distintas, como as da matemática, são inatas.',
     'Posso duvidar de tudo, menos de que estou pensando.',
     'Ideias claras e distintas, como as da matemática, são inatas.',
     'locke hume'),
    ('locke', 'John Locke', 'A mente nasce como uma folha em branco',
     'Empirismo', '#7BC67E',
     'Não há ideias inatas: a mente é uma tábula rasa. Todas as ideias vêm da experiência, pela '
     'sensação (o mundo de fora) e pela reflexão (as operações da própria mente).',
     'A mente nasce como uma folha em branco.',
     'As ideias vêm da sensação e da reflexão.',
     'descartes platao'),
    ('hume', 'David Hume', 'Todo conhecimento vem da experiência',
     'Empirismo cético', '#2A9D8F',
     'Todas as ideias são cópias de impressões. Não percebemos a conexão necessária entre causa e '
     'efeito, só que um fato costuma vir depois do outro: a causalidade é hábito.',
     'Toda ideia é cópia de uma impressão dos sentidos.',
     'Esperamos que o sol nasça amanhã por hábito, não por prova.',
     'descartes aristoteles'),
    ('kant', 'Immanuel Kant', 'Pensamentos sem conteúdo são vazios; intuições sem conceitos são cegas',
     'Criticismo', '#B39DDB',
     'Todo conhecimento começa com a experiência, mas nem todo deriva dela. A mente traz formas '
     '(espaço e tempo) e categorias (como a de causa) que organizam o que os sentidos dão. '
     'Conhecemos os fenômenos, não as coisas em si.',
     'Espaço e tempo são formas da nossa sensibilidade.',
     'Conhecemos os fenômenos, não as coisas em si.',
     'hume platao'),
]

# de, para, pergunta, certa, três distratores, explicação
CONFRONTOS = [
    ('platao', 'locke',
     'Platão enfrenta Locke ("a mente nasce como uma folha em branco"). Qual objeção Platão faria?',
     'Os sentidos só mostram coisas particulares e que mudam; nunca vimos um triângulo perfeito e, '
     'mesmo assim, sabemos o que ele é.',
     ['Se a mente nascesse em branco, ninguém conseguiria aprender a falar.',
      'A causalidade é só um hábito, então a experiência não prova nada.',
      'A mente traz formas, como espaço e tempo, que organizam a experiência.'],
     'Para Platão, o conhecimento verdadeiro é universal e imutável, e a experiência só oferece cópias '
     'imperfeitas: a ideia de perfeição não pode vir dela. Locke responderia que formamos ideias gerais '
     'abstraindo o que há de comum em muitas experiências.'),
    ('platao', 'kant',
     'Platão enfrenta Kant ("conhecemos os fenômenos, não as coisas em si"). Qual objeção Platão faria?',
     'Conhecer só o que aparece não é conhecer de verdade: a ciência é do que é, não do que aparece.',
     ['Tudo o que sabemos vem de impressões dos sentidos.',
      'A mente nasce como uma folha em branco.',
      'Penso, logo existo.'],
     'Platão separa a opinião, sobre o que aparece, da ciência, sobre o que é. Se só alcançamos '
     'fenômenos, para ele ficaríamos na opinião. Kant responderia que há conhecimento necessário dos '
     'fenômenos, como na matemática e na física.'),
    ('aristoteles', 'platao',
     'Aristóteles enfrenta Platão ("o verdadeiro conhecimento é das Ideias"). Qual objeção Aristóteles faria?',
     'Ideias separadas das coisas não explicam as coisas: a forma do cavalo está nos cavalos, não em '
     'outro mundo.',
     ['As Ideias são inatas e basta recordá-las.',
      'A causalidade é só um hábito da mente.',
      'Duvidando de tudo, chego a uma certeza.'],
     'Aristóteles, que foi aluno de Platão, critica a separação entre o mundo sensível e o das Ideias: '
     'duplicar o mundo não explica nada. Para ele, a forma está na matéria, e chegamos a ela partindo '
     'da percepção.'),
    ('aristoteles', 'descartes',
     'Um aristotélico enfrenta Descartes ("há ideias inatas; a razão é a base"). Qual objeção ele faria?',
     'O conhecimento começa pela percepção: da memória de muitas percepções nasce a experiência, e dela '
     'chegamos aos princípios.',
     ['O mundo verdadeiro é o das Ideias, além dos sentidos.',
      'A mente traz categorias que valem antes de qualquer experiência.',
      'Penso, logo existo.'],
     'Aristóteles descreve o caminho percepção → memória → experiência → ciência. Para ele, um princípio '
     'que não passou por esse caminho não seria conhecimento. Descartes responderia que os sentidos não '
     'dão certeza nenhuma.'),
    ('descartes', 'locke',
     'Descartes enfrenta Locke ("todas as ideias vêm da experiência"). Qual objeção Descartes faria?',
     'Os sentidos às vezes enganam, e nos sonhos tudo parece real: o que vem só da experiência não é certo.',
     ['A forma está na própria coisa.',
      'As ideias são cópias de impressões.',
      'Conhecemos só fenômenos, não coisas em si.'],
     'Descartes usa a dúvida (os sentidos enganam; posso estar sonhando) para mostrar que a experiência '
     'não dá certeza. A certeza vem da razão: penso, logo existo.'),
    ('descartes', 'hume',
     'Descartes enfrenta Hume ("todo conhecimento vem da experiência"). Qual objeção Descartes faria?',
     'Há verdades certas que não dependem da experiência, como "penso, logo existo" e as da matemática.',
     ['A mente nasce como uma folha em branco.',
      'A causalidade é só um hábito.',
      'A forma está nas coisas.'],
     'Para Descartes, a razão chega a certezas sem os sentidos. Hume aceita que a matemática não depende '
     'da experiência (são "relações de ideias"), mas diz que ela nada afirma sobre os fatos do mundo.'),
    ('locke', 'descartes',
     'Locke enfrenta Descartes ("há ideias inatas"). Qual objeção Locke faria?',
     'Se houvesse ideias inatas, todos as teriam desde o nascimento, mas as crianças e muitos adultos '
     'não conhecem esses princípios.',
     ['Duvidando de tudo, chego a uma certeza.',
      'Só conhecemos fenômenos, não as coisas em si.',
      'Conhecer é recordar o que a alma já viu.'],
     'No Ensaio sobre o entendimento humano, Locke argumenta que não há acordo universal sobre as '
     'supostas ideias inatas: crianças não as conhecem. Logo, as ideias vêm da experiência.'),
    ('locke', 'platao',
     'Locke enfrenta Platão ("aprender é recordar as Ideias"). Qual objeção Locke faria?',
     'Não há ideias anteriores à experiência: a mente nasce em branco, e tudo o que ela contém veio da '
     'sensação e da reflexão.',
     ['A razão chega a certezas sem precisar dos sentidos.',
      'Pensamentos sem conteúdo são vazios.',
      'A causalidade é só um hábito.'],
     'A reminiscência supõe que a alma já tinha as Ideias antes de nascer. Para Locke não há nada '
     'escrito na mente antes da experiência: é uma tábula rasa.'),
    ('hume', 'descartes',
     'Hume enfrenta Descartes ("há ideias inatas"). Qual objeção Hume faria?',
     'De que impressão vem essa ideia? Toda ideia é cópia de uma impressão; se não há impressão, a ideia '
     'não tem sentido.',
     ['Penso, logo existo.',
      'A mente traz espaço e tempo como formas.',
      'A forma está na própria coisa.'],
     'Hume propõe um teste: para saber se uma ideia tem sentido, procure a impressão de onde ela veio. '
     'Ideias que não passam no teste, como as supostas ideias inatas, são palavras vazias.'),
    ('hume', 'aristoteles',
     'Hume enfrenta Aristóteles ("conhecer de verdade é conhecer as causas"). Qual objeção Hume faria?',
     'Nunca percebemos a conexão necessária entre causa e efeito, só que um fato costuma vir depois do '
     'outro: a ideia de causa vem do hábito.',
     ['As Ideias são eternas e imutáveis.',
      'Ideias claras e distintas são inatas.',
      'Pensamentos sem conteúdo são vazios.'],
     'Para Aristóteles, a ciência é conhecimento pelas causas. Hume mostra que da experiência só tiramos '
     'a sucessão constante (bola bate, outra bola anda), não a necessidade: esperar o efeito é costume.'),
    ('kant', 'hume',
     'Kant enfrenta Hume ("a causalidade é só hábito"). Qual objeção Kant faria?',
     'A causalidade não vem do hábito: é uma categoria que a mente usa para organizar a experiência, e '
     'por isso vale de modo necessário.',
     ['Os sentidos enganam; só a razão dá certeza.',
      'A forma está na própria coisa.',
      'Aprender é recordar.'],
     'Kant disse que Hume o despertou do "sono dogmático". Sua resposta: há juízos sintéticos a priori; '
     'a causa não é tirada da experiência, é condição para que haja experiência organizada.'),
    ('kant', 'platao',
     'Kant enfrenta Platão ("o verdadeiro conhecimento é das Ideias"). Qual objeção Kant faria?',
     'Sem intuições sensíveis os conceitos são vazios: a razão sozinha não conhece o que está além de '
     'toda experiência possível.',
     ['A mente nasce como uma folha em branco.',
      'A causalidade é só um hábito.',
      'Duvidando de tudo, chego a uma certeza.'],
     'Para Kant, a razão que tenta conhecer o que está além da experiência (Deus, a alma, o mundo como '
     'um todo) cai em contradições. O conhecimento fica nos limites dos fenômenos.'),
]

# duas cartas, o que dizer quando empatam
SINTESES = [
    ('descartes', 'hume', 'Racionalismo e empirismo empataram. Foi o que Kant percebeu: todo conhecimento '
     'começa com a experiência, mas nem todo deriva dela. A razão organiza o que os sentidos dão.'),
    ('descartes', 'locke', 'Racionalismo e empirismo empataram. Kant tentaria juntar os dois: os sentidos '
     'dão o conteúdo, a razão dá a forma.'),
    ('platao', 'locke', 'A razão e a experiência empataram. Talvez as duas sejam necessárias: Kant diria que '
     'pensamentos sem conteúdo são vazios e intuições sem conceitos são cegas.'),
    ('platao', 'hume', 'A razão e a experiência empataram. Kant diria que pensamentos sem conteúdo são vazios '
     'e intuições sem conceitos são cegas.'),
    ('platao', 'aristoteles', 'Na "Escola de Atenas", Rafael pintou os dois lado a lado: Platão aponta para o '
     'alto, as Ideias; Aristóteles, para a terra, as coisas. A filosofia continua essa conversa.'),
    ('hume', 'kant', 'Kant disse que Hume o despertou do "sono dogmático". Sem a dúvida de Hume, não haveria '
     'a Crítica da razão pura: o empate é o próprio diálogo entre os dois.'),
    ('aristoteles', 'locke', 'Os dois partem da experiência: "nada está no intelecto sem antes ter estado nos '
     'sentidos", diziam os aristotélicos medievais. Empate de aliados.'),
    ('descartes', 'platao', 'Os dois confiam na razão mais que nos sentidos. Empate de aliados: falta '
     'alguém da experiência para desafiá-los.'),
    ('hume', 'locke', 'Os dois são empiristas: Hume leva a ideia de Locke até o fim e chega à dúvida '
     'sobre a causalidade. Empate de aliados.'),
]


def escrever(nome, linhas):
    with open(os.path.join(DESTINO, nome), 'w', encoding='utf-8', newline='') as f:
        csv.writer(f, lineterminator='\r\n').writerows(linhas)


SCRIPT = os.path.join(os.path.dirname(__file__), '..', '..', 'planilha', 'FilosofosEmJogo.gs')


def no_script():
    """O baralho como objeto JavaScript (com nomes de filósofos, como na planilha) entre as marcas."""
    nome = {c[0]: c[1] for c in CARTAS}
    dados = {
        'cartas': [{'filosofo': c[1], 'tese': c[2], 'corrente': c[3], 'cor': c[4], 'resumo': c[5],
                    'afirmacao1': c[6], 'afirmacao2': c[7], 'forteContra': [nome[x] for x in c[8].split()]}
                   for c in CARTAS],
        'confrontos': [{'de': nome[de], 'para': nome[para], 'pergunta': p, 'certa': certa, 'erradas': outras,
                        'explicacao': exp} for de, para, p, certa, outras, exp in CONFRONTOS],
        'sinteses': [{'filosofo1': nome[a], 'filosofo2': nome[b], 'texto': t} for a, b, t in SINTESES],
    }
    js = json.dumps(dados, ensure_ascii=False, indent=2)
    bloco = ('// BARALHO_EXEMPLO: gerado por ferramentas/agora/baralho.py (não edite à mão)\n'
             'const BARALHO_EXEMPLO = ' + js + ';\n// FIM BARALHO_EXEMPLO')
    with open(SCRIPT, encoding='utf-8') as f:
        texto = f.read()
    novo, n = re.subn(r'// BARALHO_EXEMPLO:.*?// FIM BARALHO_EXEMPLO', lambda m: bloco, texto, flags=re.S)
    if n != 1:
        raise SystemExit('não achei as marcas BARALHO_EXEMPLO em ' + SCRIPT)
    with open(SCRIPT, 'w', encoding='utf-8') as f:
        f.write(novo)


if __name__ == '__main__':
    ids = {c[0] for c in CARTAS}
    for c in CARTAS:
        assert all(x in ids for x in c[8].split()), c[0]
    for de, para, *_ in CONFRONTOS:
        assert de in ids and para in ids and para in dict((c[0], c[8]) for c in CARTAS)[de].split(), (de, para)
    os.makedirs(DESTINO, exist_ok=True)
    escrever('cartas.csv', [['id', 'filosofo', 'tese', 'corrente', 'cor', 'resumo', 'afirmacao1', 'afirmacao2',
                             'forte_contra']] + [list(c) for c in CARTAS])
    escrever('confrontos.csv', [['de', 'para', 'pergunta', 'a', 'b', 'c', 'd', 'explicacao']]
             + [[de, para, p, certa] + outras + [exp] for de, para, p, certa, outras, exp in CONFRONTOS])
    escrever('sinteses.csv', [['carta1', 'carta2', 'texto']] + [list(s) for s in SINTESES])
    no_script()
    print(len(CARTAS), 'cartas,', len(CONFRONTOS), 'confrontos,', len(SINTESES), 'sínteses →', os.path.normpath(DESTINO))
