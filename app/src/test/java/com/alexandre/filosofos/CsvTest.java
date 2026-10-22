package com.alexandre.filosofos;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class CsvTest {

    @Test
    public void aspasVirgulasEQuebras() {
        List<List<String>> l = Csv.ler("﻿a,b,c\r\n1,\"dois, com vírgula\",\"três\nlinhas \"\"aspas\"\"\"\r\n");
        assertEquals(2, l.size());
        assertEquals(Arrays.asList("a", "b", "c"), l.get(0));
        assertEquals("dois, com vírgula", l.get(1).get(1));
        assertEquals("três\nlinhas \"aspas\"", l.get(1).get(2));
    }

    @Test
    public void ignoraLinhasEmBrancoESemQuebraNoFim() {
        List<List<String>> l = Csv.ler("x,y\n,,\n\nz,w");
        assertEquals(2, l.size());
        assertEquals("w", Csv.campo(l.get(1), 1));
        assertEquals("", Csv.campo(l.get(1), 5));
    }

    @Test
    public void nuloEVazio() {
        assertEquals(0, Csv.ler(null).size());
        assertEquals(0, Csv.ler("").size());
    }
}
