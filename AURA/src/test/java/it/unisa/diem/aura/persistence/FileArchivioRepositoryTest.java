/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.aura.persistence;

import it.unisa.diem.aura.model.ArchivioDati;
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
public class FileArchivioRepositoryTest {
    
    public FileArchivioRepositoryTest() {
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
     * Test of caricaArchivio method, of class FileArchivioRepository.
     */
    @Test
    public void testCaricaArchivio() {
        System.out.println("caricaArchivio");
        FileArchivioRepository instance = null;
        ArchivioDati expResult = null;
        ArchivioDati result = instance.caricaArchivio();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of salvaArchivio method, of class FileArchivioRepository.
     */
    @Test
    public void testSalvaArchivio() {
        System.out.println("salvaArchivio");
        ArchivioDati archivio = null;
        FileArchivioRepository instance = null;
        instance.salvaArchivio(archivio);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
