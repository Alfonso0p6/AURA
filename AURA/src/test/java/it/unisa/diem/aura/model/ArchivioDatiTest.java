package it.unisa.diem.aura.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ArchivioDatiTest {

    private ArchivioDati archivio;
    private Aula aula1;
    private Aula aula2;
    private Docente docente1;
    private Docente docente2;
    private Prenotazione prenotazione1;
    private Prenotazione prenotazione2;

    @BeforeEach
    public void setUp() {
        archivio = new ArchivioDati();
        aula1 = new Aula("A1", "Aula Magna", "Edificio A", 1, 100);
        aula2 = new Aula("B2", "Laboratorio", "Edificio B", 0, 30);
        docente1 = new Docente("Mario", "Rossi", "mario@unisa.it");
        docente2 = new Docente("Anna", "Bianchi", "anna@unisa.it");
        prenotazione1 = creaPrenotazione("p1", aula1, docente1);
        prenotazione2 = creaPrenotazione("p2", aula2, docente2);
    }

    @Test
    public void newArchiveHasEmptyCollections() {
        assertNotNull(archivio.getAule());
        assertNotNull(archivio.getDocenti());
        assertNotNull(archivio.getPrenotazioni());
        assertTrue(archivio.getAule().isEmpty());
        assertTrue(archivio.getDocenti().isEmpty());
        assertTrue(archivio.getPrenotazioni().isEmpty());
    }

    @Test
    public void addAndRemoveRoomsAndTeachersByTheirKeys() {
        archivio.aggiungiAula(aula1);
        archivio.aggiungiDocente(docente1);

        assertSame(aula1, archivio.getAule().get("A1"));
        assertSame(docente1, archivio.getDocenti().get("mario@unisa.it"));
        assertSame(aula1, archivio.rimuoviAula("A1"));
        assertSame(docente1, archivio.rimuoviDocente("mario@unisa.it"));
        assertNull(archivio.rimuoviAula("A1"));
        assertNull(archivio.rimuoviDocente("missing@unisa.it"));
    }

    @Test
    public void setAndMutateReservations() {
        List<Prenotazione> sostitutive = new ArrayList<>(
                Arrays.asList(prenotazione1, prenotazione2));
        archivio.setPrenotazioni(sostitutive);
        assertSame(sostitutive, archivio.getPrenotazioni());

        archivio.aggiungiPrenotazioni(Collections.singletonList(prenotazione1));
        assertEquals(3, archivio.getPrenotazioni().size());

        archivio.rimuoviPrenotazioni(Collections.singletonList(prenotazione1));
        assertEquals(Collections.singletonList(prenotazione2), archivio.getPrenotazioni());
    }

    @Test
    public void removesReservationsAssociatedWithRoomOrTeacher() {
        Prenotazione prenotazioneAula1Docente2 = creaPrenotazione("p3", aula1, docente2);
        archivio.aggiungiPrenotazioni(Arrays.asList(
                prenotazione1, prenotazione2, prenotazioneAula1Docente2));

        List<Prenotazione> rimosseAula = archivio.rimuoviPrenotazioniDiAula("A1");
        assertEquals(Arrays.asList(prenotazione1, prenotazioneAula1Docente2), rimosseAula);
        assertEquals(Collections.singletonList(prenotazione2), archivio.getPrenotazioni());

        archivio.aggiungiPrenotazioni(Collections.singletonList(prenotazione1));
        List<Prenotazione> rimosseDocente = archivio.rimuoviPrenotazioniDiDocente("mario@unisa.it");
        assertEquals(Collections.singletonList(prenotazione1), rimosseDocente);
        assertEquals(Collections.singletonList(prenotazione2), archivio.getPrenotazioni());
    }

    @Test
    public void verificaIntegritaAcceptsRegisteredReferences() {
        archivio.aggiungiAula(aula1);
        archivio.aggiungiDocente(docente1);
        archivio.aggiungiPrenotazioni(Collections.singletonList(prenotazione1));

        assertDoesNotThrow(() -> archivio.verificaIntegrita());
    }

    @Test
    public void verificaIntegritaRejectsMissingRoomOrTeacher() {
        archivio.aggiungiAula(aula1);
        archivio.aggiungiDocente(docente1);
        archivio.aggiungiPrenotazioni(Collections.singletonList(prenotazione2));

        IllegalStateException erroreAula = assertThrows(IllegalStateException.class,
                () -> archivio.verificaIntegrita());
        assertTrue(erroreAula.getMessage().contains("B2"));

        archivio.aggiungiAula(aula2);
        IllegalStateException erroreDocente = assertThrows(IllegalStateException.class,
                () -> archivio.verificaIntegrita());
        assertTrue(erroreDocente.getMessage().contains("anna@unisa.it"));
    }

    @Test
    public void equalsAndHashCodeCompareArchiveContents() {
        archivio.aggiungiAula(aula1);
        archivio.aggiungiDocente(docente1);
        archivio.aggiungiPrenotazioni(Collections.singletonList(prenotazione1));

        ArchivioDati uguale = new ArchivioDati();
        uguale.aggiungiAula(aula1);
        uguale.aggiungiDocente(docente1);
        uguale.aggiungiPrenotazioni(Collections.singletonList(prenotazione1));

        ArchivioDati diverso = new ArchivioDati();
        diverso.aggiungiAula(aula2);

        assertEquals(archivio, uguale);
        assertEquals(archivio.hashCode(), uguale.hashCode());
        assertNotEquals(archivio, diverso);
        assertNotEquals(archivio, null);
        assertNotEquals(archivio, "archivio");
    }

    private static Prenotazione creaPrenotazione(String id, Aula aula, Docente docente) {
        return new Prenotazione(id, null, aula, docente, TipoAttivita.LEZIONE,
                "Lezione", LocalDate.of(2030, 5, 12),
                LocalTime.of(9, 0), LocalTime.of(10, 0));
    }
}
