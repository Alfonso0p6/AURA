package it.unisa.diem.aura.model;

import it.unisa.diem.aura.exceptions.DominioException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @class ArchivioDati
 * @brief Contenitore aggregato dei dati dell'applicazione gestiti in memoria.
 *
 * Incapsula le collezioni di aule, docenti e prenotazioni del dominio universitario.
 * Espone i metodi di accesso, manipolazione e compensazione (rollback) delle collezioni
 * oltre ai controlli di integrità sui dati.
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
    public ArchivioDati() {
        this.aule = new HashMap<>();
        this.docenti = new HashMap<>();
        this.prenotazioni = new ArrayList<>();
    }

    /**
     * @brief Restituisce la mappa delle aule censite in archivio.
     * @return Mappa associativa tra codice aula normalizzato e oggetto Aula.
     */
    public Map<String, Aula> getAule() {
        return this.aule;
    }

    /**
     * @brief Restituisce la mappa dei docenti censiti in archivio.
     * @return Mappa associativa tra e-mail normalizzata e oggetto Docente.
     */
    public Map<String, Docente> getDocenti() {
        return this.docenti;
    }

    /**
     * @brief Restituisce la lista delle prenotazioni registrate in archivio.
     * @return Lista contenente gli oggetti Prenotazione.
     */
    public List<Prenotazione> getPrenotazioni() {
        return this.prenotazioni;
    }

    /**
     * @brief Sostituisce l'intera collezione delle prenotazioni in archivio.
     *
     * @pre prenotazioni != null
     * @post getPrenotazioni() == prenotazioni
     *
     * @param[in] prenotazioni Nuova lista di prenotazioni da associare all'archivio.
     */
    public void setPrenotazioni(List<Prenotazione> prenotazioni) {
        this.prenotazioni = prenotazioni;
    }

    /**
     * @brief Aggiunge un'aula alla mappa dell'archivio.
     *
     * @pre aula != null
     *
     * @param[in] aula Oggetto Aula da inserire in archivio.
     */
    public void aggiungiAula(Aula aula) {
        this.aule.put(aula.getCodice(), aula);
    }

    /**
     * @brief Rimuove un'aula dall'archivio tramite il suo codice identificativo.
     *
     * @pre codice != null && !codice.trim().isEmpty()
     *
     * @param[in] codice Codice identificativo dell'aula da rimuovere.
     * @return L'oggetto Aula rimosso, oppure null se non presente.
     */
    public Aula rimuoviAula(String codice) {
        return this.aule.remove(codice);
    }

    /**
     * @brief Aggiunge un docente alla mappa dell'archivio.
     *
     * @pre docente != null
     *
     * @param[in] docente Oggetto Docente da inserire in archivio.
     */
    public void aggiungiDocente(Docente docente) {
        this.docenti.put(docente.getEmail(), docente);
    }

    /**
     * @brief Rimuove un docente dall'archivio tramite il suo indirizzo e-mail.
     *
     * @pre email != null && !email.trim().isEmpty()
     *
     * @param[in] email Indirizzo e-mail del docente da rimuovere.
     * @return L'oggetto Docente rimosso, oppure null se non presente.
     */
    public Docente rimuoviDocente(String email) {
        return this.docenti.remove(email);
    }

    /**
     * @brief Aggiunge una lista di prenotazioni all'archivio.
     *
     * Utilizzato sia per l'inserimento di nuove serie sia per ripristinare
     * prenotazioni precedentemente rimosse in caso di errore di persistenza.
     *
     * @pre nuovePrenotazioni != null
     *
     * @param[in] nuovePrenotazioni Lista delle prenotazioni da aggiungere.
     */
    public void aggiungiPrenotazioni(List<Prenotazione> nuovePrenotazioni) { 
        this.prenotazioni.addAll(nuovePrenotazioni);
    }

    /**
     * @brief Rimuove dall'archivio tutte le prenotazioni contenute nella lista fornita.
     *
     * Utilizzato sia durante la modifica di una serie sia come azione compensativa
     * per annullare in memoria un inserimento non andato a buon fine su disco.
     *
     * @pre daRimuovere != null
     *
     * @param[in] daRimuovere Lista delle prenotazioni da eliminare dall'archivio.
     */
    public void rimuoviPrenotazioni(List<Prenotazione> daRimuovere) { 
        this.prenotazioni.removeAll(daRimuovere);
    }

    /**
     * @brief Rimuove e restituisce tutte le prenotazioni associate a una specifica aula.
     *
     * Utilizzato durante la cancellazione a cascata di un'aula; le prenotazioni
     * restituite possono essere reintegrate in caso di fallimento del salvataggio.
     *
     * @pre codiceAula != null && !codiceAula.trim().isEmpty()
     *
     * @param[in] codiceAula Codice identificativo dell'aula di cui rimuovere le prenotazioni.
     * @return Lista delle prenotazioni rimosse dall'archivio.
     */
    public List<Prenotazione> rimuoviPrenotazioniDiAula(String codiceAula) {
        List<Prenotazione> rimosse = new ArrayList<>();

        for (Prenotazione p : this.prenotazioni) {
            if (p.getAula().getCodice().equals(codiceAula)) {
                rimosse.add(p);
            }
        }
        this.prenotazioni.removeAll(rimosse);
        return rimosse;
    }

    /**
     * @brief Rimuove e restituisce tutte le prenotazioni intestate a uno specifico docente.
     *
     * Utilizzato durante la cancellazione a cascata di un docente; le prenotazioni
     * restituite possono essere reintegrate in caso di fallimento del salvataggio.
     *
     * @pre emailDocente != null && !emailDocente.trim().isEmpty()
     * @param[in] emailDocente Indirizzo e-mail del docente di cui rimuovere le prenotazioni.
     * @return Lista delle prenotazioni rimosse dall'archivio.
     */
    public List<Prenotazione> rimuoviPrenotazioniDiDocente(String emailDocente) {
        List<Prenotazione> rimosse = new ArrayList<>();

        for (Prenotazione p : this.prenotazioni) {
            if (p.getDocente().getEmail().equals(emailDocente)) {
                rimosse.add(p);
            }
        }
        this.prenotazioni.removeAll(rimosse);
        return rimosse;
    }

    /**
     * @brief Verifica la coerenza e l'integrità dei dati contenuti nell'archivio.
     *
     * Controlla che tutte le prenotazioni facciano riferimento ad aule e docenti
     * effettivamente presenti nelle rispettive mappe dell'archivio.
     *
     * @throws DominioException Se vengono rilevate incongruenze o riferimenti orfani.
     */
    public void verificaIntegrita() throws DominioException { 
        for (Prenotazione p : this.prenotazioni) {
            String codiceAula = p.getAula().getCodice();
            if (!this.aule.containsKey(codiceAula)) {
                throw new DominioException("Aula non presente in archivio: " + codiceAula);
            }

            String emailDocente = p.getDocente().getEmail();
            if (!this.docenti.containsKey(emailDocente)) {
                throw new DominioException("Docente non presente in archivio: " + emailDocente);
            }
        }
    }

    /**
     * @brief Verifica l'uguaglianza logica tra due istanze di ArchivioDati.
     *
     * @param[in] o Oggetto da confrontare.
     * @return true se aule, docenti e prenotazioni coincidono, false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ArchivioDati that = (ArchivioDati) o;
        return Objects.equals(this.aule, that.aule)
                && Objects.equals(this.docenti, that.docenti)
                && Objects.equals(this.prenotazioni, that.prenotazioni);
    }

    /**
     * @brief Calcola il codice hash dell'archivio coerentemente con equals().
     * @return Valore hash calcolato sulle collezioni interne.
     */
    @Override
    public int hashCode() {
        return Objects.hash(this.aule, this.docenti, this.prenotazioni);
    }
}