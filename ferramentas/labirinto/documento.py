#!/usr/bin/env python3
"""
Gera o documento das falácias do Labirinto dos Sofistas, com respostas, para o professor:

    python3 ferramentas/labirinto/documento.py

Grava labirinto-dos-sofistas-falacias.odt (e o .pdf, pelo LibreOffice) na pasta do projeto. O ODT é
montado à mão (zip com content.xml), com os ícones das falácias embutidos como PNG (inkscape).
"""
import importlib.util
import os
import subprocess
import sys
import tempfile
import zipfile
from xml.sax.saxutils import escape

AQUI = os.path.dirname(os.path.abspath(__file__))
RAIZ = os.path.normpath(os.path.join(AQUI, '..', '..'))
SAIDA = os.path.join(RAIZ, 'labirinto-dos-sofistas-falacias.odt')


def carregar(nome, arquivo):
    spec = importlib.util.spec_from_file_location(nome, os.path.join(AQUI, arquivo))
    m = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(m)
    return m


falacias = carregar('falacias', 'falacias.py')
icones = carregar('icones', 'icones.py')
g = icones.g

NOMES_CATEGORIA = {
    'Ataque à pessoa': 'ataca quem argumenta, e não o argumento',
    'Apelo indevido': 'troca as razões por sentimento, multidão, fama ou natureza',
    'Causa e acaso': 'tira conclusões erradas sobre causas, chances e dados',
    'Truque de debate': 'distorce, desvia ou prende a discussão',
}

COR_NOME = {'Ataque à pessoa': 'coral', 'Apelo indevido': 'laranja', 'Causa e acaso': 'azul',
            'Truque de debate': 'lilás'}

ESTILOS = """
<office:automatic-styles>
  <style:style style:name="Titulo" style:family="paragraph">
    <style:paragraph-properties fo:margin-bottom="0.15cm"/>
    <style:text-properties fo:font-size="24pt" fo:font-weight="bold" fo:color="#1E2648"/>
  </style:style>
  <style:style style:name="Subtitulo" style:family="paragraph">
    <style:paragraph-properties fo:margin-bottom="0.5cm"/>
    <style:text-properties fo:font-size="13pt" fo:color="#B87408" fo:font-weight="bold"/>
  </style:style>
  <style:style style:name="Corpo" style:family="paragraph">
    <style:paragraph-properties fo:margin-bottom="0.2cm" fo:text-align="justify" fo:line-height="125%"/>
    <style:text-properties fo:font-size="10.5pt" fo:color="#222222"/>
  </style:style>
  <style:style style:name="Secao" style:family="paragraph">
    <style:paragraph-properties fo:margin-top="0.5cm" fo:margin-bottom="0.2cm" fo:keep-with-next="always"/>
    <style:text-properties fo:font-size="15pt" fo:font-weight="bold" fo:color="#1E2648"/>
  </style:style>
  <style:style style:name="Falacia" style:family="paragraph">
    <style:paragraph-properties fo:margin-top="0.45cm" fo:margin-bottom="0.05cm" fo:keep-with-next="always"
      fo:border-top="0.6pt solid #D5DAEA" fo:padding-top="0.25cm"/>
    <style:text-properties fo:font-size="14pt" fo:font-weight="bold" fo:color="#1E2648"/>
  </style:style>
  <style:style style:name="Categoria" style:family="paragraph">
    <style:paragraph-properties fo:margin-bottom="0.15cm" fo:keep-with-next="always"/>
    <style:text-properties fo:font-size="9.5pt" fo:font-weight="bold" fo:color="#6F7A8E" fo:letter-spacing="0.02cm"/>
  </style:style>
  <style:style style:name="Definicao" style:family="paragraph">
    <style:paragraph-properties fo:margin-bottom="0.15cm" fo:keep-with-next="always"/>
    <style:text-properties fo:font-size="11.5pt" fo:font-style="italic" fo:color="#1E2648"/>
  </style:style>
  <style:style style:name="Rotulo" style:family="paragraph">
    <style:paragraph-properties fo:margin-top="0.15cm" fo:margin-bottom="0.05cm" fo:keep-with-next="always"/>
    <style:text-properties fo:font-size="9.5pt" fo:font-weight="bold" fo:color="#B87408"/>
  </style:style>
  <style:style style:name="Argumento" style:family="paragraph">
    <style:paragraph-properties fo:margin-left="0.5cm" fo:margin-bottom="0.08cm" fo:background-color="#F4F6FC"
      fo:padding="0.15cm" fo:keep-with-next="always"/>
    <style:text-properties fo:font-size="10.5pt" fo:color="#222222"/>
  </style:style>
  <style:style style:name="Resposta" style:family="paragraph">
    <style:paragraph-properties fo:margin-left="0.5cm" fo:margin-bottom="0.2cm"/>
    <style:text-properties fo:font-size="10pt" fo:color="#2E6B3A"/>
  </style:style>
  <style:style style:name="Credito" style:family="paragraph">
    <style:paragraph-properties fo:margin-top="0.6cm"/>
    <style:text-properties fo:font-size="8.5pt" fo:font-style="italic" fo:color="#6F7A8E"/>
  </style:style>
  <style:style style:name="N" style:family="text"><style:text-properties fo:font-weight="bold"/></style:style>
  <style:style style:name="Icone" style:family="graphic">
    <style:graphic-properties style:wrap="none" style:vertical-pos="middle" style:vertical-rel="text"
      style:horizontal-pos="left" style:horizontal-rel="paragraph"/>
  </style:style>
  <style:style style:name="Quebra" style:family="paragraph">
    <style:paragraph-properties fo:break-before="page"/>
  </style:style>
</office:automatic-styles>
"""


def p(estilo, texto):
    return f'<text:p text:style-name="{estilo}">{texto}</text:p>'


def png_do_icone(id_falacia, cor, pasta):
    desenho = [{'d': icones.circulo(24, 24, 23.4), 'cor': cor},
               {'grupo': 0.72, 'partes': [dict(x, cor='#141A33') for x in icones.ICONES[id_falacia]]}]
    svg, png = os.path.join(pasta, id_falacia + '.svg'), os.path.join(pasta, id_falacia + '.png')
    with open(svg, 'w', encoding='utf-8') as f:
        f.write(g.svg_insignia(desenho, 160))
    subprocess.run(['inkscape', svg, '--export-type=png', '--export-filename=' + png, '-w', '160'],
                   check=True, capture_output=True)
    return png


def main():
    corpo, imagens = [], {}
    corpo.append(p('Titulo', 'Labirinto dos Sofistas'))
    corpo.append(p('Subtitulo', 'As 24 falácias do nível 3 do Filósofos em Jogo, com os argumentos e as respostas'))
    corpo.append(p('Corpo', 'Os sofistas eram mestres em vencer discussões com truques. No Labirinto dos Sofistas, '
                   'cada dupla esconde uma falácia num argumento e precisa desmascarar a falácia da outra dupla: '
                   'desmascarar vale 2 pontos, e enganar a outra dupla vale +1. Este documento traz, para cada '
                   'falácia, a definição curta (a da carta), uma explicação e os dois argumentos de exemplo que '
                   'vêm no app, com a resposta: por que o argumento comete aquela falácia. Os números são os '
                   'das cartas originais (pasta jogo-das-falacias).'))
    corpo.append(p('Corpo', 'Os alunos podem escrever novos argumentos pelo formulário "Labirinto: criar argumento"; '
                   'o professor valida na aba Argumentos da planilha de gestão.'))
    corpo.append(p('Secao', 'As quatro categorias'))
    for cat, cor in falacias.CATEGORIAS.items():
        n = sum(1 for f in falacias.FALACIAS if f[2] == cat)
        corpo.append(p('Corpo', f'<text:span text:style-name="N">{escape(cat)}</text:span> ({n} falácias, '
                       f'disco {COR_NOME[cat]}): {escape(NOMES_CATEGORIA[cat])}.'))

    with tempfile.TemporaryDirectory() as tmp:
        for cat in falacias.CATEGORIAS:
            corpo.append(f'<text:p text:style-name="Quebra"/>')
            corpo.append(p('Secao', escape(cat)))
            for (i, nome, c, definicao, explicacao, exemplos) in [f for f in falacias.FALACIAS if f[2] == cat]:
                n = [f[0] for f in falacias.FALACIAS].index(i) + 1
                png = png_do_icone(i, falacias.CATEGORIAS[c], tmp)
                with open(png, 'rb') as f:
                    imagens[f'Pictures/{i}.png'] = f.read()
                quadro = (f'<draw:frame draw:style-name="Icone" draw:name="{i}" text:anchor-type="as-char" '
                          f'svg:width="1.1cm" svg:height="1.1cm"><draw:image xlink:href="Pictures/{i}.png" '
                          f'xlink:type="simple" xlink:show="embed" xlink:actuate="onLoad"/></draw:frame>')
                corpo.append(p('Falacia', f'{quadro}<text:s/> {n}. {escape(nome)}'))
                corpo.append(p('Categoria', escape(c.upper())))
                corpo.append(p('Definicao', escape(definicao)))
                corpo.append(p('Corpo', escape(explicacao)))
                for k, (arg, porque) in enumerate(exemplos, 1):
                    corpo.append(p('Rotulo', f'ARGUMENTO {k}'))
                    corpo.append(p('Argumento', escape(arg)))
                    corpo.append(p('Resposta', f'<text:span text:style-name="N">Resposta: {escape(nome)}.</text:span> '
                                   + escape(porque)))

    corpo.append(p('Credito', 'A lista das 24 falácias segue as cartas do projeto "Your Logical Fallacy Is" '
                   '(yourlogicalfallacyis.com, licença CC BY-NC). Definições, explicações, argumentos e ícones '
                   'foram reescritos e desenhados para o Filósofos em Jogo, de Alexandre Ferreira e Jesus Pearce. '
                   'Conteúdo proposto: revisar antes de usar com a turma.'))

    ns = ('xmlns:office="urn:oasis:names:tc:opendocument:xmlns:office:1.0" '
          'xmlns:style="urn:oasis:names:tc:opendocument:xmlns:style:1.0" '
          'xmlns:text="urn:oasis:names:tc:opendocument:xmlns:text:1.0" '
          'xmlns:draw="urn:oasis:names:tc:opendocument:xmlns:drawing:1.0" '
          'xmlns:fo="urn:oasis:names:tc:opendocument:xmlns:xsl-fo-compatible:1.0" '
          'xmlns:svg="urn:oasis:names:tc:opendocument:xmlns:svg-compatible:1.0" '
          'xmlns:xlink="http://www.w3.org/1999/xlink"')
    content = (f'<?xml version="1.0" encoding="UTF-8"?><office:document-content {ns} office:version="1.3">'
               + ESTILOS + '<office:body><office:text>' + ''.join(corpo)
               + '</office:text></office:body></office:document-content>')
    estilos = (f'<?xml version="1.0" encoding="UTF-8"?><office:document-styles {ns} office:version="1.3">'
               '<office:automatic-styles><style:page-layout style:name="Pagina"><style:page-layout-properties '
               'fo:page-width="21cm" fo:page-height="29.7cm" fo:margin-top="1.8cm" fo:margin-bottom="1.8cm" '
               'fo:margin-left="2cm" fo:margin-right="2cm"/></style:page-layout></office:automatic-styles>'
               '<office:master-styles><style:master-page style:name="Standard" style:page-layout-name="Pagina"/>'
               '</office:master-styles></office:document-styles>')
    manifesto = ('<?xml version="1.0" encoding="UTF-8"?><manifest:manifest '
                 'xmlns:manifest="urn:oasis:names:tc:opendocument:xmlns:manifest:1.0" manifest:version="1.3">'
                 '<manifest:file-entry manifest:full-path="/" manifest:media-type="application/vnd.oasis.opendocument.text"/>'
                 '<manifest:file-entry manifest:full-path="content.xml" manifest:media-type="text/xml"/>'
                 '<manifest:file-entry manifest:full-path="styles.xml" manifest:media-type="text/xml"/>'
                 + ''.join(f'<manifest:file-entry manifest:full-path="{k}" manifest:media-type="image/png"/>' for k in imagens)
                 + '</manifest:manifest>')
    with zipfile.ZipFile(SAIDA, 'w') as z:
        z.writestr(zipfile.ZipInfo('mimetype'), 'application/vnd.oasis.opendocument.text')   # sem compressão, primeiro
        z.writestr('META-INF/manifest.xml', manifesto, zipfile.ZIP_DEFLATED)
        z.writestr('content.xml', content, zipfile.ZIP_DEFLATED)
        z.writestr('styles.xml', estilos, zipfile.ZIP_DEFLATED)
        for k, v in imagens.items():
            z.writestr(k, v, zipfile.ZIP_STORED)
    print('gravado', SAIDA)
    if '--sem-pdf' not in sys.argv:
        subprocess.run(['soffice', '--headless', '--convert-to', 'pdf', '--outdir', RAIZ, SAIDA],
                       check=True, capture_output=True)
        print('gravado', SAIDA[:-4] + '.pdf')


if __name__ == '__main__':
    main()
