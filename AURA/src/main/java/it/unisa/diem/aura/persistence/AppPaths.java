package it.unisa.diem.aura.persistence;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

/**
 * @class AppPaths
 * @brief Utility per la risoluzione portabile dei percorsi del file system dell'applicazione.
 *
 * Determina la directory dati dedicata all'utente in base al sistema operativo
 * (Windows, macOS, Linux) senza dipendere da percorsi assoluti cablati, fornendo
 * i percorsi standardizzati per la directory dell'archivio CSV e il file di lock.
 */
public final class AppPaths {
    
    private static final String APP_DIR_NAME_UPPER="AURA";
    private static final String APP_DIR_NAME_LOWER="aura";
    private static final String ARCHIVIO_DIR_NAME="archivio";
    private static final String LOCK_FILE_NAME="aura.lock";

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
        String osName=System.getProperty("os.name","").toLowerCase(Locale.ROOT);
        String userHome=System.getProperty("user.home",".");
        
        if(osName.contains("win")){
            String appData=System.getenv("APPDATA");
            if(appData!=null && !appData.trim().isEmpty()){
                return Paths.get(appData, APP_DIR_NAME_UPPER);
            }
            return Paths.get(userHome,"AppData","Roaming",APP_DIR_NAME_UPPER);
        }
        
        if (osName.contains("mac")){
            return Paths.get(userHome,"Library","Application Support",APP_DIR_NAME_UPPER);
        }
        
        String xdgDataHome=System.getenv("XDG_DATA_HOME");
        if(xdgDataHome != null && !xdgDataHome.trim().isEmpty()){
            return Paths.get(xdgDataHome,APP_DIR_NAME_LOWER);
        }
        return Paths.get(userHome, ".local","share",APP_DIR_NAME_LOWER);
    }

    /**
     * @brief Restituisce il percorso della directory contenente i file CSV dell'archivio.
     *
     * @post \result != null
     * @return Percorso della directory dell'archivio CSV.
     */
    public static Path getArchivioDirectory() {
        return getAppDataDirectory().resolve(ARCHIVIO_DIR_NAME);
    }

    /**
     * @brief Restituisce il percorso del file di lock utilizzato per garantire la singola istanza.
     *
     * @post \result != null
     * @return Percorso del file di lock su disco.
     */
    public static Path getLockFilePath() {
        return getAppDataDirectory().resolve(LOCK_FILE_NAME);
    }
}