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

public class AulaTest {
    
    private Aula instance;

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
        instance = new Aula("  a1 ", " Aula Magna ", " Edificio F ", 1, 120);
    }
    
    @AfterEach
    public void tearDown() {
    }

    /**
     * Test of normalizzaCodice method, of class Aula.
     */
@Test
    public void testNormalizzaCodice() {
        assertEquals("F1", Aula.normalizzaCodice("  f1  "));
        assertEquals("B2", Aula.normalizzaCodice("B2"));
        assertThrows(IllegalArgumentException.class, () -> Aula.normalizzaCodice(null));
        assertThrows(IllegalArgumentException.class, () -> Aula.normalizzaCodice(""));
        assertThrows(IllegalArgumentException.class, () -> Aula.normalizzaCodice("   "));
    }

    /**
     * Test of getCodice method, of class Aula.
     */
@Test
    public void testGetCodice() {
        assertEquals("A1", instance.getCodice());
    }

    /**
     * Test of getNome method, of class Aula.
     */
    @Test
    public void testGetNome() {
        assertEquals("Aula Magna", instance.getNome());
    }

    /**
     * Test of setNome method, of class Aula.
     */
    @Test
    public void testSetNome() {
        instance.setNome("  Aula Studio  ");
        assertEquals("Aula Studio", instance.getNome());

        assertThrows(IllegalArgumentException.class, () -> instance.setNome(null));
        assertThrows(IllegalArgumentException.class, () -> instance.setNome("   "));
    }

    /**
     * Test of getEdificio method, of class Aula.
     */
    @Test
    public void testGetEdificio() {
        assertEquals("Edificio F", instance.getEdificio());
    }

    /**
     * Test of setEdificio method, of class Aula.
     */
    @Test
    public void testSetEdificio() {
        instance.setEdificio("  Edificio E  ");
        assertEquals("Edificio E", instance.getEdificio());

        assertThrows(IllegalArgumentException.class, () -> instance.setEdificio(null));
        assertThrows(IllegalArgumentException.class, () -> instance.setEdificio("   "));
    }

    /**
     * Test of getPiano method, of class Aula.
     */
    @Test
    public void testGetPiano() {
        assertEquals(1, instance.getPiano());

        Aula seminterrato = new Aula("S1", "Laboratorio", "Edificio F", -1, 40);
        assertEquals(-1, seminterrato.getPiano());
    }

    /**
     * Test of setPiano method, of class Aula.
     */
    @Test
    public void testSetPiano() {
        instance.setPiano(-1);
        assertEquals(-1, instance.getPiano());

        instance.setPiano(0);
        assertEquals(0, instance.getPiano());
    }

    /**
     * Test of getCapienza method, of class Aula.
     */
    @Test
    public void testGetCapienza() {
        assertEquals(120, instance.getCapienza());
    }

    /**
     * Test of setCapienza method, of class Aula.
     */
    @Test
    public void testSetCapienza() {
        instance.setCapienza(250);
        assertEquals(250, instance.getCapienza());
    }

    /**
     * Test of equals method, of class Aula.
     */
    @Test
    public void testEquals() {
        Aula stessaAula = new Aula("A1", "Altro Nome", "Altro Edificio", 3, 50);
        Aula aulaDiversa = new Aula("B2", "Aula Magna", "Edificio F", 1, 120);

        assertEquals(instance, instance);
        assertEquals(instance, stessaAula);
        assertNotEquals(instance, aulaDiversa);
        assertNotEquals(instance, null);
        assertNotEquals(instance, "A1");
    }

    /**
     * Test of hashCode method, of class Aula.
     */
    @Test
    public void testHashCode() {
        Aula stessaAula = new Aula("A1", "Altro Nome", "Altro Edificio", 3, 50);
        assertEquals(instance.hashCode(), stessaAula.hashCode());
    }

    /**
     * Test of toString method, of class Aula.
     */
    @Test
    public void testToString() {
        String result = instance.toString();
        assertNotNull(result);
        assertTrue(result.contains("A1"));
        assertTrue(result.contains("Aula Magna"));
    }

    @Test
    public void testCostruttoreInputNonValidi() {
        assertThrows(IllegalArgumentException.class,
                () -> new Aula(null, "Aula Magna", "Edificio F", 1, 100));
        assertThrows(IllegalArgumentException.class,
                () -> new Aula("   ", "Aula Magna", "Edificio F", 1, 100));
        assertThrows(IllegalArgumentException.class,
                () -> new Aula("A1", null, "Edificio F", 1, 100));
        assertThrows(IllegalArgumentException.class,
                () -> new Aula("A1", "   ", "Edificio F", 1, 100));
        assertThrows(IllegalArgumentException.class,
                () -> new Aula("A1", "Aula Magna", null, 1, 100));
        assertThrows(IllegalArgumentException.class,
                () -> new Aula("A1", "Aula Magna", "   ", 1, 100));
    }
    
}
