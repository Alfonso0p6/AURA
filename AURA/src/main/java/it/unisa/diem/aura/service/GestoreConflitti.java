package it.unisa.diem.aura.service;

import it.unisa.diem.aura.exceptions.ConflittoPrenotazioneException;
import it.unisa.diem.aura.model.Aula;
import it.unisa.diem.aura.model.Prenotazione;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * @class Gestore Conflitti
 * @brief Componente dedicato al rilevamento delle sovrapposizioni orarie tra prenotazioni.
 * 
 * Isola la logica di controllo dei conflitti temporali, operando esclusivamente sulle collezioni passate in ingresso.
 * Utilizza i metodi di confronto temporale (siSovrapponeA, sovrappone) e gli identificativi esposti da Prenotazione
 * (getCodiceAula, getEmailDocente).
 */
public class GestoreConflitti {
    /**
     * @brief Verifica l'assenza di conflitti orari per una prenotazione da salvare
     * 
     * Confornta la prenotazione proposta con quelle già presenti nella collezione, controllando che non esistano
     * sovrapposizioni temporali né sulla stessa aula né per lo stesso docente. Permette di escludere dal controllo
     * una specifica prenotazione tramite il suo identificativo.
     * 
     * @pre prenotazioni != null
     * @pre nuova != null
     * 
     * @param[in] prenotazioni      Collezione delle prenotazioni esistenti da esaminare.
     * @param[in] nuova             Prenotazione da inserire o modificare da sottoporre a verifica.
     * @param[in] idDaEscludere     Identificativo della prenotazione da ignorare nel confronto (opzionale, può essere null).
     * @throws ConflittoPrenotazioneException Se viene rilevata una sovrapposizione oraria sulla medesima aula o per il medesimo docente.
     */
    public void varificaConflitti(List<Prenotazione> prenotazioni, Prenotazione nuova, String idDaEscludere){ }
    
    /**
     * @brief Verifica se un'aula è libera in una specifica data e fascia oraria
     * 
     * Interroga le prenotazioni esistenti relative all'aula indicata mediante il metodo sovrappone(),
     * consentendo di valutare la disponibilità senza dover istanziare una prenotazione fittizia.
     * 
     * @pre prenotazioni != null
     * @pre aula != null
     * @pre data != null
     * @pre inizio != null && fine != null && inizio.isBefore(fine)
     * 
     * @param[in] prenotazioni      Collezione delle prenotazioni esistenti da esaminare.
     * @param[in] aula              Aula di cui verificare le disponabilità.
     * @param[in] data              Data per cui effettuare la verifica.
     * @param[in] inizio            Orario di inizio dell'intervallo richiesto.
     * @param[in] fine              Orario di fine dell'intervallo richiesto.
     * @return true se l'aula non presenta alcuna occupazione sovrapposta nell'intervallo
     * specificato, false altrimenti.
     */
    public boolean isAulaDisponibile(List<Prenotazione> prenotazioni, Aula aula, LocalDate data, LocalTime inizio, LocalTime fine){
        return false;
    }
}
