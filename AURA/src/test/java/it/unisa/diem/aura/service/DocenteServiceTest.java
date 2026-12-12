/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.aura.service;

import it.unisa.diem.aura.exceptions.EntitaNonTrovataException;
import it.unisa.diem.aura.exceptions.PersistenzaException;
import it.unisa.diem.aura.exceptions.ValidazioneException;
import it.unisa.diem.aura.model.ArchivioDati;
import it.unisa.diem.aura.model.Aula;
import it.unisa.diem.aura.model.Docente;
import it.unisa.diem.aura.model.Prenotazione;
import it.unisa.diem.aura.model.TipoAttivita;
import it.unisa.diem.aura.persistence.ArchivioRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Timeout;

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
        
        docente1 = new Docente("Mario", "Rossi", "mario.rossi@unisa.it");
        docente2 = new Docente("Anna", "Bianchi", "anna.bianchi@unisa.it");
    }
    
    @Test
    public void testCostruttore1(){
        assertNotNull(new DocenteService(stubRepo,archivio,validatore));
    }
    
    @Test
    public void testCostruttore2(){
        assertThrows(NullPointerException.class, () -> new DocenteService(null, archivio, validatore));
        assertThrows(NullPointerException.class, () -> new DocenteService(stubRepo, null, validatore));
        assertThrows(NullPointerException.class, () -> new DocenteService(stubRepo, archivio, null));
    }
    @Test
    public void testAggiungiDocente1() {
        docenteService.aggiungiDocente(docente1);
        
        assertEquals(1, archivio.getDocenti().size());
        assertEquals(docente1, archivio.getDocenti().get("mario.rossi@unisa.it"));
        assertEquals(1, stubRepo.getNumeroSalvataggi());
    }
    
    @Test
    public void testAggiungiDocente2() {
        assertThrows(ValidazioneException.class, () -> docenteService.aggiungiDocente(null));
        
        Docente dInvalido = new Docente("", "Rossi", "email-non-valida");
        assertThrows(ValidazioneException.class, () -> docenteService.aggiungiDocente(dInvalido));
        assertEquals(0, stubRepo.getNumeroSalvataggi());
    }
    
    @Test
    public void testAggiungiDocente3() {
        stubRepo.setSalvataggioFallito(true);

        assertThrows(PersistenzaException.class, () -> docenteService.aggiungiDocente(docente1));
        assertFalse(archivio.getDocenti().containsKey("mario.rossi@unisa.it"));
        assertTrue(archivio.getDocenti().isEmpty());
    }
    
    @Test
    public void testAggiungiDocenteDuplicato(){
        docenteService.aggiungiDocente(docente1);

        Docente duplicato = new Docente("Luigi", "Verdi", "  MARIO.ROSSI@UNISA.IT  ");
        assertThrows(ValidazioneException.class, () -> docenteService.aggiungiDocente(duplicato));
        assertEquals(1, archivio.getDocenti().size());
        assertEquals("Mario", archivio.getDocenti().get("mario.rossi@unisa.it").getNome());
        assertEquals(1, stubRepo.getNumeroSalvataggi());
    }
    
    @Test
    public void testModificaDocente1() {
        docenteService.aggiungiDocente(docente1);
        Docente dAggiornato = new Docente("Marco", "Rossi-Bianchi", "MARIO.ROSSI@UNISA.IT");
        docenteService.modificaDocente(dAggiornato);
        
        Docente dSalvato = archivio.getDocenti().get("mario.rossi@unisa.it");
        assertEquals("Marco", dSalvato.getNome());
        assertEquals("Rossi-Bianchi", dSalvato.getCognome());
        assertEquals(2, stubRepo.getNumeroSalvataggi());
    }

    @Test
    public void testModificaDocente2(){
        docenteService.aggiungiDocente(docente1);
        
        assertThrows(ValidazioneException.class, () -> docenteService.modificaDocente(null));
        Docente dNomeVuoto = new Docente(" ", "Rossi", "mario.rossi@unisa.it");
        assertThrows(ValidazioneException.class, () -> docenteService.modificaDocente(dNomeVuoto));
        assertEquals("Mario", archivio.getDocenti().get("mario.rossi@unisa.it").getNome());
    }
    
    @Test
    public void testModificaDocente3() {
        Docente dInesistente = new Docente("Luigi", "Verdi", "luigi.verdi@unisa.it");
        assertThrows(EntitaNonTrovataException.class, () -> docenteService.modificaDocente(dInesistente));
        assertEquals(0, stubRepo.getNumeroSalvataggi());
    }
    
    @Test
    public void testModificaDocente4() {
        docenteService.aggiungiDocente(docente1);
        stubRepo.setSalvataggioFallito(true);

        Docente aggiornato = new Docente("Marco", "Bianchi", "mario.rossi@unisa.it");
        assertThrows(PersistenzaException.class, () -> docenteService.modificaDocente(aggiornato));

        Docente inMemoria = archivio.getDocenti().get("mario.rossi@unisa.it");
        assertEquals("Mario", inMemoria.getNome());
        assertEquals("Rossi", inMemoria.getCognome());
    }
    
    @Test
    public void testCancellaDocente1() {
        docenteService.aggiungiDocente(docente1);

        int rimossi = docenteService.cancellaDocente("  MARIO.ROSSI@UNISA.IT  ");

        assertEquals(0, rimossi);
        assertFalse(archivio.getDocenti().containsKey("mario.rossi@unisa.it"));
        assertEquals(2, stubRepo.getNumeroSalvataggi());
    }

    @Test
    public void testCancellaDocente2(){
        docenteService.aggiungiDocente(docente1);
        docenteService.aggiungiDocente(docente2);

        Aula aula = new Aula("F1", "Aula F1", "Edificio F", 0, 120);
        archivio.aggiungiAula(aula);

        Prenotazione p1 = new Prenotazione("id-1", null, aula, docente1,
                TipoAttivita.LEZIONE, "Analisi I",
                LocalDate.of(2026, 12, 21), LocalTime.of(9, 0), LocalTime.of(11, 0));
        Prenotazione p2 = new Prenotazione("id-2", "serie-1", aula, docente1,
                TipoAttivita.ESAME, "Appello Analisi I",
                LocalDate.of(2026, 12, 22), LocalTime.of(14, 0), LocalTime.of(16, 0));
        Prenotazione pAltroDocente = new Prenotazione("id-3", null, aula, docente2,
                TipoAttivita.LEZIONE, "Fisica I",
                LocalDate.of(2026, 12, 23), LocalTime.of(9, 0), LocalTime.of(11, 0));

        archivio.aggiungiPrenotazioni(Arrays.asList(p1, p2, pAltroDocente));

        int rimosse = docenteService.cancellaDocente("mario.rossi@unisa.it");

        assertEquals(2, rimosse);
        assertFalse(archivio.getDocenti().containsKey("mario.rossi@unisa.it"));
        assertTrue(archivio.getDocenti().containsKey("anna.bianchi@unisa.it"));
        assertEquals(1, archivio.getPrenotazioni().size());
        assertEquals("id-3", archivio.getPrenotazioni().get(0).getId());
    }
    
    @Test
    public void testCancellaDocente3(){
        assertThrows(ValidazioneException.class, () -> docenteService.cancellaDocente(null));
        assertThrows(ValidazioneException.class, () -> docenteService.cancellaDocente(""));
        assertThrows(ValidazioneException.class, () -> docenteService.cancellaDocente("   "));
        assertThrows(EntitaNonTrovataException.class, () -> docenteService.cancellaDocente("inesistente@unisa.it"));
    }
    
    @Test
    public void testCancellaDocente4() {
        docenteService.aggiungiDocente(docente1);
        Aula aula = new Aula("F1", "Aula F1", "Edificio F", 0, 120);
        archivio.aggiungiAula(aula);
        Prenotazione p = new Prenotazione("id-1", null, aula, docente1,
                TipoAttivita.LEZIONE, "Analisi I",
                LocalDate.of(2026, 12, 21), LocalTime.of(9, 0), LocalTime.of(11, 0));
        archivio.aggiungiPrenotazioni(Arrays.asList(p));

        stubRepo.setSalvataggioFallito(true);

        assertThrows(PersistenzaException.class, () -> docenteService.cancellaDocente("mario.rossi@unisa.it"));
        assertTrue(archivio.getDocenti().containsKey("mario.rossi@unisa.it"));
        assertEquals(1, archivio.getPrenotazioni().size());
        assertEquals("id-1", archivio.getPrenotazioni().get(0).getId());
    }
        
    @Test
    public void testCercaDocenti1() {
        docenteService.aggiungiDocente(docente1);
        docenteService.aggiungiDocente(docente2);

        assertEquals(2, docenteService.cercaDocenti(null).size());
        assertEquals(2, docenteService.cercaDocenti("").size());
        assertEquals(docente2, docenteService.cercaDocenti("   ").get(0));
    }

    @Test
    public void testCercaDocenti2(){
        docenteService.aggiungiDocente(docente1);
        docenteService.aggiungiDocente(docente2);

        assertEquals(Arrays.asList(docente1), docenteService.cercaDocenti("MAR"));
        assertEquals(Arrays.asList(docente2), docenteService.cercaDocenti("bian"));
        assertEquals(Arrays.asList(docente1), docenteService.cercaDocenti("mario.rossi@"));
        assertEquals(Arrays.asList(docente1), docenteService.cercaDocenti("mario rossi"));
        assertEquals(Arrays.asList(docente2), docenteService.cercaDocenti("BIANCHI ANNA"));
        assertTrue(docenteService.cercaDocenti("inesistente").isEmpty());
    }
    
    @Test
    public void testGetTuttiDocentiOrdinati() {
        assertTrue(docenteService.getTuttiDocentiOrdinati().isEmpty());
        
        Docente dRossiMario = new Docente("Mario", "Rossi", "m.rossi@unisa.it");
        Docente dRossiAnna = new Docente("Anna", "Rossi", "a.rossi@unisa.it");
        Docente dBianchi = new Docente("Luca", "Bianchi", "l.bianchi@unisa.it");

        docenteService.aggiungiDocente(dRossiMario);
        docenteService.aggiungiDocente(dRossiAnna);
        docenteService.aggiungiDocente(dBianchi);

        List<Docente> ordinati = docenteService.getTuttiDocentiOrdinati();
        assertEquals(3, ordinati.size());
        assertEquals(dBianchi, ordinati.get(0));
        assertEquals(dRossiAnna, ordinati.get(1));
        assertEquals(dRossiMario, ordinati.get(2));
    }

    @Test
    public void testCercaDocentePerEmail() {
        docenteService.aggiungiDocente(docente1);

        assertNull(docenteService.cercaDocentePerEmail(null));
        assertNull(docenteService.cercaDocentePerEmail("   "));
        assertNull(docenteService.cercaDocentePerEmail("sconosciuto@unisa.it"));
        assertEquals(docente1, docenteService.cercaDocentePerEmail("  MARIO.ROSSI@UNISA.IT "));
    }
    
    @Test
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    public void testPrestazioniRicercaEOrdinamento() {
        for (int i = 0; i < 500; i++) {
            Docente d = new Docente("Nome" + i, "Cognome" + (500 - i), "docente" + i + "@unisa.it");
            archivio.aggiungiDocente(d);
        }

        List<Docente> tutti = docenteService.getTuttiDocentiOrdinati();
        List<Docente> filtrati = docenteService.cercaDocenti("Cognome25");

        assertEquals(500, tutti.size());
        assertFalse(filtrati.isEmpty());
    }
}
