package it.unisa.diem.aura.service;

import it.unisa.diem.aura.exceptions.ConflittoPrenotazioneException;
import it.unisa.diem.aura.exceptions.EntitaNonTrovataException;
import it.unisa.diem.aura.exceptions.PersistenzaException;
import it.unisa.diem.aura.exceptions.ValidazioneException;
import it.unisa.diem.aura.model.ArchivioDati;
import it.unisa.diem.aura.model.Aula;
import it.unisa.diem.aura.model.Docente;
import it.unisa.diem.aura.model.Prenotazione;
import it.unisa.diem.aura.model.TipoAttivita;
import it.unisa.diem.aura.persistence.ArchivioRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PrenotazioneServiceTest {

    private static final LocalDate DATA = LocalDate.of(2030, 5, 6);
    private ArchivioDati archivio;
    private InMemoryRepository repository;
    private PrenotazioneService service;
    private Aula aula1;
    private Aula aula2;
    private Docente docente1;
    private Docente docente2;

    @BeforeEach
    public void setUp() {
        archivio = new ArchivioDati();
        repository = new InMemoryRepository();
        aula1 = new Aula("A1", "Aula Magna", "Edificio A", 1, 100);
        aula2 = new Aula("B2", "Laboratorio", "Edificio B", 0, 30);
        docente1 = new Docente("Mario", "Rossi", "mario@unisa.it");
        docente2 = new Docente("Anna", "Bianchi", "anna@unisa.it");
        archivio.aggiungiAula(aula1);
        archivio.aggiungiAula(aula2);
        archivio.aggiungiDocente(docente1);
        archivio.aggiungiDocente(docente2);
        Clock clock = Clock.fixed(Instant.parse("2030-01-01T08:00:00Z"), ZoneOffset.UTC);
        service = new PrenotazioneService(repository, archivio,
                new ValidatoreDominio(clock), new GestoreConflitti(), clock);
    }

    @Test
    public void inseriscePrenotazioneSingolaAndPersistsIt() {
        Prenotazione prenotazione = creaPrenotazione("p1", null, aula1, docente1,
                DATA, LocalTime.of(9, 0), LocalTime.of(10, 0), "Lezione");

        service.inserisciPrenotazioneSingola(prenotazione);

        assertEquals(Collections.singletonList(prenotazione), archivio.getPrenotazioni());
        assertEquals(1, repository.saveCount);
    }

    @Test
    public void inserimentoSingoloRollsBackWhenPersistenceFails() {
        repository.failOnSave = true;
        Prenotazione prenotazione = creaPrenotazione("p1", null, aula1, docente1,
                DATA, LocalTime.of(9, 0), LocalTime.of(10, 0), "Lezione");

        assertThrows(PersistenzaException.class,
                () -> service.inserisciPrenotazioneSingola(prenotazione));

        assertTrue(archivio.getPrenotazioni().isEmpty());
        assertEquals(1, repository.saveCount);
    }

    @Test
    public void inserisceSerieRicorrenteSettimanaleFinoAllaDataInclusiva() {
        Prenotazione base = creaPrenotazione("base", null, aula1, docente1,
                DATA, LocalTime.of(9, 0), LocalTime.of(10, 0), "Lezione");

        String idSerie = service.inserisciPrenotazioneRicorrente(base, DATA.plusWeeks(2));

        assertNotNull(idSerie);
        assertEquals(3, archivio.getPrenotazioni().size());
        for (int i = 0; i < 3; i++) {
            Prenotazione occorrenza = archivio.getPrenotazioni().get(i);
            assertEquals(DATA.plusWeeks(i), occorrenza.getData());
            assertEquals(idSerie, occorrenza.getIdSerie());
        }
        assertEquals(1, repository.saveCount);
    }

    @Test
    public void serieRicorrenteInConflittoNonVieneInseritaParzialmente() {
        archivio.aggiungiPrenotazioni(Collections.singletonList(
                creaPrenotazione("occupata", null, aula1, docente2, DATA.plusWeeks(1),
                        LocalTime.of(9, 30), LocalTime.of(10, 30), "Esame")));
        Prenotazione base = creaPrenotazione("base", null, aula1, docente1,
                DATA, LocalTime.of(9, 0), LocalTime.of(10, 0), "Lezione");

        assertThrows(ConflittoPrenotazioneException.class,
                () -> service.inserisciPrenotazioneRicorrente(base, DATA.plusWeeks(2)));

        assertEquals(1, archivio.getPrenotazioni().size());
        assertEquals("occupata", archivio.getPrenotazioni().get(0).getId());
        assertEquals(0, repository.saveCount);
    }

    @Test
    public void cercaAuleDisponibiliAppliesAvailabilityAndCapacityFilters() {
        archivio.aggiungiPrenotazioni(Collections.singletonList(
                creaPrenotazione("occupata", null, aula1, docente1, DATA,
                        LocalTime.of(9, 0), LocalTime.of(10, 0), "Lezione")));

        List<Aula> disponibili = service.cercaAuleDisponibili(DATA,
                LocalTime.of(9, 30), LocalTime.of(10, 30), null, null, 20);
        List<Aula> capienzaMaggiore = service.cercaAuleDisponibili(DATA,
                LocalTime.of(9, 30), LocalTime.of(10, 30), null, null, 50);

        assertEquals(Collections.singletonList(aula2), disponibili);
        assertTrue(capienzaMaggiore.isEmpty());
    }

    @Test
    public void cercaAuleDisponibiliExcludesTheBookingBeingModifiedAndAppliesTextFilter() {
        Prenotazione daModificare = creaPrenotazione("p1", "serie", aula1, docente1,
                DATA, LocalTime.of(9, 0), LocalTime.of(10, 0), "Lezione");
        archivio.aggiungiPrenotazioni(Collections.singletonList(daModificare));

        List<Aula> disponibili = service.cercaAuleDisponibili(DATA,
                LocalTime.of(9, 0), LocalTime.of(10, 0), null, null, null,
                null, "magna", daModificare);
        List<Aula> nessunaCorrispondenza = service.cercaAuleDisponibili(DATA,
                LocalTime.of(9, 0), LocalTime.of(10, 0), null, null, null,
                null, "inesistente", daModificare);

        assertEquals(Collections.singletonList(aula1), disponibili);
        assertTrue(nessunaCorrispondenza.isEmpty());
    }

    @Test
    public void cercaAuleDisponibiliRejectsInvalidTimeRange() {
        assertThrows(ValidazioneException.class,
                () -> service.cercaAuleDisponibili(DATA, LocalTime.of(10, 0),
                        LocalTime.of(9, 0), null, null, null));
    }

    @Test
    public void getPrenotazioniFiltrateMatchesTextAndReturnsChronologicalOrder() {
        Prenotazione dopo = creaPrenotazione("p2", null, aula1, docente1,
                DATA.plusDays(1), LocalTime.of(9, 0), LocalTime.of(10, 0), "Programmazione");
        Prenotazione prima = creaPrenotazione("p1", null, aula1, docente1,
                DATA, LocalTime.of(9, 0), LocalTime.of(10, 0), "Programmazione");
        Prenotazione nonCorrispondente = creaPrenotazione("p3", null, aula2, docente2,
                DATA, LocalTime.of(11, 0), LocalTime.NOON, "Analisi");
        archivio.aggiungiPrenotazioni(Arrays.asList(dopo, nonCorrispondente, prima));

        List<Prenotazione> filtrate = service.getPrenotazioniFiltrate(
                " PROGRAM ", "MAGNA", "rossi");

        assertEquals(Arrays.asList(prima, dopo), filtrate);
    }

    @Test
    public void cancellaPrenotazioneSingolaRemovesAndPersistsBooking() {
        Prenotazione prenotazione = creaPrenotazione("p1", null, aula1, docente1,
                DATA, LocalTime.of(9, 0), LocalTime.of(10, 0), "Lezione");
        archivio.aggiungiPrenotazioni(Collections.singletonList(prenotazione));

        service.cancellaPrenotazioneSingola("p1");

        assertTrue(archivio.getPrenotazioni().isEmpty());
        assertEquals(1, repository.saveCount);
    }

    @Test
    public void cancellaPrenotazioneSingolaRestoresBookingWhenPersistenceFails() {
        Prenotazione prenotazione = creaPrenotazione("p1", null, aula1, docente1,
                DATA, LocalTime.of(9, 0), LocalTime.of(10, 0), "Lezione");
        archivio.aggiungiPrenotazioni(Collections.singletonList(prenotazione));
        repository.failOnSave = true;

        assertThrows(PersistenzaException.class,
                () -> service.cancellaPrenotazioneSingola("p1"));

        assertEquals(Collections.singletonList(prenotazione), archivio.getPrenotazioni());
    }

    @Test
    public void cancellaPrenotazioniFutureSeriePreservesEarlierOccurrences() {
        Prenotazione prima = creaPrenotazione("p1", "serie", aula1, docente1,
                DATA, LocalTime.of(9, 0), LocalTime.of(10, 0), "Lezione");
        Prenotazione selezionata = creaPrenotazione("p2", "serie", aula1, docente1,
                DATA.plusWeeks(1), LocalTime.of(9, 0), LocalTime.of(10, 0), "Lezione");
        Prenotazione futura = creaPrenotazione("p3", "serie", aula1, docente1,
                DATA.plusWeeks(2), LocalTime.of(9, 0), LocalTime.of(10, 0), "Lezione");
        archivio.aggiungiPrenotazioni(Arrays.asList(prima, selezionata, futura));

        int rimosse = service.cancellaPrenotazioniFutureSerie("p2");

        assertEquals(2, rimosse);
        assertEquals(Collections.singletonList(prima), archivio.getPrenotazioni());
        assertEquals(1, repository.saveCount);
    }

    @Test
    public void modificaPrenotazioneSingolaReplacesBookingAndMakesItNonRecurring() {
        Prenotazione esistente = creaPrenotazione("p1", "serie", aula1, docente1,
                DATA, LocalTime.of(9, 0), LocalTime.of(10, 0), "Lezione");
        archivio.aggiungiPrenotazioni(Collections.singletonList(esistente));
        Prenotazione modificata = creaPrenotazione("p1", "serie", aula2, docente2,
                DATA, LocalTime.of(11, 0), LocalTime.NOON, "Seminario");
        modificata.setTipoAttivita(TipoAttivita.SEMINARIO);

        service.modificaPrenotazioneSingola(modificata);

        assertEquals(1, archivio.getPrenotazioni().size());
        assertSame(modificata, archivio.getPrenotazioni().get(0));
        assertNull(modificata.getIdSerie());
        assertEquals(1, repository.saveCount);
    }

    @Test
    public void modificaPrenotazioneSingolaRejectsUnknownId() {
        Prenotazione inesistente = creaPrenotazione("missing", null, aula1, docente1,
                DATA, LocalTime.of(9, 0), LocalTime.of(10, 0), "Lezione");

        assertThrows(EntitaNonTrovataException.class,
                () -> service.modificaPrenotazioneSingola(inesistente));
        assertTrue(archivio.getPrenotazioni().isEmpty());
    }

    @Test
    public void modificaPrenotazioniFutureSerieReplacesSelectedAndLaterOccurrences() {
        Prenotazione prima = creaPrenotazione("p1", "serie", aula1, docente1,
                DATA, LocalTime.of(9, 0), LocalTime.of(10, 0), "Lezione");
        Prenotazione selezionata = creaPrenotazione("p2", "serie", aula1, docente1,
                DATA.plusWeeks(1), LocalTime.of(9, 0), LocalTime.of(10, 0), "Lezione");
        Prenotazione futura = creaPrenotazione("p3", "serie", aula1, docente1,
                DATA.plusWeeks(2), LocalTime.of(9, 0), LocalTime.of(10, 0), "Lezione");
        archivio.aggiungiPrenotazioni(Arrays.asList(prima, selezionata, futura));
        Prenotazione modificata = creaPrenotazione("p2", "serie", aula2, docente2,
                DATA.plusWeeks(1), LocalTime.of(11, 0), LocalTime.NOON, "Seminario");
        modificata.setTipoAttivita(TipoAttivita.SEMINARIO);

        service.modificaPrenotazioniFutureSerie(modificata, DATA.plusWeeks(2));

        assertEquals(3, archivio.getPrenotazioni().size());
        assertTrue(archivio.getPrenotazioni().contains(prima));
        Prenotazione aggiornata = trovaPerData(archivio.getPrenotazioni(), DATA.plusWeeks(1));
        Prenotazione ultima = trovaPerData(archivio.getPrenotazioni(), DATA.plusWeeks(2));
        assertEquals("B2", aggiornata.getCodiceAula());
        assertEquals(LocalTime.of(11, 0), aggiornata.getOraInizio());
        assertEquals("serie", aggiornata.getIdSerie());
        assertEquals("B2", ultima.getCodiceAula());
        assertEquals(1, repository.saveCount);
    }

    private static Prenotazione creaPrenotazione(String id, String idSerie, Aula aula,
            Docente docente, LocalDate data, LocalTime inizio, LocalTime fine,
            String denominazione) {
        return new Prenotazione(id, idSerie, aula, docente, TipoAttivita.LEZIONE,
                denominazione, data, inizio, fine);
    }

    private static Prenotazione trovaPerData(List<Prenotazione> prenotazioni, LocalDate data) {
        for (Prenotazione prenotazione : prenotazioni) {
            if (data.equals(prenotazione.getData())) {
                return prenotazione;
            }
        }
        fail("Nessuna prenotazione trovata per la data " + data);
        return null;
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
