/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.aura.service;

import it.unisa.diem.aura.model.Aula;
import it.unisa.diem.aura.model.Docente;
import it.unisa.diem.aura.model.Prenotazione;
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
public class ValidatoreDominioTest {
    
    public ValidatoreDominioTest() {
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
     * Test of validaAula method, of class ValidatoreDominio.
     */
    @Test
    public void testValidaAula() {
        System.out.println("validaAula");
        Aula aula = null;
        ValidatoreDominio instance = new ValidatoreDominio();
        instance.validaAula(aula);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of validaDocente method, of class ValidatoreDominio.
     */
    @Test
    public void testValidaDocente() {
        System.out.println("validaDocente");
        Docente docente = null;
        ValidatoreDominio instance = new ValidatoreDominio();
        instance.validaDocente(docente);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of validaPrenotazione method, of class ValidatoreDominio.
     */
    @Test
    public void testValidaPrenotazione() {
        System.out.println("validaPrenotazione");
        Prenotazione prenotazione = null;
        ValidatoreDominio instance = new ValidatoreDominio();
        instance.validaPrenotazione(prenotazione);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of validaPrenotazioneInCorso method, of class ValidatoreDominio.
     */
    @Test
    public void testValidaPrenotazioneInCorso() {
        System.out.println("validaPrenotazioneInCorso");
        Prenotazione prenotazione = null;
        ValidatoreDominio instance = new ValidatoreDominio();
        instance.validaPrenotazioneInCorso(prenotazione);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
