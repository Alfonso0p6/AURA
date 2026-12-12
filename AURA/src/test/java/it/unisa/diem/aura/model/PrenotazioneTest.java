/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.aura.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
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
public class PrenotazioneTest {
    
    public PrenotazioneTest() {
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
     * Test of getId method, of class Prenotazione.
     */
    @Test
    public void testGetId() {
        System.out.println("getId");
        Prenotazione instance = null;
        String expResult = "";
        String result = instance.getId();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getIdSerie method, of class Prenotazione.
     */
    @Test
    public void testGetIdSerie() {
        System.out.println("getIdSerie");
        Prenotazione instance = null;
        String expResult = "";
        String result = instance.getIdSerie();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setIdSerie method, of class Prenotazione.
     */
    @Test
    public void testSetIdSerie() {
        System.out.println("setIdSerie");
        String idSerie = "";
        Prenotazione instance = null;
        instance.setIdSerie(idSerie);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getAula method, of class Prenotazione.
     */
    @Test
    public void testGetAula() {
        System.out.println("getAula");
        Prenotazione instance = null;
        Aula expResult = null;
        Aula result = instance.getAula();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setAula method, of class Prenotazione.
     */
    @Test
    public void testSetAula() {
        System.out.println("setAula");
        Aula aula = null;
        Prenotazione instance = null;
        instance.setAula(aula);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getDocente method, of class Prenotazione.
     */
    @Test
    public void testGetDocente() {
        System.out.println("getDocente");
        Prenotazione instance = null;
        Docente expResult = null;
        Docente result = instance.getDocente();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setDocente method, of class Prenotazione.
     */
    @Test
    public void testSetDocente() {
        System.out.println("setDocente");
        Docente docente = null;
        Prenotazione instance = null;
        instance.setDocente(docente);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getCodiceAula method, of class Prenotazione.
     */
    @Test
    public void testGetCodiceAula() {
        System.out.println("getCodiceAula");
        Prenotazione instance = null;
        String expResult = "";
        String result = instance.getCodiceAula();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getEmailDocente method, of class Prenotazione.
     */
    @Test
    public void testGetEmailDocente() {
        System.out.println("getEmailDocente");
        Prenotazione instance = null;
        String expResult = "";
        String result = instance.getEmailDocente();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getTipoAttivita method, of class Prenotazione.
     */
    @Test
    public void testGetTipoAttivita() {
        System.out.println("getTipoAttivita");
        Prenotazione instance = null;
        TipoAttivita expResult = null;
        TipoAttivita result = instance.getTipoAttivita();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setTipoAttivita method, of class Prenotazione.
     */
    @Test
    public void testSetTipoAttivita() {
        System.out.println("setTipoAttivita");
        TipoAttivita tipoAttivita = null;
        Prenotazione instance = null;
        instance.setTipoAttivita(tipoAttivita);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getDenominazione method, of class Prenotazione.
     */
    @Test
    public void testGetDenominazione() {
        System.out.println("getDenominazione");
        Prenotazione instance = null;
        String expResult = "";
        String result = instance.getDenominazione();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setDenominazione method, of class Prenotazione.
     */
    @Test
    public void testSetDenominazione() {
        System.out.println("setDenominazione");
        String denominazione = "";
        Prenotazione instance = null;
        instance.setDenominazione(denominazione);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getData method, of class Prenotazione.
     */
    @Test
    public void testGetData() {
        System.out.println("getData");
        Prenotazione instance = null;
        LocalDate expResult = null;
        LocalDate result = instance.getData();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setData method, of class Prenotazione.
     */
    @Test
    public void testSetData() {
        System.out.println("setData");
        LocalDate data = null;
        Prenotazione instance = null;
        instance.setData(data);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getOraInizio method, of class Prenotazione.
     */
    @Test
    public void testGetOraInizio() {
        System.out.println("getOraInizio");
        Prenotazione instance = null;
        LocalTime expResult = null;
        LocalTime result = instance.getOraInizio();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setOraInizio method, of class Prenotazione.
     */
    @Test
    public void testSetOraInizio() {
        System.out.println("setOraInizio");
        LocalTime oraInizio = null;
        Prenotazione instance = null;
        instance.setOraInizio(oraInizio);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getOraFine method, of class Prenotazione.
     */
    @Test
    public void testGetOraFine() {
        System.out.println("getOraFine");
        Prenotazione instance = null;
        LocalTime expResult = null;
        LocalTime result = instance.getOraFine();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of setOraFine method, of class Prenotazione.
     */
    @Test
    public void testSetOraFine() {
        System.out.println("setOraFine");
        LocalTime oraFine = null;
        Prenotazione instance = null;
        instance.setOraFine(oraFine);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isRicorrente method, of class Prenotazione.
     */
    @Test
    public void testIsRicorrente() {
        System.out.println("isRicorrente");
        Prenotazione instance = null;
        boolean expResult = false;
        boolean result = instance.isRicorrente();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isSingola method, of class Prenotazione.
     */
    @Test
    public void testIsSingola() {
        System.out.println("isSingola");
        Prenotazione instance = null;
        boolean expResult = false;
        boolean result = instance.isSingola();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isInCorso method, of class Prenotazione.
     */
    @Test
    public void testIsInCorso() {
        System.out.println("isInCorso");
        LocalDateTime adesso = null;
        Prenotazione instance = null;
        boolean expResult = false;
        boolean result = instance.isInCorso(adesso);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isConclusa method, of class Prenotazione.
     */
    @Test
    public void testIsConclusa() {
        System.out.println("isConclusa");
        LocalDateTime adesso = null;
        Prenotazione instance = null;
        boolean expResult = false;
        boolean result = instance.isConclusa(adesso);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of siSovrapponeA method, of class Prenotazione.
     */
    @Test
    public void testSiSovrapponeA() {
        System.out.println("siSovrapponeA");
        Prenotazione altra = null;
        Prenotazione instance = null;
        boolean expResult = false;
        boolean result = instance.siSovrapponeA(altra);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of sovrappone method, of class Prenotazione.
     */
    @Test
    public void testSovrappone() {
        System.out.println("sovrappone");
        LocalDate data = null;
        LocalTime inizio = null;
        LocalTime fine = null;
        Prenotazione instance = null;
        boolean expResult = false;
        boolean result = instance.sovrappone(data, inizio, fine);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of compareTo method, of class Prenotazione.
     */
    @Test
    public void testCompareTo() {
        System.out.println("compareTo");
        Prenotazione altra = null;
        Prenotazione instance = null;
        int expResult = 0;
        int result = instance.compareTo(altra);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of equals method, of class Prenotazione.
     */
    @Test
    public void testEquals() {
        System.out.println("equals");
        Object o = null;
        Prenotazione instance = null;
        boolean expResult = false;
        boolean result = instance.equals(o);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of hashCode method, of class Prenotazione.
     */
    @Test
    public void testHashCode() {
        System.out.println("hashCode");
        Prenotazione instance = null;
        int expResult = 0;
        int result = instance.hashCode();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of toString method, of class Prenotazione.
     */
    @Test
    public void testToString() {
        System.out.println("toString");
        Prenotazione instance = null;
        String expResult = "";
        String result = instance.toString();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
