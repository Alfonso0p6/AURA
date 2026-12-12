/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.aura.model;

import java.util.List;
import java.util.Map;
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
public class ArchivioDatiTest {
    
    public ArchivioDatiTest() {
    }
    
    @BeforeAll
    public static void setUpClass() {
    }
    
    @AfterAll
    public static void tearDownClass() {
    }
    
    @BeforeEach
    public void setUp() {
    }
    
    @AfterEach
    public void tearDown() {
    }

    /**
     * Test of getAule method, of class ArchivioDati.
     */
    @Test
    public void testGetAule() {
        System.out.println("getAule");
        ArchivioDati instance = new ArchivioDati();
        Map<String, Aula> expResult = null;
        Map<String, Aula> result = instance.getAule();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getDocenti method, of class ArchivioDati.
     */
    @Test
    public void testGetDocenti() {
        System.out.println("getDocenti");
        ArchivioDati instance = new ArchivioDati();
        Map<String, Docente> expResult = null;
        Map<String, Docente> result = instance.getDocenti();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getPrenotazioni method, of class ArchivioDati.
     */
    @Test
    public void testGetPrenotazioni() {
        System.out.println("getPrenotazioni");
        ArchivioDati instance = new ArchivioDati();
        List<Prenotazione> expResult = null;
        List<Prenotazione> result = instance.getPrenotazioni();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setPrenotazioni method, of class ArchivioDati.
     */
    @Test
    public void testSetPrenotazioni() {
        System.out.println("setPrenotazioni");
        List<Prenotazione> prenotazioni = null;
        ArchivioDati instance = new ArchivioDati();
        instance.setPrenotazioni(prenotazioni);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of aggiungiAula method, of class ArchivioDati.
     */
    @Test
    public void testAggiungiAula() {
        System.out.println("aggiungiAula");
        Aula aula = null;
        ArchivioDati instance = new ArchivioDati();
        instance.aggiungiAula(aula);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of rimuoviAula method, of class ArchivioDati.
     */
    @Test
    public void testRimuoviAula() {
        System.out.println("rimuoviAula");
        String codice = "";
        ArchivioDati instance = new ArchivioDati();
        Aula expResult = null;
        Aula result = instance.rimuoviAula(codice);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of aggiungiDocente method, of class ArchivioDati.
     */
    @Test
    public void testAggiungiDocente() {
        System.out.println("aggiungiDocente");
        Docente docente = null;
        ArchivioDati instance = new ArchivioDati();
        instance.aggiungiDocente(docente);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of rimuoviDocente method, of class ArchivioDati.
     */
    @Test
    public void testRimuoviDocente() {
        System.out.println("rimuoviDocente");
        String email = "";
        ArchivioDati instance = new ArchivioDati();
        Docente expResult = null;
        Docente result = instance.rimuoviDocente(email);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of aggiungiPrenotazioni method, of class ArchivioDati.
     */
    @Test
    public void testAggiungiPrenotazioni() {
        System.out.println("aggiungiPrenotazioni");
        List<Prenotazione> nuovePrenotazioni = null;
        ArchivioDati instance = new ArchivioDati();
        instance.aggiungiPrenotazioni(nuovePrenotazioni);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of rimuoviPrenotazioni method, of class ArchivioDati.
     */
    @Test
    public void testRimuoviPrenotazioni() {
        System.out.println("rimuoviPrenotazioni");
        List<Prenotazione> daRimuovere = null;
        ArchivioDati instance = new ArchivioDati();
        instance.rimuoviPrenotazioni(daRimuovere);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of rimuoviPrenotazioniDiAula method, of class ArchivioDati.
     */
    @Test
    public void testRimuoviPrenotazioniDiAula() {
        System.out.println("rimuoviPrenotazioniDiAula");
        String codiceAula = "";
        ArchivioDati instance = new ArchivioDati();
        List<Prenotazione> expResult = null;
        List<Prenotazione> result = instance.rimuoviPrenotazioniDiAula(codiceAula);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of rimuoviPrenotazioniDiDocente method, of class ArchivioDati.
     */
    @Test
    public void testRimuoviPrenotazioniDiDocente() {
        System.out.println("rimuoviPrenotazioniDiDocente");
        String emailDocente = "";
        ArchivioDati instance = new ArchivioDati();
        List<Prenotazione> expResult = null;
        List<Prenotazione> result = instance.rimuoviPrenotazioniDiDocente(emailDocente);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of verificaIntegrita method, of class ArchivioDati.
     */
    @Test
    public void testVerificaIntegrita() {
        System.out.println("verificaIntegrita");
        ArchivioDati instance = new ArchivioDati();
        instance.verificaIntegrita();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of equals method, of class ArchivioDati.
     */
    @Test
    public void testEquals() {
        System.out.println("equals");
        Object o = null;
        ArchivioDati instance = new ArchivioDati();
        boolean expResult = false;
        boolean result = instance.equals(o);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of hashCode method, of class ArchivioDati.
     */
    @Test
    public void testHashCode() {
        System.out.println("hashCode");
        ArchivioDati instance = new ArchivioDati();
        int expResult = 0;
        int result = instance.hashCode();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
