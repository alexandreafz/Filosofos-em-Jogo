#!/usr/bin/env python3
"""
As falácias do Labirinto dos Sofistas (nível 3 do Filósofos em Jogo). Grava:

    python3 ferramentas/labirinto/falacias.py

- app/src/main/assets/falacias/falacias.csv e argumentos.csv: o baralho que vem no app (reserva,
  quando a planilha ainda não tem falácias);
- planilha/FilosofosEmJogo.gs, entre as marcas FALACIAS_EXEMPLO: o mesmo conteúdo, que o script põe
  na aba Falácias e envia como argumentos de exemplo pelo formulário.

A lista das 24 falácias segue as cartas de jogo-das-falacias/ (do projeto "Your Logical Fallacy Is",
yourlogicalfallacyis.com, licença CC BY-NC); definições, explicações e argumentos foram reescritos
para o app. Conteúdo proposto: revisar antes de levar para a turma.
"""
import csv
import json
import os
import re

AQUI = os.path.dirname(__file__)
DESTINO = os.path.join(AQUI, '..', '..', 'app', 'src', 'main', 'assets', 'falacias')
SCRIPT = os.path.join(AQUI, '..', '..', 'planilha', 'FilosofosEmJogo.gs')

# categoria → cor do disco da carta
CATEGORIAS = {
    'Ataque à pessoa': '#F28482',
    'Apelo indevido': '#F7A928',
    'Causa e acaso': '#4FC3F7',
    'Truque de debate': '#B39DDB',
}

# id, nome, categoria, definição, explicação, [(argumento, por quê), (argumento, por quê)]
FALACIAS = [
    ('espantalho', 'Espantalho', 'Truque de debate',
     'Distorcer o argumento do outro para atacar uma versão mais fraca dele.',
     'Em vez de responder ao que a pessoa disse, monta-se uma caricatura do argumento e derruba-se a '
     'caricatura, como quem bate num espantalho no lugar do adversário.',
     [('— A professora disse que devemos usar menos o celular. — Então ela quer que a gente viva sem '
       'tecnologia, como no século passado? Que absurdo!',
       'Ninguém propôs viver sem tecnologia: a proposta foi exagerada para ficar fácil de atacar.'),
      ('— Acho que o grêmio deveria gastar menos com festas. — Ah, então você odeia diversão e quer uma '
       'escola triste!',
       'Gastar menos com festas não é odiar diversão: o argumento foi distorcido.')]),
    ('falsa-causa', 'Falsa causa', 'Causa e acaso',
     'Concluir que uma coisa causou a outra só porque aconteceram juntas ou uma depois da outra.',
     'Acontecer junto ou em seguida não basta para provar causa: pode ser coincidência, ou as duas '
     'coisas podem ter uma terceira causa em comum.',
     [('Toda vez que uso meu tênis azul, meu time ganha. Esse tênis dá sorte.',
       'Acontecer junto não prova causa: o resultado do jogo não depende do tênis.'),
      ('Depois que a cantina passou a vender suco natural, as notas da turma caíram. O suco atrapalha '
       'os estudos.',
       'Uma coisa veio depois da outra, mas nada mostra que uma causou a outra.')]),
    ('apelo-a-emocao', 'Apelo à emoção', 'Apelo indevido',
     'Tentar convencer mexendo com os sentimentos, em vez de dar boas razões.',
     'Medo, pena, culpa ou carinho podem ser usados para tirar a atenção das razões. Emoção não é '
     'proibida, mas não substitui o argumento.',
     [('Se você não me emprestar o trabalho para copiar, eu vou ficar arrasado, e a culpa vai ser sua.',
       'A tristeza ameaçada não é uma razão para que copiar seja certo.'),
      ('Pense nos gatinhos abandonados! Por isso, compre este refrigerante, que tem um gatinho no rótulo.',
       'O carinho pelos gatinhos não diz nada sobre o refrigerante.')]),
    ('falacia-da-falacia', 'Falácia da falácia', 'Truque de debate',
     'Concluir que uma ideia é falsa só porque alguém a defendeu com um argumento ruim.',
     'Um argumento mal feito não torna a conclusão falsa: ela pode ser verdadeira por outras razões. '
     'Achar uma falácia não encerra o debate.',
     [('Seu argumento para reciclar foi um apelo à emoção. Logo, reciclar não serve para nada.',
       'O argumento ruim não torna falso que reciclar pode ser bom por outras razões.'),
      ('O colega citou um site errado para dizer que a Terra gira em torno do Sol. Então a Terra não gira '
       'em torno do Sol.',
       'Errar a fonte não torna a afirmação falsa.')]),
    ('ladeira-escorregadia', 'Ladeira escorregadia', 'Causa e acaso',
     'Dizer, sem provas, que um primeiro passo vai levar a uma série de consequências cada vez piores.',
     'Cada passo da cadeia é apenas suposto. Escorrega-se do pequeno para o catastrófico sem mostrar '
     'por que uma coisa levaria à outra.',
     [('Se deixarmos usar boné na sala, logo vão querer vir de pijama, depois vão dormir na aula, e a '
       'escola vai acabar.',
       'Nada mostra que o boné levaria a essa cadeia de desastres.'),
      ('Se eu deixar meu irmão jogar videogame uma hora por dia, ele vai largar a escola e nunca vai '
       'arrumar emprego.',
       'Cada passo da cadeia é suposto, não demonstrado.')]),
    ('ad-hominem', 'Ad hominem', 'Ataque à pessoa',
     'Atacar a pessoa (o jeito, a aparência, a origem) em vez de responder ao argumento dela.',
     '"Ad hominem" quer dizer "contra o homem": em vez de discutir a ideia, desqualifica-se quem a '
     'defende.',
     [('Por que ouvir a opinião do João sobre a horta da escola? Ele nem sabe se vestir direito.',
       'O jeito de se vestir não tem nada a ver com a qualidade da proposta.'),
      ('Ela defende mais ciclovias, mas é muito chata. Então está errada.',
       'Ser chata ou não, não muda se o argumento é bom.')]),
    ('tu-quoque', 'Tu quoque', 'Ataque à pessoa',
     'Rejeitar uma crítica apontando que quem critica também faz o mesmo.',
     '"Tu quoque" é "você também", em latim. A incoerência de quem critica não responde à crítica.',
     [('— Você não devia jogar lixo no chão. — Ah, mas você também jogou ontem!',
       'Mesmo que o outro tenha jogado, jogar lixo no chão continua errado.'),
      ('Meu tio diz que fumar faz mal, mas ele fuma. Então não deve fazer tão mal assim.',
       'A atitude do tio não muda os fatos sobre o cigarro.')]),
    ('incredulidade-pessoal', 'Incredulidade pessoal', 'Truque de debate',
     'Achar que algo é falso só porque é difícil de entender ou de acreditar.',
     'O limite da nossa imaginação não é o limite do mundo. Não entender como algo funciona não prova '
     'que seja falso.',
     [('Não consigo imaginar como um avião tão pesado voa. Deve ser algum truque.',
       'Não entender como algo funciona não prova que é falso.'),
      ('É impossível que as estrelas estejam tão longe: eu não consigo nem imaginar essa distância.',
       'A dificuldade de imaginar não é argumento contra as evidências.')]),
    ('alegacao-especial', 'Alegação especial', 'Truque de debate',
     'Abrir uma exceção para si (ou para a própria ideia) quando a regra mostra que se está errado.',
     'Quando a ideia falha, inventa-se uma desculpa que só vale para ela, e assim ela nunca pode ser '
     'testada de verdade.',
     [('Eu sei que a regra é entregar no prazo, mas no meu caso é diferente, porque eu sou criativo.',
       'Criar uma exceção sem razão válida é fugir da regra que vale para todos.'),
      ('O vidente errou de novo, mas foi porque havia gente descrente na sala atrapalhando a energia.',
       'A desculpa inventada protege a ideia de qualquer teste.')]),
    ('pergunta-capciosa', 'Pergunta capciosa', 'Truque de debate',
     'Fazer uma pergunta que já traz uma acusação embutida, para que qualquer resposta pareça culpada.',
     'Também chamada de pergunta rasteira: ela parte de algo que não foi provado, e quem responde '
     '"sim" ou "não" acaba confirmando a acusação.',
     [('Você já parou de colar nas provas?',
       'Responder "sim" ou "não" admite que a pessoa colava.'),
      ('Por que você sempre chega atrasado de propósito?',
       'A pergunta já supõe que é sempre e que é de propósito.')]),
    ('inversao-do-onus-da-prova', 'Inversão do ônus da prova', 'Truque de debate',
     'Exigir que o outro prove que você está errado, em vez de provar o que você afirma.',
     'Quem afirma é quem precisa apresentar as provas. A falta de prova contra uma ideia não é prova a '
     'favor dela.',
     [('Existe um fantasma no laboratório de ciências. Prove que não existe!',
       'Quem afirma que existe é quem precisa provar.'),
      ('Ninguém provou que esse chá não cura gripe. Então ele cura.',
       'Falta de prova contra não é prova a favor.')]),
    ('ambiguidade', 'Ambiguidade', 'Truque de debate',
     'Usar uma palavra ou frase de duplo sentido para enganar ou fugir da questão.',
     'Troca-se o sentido de uma palavra no meio do caminho, ou usa-se uma frase vaga que permite '
     'escapar depois.',
     [('O anúncio diz "até 70% de desconto". Só um produto tinha 70%; o resto, 5%.',
       'O "até" esconde que quase tudo tem desconto pequeno.'),
      ('— Você prometeu que ia arrumar o quarto. — E arrumei: arrumei um jeito de deixar para amanhã.',
       'Joga-se com o sentido de "arrumar" para fugir da promessa.')]),
    ('falacia-do-apostador', 'Falácia do apostador', 'Causa e acaso',
     'Achar que resultados passados mudam a chance de um evento aleatório.',
     'Moedas, dados e sorteios não têm memória: cada vez é uma chance nova, igual à anterior.',
     [('Deu cara cinco vezes seguidas na moeda. Agora tem que dar coroa!',
       'Cada lançamento é independente: a chance continua sendo de 50%.'),
      ('Esse número não sai na loteria há meses, então está quase saindo.',
       'O sorteio não "lembra" dos anteriores.')]),
    ('apelo-ao-povo', 'Apelo ao povo', 'Apelo indevido',
     'Dizer que algo é verdadeiro ou bom só porque muita gente acredita ou faz.',
     'Também chamado de efeito manada: a popularidade de uma ideia não diz se ela é verdadeira.',
     [('Esse vídeo tem milhões de visualizações, então tudo o que ele diz é verdade.',
       'Popularidade não é prova de verdade.'),
      ('Todo mundo da turma cola, então colar não é errado.',
       'Muita gente fazer algo não torna isso certo.')]),
    ('apelo-a-autoridade', 'Apelo à autoridade', 'Apelo indevido',
     'Aceitar algo como verdadeiro só porque alguém famoso ou poderoso disse, sem outras razões.',
     'Especialistas merecem atenção no assunto deles, mas fama, cargo ou poder não tornam alguém '
     'autoridade em qualquer tema, e até especialistas precisam de razões.',
     [('Um jogador de futebol famoso disse que esse suplemento acaba com a ansiedade. Então acaba.',
       'O jogador não é especialista no assunto, e fama não é prova.'),
      ('O apresentador de TV disse que a vacina não funciona, e ele é muito inteligente.',
       'Ser inteligente ou famoso não substitui as pesquisas sobre a vacina.')]),
    ('composicao-e-divisao', 'Composição e divisão', 'Causa e acaso',
     'Achar que o que vale para as partes vale para o todo (composição), ou o contrário (divisão).',
     'O todo pode ter qualidades que as partes não têm, e as partes podem não ter as qualidades do todo.',
     [('Cada jogador do time é ótimo, então o time vai ser ótimo.',
       'Ótimos jogadores podem formar um time ruim, se não jogam juntos.'),
      ('Essa escola é a melhor da cidade, então todo aluno dela é ótimo em tudo.',
       'O que vale para a escola não vale necessariamente para cada aluno.')]),
    ('nenhum-escoces-de-verdade', 'Nenhum escocês de verdade', 'Truque de debate',
     'Mudar a definição de um grupo para excluir quem contradiz a sua afirmação.',
     'Diante de um contraexemplo, em vez de rever a afirmação, decide-se que o contraexemplo "não '
     'conta" ("nenhum escocês de verdade faria isso").',
     [('— Nenhum gamer de verdade joga no celular. — Meu primo é gamer e joga no celular. — Então ele não '
       'é gamer de verdade.',
       'A definição de "gamer" foi mudada só para salvar a afirmação.'),
      ('Nenhum brasileiro de verdade deixa de gostar de futebol.',
       'Quem não gosta é excluído do grupo sem razão, só para a frase continuar verdadeira.')]),
    ('falacia-genetica', 'Falácia genética', 'Ataque à pessoa',
     'Julgar uma ideia boa ou ruim pela origem dela, e não pelos seus méritos.',
     'De onde a ideia veio (quem a teve, quando, como) não decide se ela é boa ou verdadeira.',
     [('Essa ideia de fazer uma horta veio da turma do 2º B, então deve ser ruim.',
       'De onde a ideia veio não diz se ela é boa.'),
      ('Esse remédio foi descoberto por acaso, então não pode ser confiável.',
       'A origem acidental não muda a eficácia comprovada.')]),
    ('falso-dilema', 'Falso dilema', 'Truque de debate',
     'Apresentar só duas opções quando existem outras.',
     'Esconder as alternativas obriga o outro a escolher entre dois extremos.',
     [('Ou você está comigo, ou está contra mim.',
       'Há outras posições possíveis: concordar em parte, ficar neutro…'),
      ('Ou a gente proíbe o celular na escola, ou ninguém vai aprender nada.',
       'Existem regras intermediárias, como usar o celular só em atividades.')]),
    ('raciocinio-circular', 'Raciocínio circular', 'Truque de debate',
     'Usar a própria conclusão como prova dela.',
     'Também chamado de petição de princípio: o argumento anda em círculo e volta ao ponto de partida '
     'sem ter dado nenhuma razão.',
     [('Esse livro é o mais confiável de todos, porque está escrito nele que ele é o mais confiável.',
       'A conclusão aparece escondida na prova.'),
      ('Ele é o melhor líder porque ninguém lidera melhor do que ele.',
       'Repete-se a conclusão com outras palavras, sem dar razão.')]),
    ('apelo-a-natureza', 'Apelo à natureza', 'Apelo indevido',
     'Dizer que algo é bom ou certo só porque é natural, ou ruim porque é artificial.',
     'Há coisas naturais que fazem mal (veneno de cobra, cogumelos tóxicos) e coisas artificiais que '
     'fazem bem (óculos, vacinas).',
     [('Esse chá é natural, então não pode fazer mal.',
       'Muita coisa natural faz mal: ser natural não garante ser seguro.'),
      ('Óculos são artificiais, então não deveríamos usar.',
       'Ser artificial não torna algo ruim.')]),
    ('falacia-anedotica', 'Falácia anedótica', 'Causa e acaso',
     'Usar uma experiência pessoal ou um caso isolado no lugar de dados e evidências.',
     'Um caso marcante é fácil de lembrar, mas não vale como regra: é preciso olhar para muitos casos.',
     [('Meu avô fumou a vida inteira e viveu até os 95 anos. Então cigarro não faz mal.',
       'Um caso isolado não derruba estudos feitos com milhares de pessoas.'),
      ('Uma amiga estudou só na véspera e passou. Então não precisa estudar antes.',
       'Uma experiência não vale como regra.')]),
    ('atirador-do-texas', 'Atirador do Texas', 'Causa e acaso',
     'Escolher só os dados que confirmam a ideia e ignorar o resto.',
     'É como atirar num muro e depois desenhar o alvo em volta dos tiros: os "acertos" foram escolhidos '
     'depois.',
     [('Essa bala de goma deixa as pessoas saudáveis: veja estas três pessoas saudáveis que comem a bala!',
       'Escolheram só os casos que combinam e ignoraram todos os outros.'),
      ('Meu horóscopo acertou que eu teria uma surpresa esta semana: ganhei um lanche!',
       'Lembra-se só do "acerto" vago e esquece-se tudo o que não aconteceu.')]),
    ('meio-termo', 'Meio-termo', 'Truque de debate',
     'Achar que o ponto do meio entre duas posições é sempre a verdade.',
     'Às vezes uma das posições está simplesmente errada, e o meio do caminho entre a verdade e o erro '
     'continua errado.',
     [('Uma pessoa diz que 2 + 2 = 4; outra, que é 6. Então a verdade deve ser 5.',
       'O meio entre uma verdade e um erro não é verdade.'),
      ('Uns dizem que as vacinas são seguras, outros que são perigosas. Então elas devem ser mais ou '
       'menos seguras.',
       'O meio-termo não substitui as evidências.')]),
]


def escrever(nome, linhas):
    with open(os.path.join(DESTINO, nome), 'w', encoding='utf-8', newline='') as f:
        csv.writer(f, lineterminator='\r\n').writerows(linhas)


def no_script():
    dados = {
        'falacias': [{'nome': n, 'categoria': cat, 'definicao': d, 'explicacao': e, 'cor': CATEGORIAS[cat]}
                     for _, n, cat, d, e, _ in FALACIAS],
        'argumentos': [{'falacia': n, 'argumento': a, 'explicacao': x}
                       for _, n, _, _, _, exs in FALACIAS for a, x in exs],
    }
    bloco = ('// FALACIAS_EXEMPLO: gerado por ferramentas/labirinto/falacias.py (não edite à mão)\n'
             'const FALACIAS_EXEMPLO = ' + json.dumps(dados, ensure_ascii=False, indent=2) + ';\n'
             '// FIM FALACIAS_EXEMPLO')
    with open(SCRIPT, encoding='utf-8') as f:
        texto = f.read()
    novo, n = re.subn(r'// FALACIAS_EXEMPLO:.*?// FIM FALACIAS_EXEMPLO', lambda m: bloco, texto, flags=re.S)
    if n != 1:
        print('(sem as marcas FALACIAS_EXEMPLO no script: só os CSV foram gravados)')
        return
    with open(SCRIPT, 'w', encoding='utf-8') as f:
        f.write(novo)


if __name__ == '__main__':
    assert len({f[0] for f in FALACIAS}) == len(FALACIAS) == 24
    # o id é o nome sem acentos e com hífens, como o script da planilha calcula (idCarta)
    import unicodedata
    for i, n, *_ in FALACIAS:
        slug = re.sub(r'[^a-z0-9]+', '-', unicodedata.normalize('NFD', n).encode('ascii', 'ignore').decode().lower()).strip('-')
        assert i == slug, (i, slug)
    os.makedirs(DESTINO, exist_ok=True)
    escrever('falacias.csv', [['id', 'nome', 'definicao', 'categoria', 'cor', 'explicacao']]
             + [[i, n, d, cat, CATEGORIAS[cat], e] for i, n, cat, d, e, _ in FALACIAS])
    escrever('argumentos.csv', [['falacia', 'argumento', 'explicacao', 'id', 'autor']]
             + [[i, a, x, '', ''] for i, _, _, _, _, exs in FALACIAS for a, x in exs])
    no_script()
    print(len(FALACIAS), 'falácias,', sum(len(f[5]) for f in FALACIAS), 'argumentos →', os.path.normpath(DESTINO))
