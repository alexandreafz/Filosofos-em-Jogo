#!/usr/bin/env python3
"""
Desenha as insígnias do jogo (símbolo de uma cor só, em 48×48) e grava:
  - app/src/main/res/drawable/insignia_*.xml   (VectorDrawable que o app usa)
  - planilha/FilosofosEmJogo.gs, entre as marcas INSIGNIAS_PNG: as cinco em PNG (base64), para o
    ranking da escola mostrar a insígnia de cada dupla (precisa do inkscape)
  - <pasta de prévia>/insignias.svg            (as cinco nos discos coloridos, para conferir)

    python3 ferramentas/insignias/gerar.py [pasta de prévia]

Cada insígnia sai completa em insignia_<nome>_cor.xml (disco de bronze, prata ou ouro, já colorido);
na que falta conquistar o app põe o selo insignia_cadeado.xml no canto. Buracos (olhos da coruja, miolo da chama) usam
fillType evenOdd.
"""
import base64
import math
import os
import re
import subprocess
import sys
import tempfile

RAIZ = os.path.normpath(os.path.join(os.path.dirname(__file__), '..', '..'))
DRAWABLE = os.path.join(RAIZ, 'app', 'src', 'main', 'res', 'drawable')


def circulo(cx, cy, r):
    return (f'M{cx - r:.2f} {cy:.2f} a{r:.2f} {r:.2f} 0 1 0 {2 * r:.2f} 0 '
            f'a{r:.2f} {r:.2f} 0 1 0 {-2 * r:.2f} 0 Z')


def folha(bx, by, ang, comp, larg):
    """Folha pontuda saindo de (bx, by) na direção ang (graus, y para baixo)."""
    dx, dy = math.cos(math.radians(ang)), math.sin(math.radians(ang))
    tx, ty = bx + dx * comp, by + dy * comp
    mx, my = bx + dx * comp / 2, by + dy * comp / 2
    px, py = -dy * larg, dx * larg
    return (f'M{bx:.2f} {by:.2f} Q{mx + px:.2f} {my + py:.2f} {tx:.2f} {ty:.2f} '
            f'Q{mx - px:.2f} {my - py:.2f} {bx:.2f} {by:.2f} Z')


def louros():
    """Dois ramos em arco, abertos em cima, com folhas dos dois lados."""
    cx, cy, r = 24, 23, 14.2
    caules, folhas = [], []
    for lado in (-1, 1):
        # do pé do arco (embaixo) até o alto, de um lado
        inicio, fim = 100, 232
        pts = []
        for i in range(0, 41):
            a = inicio + (fim - inicio) * i / 40
            a = a if lado < 0 else 180 - a
            pts.append((cx + r * math.cos(math.radians(a)), cy + r * math.sin(math.radians(a))))
        caules.append('M' + ' L'.join(f'{x:.2f} {y:.2f}' for x, y in pts))
        for k in range(6):
            t = 0.08 + k * 0.165
            a = inicio + (fim - inicio) * t
            a = a if lado < 0 else 180 - a
            bx, by = cx + r * math.cos(math.radians(a)), cy + r * math.sin(math.radians(a))
            # direção da tangente, subindo pelo arco
            tang = a + (90 if lado < 0 else -90)
            comp = 7.4 - k * 0.3
            folhas.append(folha(bx, by, tang - lado * 42, comp, 2.4))   # para fora
            folhas.append(folha(bx, by, tang + lado * 30, comp - 1.4, 2.0))   # para dentro
        # folha da ponta
        a = fim if lado < 0 else 180 - fim
        bx, by = cx + r * math.cos(math.radians(a)), cy + r * math.sin(math.radians(a))
        folhas.append(folha(bx, by, a + (90 if lado < 0 else -90), 7, 2.2))
    fita = ('M21.2 36.2 L26.8 36.2 L28.6 42 L26.4 40.6 L24 42.6 L21.6 40.6 L19.4 42 Z')
    return [
        {'d': ' '.join(caules), 'stroke': 1.5},
        {'d': ' '.join(folhas)},
        {'d': fita},
    ]


SIMBOLOS = {
    # Curioso: o espanto, a pergunta
    'curioso': [
        {'d': 'M18.2 18.4 C18.2 11.6 30 11.4 30 18.6 C30 23.6 24 23.9 24 29.4', 'stroke': 4.6},
        {'d': circulo(24, 36.4, 2.9)},
    ],
    # Aprendiz: a lanterna de Diógenes
    'aprendiz': [
        {'d': circulo(24, 8.2, 2.4), 'stroke': 1.8},
        {'d': 'M17.6 15.2 L30.4 15.2 L28.2 10.8 L19.8 10.8 Z'},
        {'d': 'M17.8 16.8 H30.2 V33.4 H17.8 Z M24 16.8 V18.4', 'stroke': 2.2},
        {'d': 'M24 19.6 C27.3 23 27.7 26.6 26.3 28.7 C25.7 29.7 24.9 30.3 24 30.3 C23.1 30.3 22.3 29.7 21.7 28.7 '
              'C20.3 26.6 20.7 23 24 19.6 Z'},
        {'d': 'M15.8 34.8 H32.2 L30.4 38.6 H17.6 Z'},
    ],
    # Avançado: a tocha do esclarecimento
    'avancado': [
        {'d': 'M24 4.4 C27.2 8.6 31.6 11.6 31.6 16.9 C31.6 20.7 28.4 23.2 24 23.2 C19.6 23.2 16.4 20.7 16.4 16.9 '
              'C16.4 13.3 18.7 11 20.6 8.9 C20.6 12 21.8 13.7 23.4 14.3 C22.7 10.6 23 7.6 24 4.4 Z '
              'M24 13.8 C25.7 15.9 27.1 17.3 27.1 19 C27.1 20.6 25.8 21.5 24 21.5 C22.2 21.5 20.9 20.6 20.9 19 '
              'C20.9 17.3 22.3 15.9 24 13.8 Z', 'evenodd': True},
        {'d': 'M16.2 24.6 H31.8 L29.6 28.8 H18.4 Z'},
        {'d': 'M19.8 29.8 H28.2 L25.7 43.2 H22.3 Z'},
    ],
    # Mestre: a coroa de louros
    'mestre': louros(),
    # Mestre em todas as trilhas: a coruja de Minerva
    'coruja': [
        {'d': 'M13.6 12.4 L18.6 17.2 C21.9 15.9 26.1 15.9 29.4 17.2 L34.4 12.4 L33.6 20.6 C35.9 23.6 36.8 27 36.8 30.2 '
              'C36.8 37.4 31.2 42.4 24 42.4 C16.8 42.4 11.2 37.4 11.2 30.2 C11.2 27 12.1 23.6 14.4 20.6 Z '
              + circulo(19.2, 25.4, 4.7) + ' ' + circulo(28.8, 25.4, 4.7) + ' '
              'M22.5 29.2 L25.5 29.2 L24 32.4 Z '
              'M18.6 35 L21.3 37.1 L24 35 L26.7 37.1 L29.4 35 L29.4 36.6 L26.7 38.7 L24 36.6 L21.3 38.7 L18.6 36.6 Z',
         'evenodd': True},
        {'d': circulo(19.6, 25.8, 2.2) + ' ' + circulo(28.4, 25.8, 2.2)},
    ],
}


# ------------------------------------------------------------------ discos e cores

def radial(cx, cy, r, paradas):
    return {'tipo': 'radial', 'cx': cx, 'cy': cy, 'r': r, 'paradas': paradas}


def linear(x1, y1, x2, y2, paradas):
    return {'tipo': 'linear', 'x1': x1, 'y1': y1, 'x2': x2, 'y2': y2, 'paradas': paradas}


def metal(claro, base, escuro, aro, simbolo, nome):
    """Disco de metal (bronze ou prata): brilho no alto à esquerda, aro com relevo e o símbolo."""
    return [
        {'d': circulo(24, 24, 23.4), 'fill': linear(8, 4, 40, 44, [(0, aro), (0.5, escuro), (1, aro)])},
        {'d': circulo(24, 24, 20.6), 'fill': radial(17, 14, 30, [(0, claro), (0.55, base), (1, escuro)])},
        {'d': circulo(24, 24, 20.6), 'stroke': 0.6, 'cor': claro},
        {'grupo': 0.70, 'partes': [dict(p, cor=simbolo) for p in SIMBOLOS[nome]]},
    ]


def estrela(cx, cy, r):
    """Brilho de quatro pontas."""
    q = r * 0.22
    return (f'M{cx} {cy - r} Q{cx + q} {cy - q} {cx + r} {cy} Q{cx + q} {cy + q} {cx} {cy + r} '
            f'Q{cx - q} {cy + q} {cx - r} {cy} Q{cx - q} {cy - q} {cx} {cy - r} Z')


def coruja_de_ouro():
    """
    A insígnia máxima, a mais rica: coroa de raios de sol, aro de ouro em relevo, coroa de louros
    gravada em volta e a coruja azul-noite no centro, com olhos de ouro e brilhos.
    """
    raios = []
    for k in range(32):
        a = math.radians(k * 11.25 - 90)
        r1 = 24 if k % 2 == 0 else 22.4
        abre = math.radians(4.2)
        p1 = (24 + 19.6 * math.cos(a - abre), 24 + 19.6 * math.sin(a - abre))
        p2 = (24 + r1 * math.cos(a), 24 + r1 * math.sin(a))
        p3 = (24 + 19.6 * math.cos(a + abre), 24 + 19.6 * math.sin(a + abre))
        raios.append(f'M{p1[0]:.2f} {p1[1]:.2f} L{p2[0]:.2f} {p2[1]:.2f} L{p3[0]:.2f} {p3[1]:.2f} Z')
    noite = '#17204A'
    owl = SIMBOLOS['coruja']
    louro = '#A8700A'
    return [
        {'d': ' '.join(raios), 'fill': radial(24, 24, 24, [(0.78, '#FFEB8C'), (1, '#F2AE17')])},
        {'d': circulo(24, 24, 21.2), 'fill': linear(6, 4, 42, 44, [(0, '#FFF1A8'), (0.35, '#E3A21A'),
                                                                     (0.65, '#B87408'), (1, '#FFDB63')])},
        {'d': circulo(24, 24, 19.0), 'fill': radial(18, 15, 26, [(0, '#FFFBE0'), (0.35, '#FFE071'),
                                                                   (0.75, '#F2B526'), (1, '#C98A0C')])},
        {'d': circulo(24, 24, 19.0), 'stroke': 0.6, 'cor': '#FFF8D6'},
        {'grupo': 1.04, 'dy': 0.6, 'partes': [dict(p, cor=louro) for p in SIMBOLOS['mestre']]},
        {'grupo': 0.68, 'dy': -0.8, 'partes': [
            dict(owl[0], cor=noite),
            dict(owl[1], cor=noite),
            {'d': circulo(20.3, 24.8, 0.85) + ' ' + circulo(29.1, 24.8, 0.85), 'cor': '#FFFFFF'},
        ]},
        {'d': estrela(36.2, 10.8, 3.4) + ' ' + estrela(10.6, 35.6, 2.2) + ' ' + estrela(39.4, 34.6, 1.6)
              + ' ' + estrela(12.4, 12.6, 1.4), 'cor': '#FFFFFF'},
    ]


def agora():
    """
    A Ágora, o segundo nível do jogo: templo grego de mármore num disco azul profundo com aro de
    ouro em relevo, os dois balões de fala das duplas (azul-claro e laranja) e brilhos.
    """
    marmore = linear(14, 16, 34, 38, [(0, '#FFFFFF'), (1, '#C9D2E8')])
    ouro = '#F7C948'
    templo = ('M13.6 22.2 L24 15.6 L34.4 22.2 Z '            # frontão
              'M13.2 22.9 H34.8 V25.1 H13.2 Z '              # entablamento
              'M15.2 25.9 H18 V33.4 H15.2 Z M20.1 25.9 H22.9 V33.4 H20.1 Z '
              'M25.1 25.9 H27.9 V33.4 H25.1 Z M30 25.9 H32.8 V33.4 H30 Z '   # quatro colunas
              'M13.4 33.9 H34.6 V35.6 H13.4 Z M11.8 36.1 H36.2 V38 H11.8 Z')  # degraus
    balao_esq = 'M11.6 7.6 H19.6 A2.2 2.2 0 0 1 21.8 9.8 V12.4 A2.2 2.2 0 0 1 19.6 14.6 H16.4 L13.8 16.6 V14.6 H11.6 A2.2 2.2 0 0 1 9.4 12.4 V9.8 A2.2 2.2 0 0 1 11.6 7.6 Z'
    balao_dir = 'M28.4 7.6 H36.4 A2.2 2.2 0 0 1 38.6 9.8 V12.4 A2.2 2.2 0 0 1 36.4 14.6 H34.2 V16.6 L31.6 14.6 H28.4 A2.2 2.2 0 0 1 26.2 12.4 V9.8 A2.2 2.2 0 0 1 28.4 7.6 Z'
    return [
        {'d': circulo(24, 24, 23.6), 'fill': linear(6, 4, 42, 44, [(0, '#FFF1A8'), (0.35, '#E3A21A'),
                                                                     (0.65, '#B87408'), (1, '#FFDB63')])},
        {'d': circulo(24, 24, 21.0), 'fill': radial(19, 15, 28, [(0, '#4A6BD0'), (0.5, '#203A8C'), (1, '#0C1640')])},
        {'d': circulo(24, 24, 21.0), 'stroke': 0.7, 'cor': '#FFE08A'},
        {'d': circulo(24, 24, 19.2), 'stroke': 0.35, 'cor': '#F7C948'},
        {'d': templo, 'fill': marmore},
        {'d': circulo(24, 20.2, 1.2), 'cor': ouro},
        {'d': 'M13.2 22.9 H34.8 V23.5 H13.2 Z', 'cor': ouro},
        {'d': balao_esq, 'cor': '#4FC3F7'},
        {'d': balao_dir, 'cor': '#F7A928'},
        {'d': estrela(38.8, 30.2, 2.0) + ' ' + estrela(9.6, 30.6, 1.5) + ' ' + estrela(24, 41.2, 1.3), 'cor': '#FFFFFF'},
    ]


def arco(cx, cy, r, a0, a1):
    """Arco de circunferência de a0 a a1 graus (sentido horário na tela), como caminho para traço."""
    x0, y0 = cx + r * math.cos(math.radians(a0)), cy + r * math.sin(math.radians(a0))
    x1, y1 = cx + r * math.cos(math.radians(a1)), cy + r * math.sin(math.radians(a1))
    grande = 1 if (a1 - a0) % 360 > 180 else 0
    return f'M{x0:.2f} {y0:.2f} A{r} {r} 0 {grande} 1 {x1:.2f} {y1:.2f}'


def labirinto():
    """
    O Labirinto dos Sofistas, o terceiro nível: labirinto circular de ouro (anéis com passagens que
    não se alinham) num disco verde-esmeralda profundo, aro de ouro em relevo e brilhos.
    """
    ouro = '#F7C948'
    aneis = []
    for r, porta in ((16.4, -90), (12.6, 90), (8.8, -30), (5.0, 150)):
        aneis.append(arco(24, 24, r, porta + 16, porta + 360 - 16))
    # paredes que ligam os anéis, como num labirinto
    paredes = 'M24 7.6 V11.4 M24 36.6 V40.4 M31.6 19.6 L34.9 17.7 M14.2 29.4 L17.4 27.6 M19.7 30.3 L17.8 33.6'
    return [
        {'d': circulo(24, 24, 23.6), 'fill': linear(6, 4, 42, 44, [(0, '#FFF1A8'), (0.35, '#E3A21A'),
                                                                     (0.65, '#B87408'), (1, '#FFDB63')])},
        {'d': circulo(24, 24, 21.0), 'fill': radial(19, 15, 28, [(0, '#3FC1A8'), (0.5, '#127A6A'), (1, '#063A33')])},
        {'d': circulo(24, 24, 21.0), 'stroke': 0.7, 'cor': '#FFE08A'},
        {'d': ' '.join(aneis), 'stroke': 1.8, 'cor': ouro},
        {'d': paredes, 'stroke': 1.8, 'cor': ouro},
        {'d': circulo(24, 24, 2.2), 'cor': '#FFFFFF'},
        {'d': estrela(38.2, 10.4, 2.2) + ' ' + estrela(9.4, 38.4, 1.6), 'cor': '#FFFFFF'},
    ]


def pena(cx, cy, ang, comp=34, larg=4.6):
    """
    Pena de escrever com a ponta (o bico) em (cx, cy), apontando para baixo e inclinada ang graus:
    a pluma ocupa a parte de cima e a haste desce até o bico. Devolve contorno da pluma e haste.
    """
    pts = []
    topo, base = -comp, -comp * 0.3          # a pluma vai do topo até 30% do comprimento acima do bico
    n = 28
    for i in range(n + 1):
        t = i / n
        y = topo + (base - topo) * t
        pts.append((larg * math.sin(math.pi * t) ** 0.8 * (1 - 0.25 * t), y))
    for i in range(n, -1, -1):
        t = i / n
        y = topo + (base - topo) * t
        pts.append((-larg * 0.55 * math.sin(math.pi * t) ** 0.8, y))
    a = math.radians(ang)
    rot = lambda x, y: (cx + x * math.cos(a) - y * math.sin(a), cy + x * math.sin(a) + y * math.cos(a))
    contorno = 'M' + ' L'.join(f'{px:.2f} {py:.2f}' for px, py in (rot(x, y) for x, y in pts)) + ' Z'
    h1, h2 = rot(0, topo + 1.5), rot(0, 0)
    haste = f'M{h1[0]:.2f} {h1[1]:.2f} L{h2[0]:.2f} {h2[1]:.2f}'
    return contorno, haste


def escola_de_atenas():
    """
    A Escola de Atenas, o quarto nível (o RPG): arco clássico de ouro, como o do quadro de Rafael, e
    duas penas cruzadas (a batalha de ideias) num disco bordô, com aro de ouro em relevo e brilhos.
    """
    ouro = '#F7C948'
    p1, h1 = pena(16.6, 39.5, 30)
    p2, h2 = pena(31.4, 39.5, -30)
    arco = 'M11.5 34 V20 A12.5 12.5 0 0 1 36.5 20 V34'
    return [
        {'d': circulo(24, 24, 23.6), 'fill': linear(6, 4, 42, 44, [(0, '#FFF1A8'), (0.35, '#E3A21A'),
                                                                     (0.65, '#B87408'), (1, '#FFDB63')])},
        {'d': circulo(24, 24, 21.0), 'fill': radial(19, 15, 28, [(0, '#C2384B'), (0.5, '#7A1424'), (1, '#3A0710')])},
        {'d': circulo(24, 24, 21.0), 'stroke': 0.7, 'cor': '#FFE08A'},
        {'d': arco, 'stroke': 2.4, 'cor': ouro},
        {'d': 'M9 34.4 H39 V36.6 H9 Z', 'cor': ouro},
        {'d': p1 + ' ' + p2, 'fill': linear(16, 12, 32, 40, [(0, '#FFFFFF'), (1, '#E6D9C2')])},
        {'d': h1 + ' ' + h2, 'stroke': 0.9, 'cor': '#B87408'},
        {'d': estrela(36.4, 11.2, 2.3) + ' ' + estrela(11.4, 12.4, 1.5) + ' ' + estrela(24, 41, 1.4), 'cor': '#FFFFFF'},
    ]


def cadeado():
    """Selo de "a conquistar": cadeado branco num círculo azul-noite com aro claro."""
    return [
        {'d': circulo(24, 24, 22), 'cor': '#141A33'},
        {'d': circulo(24, 24, 22), 'stroke': 3, 'cor': '#F2F4FF'},
        {'d': 'M17 23 V18.5 C17 10.5 31 10.5 31 18.5 V23', 'stroke': 3.6, 'cor': '#F2F4FF'},
        {'d': 'M13.5 22 H34.5 V36.5 H13.5 Z ' + circulo(24, 28, 2.4), 'cor': '#F2F4FF', 'evenodd': True},
    ]


# disco claro, base, escuro, aro e símbolo: bronze para as duas primeiras patentes, prata para as duas
# seguintes (a de Mestre mais clara); o ouro é só da coruja
INSIGNIAS = {
    'curioso': metal('#E9A36C', '#A8642F', '#6E3B16', '#D9965E', '#2A1608', 'curioso'),
    'aprendiz': metal('#F6C394', '#C9844A', '#8A5226', '#EDBA8A', '#2A1A0C', 'aprendiz'),
    'avancado': metal('#F4F6FA', '#A9B3C4', '#6F7A8E', '#DCE2EC', '#1E2648', 'avancado'),
    'mestre': metal('#FFFFFF', '#CDD5E2', '#8A95A9', '#FFFFFF', '#141A33', 'mestre'),
    'coruja': coruja_de_ouro(),
    'agora': agora(),
    'labirinto': labirinto(),
    'escola': escola_de_atenas(),
}

# ------------------------------------------------------------------ saída: VectorDrawable

def vd_cor(p, chave):
    cor = p.get(chave) or p.get('cor')
    if cor is None or isinstance(cor, dict):
        return None
    return '#FF' + cor.lstrip('#').upper()


def vd_gradiente(g):
    if g['tipo'] == 'radial':
        attrs = (f'android:type="radial" android:centerX="{g["cx"]}" android:centerY="{g["cy"]}" '
                 f'android:gradientRadius="{g["r"]}"')
    else:
        attrs = (f'android:type="linear" android:startX="{g["x1"]}" android:startY="{g["y1"]}" '
                 f'android:endX="{g["x2"]}" android:endY="{g["y2"]}"')
    itens = ''.join(f'<item android:offset="{o}" android:color="#FF{c.lstrip("#").upper()}"/>' for o, c in g['paradas'])
    return f'<aapt:attr name="android:fillColor"><gradient {attrs}>{itens}</gradient></aapt:attr>'


def vd_partes(partes, recuo='    '):
    out = []
    for p in partes:
        if 'grupo' in p:
            out.append(f'{recuo}<group android:pivotX="24" android:pivotY="24" android:scaleX="{p["grupo"]}"'
                       f' android:scaleY="{p["grupo"]}" android:translateY="{p.get("dy", 0)}">')
            out += vd_partes(p['partes'], recuo + '    ')
            out.append(f'{recuo}</group>')
        elif 'stroke' in p:
            out.append(f'{recuo}<path android:pathData="{p["d"]}" android:strokeColor="{vd_cor(p, "cor") or "#FFFFFFFF"}"'
                       f' android:strokeWidth="{p["stroke"]}" android:strokeLineCap="round"'
                       ' android:strokeLineJoin="round" />')
        else:
            tipo = ' android:fillType="evenOdd"' if p.get('evenodd') else ''
            if isinstance(p.get('fill'), dict):
                out.append(f'{recuo}<path android:pathData="{p["d"]}"{tipo}>{vd_gradiente(p["fill"])}</path>')
            else:
                out.append(f'{recuo}<path android:pathData="{p["d"]}" android:fillColor="{vd_cor(p, "fill") or "#FFFFFFFF"}"{tipo} />')
    return out


def vector_drawable(partes, comentario):
    return '\n'.join([
        '<?xml version="1.0" encoding="utf-8"?>',
        f'<!-- gerado por ferramentas/insignias/gerar.py; {comentario} -->',
        '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
        '    xmlns:aapt="http://schemas.android.com/aapt"',
        '    android:width="48dp" android:height="48dp"',
        '    android:viewportWidth="48" android:viewportHeight="48">',
    ] + vd_partes(partes) + ['</vector>']) + '\n'


# ------------------------------------------------------------------ saída: SVG (prévia e PNG do ranking)

IDS = iter(range(10 ** 6))   # ids de gradiente únicos na prévia (várias insígnias no mesmo SVG)


def svg_partes(partes, defs):
    out = []
    for p in partes:
        if 'grupo' in p:
            out.append(f'<g transform="translate(24,{24 + p.get("dy", 0)}) scale({p["grupo"]}) translate(-24,-24)">')
            out += svg_partes(p['partes'], defs)
            out.append('</g>')
            continue
        cor = p.get('fill') or p.get('cor') or '#FFFFFF'
        if isinstance(cor, dict):
            gid = f'g{next(IDS)}'
            paradas = ''.join(f'<stop offset="{o}" stop-color="{c}"/>' for o, c in cor['paradas'])
            if cor['tipo'] == 'radial':
                defs.append(f'<radialGradient id="{gid}" gradientUnits="userSpaceOnUse" cx="{cor["cx"]}" cy="{cor["cy"]}" '
                            f'r="{cor["r"]}">{paradas}</radialGradient>')
            else:
                defs.append(f'<linearGradient id="{gid}" gradientUnits="userSpaceOnUse" x1="{cor["x1"]}" y1="{cor["y1"]}" '
                            f'x2="{cor["x2"]}" y2="{cor["y2"]}">{paradas}</linearGradient>')
            cor = f'url(#{gid})'
        if 'stroke' in p:
            out.append(f'<path d="{p["d"]}" fill="none" stroke="{cor}" stroke-width="{p["stroke"]}" '
                       'stroke-linecap="round" stroke-linejoin="round"/>')
        else:
            regra = ' fill-rule="evenodd"' if p.get('evenodd') else ''
            out.append(f'<path d="{p["d"]}" fill="{cor}"{regra}/>')
    return out


def svg_insignia(partes, tam, x=0, y=0, sozinha=True):
    defs = []
    corpo = svg_partes(partes, defs)
    g = f'<g transform="translate({x},{y}) scale({tam / 48})"><defs>{"".join(defs)}</defs>{"".join(corpo)}</g>'
    if sozinha:
        return f'<svg xmlns="http://www.w3.org/2000/svg" width="{tam}" height="{tam}">{g}</svg>'
    return g


def png_no_script():
    """Grava as cinco insígnias (PNG 96 px, base64) no Apps Script, entre as marcas."""
    script = os.path.join(RAIZ, 'planilha', 'FilosofosEmJogo.gs')
    linhas = []
    with tempfile.TemporaryDirectory() as tmp:
        for nome, partes in INSIGNIAS.items():
            svg, png = os.path.join(tmp, nome + '.svg'), os.path.join(tmp, nome + '.png')
            with open(svg, 'w', encoding='utf-8') as f:
                f.write(svg_insignia(partes, 96))
            subprocess.run(['inkscape', svg, '--export-type=png', '--export-filename=' + png, '-w', '96'],
                           check=True, capture_output=True)
            with open(png, 'rb') as f:
                linhas.append(f"  '{base64.b64encode(f.read()).decode()}',   // {nome}")
    with open(script, encoding='utf-8') as f:
        texto = f.read()
    bloco = ('// INSIGNIAS_PNG: gerado por ferramentas/insignias/gerar.py (não edite à mão)\n'
             'const INSIGNIAS_PNG = [\n' + '\n'.join(linhas) + '\n];\n// FIM INSIGNIAS_PNG')
    novo, n = re.subn(r'// INSIGNIAS_PNG:.*?// FIM INSIGNIAS_PNG', lambda m: bloco, texto, flags=re.S)
    if n != 1:
        sys.exit('não achei as marcas INSIGNIAS_PNG em ' + script)
    with open(script, 'w', encoding='utf-8') as f:
        f.write(novo)


def svg_previa():
    """As cinco insígnias em dois tamanhos e a versão a conquistar, no fundo do app."""
    partes, x = [], 10
    for nome, desenho in INSIGNIAS.items():
        partes.append(svg_insignia(desenho, 104, x, 10, False))
        partes.append(svg_insignia(desenho, 40, x, 126, False))
        partes.append(svg_insignia(desenho, 104, x, 176, False))
        partes.append(svg_insignia(cadeado(), 40, x + 66, 242, False))
        x += 118
    return (f'<svg xmlns="http://www.w3.org/2000/svg" width="{x}" height="290">'
            f'<rect width="100%" height="100%" fill="#141A33"/>' + ''.join(partes) + '</svg>')


if __name__ == '__main__':
    for nome, partes in INSIGNIAS.items():
        with open(os.path.join(DRAWABLE, f'insignia_{nome}_cor.xml'), 'w', encoding='utf-8') as f:
            f.write(vector_drawable(partes, 'insígnia conquistada, já com o disco e as cores'))
    with open(os.path.join(DRAWABLE, 'insignia_cadeado.xml'), 'w', encoding='utf-8') as f:
        f.write(vector_drawable(cadeado(), 'selo de "a conquistar", no canto da insígnia'))
    png_no_script()
    if len(sys.argv) > 1:
        with open(os.path.join(sys.argv[1], 'insignias.svg'), 'w', encoding='utf-8') as f:
            f.write(svg_previa())
    print('insígnias gravadas em', DRAWABLE)
