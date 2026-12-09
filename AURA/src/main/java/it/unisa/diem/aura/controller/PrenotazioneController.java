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
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.Callback;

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

    /**
     * @brief Inizializza la vista e configura i binding JavaFX per la verifica in tempo reale dei vincoli e dei conflitti.
     */
    @FXML
    public void initialize() {
        this.prenotazioniOsservabili=FXCollections.observableArrayList();
        this.tblPrenotazioni.setItems(this.prenotazioniOsservabili);
        this.tblPrenotazioni.setPlaceholder(new Label("Nessun contenuto nella tabella"));
        
        this.suggerimentiAuleOsservabili=FXCollections.observableArrayList();
        this.lstSuggerimentiAule.setItems(this.suggerimentiAuleOsservabili);
        configuraColonneTabella();
        
        this.cmbTipoAttivita.setItems(FXCollections.observableArrayList(TipoAttivita.values()));
        this.dpFineSerie.setDisable(true);
        
        this.tblPrenotazioni.getSelectionModel().selectedItemProperty().addListener(
                (observable, vecchiaSelezione, nuovaSelezione) -> {
                    if (nuovaSelezione != null) {
                        popolaFormDaPrenotazione(nuovaSelezione);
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
        List<Prenotazione> tutte = this.prenotazioneService.getPrenotazioniFiltrate(null, null, null);
        this.prenotazioniOsservabili.setAll(tutte);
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
    public void onAzzeraFiltri() {
        this.txtCercaPrenotazione.clear();
        this.txtFiltroAula.clear();
        this.txtFiltroDocente.clear();
        this.tblPrenotazioni.getSelectionModel().clearSelection();
        pulisciForm();
        caricaPrenotazioni();
    }
    
    
}