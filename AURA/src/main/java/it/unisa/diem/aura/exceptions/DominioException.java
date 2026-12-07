package it.unisa.diem.aura.exceptions;

/**
 * @class DominioException
 * @brief Eccezione base non controllata per gli errori della logica di dominio.
 * 
 * Funge da radice della gerarchia delle eccezioni applicative, raggruppando errori di validazione,
 * conflitti di prenotazione, entità non trovate e problemi di persistenza.
 */
public class DominioException extends RuntimeException{
    /**
     * @brief Costruttore di DominioException con messaggio descrittivo.
     * 
     * @pre message != null && !message.trim().isEmpty()
     * @post getMessage().equals(message)
     * 
     * @param[in] message Messaggio descrittivo dell'errore verificatosi.
     */
    public DominioException(String message){ 
        super(message);
    }
    
    /**
     * @brief Costruttore di DominioException con messaggio descrittivo e causa originale.
     * 
     * @pre message!=null && !message.trim().isEmpty()
     * @post getMessage().equals(message) && getCause() == cause
     * 
     * @param[in] message   Descrizione dell'errore di dominio verificatosi.
     * @param[in] cause     Eccezione originale che ha provocato il fallimento.
     */
    public DominioException(String message, Throwable cause){
        super(message, cause);
    }
}
