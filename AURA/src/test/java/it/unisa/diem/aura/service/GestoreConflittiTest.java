package it.unisa.diem.aura.service;

import it.unisa.diem.aura.exceptions.ConflittoPrenotazioneException;
import it.unisa.diem.aura.model.Aula;
import it.unisa.diem.aura.model.Docente;
import it.unisa.diem.aura.model.Prenotazione;
import it.unisa.diem.aura.model.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GestoreConflittiTest {

    private GestoreConflitti gestore;
    private Aula aula1;
    private Aula aula2;
    private Docente docente1;
    private Docente docente2;
    private LocalDate data;
    private Prenotazione esistente;

    @BeforeEach
    public void setUp() {
        gestore = new GestoreConflitti();
        aula1 = new Aula("A1", "Aula Magna", "Edificio A", 1, 100);
        aula2 = new Aula("B2", "Laboratorio", "Edificio B", 0, 30);
        docente1 = new Docente("Mario", "Rossi", "mario@unisa.it");
        docente2 = new Docente("Anna", "Bianchi", "anna@unisa.it");
        data = LocalDate.of(2030, 5, 12);
        esistente = creaPrenotazione("p1", aula1, docente1, data,
                LocalTime.of(9, 0), LocalTime.of(10, 0));
    }

    @Test
    public void verificaConflittiAllowsDifferentDatesAndAdjacentTimeSlots() {
        List<Prenotazione> prenotazioni = Collections.singletonList(esistente);
        Prenotazione giornoDiverso = creaPrenotazione("p2", aula1, docente1, data.plusDays(1),
                LocalTime.of(9, 0), LocalTime.of(10, 0));
        Prenotazione fasciaAdiacente = creaPrenotazione("p3", aula1, docente1, data,
                LocalTime.of(10, 0), LocalTime.of(11, 0));

        assertDoesNotThrow(() -> gestore.verificaConflitti(prenotazioni, giornoDiverso, null));
        assertDoesNotThrow(() -> gestore.verificaConflitti(prenotazioni, fasciaAdiacente, null));
    }

    @Test
    public void verificaConflittiRejectsOverlappingBookingInSameRoom() {
        Prenotazione nuova = creaPrenotazione("p2", aula1, docente2, data,
                LocalTime.of(9, 30), LocalTime.of(10, 30));

        ConflittoPrenotazioneException errore = assertThrows(
                ConflittoPrenotazioneException.class,
                () -> gestore.verificaConflitti(Collections.singletonList(esistente), nuova, null));
        assertTrue(errore.getMessage().contains("Conflitto aula"));
    }

    @Test
    public void verificaConflittiRejectsOverlappingBookingForSameTeacher() {
        Prenotazione nuova = creaPrenotazione("p2", aula2, docente1, data,
                LocalTime.of(9, 30), LocalTime.of(10, 30));

        ConflittoPrenotazioneException errore = assertThrows(
                ConflittoPrenotazioneException.class,
                () -> gestore.verificaConflitti(Collections.singletonList(esistente), nuova, null));
        assertTrue(errore.getMessage().contains("Conflitto docente"));
    }

    @Test
    public void verificaConflittiCanExcludeBookingBeingModified() {
        Prenotazione modificata = creaPrenotazione("p1", aula1, docente1, data,
                LocalTime.of(9, 15), LocalTime.of(10, 15));

        assertDoesNotThrow(() -> gestore.verificaConflitti(
                Collections.singletonList(esistente), modificata, "p1"));
        assertThrows(ConflittoPrenotazioneException.class,
                () -> gestore.verificaConflitti(Collections.singletonList(esistente), modificata, null));
    }

    @Test
    public void verificaConflittiAcceptsEmptyList() {
        Prenotazione nuova = creaPrenotazione("p2", aula1, docente1, data,
                LocalTime.of(9, 0), LocalTime.of(10, 0));

        assertDoesNotThrow(() -> gestore.verificaConflitti(
                Collections.<Prenotazione>emptyList(), nuova, null));
    }

    @Test
    public void aulaDisponibilitaOnlyConsidersSameRoomAndOverlappingInterval() {
        List<Prenotazione> prenotazioni = Arrays.asList(
                esistente,
                creaPrenotazione("p2", aula2, docente2, data,
                        LocalTime.of(9, 0), LocalTime.of(10, 0)));

        assertFalse(gestore.isAulaDisponibile(prenotazioni, aula1, data,
                LocalTime.of(9, 30), LocalTime.of(10, 30)));
        assertTrue(gestore.isAulaDisponibile(prenotazioni, aula1, data,
                LocalTime.of(10, 0), LocalTime.of(11, 0)));
        assertTrue(gestore.isAulaDisponibile(prenotazioni, aula1, data.plusDays(1),
                LocalTime.of(9, 0), LocalTime.of(10, 0)));
        assertTrue(gestore.isAulaDisponibile(prenotazioni, aula2, data,
                LocalTime.of(10, 0), LocalTime.of(11, 0)));
    }

    private static Prenotazione creaPrenotazione(String id, Aula aula, Docente docente,
            LocalDate data, LocalTime inizio, LocalTime fine) {
        return new Prenotazione(id, null, aula, docente, TipoAttivita.LEZIONE,
                "Lezione", data, inizio, fine);
    }
}
