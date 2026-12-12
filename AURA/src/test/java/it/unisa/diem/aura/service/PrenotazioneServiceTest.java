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
public class PrenotazioneServiceTest {
    
    public PrenotazioneServiceTest() {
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
     * Test of inserisciPrenotazioneSingola method, of class PrenotazioneService.
     */
    @Test
    public void testInserisciPrenotazioneSingola() {
        System.out.println("inserisciPrenotazioneSingola");
        Prenotazione p = null;
        PrenotazioneService instance = null;
        instance.inserisciPrenotazioneSingola(p);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of inserisciPrenotazioneRicorrente method, of class PrenotazioneService.
     */
    @Test
    public void testInserisciPrenotazioneRicorrente() {
        System.out.println("inserisciPrenotazioneRicorrente");
        Prenotazione base = null;
        LocalDate dataFineSerie = null;
        PrenotazioneService instance = null;
        String expResult = "";
        String result = instance.inserisciPrenotazioneRicorrente(base, dataFineSerie);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of cercaAuleDisponibili method, of class PrenotazioneService.
     */
    @Test
    public void testCercaAuleDisponibili_6args() {
        System.out.println("cercaAuleDisponibili");
        LocalDate data = null;
        LocalTime inizio = null;
        LocalTime fine = null;
        String nome = "";
        String codice = "";
        Integer capienzaMin = null;
        PrenotazioneService instance = null;
        List<Aula> expResult = null;
        List<Aula> result = instance.cercaAuleDisponibili(data, inizio, fine, nome, codice, capienzaMin);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of cercaAuleDisponibili method, of class PrenotazioneService.
     */
    @Test
    public void testCercaAuleDisponibili_9args() {
        System.out.println("cercaAuleDisponibili");
        LocalDate data = null;
        LocalTime inizio = null;
        LocalTime fine = null;
        String nome = "";
        String codice = "";
        Integer capienzaMin = null;
        LocalDate dataFineSerie = null;
        String testoFiltro = "";
        Prenotazione prenotazioneModificata = null;
        PrenotazioneService instance = null;
        List<Aula> expResult = null;
        List<Aula> result = instance.cercaAuleDisponibili(data, inizio, fine, nome, codice, capienzaMin, dataFineSerie, testoFiltro, prenotazioneModificata);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getPrenotazioniFiltrate method, of class PrenotazioneService.
     */
    @Test
    public void testGetPrenotazioniFiltrate() {
        System.out.println("getPrenotazioniFiltrate");
        String testoQuery = "";
        String filtroAula = "";
        String filtroDocente = "";
        PrenotazioneService instance = null;
        List<Prenotazione> expResult = null;
        List<Prenotazione> result = instance.getPrenotazioniFiltrate(testoQuery, filtroAula, filtroDocente);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of cancellaPrenotazioneSingola method, of class PrenotazioneService.
     */
    @Test
    public void testCancellaPrenotazioneSingola() {
        System.out.println("cancellaPrenotazioneSingola");
        String id = "";
        PrenotazioneService instance = null;
        instance.cancellaPrenotazioneSingola(id);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of cancellaPrenotazioniFutureSerie method, of class PrenotazioneService.
     */
    @Test
    public void testCancellaPrenotazioniFutureSerie() {
        System.out.println("cancellaPrenotazioniFutureSerie");
        String idPrenotazione = "";
        PrenotazioneService instance = null;
        int expResult = 0;
        int result = instance.cancellaPrenotazioniFutureSerie(idPrenotazione);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of modificaPrenotazioneSingola method, of class PrenotazioneService.
     */
    @Test
    public void testModificaPrenotazioneSingola() {
        System.out.println("modificaPrenotazioneSingola");
        Prenotazione p = null;
        PrenotazioneService instance = null;
        instance.modificaPrenotazioneSingola(p);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of modificaPrenotazioniFutureSerie method, of class PrenotazioneService.
     */
    @Test
    public void testModificaPrenotazioniFutureSerie() {
        System.out.println("modificaPrenotazioniFutureSerie");
        Prenotazione pModificata = null;
        LocalDate dataFineNuova = null;
        PrenotazioneService instance = null;
        instance.modificaPrenotazioniFutureSerie(pModificata, dataFineNuova);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
