#!/usr/bin/env python3
"""
Os personagens do RPG Escola de Atenas (nível 4 do Filósofos em Jogo). Grava:

    python3 ferramentas/rpg/personagens.py      → app/src/main/assets/rpg/personagens.csv

Só filósofos antigos: os pré-socráticos, Sócrates, Platão e Aristóteles, em ordem cronológica (é a
ordem da campanha). Cada um tem uma escola (Logos > Physis > Ágora > Logos), uma vantagem histórica extra
(forte contra), um ataque especial (antes dele, a dupla responde uma pergunta sobre
o próprio filósofo: acertou, o golpe sai inteiro) e uma habilidade (sem pergunta, com espera de
alguns turnos). O que cada habilidade faz está em Batalha.java, pelo id do personagem.
As seis afirmações de cada um viram as perguntas: "Qual destas afirmações é de Platão?".
Conteúdo proposto a partir da ideia do professor: revisar antes de levar para a turma.
"""
import csv
import os

DESTINO = os.path.join(os.path.dirname(__file__), '..', '..', 'app', 'src', 'main', 'assets', 'rpg')

# escola → cor do personagem. As três escolas formam o "pedra-papel-tesoura" do jogo:
#   Logos > Physis   (a razão desmente o que os sentidos mostram da natureza)
#   Physis > Ágora   (a natureza não se curva às opiniões da praça)
#   Ágora > Logos    (o diálogo e a experiência põem à prova as certezas da razão pura)
ESCOLAS = {'Physis': '#7BC67E', 'Logos': '#4FC3F7', 'Ágora': '#F7A928'}

# id, nome, escola, época, resumo, especial (nome, descrição), habilidade (nome, descrição), forte contra, 6 afirmações
PERSONAGENS = [
    ('tales', 'Tales de Mileto', 'Physis', 'Mileto, séc. VI a.C.',
     'Considerado o primeiro filósofo: procurou na própria natureza, e não nos mitos, o princípio (arché) de tudo, e '
     'disse que era a água.',
     ('Tudo é água', 'A água que forma e alimenta todas as coisas: dano e Tales recupera um pouco.'),
     ('Eclipse previsto', 'Tales teria previsto um eclipse do sol: o adversário fica no escuro, cego por 1 turno.'),
     '',
     ['A água é o princípio de todas as coisas.', 'Tudo está cheio de deuses.',
      'O ímã tem alma, porque move o ferro.',
      'A Terra flutua sobre a água.', 'É possível medir a altura de uma pirâmide pela sua sombra.', 'O mais sábio é o tempo, porque tudo descobre.']),
    ('pitagoras', 'Pitágoras', 'Logos', 'Samos e Crotona, séc. VI a.C.',
     'Fundou uma escola que era também uma comunidade de vida. Para os pitagóricos, a realidade tem a estrutura dos '
     'números e da harmonia.',
     ('Harmonia dos números', 'Tudo tem medida e proporção: dano e os próximos golpes de Pitágoras saem mais fortes.'),
     ('Silêncio pitagórico', 'Os discípulos começavam em silêncio, escutando: recebe muito menos dano por 2 turnos.'),
     'tales',
     ['Os números são o princípio de todas as coisas.', 'A alma é imortal e passa de um corpo para outro.',
      'O cosmos é ordem e harmonia, como a música.',
      'A Terra tem a forma de uma esfera.', 'Os intervalos musicais correspondem a proporções entre números.', 'Entre amigos, tudo é comum.']),
    ('heraclito', 'Heráclito de Éfeso', 'Physis', 'Éfeso, séc. VI–V a.C.',
     'O "obscuro": tudo flui, e a realidade é a luta e a harmonia dos contrários. O fogo é o símbolo dessa mudança '
     'constante.',
     ('Fogo eterno', 'O mundo é um fogo sempre vivo: golpe forte.'),
     ('Tudo flui', 'Ninguém se banha duas vezes no mesmo rio: Heráclito se livra dos efeitos ruins e os reforços do '
      'adversário se desfazem.'),
     'pitagoras',
     ['Ninguém se banha duas vezes no mesmo rio.', 'Este mundo é um fogo sempre vivo, que se acende e se apaga com medida.',
      'O conflito é o pai de todas as coisas.',
      'Tudo flui, nada permanece.', 'O caminho para cima e o caminho para baixo são um só.', 'Muito saber não ensina a ter inteligência.']),
    ('parmenides', 'Parmênides de Eleia', 'Logos', 'Eleia, séc. V a.C.',
     'Num poema, ensinou que só o ser é: o não ser não pode ser pensado. Mudança e movimento seriam aparências dos '
     'sentidos.',
     ('O ser é, o não ser não é', 'Um argumento sem saída: dano e o adversário fica confuso (o próximo golpe dele pode '
      'falhar).'),
     ('O ser não pode deixar de ser', 'Na próxima vez que fosse derrotado, Parmênides fica com 1 ponto. Também recupera '
      'um pouco.'),
     'heraclito',
     ['O ser é, e o não ser não é.', 'Pensar e ser são o mesmo.',
      'A mudança e o movimento são ilusões dos sentidos.',
      'O ser é uno, eterno e imóvel.', 'Há dois caminhos: o da verdade e o da opinião dos mortais.', 'Os sentidos enganam; só a razão mostra o que é.']),
    ('empedocles', 'Empédocles de Agrigento', 'Physis', 'Agrigento, séc. V a.C.',
     'Tudo é mistura de quatro raízes (terra, água, ar e fogo), que o Amor une e o Ódio separa.',
     ('Amor e Ódio', 'O Ódio separa: dano. Se a dupla acertar, o Amor une: Empédocles recupera um pouco.'),
     ('Quatro raízes', 'Terra, água, ar e fogo em equilíbrio: os próximos 2 golpes saem mais fortes e recupera um pouco.'),
     'tales',
     ['Tudo é feito de quatro raízes: terra, água, ar e fogo.', 'O Amor une os elementos e o Ódio os separa.',
      'Os seres vivos surgiram de partes que se juntaram ao acaso.',
      'Amor e Ódio se alternam em ciclos sem fim.', 'Enxergamos porque partículas saem das coisas e entram nos olhos.', 'É com o sangue em volta do coração que pensamos.']),
    ('democrito', 'Demócrito de Abdera', 'Physis', 'Abdera, séc. V–IV a.C.',
     'Com Leucipo, criou o atomismo: tudo é feito de átomos indivisíveis que se movem no vazio. Chamado de "o filósofo '
     'que ri".',
     ('Átomos e vazio', 'Os átomos atravessam o vazio: o golpe passa por cima de escudos e defesas, que se desfazem.'),
     ('O filósofo que ri', 'A alegria tranquila da alma: recupera argumento e se livra dos efeitos ruins.'),
     'parmenides',
     ['Tudo é feito de átomos e vazio.', 'Os átomos são indivisíveis e infinitos em número.',
      'Doce, amargo, quente e frio são convenção; na realidade, só há átomos e vazio.',
      'Nada acontece por acaso: tudo tem uma causa e uma necessidade.', 'O objetivo da vida é a tranquilidade da alma.', 'Os mundos nascem do choque e do encontro dos átomos.']),
    ('socrates', 'Sócrates', 'Ágora', 'Atenas, séc. V a.C.',
     'Não deixou nada escrito: filosofava perguntando, na praça, até o outro perceber que não sabia o que achava que '
     'sabia.',
     ('Maiêutica', 'Perguntas que fazem o adversário se contradizer: dano e o adversário fica confuso (o próximo golpe '
      'dele pode falhar).'),
     ('Só sei que nada sei', 'Reconhecer a própria ignorância é a melhor defesa: recebe muito menos dano por 2 turnos.'),
     '',
     ['Só sei que nada sei.', 'Uma vida sem exame não vale a pena ser vivida.',
      'Fazer perguntas ajuda o outro a dar à luz as próprias ideias.',
      'Ninguém faz o mal sabendo que é mal.', 'Conhece-te a ti mesmo.', 'É melhor sofrer uma injustiça do que cometê-la.']),
    ('platao', 'Platão', 'Logos', 'Atenas, séc. IV a.C.',
     'Discípulo de Sócrates. Para ele, o que vemos são sombras; a verdade está nas Ideias eternas, que a razão alcança.',
     ('Alegoria da Caverna', 'Prende o adversário entre as sombras: ele fica cego por 2 turnos (cada golpe dele pode '
      'errar).'),
     ('Mundo das Ideias', 'O mundo sensível é só sombra: anula por completo o próximo golpe recebido.'),
     'heraclito',
     ['As coisas que vemos são cópias imperfeitas de modelos eternos.', 'Aprender é recordar o que a alma já contemplou.',
      'Quem governa a cidade deve ser quem conhece o Bem.',
      'Os filósofos deveriam ser reis, ou os reis, filósofos.', 'A Ideia do Bem é como o sol, que ilumina todas as coisas.', 'O amor nos leva da beleza dos corpos à Beleza em si.']),
    ('aristoteles', 'Aristóteles', 'Ágora', 'Atenas, séc. IV a.C.',
     'Aluno de Platão, trouxe as formas para dentro das coisas. O conhecimento começa pelos sentidos e chega às causas.',
     ('Contra-argumento empírico', 'Golpe forte, ainda mais forte contra Platão: a forma está nas coisas, não num mundo '
      'à parte.'),
     ('Justo Meio', 'A virtude está no meio-termo entre os extremos: recupera argumento e se livra dos efeitos ruins.'),
     'platao',
     ['A virtude está no meio-termo entre dois extremos.', 'A forma está na própria coisa, não num mundo à parte.',
      'O ser humano é, por natureza, um animal político.',
      'Todos os seres humanos, por natureza, desejam conhecer.', 'Conhecer é saber as causas das coisas.', 'A felicidade é o fim de todas as ações humanas.']),
]


def escrever(nome, linhas):
    with open(os.path.join(DESTINO, nome), 'w', encoding='utf-8', newline='') as f:
        csv.writer(f, lineterminator='\r\n').writerows(linhas)


if __name__ == '__main__':
    ids = {p[0] for p in PERSONAGENS}
    for p in PERSONAGENS:
        assert all(x in ids for x in p[7].split()), p[0]
        assert len(p[8]) == 6, p[0]
        assert len(set(x for q in PERSONAGENS for x in q[8])) == 6 * len(PERSONAGENS), 'afirmação repetida'
    os.makedirs(DESTINO, exist_ok=True)
    escrever('personagens.csv', [['id', 'nome', 'escola', 'cor', 'epoca', 'resumo', 'especial', 'especial_desc',
                                  'habilidade', 'habilidade_desc', 'forte_contra']
              + ['afirmacao%d' % i for i in range(1, 7)]]
             + [[i, n, e, ESCOLAS[e], ep, r, esp[0], esp[1], hab[0], hab[1], forte] + afs
                for i, n, e, ep, r, esp, hab, forte, afs in PERSONAGENS])
    print(len(PERSONAGENS), 'personagens →', os.path.normpath(DESTINO))
