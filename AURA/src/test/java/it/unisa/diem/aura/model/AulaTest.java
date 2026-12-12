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
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author marig
 */
@Disabled("Test ancora da implementare")
public class AulaTest {
    
    public AulaTest() {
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
     * Test of normalizzaCodice method, of class Aula.
     */
    @Test
    public void testNormalizzaCodice() {
        System.out.println("normalizzaCodice");
        String codice = "";
        String expResult = "";
        String result = Aula.normalizzaCodice(codice);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getCodice method, of class Aula.
     */
    @Test
    public void testGetCodice() {
        System.out.println("getCodice");
        Aula instance = null;
        String expResult = "";
        String result = instance.getCodice();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getNome method, of class Aula.
     */
    @Test
    public void testGetNome() {
        System.out.println("getNome");
        Aula instance = null;
        String expResult = "";
        String result = instance.getNome();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setNome method, of class Aula.
     */
    @Test
    public void testSetNome() {
        System.out.println("setNome");
        String nome = "";
        Aula instance = null;
        instance.setNome(nome);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getEdificio method, of class Aula.
     */
    @Test
    public void testGetEdificio() {
        System.out.println("getEdificio");
        Aula instance = null;
        String expResult = "";
        String result = instance.getEdificio();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setEdificio method, of class Aula.
     */
    @Test
    public void testSetEdificio() {
        System.out.println("setEdificio");
        String edificio = "";
        Aula instance = null;
        instance.setEdificio(edificio);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getPiano method, of class Aula.
     */
    @Test
    public void testGetPiano() {
        System.out.println("getPiano");
        Aula instance = null;
        int expResult = 0;
        int result = instance.getPiano();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setPiano method, of class Aula.
     */
    @Test
    public void testSetPiano() {
        System.out.println("setPiano");
        int piano = 0;
        Aula instance = null;
        instance.setPiano(piano);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getCapienza method, of class Aula.
     */
    @Test
    public void testGetCapienza() {
        System.out.println("getCapienza");
        Aula instance = null;
        int expResult = 0;
        int result = instance.getCapienza();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setCapienza method, of class Aula.
     */
    @Test
    public void testSetCapienza() {
        System.out.println("setCapienza");
        int capienza = 0;
        Aula instance = null;
        instance.setCapienza(capienza);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of equals method, of class Aula.
     */
    @Test
    public void testEquals() {
        System.out.println("equals");
        Object o = null;
        Aula instance = null;
        boolean expResult = false;
        boolean result = instance.equals(o);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of hashCode method, of class Aula.
     */
    @Test
    public void testHashCode() {
        System.out.println("hashCode");
        Aula instance = null;
        int expResult = 0;
        int result = instance.hashCode();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of toString method, of class Aula.
     */
    @Test
    public void testToString() {
        System.out.println("toString");
        Aula instance = null;
        String expResult = "";
        String result = instance.toString();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
