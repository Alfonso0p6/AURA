package it.unisa.diem.aura.persistence;

import it.unisa.diem.aura.exceptions.PersistenzaException;
import it.unisa.diem.aura.model.ArchivioDati;

/**
 * @interface ArchivioRepository
 * @brief Definisce le operazioni base per il salvataggio e il caricamento dell'archivio dati.
 *
 * Astrae il supporto di memorizzazione utilizzato (ad esempio file locale),
 * permettendo ai servizi di gestire i dati senza dipendere dai dettagli
 * tecnici di lettura e scrittura.
 */
public interface ArchivioRepository {

    /**
     * @brief Carica l'intero archivio dati dal supporto di memorizzazione.
     *
     * @post \result != null
     *
     * @return Istanza di ArchivioDati ricostruita dai dati salvati.
     * @throws PersistenzaException Se si verifica un errore di lettura o parsing dei dati.
     */
    ArchivioDati caricaArchivio() throws PersistenzaException;

    /**
     * @brief Salva in modo permanente lo stato corrente dell'archivio dati.
     *
     * @pre archivio != null
     *
     * @param[in] archivio Istanza di ArchivioDati da persistire.
     * @throws PersistenzaException Se si verifica un errore durante la scrittura dei dati.
     */
    void salvaArchivio(ArchivioDati archivio) throws PersistenzaException;
}