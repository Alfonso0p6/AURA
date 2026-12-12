/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.aura.service;

import it.unisa.diem.aura.model.Aula;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author marig
 */
@Disabled("Test ancora da implementare")
public class AulaServiceTest {
    
    public AulaServiceTest() {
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
     * Test of aggiungiAula method, of class AulaService.
     */
    @Test
    public void testAggiungiAula() {
        System.out.println("aggiungiAula");
        Aula aula = null;
        AulaService instance = null;
        instance.aggiungiAula(aula);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of modificaAula method, of class AulaService.
     */
    @Test
    public void testModificaAula() {
        System.out.println("modificaAula");
        Aula aula = null;
        AulaService instance = null;
        instance.modificaAula(aula);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of cancellaAula method, of class AulaService.
     */
    @Test
    public void testCancellaAula() {
        System.out.println("cancellaAula");
        String codice = "";
        AulaService instance = null;
        int expResult = 0;
        int result = instance.cancellaAula(codice);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of cercaAule method, of class AulaService.
     */
    @Test
    public void testCercaAule() {
        System.out.println("cercaAule");
        String nome = "";
        String codice = "";
        Integer capienzaMin = null;
        AulaService instance = null;
        List<Aula> expResult = null;
        List<Aula> result = instance.cercaAule(nome, codice, capienzaMin);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getTutteAule method, of class AulaService.
     */
    @Test
    public void testGetTutteAule() {
        System.out.println("getTutteAule");
        AulaService instance = null;
        List<Aula> expResult = null;
        List<Aula> result = instance.getTutteAule();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of cercaAulaPerRiferimentoEsatto method, of class AulaService.
     */
    @Test
    public void testCercaAulaPerRiferimentoEsatto() {
        System.out.println("cercaAulaPerRiferimentoEsatto");
        String riferimento = "";
        AulaService instance = null;
        Aula expResult = null;
        Aula result = instance.cercaAulaPerRiferimentoEsatto(riferimento);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
