#!/bin/bash
# Gera guia-do-professor.pdf (na pasta do projeto) a partir de ferramentas/guia/guia-do-professor.html,
# pelo Chrome sem janela. Depois de mudar o HTML, rode de novo.
set -e
AQUI="$(cd "$(dirname "$0")" && pwd)"
RAIZ="$(cd "$AQUI/../.." && pwd)"
PERFIL="$(mktemp -d)"
google-chrome --headless=new --disable-gpu --no-pdf-header-footer --user-data-dir="$PERFIL" \
  --print-to-pdf="$RAIZ/guia-do-professor.pdf" "file://$AQUI/guia-do-professor.html" 2>/dev/null
rm -rf "$PERFIL"
echo "gravado $RAIZ/guia-do-professor.pdf"
