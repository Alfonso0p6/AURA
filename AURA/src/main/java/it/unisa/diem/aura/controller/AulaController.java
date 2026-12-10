package it.unisa.diem.aura.controller;

import it.unisa.diem.aura.exceptions.DominioException;
import it.unisa.diem.aura.exceptions.EntitaNonTrovataException;
import it.unisa.diem.aura.exceptions.PersistenzaException;
import it.unisa.diem.aura.exceptions.ValidazioneException;
import it.unisa.diem.aura.model.Aula;
import it.unisa.diem.aura.model.Prenotazione;
import it.unisa.diem.aura.service.AulaService;
import it.unisa.diem.aura.service.PrenotazioneService;
import java.util.List;
import java.util.Optional;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * @class AuleController
 * @brief Media tra la vista dichiarativa AuleView.fxml e i servizi applicativi.
 *
 * Gestisce l'elenco delle aule, i filtri di ricerca, il modulo di inserimento e modifica,
 * la conferma di eliminazione e la verifica della disponibilità oraria.
 *
 * @see MainController
 * @see AulaService
 * @see PrenotazioneService
 */
public class AulaController {

    @FXML private TextField txtFiltroNome;
    @FXML private TextField txtFiltroCodice;
    @FXML private TextField txtFiltroCapienzaMin;
    @FXML private Button btnAzzeraFiltri;

    @FXML private TableView<Aula> tblAule;
    @FXML private TableColumn<Aula, String> colCodice;
    @FXML private TableColumn<Aula, String> colNome;
    @FXML private TableColumn<Aula, String> colEdificio;
    @FXML private TableColumn<Aula, Integer> colPiano;
    @FXML private TableColumn<Aula, Integer> colCapienza;

    @FXML private TextField txtCodice;
    @FXML private TextField txtNome;
    @FXML private TextField txtEdificio;
    @FXML private TextField txtPiano;
    @FXML private TextField txtCapienza;

    @FXML private Button btnSalva;
    @FXML private Button btnAnnulla;
    @FXML private Button btnElimina;

    private MainController mainController;           ///< Riferimento al controller principale per il coordinamento tra schede.
    private AulaService aulaService;                 ///< Servizio applicativo per la gestione e la ricerca delle aule.
    private PrenotazioneService prenotazioneService; ///< Servizio applicativo interrogato per verificare le prenotazioni associate.
    private ObservableList<Aula> auleOsservabili;    ///< Lista osservabile collegata alla TableView della vista Aule.

    /**
     * @brief Inizializza la vista, configura le colonne della TableView e il listener di selezione riga.
     */
    @FXML
    public void initialize() {
        this.auleOsservabili = FXCollections.observableArrayList();
        this.tblAule.setItems(this.auleOsservabili);
        this.tblAule.setPlaceholder(new Label("Nessun contenuto nella tabella"));

        configuraColonneTabella();
        this.btnElimina.setDisable(true);

        this.tblAule.getSelectionModel().selectedItemProperty().addListener(
                (observable, vecchiaSelezione, nuovaSelezione) -> {
                    if (nuovaSelezione != null) {
                        popolaFormDaAula(nuovaSelezione);
                    } else {
                        pulisciForm();
                    }
                });
    }

    /**
     * @brief Configura il binding tra gli attributi dell'aula e le colonne della TableView.
     */
    private void configuraColonneTabella() {
        this.colCodice.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getCodice()));
        this.colNome.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getNome()));
        this.colEdificio.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getEdificio()));
        this.colPiano.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().getPiano()).asObject());
        this.colCapienza.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().getCapienza()).asObject());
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
     * @brief Inietta i servizi applicativi necessari al funzionamento del controller.
     *
     * @pre aulaService != null && prenotazioneService != null
     * @param[in] aulaService         Servizio applicativo per la gestione delle aule.
     * @param[in] prenotazioneService Servizio applicativo per la verifica delle prenotazioni collegate.
     */
    public void setServices(AulaService aulaService, PrenotazioneService prenotazioneService) {
        this.aulaService = aulaService;
        this.prenotazioneService = prenotazioneService;
    }
    /**
     * @brief Carica e aggiorna l'elenco delle aule nella vista preservando l'eventuale selezione.
     *
     * @pre aulaService != null && auleOsservabili != null
     */
    public void caricaAule() {
        if (this.aulaService == null || this.auleOsservabili == null) {
            return;
        }

        Aula selezionataPrima = this.tblAule.getSelectionModel().getSelectedItem();
        onFiltraAule();

        if (selezionataPrima != null) {
            if (this.auleOsservabili.contains(selezionataPrima)) {
                this.tblAule.getSelectionModel().select(selezionataPrima);
            } else {
                pulisciForm();
            }
        }
    }
    /**
/**
     * @brief Gestisce il clic sul pulsante "Salva" distinguendo tra nuovo inserimento e modifica.
     *
     * Se nessuna riga della tabella è selezionata, avvia l'inserimento di una nuova aula;
     * altrimenti aggiorna i dati dell'aula selezionata.
     */
    @FXML
    public void onSalvaAula() {
        Aula selezionata = this.tblAule.getSelectionModel().getSelectedItem();

        if (selezionata == null) {
            onInserisciAula();
        } else {
            onModificaAula();
        }
    }

    /**
     * @brief Gestisce l'evento di inserimento di una nuova aula dal form laterale.
     *
     * Legge i valori dai campi di input, costruisce l'oggetto Aula, invoca
     * AulaService.aggiungiAula() e traduce eventuali DominioException in
     * messaggi di errore visivi per l'operatore.
     */
    public void onInserisciAula() {
        if (!verificaServizio()) {
            return;
        }
        try {
            Aula nuova = costruisciAulaDaForm(null);
            this.aulaService.aggiungiAula(nuova);
            aggiornaVistaDopoOperazione();
        } catch (PersistenzaException e) {
            mostraAvviso(Alert.AlertType.ERROR, "Errore di persistenza", e.getMessage());
        } catch (DominioException | IllegalArgumentException e) {
            mostraAvviso(Alert.AlertType.ERROR, "Errore di validazione", e.getMessage());
        }
    }

    /**
     * @brief Gestisce l'evento di modifica dei dati dell'aula selezionata.
     *
     * Acquisisce i campi aggiornati dal pannello dettagli, invoca
     * AulaService.modificaAula() e aggiorna la tabella o mostra un avviso
     * in caso di errore di validazione, entità non trovata o errore di I/O.
     */
    public void onModificaAula() {
        if (!verificaServizio()) {
            return;
        }
        Aula selezionata = (this.tblAule != null) ? this.tblAule.getSelectionModel().getSelectedItem() : null;
        if (selezionata == null) {
            mostraAvviso(Alert.AlertType.WARNING, "Nessuna selezione", "Seleziona un'aula da modificare.");
            return;
        }
        try {
            Aula aggiornata = costruisciAulaDaForm(selezionata.getCodice());
            this.aulaService.modificaAula(aggiornata);
            aggiornaVistaDopoOperazione();
        } catch (PersistenzaException e) {
            mostraAvviso(Alert.AlertType.ERROR, "Errore di persistenza", e.getMessage());
        } catch (DominioException | IllegalArgumentException e) {
            mostraAvviso(Alert.AlertType.ERROR, "Errore di validazione", e.getMessage());
        }
    }

    /**
     * @brief Gestisce l'evento di eliminazione dell'aula selezionata nella tabella.
     *
     * Verifica preventivamente tramite PrenotazioneService.getPrenotazioniFiltrate()
     * la presenza di prenotazioni collegate; se presenti, richiede conferma
     * esplicita dell'eliminazione a cascata tramite finestra di dialogo prima di
     * invocare AulaService.cancellaAula().
     */
    public void onEliminaAula() { }

    /**
     * @brief Filtra le aule visualizzate nella tabella in base ai criteri inseriti nella barra di ricerca.
     *
     * Legge nome, codice e capienza minima dai campi filtro e aggiorna
     * auleOsservabili con i risultati restituiti da AulaService.cercaAule().
     */
    public void onFiltraAule() { }

    /**
     * @brief Ripulisce tutti i campi della barra dei filtri e ripristina l'elenco completo delle aule.
     */
    public void onAzzeraFiltri() { }

    /**
     * @brief Avvia la ricerca delle aule disponibili in una data e fascia oraria specificate.
     *
     * Interroga PrenotazioneService per individuare le aule libere e consente
     * all'operatore di avviare rapidamente una prenotazione passando i parametri
     * a MainController.avviaPrenotazioneDaDisponibilita().
     */
    public void onCercaDisponibilita() { }
}
