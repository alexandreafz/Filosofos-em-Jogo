package com.alexandre.filosofos;

import java.util.ArrayList;
import java.util.List;

/** Leitor de CSV como o Google Planilhas exporta: aspas, vírgulas e quebras de linha dentro do campo. */
public final class Csv {
    private Csv() {
    }

    public static List<List<String>> ler(String s) {
        List<List<String>> linhas = new ArrayList<>();
        if (s == null) return linhas;
        List<String> linha = new ArrayList<>();
        StringBuilder campo = new StringBuilder();
        boolean aspas = false;
        int i = s.startsWith("\uFEFF") ? 1 : 0;
        for (; i < s.length(); i++) {
            char c = s.charAt(i);
            if (aspas) {
                if (c == '"') {
                    if (i + 1 < s.length() && s.charAt(i + 1) == '"') {
                        campo.append('"');
                        i++;
                    } else {
                        aspas = false;
                    }
                } else {
                    campo.append(c);
                }
            } else if (c == '"') {
                aspas = true;
            } else if (c == ',') {
                linha.add(campo.toString());
                campo.setLength(0);
            } else if (c == '\n' || c == '\r') {
                if (c == '\r' && i + 1 < s.length() && s.charAt(i + 1) == '\n') i++;
                linha.add(campo.toString());
                campo.setLength(0);
                linhas.add(linha);
                linha = new ArrayList<>();
            } else {
                campo.append(c);
            }
        }
        if (campo.length() > 0 || !linha.isEmpty()) {
            linha.add(campo.toString());
            linhas.add(linha);
        }
        // a planilha completa as linhas com colunas vazias; linhas inteiras em branco não contam
        linhas.removeIf(l -> {
            for (String f : l) if (!f.trim().isEmpty()) return false;
            return true;
        });
        return linhas;
    }

    /** Campo da linha, sem espaços nas pontas; "" se a linha for mais curta. */
    public static String campo(List<String> linha, int i) {
        return i >= 0 && i < linha.size() ? linha.get(i).trim() : "";
    }
}
