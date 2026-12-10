package it.unisa.diem.aura.controller;

import it.unisa.diem.aura.exceptions.ConflittoPrenotazioneException;
import it.unisa.diem.aura.exceptions.DominioException;
import it.unisa.diem.aura.exceptions.EntitaNonTrovataException;
import it.unisa.diem.aura.exceptions.PersistenzaException;
import it.unisa.diem.aura.exceptions.ValidazioneException;
import it.unisa.diem.aura.model.Aula;
import it.unisa.diem.aura.model.Docente;
import it.unisa.diem.aura.model.Prenotazione;
import it.unisa.diem.aura.model.TipoAttivita;
import it.unisa.diem.aura.service.AulaService;
import it.unisa.diem.aura.service.DocenteService;
import it.unisa.diem.aura.service.PrenotazioneService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * @class PrenotazioneController
 * @brief Controller della vista dedicata alla gestione delle prenotazioni.
 *
 * Media tra l'interfaccia grafica (PrenotazioniView.fxml) e lo strato dei servizi applicativi,
 * gestendo i binding in tempo reale sui campi del form e le operazioni di inserimento,
 * modifica, cancellazione e filtro per prenotazioni singole e ricorrenti.
 */
public class PrenotazioneController {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_ORA = DateTimeFormatter.ofPattern("HH:mm");
    
    private MainController mainController;                       ///< Riferimento al controller principale per il coordinamento tra schede.
    private PrenotazioneService prenotazioneService;             ///< Servizio applicativo per la gestione delle prenotazioni.
    private AulaService aulaService;                             ///< Servizio applicativo per il recupero delle aule disponibili.
    private DocenteService docenteService;                       ///< Servizio applicativo per il recupero dei docenti registrati.
    private ObservableList<Prenotazione> prenotazioniOsservabili; ///< Lista osservabile delle prenotazioni visualizzate nella TableView.
    private ObservableList<Aula> suggerimentiAuleOsservabili;
    
    @FXML
    private TextField txtCercaPrenotazione;
    @FXML
    private TextField txtFiltroAula;
    @FXML
    private TextField txtFiltroDocente;
    @FXML
    private Button btnAzzeraFiltri;
    @FXML
    private TableView<Prenotazione> tblPrenotazioni;
    @FXML
    private TableColumn<Prenotazione, String> colData;
    @FXML
    private TableColumn<Prenotazione, String> colOrario;
    @FXML
    private TableColumn<Prenotazione, String> colAula;
    @FXML
    private TableColumn<Prenotazione, String> colDocente;
    @FXML
    private TableColumn<Prenotazione, String> colAttivita;
    @FXML
    private TableColumn<Prenotazione, String> colSerie;
    
    @FXML
    private DatePicker dpData;
    @FXML
    private TextField txtOraInizio;
    @FXML
    private TextField txtOraFine;
    @FXML
    private TextField txtCapienza;
    @FXML
    private TextField txtAula;
    @FXML
    private ListView<Aula> lstSuggerimentiAule;
    @FXML
    private TextField txtDocente;
    @FXML
    private ComboBox<TipoAttivita> cmbTipoAttivita;
    @FXML
    private TextField txtDenominazione;
    @FXML
    private CheckBox chkRicorrenza;
    @FXML
    private DatePicker dpFineSerie;
    @FXML
    private Button btnSalva;
    @FXML
    private Button btnElimina;
    @FXML
    private Button btnAnnulla;

    /**
     * @brief Inizializza la vista e configura i binding JavaFX per la verifica in tempo reale dei vincoli e dei conflitti.
     */
    @FXML
    public void initialize() {
        this.prenotazioniOsservabili=FXCollections.observableArrayList();
        this.tblPrenotazioni.setItems(this.prenotazioniOsservabili);
        this.tblPrenotazioni.setPlaceholder(new Label("Nessun contenuto nella tabella"));
        btnElimina.disableProperty().bind(
        tblPrenotazioni.getSelectionModel().selectedItemProperty().isNull());
        
        this.suggerimentiAuleOsservabili=FXCollections.observableArrayList();
        this.lstSuggerimentiAule.setItems(this.suggerimentiAuleOsservabili);
        configuraColonneTabella();
        
        this.cmbTipoAttivita.setItems(FXCollections.observableArrayList(TipoAttivita.values()));
        this.dpFineSerie.setDisable(true);
        
        this.tblPrenotazioni.getSelectionModel().selectedItemProperty().addListener(
                (observable, vecchiaSelezione, nuovaSelezione) -> {
                    if (nuovaSelezione != null) {
                        popolaFormDaPrenotazione(nuovaSelezione);
                    } else {
                        pulisciForm();
                    }
                });
    }
    
    /**
     * @brief Configura il binding tra gli attributi della prenotazione e le colonne della TableView.
     */
    private void configuraColonneTabella(){
        this.colData.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getData().format(FORMATO_DATA)));

        this.colOrario.setCellValueFactory(cellData -> {
            Prenotazione p = cellData.getValue();
            String orario = p.getOraInizio().format(FORMATO_ORA) + " - " + p.getOraFine().format(FORMATO_ORA);
            return new SimpleStringProperty(orario);
        });

        this.colAula.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getCodiceAula()));

        this.colDocente.setCellValueFactory(cellData -> {
            Docente d = cellData.getValue().getDocente();
            String testoDocente;
            if (d.getCognome() != null && d.getNome() != null) {
                testoDocente = d.getCognome() + " " + d.getNome();
            } else {
                testoDocente = d.getEmail();
            }
            return new SimpleStringProperty(testoDocente);
        });

        this.colAttivita.setCellValueFactory(cellData -> {
            Prenotazione p = cellData.getValue();
            String attivita = p.getDenominazione() + " (" + p.getTipoAttivita().name() + ")";
            return new SimpleStringProperty(attivita);
        });

        this.colSerie.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().isRicorrente() ? "Settimanale" : "Singola"));
    }
    
    /**
     * @brief Inietta i servizi applicativi necessari al funzionamento del controller.
     * @pre prenotazioneService != null && aulaService != null && docenteService != null
     * @param[in] prenotazioneService
     * @param[in] aulaService
     * @param[in] docenteService 
     */
    
    public void setServices(PrenotazioneService prenotazioneService, AulaService aulaService, DocenteService  docenteService){
        this.prenotazioneService=prenotazioneService;
        this.aulaService=aulaService;
        this.docenteService=docenteService;
    }
    
    
    /**
     * @brief Imposta il riferimento al controller principale dell'applicazione.
     *
     * @pre mainController != null
     * @param[in] mainController Istanza di MainController che coordina le schede della finestra.
     */
    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    /**
     * @brief Carica e aggiorna l'elenco delle prenotazioni nella vista.
     *
     * @pre prenotazioneService != null && prenotazioniOsservabili != null
     */
    public void caricaPrenotazioni() {
        if (this.prenotazioneService == null || this.prenotazioniOsservabili == null) {
        return;
        }

        Prenotazione selezionataPrima = this.tblPrenotazioni.getSelectionModel().getSelectedItem();
        onFiltraPrenotazioni();

        if (selezionataPrima != null) {
            if (this.prenotazioniOsservabili.contains(selezionataPrima)) {
                this.tblPrenotazioni.getSelectionModel().select(selezionataPrima);
            } else {
                pulisciForm();
            }
        } else {
            onAggiornaAuleDisponibili();
        }
    }

    /**
     * @brief Gestisce il clic sul pulsante "Salva" distinguendo tra nuovo inserimento e modifica.
     * 
     * Se nessuna riga della tabella è selezionata, avvia l'inserimento di una nuova prenotazione. 
     * Se è selezionata una prenotazione esistente, avvia la modifica singola oppure chiede 
     * all'operatore se applicare le modifiche alla sola occorrenza o anche alle future della serie.
     */
    @FXML
    public void onSalvaPrenotazione() {
        Prenotazione selezionata = this.tblPrenotazioni.getSelectionModel().getSelectedItem();

        if (selezionata == null) {
            onInserisciPrenotazione();
        }else{
            onModificaPrenotazione();
        }
    }
    
    /**
     * @brief Gestisce l'inserimento di una nuova prenotazione singola o ricorrente.
     *
     * @pre prenotazioneService != null
     */
    public void onInserisciPrenotazione() {
        try {
            String nuovoId = UUID.randomUUID().toString();
            Prenotazione nuova = costruisciPrenotazioneDaForm(nuovoId, null);
            if (nuova == null) {
                return;
            }
            
            if (this.chkRicorrenza.isSelected()) {
                LocalDate dataFineSerie = this.dpFineSerie.getValue();
                this.prenotazioneService.inserisciPrenotazioneRicorrente(nuova, dataFineSerie);
                mostraInfo("Inserimento completato", "Serie di prenotazioni ricorrenti inserita con successo.");
            } else {
                this.prenotazioneService.inserisciPrenotazioneSingola(nuova);
                mostraInfo("Inserimento completato", "Prenotazione inserita con successo.");
            }

            aggiornaVistaDopoOperazione();
        } catch (ValidazioneException e) {
            mostraErrore("Dati non validi", e.getMessage());
        } catch (ConflittoPrenotazioneException e) {
            mostraErrore("Conflitto di prenotazione", e.getMessage());
        } catch (PersistenzaException e) {
            mostraErrore("Errore di salvataggio", e.getMessage());
        } catch (DominioException e) {
            mostraErrore("Errore", e.getMessage());
        }
    }

    /**
     * @brief Gestisce la modifica della prenotazione selezionata (singola oppure ricorrente).
     *
     * Se la prenotazione appartiene a una serie settimanale, chiede all'operatore se applicare
     * le modifiche alla sola occorrenza selezionata o anche alle occorrenze future.
     * 
     * @pre prenotazioneService != null
     */
    public void onModificaPrenotazione() {
        Prenotazione selezionata = this.tblPrenotazioni.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            mostraErrore("Nessuna selezione", "Seleziona una prenotazione dalla tabella.");
            return;
        }

        boolean modificaFuture = false;
        if (selezionata.isRicorrente()) {
            int scelta = chiediAmbitoSerie(
                    "Modifica prenotazione ricorrente",
                    "La prenotazione selezionata appartiene a una serie settimanale.\nCome vuoi applicare le modifiche?"
            );
            if (scelta == 0) {
                return;
            }
            modificaFuture = (scelta == 2);
        }

        try {
            Prenotazione modificata = costruisciPrenotazioneDaForm(selezionata.getId(), selezionata.getIdSerie());
            if (modificata == null) {
                return;
            }

            if (modificaFuture) {
                LocalDate dataFineNuova = this.dpFineSerie.getValue();
                this.prenotazioneService.modificaPrenotazioniFutureSerie(modificata, dataFineNuova);
                mostraInfo("Modifica serie completata", "Occorrenza selezionata e occorrenze future aggiornate con successo.");
            } else {
                this.prenotazioneService.modificaPrenotazioneSingola(modificata);
                mostraInfo("Modifica completata", "Prenotazione aggiornata con successo.");
            }

            aggiornaVistaDopoOperazione();
        } catch (EntitaNonTrovataException e) {
            mostraErrore("Prenotazione non trovata", e.getMessage());
        } catch (ValidazioneException e) {
            mostraErrore("Dati non validi", e.getMessage());
        } catch (ConflittoPrenotazioneException e) {
            mostraErrore("Conflitto di prenotazione", e.getMessage());
        } catch (PersistenzaException e) {
            mostraErrore("Errore di salvataggio", e.getMessage());
        } catch (DominioException e) {
            mostraErrore("Errore", e.getMessage());
        }
    }

    /**
     * @brief Gestisce il clic sul pulsante "Elimina" distinguendo tra prenotazione singola e ricorrente.
     *
     * Richiede conferma all'operatore prima di procedere con la cancellazione della singola
     * prenotazione oppure chiede se eliminare solo l'occorrenza selezionata o anche le future.
     */
    @FXML
    public void onEliminaPrenotazione() {
        Prenotazione selezionata = this.tblPrenotazioni.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            mostraErrore("Nessuna selezione", "Seleziona prima una prenotazione da eliminare dalla tabella.");
            return;
        }

        boolean eliminaFuture = false;

        if (selezionata.isSingola()) {
            Alert conferma = new Alert(Alert.AlertType.CONFIRMATION);
            conferma.setTitle("Conferma eliminazione");
            conferma.setHeaderText(null);
            conferma.setContentText("Vuoi eliminare definitivamente la prenotazione selezionata?");
            Optional<ButtonType> esito = conferma.showAndWait();
            if (!esito.isPresent() || esito.get() != ButtonType.OK) {
                return;
            }
        } else {
            int scelta = chiediAmbitoSerie(
                    "Eliminazione prenotazione ricorrente",
                    "La prenotazione selezionata appartiene a una serie settimanale.\nQuali occorrenze vuoi eliminare?"
            );
            if (scelta == 0) {
                return;
            }
            eliminaFuture = (scelta == 2);
        }

        try {
            if (eliminaFuture) {
                int rimosse = this.prenotazioneService.cancellaPrenotazioniFutureSerie(selezionata.getId());
                mostraInfo("Eliminazione serie completata", "Sono state eliminate " + rimosse + " occorrenze dalla serie.");
            } else {
                this.prenotazioneService.cancellaPrenotazioneSingola(selezionata.getId());
                mostraInfo("Eliminazione completata", "Prenotazione eliminata con successo.");
            }
            aggiornaVistaDopoOperazione();
        } catch (EntitaNonTrovataException e) {
            mostraErrore("Prenotazione non trovata", e.getMessage());
        } catch (ValidazioneException e) {
            mostraErrore("Operazione non consentita", e.getMessage());
        } catch (PersistenzaException e) {
            mostraErrore("Errore di salvataggio", e.getMessage());
        } catch (DominioException e) {
            mostraErrore("Errore", e.getMessage());
        }
    }
    
    
    /**
     * @brief Filtra le prenotazioni visualizzate in base ai criteri selezionati.
     *
     * @pre prenotazioneService != null && prenotazioniOsservabili != null
     */
    @FXML
    public void onFiltraPrenotazioni() {
        if (this.prenotazioneService == null || this.prenotazioniOsservabili == null) {
            return;
        }

        String queryTesto = this.txtCercaPrenotazione.getText();
        String queryAula = this.txtFiltroAula.getText();
        String queryDocente = this.txtFiltroDocente.getText();

        List<Prenotazione> filtrate = this.prenotazioneService.getPrenotazioniFiltrate(
                queryTesto, queryAula, queryDocente);
        this.prenotazioniOsservabili.setAll(filtrate);
    }

    /**
     * @brief Ripristina i filtri di ricerca e visualizza tutte le prenotazioni.
     *
     * @pre prenotazioneService != null && prenotazioniOsservabili != null
     */
    @FXML
    public void onAzzeraFiltri() {
        this.txtCercaPrenotazione.clear();
        this.txtFiltroAula.clear();
        this.txtFiltroDocente.clear();
        this.tblPrenotazioni.getSelectionModel().clearSelection();
        pulisciForm();
        caricaPrenotazioni();
    }
    
    /**
     * @brief Aggiorna dinamicamente la lista osservabile delle aule disponibili in base ai parametri del form.
     */
    @FXML
    public void onAggiornaAuleDisponibili() {
        boolean ricorrente = this.chkRicorrenza.isSelected();
        this.dpFineSerie.setDisable(!ricorrente);

        if (this.prenotazioneService == null || this.suggerimentiAuleOsservabili == null) {
            return;
        }

        LocalDate data = this.dpData.getValue();
        LocalTime oraInizio = parseOra(this.txtOraInizio.getText());
        LocalTime oraFine = parseOra(this.txtOraFine.getText());

        if (data == null || oraInizio == null || oraFine == null || !oraInizio.isBefore(oraFine)) {
            this.suggerimentiAuleOsservabili.clear();
            return;
        }

        Integer capienzaMin = null;
        String testoCapienza = (this.txtCapienza.getText() != null) ? this.txtCapienza.getText().trim() : "";
        if (!testoCapienza.isEmpty()) {
            try {
                capienzaMin = Integer.valueOf(testoCapienza);
            } catch (NumberFormatException e) {
                this.suggerimentiAuleOsservabili.clear();
                return;
            }
        }

        try {
            List<Aula> disponibili = this.prenotazioneService.cercaAuleDisponibili(
                    data, oraInizio, oraFine, null, null, capienzaMin);

            
            //Se si sta modificando una prenotazione nella stessa data e fascia oraria, include tra le disponibili anche l'aula già assegnata a quella prenotazione
            Prenotazione selezionata = this.tblPrenotazioni.getSelectionModel().getSelectedItem();
            if (selezionata != null && selezionata.getData().equals(data)
                    && selezionata.getOraInizio().equals(oraInizio) && selezionata.getOraFine().equals(oraFine)) {
                Aula aulaCorrente = selezionata.getAula();
                boolean capienzaOk = (capienzaMin == null || aulaCorrente.getCapienza() >= capienzaMin);
                if (capienzaOk && !disponibili.contains(aulaCorrente)) {
                    disponibili.add(aulaCorrente);
                }
            }

            // Se la prenotazione è ricorrente e la data fine serie è impostata, mantiene solo le aule libere in tutte le settimane dell'intervallo
            LocalDate dataFineSerie = this.dpFineSerie.getValue();
            if (ricorrente && dataFineSerie != null && !dataFineSerie.isBefore(data)) {
                LocalDate settimana = data.plusWeeks(1);
                while (!settimana.isAfter(dataFineSerie)) {
                    List<Aula> libereSettimana = this.prenotazioneService.cercaAuleDisponibili(
                            settimana, oraInizio, oraFine, null, null, capienzaMin);
                    disponibili.retainAll(libereSettimana);
                    settimana = settimana.plusWeeks(1);
                }
            }

            String testoAula = (this.txtAula.getText() != null) ? this.txtAula.getText().trim() : "";
            String filtroLower = testoAula.toLowerCase(Locale.ROOT);
            List<Aula> suggerimentiFiltrati = new ArrayList<>();

            for (Aula aula : disponibili) {
                boolean matchCodice = aula.getCodice().toLowerCase(Locale.ROOT).contains(filtroLower);
                boolean matchNome = aula.getNome().toLowerCase(Locale.ROOT).contains(filtroLower);
                if (filtroLower.isEmpty() || matchCodice || matchNome) {
                    suggerimentiFiltrati.add(aula);
                }
            }

            this.suggerimentiAuleOsservabili.setAll(suggerimentiFiltrati);
        } catch (ValidazioneException e) {
            this.suggerimentiAuleOsservabili.clear();
        }
    }
    
    /**
     * @brief Seleziona l'aula cliccata nella ListView dei suggerimenti e la riporta nel campo di testo Aula.
     */
    @FXML
    public void onSelezionaAulaSuggerita() {
        Aula scelta = this.lstSuggerimentiAule.getSelectionModel().getSelectedItem();
        if (scelta != null) {
            this.txtAula.setText(scelta.getCodice());
        }
    }
    
    /**
     * @brief Legge i campi del pannello laterale e costruisce l'oggetto Prenotazione.
     *
     * Mostra un avviso grafico e restituisce null se i campi inseriti non sono convertibili;
     * delega invece al costruttore di Prenotazione e ai servizi le validazioni di dominio.
     *
     * @param[in] id      Identificativo univoco della prenotazione.
     * @param[in] idSerie Identificativo della serie ricorrente (null se singola).
     * @return Istanza di Prenotazione oppure null se la conversione degli input UI fallisce.
     */
    private Prenotazione costruisciPrenotazioneDaForm(String id, String idSerie) {
        LocalDate data = this.dpData.getValue();
        if (data == null) {
            mostraErrore("Dati mancanti", "La data della prenotazione è obbligatoria.");
            return null;
        }

        LocalTime oraInizio = parseOra(this.txtOraInizio.getText());
        if (oraInizio == null) {
            mostraErrore("Ora di inizio non valida", "Inserisci un'ora di inizio nel formato HH:mm (es. 09:00).");
            return null;
        }

        LocalTime oraFine = parseOra(this.txtOraFine.getText());
        if (oraFine == null) {
            mostraErrore("Ora di fine non valida", "Inserisci un'ora di fine nel formato HH:mm (es. 11:00)");
            return null;
        }

        Aula aula = risolviAulaDaInput(this.txtAula.getText());
        if (aula == null) {
            return null;
        }

        Docente docente = risolviDocenteDaInput(this.txtDocente.getText());
        if (docente == null) {
            return null;
        }

        TipoAttivita tipoAttivita = this.cmbTipoAttivita.getValue();
        if (tipoAttivita == null) {
            mostraErrore("Dati mancanti", "Seleziona una tipologia di attività.");
            return null;
        }

        String denominazione = (this.txtDenominazione.getText() != null)
                ? this.txtDenominazione.getText().trim() : "";

        return new Prenotazione(id, idSerie, aula, docente, tipoAttivita, denominazione, data, oraInizio, oraFine);
    }
    
    /**
     * @brief Risolve l'oggetto Aula corrispondente al codice o nome inserito nel campo di testo.
     * 
     * @param[in] testoAula Codice o denominazione dell'aula inserita nel form.
     * @return Oggetto Aula corrispondente oppure null se non trovato o non valido.
     */
    private Aula risolviAulaDaInput(String testoAula) {
        if (testoAula == null || testoAula.trim().isEmpty()) {
            mostraErrore("Dati mancanti", "L'aula è obbligatoria.");
            return null;
        }
        String codicePulito = testoAula.trim();

        if (this.aulaService != null) {
            List<Aula> tutte = this.aulaService.getTutteAule();
            if (tutte != null) {
                for (Aula a : tutte) {
                    if (a.getCodice().equalsIgnoreCase(codicePulito) || a.getNome().equalsIgnoreCase(codicePulito)) {
                        return a;
                    }
                }
            }
        }

        mostraErrore("Aula non trovata", "Nessuna aula trovata in archivio con riferimento: " + codicePulito);
        return null;
    }
    
    /**
     * @brief Risolve l'oggetto Docente corrispondente all'e-mail o al nominativo inserito nel form.
     * 
     * @param[in] testoDocente Indirizzo e-mail o nominativo del docente inserito nel form.
     * @return Oggetto Docente corrispondente oppure null se non trovato o ambiguo.
     */
    private Docente risolviDocenteDaInput(String testoDocente) {
        if (testoDocente == null || testoDocente.trim().isEmpty()) {
            mostraErrore("Dati mancanti", "Il docente è obbligatorio.");
            return null;
        }
        String input = testoDocente.trim();

        if (this.docenteService != null) {
            List<Docente> tutti = this.docenteService.getTuttiDocentiOrdinati();
            if (tutti != null) {
                for (Docente d : tutti) {
                    if (d.getEmail().equalsIgnoreCase(input)) {
                        return d;
                    }
                }
            }

            List<Docente> trovati = this.docenteService.cercaDocenti(input);
            if (trovati != null) {
                if (trovati.size() == 1) {
                    return trovati.get(0);
                } else if (trovati.size() > 1) {
                    mostraErrore("Docente ambiguo",
                            "Più docenti corrispondono a '" + input + "'. Inserisci l'indirizzo e-mail completo.");
                    return null;
                }
            }
        }

        mostraErrore("Docente non trovato", "Nessun docente trovato in archivio con riferimento: " + input);
        return null;
    }
    
    /**
     * @brief Converte una stringa oraria (HH:mm) in LocalTime senza mostrare messaggi in caso di formato incompleto.
     * 
     * @param[in] testo Stringa contenente l'orario nel formato HH:mm.
     * @return Istanza di LocalTime convertita oppure null se il testo è nullo, vuoto o non valido.
     */
    private LocalTime parseOra(String testo) {
        if (testo == null || testo.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalTime.parse(testo.trim(), FORMATO_ORA);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
    
    /**
     * @brief Popola i campi del pannello laterale con i dati della prenotazione selezionata in tabella.
     * 
     * @param[in] p Prenotazione selezionata nella TableView da cui estrarre i dati.
     */
    private void popolaFormDaPrenotazione(Prenotazione p) {
        this.dpData.setValue(p.getData());
        this.txtOraInizio.setText(p.getOraInizio().format(FORMATO_ORA));
        this.txtOraFine.setText(p.getOraFine().format(FORMATO_ORA));
        this.txtAula.setText(p.getCodiceAula());
        this.txtDocente.setText(p.getEmailDocente());
        this.cmbTipoAttivita.setValue(p.getTipoAttivita());
        this.txtDenominazione.setText(p.getDenominazione());

        boolean ricorrente = p.isRicorrente();
        this.chkRicorrenza.setSelected(ricorrente);
        this.chkRicorrenza.setDisable(true);
        this.dpFineSerie.setDisable(!ricorrente);

        if (ricorrente && this.prenotazioneService != null) {
            LocalDate ultimaData = trovaDataFineSerie(p.getIdSerie(), p.getData());
            this.dpFineSerie.setValue(ultimaData);
        } else {
            this.dpFineSerie.setValue(null);
        }
    }
    
    /**
     * @brief Individua l'ultima data programmata per una serie ricorrente.
     * 
     * @param[in] idSerie Stringa indicante l'id della Serie.
     * @param[in] dataPredefinita Data iniziale di riferimento da restituire se non ci sono occorrenze successive.
     * @return L'ultima data trovata per la serie ricorrente.
     */
    private LocalDate trovaDataFineSerie(String idSerie, LocalDate dataPredefinita){
        LocalDate maxData = dataPredefinita;
        List<Prenotazione> tutte = this.prenotazioneService.getPrenotazioniFiltrate(null, null, null);
        for (Prenotazione corr : tutte) {
            if (idSerie.equals(corr.getIdSerie()) && corr.getData().isAfter(maxData)) {
                maxData = corr.getData();
            }
        }
        return maxData;
    }
    
    /**
     * @brief Annulla l'operazione corrente di inserimento o modifica, deselezionando la riga e ripulendo il form.
     */
    @FXML
    public void onAnnulla() {
        this.tblPrenotazioni.getSelectionModel().clearSelection();
        pulisciForm();
    }
    
    /**
     * @brief Ripulisce tutti i campi del modulo laterale riportandollo allo stato di nuovo inserimento.
     */
    private void pulisciForm() {
        this.dpData.setValue(null);
        this.txtOraInizio.clear();
        this.txtOraFine.clear();
        this.txtCapienza.clear();
        this.txtAula.clear();
        if (this.suggerimentiAuleOsservabili != null) {
            this.suggerimentiAuleOsservabili.clear();
        }
        this.txtDocente.clear();
        this.cmbTipoAttivita.setValue(null);
        this.txtDenominazione.clear();
        this.chkRicorrenza.setSelected(false);
        this.chkRicorrenza.setDisable(false);
        this.dpFineSerie.setValue(null);
        this.dpFineSerie.setDisable(true);
    }
    
    /**
     * @brief Aggiorna la tabella, rimuove la selezione e ripulisce il form dopo un'operazione riuscita.
     */
    private void aggiornaVistaDopoOperazione() {
        this.tblPrenotazioni.getSelectionModel().clearSelection();
        pulisciForm();
        onFiltraPrenotazioni();
    }
    
    /**
     * @brief Mostra una finestra modale per scegliere se operare sulla singola occorrenza o sulle future.
     *
     * @param[in] titolo Titolo della finestra di dialogo.
     * @param[in] messaggio Testo descrittivo mostrato all'operatore.
     * @return 1 per "Solo questa occorrenza", 2 per "Questa e le future", 0 se annullato.
     */
    private int chiediAmbitoSerie(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);

        ButtonType btnSingola = new ButtonType("Solo questa occorrenza");
        ButtonType btnFuture = new ButtonType("Questa e le future");
        ButtonType btnAnnulla = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);

        alert.getButtonTypes().setAll(btnSingola, btnFuture, btnAnnulla);

        Optional<ButtonType> scelta = alert.showAndWait();
        if (scelta.isPresent()) {
            if (scelta.get() == btnSingola) {
                return 1;
            }
            if (scelta.get() == btnFuture) {
                return 2;
            }
        }
        return 0;
    }
    
    /**
     * @brief Visualizza una finestra modale di errore per l'operatore.
     * 
     * @param[in] titolo Titolo della finestra di errore.
     * @param[in] messaggio Descrizione del problema riscontrato.
     */
    private void mostraErrore(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }
    
    /**
     * @brief Visualizza una finestra modale informativa per confermare l'esito positivo di un'operazione.
     * 
     * @param[in] titolo Titolo della finestra informativa.
     * @param[in] messaggio Testo di conferma dell'operazione eseguita.
     */
    private void mostraInfo(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }
}