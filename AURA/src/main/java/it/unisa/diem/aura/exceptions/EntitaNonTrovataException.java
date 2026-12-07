package it.unisa.diem.aura.exceptions;

/**
 * @class EntitaNonTrovataException
 * @brief Eccezione unchecked sollevata quando un'entità ricercata non esiste in archivio.
 *
 * Estende DominioException per segnalare l'assenza di un'aula, un docente o una
 * prenotazione individuati tramite il rispettivo identificativo univoco.
 */
public class EntitaNonTrovataException extends DominioException {

    /**
     * @brief Costruttore con messaggio descrittivo dell'entità mancante.
     *
     * @pre message != null && !message.trim().isEmpty()
     * @post getMessage().equals(message)
     *
     * @param[in] message Descrizione dell'entità non trovata e del relativo identificativo.
     */
    public EntitaNonTrovataException(String message) {
        super(message);
    }
}