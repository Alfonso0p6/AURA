package it.unisa.diem.aura.app;

import it.unisa.diem.aura.exceptions.ConflittoPrenotazioneException;
import it.unisa.diem.aura.exceptions.EntitaNonTrovataException;
import it.unisa.diem.aura.exceptions.PersistenzaException;
import it.unisa.diem.aura.exceptions.ValidazioneException;
import it.unisa.diem.aura.model.ArchivioDati;
import it.unisa.diem.aura.model.Aula;
import it.unisa.diem.aura.model.Docente;
import it.unisa.diem.aura.model.Prenotazione;
import it.unisa.diem.aura.model.TipoAttivita;
import it.unisa.diem.aura.persistence.AppPaths;
import it.unisa.diem.aura.persistence.ArchivioRepository;
import it.unisa.diem.aura.persistence.FileArchivioRepository;
import it.unisa.diem.aura.persistence.InstanceLockManager;
import it.unisa.diem.aura.service.AulaService;
import it.unisa.diem.aura.service.DocenteService;
import it.unisa.diem.aura.service.GestoreConflitti;
import it.unisa.diem.aura.service.PrenotazioneService;
import it.unisa.diem.aura.service.ValidatoreDominio;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class IntegrazioneSistemaTest {

    private static Path classTempDir;

    private Path testRunDir;
    private Path lockFilePath;
    private Path archivioDirPath;
    private Clock fixedClock;
    private InstanceLockManager lockManager1;
    private InstanceLockManager lockManager2;
    private SingleInstanceGuard guard1;
    private SingleInstanceGuard guard2;
    private ArchivioRepository repository;
    private ArchivioDati archivio;
    private ValidatoreDominio validatore;
    private GestoreConflitti gestoreConflitti;
    private AulaService aulaService;
    private DocenteService docenteService;
    private PrenotazioneService prenotazioneService;

    public IntegrazioneSistemaTest() {
    }

    @BeforeAll
    public static void setUpClass() throws IOException {
        classTempDir = Files.createTempDirectory("aura-integrazione-sistema-test-");
    }

    @AfterAll
    public static void tearDownClass() throws IOException {
        eliminaRicorsivamente(classTempDir);
    }

    @BeforeEach
    public void setUp() throws PersistenzaException {
        this.testRunDir = classTempDir.resolve("run-" + UUID.randomUUID());
        this.lockFilePath = testRunDir.resolve("aura.lock");
        this.archivioDirPath = testRunDir.resolve("archivio");
        this.fixedClock = Clock.fixed(Instant.parse("2026-12-14T08:00:00Z"), ZoneId.of("Europe/Rome"));

        this.lockManager1 = new InstanceLockManager(lockFilePath);
        this.lockManager2 = new InstanceLockManager(lockFilePath);
        this.guard1 = new SingleInstanceGuard(lockManager1);
        this.guard2 = new SingleInstanceGuard(lockManager2);

        this.repository = new FileArchivioRepository(archivioDirPath);
        this.archivio = this.repository.caricaArchivio();
        this.validatore = new ValidatoreDominio(this.fixedClock);
        this.gestoreConflitti = new GestoreConflitti();

        this.aulaService = new AulaService(this.repository, this.archivio, this.validatore);
        this.docenteService = new DocenteService(this.repository, this.archivio, this.validatore);
        this.prenotazioneService = new PrenotazioneService(
                this.repository, this.archivio, this.validatore, this.gestoreConflitti, this.fixedClock
        );
    }

    @AfterEach
    public void tearDown() {
        if (guard1 != null) {
            guard1.rilascia();
        }
        if (guard2 != null) {
            guard2.rilascia();
        }
        eliminaRicorsivamente(this.testRunDir);

        this.prenotazioneService = null;
        this.docenteService = null;
        this.aulaService = null;
        this.gestoreConflitti = null;
        this.validatore = null;
        this.archivio = null;
        this.repository = null;
        this.guard1 = null;
        this.guard2 = null;
        this.lockManager1 = null;
        this.lockManager2 = null;
        this.fixedClock = null;
        this.archivioDirPath = null;
        this.lockFilePath = null;
        this.testRunDir = null;
    }

    private static void eliminaRicorsivamente(Path radice) {
        if (radice != null && Files.exists(radice)) {
            try (Stream<Path> walk = Files.walk(radice)) {
                walk.sorted(Comparator.reverseOrder())
                        .forEach(path -> {
                            try {
                                Files.deleteIfExists(path);
                            } catch (IOException ignored) {
                            }
                        });
            } catch (IOException ignored) {
            }
        }
    }

    /**
     * Avvio applicativo con lock di singola istanza, percorsi AppPaths e archivio vuoto iniziale
     * (NF-02, NF-07, NF-09, IU-1.7).
     */
    @Test
    public void testAvvioSingolaIstanzaEArchivioIniziale() {
        assertNotNull(AppPaths.getAppDataDirectory());
        assertNotNull(AppPaths.getArchivioDirectory());
        assertNotNull(AppPaths.getLockFilePath());
        assertNotNull(archivio);
        assertTrue(archivio.getAule().isEmpty());
        assertTrue(archivio.getDocenti().isEmpty());
        assertTrue(archivio.getPrenotazioni().isEmpty());

        assertDoesNotThrow(() -> guard1.verificaEAcquisisci());
        try {
            assertTrue(Files.exists(lockFilePath));

            PersistenzaException conflittoIstanza = assertThrows(
                    PersistenzaException.class,
                    () -> guard2.verificaEAcquisisci()
            );
            assertNotNull(conflittoIstanza);
        } finally {
            guard1.rilascia();
        }

        assertDoesNotThrow(() -> guard2.verificaEAcquisisci());
        try {
            assertTrue(Files.exists(lockFilePath));
        } finally {
            guard2.rilascia();
        }
    }

    /**
     * Verifica che un archivio CSV incompleto venga bloccato con PersistenzaException
     * (ED-1.4, IU-1.6).
     */
    @Test
    public void testArchivioIncompletoSollevaPersistenzaException() throws IOException {
        Files.createDirectories(archivioDirPath);
        Path soloAule = archivioDirPath.resolve(FileArchivioRepository.FILE_AULE);
        Files.write(soloAule, "codice;nome;edificio;piano;capienza\n".getBytes(StandardCharsets.UTF_8));

        PersistenzaException ex = assertThrows(
                PersistenzaException.class,
                () -> repository.caricaArchivio()
        );
        assertNotNull(ex);
    }

    /**
     * Flusso completo end-to-end su servizi, prevenzione conflitti e persistenza CSV su disco
     * (BF-01..BF-04, NF-02..NF-04).
     */
    @Test
    public void testFlussoEndToEndServiziEPersistenza()
            throws ValidazioneException, ConflittoPrenotazioneException,
            EntitaNonTrovataException, PersistenzaException {
        assertDoesNotThrow(() -> guard1.verificaEAcquisisci());

        try {
            Aula aula = new Aula("P1", "Aula P1", "F2", 1, 120);
            Docente docente = new Docente("Mario", "Rossi", "m.rossi@unisa.it");

            aulaService.aggiungiAula(aula);
            docenteService.aggiungiDocente(docente);

            LocalDate dataPren = LocalDate.of(2026, 12, 15);
            LocalTime inizio = LocalTime.of(9, 0);
            LocalTime fine = LocalTime.of(11, 0);

            Prenotazione p1 = new Prenotazione(
                    "PREN-1",
                    null,
                    aula,
                    docente,
                    TipoAttivita.LEZIONE,
                    "Ingegneria del Software",
                    dataPren,
                    inizio,
                    fine
            );
            prenotazioneService.inserisciPrenotazioneSingola(p1);

            Prenotazione sovrapposta = new Prenotazione(
                    "PREN-2",
                    null,
                    aula,
                    docente,
                    TipoAttivita.SEMINARIO,
                    "Seminario Tecnico",
                    dataPren,
                    LocalTime.of(10, 0),
                    LocalTime.of(12, 0)
            );
            ConflittoPrenotazioneException conflitto = assertThrows(
                    ConflittoPrenotazioneException.class,
                    () -> prenotazioneService.inserisciPrenotazioneSingola(sovrapposta)
            );
            assertNotNull(conflitto);

            ArchivioDati ricaricato = repository.caricaArchivio();
            assertNotNull(ricaricato);
            assertEquals(1, ricaricato.getAule().size());
            assertTrue(ricaricato.getAule().containsKey("P1"));
            assertEquals(1, ricaricato.getDocenti().size());
            assertTrue(ricaricato.getDocenti().containsKey("m.rossi@unisa.it"));
            assertEquals(1, ricaricato.getPrenotazioni().size());

            assertEquals(1, aulaService.getTutteAule().size());
            assertEquals(1, docenteService.getTuttiDocentiOrdinati().size());
            List<Prenotazione> filtrate = prenotazioneService.getPrenotazioniFiltrate("Ingegneria", "P1", "rossi");
            assertEquals(1, filtrate.size());
            assertEquals("PREN-1", filtrate.get(0).getId());
        } finally {
            guard1.rilascia();
        }
    }

    /**
     * Verifica la cancellazione a cascata di un'aula insieme alle prenotazioni associate
     * e la persistenza su CSV dello stato aggiornato (FI-1.3, NF-02, NF-04).
     */
    @Test
    public void testCancellazioneCascataAulaEPersistenzaCSV()
            throws ValidazioneException, ConflittoPrenotazioneException,
            EntitaNonTrovataException, PersistenzaException {
        assertDoesNotThrow(() -> guard1.verificaEAcquisisci());

        try {
            Aula aula = new Aula("P1", "Aula P1", "F2", 1, 120);
            Docente docente = new Docente("Mario", "Rossi", "m.rossi@unisa.it");

            aulaService.aggiungiAula(aula);
            docenteService.aggiungiDocente(docente);

            Prenotazione p1 = new Prenotazione(
                    "PREN-CASCATA-1",
                    null,
                    aula,
                    docente,
                    TipoAttivita.LEZIONE,
                    "Fondamenti di Informatica",
                    LocalDate.of(2026, 12, 15),
                    LocalTime.of(9, 0),
                    LocalTime.of(11, 0)
            );
            prenotazioneService.inserisciPrenotazioneSingola(p1);

            int rimosse = aulaService.cancellaAula("P1");
            assertEquals(1, rimosse);
            assertTrue(archivio.getAule().isEmpty());
            assertTrue(archivio.getPrenotazioni().isEmpty());
            assertTrue(aulaService.getTutteAule().isEmpty());
            assertTrue(prenotazioneService.getPrenotazioniFiltrate(null, null, null).isEmpty());

            ArchivioDati ricaricato = repository.caricaArchivio();
            assertNotNull(ricaricato);
            assertTrue(ricaricato.getAule().isEmpty());
            assertTrue(ricaricato.getPrenotazioni().isEmpty());
            assertEquals(1, ricaricato.getDocenti().size());
        } finally {
            guard1.rilascia();
        }
    }

    /**
     * Verifica l'inserimento di una serie ricorrente settimanale, la persistenza su CSV
     * e la cancellazione delle occorrenze future a partire da un'occorrenza (FI-3.3, FI-3.9, NF-02, NF-04).
     */
    @Test
    public void testSerieRicorrentePersistenzaECancellazioneFuture()
            throws ValidazioneException, ConflittoPrenotazioneException,
            EntitaNonTrovataException, PersistenzaException {
        assertDoesNotThrow(() -> guard1.verificaEAcquisisci());

        try {
            Aula aula = new Aula("P2", "Aula P2", "F2", 1, 90);
            Docente docente = new Docente("Giulia", "Bianchi", "g.bianchi@unisa.it");

            aulaService.aggiungiAula(aula);
            docenteService.aggiungiDocente(docente);

            LocalDate inizioSerie = LocalDate.of(2026, 12, 15);
            LocalDate fineSerie = LocalDate.of(2026, 12, 29);

            Prenotazione modello = new Prenotazione(
                    "PREN-BASE",
                    null,
                    aula,
                    docente,
                    TipoAttivita.LABORATORIO,
                    "Laboratorio Programmazione",
                    inizioSerie,
                    LocalTime.of(14, 0),
                    LocalTime.of(16, 0)
            );

            String idSerie = prenotazioneService.inserisciPrenotazioneRicorrente(modello, fineSerie);
            assertNotNull(idSerie);
            assertFalse(idSerie.trim().isEmpty());
            assertEquals(3, prenotazioneService.getPrenotazioniFiltrate(null, null, null).size());

            ArchivioDati ricaricatoDopoInserimento = repository.caricaArchivio();
            assertEquals(3, ricaricatoDopoInserimento.getPrenotazioni().size());
            for (Prenotazione occ : ricaricatoDopoInserimento.getPrenotazioni()) {
                assertEquals(idSerie, occ.getIdSerie());
            }

            Prenotazione secondaOccorrenza = archivio.getPrenotazioni().stream()
                    .filter(p -> LocalDate.of(2026, 12, 22).equals(p.getData()))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError("Seconda occorrenza non trovata"));

            int eliminate = prenotazioneService.cancellaPrenotazioniFutureSerie(secondaOccorrenza.getId());
            assertEquals(2, eliminate);

            List<Prenotazione> rimasteInServizio = prenotazioneService.getPrenotazioniFiltrate(null, null, null);
            assertEquals(1, rimasteInServizio.size());
            assertEquals(LocalDate.of(2026, 12, 15), rimasteInServizio.get(0).getData());

            ArchivioDati ricaricatoDopoCancellazione = repository.caricaArchivio();
            assertEquals(1, ricaricatoDopoCancellazione.getPrenotazioni().size());
            assertEquals(LocalDate.of(2026, 12, 15), ricaricatoDopoCancellazione.getPrenotazioni().get(0).getData());
        } finally {
            guard1.rilascia();
        }
    }
}