package it.unisa.diem.aura.model;


/**
 * @class ArchivioDati
 * @brief Contenitore aggregato dei dati dell'applicazione gestiti in memoria.
 *
 */

public class ArchivioDati {
    /**
     * @brief Mappa delle aule censite, indicizzata per codice univoco normalizzato.
     */
    private Map<String, Aula> aule;
    
    /**
     * @brief Mappa dei docenti censiti, indicizzata per indirizzo e-mail normalizzato.
     */
    private Map<String, Docente> docenti;
    
    /**
     * @brief Lista delle prenotazioni registrate nell'archivio.
     */
    private List<Prenotazione> prenotazioni;
    
    /**
     * @brief Costruisce un nuovo archivio dati vuoto inizializzando le relative strutture.
     */
    public ArchivioDati() { ... }
    
    /**
     * @brief Restituisce la mappa delle aule presenti in archivio.
     * @return Mappa associativa tra codice aula e oggetto {@link Aula}.
     */
    public Map<String, Aula> getAule() { ... }
    
    /**
     * @brief Restituisce la mappa dei docenti presenti in archivio.
     * @return Mappa associativa tra e-mail del docente e oggetto {@link Docente}.
     */
    public Map<String, Docente> getDocenti() { ... }
    
    /**
     * @brief Restituisce la lista delle prenotazioni presenti in archivio.
     * @return Lista degli oggetti {@link Prenotazione}.
     */
    public List<Prenotazione> getPrenotazioni() { ... }
    
    /**
     * @brief Sostituisce l'intera collezione delle prenotazioni in archivio.
     * @param prenotazioni Nuova lista di prenotazioni da impostare.
     */
    public void setPrenotazioni(List<Prenotazione> prenotazioni) { ... }
    
    /**
     * @brief Verifica la coerenza e l'integrità dei dati contenuti nell'archivio.
     * @throws DominioException Se vengono rilevate incongruenze strutturali o referenziali.
     */
    public void verificaIntegrita() { ... }
}