package it.unisa.diem.aura.model;

import it.unisa.diem.aura.exceptions.ValidazioneException; 
import it.unisa.diem.aura.service.ValidatoreDominio;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;

/**
 * @class Prenotazione
 * @brief Rappresenta una prenotazione di un'aula per una specifica attività.
 *
 * Incapsula lo stato di una prenotazione (identificativo, eventuale serie ricorrente,
 * aula, docente, tipologia di attività, denominazione, data e fascia oraria) e
 * fornisce le operazioni per verificare lo stato temporale e le sovrapposizioni
 * con altri impegni.
 *
 * @invariant id != null && !id.trim().isEmpty()
 * @invariant idSerie == null || !idSerie.trim().isEmpty()
 * @invariant aula != null
 * @invariant docente != null
 * @invariant tipoAttivita != null
 * @invariant denominazione != null && !denominazione.trim().isEmpty()
 * @invariant data != null
 * @invariant oraInizio != null && oraFine != null && oraInizio.isBefore(oraFine)
 */
public class Prenotazione implements Comparable<Prenotazione>{
    private String id;                 ///< Identificativo univoco della prenotazione.
    private String idSerie;            ///< Identificativo della serie ricorrente (null se prenotazione singola).
    private Aula aula;                 ///< Aula universitaria oggetto della prenotazione.
    private Docente docente;           ///< Docente titolare dell'attività prenotata.
    private TipoAttivita tipoAttivita; ///< Tipologia di attività prevista (es. LEZIONE, ESAME).
    private String denominazione;      ///< Denominazione o descrizione sintetica dell'attività.
    private LocalDate data;            ///< Data in cui si svolge la prenotazione.
    private LocalTime oraInizio;       ///< Orario di inizio dell'occupazione dell'aula.
    private LocalTime oraFine;         ///< Orario di fine dell'occupazione dell'aula.
    
    /**
     * @brief Costruttore dell'entità Prenotazione.
     *
     * Inizializza una nuova istanza di Prenotazione associandola a un'aula,
     * a un docente e a uno specifico intervallo temporale.
     * 
     * @param[in] id Identificativo univoco della prenotazione.
     * @param[in] idSerie Identificativo della serie ricorrente, oppure null se
     *                    la prenotazione è singola.
     * @param[in] aula L'aula oggetto della prenotazione.
     * @param[in] docente Il docente titolare della prenotazione.
     * @param[in] tipoAttivita La tipologia di attività prevista.
     * @param[in] denominazione Il nome o la descrizione dell'attività.
     * @param[in] data La data in cui si svolge la prenotazione.
     * @param[in] oraInizio L'orario di inizio dell'occupazione.
     * @param[in] oraFine L'orario di fine dell'occupazione.
     * @pre
     * id != null && !id.trim().isEmpty()
     * @pre
     * aula != null && docente != null && tipoAttivita != null
     * @pre
     * denominazione != null && !denominazione.trim().isEmpty()
     * @pre
     * data != null && oraInizio != null && oraFine != null && oraInizio.isBefore(oraFine)
     * @post
     * Viene creata una prenotazione con tutti gli attributi inizializzati ai
     * rispettivi valori passati come parametro.
     */
    public Prenotazione(String id, String idSerie, Aula aula, Docente docente,
                        TipoAttivita tipoAttivita, String denominazione,
                        LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        this.id = id;
        this.idSerie = idSerie;
        this.aula = aula;
        this.docente = docente;
        this.tipoAttivita = tipoAttivita;
        this.denominazione = denominazione;
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;

        new ValidatoreDominio().validaPrenotazione(this); //validatore del dominio, attenzione in fase di test
    }
    
    /**
     * @brief Restituisce l'id univoco della prenotazione.
     * @return La stringa identificativa della prenotazione.
     */
    public String getId() {
        return this.id;
    }

    /**
     * @brief Restituisce l'id della serie ricorrente a cui appartiene
     * la prenotazione.
     * @return L'identificativo della serie, oppure null se la prenotazione è singola.
     */
    public String getIdSerie() {
        return this.idSerie;
    }
    
    /**
     * @brief Imposta l'identificativo della serie ricorrente associata alla
     * prenotazione.
     * @param[in] idSerie Il nuovo identificativo di serie, oppure null per
     * rendere la prenotazione singola.
     * @post
     * L'attributo idSerie è aggiornato al valore specificato (vedi #isRicorrente e #isSingola)
     */
    public void setIdSerie(String idSerie) {
        this.idSerie = idSerie;
    }
    
    /**
     * @brief Restituisce l'aula associata alla prenotazione.
     * @return L'oggetto Aula prenotato.
     */
    public Aula getAula() {
        return this.aula;
    }
    
    /**
     * @brief Modifica l'aula associata alla prenotazione.
     * @param[in] aula La nuova aula da associare.
     * @pre
     * aula != null
     * @post
     * L'aula della prenotazione corrisponde al parametro aula.
     */
    public void setAula(Aula aula) {
        this.aula = aula;
    }
    
    /**
     * @brief Restituisce il docente titolare della prenotazione.
     * @return L'oggetto Docente associato.
     */
    public Docente getDocente() {
        return this.docente;
    }

    /**
     * @brief Modifica il docente titolare della prenotazione.
     * @param[in] docente Il nuovo docente da associare.
     * @pre
     * docente != null
     * @post
     * Il docente della prenotazione corrisponde al parametro docente.
     */
    public void setDocente(Docente docente) {
        this.docente = docente;
    }
    
    /**
     * @brief Restituisce il codice identificativo dell'aula prenotata.
     * @return Il codice dell'aula associata
     */
    public String getCodiceAula() {
        return this.aula.getCodice();
    }

    /**
     * @brief Restituisce l'indirizzo e-mail del docente titolare della prenotazione.
     * @return L'e-mail del docente associato
     */
    public String getEmailDocente() {
        return this.docente.getEmail();
    }

    /**
     * @brief Restituisce la tipologia di attività della prenotazione.
     * @return Il valore dell'enumerazione TipoAttivita associato.
     */
    public TipoAttivita getTipoAttivita() {
        return this.tipoAttivita;
    }
    
    /**
     * @brief Modifica la tipologia di attività della prenotazione.
     * @param[in] tipoAttivita La nuova tipologia di attività.
     * @pre
     * tipoAttivita != null
     * @post
     * La tipologia di attività corrisponde al parametro tipoAttivita.
     */
    public void setTipoAttivita(TipoAttivita tipoAttivita) {
        this.tipoAttivita = tipoAttivita;
    }

    /**
     * @brief Restituisce la denominazione dell'attività prenotata.
     * @return La stringa contenente la denominazione dell'attività.
     */
    public String getDenominazione() {
        return this.denominazione;
    }

    /**
     * @brief Modifica la denominazione dell'attività prenotata.
     * @param[in] denominazione La nuova denominazione dell'attività.
     * @pre
     * denominazione != null && !denominazione.trim().isEmpty()
     * @post
     * La denominazione della prenotazione corrisponde al parametro denominazione.
     */
    public void setDenominazione(String denominazione) {
        this.denominazione = denominazione;
    }

    /**
     * @brief Restituisce la data della prenotazione.
     * @return L'oggetto LocalDate relativo al giorno prenotato.
     */
    public LocalDate getData() {
        return this.data;
    }

    /**
     * @brief Modifica la data della prenotazione.
     * @param[in] data La nuova data della prenotazione.
     * @pre
     * data != null
     * @post
     * La data della prenotazione corrisponde al parametro data.
     */
    public void setData(LocalDate data) {
        this.data = data;
    }
    
    /**
     * @brief Restituisce l'orario di inizio della prenotazione.
     * @return L'oggetto LocalTime corrispondente all'inizio dell'occupazione.
     */
    public LocalTime getOraInizio() {
        return this.oraInizio;
    }

    /**
     * @brief Modifica l'orario di inizio della prenotazione.
     * @param[in] oraInizio Il nuovo orario di inizio.
     * @pre
     * oraInizio != null && oraInizio.isBefore(oraFine)
     * @post
     * L'orario di inizio corrisponde al parametro oraInizio.
     */
    public void setOraInizio(LocalTime oraInizio) {
        this.oraInizio = oraInizio;
    }
    
    /**
     * @brief Restituisce l'orario di fine della prenotazione.
     * @return L'oggetto LocalTime corrispondente al termine dell'occupazione.
     */
    public LocalTime getOraFine() {
        return this.oraFine;
    }

    /**
     * @brief Modifica l'orario di fine della prenotazione.
     * @param[in] oraFine Il nuovo orario di fine.
     * @pre
     * oraFine != null && oraInizio.isBefore(oraFine)
     * @post
     * L'orario di fine corrisponde al parametro oraFine.
     */
    public void setOraFine(LocalTime oraFine) {
        this.oraFine = oraFine;
    }

    /**
     * @brief Verifica se la prenotazione fa parte di una serie ricorrente.
     * @return true se idSerie non è nullo (e non vuoto), false altrimenti.
     */
    public boolean isRicorrente() {
        if (this.idSerie != null && !this.idSerie.trim().isEmpty()) {
            return true;
        } else {
            return false;
        }
    }
    
    /**
     * @brief Verifica se la prenotazione è un evento singolo non ricorrente.
     * @return true se la prenotazione non appartiene ad alcuna serie (vedi #isRicorrente), false altrimenti.
     */
    public boolean isSingola() {
        return !isRicorrente();
    }

    /**
     * @brief Verifica se la prenotazione è attualmente in corso rispetto all'istante temporale specificato.
     * @param[in] adesso Data e ora rispetto a cui verificare lo stato.
     * @pre
     * adesso != null
     * @return true se adesso ricade nella data della prenotazione e nella fascia [oraInizio, oraFine), false altrimenti.
     */
    public boolean isInCorso(LocalDateTime adesso) {
        LocalDateTime inizio = this.data.atTime(this.oraInizio);
        LocalDateTime fine = this.data.atTime(this.oraFine);

        return !adesso.isBefore(inizio) && adesso.isBefore(fine);
    }
    
    /**
     * @brief Verifica se la prenotazione è già terminata rispetto all'istante temporale specificato.
     * @param[in] adesso Data e ora rispetto a cui verificare la conclusione.
     * @pre
     * adesso != null
     * @return true se l'istante di fine (data + oraFine) è precedente o uguale ad adesso, false altrimenti.
     */
    public boolean isConclusa(LocalDateTime adesso) {
        LocalDateTime fine = this.data.atTime(this.oraFine);
        return !adesso.isBefore(fine);
    }

    /**
     * @brief Verifica se questa prenotazione si sovrappone temporalmente a un'altra prenotazione.
     * @param[in] altra L'altra prenotazione con cui verificare la sovrapposizione.
     * @pre
     * altra != null
     * @return true se le due prenotazioni si svolgono nella stessa data e le rispettive fasce orarie
     * si intersecano (vedi #sovrappone), false altrimenti.
     */
    public boolean siSovrapponeA(Prenotazione altra) {
        return this.sovrappone(altra.data, altra.oraInizio, altra.oraFine);
    }
    
    /**
     * @brief Verifica se la prenotazione si sovrappone all'intervallo
     * temporale specificato.
     * @param[in] data La data da confrontare.
     * @param[in] inizio L'orario di inizio dell'intervallo da verificare.
     * @param[in] fine L'orario di fine dell'intervallo da verificare.
     * @pre
     * data != null && inizio != null && fine != null && inizio.isBefore(fine)
     * @return true se la data coincide con quella della prenotazione e gli
     * intervalli [oraInizio, oraFine) e [inizio, fine) si sovrappongono, false altrimenti.
     */
    public boolean sovrappone(LocalDate data, LocalTime inizio, LocalTime fine) {
        return this.data.equals(data)
                && this.oraInizio.isBefore(fine)
                && this.oraFine.isAfter(inizio);
    }

/**
     * @brief Confronta questa prenotazione con un'altra secondo l'ordine cronologico deterministico.
     *
     * L'ordinamento avviene per data e ora di inizio crescenti e, a parità,
     * per codice identificativo dell'aula e identificativo univoco della prenotazione.
     *
     * @pre altra != null
     * @param[in] altra La prenotazione da confrontare.
     * @return Un intero negativo, zero o positivo se questa prenotazione è
     * rispettivamente precedente, contemporanea o successiva ad altra.
     */
    @Override
    public int compareTo(Prenotazione altra) {
        int cmp = this.data.compareTo(altra.data);
        if (cmp != 0) {
            return cmp;
        }
        cmp = this.oraInizio.compareTo(altra.oraInizio);
        if (cmp != 0) {
            return cmp;
        }
        cmp = this.aula.getCodice().compareTo(altra.aula.getCodice());
        if (cmp != 0) {
            return cmp;
        }
        return this.id.compareTo(altra.id);
    }

    /**
     * @brief Verifica l'uguaglianza tra questa prenotazione e un altro oggetto
     * sulla base dell'identificativo univoco id.
     * @param[in] o L'oggetto da confrontare con la prenotazione corrente.
     * @return true se o è un'istanza di Prenotazione con lo stesso id,
     * false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Prenotazione)) {
            return false;
        }
        Prenotazione that = (Prenotazione) o;
        return Objects.equals(this.id, that.id);
    }

    /**
     * @brief Restituisce il codice hash della prenotazione, coerente con #equals.
     * @return Il valore hash calcolato a partire dall'identificativo id.
     */
    @Override
    public int hashCode() {
        return Objects.hashCode(this.id);
    }

    /**
     * @brief Restituisce una rappresentazione testuale della prenotazione.
     * @return Una stringa contenente i principali dettagli della
     * prenotazione (data, fascia oraria, aula, docente e attività).
     */
    @Override
    public String toString() {
        return String.format("%s [%s - %s] | Aula: %s | Docente: %s | Attività: %s (%s)",
                data,
                oraInizio,
                oraFine,
                aula.getCodice(),
                docente,
                denominazione,
                tipoAttivita);
    }
}
