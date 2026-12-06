package it.unisa.diem.aura.persistence;

import it.unisa.diem.aura.exceptions.PersistenzaException;
import it.unisa.diem.aura.model.ArchivioDati;
import java.nio.file.Path;

/**
 * @class FileArchivioRepository
 * @brief Implementazione di ArchivioRepository basata su file CSV locali.
 *
 * Gestisce il salvataggio e il caricamento dell'archivio su tre file CSV distinti
 * (aule.csv, docenti.csv, prenotazioni.csv) all'interno della directory dati utente.
 *
 * @invariant directoryArchivio != null
 */
public class FileArchivioRepository implements ArchivioRepository {

    public static final String FILE_AULE = "aule.csv";                 ///< Nome del file CSV delle aule.
    public static final String FILE_DOCENTI = "docenti.csv";           ///< Nome del file CSV dei docenti.
    public static final String FILE_PRENOTAZIONI = "prenotazioni.csv"; ///< Nome del file CSV delle prenotazioni.

    private final Path directoryArchivio; ///< Percorso della directory contenente i file CSV di archivio.

    /**
     * @brief Costruttore parametrico di FileArchivioRepository.
     *
     * @pre directoryArchivio != null
     *
     * @param[in] directoryArchivio Percorso della directory su disco in cui persistire i file CSV.
     */
    public FileArchivioRepository(Path directoryArchivio) {
        this.directoryArchivio = directoryArchivio;
    }

    /**
     * @brief Carica e deserializza l'archivio dai tre file CSV configurati.
     *
     * Se nessun file esiste ancora al primo avvio, restituisce un nuovo ArchivioDati vuoto.
     * Se esiste solo un sottoinsieme dei file o se vengono rilevate anomalie sintattiche
     * o referenziali, solleva PersistenzaException preservando i file originali.
     *
     * @post \result != null
     *
     * @return Istanza di ArchivioDati caricata da disco.
     * @throws PersistenzaException Se i file sono parziali, corrotti, illeggibili o violano i vincoli di integrità.
     */
    @Override
    public ArchivioDati caricaArchivio() {
        return null;
    }

    /**
     * @brief Serializza e salva l'archivio sui tre file CSV mediante scrittura atomica.
     *
     * Scrive preventivamente tutti i dataset su file temporanei nella medesima directory
     * e li sostituisce atomicamente sui file definitivi solo dopo il completamento
     * di tutte le scritture.
     *
     * @pre archivio != null
     *
     * @param[in] archivio Istanza di ArchivioDati da serializzare e salvare su disco.
     * @throws PersistenzaException Se la scrittura sui file temporanei o la rinomina atomica falliscono.
     */
    @Override
    public void salvaArchivio(ArchivioDati archivio) {  }
}