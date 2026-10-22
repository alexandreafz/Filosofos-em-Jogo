package com.alexandre.filosofos;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class InsigniaTest {

    private static Config config(String patentes) {
        return Config.ler(patentes + "trilha,Kant\ntrilha,Rousseau\n");
    }

    @Test
    public void umaInsigniaPorPatente() {
        Config c = config("patente,Curioso,1\npatente,Aprendiz,150\npatente,Avançado,350\npatente,Mestre,600\n");
        assertEquals(-1, Insignia.daPatente(c, c.patente(0)));
        assertEquals(Insignia.CURIOSO, Insignia.daPatente(c, c.patente(1)));
        assertEquals(Insignia.APRENDIZ, Insignia.daPatente(c, c.patente(200)));
        assertEquals(Insignia.AVANCADO, Insignia.daPatente(c, c.patente(599)));
        assertEquals(Insignia.MESTRE, Insignia.daPatente(c, c.patente(600)));
    }

    @Test
    public void ultimaPatenteEhSempreOsLouros() {
        Config tres = config("patente,Curioso,1\npatente,Aprendiz,100\npatente,Mestre,300\n");
        assertEquals(Insignia.APRENDIZ, Insignia.daPatente(tres, tres.patente(100)));
        assertEquals(Insignia.MESTRE, Insignia.daPatente(tres, tres.patente(300)));
        Config seis = config("patente,A,1\npatente,B,2\npatente,C,3\npatente,D,4\npatente,E,5\npatente,F,6\n");
        assertEquals(Insignia.AVANCADO, Insignia.daPatente(seis, seis.patente(5)));
        assertEquals(Insignia.MESTRE, Insignia.daPatente(seis, seis.patente(6)));
    }

    @Test
    public void corujaEhMestreEmTodasAsTrilhas() {
        Config c = config("patente,Curioso,1\npatente,Mestre,600\n");
        Dupla d = new Dupla("3º A", 1);
        d.somar("Kant", 650);
        assertEquals(1, Insignia.trilhasMestre(c, d));
        assertFalse(Insignia.coruja(c, d));
        d.somar("Rousseau", 600);
        d.somar("Marx", 10);   // trilha que não está no jogo (desativada) não conta
        assertTrue(Insignia.coruja(c, d));
        assertFalse(Insignia.coruja(Config.ler("patente,Mestre,600\n"), d));   // sem trilhas
    }

    @Test
    public void zeraQuandoOCodigoMuda() {
        assertFalse(Dados.deveZerar(null, "abc"));    // primeira vez: só guarda
        assertFalse(Dados.deveZerar("abc", "abc"));
        assertFalse(Dados.deveZerar("abc", ""));      // Config sem código: não zera
        assertTrue(Dados.deveZerar("abc", "def"));
    }
}
