package it.unisa.diem.aura.persistence;

import it.unisa.diem.aura.exceptions.PersistenzaException;
import it.unisa.diem.aura.model.ArchivioDati;
import java.nio.file.Path;

/**
 * @class FileArchivioRepository
 * @brief Implementazione di ArchivioRepository basata su file system locale.
 *
 * Gestisce il salvataggio e il caricamento dell'archivio su file nella directory
 * dati utente.
 *
 * @invariant filePath != null
 */
public class FileArchivioRepository implements ArchivioRepository {

    private final Path filePath; ///< Percorso su file system del file JSON di archivio.

    /**
     * @brief Costruttore parametrico di FileArchivioRepository.
     *
     * @pre filePath != null
     *
     * @param[in] filePath Percorso del file su disco in cui persistire l'archivio.
     */
    public FileArchivioRepository(Path filePath) { 
        this.filePath = filePath;
    }

    /**
     * @brief Carica e deserializza l'archivio dal file JSON configurato.
     *
     * Se il file non esiste ancora al primo avvio, restituisce un nuovo ArchivioDati vuoto.
     * Verifica inoltre l'integrità dei dati caricati prima di restituirli.
     *
     * @post \result != null
     *
     * @return Istanza di ArchivioDati caricata da disco.
     * @throws PersistenzaException Se il file è corrotto, illeggibile o viola i vincoli di integrità.
     */
    @Override
    public ArchivioDati caricaArchivio() { 
        return null;
    }

    /**
     * @brief Serializza e salva l'archivio sul file JSON mediante scrittura atomica.
     *
     * @pre archivio != null
     *
     * @param[in] archivio Istanza di ArchivioDati da serializzare e salvare su disco.
     * @throws PersistenzaException Se la scrittura su file temporaneo o la rinomina atomica falliscono.
     */
    @Override
    public void salvaArchivio(ArchivioDati archivio) {  }
}