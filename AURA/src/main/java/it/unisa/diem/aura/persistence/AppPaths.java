package it.unisa.diem.aura.persistence;

import java.nio.file.Path;

/**
 * @class AppPaths
 * @brief Utility per la risoluzione portabile dei percorsi del file system dell'applicazione.
 *
 * Determina la directory dati dedicata all'utente in base al sistema operativo
 * (Windows, macOS, Linux) senza dipendere da percorsi assoluti cablati, fornendo
 * i percorsi standardizzati per la directory dell'archivio CSV e il file di lock.
 */
public final class AppPaths {

    /**
     * @brief Costruttore privato per impedire l'istanziazione della classe utility.
     */
    private AppPaths() { }

    /**
     * @brief Restituisce il percorso della directory principale dei dati utente dell'applicazione.
     *
     * Risolve il percorso appropriato in base al sistema operativo corrente
     * (es. %APPDATA%/AURA su Windows, ~/Library/Application Support/AURA su macOS,
     * ~/.local/share/aura su Linux).
     *
     * @post \result != null
     * @return Percorso della directory dati dell'applicazione.
     */
    public static Path getAppDataDirectory() {
        return null;
    }

    /**
     * @brief Restituisce il percorso della directory contenente i file CSV dell'archivio.
     *
     * @post \result != null
     * @return Percorso della directory dell'archivio CSV.
     */
    public static Path getArchivioDirectory() {
        return null;
    }

    /**
     * @brief Restituisce il percorso del file di lock utilizzato per garantire la singola istanza.
     *
     * @post \result != null
     * @return Percorso del file di lock su disco.
     */
    public static Path getLockFilePath() {
        return null;
    }
}