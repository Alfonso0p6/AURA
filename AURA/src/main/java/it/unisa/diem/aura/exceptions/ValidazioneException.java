package it.unisa.diem.aura.exceptions;

/**
 * @class ValidazioneException
 * @brief Eccezione unchecked sollevata quando un'entità o un input viola i vincoli formali o di dominio.
 *
 * Estende DominioException. Viene lanciata dai componenti di validazione e dai servizi applicativi
 * in presenza di campi obbligatori mancanti, formati errati, valori numerici
 * fuori intervallo o identificativi duplicati.
 *
 * @see DominioException
 * @see it.unisa.diem.aura.service.ValidatoreDominio
 */
public class ValidazioneException extends DominioException {

    /**
     * @brief Costruisce una nuova ValidazioneException con il messaggio di errore specificato.
     *
     * @pre message != null && !message.trim().isEmpty()
     * 
     * @param[in] message Descrizione dettagliata del vincolo di validazione violato, 
     *                    destinata al feedback visivo verso l'operatore.
     */
    public ValidazioneException(String message) {
        super(message);
    }
}
