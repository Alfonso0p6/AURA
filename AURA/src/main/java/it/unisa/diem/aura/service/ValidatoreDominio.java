package it.unisa.diem.aura.service;

import it.unisa.diem.aura.exceptions.ValidazioneException;
import it.unisa.diem.aura.model.Aula;
import it.unisa.diem.aura.model.Docente;
import it.unisa.diem.aura.model.Prenotazione;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.regex.Pattern;

/**
 * @class ValidatoreDominio
 * @brief Centralizza le regole di validazione sintattica e semantica sulle
 * entità del sistema.
 *
 * Garantisce che nessun oggetto Aula, Docente o Prenotazione in stato
 * incoerente possa essere inserito o aggiornato nell'archivio dati.
 */
public class ValidatoreDominio {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final Clock clock; ///< Sorgente temporale utilizzata per i controlli rispetto alla data/ora corrente.

    /**
     * @brief Costruttore di default che utilizza il clock di sistema.
     */
    public ValidatoreDominio() {
        this.clock = null;
    }

    /**
     * @brief Costruttore parametrico con sorgente temporale iniettabile per
     * test deterministici.
     *
     * @pre clock != null
     * @param[in] clock Sorgente temporale da utilizzare per i vincoli su data e
     * ora corrente.
     */
    public ValidatoreDominio(Clock clock) {
        this.clock = clock;
    }
    /* funzione per gestire il clock in caso sia uguale a NULL */ 
    
    private Clock effectiveClock() {
    if (clock != null) {
        return clock;
    } else {
        return Clock.systemDefaultZone();
    }
    }

    /**
     * @brief Verifica i vincoli formali e di dominio di un'istanza di Aula.
     *
     * Controlla che il riferimento all'aula sia presente, che il codice sia
     * valorizzato, non composto da soli spazi e già normalizzato in maiuscolo
     * senza spazi superflui, che nome ed edificio siano valorizzati e non
     * composti da soli spazi e che la capienza sia strettamente maggiore di
     * zero.
     *
     * @param[in] aula L'istanza di Aula da sottoporre a validazione.
     * @throws ValidazioneException Se il riferimento all'aula manca oppure uno
     * o più attributi violano gli invarianti di dominio.
     */
    public void validaAula(Aula aula) throws ValidazioneException {
        if (aula == null) {
            throw new ValidazioneException("L'aula non può essere nulla.");
        }

        String codice = aula.getCodice();
        if (codice == null || codice.trim().isEmpty()) {
            throw new ValidazioneException("Il codice dell'aula è obbligatorio.");
        }
        if (!codice.equals(codice.trim()) || !codice.equals(codice.toUpperCase())) {
            throw new ValidazioneException(
                    "Il codice dell'aula deve essere già normalizzato in maiuscolo senza spazi superflui."
            );
        }

        String nome = aula.getNome();
        if (nome == null || nome.trim().isEmpty()) {
            throw new ValidazioneException("Il nome dell'aula è obbligatorio.");
        }

        String edificio = aula.getEdificio();
        if (edificio == null || edificio.trim().isEmpty()) {
            throw new ValidazioneException("L'edificio dell'aula è obbligatorio.");
        }

        if (aula.getCapienza() <= 0) {
            throw new ValidazioneException("La capienza dell'aula deve essere strettamente maggiore di zero.");
        }
    }

    /**
     * @brief Verifica i vincoli formali e di dominio di un'istanza di Docente.
     *
     * Controlla che il riferimento al docente sia presente, che nome, cognome
     * ed email istituzionale siano valorizzati e non composti da soli spazi e
     * che l'email rispetti il formato previsto dal dominio.
     *
     * @param[in] docente L'istanza di Docente da sottoporre a validazione.
     * @throws ValidazioneException Se il riferimento al docente manca oppure
     * uno o più attributi violano gli invarianti di dominio.
     */
    public void validaDocente(Docente docente) throws ValidazioneException {
        if (docente == null) {
            throw new ValidazioneException("Il docente non può essere nullo.");
        }

        String nome = docente.getNome();
        if (nome == null || nome.trim().isEmpty()) {
            throw new ValidazioneException("Il nome del docente è obbligatorio.");
        }

        String cognome = docente.getCognome();
        if (cognome == null || cognome.trim().isEmpty()) {
            throw new ValidazioneException("Il cognome del docente è obbligatorio.");
        }

        String email = docente.getEmail();
        if (email == null || email.trim().isEmpty()) {
            throw new ValidazioneException("L'e-mail istituzionale del docente è obbligatoria.");
        }

        String emailTrimmed = email.trim();
        if (!email.equals(emailTrimmed) || !EMAIL_PATTERN.matcher(emailTrimmed).matches()) {
            throw new ValidazioneException("L'indirizzo e-mail del docente non ha un formato valido.");
        }
    }

    /**
     * @brief Verifica i vincoli formali e di dominio di un'istanza di
     * Prenotazione.
     *
     * Controlla che il riferimento alla prenotazione sia presente, che i
     * riferimenti ad aula e docente siano valorizzati e validi, che data e
     * fasce orarie siano definite e coerenti (ora di inizio strettamente
     * precedente all'ora di fine) e che eventuali campi obbligatori rispettino
     * i vincoli previsti. Esclude i controlli di conflitto o sovrapposizione
     * rispetto alle prenotazioni già persistite.
     *
     * @param[in] prenotazione L'istanza di Prenotazione da sottoporre a
     * validazione.
     * @throws ValidazioneException Se il riferimento alla prenotazione manca
     * oppure uno o più attributi violano gli invarianti di dominio.
     */
    public void validaPrenotazione(Prenotazione prenotazione) throws ValidazioneException {
        validaPrenotazione(prenotazione, false);
    }

    void validaPrenotazioneInCorso(Prenotazione prenotazione) throws ValidazioneException {
        validaPrenotazione(prenotazione, true);
    }

    private void validaPrenotazione(Prenotazione prenotazione, boolean consentiInizioTrascorso)
            throws ValidazioneException {
        if (prenotazione == null) {
            throw new ValidazioneException("La prenotazione non può essere nulla.");
        }

        String id = prenotazione.getId();
        if (id == null || id.trim().isEmpty()) {
            throw new ValidazioneException("L'identificativo della prenotazione è obbligatorio.");
        }

        String idSerie = prenotazione.getIdSerie();
        if (idSerie != null && idSerie.trim().isEmpty()) {
            throw new ValidazioneException("L'identificativo di serie non può essere composto da soli spazi.");
        }

        validaAula(prenotazione.getAula());
        validaDocente(prenotazione.getDocente());

        if (prenotazione.getTipoAttivita() == null) {
            throw new ValidazioneException("Il tipo di attività è obbligatorio.");
        }

        String denominazione = prenotazione.getDenominazione();
        if (denominazione == null || denominazione.trim().isEmpty()) {
            throw new ValidazioneException("La denominazione dell'attività è obbligatoria.");
        }

        LocalDate data = prenotazione.getData();
        LocalTime oraInizio = prenotazione.getOraInizio();
        LocalTime oraFine = prenotazione.getOraFine();

        if (data == null) {
            throw new ValidazioneException("La data della prenotazione è obbligatoria.");
        }
        if (oraInizio == null) {
            throw new ValidazioneException("L'ora di inizio è obbligatoria.");
        }
        if (oraFine == null) {
            throw new ValidazioneException("L'ora di fine è obbligatoria.");
        }
        if (!oraInizio.isBefore(oraFine)) {
            throw new ValidazioneException("L'ora di inizio deve essere precedente all'ora di fine.");
        }

        Clock clk = effectiveClock();
        LocalDate oggi = LocalDate.now(clk);
        LocalDateTime adesso = LocalDateTime.now(clk);

        if (data.isBefore(oggi)) {
            throw new ValidazioneException("La data della prenotazione non può essere nel passato.");
        }
        if (!consentiInizioTrascorso && data.isEqual(oggi)
                && LocalDateTime.of(data, oraInizio).isBefore(adesso)) {
            throw new ValidazioneException("L'ora di inizio non può essere già trascorsa.");
        }
    }
}
