/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.aura.service;

import it.unisa.diem.aura.model.Docente;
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
public class DocenteServiceTest {
    
    public DocenteServiceTest() {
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
     * Test of aggiungiDocente method, of class DocenteService.
     */
    @Test
    public void testAggiungiDocente() {
        System.out.println("aggiungiDocente");
        Docente docente = null;
        DocenteService instance = null;
        instance.aggiungiDocente(docente);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of modificaDocente method, of class DocenteService.
     */
    @Test
    public void testModificaDocente() {
        System.out.println("modificaDocente");
        Docente docente = null;
        DocenteService instance = null;
        instance.modificaDocente(docente);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of cancellaDocente method, of class DocenteService.
     */
    @Test
    public void testCancellaDocente() {
        System.out.println("cancellaDocente");
        String email = "";
        DocenteService instance = null;
        int expResult = 0;
        int result = instance.cancellaDocente(email);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of cercaDocenti method, of class DocenteService.
     */
    @Test
    public void testCercaDocenti() {
        System.out.println("cercaDocenti");
        String query = "";
        DocenteService instance = null;
        List<Docente> expResult = null;
        List<Docente> result = instance.cercaDocenti(query);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getTuttiDocentiOrdinati method, of class DocenteService.
     */
    @Test
    public void testGetTuttiDocentiOrdinati() {
        System.out.println("getTuttiDocentiOrdinati");
        DocenteService instance = null;
        List<Docente> expResult = null;
        List<Docente> result = instance.getTuttiDocentiOrdinati();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of cercaDocentePerEmail method, of class DocenteService.
     */
    @Test
    public void testCercaDocentePerEmail() {
        System.out.println("cercaDocentePerEmail");
        String email = "";
        DocenteService instance = null;
        Docente expResult = null;
        Docente result = instance.cercaDocentePerEmail(email);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
