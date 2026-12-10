package it.unisa.diem.aura.controller;

import it.unisa.diem.aura.exceptions.PersistenzaException;
import it.unisa.diem.aura.model.Aula;
import it.unisa.diem.aura.model.Prenotazione;
import it.unisa.diem.aura.service.AulaService;
import it.unisa.diem.aura.service.PrenotazioneService;
import java.util.List;
import java.util.Objects;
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

    private static final String PLACEHOLDER_VUOTO = "Nessun contenuto nella tabella";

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

        if (this.colCodice != null) {
            this.colCodice.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodice()));
        }
        if (this.colNome != null) {
            this.colNome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNome()));
        }
        if (this.colEdificio != null) {
            this.colEdificio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEdificio()));
        }
        if (this.colPiano != null) {
            this.colPiano.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getPiano()).asObject());
        }
        if (this.colCapienza != null) {
            this.colCapienza.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCapienza()).asObject());
        }

        if (this.tblAule != null) {
            this.tblAule.setPlaceholder(new Label(PLACEHOLDER_VUOTO));
            this.tblAule.setItems(this.auleOsservabili);

            this.tblAule.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null) {
                    caricaAulaNelForm(newVal);
                } else {
                    impostaModalitaNuovaAula();
                }
            });
        }

        impostaModalitaNuovaAula();
    }
    /**
     * @brief Imposta il riferimento al controller principale dell'applicazione.
     *
     * @pre mainController != null
     * @param[in] mainController Istanza di MainController che coordina le schede della finestra.
     */
    public void setMainController(MainController mainController) {
        this.mainController = Objects.requireNonNull(mainController, "MainController non può essere nullo.");
    }

    /**
     * @brief Inietta i servizi applicativi necessari al funzionamento del controller.
     *
     * @pre aulaService != null && prenotazioneService != null
     * @param[in] aulaService         Servizio applicativo per la gestione delle aule.
     * @param[in] prenotazioneService Servizio applicativo per la verifica delle prenotazioni associate.
     */
    public void setServices(AulaService aulaService, PrenotazioneService prenotazioneService) {
        this.aulaService = Objects.requireNonNull(aulaService, "AulaService non può essere nullo.");
        this.prenotazioneService = Objects.requireNonNull(prenotazioneService, "PrenotazioneService non può essere nullo.");
        caricaAule();
    }
    /**
     * @brief Carica l'elenco completo delle aule dal servizio e aggiorna la TableView.
     *
     * @post auleOsservabili contiene tutte le aule presenti nell'archivio.
     */
    public void caricaAule() {
        if (this.aulaService == null || this.auleOsservabili == null) {
            return;
        }
        this.auleOsservabili.setAll(this.aulaService.getTutteAule());
    }
    /**
     * @brief Salva una nuova aula o aggiorna quella attualmente selezionata in tabella.
     */
    @FXML
    public void onSalvaAula() {
        if (this.tblAule != null && this.tblAule.getSelectionModel().getSelectedItem() != null) {
            onModificaAula();
        } else {
            onInserisciAula();
        }
    }
    /**
     * @brief Annulla la selezione corrente e riporta il form in modalità nuova aula.
     */
    @FXML
    public void onAnnulla() {
        if (this.tblAule != null) {
            this.tblAule.getSelectionModel().clearSelection();
        }
        impostaModalitaNuovaAula();
    }
    /**
     * @brief Gestisce l'evento di inserimento di una nuova aula dal form laterale.
     *
     * Legge i valori dai campi di input, costruisce l'oggetto Aula, invoca
     * AulaService.aggiungiAula() e traduce eventuali DominioException in
     * messaggi di errore visivi per l'operatore.
     */
    public void onInserisciAula() { }

    /**
     * @brief Gestisce l'evento di modifica dei dati dell'aula selezionata.
     *
     * Acquisisce i campi aggiornati dal pannello dettagli, invoca
     * AulaService.modificaAula() e aggiorna la tabella o mostra un avviso
     * in caso di errore di validazione, entità non trovata o errore di I/O.
     */
    public void onModificaAula() { }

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
