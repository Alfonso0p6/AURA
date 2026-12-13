package it.unisa.diem.aura.persistence;

import it.unisa.diem.aura.exceptions.PersistenzaException;
import it.unisa.diem.aura.model.ArchivioDati;
import it.unisa.diem.aura.model.Aula;
import it.unisa.diem.aura.model.Docente;
import it.unisa.diem.aura.model.Prenotazione;
import it.unisa.diem.aura.model.TipoAttivita;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

public class FileArchivioRepositoryTest {
    @TempDir
    Path tempDir;
    
    private FileArchivioRepository repository;
    private Aula aula1;
    private Aula aula2;
    private Docente docente1;
    private Docente docente2;
    
    @BeforeEach
    public void setUp() {
        repository = new FileArchivioRepository(tempDir);
        aula1 = new Aula("F1", "Aula Magna F1", "Edificio F", 0, 180);
        aula2 = new Aula("P3", "Laboratorio P3", "Edificio F2", 1, 45);

        docente1 = new Docente("Mario", "Rossi", "mario.rossi@unisa.it");
        docente2 = new Docente("Anna", "Bianchi", "anna.bianchi@unisa.it");
    }
    
    @Test
    public void testCostruttore1() {
        assertNotNull(new FileArchivioRepository(tempDir));
    }
    
    @Test
    public void testCostruttore2() {
        assertThrows(NullPointerException.class, () -> new FileArchivioRepository(null));
    }
    
    @Test
    public void testCaricaArchivio() {
        Path sottocartellaNuova = tempDir.resolve("dati_nuovi");
        FileArchivioRepository repoNuovo = new FileArchivioRepository(sottocartellaNuova);

        ArchivioDati caricato = repoNuovo.caricaArchivio();

        assertNotNull(caricato);
        assertTrue(caricato.getAule().isEmpty());
        assertTrue(caricato.getDocenti().isEmpty());
        assertTrue(caricato.getPrenotazioni().isEmpty());
    }

    @Test
    public void testSalvaECaricaArchivio1() {
        ArchivioDati archivio=new ArchivioDati();
        archivio.aggiungiAula(aula1);
        archivio.aggiungiAula(aula2);
        archivio.aggiungiDocente(docente1);
        archivio.aggiungiDocente(docente2);
        
        Prenotazione singola = new Prenotazione(
                "id-singola-1", null, aula1, docente1,
                TipoAttivita.LEZIONE, "Ingegneria del Software",
                LocalDate.of(2026, 12, 14), LocalTime.of(9, 0), LocalTime.of(11, 0)
        );
        Prenotazione serie1 = new Prenotazione(
                "id-serie-1", "serie-abc", aula2, docente2,
                TipoAttivita.LABORATORIO, "Lab Programmazione",
                LocalDate.of(2026, 12, 15), LocalTime.of(14, 0), LocalTime.of(16, 30)
        );
        Prenotazione serie2 = new Prenotazione(
                "id-serie-2", "serie-abc", aula2, docente2,
                TipoAttivita.LABORATORIO, "Lab Programmazione",
                LocalDate.of(2026, 12, 22), LocalTime.of(14, 0), LocalTime.of(16, 30)
        );
        
        archivio.aggiungiPrenotazioni(Arrays.asList(singola, serie1, serie2));
        
        repository.salvaArchivio(archivio);
        ArchivioDati ricaricato = repository.caricaArchivio();
        
        assertEquals(2, ricaricato.getAule().size());
        assertEquals(2, ricaricato.getDocenti().size());
        assertEquals(3, ricaricato.getPrenotazioni().size());
        
        Aula aulaCaricata = ricaricato.getAule().get("F1");
        assertNotNull(aulaCaricata);
        assertEquals("Aula Magna F1", aulaCaricata.getNome());
        assertEquals("Edificio F", aulaCaricata.getEdificio());
        assertEquals(0, aulaCaricata.getPiano());
        assertEquals(180, aulaCaricata.getCapienza());
        
        Docente docenteCaricato = ricaricato.getDocenti().get("mario.rossi@unisa.it");
        assertNotNull(docenteCaricato);
        assertEquals("Mario", docenteCaricato.getNome());
        assertEquals("Rossi", docenteCaricato.getCognome());

        Prenotazione pSingolaCaricata = ricaricato.getPrenotazioni().get(0);
        assertEquals("id-singola-1", pSingolaCaricata.getId());
        assertNull(pSingolaCaricata.getIdSerie());
        assertEquals(aula1, pSingolaCaricata.getAula());
        assertEquals(docente1, pSingolaCaricata.getDocente());
        assertEquals(TipoAttivita.LEZIONE, pSingolaCaricata.getTipoAttivita());
        assertEquals("Ingegneria del Software", pSingolaCaricata.getDenominazione());
        assertEquals(LocalDate.of(2026, 12, 14), pSingolaCaricata.getData());
        assertEquals(LocalTime.of(9, 0), pSingolaCaricata.getOraInizio());
        assertEquals(LocalTime.of(11, 0), pSingolaCaricata.getOraFine());

        assertEquals("serie-abc", ricaricato.getPrenotazioni().get(1).getIdSerie());
        assertEquals("serie-abc", ricaricato.getPrenotazioni().get(2).getIdSerie());    
    }
    
    @Test
    public void testSalvaECaricaArchivio2() {
        ArchivioDati archivio = new ArchivioDati();
        archivio.aggiungiAula(aula1);
        archivio.aggiungiDocente(docente1);
        
        TipoAttivita[] attivita = TipoAttivita.values();
        List<Prenotazione> lista = new ArrayList<>();
        for(int i=0; i<attivita.length; i++){
            lista.add(new Prenotazione("id-tipo-"+i, null, aula1, docente1, attivita[i],
            "Attività " + attivita[i].name(), LocalDate.of(2026, 12, 12+i), LocalTime.of(9, 0), LocalTime.of(10, 0)));
        }
        archivio.aggiungiPrenotazioni(lista);
        
        repository.salvaArchivio(archivio);
        ArchivioDati ricaricato = repository.caricaArchivio();
        assertEquals(attivita.length, ricaricato.getPrenotazioni().size());
        for (int i = 0; i < attivita.length; i++) {
            assertEquals(attivita[i], ricaricato.getPrenotazioni().get(i).getTipoAttivita());
        }
    }

    @Test
    public void testSalvaArchivioSovrascrittura() {
        ArchivioDati primo = new ArchivioDati();
        primo.aggiungiAula(aula1);
        primo.aggiungiDocente(docente1);
        repository.salvaArchivio(primo);

        ArchivioDati secondoVuoto = new ArchivioDati();
        repository.salvaArchivio(secondoVuoto);

        ArchivioDati ricaricato = repository.caricaArchivio();
        assertTrue(ricaricato.getAule().isEmpty());
        assertTrue(ricaricato.getDocenti().isEmpty());
        assertTrue(ricaricato.getPrenotazioni().isEmpty());
    }
    
    @Test
    public void testSalvaArchivioNull() {
        assertThrows(NullPointerException.class, () -> repository.salvaArchivio(null));
    }
    
    @Test
    public void testSalvaArchivioErroreIO() throws IOException {
        Path file = tempDir.resolve("file.txt");
        Files.write(file, "contenuto".getBytes(StandardCharsets.UTF_8));

        FileArchivioRepository repoNonValido = new FileArchivioRepository(file);
        ArchivioDati archivio = new ArchivioDati();
        archivio.aggiungiAula(aula1);

        assertThrows(PersistenzaException.class, () -> repoNonValido.salvaArchivio(archivio));
    }
    
    @Test
    public void testCaricaArchivioAuleCorrottoPreservaFile() throws IOException {
        ArchivioDati valido = new ArchivioDati();
        valido.aggiungiAula(aula1);
        valido.aggiungiDocente(docente1);
        repository.salvaArchivio(valido);

        Path fileAule = tempDir.resolve("aule.csv");
        Path fileDocenti = tempDir.resolve("docenti.csv");
        byte[] contenutoCorrottoAule = "codice;nome;edificio;piano;capienza\nF1;Aula F1;Edificio F;NON_INTERO;120\n"
                .getBytes(StandardCharsets.UTF_8);
        Files.write(fileAule, contenutoCorrottoAule);
        byte[] contenutoDocentiPrima = Files.readAllBytes(fileDocenti);

        PersistenzaException ex = assertThrows(PersistenzaException.class, () -> repository.caricaArchivio());
        assertTrue(ex.getMessage().toLowerCase().contains("aule"));
        assertArrayEquals(contenutoCorrottoAule, Files.readAllBytes(fileAule));
        assertArrayEquals(contenutoDocentiPrima, Files.readAllBytes(fileDocenti));
    }

    @Test
    public void testCaricaArchivioDocentiCorrottoPreservaFile() throws IOException {
        ArchivioDati valido = new ArchivioDati();
        valido.aggiungiAula(aula1);
        valido.aggiungiDocente(docente1);
        repository.salvaArchivio(valido);

        Path fileDocenti = tempDir.resolve("docenti.csv");
        byte[] contenutoCorrottoDocenti = "email;nome;cognome\nriga_senza_separatori\n"
                .getBytes(StandardCharsets.UTF_8);
        Files.write(fileDocenti, contenutoCorrottoDocenti);

        PersistenzaException ex = assertThrows(PersistenzaException.class, () -> repository.caricaArchivio());
        assertTrue(ex.getMessage().toLowerCase().contains("docenti"));
        assertArrayEquals(contenutoCorrottoDocenti, Files.readAllBytes(fileDocenti));
    }
    
    
    @Test
    public void testCaricaArchivioPrenotazioniCorrottoPreservaFile() throws IOException {
        ArchivioDati valido = new ArchivioDati();
        valido.aggiungiAula(aula1);
        valido.aggiungiDocente(docente1);
        valido.aggiungiPrenotazioni(Arrays.asList(new Prenotazione(
                "id-1", null, aula1, docente1,
                TipoAttivita.LEZIONE, "Corso",
                LocalDate.of(2026, 12, 15), LocalTime.of(9, 0), LocalTime.of(11, 0)
        )));
        repository.salvaArchivio(valido);

        Path filePrenotazioni = tempDir.resolve("prenotazioni.csv");
        String contenutoOriginale = new String(Files.readAllBytes(filePrenotazioni), StandardCharsets.UTF_8);
        byte[] contenutoCorrotto = contenutoOriginale
                .replace("LEZIONE", "TIPO_INESISTENTE")
                .getBytes(StandardCharsets.UTF_8);
        Files.write(filePrenotazioni, contenutoCorrotto);

        PersistenzaException ex = assertThrows(PersistenzaException.class, () -> repository.caricaArchivio());
        assertTrue(ex.getMessage().toLowerCase().contains("prenotazioni"));
        assertArrayEquals(contenutoCorrotto, Files.readAllBytes(filePrenotazioni));
    }
    
    @Test
    public void testCaricaArchivioPrenotazioniRiferimentoInesistente() throws IOException {
        ArchivioDati valido = new ArchivioDati();
        valido.aggiungiAula(aula1);
        valido.aggiungiDocente(docente1);
        valido.aggiungiPrenotazioni(Arrays.asList(new Prenotazione(
                "id-1", null, aula1, docente1,
                TipoAttivita.LEZIONE, "Corso",
                LocalDate.of(2026, 12, 15), LocalTime.of(9, 0), LocalTime.of(11, 0)
        )));
        repository.salvaArchivio(valido);

        Path filePrenotazioni = tempDir.resolve("prenotazioni.csv");
        String contenutoOriginale = new String(Files.readAllBytes(filePrenotazioni), StandardCharsets.UTF_8);
        byte[] contenutoRiferimentoRotto = contenutoOriginale
                .replace("F1", "AULA_NON_ESISTE")
                .getBytes(StandardCharsets.UTF_8);
        Files.write(filePrenotazioni, contenutoRiferimentoRotto);

        PersistenzaException ex = assertThrows(PersistenzaException.class, () -> repository.caricaArchivio());
        assertTrue(ex.getMessage().toLowerCase().contains("prenotazioni"));
        assertArrayEquals(contenutoRiferimentoRotto, Files.readAllBytes(filePrenotazioni));
    }
    
    @Test
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    public void testPrestazioniSalvataggioECaricamento() {
        ArchivioDati archivioGrande = new ArchivioDati();
        archivioGrande.aggiungiAula(aula1);
        archivioGrande.aggiungiDocente(docente1);

        List<Prenotazione> prenotazioni = new ArrayList<>();
        LocalDate baseDate = LocalDate.of(2026, 1, 1);
        for (int i = 0; i < 500; i++) {
            prenotazioni.add(new Prenotazione(
                    "id-" + i,
                    null,
                    aula1,
                    docente1,
                    TipoAttivita.LEZIONE,
                    "Lezione " + i,
                    baseDate.plusDays(i),
                    LocalTime.of(9, 0),
                    LocalTime.of(11, 0)
            ));
        }
        archivioGrande.aggiungiPrenotazioni(prenotazioni);

        repository.salvaArchivio(archivioGrande);
        ArchivioDati ricaricato = repository.caricaArchivio();

        assertEquals(500, ricaricato.getPrenotazioni().size());
    }
}
