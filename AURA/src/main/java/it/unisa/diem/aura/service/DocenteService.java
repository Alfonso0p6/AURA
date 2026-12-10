package it.unisa.diem.aura.service;

import it.unisa.diem.aura.exceptions.EntitaNonTrovataException;
import it.unisa.diem.aura.exceptions.PersistenzaException;
import it.unisa.diem.aura.exceptions.ValidazioneException;
import it.unisa.diem.aura.model.ArchivioDati;
import it.unisa.diem.aura.model.Docente;
import it.unisa.diem.aura.model.Prenotazione;
import it.unisa.diem.aura.persistence.ArchivioRepository;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * @class DocenteService
 * @brief Gestisce la logica applicativa e le regole di business relative ai docenti.
 *
 * Coordina le operazioni di inserimento, modifica, cancellazione (eventualmente a cascata)
 * e ricerca dei docenti.
 * I controlli formali vengono delegati al validatore e e la parsistenza al repository.
 */
public class DocenteService {

    private ArchivioRepository repo;      ///< Componente per la persistenza su file
    private ArchivioDati archivio;          ///< Contenitore dei dati in memoria
    private ValidatoreDominio validatore;   ///< Componente per la validazione formale

    /**
     * @brief Costruttore parametrico del servizio docenti.
     * 
     * @pre repo != null && archivio != null && validatore != null
     * @param[in] repo       Repository per il salvataggio dei dati.
     * @param[in] archivio   Riferimento all'archivio dati condiviso in memoria.
     * @param[in] validatore Validatore per i vincoli di dominio.
     */
    public DocenteService(ArchivioRepository repo, ArchivioDati archivio, ValidatoreDominio validatore) {
        this.repo = Objects.requireNonNull(repo, "Il repository non può essere nullo.");
        this.archivio = Objects.requireNonNull(archivio, "L'archivio dati non può essere nullo.");
        this.validatore = Objects.requireNonNull(validatore, "Il validatore non può essere nullo.");
    }

    /**
     * @brief Aggiunge un nuovo docente all'archivio dopo aver validato i dati.
     * 
     * @pre docente != null
     * @post L'archivio contiene il nuovo docente.
     * 
     * @param[in] docente Il docente da aggiungere.
     * @throws ValidazioneException se il docente viola i vincoli formali o di unicità.
     * @throws PersistenzaException in caso di errori durante il salvataggio su disco.
     */
    public void aggiungiDocente(Docente docente) throws ValidazioneException, PersistenzaException{
        if (docente == null) {
            throw new ValidazioneException("Il docente non può essere nullo.");
        }

        this.validatore.validaDocente(docente);

        String emailNormalizzata = Docente.normalizzaEmail(docente.getEmail());
        if (this.archivio.getDocenti().containsKey(emailNormalizzata)) {
            throw new ValidazioneException("Esiste già un docente con e-mail: " + emailNormalizzata);
        }

        this.archivio.getDocenti().put(emailNormalizzata, docente);
        try {
            this.repo.salvaArchivio(this.archivio);
        } catch (PersistenzaException e) {
            this.archivio.getDocenti().remove(emailNormalizzata);
            throw e;
        }
    }

    /**
     * @brief Aggiorna i dati di un docente esistente.
     * 
     * @pre docente != null
     * @param[in] docente Il docente con i dati aggiornati.
     * @throws EntitaNonTrovataException se il docente non è presente nell'archivio.
     * @throws ValidazioneException se i nuovi dati non sono validi.
     * @throws PersistenzaException in caso di errori di I/O.
     */
    public void modificaDocente(Docente docente) throws EntitaNonTrovataException, ValidazioneException, PersistenzaException {
        if (docente == null) {
            throw new ValidazioneException("Il docente non può essere nullo.");
        }

        this.validatore.validaDocente(docente);

        String chiave = Docente.normalizzaEmail(docente.getEmail());
        Docente precedente = this.archivio.getDocenti().get(chiave);
        if (precedente == null) {
            throw new EntitaNonTrovataException("Docente non trovato con e-mail: " + docente.getEmail());
        }

        this.archivio.getDocenti().put(chiave, docente);
        try {
            this.repo.salvaArchivio(this.archivio);
        } catch (PersistenzaException e) {
            this.archivio.getDocenti().put(chiave, precedente);
            throw e;
        }
    }
    
    /**
     * @brief Conta il numero di prenotazioni associate al docente identificato dall'e-mail.
     *
     * @pre email != null && !email.trim().isEmpty()
     * @param[in] email L'e-mail del docente.
     * @return Il numero di prenotazioni associate al docente.
     */
    public int contaPrenotazioniAssociate(String email) {
        if (email == null || email.trim().isEmpty()) {
            return 0;
        }
        String chiave = Docente.normalizzaEmail(email);
        int count = 0;
        for (Prenotazione p : this.archivio.getPrenotazioni()) {
            if (Objects.equals(chiave, Docente.normalizzaEmail(p.getEmailDocente()))) {
                count++;
            }
        }
        return count;
    }

    /**
     * @brief Cancella un docente dall'archivio in base alla sua e-mail.
     * 
     * @pre email != null && !email.trim().isEmpty()
     * @param[in] email L'e-mail del docente da cancellare.
     * @return Il numero di elementi correlati eventualmente rimossi (es. prenotazioni associate).
     * @throws EntitaNonTrovataException se il docente non viene trovato.
     * @throws PersistenzaException in caso di errori di I/O.
     */
    public int cancellaDocente(String email) throws EntitaNonTrovataException, PersistenzaException{
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("L'e-mail del docente non può essere nulla o vuota.");
        }

        String chiave = Docente.normalizzaEmail(email);
        Docente rimosso = this.archivio.getDocenti().get(chiave);
        if (rimosso == null) {
            throw new EntitaNonTrovataException("Docente non trovato con e-mail: " + email);
        }

        List<Prenotazione> prenotazioniAssociate = new ArrayList<>();
        for (Prenotazione p : this.archivio.getPrenotazioni()) {
            String emailPrenotazione = Docente.normalizzaEmail(p.getEmailDocente());
            if (Objects.equals(chiave, emailPrenotazione)) {
                prenotazioniAssociate.add(p);
            }
        }

        this.archivio.getDocenti().remove(chiave);
        if (!prenotazioniAssociate.isEmpty()) {
            this.archivio.rimuoviPrenotazioni(prenotazioniAssociate);
        }

        try {
            this.repo.salvaArchivio(this.archivio);
        } catch (PersistenzaException e) {
            this.archivio.getDocenti().put(chiave, rimosso);
            if (!prenotazioniAssociate.isEmpty()) {
                this.archivio.aggiungiPrenotazioni(prenotazioniAssociate);
            }
            throw e;
        }

        return prenotazioniAssociate.size();
    }

    /**
     * @brief Ricerca i docenti in base a una stringa di query (cognome o e-mail).
     * 
     * @param[in] query Stringa di ricerca immessa dall'utente.
     * @return Una lista di docenti che soddisfano i criteri di ricerca.
     */
    public List<Docente> cercaDocenti(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getTuttiDocentiOrdinati();
        }

        String filtro = query.trim().toLowerCase(Locale.ROOT);
        List<Docente> risultati = new ArrayList<>();

        for (Docente d : this.archivio.getDocenti().values()) {
            String cognome = (d.getCognome() != null) ? d.getCognome().toLowerCase(Locale.ROOT) : "";
            String email = (d.getEmail() != null) ? d.getEmail().toLowerCase(Locale.ROOT) : "";

            if (cognome.contains(filtro) || email.contains(filtro)) {
                risultati.add(d);
            }
        }

        Collections.sort(risultati);
        return risultati;
    }

    /**
     * @brief Restituisce l'elenco completo di tutti i docenti ordinati naturalmente.
     * 
     * @return Lista di tutti i docenti ordinati per cognome e nome.
     */
    public List<Docente> getTuttiDocentiOrdinati() {
        List<Docente> tutti = new ArrayList<>(this.archivio.getDocenti().values());
        Collections.sort(tutti);
        return tutti;
    }
}

