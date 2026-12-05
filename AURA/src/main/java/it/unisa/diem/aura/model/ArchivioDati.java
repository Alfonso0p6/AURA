package it.unisa.diem.aura.model;

import it.unisa.diem.aura.exceptions.DominioException;
import java.util.List;
import java.util.Map;

/**
 * @class ArchivioDati
 * @brief Contenitore aggregato dei dati dell'applicazione gestiti in memoria.
 *
 * Incapsula le collezioni di aule, docenti e prenotazioni,
 * privilegiando la composizione rispetto all'ereditarietà.
 *
 * @invariant aule != null
 * @invariant docenti != null
 * @invariant prenotazioni != null
 */
public class ArchivioDati {

    private Map<String, Aula> aule;             ///< Mappa delle aule censite, indicizzata per codice univoco normalizzato.
    private Map<String, Docente> docenti;       ///< Mappa dei docenti censiti, indicizzata per indirizzo e-mail normalizzato.
    private List<Prenotazione> prenotazioni;    ///< Lista delle prenotazioni registrate nell'archivio.

    /**
     * @brief Costruttore di default di ArchivioDati.
     *
     * Inizializza un nuovo archivio vuoto istanziando le collezioni interne
     * per aule, docenti e prenotazioni.
     *
     * @post getAule() != null && getAule().isEmpty()
     * @post getDocenti() != null && getDocenti().isEmpty()
     * @post getPrenotazioni() != null && getPrenotazioni().isEmpty()
     */
    public ArchivioDati() {  }

    /**
     * @brief Restituisce la mappa delle aule in archivio.
     * @return Mappa associativa tra codice aula normalizzato e oggetto Aula.
     */
    public Map<String, Aula> getAule() { 
        return null;
    }

    /**
     * @brief Restituisce la mappa dei docenti in archivio.
     * @return Mappa associativa tra e-mail normalizzata e oggetto Docente.
     */
    public Map<String, Docente> getDocenti() {
        return null;
    }

    /**
     * @brief Restituisce la lista delle prenotazioni in archivio.
     * @return Lista contenente gli oggetti Prenotazione.
     */
    public List<Prenotazione> getPrenotazioni() {
        return null;
    }

    /**
     * @brief Sostituisce l'intera collezione delle prenotazioni in archivio.
     *
     * @pre prenotazioni != null
     * @post getPrenotazioni() == prenotazioni
     *
     * @param[in] prenotazioni Nuova lista di prenotazioni da associare all'archivio.
     */
    public void setPrenotazioni(List<Prenotazione> prenotazioni) {  }

    /**
     * @brief Verifica la coerenza strutturale e l'integrità referenziale dell'archivio.
     *
     * Controlla che tutte le prenotazioni facciano riferimento ad aule e docenti
     * effettivamente presenti nelle rispettive mappe dell'archivio.
     *
     * @throws DominioException Se vengono rilevate incongruenze o riferimenti orfani.
     */
    public void verificaIntegrita() {  }

}