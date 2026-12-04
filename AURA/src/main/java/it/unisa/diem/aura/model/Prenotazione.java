/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.aura.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
/**
 * @brief Rappresenta una prenotazione di un'aula per una specifica attività.
 *
 * @invariant
 * L'identificativo univoco della prenotazione non è mai nullo o vuoto.
 *
 *  @invariant
 * I riferimenti ad aula, docente e tipologia attività non sono mai nulli.
 * 
 * @invariant
 * La denominazione dell'attività non è mai nulla o vuota.
 * 
 * @Invariant
 * La data e gli orari non sono mai nulli e l'orario di inizio è strettamente precedente all'orario di fine
 *
 * @Invariant 
 * Se idSerie è valorizzato, la prenotazione appartiene a una serie ricorrente (vedi #isRicorrente); se idSerie è null, la prenotazione è un evento singolo (vedi #isSingola).
 */
public class Prenotazione implements Comparable<Prenotazione>{
    private String id;
    private String idSerie;
    private Aula aula;
    private Docente docente;
    private TipoAttivita tipoAttivita;
    private String denominazione;
    private LocalDate data;
    private LocalTime oraInizio;
    private LocalTime oraFine;
    
    /**
     * @brief Costruisce una nuova istanza di Prenotazione.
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
     * id != null && !id.isBlank()
     * @pre
     * aula != null && docente != null && tipoAttivita != null
     * @pre
     * denominazione != null && !denominazione.isBlank()
     * @pre
     * data != null && oraInizio != null && oraFine != null && oraInizio.isBefore(oraFine)
     * @post
     * Viene creata una prenotazione con tutti gli attributi inizializzati ai
     * rispettivi valori passati come parametro.
     */
    public Prenotazione(String id, String idSerie, Aula aula, Docente docente,
                        TipoAttivita tipoAttivita, String denominazione,
                        LocalDate data, LocalTime oraInizio, LocalTime oraFine) {}
    
    /**
     * @brief Restituisce l'id univoco della prenotazione.
     * @return La stringa identificativa della prenotazione.
     */
    public String getId() {}

    /**
     * @brief Restituisce l'id della serie ricorrente a cui appartiene
     *        la prenotazione.
     * @return L'identificativo della serie, oppure null se la prenotazione è singola.
     */
    public String getIdSerie() {}
    
    /**
     * @brief Imposta l'identificativo della serie ricorrente associata alla
     *        prenotazione.
     * @param[in] idSerie Il nuovo identificativo di serie, oppure null per
     *                    rendere la prenotazione singola.
     * @post
     * L'attributo idSerie è aggiornato al valore specificato (vedi #isRicorrente e #isSingola)
     */
    public void setIdSerie(String idSerie) {}
    
    /**
     * @brief Restituisce l'aula associata alla prenotazione.
     * @return L'oggetto Aula prenotato.
     */
    public Aula getAula() {}
    
    /**
     * @brief Modifica l'aula associata alla prenotazione.
     * @param[in] aula La nuova aula da associare.
     * @pre
     * aula != null
     * @post
     * L'aula della prenotazione corrisponde al parametro aula.
     */
    public void setAula(Aula aula) {}
    
    /**
     * @brief Restituisce il docente titolare della prenotazione.
     * @return L'oggetto Docente associato.
     */
    public Docente getDocente() {}

    /**
     * @brief Modifica il docente titolare della prenotazione.
     * @param[in] docente Il nuovo docente da associare.
     * @pre
     * docente != null
     * @post
     * Il docente della prenotazione corrisponde al parametro docente.
     */
    public void setDocente(Docente docente) {}
    
    /**
     * @brief Restituisce il codice identificativo dell'aula prenotata.
     * @return Il codice dell'aula associata
     */
    public String getCodiceAula() {}

    /**
     * @brief Restituisce l'indirizzo e-mail del docente titolare della prenotazione.
     * @return L'e-mail del docente associato
     */
    public String getEmailDocente() {}

    /**
     * @brief Restituisce la tipologia di attività della prenotazione.
     * @return Il valore dell'enumerazione TipoAttivita associato.
     */
    public TipoAttivita getTipoAttivita() {}
    
    /**
     * @brief Modifica la tipologia di attività della prenotazione.
     * @param[in] tipoAttivita La nuova tipologia di attività.
     * @pre
     * tipoAttivita != null
     * @post
     * La tipologia di attività corrisponde al parametro tipoAttivita.
     */
    public void setTipoAttivita(TipoAttivita tipoAttivita) {}

    /**
     * @brief Restituisce la denominazione dell'attività prenotata.
     * @return La stringa contenente la denominazione dell'attività.
     */
    public String getDenominazione() {}

    /**
     * @brief Modifica la denominazione dell'attività prenotata.
     * @param[in] denominazione La nuova denominazione dell'attività.
     * @pre
     * denominazione != null && !denominazione.isBlank()
     * @post
     * La denominazione della prenotazione corrisponde al parametro denominazione.
     */
    public void setDenominazione(String denominazione) {}

    /**
     * @brief Restituisce la data della prenotazione.
     * @return L'oggetto LocalDate relativo al giorno prenotato.
     */
    public LocalDate getData() {}

    /**
     * @brief Modifica la data della prenotazione.
     * @param[in] data La nuova data della prenotazione.
     * @pre
     * data != null
     * @post
     * La data della prenotazione corrisponde al parametro data.
     */
    public void setData(LocalDate data) {}
    
    /**
     * @brief Restituisce l'orario di inizio della prenotazione.
     * @return L'oggetto LocalTime corrispondente all'inizio dell'occupazione.
     */
    public LocalTime getOraInizio() {}

    /**
     * @brief Modifica l'orario di inizio della prenotazione.
     * @param[in] oraInizio Il nuovo orario di inizio.
     * @pre
     * oraInizio != null && oraInizio.isBefore(oraFine)
     * @post
     * L'orario di inizio corrisponde al parametro oraInizio.
     */
    public void setOraInizio(LocalTime oraInizio) {}
    
    /**
     * @brief Restituisce l'orario di fine della prenotazione.
     * @return L'oggetto LocalTime corrispondente al termine dell'occupazione.
     */
    public LocalTime getOraFine() {}

    /**
     * @brief Modifica l'orario di fine della prenotazione.
     * @param[in] oraFine Il nuovo orario di fine.
     * @pre
     * oraFine != null && oraInizio.isBefore(oraFine)
     * @post
     * L'orario di fine corrisponde al parametro oraFine.
     */
    public void setOraFine(LocalTime oraFine) {}

    /**
     * @brief Verifica se la prenotazione fa parte di una serie ricorrente.
     * @return true se idSerie non è nullo (e non vuoto), false altrimenti.
     */
    public boolean isRicorrente() {}
    
    /**
     * @brief Verifica se la prenotazione è un evento singolo non ricorrente.
     * @return true se la prenotazione non appartiene ad alcuna serie (vedi #isRicorrente), false altrimenti.
     */
    public boolean isSingola() {}

    /**
     * @brief Verifica se la prenotazione è attualmente in corso rispetto all'istante temporale specificato.
     * @param[in] adesso Data e ora rispetto a cui verificare lo stato.
     * @pre
     * adesso != null
     * @return true se adesso ricade nella data della prenotazione e nella fascia [oraInizio, oraFine), false altrimenti.
     */
    public boolean isInCorso(LocalDateTime adesso) {}
    
    /**
     * @brief Verifica se la prenotazione è già terminata rispetto all'istante temporale specificato.
     * @param[in] adesso Data e ora rispetto a cui verificare la conclusione.
     * @pre
     * adesso != null
     * @return true se l'istante di fine (data + oraFine) è precedente o uguale ad adesso, false altrimenti.
     */
    public boolean isConclusa(LocalDateTime adesso) {}

    /**
     * @brief Verifica se questa prenotazione si sovrappone temporalmente a un'altra prenotazione.
     * @param[in] altra L'altra prenotazione con cui verificare la sovrapposizione.
     * @pre
     * altra != null
     * @return true se le due prenotazioni si svolgono nella stessa data e le rispettive fasce orarie
     * si intersecano (vedi #sovrappone), false altrimenti.
     */
    public boolean siSovrapponeA(Prenotazione altra) {}
    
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
    public boolean sovrappone(LocalDate data, LocalTime inizio, LocalTime fine) {}

    /**
     * @brief Confronta questa prenotazione con un'altra secondo l'ordine
     * cronologico (data, ora di inizio e ora di fine).
     * @param[in] altra La prenotazione da confrontare.
     * @pre
     * altra != null
     * @return Un intero negativo, zero o positivo se questa prenotazione è
     * rispettivamente precedente, contemporanea o successiva ad altra.
     */
    @Override
    public int compareTo(Prenotazione altra) {}

    /**
     * @brief Verifica l'uguaglianza tra questa prenotazione e un altro oggetto
     * sulla base dell'identificativo univoco id.
     * @param[in] o L'oggetto da confrontare con la prenotazione corrente.
     * @return true se o è un'istanza di Prenotazione con lo stesso id,
     * false altrimenti.
     */
    @Override
    public boolean equals(Object o) {}

    /**
     * @brief Restituisce il codice hash della prenotazione, coerente con #equals.
     * @return Il valore hash calcolato a partire dall'identificativo id.
     */
    @Override
    public int hashCode() {}

    /**
     * @brief Restituisce una rappresentazione testuale della prenotazione.
     * @return Una stringa contenente i principali dettagli della
     * prenotazione (data, fascia oraria, aula, docente e attività).
     */
    @Override
    public String toString() {}
}
}
