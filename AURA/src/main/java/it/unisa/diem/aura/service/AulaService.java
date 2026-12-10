package it.unisa.diem.aura.service;

import it.unisa.diem.aura.exceptions.EntitaNonTrovataException;
import it.unisa.diem.aura.exceptions.PersistenzaException;
import it.unisa.diem.aura.exceptions.ValidazioneException;
import it.unisa.diem.aura.model.ArchivioDati;
import it.unisa.diem.aura.model.Aula;
import it.unisa.diem.aura.persistence.ArchivioRepository;
import it.unisa.diem.aura.model.Prenotazione;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * @class AulaService
 * @brief Implementa la logica applicativa relativa alla gestione delle aule universitarie.
 *
 * Interagisce con ArchivioDati per la gestione in memoria, ValidatoreDominio per
 * il controllo dei vincoli e
 * ArchivioRepository per il salvataggio permanente.
 *
 * @see Aula
 * @see ValidatoreDominio
 * @see ArchivioRepository
 */
public class AulaService {

    private final ArchivioRepository repo;      ///< Astrazione per la persistenza dell'archivio su supporto permanente.
    private final ArchivioDati archivio;        ///< Contenitore in memoria dello stato corrente dell'applicazione.
    private final ValidatoreDominio validatore; ///< Componente responsabile della validazione formale delle aule.

    /**
     * @brief Costruttore del servizio di gestione aule.
     *
     * @pre repo != null && archivio != null && validatore != null
     * @param[in] repo       Repository utilizzato per salvare le modifiche su file.
     * @param[in] archivio   Archivio dati caricato in memoria.
     * @param[in] validatore Validatore dei vincoli di dominio.
     */
    public AulaService(ArchivioRepository repo, ArchivioDati archivio, ValidatoreDominio validatore) { 
        this.repo = repo;
        this.archivio = archivio;
        this.validatore = validatore;
    }

    /**
     * @brief Inserisce una nuova aula nell'archivio dopo averne verificato validità e unicità.
     *
     * Valida l'oggetto tramite ValidatoreDominio, verifica che non esista già
     * un'aula con lo stesso codice normalizzato ed esegue l'inserimento e il
     * salvataggio su disco in modo transazionale.
     *
     * @pre aula != null
     * @post L'aula è presente in archivio.getAule() e l'archivio è persistito tramite repo.
     *
     * @param[in] aula Nuova aula da registrare nel sistema.
     * @throws ValidazioneException Se i dati dell'aula non sono validi o il codice è già presente.
     * @throws PersistenzaException Se si verifica un errore di I/O durante il salvataggio (con rollback in memoria).
     */
    public void aggiungiAula(Aula aula) { 
        if (aula == null) {
            throw new ValidazioneException("L'aula non può essere nulla.");
        }
        validatore.validaAula(aula);

        String codiceNorm = Aula.normalizzaCodice(aula.getCodice());
        if (archivio.getAule().containsKey(codiceNorm)) {
            throw new ValidazioneException("Esiste già un'aula con codice: " + codiceNorm);
        }

        archivio.aggiungiAula(aula);
        try {
            repo.salvaArchivio(archivio);
        } catch (PersistenzaException e) {
            archivio.rimuoviAula(codiceNorm);
            throw e;
        }
    }

    /**
     * @brief Aggiorna i dati di un'aula già esistente nell'archivio.
     *
     * Verifica la validità dei nuovi attributi e l'esistenza dell'aula identificata
     * dal codice normalizzato, quindi applica l'aggiornamento in transazione
     * preservando il riferimento per le prenotazioni già associate.
     *
     * @pre aula != null
     * @post I dati dell'aula corrispondente in archivio sono aggiornati e salvati su disco.
     *
     * @param[in] aula Istanza di Aula contenente il codice esistente e i nuovi valori degli attributi.
     * @throws ValidazioneException      Se i nuovi dati dell'aula violano i vincoli formali.
     * @throws EntitaNonTrovataException Se non esiste alcuna aula con il codice specificato.
     * @throws PersistenzaException      Se il salvataggio su disco fallisce (con rollback in memoria).
     */
    public void modificaAula(Aula aula) {
        if (aula == null) {
            throw new ValidazioneException("L'aula non può essere nulla.");
        }
        validatore.validaAula(aula);

        String codiceNorm = Aula.normalizzaCodice(aula.getCodice());
        Aula esistente = archivio.getAule().get(codiceNorm);
        if (esistente == null) {
            throw new EntitaNonTrovataException("Aula non trovata con codice: " + codiceNorm);
        }

        String vecchioNome = esistente.getNome();
        String vecchioEdificio = esistente.getEdificio();
        int vecchioPiano = esistente.getPiano();
        int vecchiaCapienza = esistente.getCapienza();

        String nuovoNome = aula.getNome().trim();
        String nuovoEdificio = aula.getEdificio().trim();

        esistente.setNome(nuovoNome);
        esistente.setEdificio(nuovoEdificio);
        esistente.setPiano(aula.getPiano());
        esistente.setCapienza(aula.getCapienza());

        try {
            repo.salvaArchivio(archivio);
        } catch (PersistenzaException e) {
            esistente.setNome(vecchioNome);
            esistente.setEdificio(vecchioEdificio);
            esistente.setPiano(vecchioPiano);
            esistente.setCapienza(vecchiaCapienza);
            throw e;
        }
    }

    /**
     * @brief Elimina un'aula dall'archivio e cancella a cascata tutte le prenotazioni ad essa associate.
     *
     * Normalizza il codice ricevuto, verifica l'esistenza dell'aula, rimuove in
     * una singola transazione atomica sia tutte le prenotazioni collegate all'aula
     * sia l'aula stessa, e persiste il nuovo stato su disco.
     *
     * @pre codice != null && !codice.trim().isEmpty()
     * @post L'aula e tutte le prenotazioni associate sono rimosse dall'archivio e dal file persistito.
     *
     * @param[in] codice Codice identificativo dell'aula da eliminare.
     * @return Il numero di prenotazioni associate rimosse a cascata (>= 0).
     * @throws EntitaNonTrovataException Se il codice non corrisponde ad alcuna aula in archivio.
     * @throws PersistenzaException      Se si verifica un errore durante la scrittura su disco (con rollback completo).
     */
    public int cancellaAula(String codice) {
        if (codice == null || codice.trim().isEmpty()) {
            throw new ValidazioneException("Il codice dell'aula è obbligatorio.");
        }

        String codiceNormalizzato = Aula.normalizzaCodice(codice);
        Aula rimossa = archivio.rimuoviAula(codiceNormalizzato);
        if (rimossa == null) {
            throw new EntitaNonTrovataException("Aula non trovata con codice: " + codiceNormalizzato);
        }

        List<Prenotazione> prenotazioniRimosse = archivio.rimuoviPrenotazioniDiAula(codiceNormalizzato);

        try {
            repo.salvaArchivio(archivio);
            return prenotazioniRimosse.size();
        } catch (PersistenzaException e) {
            archivio.aggiungiAula(rimossa);
            archivio.aggiungiPrenotazioni(prenotazioniRimosse);
            throw e;
        }
    }

    /**
     * @brief Ricerca le aule che soddisfano contemporaneamente i criteri di filtro impostati.
     *
     * I parametri null o vuoti vengono ignorati; i filtri testuali su nome e codice
     * vengono valutati in modalità case-insensitive come sottostringa.
     *
     * @param[in] nome        Sottostringa da ricercare nel nome dell'aula (opzionale, può essere null o vuoto).
     * @param[in] codice      Sottostringa da ricercare nel codice dell'aula (opzionale, può essere null o vuoto).
     * @param[in] capienzaMin Soglia minima di capienza richiesta (opzionale, può essere null).
     * @return Lista delle aule che soddisfano tutti i criteri specificati (eventualmente vuota).
     */
    public List<Aula> cercaAule(String nome, String codice, Integer capienzaMin) { 
        if (capienzaMin != null && capienzaMin < 0) {
            throw new ValidazioneException("La capienza minima non può essere negativa.");
        }

        String filtroNome = (nome != null && !nome.trim().isEmpty()) ? nome.trim().toLowerCase(Locale.ROOT) : null;
        String filtroCodice = (codice != null && !codice.trim().isEmpty()) ? Aula.normalizzaCodice(codice).toLowerCase(Locale.ROOT) : null;

        List<Aula> risultato = new ArrayList<>();
        for (Aula aula : archivio.getAule().values()) {
            if (filtroNome != null && (aula.getNome() == null || !aula.getNome().toLowerCase(Locale.ROOT).contains(filtroNome))) {
                continue;
            }
            if (filtroCodice != null && (aula.getCodice() == null || !aula.getCodice().toLowerCase(Locale.ROOT).contains(filtroCodice))) {
                continue;
            }
            if (capienzaMin != null && aula.getCapienza() < capienzaMin) {
                continue;
            }
            risultato.add(aula);
        }

        risultato.sort(Comparator.comparing(Aula::getCodice));
        return risultato;
    }

    /**
     * @brief Restituisce tutte le aule attualmente registrate nell'archivio.
     * @return Lista contenente tutte le istanze di Aula presenti in memoria.
     */
    public List<Aula> getTutteAule() {
        List<Aula> tutte = new ArrayList<>(archivio.getAule().values());
        tutte.sort(Comparator.comparing(Aula::getCodice));
        return tutte;
    }

    /**
     * @brief Cerca un'aula tramite codice oppure nome esatto, senza distinzione
     * tra maiuscole e minuscole.
     *
     * @param[in] riferimento Codice o nome dell'aula.
     * @return L'aula corrispondente oppure null se non esiste.
     */
    public Aula cercaAulaPerRiferimentoEsatto(String riferimento) {
        if (riferimento == null || riferimento.trim().isEmpty()) {
            return null;
        }

        String input = riferimento.trim();
        Aula perCodice = archivio.getAule().get(Aula.normalizzaCodice(input));
        if (perCodice != null) {
            return perCodice;
        }

        for (Aula aula : getTutteAule()) {
            if (aula.getNome().equalsIgnoreCase(input)) {
                return aula;
            }
        }
        return null;
    }
}