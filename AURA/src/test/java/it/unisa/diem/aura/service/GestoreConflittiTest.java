/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.aura.service;

import it.unisa.diem.aura.model.Aula;
import it.unisa.diem.aura.model.Prenotazione;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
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
public class GestoreConflittiTest {
    
    public GestoreConflittiTest() {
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
     * Test of verificaConflitti method, of class GestoreConflitti.
     */
    @Test
    public void testVerificaConflitti() {
        System.out.println("verificaConflitti");
        List<Prenotazione> prenotazioni = null;
        Prenotazione nuova = null;
        String idDaEscludere = "";
        GestoreConflitti instance = new GestoreConflitti();
        instance.verificaConflitti(prenotazioni, nuova, idDaEscludere);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isAulaDisponibile method, of class GestoreConflitti.
     */
    @Test
    public void testIsAulaDisponibile() {
        System.out.println("isAulaDisponibile");
        List<Prenotazione> prenotazioni = null;
        Aula aula = null;
        LocalDate data = null;
        LocalTime inizio = null;
        LocalTime fine = null;
        GestoreConflitti instance = new GestoreConflitti();
        boolean expResult = false;
        boolean result = instance.isAulaDisponibile(prenotazioni, aula, data, inizio, fine);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
