#!/usr/bin/env python3
"""
Os ícones das 24 falácias (símbolo de uma cor só, 48×48, como as insígnias) e a insígnia do
Labirinto dos Sofistas. Grava em app/src/main/res/drawable/:

    falacia_<id>.xml           (o app pinta de azul-noite sobre o disco da cor da categoria)
    python3 ferramentas/labirinto/icones.py [pasta de prévia]

A insígnia do Labirinto fica em ferramentas/insignias/gerar.py, com as outras insígnias.
"""
import math
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(__file__), '..', 'insignias'))
import gerar as g   # noqa: E402  (circulo, vector_drawable, svg_insignia…)

circulo = g.circulo


def estrela5(cx, cy, R, r):
    pts = []
    for k in range(10):
        a = math.radians(-90 + k * 36)
        rr = R if k % 2 == 0 else r
        pts.append(f'{cx + rr * math.cos(a):.2f} {cy + rr * math.sin(a):.2f}')
    return 'M' + ' L'.join(pts) + ' Z'


def arco_com_seta(cx, cy, r, a0, a1, larg):
    """Arco (graus, sentido horário na tela) com a ponta de seta no fim: contorno preenchido."""
    pts_ext, pts_int = [], []
    n = 40
    for i in range(n + 1):
        a = math.radians(a0 + (a1 - a0) * i / n)
        pts_ext.append((cx + (r + larg / 2) * math.cos(a), cy + (r + larg / 2) * math.sin(a)))
        pts_int.append((cx + (r - larg / 2) * math.cos(a), cy + (r - larg / 2) * math.sin(a)))
    a = math.radians(a1)
    tx, ty = -math.sin(a), math.cos(a)            # tangente no sentido do arco
    px, py = cx + r * math.cos(a), cy + r * math.sin(a)
    ox, oy = math.cos(a), math.sin(a)             # para fora
    ponta = (px + tx * larg * 2.2, py + ty * larg * 2.2)
    asa1 = (px + ox * larg * 1.6, py + oy * larg * 1.6)
    asa2 = (px - ox * larg * 1.6, py - oy * larg * 1.6)
    caminho = pts_ext + [asa1, ponta, asa2] + list(reversed(pts_int))
    return 'M' + ' L'.join(f'{x:.2f} {y:.2f}' for x, y in caminho) + ' Z'


BALAO = 'M9 8 H39 A4 4 0 0 1 43 12 V28 A4 4 0 0 1 39 32 H22 L13 40 V32 H9 A4 4 0 0 1 5 28 V12 A4 4 0 0 1 9 8 Z'

ICONES = {
    'espantalho': [
        {'d': 'M15 11 H33 V12.8 H15 Z M19.2 11 L21.2 4.5 H26.8 L28.8 11 Z'},
        {'d': circulo(24, 16.5, 4.3)},
        {'d': 'M22.8 20 H25.2 V43 H22.8 Z M8.5 22.4 H39.5 V24.8 H8.5 Z M17 24.8 H31 L29 34 H19 Z'},
        {'d': 'M8.5 23.6 L5 20.6 M8.5 23.6 L5 26.6 M39.5 23.6 L43 20.6 M39.5 23.6 L43 26.6', 'stroke': 1.5},
    ],
    'falsa-causa': [
        {'d': circulo(10.5, 31, 5.5) + ' ' + circulo(37.5, 31, 5.5)},
        {'d': 'M17.5 31 H21.5 M24.5 31 H27.8', 'stroke': 2.6},
        {'d': 'M27.6 27.2 L31.6 31 L27.6 34.8 Z'},
        {'d': 'M20.4 13.4 C20.4 8.8 27.6 8.8 27.6 13 C27.6 15.9 24 16.1 24 19.3', 'stroke': 2.8},
        {'d': circulo(24, 23.2, 1.7)},
    ],
    'apelo-a-emocao': [
        {'d': 'M24 41 C14 33 6 26.5 6 18.5 C6 12.8 10.4 8.6 15.6 8.6 C19.4 8.6 22.4 10.8 24 14 '
              'C25.6 10.8 28.6 8.6 32.4 8.6 C37.6 8.6 42 12.8 42 18.5 C42 26.5 34 33 24 41 Z'},
    ],
    'falacia-da-falacia': [
        {'d': BALAO + ' M18.3 12.6 L24 18.3 L29.7 12.6 L32.5 15.4 L26.8 21.1 L32.5 26.8 L29.7 29.6 '
                      'L24 23.9 L18.3 29.6 L15.5 26.8 L21.2 21.1 L15.5 15.4 Z', 'evenodd': True},
    ],
    'ladeira-escorregadia': [
        {'d': 'M4 14 L4 42 L44 42 Z'},
        {'d': circulo(15.6, 13.6, 4.4)},
        {'d': 'M23 9 L28 11.2 M21 5.6 L26 7.8', 'stroke': 1.6},
    ],
    'ad-hominem': [
        {'d': circulo(24, 16, 8) + ' ' + circulo(24, 16, 4.8) + ' '
              'M8 43 C8 32.5 15 27 24 27 C33 27 40 32.5 40 43 Z', 'evenodd': True},
        {'d': circulo(24, 16, 2)},
        {'d': 'M24 3 V7 M24 25 V29 M11 16 H15 M33 16 H37', 'stroke': 1.8},
    ],
    'tu-quoque': [
        {'d': 'M5 14.6 H25 V10 L34.5 17.6 L25 25.2 V20.6 H5 Z'},
        {'d': 'M43 30.4 H23 V25.8 L13.5 33.4 L23 41 V36.4 H43 Z'},
    ],
    'incredulidade-pessoal': [
        {'d': 'M4 25 C11.5 13.5 36.5 13.5 44 25 C36.5 36.5 11.5 36.5 4 25 Z ' + circulo(24, 25, 7.6), 'evenodd': True},
        {'d': 'M21.2 23.2 C21.2 19.6 26.8 19.6 26.8 23 C26.8 25.3 24 25.4 24 27.8', 'stroke': 1.9},
        {'d': circulo(24, 30.6, 1.1)},
    ],
    'alegacao-especial': [
        {'d': 'M24 4 L40 9.6 V22 C40 32.4 32.8 39.6 24 44 C15.2 39.6 8 32.4 8 22 V9.6 Z '
              + estrela5(24, 22.6, 9.4, 3.9), 'evenodd': True},
    ],
    'pergunta-capciosa': [
        {'d': circulo(17, 6.6, 2.5), 'stroke': 1.8},
        {'d': 'M17 9 V30 C17 37.5 7.5 38.5 6 32.2', 'stroke': 3.2},
        {'d': 'M6 32.2 L3.8 27.4 L9.2 29.4 Z'},
        {'d': 'M28.6 15.4 C28.6 10.2 38.4 10.2 38.4 15 C38.4 18.6 33.5 18.8 33.5 23', 'stroke': 3.2},
        {'d': circulo(33.5, 28.4, 2.1)},
    ],
    'inversao-do-onus-da-prova': [
        {'d': 'M22.8 9 H25.2 V40 H22.8 Z M15 40 H33 V43.2 H15 Z'},
        {'d': 'M8 13.4 L40 21.2', 'stroke': 2.6},
        {'d': 'M8 13.4 L4.2 24.2 M8 13.4 L11.8 24.2 M40 21.2 L36.2 32 M40 21.2 L43.8 32', 'stroke': 1.2},
        {'d': 'M2.8 24.2 H13.2 C12.2 28.4 3.8 28.4 2.8 24.2 Z M34.8 32 H45.2 C44.2 36.2 35.8 36.2 34.8 32 Z'},
    ],
    'ambiguidade': [
        {'d': 'M24 44 V27 M24 27 L13 14 M24 27 L35 14', 'stroke': 3.6},
        {'d': 'M8.4 8.6 L17.6 10.6 L10.6 17.6 Z M39.6 8.6 L30.4 10.6 L37.4 17.6 Z'},
    ],
    'falacia-do-apostador': [
        {'d': 'M7 11 H25 A2.5 2.5 0 0 1 27.5 13.5 V29 A2.5 2.5 0 0 1 25 31.5 H7 A2.5 2.5 0 0 1 4.5 29 V13.5 '
              'A2.5 2.5 0 0 1 7 11 Z ' + circulo(10.5, 16.5, 2) + ' ' + circulo(16, 21.2, 2) + ' '
              + circulo(21.5, 26, 2), 'evenodd': True},
        {'d': 'M23 19 H41 A2.5 2.5 0 0 1 43.5 21.5 V37 A2.5 2.5 0 0 1 41 39.5 H23 A2.5 2.5 0 0 1 20.5 37 V21.5 '
              'A2.5 2.5 0 0 1 23 19 Z ' + circulo(26.5, 24.4, 2) + ' ' + circulo(37.5, 24.4, 2) + ' '
              + circulo(26.5, 34.2, 2) + ' ' + circulo(37.5, 34.2, 2), 'evenodd': True},
    ],
    'apelo-ao-povo': [
        {'d': circulo(10.5, 19, 4.4) + ' M2 38 C2 31 6 27.4 10.5 27.4 C15 27.4 19 31 19 38 Z'},
        {'d': circulo(37.5, 19, 4.4) + ' M29 38 C29 31 33 27.4 37.5 27.4 C42 27.4 46 31 46 38 Z'},
        {'d': circulo(24, 15, 5.6) + ' M13 40 C13 30.5 18 25.6 24 25.6 C30 25.6 35 30.5 35 40 Z'},
    ],
    'apelo-a-autoridade': [
        {'d': 'M24 8 L45 16.4 L24 24.8 L3 16.4 Z'},
        {'d': 'M12.6 20.6 V29 C12.6 34.2 35.4 34.2 35.4 29 V20.6 L24 25.2 Z'},
        {'d': 'M41.2 18 V28', 'stroke': 1.7},
        {'d': circulo(41.2, 29.8, 1.9)},
    ],
    'composicao-e-divisao': [
        {'d': ' '.join(f'M{x} {y} H{x + 8.4} V{y + 8.4} H{x} Z'
                       for x in (6, 15.8, 25.6) for y in (6, 15.8, 25.6) if (x, y) != (25.6, 25.6))},
        {'d': 'M32.4 32.4 H40.8 V40.8 H32.4 Z'},
    ],
    'nenhum-escoces-de-verdade': [
        {'d': 'M7 7 H41 V41 H7 Z M15 7 H18.4 V41 H15 Z M29.6 7 H33 V41 H29.6 Z '
              'M7 15 H41 V18.4 H7 Z M7 29.6 H41 V33 H7 Z', 'evenodd': True},
    ],
    'falacia-genetica': [
        {'d': circulo(24, 15.6, 10.4)},
        {'d': 'M21.8 24 H26.2 V34.6 H21.8 Z'},
        {'d': 'M24 34 L15.6 41.6 M24 34 L24 43 M24 34 L32.4 41.6', 'stroke': 2.4},
    ],
    'falso-dilema': [
        {'d': 'M5 11 H21 V43 H5 Z ' + circulo(17.6, 28, 1.5), 'evenodd': True},
        {'d': 'M27 11 H43 V43 H27 Z ' + circulo(30.4, 28, 1.5), 'evenodd': True},
        {'d': 'M3 43 H45', 'stroke': 1.6},
    ],
    'raciocinio-circular': [
        {'d': arco_com_seta(24, 24, 14, -60, 240, 3.8)},
    ],
    'apelo-a-natureza': [
        {'d': 'M10 38 C10 18 22 7 41 7 C41 26 30 38 10 38 Z M12.4 36.6 L38.6 9.6 L39.4 10.4 L13.2 37.4 Z',
         'evenodd': True},
        {'d': 'M10.6 37.4 L5 43', 'stroke': 2.4},
    ],
    'falacia-anedotica': [
        {'d': BALAO + ' M21.2 14.2 L25.6 12.2 H27.6 V28.6 H24 V16.8 L21.2 18 Z', 'evenodd': True},
    ],
    'atirador-do-texas': [
        {'d': circulo(24, 24, 18) + ' ' + circulo(24, 24, 13.4) + ' ' + circulo(24, 24, 9) + ' '
              + circulo(24, 24, 4.6), 'evenodd': True},
        {'d': circulo(24, 24, 1.9) + ' ' + circulo(21.2, 21.6, 1.5) + ' ' + circulo(26.4, 21, 1.5)},
    ],
    'meio-termo': [
        {'d': 'M7 27 H41 V29.6 H7 Z'},
        {'d': circulo(7, 28.3, 4.6) + ' ' + circulo(41, 28.3, 4.6)},
        {'d': 'M24 24.4 L18.6 13.6 H29.4 Z'},
    ],
}


def nome_recurso(id_falacia):
    return 'falacia_' + id_falacia.replace('-', '_')


def previa(pasta):
    """Os 24 ícones nos discos das categorias, para conferir."""
    import importlib.util
    spec = importlib.util.spec_from_file_location('falacias', os.path.join(os.path.dirname(__file__), 'falacias.py'))
    f = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(f)
    cor = {i: f.CATEGORIAS[cat] for i, _, cat, *_ in f.FALACIAS}
    nome = {i: n for i, n, *_ in f.FALACIAS}
    partes, x, y = [], 10, 10
    for k, (i, simb) in enumerate(ICONES.items()):
        desenho = [{'d': circulo(24, 24, 23.4), 'cor': cor[i]},
                   {'grupo': 0.72, 'partes': [dict(p, cor='#141A33') for p in simb]}]
        partes.append(g.svg_insignia(desenho, 96, x, y, False))
        partes.append(f'<text x="{x + 48}" y="{y + 114}" font-size="11" fill="#F2F4FF" text-anchor="middle" '
                      f'font-family="sans-serif">{nome[i]}</text>')
        x += 130
        if k % 6 == 5:
            x, y = 10, y + 136
    return (f'<svg xmlns="http://www.w3.org/2000/svg" width="790" height="{y + 10}">'
            f'<rect width="100%" height="100%" fill="#141A33"/>' + ''.join(partes) + '</svg>')


if __name__ == '__main__':
    for i, simb in ICONES.items():
        with open(os.path.join(g.DRAWABLE, nome_recurso(i) + '.xml'), 'w', encoding='utf-8') as f:
            f.write(g.vector_drawable(simb, 'ícone da falácia; a cor vem de CartaView (tint)'))
    if len(sys.argv) > 1:
        with open(os.path.join(sys.argv[1], 'falacias.svg'), 'w', encoding='utf-8') as f:
            f.write(previa(sys.argv[1]))
    print(len(ICONES), 'ícones de falácias gravados em', g.DRAWABLE)
