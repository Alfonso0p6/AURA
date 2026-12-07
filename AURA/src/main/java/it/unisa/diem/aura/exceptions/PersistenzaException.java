package it.unisa.diem.aura.exceptions;

/**
 * @class PersistenzaException
 * @brief Eccezione unchecked sollevata in caso di errori durante le operazioni di persistenza o I/O.
 *
 * Estende DominioException per segnalare fallimenti nella lettura, scrittura,
 * deserializzazione o acquisizione del lock esclusivo sui file dell'archivio locale.
 */
public class PersistenzaException extends DominioException {

    /**
     * @brief Costruttore con messaggio descrittivo dell'errore.
     *
     * @pre message != null && !message.trim().isEmpty()
     * @post getMessage().equals(message)
     *
     * @param[in] message Descrizione dettagliata dell'errore di persistenza.
     */
    public PersistenzaException(String message) {
        super(message);
    }

    /**
     * @brief Costruttore con messaggio descrittivo ed eccezione originaria.
     *
     * @pre message != null && !message.trim().isEmpty()
     * @post getMessage().equals(message)
     * @post getCause() == cause
     *
     * @param[in] message Descrizione dettagliata dell'errore di persistenza.
     * @param[in] cause   Eccezione sottostante che ha provocato il fallimento di I/O.
     */
    public PersistenzaException(String message, Throwable cause) {
        super(message,cause);
    }
}
