package it.unisa.diem.aura.app;

import it.unisa.diem.aura.exceptions.PersistenzaException;
import it.unisa.diem.aura.persistence.InstanceLockManager;

/**
 * @class SingleInstanceGuard
 * @brief Guardia di avvio per garantire l'esecuzione di una singola istanza applicativa.
 *
 * Incapsula la verifica preventiva all'avvio tramite InstanceLockManager,
 * impedendo l'esecuzione parallela di più processi sullo stesso archivio utente.
 */
public class SingleInstanceGuard {

    private final InstanceLockManager lockManager; ///< Gestore sottostante del file di lock.

    /**
     * @brief Costruttore parametrico di SingleInstanceGuard.
     *
     * @pre lockManager != null
     *
     * @param[in] lockManager Istanza di InstanceLockManager da utilizzare per il controllo.
     */
    public SingleInstanceGuard(InstanceLockManager lockManager) { 
        if(lockManager == null){
            throw new IllegalArgumentException("il gestore del lock non può essere nullo!");
        }
        this.lockManager = lockManager;
    }

    /**
     * @brief Verifica l'assenza di altre istanze attive e acquisisce il lock esclusivo.
     *
     * @throws PersistenzaException Se un'altra istanza dell'applicazione è già in esecuzione
     * o se non è possibile acquisire il lock.
     */
    public void verificaEAcquisisci() {
        boolean acquisito= this.lockManager.acquisisciLock();
        if(!acquisito){
            throw new PersistenzaException( "Un'altra istanza di A.U.R.A. è già in esecuzione sullo stesso archivio.");
        }
    }

    /**
     * @brief Rilascia il lock di istanza singola al termine dell'esecuzione.
     */
    public void rilascia() {
        this.lockManager.rilasciaLock();
    }
}