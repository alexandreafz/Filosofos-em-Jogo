package com.alexandre.filosofos;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class MarcacaoTest {
    @Test
    public void negritoItalicoEMarcadores() {
        assertEquals("<b>Kant</b> e <i>dever</i><br>• item &lt;x&gt;", Ui.html("**Kant** e *dever*\n- item <x>"));
    }
}
