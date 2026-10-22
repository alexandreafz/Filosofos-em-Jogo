# Gera app/src/main/assets/exemplo/{config,banco}.csv a partir de dados.py:
#   python3 -I ferramentas/exemplo/gerar.py ferramentas/exemplo app/src/main/assets/exemplo
# (imprime as trilhas em JSON, no formato de CONFIG.trilhas do Apps Script)
import csv, io, json, sys
sys.path.insert(0, sys.argv[1])
from dados import *
dest = sys.argv[2]
def escrever(nome, linhas):
    with open(f"{dest}/{nome}", "w", encoding="utf-8", newline="") as f:
        csv.writer(f, lineterminator="\r\n").writerows(linhas)
cfg = [["chave", "valor1", "valor2", "valor3"], ["versao", "1"], ["rodadas", "6"], ["nova_tentativa", "50"], ["repetida", "50"], ["duplas", "10"], ["turma", "Turma exemplo"]]
cfg += [["pontos_nivel", n, p] for n, p in PONTOS]
cfg += [["patente", n, p] for n, p in PATENTES]
for t, sub, cs in TRILHAS:
    cfg.append(["trilha", t, sub])
    cfg += [["conceito", t, c, d] for c, d in cs]
escrever("config.csv", cfg)
cab = ["id","trilha","conceito","nivel","autor","enunciado","a","b","c","d","gabarito","comentario_a","comentario_b","comentario_c","comentario_d","pista","missao"]
rows = [cab] + [[i,t,c,n,AUTOR,e,*alts,g,*coms,p,m] for i,t,c,n,e,alts,g,coms,p,m in QUESTOES]
escrever("banco.csv", rows)
print(json.dumps([{"nome": t, "subtitulo": s, "conceitos": [[c, d] for c, d in cs]} for t, s, cs in TRILHAS], ensure_ascii=False, indent=2))
