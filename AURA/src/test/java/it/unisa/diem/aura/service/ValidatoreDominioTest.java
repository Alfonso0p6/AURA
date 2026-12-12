/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.aura.service;

import it.unisa.diem.aura.exceptions.ValidazioneException;
import it.unisa.diem.aura.model.Aula;
import it.unisa.diem.aura.model.Docente;
import it.unisa.diem.aura.model.Prenotazione;
import it.unisa.diem.aura.model.TipoAttivita;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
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

public class ValidatoreDominioTest {
    
    private static final ZoneId ZONE = ZoneId.of("Europe/Rome");
    private static final LocalDate OGGI = LocalDate.of(2030, 5, 6);
    private static final LocalTime ORA_CORRENTE = LocalTime.of(10, 0);

    private ValidatoreDominio instance;
    private Aula aulaValida;
    private Docente docenteValido;

    public ValidatoreDominioTest() {
    }
    
    @BeforeAll
    public static void setUpClass() {
    }
    
    @AfterAll
    public static void tearDownClass() {
    }
    
    @BeforeEach
    public void setUp() {
        Clock clockFisso = Clock.fixed(
                LocalDateTime.of(OGGI, ORA_CORRENTE).atZone(ZONE).toInstant(),
                ZONE);
        instance = new ValidatoreDominio(clockFisso);
        aulaValida = new Aula("A1", "Aula Magna", "Edificio A", 1, 100);
        docenteValido = new Docente("Mario", "Rossi", "mario.rossi@unisa.it");
    }
    
    @AfterEach
    public void tearDown() {
    }
    
    @Test
    public void testCostruttorePredefinito() {
        ValidatoreDominio defaultValidator = new ValidatoreDominio();
        assertDoesNotThrow(() -> defaultValidator.validaAula(aulaValida));
        assertDoesNotThrow(() -> defaultValidator.validaDocente(docenteValido));
    }
    /**
     * Test of validaAula method, of class ValidatoreDominio.
     */
    @Test
    public void testValidaAula() {
        Aula seminterratoCapienzaMinima = new Aula("S1", "Laboratorio", "Edificio F", -1, 1);

        assertDoesNotThrow(() -> instance.validaAula(aulaValida));
        assertDoesNotThrow(() -> instance.validaAula(seminterratoCapienzaMinima));

        assertThrows(ValidazioneException.class, () -> instance.validaAula(null));

        Aula capienzaZero = new Aula("A2", "Aula Piccola", "Edificio A", 0, 0);
        Aula capienzaNegativa = new Aula("A3", "Aula Errata", "Edificio A", 0, -5);
        assertThrows(ValidazioneException.class, () -> instance.validaAula(capienzaZero));
        assertThrows(ValidazioneException.class, () -> instance.validaAula(capienzaNegativa));
    }

    /**
     * Test of validaDocente method, of class ValidatoreDominio.
     */
    @Test
    public void testValidaDocente() {
        assertDoesNotThrow(() -> instance.validaDocente(docenteValido));

        assertThrows(ValidazioneException.class, () -> instance.validaDocente(null));

        Docente senzaChiocciola = new Docente("Mario", "Rossi", "mario.rossi.unisa.it");
        Docente senzaTld = new Docente("Mario", "Rossi", "mario@unisa");
        Docente doppiaChiocciola = new Docente("Mario", "Rossi", "mario@@unisa.it");
        Docente conSpazioInterno = new Docente("Mario", "Rossi", "mario rossi@unisa.it");

        assertThrows(ValidazioneException.class, () -> instance.validaDocente(senzaChiocciola));
        assertThrows(ValidazioneException.class, () -> instance.validaDocente(senzaTld));
        assertThrows(ValidazioneException.class, () -> instance.validaDocente(doppiaChiocciola));
        assertThrows(ValidazioneException.class, () -> instance.validaDocente(conSpazioInterno));
    }

    /**
     * Test of validaPrenotazione method, of class ValidatoreDominio.
     */
    @Test
    public void testValidaPrenotazione() {
        Prenotazione singolaOggi = creaPrenotazione("p1", null, aulaValida, docenteValido,
                OGGI, LocalTime.of(10, 0), LocalTime.of(11, 0));
        Prenotazione ricorrenteFutura = creaPrenotazione("p2", "serie-1", aulaValida, docenteValido,
                OGGI.plusDays(1), LocalTime.of(9, 0), LocalTime.of(10, 0));

        assertDoesNotThrow(() -> instance.validaPrenotazione(singolaOggi));
        assertDoesNotThrow(() -> instance.validaPrenotazione(ricorrenteFutura));

        assertThrows(ValidazioneException.class, () -> instance.validaPrenotazione(null));

        Prenotazione serieSpazi = creaPrenotazione("p3", "   ", aulaValida, docenteValido,
                OGGI.plusDays(1), LocalTime.of(9, 0), LocalTime.of(10, 0));
        assertThrows(ValidazioneException.class, () -> instance.validaPrenotazione(serieSpazi));

        Prenotazione orariUguali = creaPrenotazione("p4", null, aulaValida, docenteValido,
                OGGI.plusDays(1), LocalTime.of(11, 0), LocalTime.of(11, 0));
        Prenotazione inizioDopoFine = creaPrenotazione("p5", null, aulaValida, docenteValido,
                OGGI.plusDays(1), LocalTime.of(12, 0), LocalTime.of(11, 0));
        assertThrows(ValidazioneException.class, () -> instance.validaPrenotazione(orariUguali));
        assertThrows(ValidazioneException.class, () -> instance.validaPrenotazione(inizioDopoFine));

        Prenotazione dataPassata = creaPrenotazione("p6", null, aulaValida, docenteValido,
                OGGI.minusDays(1), LocalTime.of(11, 0), LocalTime.of(12, 0));
        Prenotazione oggiOraPassata = creaPrenotazione("p7", null, aulaValida, docenteValido,
                OGGI, LocalTime.of(9, 59), LocalTime.of(11, 0));
        assertThrows(ValidazioneException.class, () -> instance.validaPrenotazione(dataPassata));
        assertThrows(ValidazioneException.class, () -> instance.validaPrenotazione(oggiOraPassata));

        Aula aulaInvalida = new Aula("Z1", "Aula", "Edificio Z", 0, 0);
        Docente docenteInvalido = new Docente("Anna", "Bianchi", "email-errata");
        Prenotazione conAulaInvalida = creaPrenotazione("p8", null, aulaInvalida, docenteValido,
                OGGI.plusDays(1), LocalTime.of(9, 0), LocalTime.of(10, 0));
        Prenotazione conDocenteInvalido = creaPrenotazione("p9", null, aulaValida, docenteInvalido,
                OGGI.plusDays(1), LocalTime.of(9, 0), LocalTime.of(10, 0));
        assertThrows(ValidazioneException.class, () -> instance.validaPrenotazione(conAulaInvalida));
        assertThrows(ValidazioneException.class, () -> instance.validaPrenotazione(conDocenteInvalido));
    }

    /**
     * Test of validaPrenotazioneInCorso method, of class ValidatoreDominio.
     */
    @Test
    public void testValidaPrenotazioneInCorso() {
        Prenotazione inCorso = creaPrenotazione("p1", null, aulaValida, docenteValido,
                OGGI, LocalTime.of(9, 0), LocalTime.of(11, 0));
        Prenotazione futura = creaPrenotazione("p2", "serie-1", aulaValida, docenteValido,
                OGGI.plusDays(1), LocalTime.of(9, 0), LocalTime.of(10, 0));

        assertDoesNotThrow(() -> instance.validaPrenotazioneInCorso(inCorso));
        assertDoesNotThrow(() -> instance.validaPrenotazioneInCorso(futura));

        assertThrows(ValidazioneException.class, () -> instance.validaPrenotazioneInCorso(null));

        Prenotazione serieSpazi = creaPrenotazione("p3", "   ", aulaValida, docenteValido,
                OGGI, LocalTime.of(9, 0), LocalTime.of(11, 0));
        Prenotazione dataPassata = creaPrenotazione("p4", null, aulaValida, docenteValido,
                OGGI.minusDays(1), LocalTime.of(9, 0), LocalTime.of(11, 0));
        Prenotazione orariInvertiti = creaPrenotazione("p5", null, aulaValida, docenteValido,
                OGGI, LocalTime.of(11, 0), LocalTime.of(10, 0));

        assertThrows(ValidazioneException.class, () -> instance.validaPrenotazioneInCorso(serieSpazi));
        assertThrows(ValidazioneException.class, () -> instance.validaPrenotazioneInCorso(dataPassata));
        assertThrows(ValidazioneException.class, () -> instance.validaPrenotazioneInCorso(orariInvertiti));
    }

    private static Prenotazione creaPrenotazione(String id, String idSerie, Aula aula,
            Docente docente, LocalDate data, LocalTime inizio, LocalTime fine) {
        return new Prenotazione(id, idSerie, aula, docente, TipoAttivita.LEZIONE,
                "Ingegneria del Software", data, inizio, fine);
    }
    
}
