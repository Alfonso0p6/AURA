package it.unisa.diem.aura.exceptions;
/**
 * @class ConflittoPrenotazioneException
 * @brief Eccezione sollevata in caso di sovrapposizione temporale tra prenotazioni.
 * 
 * Estende DominioException per segnalare che l'inserimento o la modifica di una prenotazione
 * genera un conflitto di orario su un'aula già occupata nella medesima fascia temporale.
 * 
 */
public class ConflittoPrenotazioneException extends DominioException {
    /**
     * @brief Costruttore dell'eccezione ConflittoPrenotazioneException.
     * 
     * Inizializza una nuova istanza dell'eccezione propagando alla superclasse DominioException
     * il messaggio descrittivo del conflitto rilevato.
     * 
     * @pre message != null && !message.trim().isEmpty()
     * @post getMessage().equals(message)
     * 
     * @param[in] message Messaggio che specifica i dettagli del conflitto.
     */
    public ConflittoPrenotazioneException(String message){
        super(message);
    }
}
