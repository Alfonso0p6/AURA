package it.unisa.diem.aura.service;

import it.unisa.diem.aura.exceptions.ValidazioneException;
import it.unisa.diem.aura.model.Aula;
import it.unisa.diem.aura.model.Docente;
import it.unisa.diem.aura.model.Prenotazione;
import java.time.Clock;

/**
 * @class ValidatoreDominio
 * @brief Centralizza le regole di validazione sintattica e semantica sulle
 * entità del sistema.
 *
 * Garantisce che nessun oggetto Aula, Docente o Prenotazione in stato
 * incoerente possa essere inserito o aggiornato nell'archivio dati.
 */
public class ValidatoreDominio {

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
    }
}
