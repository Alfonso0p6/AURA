/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.aura.service;

import it.unisa.diem.aura.exceptions.PersistenzaException;
import it.unisa.diem.aura.model.ArchivioDati;
import it.unisa.diem.aura.model.Docente;
import it.unisa.diem.aura.persistence.ArchivioRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author marig
 */
public class DocenteServiceTest {
    
    private static class StubArchivioRepository implements ArchivioRepository {
        private boolean salvataggioFallito = false;
        private int numeroSalvataggi = 0;
        
        public void setSalvataggioFallito(boolean salvataggioFallito) {
            this.salvataggioFallito = salvataggioFallito;
        }
        
        public int getNumeroSalvataggi() {
            return numeroSalvataggi;
        }
        
        @Override
        public ArchivioDati caricaArchivio() throws PersistenzaException {
            return new ArchivioDati();
        }
        
        @Override
        public void salvaArchivio(ArchivioDati archivio) throws PersistenzaException{
            if(salvataggioFallito){
                throw new PersistenzaException("Errore di scrittura su disco.");
            }
            numeroSalvataggi++;
        }
    }
    
    private StubArchivioRepository stubRepo;
    private ArchivioDati archivio;
    private ValidatoreDominio validatore;
    private DocenteService docenteService;
    
    private Docente docente1;
    private Docente docente2;
    
    @BeforeEach
    public void setUp() {
        stubRepo = new StubArchivioRepository();
        archivio = new ArchivioDati();
        validatore = new ValidatoreDominio();
        docenteService = new DocenteService(stubRepo, archivio, validatore);
    }
    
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
