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
import java.util.Collections;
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

public class AulaServiceTest {
    
    private ArchivioDati archivio;
    private InMemoryRepository repository;
    private AulaService instance;
    private Aula aula1;
    private Aula aula2;

    public AulaServiceTest() {
    }
    
    @BeforeAll
    public static void setUpClass() {
    }
    
    @AfterAll
    public static void tearDownClass() {
    }
    
    @BeforeEach
    public void setUp() {
        archivio = new ArchivioDati();
        repository = new InMemoryRepository();
        instance = new AulaService(repository, archivio, new ValidatoreDominio());
        aula1 = new Aula("A1", "Aula Magna", "Edificio A", 1, 120);
        aula2 = new Aula("B2", "Laboratorio Informatica", "Edificio B", 0, 40);
    }
    
    @AfterEach
    public void tearDown() {
    }

    @Test
    public void testAggiungiAula() {
        instance.aggiungiAula(aula1);

        assertEquals(1, archivio.getAule().size());
        assertSame(aula1, archivio.getAule().get("A1"));
        assertEquals(1, repository.saveCount);

        // Rifiuto input nullo, non valido o codice duplicato
        assertThrows(ValidazioneException.class, () -> instance.aggiungiAula(null));

        Aula nonValida = new Aula("C3", "Aula Vuota", "Edificio C", 0, 0);
        assertThrows(ValidazioneException.class, () -> instance.aggiungiAula(nonValida));

        Aula duplicata = new Aula("a1", "Altra Aula", "Edificio D", 2, 60);
        assertThrows(ValidazioneException.class, () -> instance.aggiungiAula(duplicata));

        assertEquals(1, archivio.getAule().size());
        assertEquals(1, repository.saveCount);
    }

    @Test
    public void testAggiungiAulaRollbackSuErrorePersistenza() {
        repository.failOnSave = true;

        assertThrows(PersistenzaException.class, () -> instance.aggiungiAula(aula1));

        assertTrue(archivio.getAule().isEmpty());
        assertEquals(1, repository.saveCount);
    }


    @Test
    public void testModificaAula() {
        archivio.aggiungiAula(aula1);
        Aula aggiornamento = new Aula("A1", "Aula Magna Rinnovata", "Edificio F", 2, 180);

        instance.modificaAula(aggiornamento);

        Aula salvata = archivio.getAule().get("A1");
        assertSame(aula1, salvata);
        assertEquals("Aula Magna Rinnovata", salvata.getNome());
        assertEquals("Edificio F", salvata.getEdificio());
        assertEquals(2, salvata.getPiano());
        assertEquals(180, salvata.getCapienza());
        assertEquals(1, repository.saveCount);

        assertThrows(ValidazioneException.class, () -> instance.modificaAula(null));

        Aula nonValida = new Aula("A1", "Nome", "Edificio", 1, -10);
        assertThrows(ValidazioneException.class, () -> instance.modificaAula(nonValida));

        Aula inesistente = new Aula("Z9", "Inesistente", "Edificio Z", 1, 50);
        assertThrows(EntitaNonTrovataException.class, () -> instance.modificaAula(inesistente));
    }

    
    @Test
    public void testModificaAulaRollbackSuErrorePersistenza() {
        archivio.aggiungiAula(aula1);
        repository.failOnSave = true;
        Aula aggiornamento = new Aula("A1", "Nuovo Nome", "Nuovo Edificio", 3, 200);

        assertThrows(PersistenzaException.class, () -> instance.modificaAula(aggiornamento));

        Aula inMemoria = archivio.getAule().get("A1");
        assertEquals("Aula Magna", inMemoria.getNome());
        assertEquals("Edificio A", inMemoria.getEdificio());
        assertEquals(1, inMemoria.getPiano());
        assertEquals(120, inMemoria.getCapienza());
    }

    @Test
    public void testCancellaAula() {
        archivio.aggiungiAula(aula1);
        archivio.aggiungiAula(aula2);

        
        int rimosseSenzaPrenotazioni = instance.cancellaAula("  b2 ");
        assertEquals(0, rimosseSenzaPrenotazioni);
        assertFalse(archivio.getAule().containsKey("B2"));
        assertEquals(1, repository.saveCount);

  
        archivio.aggiungiAula(aula2);
        Docente docente = new Docente("Mario", "Rossi", "mario@unisa.it");
        archivio.aggiungiDocente(docente);
        LocalDate data = LocalDate.of(2030, 5, 6);
        Prenotazione p1 = new Prenotazione("p1", null, aula1, docente,
                TipoAttivita.LEZIONE, "Lezione 1", data,
                LocalTime.of(9, 0), LocalTime.of(10, 0));
        Prenotazione p2 = new Prenotazione("p2", null, aula1, docente,
                TipoAttivita.ESAME, "Esame", data.plusDays(1),
                LocalTime.of(9, 0), LocalTime.of(11, 0));
        Prenotazione pAltraAula = new Prenotazione("p3", null, aula2, docente,
                TipoAttivita.LEZIONE, "Lezione 2", data,
                LocalTime.of(11, 0), LocalTime.of(12, 0));
        archivio.aggiungiPrenotazioni(Arrays.asList(p1, p2, pAltraAula));

        int rimosseConPrenotazioni = instance.cancellaAula("A1");
        assertEquals(2, rimosseConPrenotazioni);
        assertFalse(archivio.getAule().containsKey("A1"));
        assertEquals(Collections.singletonList(pAltraAula), archivio.getPrenotazioni());
        assertEquals(2, repository.saveCount);

  
        assertThrows(ValidazioneException.class, () -> instance.cancellaAula(null));
        assertThrows(ValidazioneException.class, () -> instance.cancellaAula("   "));
        assertThrows(EntitaNonTrovataException.class, () -> instance.cancellaAula("Z9"));
    }
    
    @Test
    public void testCancellaAulaRollbackSuErrorePersistenza() {
        archivio.aggiungiAula(aula1);
        Docente docente = new Docente("Mario", "Rossi", "mario@unisa.it");
        archivio.aggiungiDocente(docente);
        Prenotazione prenotazione = new Prenotazione("p1", null, aula1, docente,
                TipoAttivita.LEZIONE, "Lezione", LocalDate.of(2030, 5, 6),
                LocalTime.of(9, 0), LocalTime.of(10, 0));
        archivio.aggiungiPrenotazioni(Collections.singletonList(prenotazione));
        repository.failOnSave = true;

        assertThrows(PersistenzaException.class, () -> instance.cancellaAula("A1"));
        assertTrue(archivio.getAule().containsKey("A1"));
        assertEquals(Collections.singletonList(prenotazione), archivio.getPrenotazioni());
    }

    @Test
    public void testCercaAule() {
        Aula aula3 = new Aula("C3", "Aula Studio", "Edificio C", 2, 80);
        archivio.aggiungiAula(aula3);
        archivio.aggiungiAula(aula1);
        archivio.aggiungiAula(aula2);

   
        assertEquals(Arrays.asList(aula1, aula2, aula3), instance.cercaAule(null, null, null));
        assertEquals(Arrays.asList(aula1, aula3), instance.cercaAule("  aula ", null, null));
        assertEquals(Collections.singletonList(aula1), instance.cercaAule("aula", null, 100));
        assertEquals(Collections.singletonList(aula2), instance.cercaAule(null, "b2", 0));
        assertThrows(ValidazioneException.class, () -> instance.cercaAule(null, null, -1));
    }

    @Test
    public void testGetTutteAule() {
        assertTrue(instance.getTutteAule().isEmpty());

        archivio.aggiungiAula(aula2);
        archivio.aggiungiAula(aula1);

        assertEquals(Arrays.asList(aula1, aula2), instance.getTutteAule());
    }
    


    @Test
    public void testCercaAulaPerRiferimentoEsatto() {
        archivio.aggiungiAula(aula1);
        archivio.aggiungiAula(aula2);

        assertSame(aula1, instance.cercaAulaPerRiferimentoEsatto("  a1 "));
        assertSame(aula2, instance.cercaAulaPerRiferimentoEsatto("  LABORATORIO INFORMATICA  "));
        assertNull(instance.cercaAulaPerRiferimentoEsatto("Aula Inesistente"));
    }
    private static final class InMemoryRepository implements ArchivioRepository {

        private int saveCount;
        private boolean failOnSave;

        @Override
        public ArchivioDati caricaArchivio() {
            return new ArchivioDati();
        }

        @Override
        public void salvaArchivio(ArchivioDati archivio) {
            saveCount++;
            if (failOnSave) {
                throw new PersistenzaException("Errore di test durante il salvataggio.");
            }
        }
    }
    
}
