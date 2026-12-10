package it.unisa.diem.aura.service;

import it.unisa.diem.aura.exceptions.ConflittoPrenotazioneException;
import it.unisa.diem.aura.exceptions.EntitaNonTrovataException;
import it.unisa.diem.aura.exceptions.PersistenzaException;
import it.unisa.diem.aura.exceptions.ValidazioneException;
import it.unisa.diem.aura.model.ArchivioDati;
import it.unisa.diem.aura.model.Aula;
import it.unisa.diem.aura.model.Docente;
import it.unisa.diem.aura.model.Prenotazione;
import it.unisa.diem.aura.persistence.ArchivioRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

/**
 * @class PrenotazioneService
 * @brief Servizio applicativo per la gestione delle prenotazioni e della disponibilità delle aule.
 *
 * Coordina le operazioni di inserimento, modifica, cancellazione, filtro e ricerca di disponibilità
 * per prenotazioni singole e ricorrenti. Delega i controlli formali a ValidatoreDominio, la verifica delle
 * sovrapposizioni temporali a GestoreConflitti e l'esecuzione delle modifiche sulla memoria ad ArchivioDati
 * con azioni compensative in caso di errori di persistenza.
 *
 * @invariant repo != null
 * @invariant archivio != null
 * @invariant validatore != null
 * @invariant gestoreConflitti != null
 * @invariant clock != null
 */
public class PrenotazioneService {
    private ArchivioRepository repo;             ///< Astrazione per la persistenza dell'archivio su file.
    private ArchivioDati archivio;               ///< Contenitore in memoria dei dati del dominio.
    private ValidatoreDominio validatore;        ///< Componente dedicato alla validazione dei vincoli formali.
    private GestoreConflitti gestoreConflitti;   ///< Componente dedicato al rilevamento dei conflitti orari.
    private Clock clock;                         ///< Sorgente temporale per la verifica degli eventi in corso/conclusi.

    /**
     * @brief Costruttore del servizio PrenotazioneService con clock di sistema.
     *
     * @pre repo != null && archivio != null && vd != null && gc != null
     * @param[in] repo     Repository per il salvataggio persistente dell'archivio.
     * @param[in] archivio Archivio dati in memoria su cui operare.
     * @param[in] vd       Validatore dei vincoli di dominio.
     * @param[in] gc       Gestore per la verifica delle sovrapposizioni temporali.
     */
    public PrenotazioneService(ArchivioRepository repo, ArchivioDati archivio, ValidatoreDominio vd, GestoreConflitti gc) {
        this(repo, archivio, vd, gc, Clock.systemDefaultZone());
    }

    /**
     * @brief Costruttore del servizio PrenotazioneService con sorgente temporale iniettabile.
     *
     * @pre repo != null && archivio != null && vd != null && gc != null && clock != null
     * @param[in] repo     Repository per il salvataggio persistente dell'archivio.
     * @param[in] archivio Archivio dati in memoria su cui operare.
     * @param[in] vd       Validatore dei vincoli di dominio.
     * @param[in] gc       Gestore per la verifica delle sovrapposizioni temporali.
     * @param[in] clock    Sorgente temporale per i controlli su data e ora corrente.
     */
    public PrenotazioneService(ArchivioRepository repo, ArchivioDati archivio, ValidatoreDominio vd, GestoreConflitti gc, Clock clock) {
        this.repo = repo;
        this.archivio = archivio;
        this.validatore = vd;
        this.gestoreConflitti = gc;
        this.clock = clock;
    }

    /**
     * @brief Inserisce una nuova prenotazione singola nell'archivio.
     *
     * Valida i dati della prenotazione, verifica l'assenza di conflitti orari
     * rispetto alle prenotazioni esistenti e salva l'aggiornamento in memoria e
     * su file.
     *
     * @pre p!= null
     * @post archivio.getPrenotazioni().contains(p)
     *
     * @param[in] p Prenotazione singola da inserire.
     * @throws ValidazioneException Se i dati della prenotazione violano i
     * vincoli di dominio.
     * @throws ConflittoPrenotazioneException Se l'aula risulta già occupata
     * nella fascia oraria richiesta.
     * @throws PersistenzaException Se si verifica un errore di I/O durante il
     * salvataggio su file.
     */
    public void inserisciPrenotazioneSingola(Prenotazione p)
            throws ValidazioneException, ConflittoPrenotazioneException, PersistenzaException {
        validatore.validaPrenotazione(p);
        verificaRiferimentiInArchivio(p);
        gestoreConflitti.verificaConflitti(archivio.getPrenotazioni(), p, null);

        List<Prenotazione> daAggiungere = new ArrayList<>();
        daAggiungere.add(p);
        archivio.aggiungiPrenotazioni(daAggiungere);
        try {
            repo.salvaArchivio(archivio);
        } catch (PersistenzaException e) {
            archivio.rimuoviPrenotazioni(daAggiungere);
            throw e;
        }
    }

    /**
     * @brief Inserisce una serie di prenotazioni ricorrenti con cadenza
     * settimanale.
     *
     * Genera tutte le occorrenze settimanali a partire dalla data della
     * prenotazione base a dataFineSerie inclusa, assegnando loro un
     * identificativo di serie univoco. Se anche una sola occorrenza non supera
     * la validazione o genera un conflitto, l'intera serie viene rifiutata.
     *
     * @pre base != null
     * @pre dataFineSerie != null && !dataFineSerie.isBefore(base.getData())
     *
     * @param[in] base Prenotazione modello da cui ricavare aula, docente,
     * attività e fascia oraria.
     * @param[in] dataFineSerie Data limite entro cui generare le occorrenze
     * settimanali.
     * @return Identificativo univoco (idSerie) assegnato a tutte le occorrenze
     * create.
     * @throws ValidazioneException Se i parametri della serie o di una
     * occorrenza non sono validi.
     * @throws ConflittoPrenotazioneException Se almeno una occorrenza genera
     * una sovrapposizione temporale.
     * @throws PersistenzaException Se si verifica un errore di I/O durante il
     * salvataggio su file.
     */
    public String inserisciPrenotazioneRicorrente(Prenotazione base, LocalDate dataFineSerie)
            throws ValidazioneException, ConflittoPrenotazioneException, PersistenzaException {
        if (base == null) {
            throw new ValidazioneException("La prenotazione di base non può essere nulla.");
        }
        validatore.validaAula(base.getAula());
        validatore.validaDocente(base.getDocente());
        verificaRiferimentiInArchivio(base);
        if (base.getData() == null) {
            throw new ValidazioneException("La data della prenotazione è obbligatoria.");
        }

        if (dataFineSerie == null || dataFineSerie.isBefore(base.getData())) {
            throw new ValidazioneException("La data di fine serie non può essere precedente alla data iniziale.");
        }

        String idSerie = UUID.randomUUID().toString();
        List<Prenotazione> occorrenze = new ArrayList<>();
        LocalDate dataCorrente = base.getData();

        while (!dataCorrente.isAfter(dataFineSerie)) {
            Prenotazione occorrenza = new Prenotazione(
                    UUID.randomUUID().toString(),
                    idSerie,
                    base.getAula(),
                    base.getDocente(),
                    base.getTipoAttivita(),
                    base.getDenominazione(),
                    dataCorrente,
                    base.getOraInizio(),
                    base.getOraFine()
            );
            validatore.validaPrenotazione(occorrenza);
            gestoreConflitti.verificaConflitti(archivio.getPrenotazioni(), occorrenza, null);
            occorrenze.add(occorrenza);

            dataCorrente = dataCorrente.plusWeeks(1);
        }

        archivio.aggiungiPrenotazioni(occorrenze);

        try {
            repo.salvaArchivio(archivio);
        } catch (PersistenzaException e) {
            archivio.rimuoviPrenotazioni(occorrenze);
            throw e;
        }

        return idSerie;
    }

    /**
     * @brief Ricerca le aule disponibili in una data e fascia oraria,
     * applicando eventuali filtri
     *
     * Filtra le aule registrate in archivio in base ai criteri opzionali (nome,
     * codice, capienza minima) e restituisce esclusivamente quelle prive di
     * sovrapposizioni nell'intervallo temporale specificato.
     *
     * @pre data != null
     * @pre inizio != null && fine != null && inizio.isBefore(fine)
     *
     * @param[in] data Data per cui verificare la disponibilità
     * @param[in] inizio Orario di inizio dell'intervallo richiesto.
     * @param[in] fine Orario di fine dell'intervallo richiesto.
     * @param[in] nome Filtro parziale sul nome dell'aula (opzionale, può essere
     * null o vuoto)
     * @param[in] codice Filtro parziale sul codice dell'aula (opzionale, può
     * essere null o vuoto)
     * @param[in] capienzaMin Filtro sulla capienza minima richiesta (opzionale,
     * può essere null o vuoto)
     * @return Lista delle aule libere che soddisfano i criteri specificati.
     * @throws ValidazioneException Se i parametri temporali o i criteri di
     * filtro non sono validi.
     */
    public List<Aula> cercaAuleDisponibili(LocalDate data, LocalTime inizio, LocalTime fine, String nome, String codice, Integer capienzaMin)
            throws ValidazioneException {
        return cercaAuleDisponibili(data, inizio, fine, nome, codice, capienzaMin, null, null, null);
    }

    /**
     * @brief Cerca aule disponibili per una data o per tutte le occorrenze
     * settimanali fino alla fine specificata, applicando un filtro testuale
     * opzionale e ignorando la prenotazione modificata e la sua serie futura.
     *
     * @param[in] data Data iniziale della ricerca.
     * @param[in] inizio Orario di inizio dell'intervallo.
     * @param[in] fine Orario di fine dell'intervallo.
     * @param[in] nome Filtro parziale sul nome dell'aula.
     * @param[in] codice Filtro parziale sul codice dell'aula.
     * @param[in] capienzaMin Capienza minima richiesta.
     * @param[in] dataFineSerie Data limite inclusiva per la ricerca settimanale,
     * oppure null per una singola data.
     * @param[in] testoFiltro Filtro parziale su codice o nome dell'aula.
     * @param[in] prenotazioneModificata Prenotazione selezionata in modifica,
     * oppure null durante un inserimento.
     * @return Aule libere in tutte le date richieste e corrispondenti ai filtri.
     * @throws ValidazioneException Se l'intervallo, la capienza o la data finale
     * non sono validi.
     */
    public List<Aula> cercaAuleDisponibili(LocalDate data, LocalTime inizio, LocalTime fine,
            String nome, String codice, Integer capienzaMin, LocalDate dataFineSerie,
            String testoFiltro, Prenotazione prenotazioneModificata)
            throws ValidazioneException {
        if (data == null || inizio == null || fine == null || !inizio.isBefore(fine)) {
            throw new ValidazioneException("Intervallo temporale non valido per la ricerca.");
        }
        if (dataFineSerie != null && dataFineSerie.isBefore(data)) {
            throw new ValidazioneException("La data di fine serie non può precedere la data iniziale.");
        }
        LocalDateTime adesso = LocalDateTime.now(clock);
        LocalDate oggi = adesso.toLocalDate();
        if (data.isBefore(oggi) || (data.isEqual(oggi)
                && LocalDateTime.of(data, inizio).isBefore(adesso))) {
            throw new ValidazioneException("La data o l'ora di inizio della ricerca non possono essere nel passato.");
        }
        if (capienzaMin != null && capienzaMin <= 0) {
            throw new ValidazioneException("La capienza minima deve essere strettamente maggiore di zero.");
        }

        String filtroNome = (nome != null && !nome.trim().isEmpty()) ? nome.trim().toLowerCase(Locale.ROOT) : null;
        String filtroCodice = (codice != null && !codice.trim().isEmpty()) ? codice.trim().toUpperCase(Locale.ROOT) : null;
        String filtroTesto = (testoFiltro != null && !testoFiltro.trim().isEmpty())
                ? testoFiltro.trim().toLowerCase(Locale.ROOT) : null;

        List<Prenotazione> prenotazioniDaControllare = new ArrayList<>();
        for (Prenotazione esistente : archivio.getPrenotazioni()) {
            boolean daEscludere = prenotazioneModificata != null
                    && Objects.equals(esistente.getId(), prenotazioneModificata.getId());
            if (!daEscludere && dataFineSerie != null && prenotazioneModificata != null
                    && prenotazioneModificata.isRicorrente()
                    && Objects.equals(esistente.getIdSerie(), prenotazioneModificata.getIdSerie())
                    && !esistente.getData().isBefore(prenotazioneModificata.getData())) {
                daEscludere = true;
            }
            if (!daEscludere) {
                prenotazioniDaControllare.add(esistente);
            }
        }

        List<Aula> disponibili = new ArrayList<>();

        for (Aula aula : archivio.getAule().values()) {
            if (filtroNome != null && !aula.getNome().toLowerCase(Locale.ROOT).contains(filtroNome)) {
                continue;
            }
            if (filtroCodice != null && !aula.getCodice().toUpperCase(Locale.ROOT).contains(filtroCodice)) {
                continue;
            }
            if (filtroTesto != null
                    && !aula.getCodice().toLowerCase(Locale.ROOT).contains(filtroTesto)
                    && !aula.getNome().toLowerCase(Locale.ROOT).contains(filtroTesto)) {
                continue;
            }
            if (capienzaMin != null && aula.getCapienza() < capienzaMin) {
                continue;
            }

            boolean disponibileInTutteLeDate = true;
            LocalDate dataCorrente = data;
            while (true) {
                if (!gestoreConflitti.isAulaDisponibile(
                        prenotazioniDaControllare, aula, dataCorrente, inizio, fine)) {
                    disponibileInTutteLeDate = false;
                    break;
                }
                if (dataFineSerie == null || dataCorrente.plusWeeks(1).isAfter(dataFineSerie)) {
                    break;
                }
                dataCorrente = dataCorrente.plusWeeks(1);
            }

            if (disponibileInTutteLeDate) {
                disponibili.add(aula);
            }
        }

        return disponibili;
    }

    /**
     * @brief Restituisce le prenotazioni filtrate per testo libero, aula e/o
     * docente.
     *
     * I parametri null o vuoti vengono ignorati; i filtri vengono valutati in
     * modalità case-insensitive come sottostringa. Se tutti i parametri sono
     * null o vuoti, restituisce tutte le prenotazioni ordinate
     * cronologicamente.
     *
     * @param[in] testoQuery Sottostringa da cercare nella denominazione o nel
     * tipo di attività (opzionale).
     * @param[in] filtroAula Sottostringa da cercare nel codice o nel nome
     * dell'aula (opzionale).
     * @param[in] filtroDocente Sottostringa da cercare in email, cognome o nome
     * del docente (opzionale).
     * @return Lista ordinata delle prenotazioni corrispondenti ai criteri
     * impostati.
     */
    public List<Prenotazione> getPrenotazioniFiltrate(String testoQuery, String filtroAula, String filtroDocente) {
        String queryTesto = (testoQuery != null && !testoQuery.trim().isEmpty())
                ? testoQuery.trim().toLowerCase(Locale.ROOT) : null;
        String queryAula = (filtroAula != null && !filtroAula.trim().isEmpty())
                ? filtroAula.trim().toLowerCase(Locale.ROOT) : null;
        String queryDocente = (filtroDocente != null && !filtroDocente.trim().isEmpty())
                ? filtroDocente.trim().toLowerCase(Locale.ROOT) : null;

        List<Prenotazione> risultato = new ArrayList<>();

        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (queryTesto != null) {
                boolean matchDenom = p.getDenominazione().toLowerCase(Locale.ROOT).contains(queryTesto);
                boolean matchTipo = p.getTipoAttivita().name().toLowerCase(Locale.ROOT).contains(queryTesto);
                if (!matchDenom && !matchTipo) {
                    continue;
                }
            }

            if (queryAula != null) {
                boolean matchCod = p.getCodiceAula().toLowerCase(Locale.ROOT).contains(queryAula);
                boolean matchNomeAula = p.getAula().getNome().toLowerCase(Locale.ROOT).contains(queryAula);
                if (!matchCod && !matchNomeAula) {
                    continue;
                }
            }

            if (queryDocente != null) {
                String cognome = (p.getDocente().getCognome() != null)
                        ? p.getDocente().getCognome().toLowerCase(Locale.ROOT) : "";
                String nome = (p.getDocente().getNome() != null)
                        ? p.getDocente().getNome().toLowerCase(Locale.ROOT) : "";
                boolean matchEmail = p.getEmailDocente().toLowerCase(Locale.ROOT).contains(queryDocente);

                if (!matchEmail && !cognome.contains(queryDocente) && !nome.contains(queryDocente)) {
                    continue;
                }
            }

            risultato.add(p);
        }

        Collections.sort(risultato);
        return risultato;
    }

    /**
     * @brief Cancella una singola prenotazione identificata dal suo ID.
     * Individua la prenotazione in archivio, verifica che non sia già in corso
     * o conclusa e procede alla sua rimozione in memoria.
     * @param[in] id != null && !id.trim().isEmpty()
     * @throws EntitaNonTrovataException Se non esiste alcuna prenotazione con
     * l'identificativo specificato.
     * @throws ValidazioneException Se la prenotazione è in corso o già conclusa
     * e non può essere eliminata.
     * @throws PersistenzaException Se si verifica un errore di I/O durante il
     * salvataggio su file.
     */
    public void cancellaPrenotazioneSingola(String id)
            throws EntitaNonTrovataException, ValidazioneException, PersistenzaException {
        if (id == null || id.trim().isEmpty()) {
            throw new ValidazioneException("L'identificativo della prenotazione è obbligatorio.");
        }

        Prenotazione target = null;
        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (p.getId().equals(id)) {
                target = p;
                break;
            }
        }
        if (target == null) {
            throw new EntitaNonTrovataException("Prenotazione non trovata con ID: " + id);
        }

        LocalDateTime adesso = LocalDateTime.now(clock);
        if (target.isInCorso(adesso) || target.isConclusa(adesso)) {
            throw new ValidazioneException("Non è possibile cancellare una prenotazione già in corso o conclusa.");
        }

        List<Prenotazione> daRimuovere = new ArrayList<>();
        daRimuovere.add(target);
        archivio.rimuoviPrenotazioni(daRimuovere);

        try {
            repo.salvaArchivio(archivio);
        } catch (PersistenzaException e) {
            archivio.aggiungiPrenotazioni(daRimuovere);
            throw e;
        }
    }

    /**
     * @brief Cancella l'occorrenza selezionata e tutte le occorrenze future
     * della medesima serie.
     *
     * A partire dalla prenotazione identificata da idPrenotazione, individua
     * tutte le occorrenze appartenenti alla stessa serie con data uguale o
     * successiva e le rimuove in un'unica transazione, preservando le
     * occorrenze passate.
     *
     * @pre idPrenotazione != null && !idPrenotazione.trim().isEmpty()
     *
     * @param[in] idPrenotazione Identificatore dell'occorrenza da cui avviare
     * la cancellazione futura.
     * @return Numero complessivo di prenotazioni eliminate dalla serie.
     * @throws EntitaNonTrovataException Se non esiste alcuna prenotazione con
     * l'identificativo specificato.
     * @throws ValidazioneException Se la prenotazione non appartiene a una
     * serie o è già in corso/conclusa.
     * @throws PersistenzaException Se si verifica un errore di I/O durante il
     * salvataggio su file.
     */
    public int cancellaPrenotazioniFutureSerie(String idPrenotazione)
            throws EntitaNonTrovataException, ValidazioneException, PersistenzaException {
        if (idPrenotazione == null || idPrenotazione.trim().isEmpty()) {
            throw new ValidazioneException("L'identificativo della prenotazione è obbligatorio.");
        }

        Prenotazione riferimento = null;
        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (p.getId().equals(idPrenotazione)) {
                riferimento = p;
                break;
            }
        }
        if (riferimento == null) {
            throw new EntitaNonTrovataException("Prenotazione non trovata con ID: " + idPrenotazione);
        }
        if (riferimento.isSingola()) {
            throw new ValidazioneException("La prenotazione selezionata non appartiene a una serie ricorrente.");
        }

        LocalDateTime adesso = LocalDateTime.now(clock);
        if (riferimento.isInCorso(adesso) || riferimento.isConclusa(adesso)) {
            throw new ValidazioneException("Non è possibile cancellare un'occorrenza già in corso o conclusa.");
        }

        String idSerie = riferimento.getIdSerie();
        LocalDate dataPartenza = riferimento.getData();
        List<Prenotazione> daRimuovere = new ArrayList<>();

        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (idSerie.equals(p.getIdSerie()) && !p.getData().isBefore(dataPartenza)) {
                if (p.isInCorso(adesso) || p.isConclusa(adesso)) {
                    throw new ValidazioneException("Una delle occorrenze da eliminare è già in corso o conclusa.");
                }
                daRimuovere.add(p);
            }
        }

        archivio.rimuoviPrenotazioni(daRimuovere);

        try {
            repo.salvaArchivio(archivio);
        } catch (PersistenzaException e) {
            archivio.aggiungiPrenotazioni(daRimuovere);
            throw e;
        }

        return daRimuovere.size();
    }

    /**
     * @brief Modifica una singola occorrenza di prenotazione esistente.
     *
     * Valida i nuovi dati, verifica l'assenza di conflitti orari escludendo la
     * prenotazione stessa dal confronto e aggiorna l'archivio su file.
     *
     * @pre p != null
     *
     * @param[in] p Prenotazione contenente i dati aggiornati e l'identificativo
     * dell'occorrenza da modificare.
     * @throws EntitaNonTrovataException Se la prenotazione da modificare non
     * esiste in archivio.
     * @throws ValidazioneException Se i nuovi dati non sono validi, l'evento è
     * concluso o si modificano i parametri temporali mentre è in corso.
     * @throws ConflittoPrenotazioneException Se i nuovi parametri temporali
     * causano un conflitto d'orario.
     * @throws PersistenzaException Se si verifica un errore di I/O durante il
     * salvataggio su file.
     */
    public void modificaPrenotazioneSingola(Prenotazione p)
            throws EntitaNonTrovataException, ValidazioneException, ConflittoPrenotazioneException, PersistenzaException {
        if (p == null) {
            throw new ValidazioneException("La prenotazione da modificare non può essere nulla.");
        }

        Prenotazione esistente = null;
        for (Prenotazione corr : archivio.getPrenotazioni()) {
            if (corr.getId().equals(p.getId())) {
                esistente = corr;
                break;
            }
        }
        if (esistente == null) {
            throw new EntitaNonTrovataException("Prenotazione da modificare non trovata con ID: " + p.getId());
        }

        LocalDateTime adesso = LocalDateTime.now(clock);
        if (esistente.isConclusa(adesso)) {
            throw new ValidazioneException("Non è possibile modificare una prenotazione già conclusa.");
        }
        boolean inCorso = esistente.isInCorso(adesso);
        if (inCorso && (!Objects.equals(esistente.getData(), p.getData())
                || !Objects.equals(esistente.getOraInizio(), p.getOraInizio())
                || !Objects.equals(esistente.getOraFine(), p.getOraFine()))) {
            throw new ValidazioneException(
                    "Per una prenotazione in corso non è possibile modificare data e orari.");
        }

        if (inCorso) {
            validatore.validaPrenotazioneInCorso(p);
        } else {
            validatore.validaPrenotazione(p);
        }
        verificaRiferimentiInArchivio(p);
        gestoreConflitti.verificaConflitti(archivio.getPrenotazioni(), p, p.getId());
        p.setIdSerie(null);

        List<Prenotazione> vecchia = new ArrayList<>();
        vecchia.add(esistente);
        List<Prenotazione> nuova = new ArrayList<>();
        nuova.add(p);

        archivio.rimuoviPrenotazioni(vecchia);
        archivio.aggiungiPrenotazioni(nuova);

        try {
            repo.salvaArchivio(archivio);
        } catch (PersistenzaException e) {
            archivio.rimuoviPrenotazioni(nuova);
            archivio.aggiungiPrenotazioni(vecchia);
            throw e;
        }
    }

    /**
     * @brief Modifica l'occorrenza selezionata e tutte le occorrenze future di
     * una serie ricorrente.
     *
     * Sostituisce l'occorrenza di riferimento e tutte le occorrenze successive
     * della stessa serie con una nuova sequenza settimanale fino a
     * dataFineNuova, lasciando inalterate le occorrenze passate. La
     * sostituzione avviene solo se le nuove occorrenze superano validazione e
     * verifica dei conflitti.
     *
     * @pre pModificata != null
     * @pre dataFineNuova != null &&
     * !dataFineNuova.isBefore(pModificata.getData())
     *
     * @param[in] pModificata Prenotazione di partenza con i nuovi parametri
     * applicati.
     * @param[in] dataFineNuova Nuova data di fine della serie ricorrente.
     * @throws EntitaNonTrovataException Se la prenotazione di riferimento non
     * esiste in archivio.
     * @throws ValidazioneException Se i dati aggiornati o la nuova data di fine
     * non sono validi, oppure si modificano i parametri temporali di
     * un'occorrenza in corso.
     * @throws ConflittoPrenotazioneException Se almeno una nuova occorrenza
     * genera conflitti orari.
     * @throws PersistenzaException Se si verifica un errore di I/O durante il
     * salvataggio su file.
     */
    public void modificaPrenotazioniFutureSerie(Prenotazione pModificata, LocalDate dataFineNuova)
            throws EntitaNonTrovataException, ValidazioneException, ConflittoPrenotazioneException, PersistenzaException {
        if (pModificata == null) {
            throw new ValidazioneException("La prenotazione da modificare non può essere nulla.");
        }

        Prenotazione riferimento = null;
        for (Prenotazione corr : archivio.getPrenotazioni()) {
            if (corr.getId().equals(pModificata.getId())) {
                riferimento = corr;
                break;
            }
        }
        if (riferimento == null) {
            throw new EntitaNonTrovataException("Prenotazione di riferimento non trovata con ID: " + pModificata.getId());
        }
        if (riferimento.isSingola()) {
            throw new ValidazioneException("La prenotazione selezionata non appartiene a una serie ricorrente.");
        }

        LocalDateTime adesso = LocalDateTime.now(clock);
        if (riferimento.isConclusa(adesso)) {
            throw new ValidazioneException("Non è possibile modificare un'occorrenza già conclusa.");
        }
        boolean riferimentoInCorso = riferimento.isInCorso(adesso);
        if (riferimentoInCorso && (!Objects.equals(riferimento.getData(), pModificata.getData())
                || !Objects.equals(riferimento.getOraInizio(), pModificata.getOraInizio())
                || !Objects.equals(riferimento.getOraFine(), pModificata.getOraFine()))) {
            throw new ValidazioneException(
                    "Per un'occorrenza in corso non è possibile modificare data e orari.");
        }
        if (riferimentoInCorso) {
            validatore.validaPrenotazioneInCorso(pModificata);
        } else {
            validatore.validaPrenotazione(pModificata);
        }
        verificaRiferimentiInArchivio(pModificata);

        if (dataFineNuova == null || pModificata.getData() == null
                || dataFineNuova.isBefore(pModificata.getData())) {
            throw new ValidazioneException("La nuova data di fine serie non può essere precedente alla data di partenza.");
        }

        String idSerie = riferimento.getIdSerie();
        LocalDate dataTaglio = riferimento.getData();

        List<Prenotazione> vecchieFuture = new ArrayList<>();
        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (idSerie.equals(p.getIdSerie()) && !p.getData().isBefore(dataTaglio)) {
                if (p.isConclusa(adesso)) {
                    throw new ValidazioneException("Una delle occorrenze da modificare è già conclusa.");
                }
                vecchieFuture.add(p);
            }
        }
        Collections.sort(vecchieFuture);

        List<Prenotazione> prenotazioniResidue = new ArrayList<>(archivio.getPrenotazioni());
        prenotazioniResidue.removeAll(vecchieFuture);

        List<Prenotazione> nuoveFuture = new ArrayList<>();
        LocalDate dataCorrente = pModificata.getData();

        while (!dataCorrente.isAfter(dataFineNuova)) {
            String id = nuoveFuture.size() < vecchieFuture.size()
                    ? vecchieFuture.get(nuoveFuture.size()).getId()
                    : UUID.randomUUID().toString();
            Prenotazione nuovaOcc = new Prenotazione(
                    id,
                    idSerie,
                    pModificata.getAula(),
                    pModificata.getDocente(),
                    pModificata.getTipoAttivita(),
                    pModificata.getDenominazione(),
                    dataCorrente,
                    pModificata.getOraInizio(),
                    pModificata.getOraFine()
            );
            if (riferimentoInCorso && nuovaOcc.isInCorso(adesso)) {
                validatore.validaPrenotazioneInCorso(nuovaOcc);
            } else {
                validatore.validaPrenotazione(nuovaOcc);
            }
            gestoreConflitti.verificaConflitti(prenotazioniResidue, nuovaOcc, null);
            nuoveFuture.add(nuovaOcc);

            dataCorrente = dataCorrente.plusWeeks(1);
        }

        archivio.rimuoviPrenotazioni(vecchieFuture);
        archivio.aggiungiPrenotazioni(nuoveFuture);

        try {
            repo.salvaArchivio(archivio);
        } catch (PersistenzaException e) {
            archivio.rimuoviPrenotazioni(nuoveFuture);
            archivio.aggiungiPrenotazioni(vecchieFuture);
            throw e;
        }
    }

    private void verificaRiferimentiInArchivio(Prenotazione prenotazione)
            throws EntitaNonTrovataException {
        String codiceAula = prenotazione.getAula().getCodice();
        if (!archivio.getAule().containsKey(codiceAula)) {
            throw new EntitaNonTrovataException("Aula non presente in archivio: " + codiceAula);
        }

        String emailDocente = prenotazione.getDocente().getEmail();
        if (!archivio.getDocenti().containsKey(emailDocente)) {
            throw new EntitaNonTrovataException("Docente non presente in archivio: " + emailDocente);
        }
    }

}
