/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.aura.model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author marig
 */
public class DocenteTest {
    
    private Docente docente;
    
    @BeforeEach
    public void setUp() {
        docente= new Docente("Mario", "Rossi", "mario.rossi@unisa.it");
    }
    
    @Test
    public void testCostruttore1() {
        Docente d=new Docente(" Luigi "," Verdi "," Luigi.Verdi@UNISA.IT ");
        assertEquals("Luigi", d.getNome());
        assertEquals("Verdi", d.getCognome());
        assertEquals("luigi.verdi@unisa.it", d.getEmail());
    }
    
    @Test
    public void testCostruttore2() {
        Docente d=new Docente(null,null,null);
        assertNull(d.getNome());
        assertNull(d.getCognome());
        assertNull(d.getEmail());
    }
    
    @Test
    public void testNormalizzaEmail1() {
        assertEquals("docente@unisa.it", Docente.normalizzaEmail("  DOCENTE@UNISA.IT  "));
    }
    
    @Test
    public void testNormalizzaEmail2() {
        assertNull(Docente.normalizzaEmail(null));
        assertEquals("", Docente.normalizzaEmail("   "));
    }
    
    @Test
    public void testGetNome() {
        assertEquals("Mario",docente.getNome());
    }
    
    @Test
    public void testSetNome1() {
        docente.setNome("Antonio");
        assertEquals("Antonio",docente.getNome());
    }

    @Test
    public void testSetNome2() {
        assertThrows(IllegalArgumentException.class, ()->docente.setNome(null)); 
    }
    
    @Test
    public void testGetCognome() {
        assertEquals("Rossi",docente.getCognome());
    }

    @Test
    public void testSetCognome1() {
        docente.setCognome("  Bianchi  ");
        assertEquals("Bianchi", docente.getCognome());
    }

    @Test
    public void testSetCognome2() {
        assertThrows(IllegalArgumentException.class, () -> docente.setCognome(null));
        assertThrows(IllegalArgumentException.class, () -> docente.setCognome(""));
        assertThrows(IllegalArgumentException.class, () -> docente.setCognome("   "));
    }
    
    @Test
    public void testGetEmail() {
        assertEquals("mario.rossi@unisa.it", docente.getEmail());
    }

    @Test
    public void testCompareTo1() {
        Docente d1 = new Docente("Anna", "Bianchi", "a.bianchi@unisa.it");
        Docente d2 = new Docente("Marco", "rossi", "m.rossi@unisa.it");
        assertTrue(d1.compareTo(d2) < 0);
        assertTrue(d2.compareTo(d1) > 0);
    }

    @Test
    public void testCompareTo2() {
        Docente d1 = new Docente("Anna", "Rossi", "a.rossi@unisa.it");
        Docente d2 = new Docente("mario", "rossi", "m.rossi@unisa.it");
        assertTrue(d1.compareTo(d2) < 0);
        assertTrue(d2.compareTo(d1) > 0);
    }
    
    @Test
    public void testCompareTo3(){
        Docente d1 = new Docente("Mario","Rossi","a.rossi@unisa.it");
        Docente d2 = new Docente("mario","rossi","a.rossi@unisa.it");
        Docente d3 = new Docente("Mario","Rossi","a.rossi@unisa.it");
        assertTrue(d1.compareTo(d2) < 0);
        assertTrue(d2.compareTo(d1) > 0);
        assertEquals(0, d1.compareTo(d3));
    }
    
    @Test
    public void testEquals1() {
        assertTrue(docente.equals(docente));
        
        Docente dStessaEmail = new Docente("Altro", "Nome", "MARIO.ROSSI@UNISA.IT");
        assertTrue(docente.equals(dStessaEmail));
        assertTrue(dStessaEmail.equals(docente));
    }

    @Test
    public void testEquals2() {
        assertFalse(docente.equals(null));
        assertFalse(docente.equals("mario.rossi@unisa.it"));

        Docente diverso = new Docente("Mario", "Rossi", "luigi.rossi@unisa.it");
        assertFalse(docente.equals(diverso));
    }
    
    @Test
    public void testHashCode() {
        Docente dStessaEmail = new Docente("Altro", "Nome", "MARIO.ROSSI@UNISA.IT");
        assertEquals(docente.hashCode(), dStessaEmail.hashCode());
    }

    @Test
    public void testToString() {
        assertEquals("Rossi Mario (mario.rossi@unisa.it)", docente.toString());
    }
}
