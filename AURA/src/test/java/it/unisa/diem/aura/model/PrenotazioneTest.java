package it.unisa.diem.aura.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PrenotazioneTest {

    private Aula aula;
    private Docente docente;
    private Prenotazione prenotazione;
    private final LocalDate data = LocalDate.of(2030, 5, 12);

    @BeforeEach
    public void setUp() {
        aula = new Aula(" A1 ", "Aula Magna", "Edificio A", 1, 100);
        docente = new Docente("Mario", "Rossi", "MARIO@UNISA.IT");
        prenotazione = creaPrenotazione("p1", null, aula, docente, data,
                LocalTime.of(9, 0), LocalTime.of(10, 0));
    }

    @Test
    public void constructorAndGettersExposeAllValues() {
        assertEquals("p1", prenotazione.getId());
        assertNull(prenotazione.getIdSerie());
        assertSame(aula, prenotazione.getAula());
        assertSame(docente, prenotazione.getDocente());
        assertEquals("A1", prenotazione.getCodiceAula());
        assertEquals("mario@unisa.it", prenotazione.getEmailDocente());
        assertEquals(TipoAttivita.LEZIONE, prenotazione.getTipoAttivita());
        assertEquals("Programmazione", prenotazione.getDenominazione());
        assertEquals(data, prenotazione.getData());
        assertEquals(LocalTime.of(9, 0), prenotazione.getOraInizio());
        assertEquals(LocalTime.of(10, 0), prenotazione.getOraFine());
    }

    @Test
    public void settersReplaceMutableValues() {
        Aula nuovaAula = new Aula("B2", "Laboratorio", "Edificio B", 0, 30);
        Docente nuovoDocente = new Docente("Anna", "Bianchi", "anna@unisa.it");
        LocalDate nuovaData = data.plusDays(1);

        prenotazione.setIdSerie("serie-1");
        prenotazione.setAula(nuovaAula);
        prenotazione.setDocente(nuovoDocente);
        prenotazione.setTipoAttivita(TipoAttivita.ESAME);
        prenotazione.setDenominazione("Esame");
        prenotazione.setData(nuovaData);
        prenotazione.setOraInizio(LocalTime.of(11, 0));
        prenotazione.setOraFine(LocalTime.of(12, 0));

        assertEquals("serie-1", prenotazione.getIdSerie());
        assertSame(nuovaAula, prenotazione.getAula());
        assertSame(nuovoDocente, prenotazione.getDocente());
        assertEquals(TipoAttivita.ESAME, prenotazione.getTipoAttivita());
        assertEquals("Esame", prenotazione.getDenominazione());
        assertEquals(nuovaData, prenotazione.getData());
        assertEquals(LocalTime.of(11, 0), prenotazione.getOraInizio());
        assertEquals(LocalTime.of(12, 0), prenotazione.getOraFine());
    }

    @Test
    public void recurrenceIsFalseForNullOrBlankSeriesAndTrueForSeriesId() {
        assertTrue(prenotazione.isSingola());
        assertFalse(prenotazione.isRicorrente());

        prenotazione.setIdSerie("   ");
        assertTrue(prenotazione.isSingola());
        assertFalse(prenotazione.isRicorrente());

        prenotazione.setIdSerie("serie-1");
        assertTrue(prenotazione.isRicorrente());
        assertFalse(prenotazione.isSingola());
    }

    @Test
    public void inProgressUsesStartInclusiveAndEndExclusiveInterval() {
        assertFalse(prenotazione.isInCorso(data.atTime(8, 59)));
        assertTrue(prenotazione.isInCorso(data.atTime(9, 0)));
        assertTrue(prenotazione.isInCorso(data.atTime(9, 59)));
        assertFalse(prenotazione.isInCorso(data.atTime(10, 0)));
        assertFalse(prenotazione.isInCorso(data.plusDays(1).atTime(9, 30)));
    }

    @Test
    public void concludedIncludesExactEndTime() {
        assertFalse(prenotazione.isConclusa(data.atTime(9, 59)));
        assertTrue(prenotazione.isConclusa(data.atTime(10, 0)));
        assertTrue(prenotazione.isConclusa(data.plusDays(1).atStartOfDay()));
    }

    @Test
    public void overlapRequiresSameDateAndIntersectingIntervals() {
        Prenotazione sovrapposta = creaPrenotazione("p2", null, aula, docente, data,
                LocalTime.of(9, 30), LocalTime.of(10, 30));
        Prenotazione adiacente = creaPrenotazione("p3", null, aula, docente, data,
                LocalTime.of(10, 0), LocalTime.of(11, 0));

        assertTrue(prenotazione.siSovrapponeA(sovrapposta));
        assertFalse(prenotazione.siSovrapponeA(adiacente));
        assertFalse(prenotazione.sovrappone(data.plusDays(1),
                LocalTime.of(9, 30), LocalTime.of(9, 45)));
        assertTrue(prenotazione.sovrappone(data,
                LocalTime.of(9, 59), LocalTime.of(10, 30)));
    }

    @Test
    public void compareToOrdersByDateThenStartThenRoomAndId() {
        Prenotazione giornoPrecedente = creaPrenotazione("z", null, aula, docente,
                data.minusDays(1), LocalTime.of(9, 0), LocalTime.of(10, 0));
        Prenotazione inizioPrecedente = creaPrenotazione("z", null, aula, docente,
                data, LocalTime.of(8, 0), LocalTime.of(9, 0));
        Prenotazione aulaPrecedente = creaPrenotazione("a", null,
                new Aula("A0", "Aula", "Edificio A", 0, 20), docente, data,
                LocalTime.of(9, 0), LocalTime.of(10, 0));
        Prenotazione idPrecedente = creaPrenotazione("p0", null, aula, docente, data,
                LocalTime.of(9, 0), LocalTime.of(10, 0));

        assertTrue(giornoPrecedente.compareTo(prenotazione) < 0);
        assertTrue(inizioPrecedente.compareTo(prenotazione) < 0);
        assertTrue(aulaPrecedente.compareTo(prenotazione) < 0);
        assertTrue(idPrecedente.compareTo(prenotazione) < 0);
    }

    @Test
    public void equalityAndHashCodeDependOnId() {
        Prenotazione stessaIdentita = creaPrenotazione("p1", "altra-serie",
                new Aula("B2", "Diversa", "Edificio B", 2, 10),
                new Docente("Anna", "Bianchi", "anna@unisa.it"), data.plusDays(2),
                LocalTime.NOON, LocalTime.of(13, 0));
        Prenotazione diversa = creaPrenotazione("p2", null, aula, docente, data,
                LocalTime.of(9, 0), LocalTime.of(10, 0));

        assertEquals(prenotazione, stessaIdentita);
        assertEquals(prenotazione.hashCode(), stessaIdentita.hashCode());
        assertNotEquals(prenotazione, diversa);
        assertNotEquals(prenotazione, null);
        assertNotEquals(prenotazione, "p1");
    }

    @Test
    public void toStringContainsBookingDetails() {
        assertEquals("2030-05-12 [09:00 - 10:00] | Aula: A1 | Docente: "
                + "Rossi Mario (mario@unisa.it) | Attività: Programmazione (LEZIONE)",
                prenotazione.toString());
    }

    private static Prenotazione creaPrenotazione(String id, String idSerie, Aula aula,
            Docente docente, LocalDate data, LocalTime inizio, LocalTime fine) {
        return new Prenotazione(id, idSerie, aula, docente, TipoAttivita.LEZIONE,
                "Programmazione", data, inizio, fine);
    }
}
