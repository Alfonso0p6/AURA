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
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Window;

/**
 * @class AulaController
 * @brief Media tra la vista dichiarativa AuleView.fxml e i servizi applicativi.
 *
 * Gestisce l'elenco delle aule, i filtri di ricerca, il modulo di inserimento e
 * modifica, la conferma di eliminazione e la verifica della disponibilità
 * oraria.
 *
 * @see MainController
 * @see AulaService
 * @see PrenotazioneService
 */
public class AulaController {

    @FXML
    private TextField txtFiltroNome;
    @FXML
    private TextField txtFiltroCodice;
    @FXML
    private TextField txtFiltroCapienzaMin;
    @FXML
    private Button btnAzzeraFiltri;
    @FXML
    private Label lblTitoloForm;

    @FXML
    private TableView<Aula> tblAule;
    @FXML
    private TableColumn<Aula, String> colCodice;
    @FXML
    private TableColumn<Aula, String> colNome;
    @FXML
    private TableColumn<Aula, String> colEdificio;
    @FXML
    private TableColumn<Aula, Integer> colPiano;
    @FXML
    private TableColumn<Aula, Integer> colCapienza;

    @FXML
    private TextField txtCodice;
    @FXML
    private TextField txtNome;
    @FXML
    private TextField txtEdificio;
    @FXML
    private TextField txtPiano;
    @FXML
    private TextField txtCapienza;

    @FXML
    private Button btnSalva;
    @FXML
    private Button btnAnnulla;
    @FXML
    private Button btnElimina;

    private MainController mainController;
    ///< Riferimento al controller principale per il coordinamento tra schede.
    private AulaService aulaService;
    ///< Servizio applicativo per la gestione e la ricerca delle aule.
    private PrenotazioneService prenotazioneService;
    ///< Servizio applicativo interrogato per verificare le prenotazioni associate.
    private ObservableList<Aula> auleOsservabili;

    ///< Lista osservabile collegata alla TableView della vista Aule.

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
     * @brief Configura il binding tra gli attributi dell'aula e le colonne
     * della TableView.
     */
    private void configuraColonneTabella() {
        this.colCodice.setCellValueFactory(cellData
                -> new SimpleStringProperty(cellData.getValue().getCodice()));
        this.colNome.setCellValueFactory(cellData
                -> new SimpleStringProperty(cellData.getValue().getNome()));
        this.colEdificio.setCellValueFactory(cellData
                -> new SimpleStringProperty(cellData.getValue().getEdificio()));
        this.colPiano.setCellValueFactory(cellData
                -> new SimpleIntegerProperty(cellData.getValue().getPiano()).asObject());
        this.colCapienza.setCellValueFactory(cellData
                -> new SimpleIntegerProperty(cellData.getValue().getCapienza()).asObject());
    }

    /**
     * @brief Imposta il riferimento al controller principale dell'applicazione.
     *
     * @pre mainController != null
     * @param[in] mainController Istanza di MainController che coordina le
     * schede della finestra.
     */
    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    /**
     * @brief Inietta i servizi applicativi necessari al funzionamento del
     * controller.
     *
     * @pre aulaService != null && prenotazioneService != null
     * @param[in] aulaService Servizio applicativo per la gestione delle aule.
     * @param[in] prenotazioneService Servizio applicativo per la verifica delle
     * prenotazioni collegate.
     */
    public void setServices(AulaService aulaService, PrenotazioneService prenotazioneService) {
        this.aulaService = aulaService;
        this.prenotazioneService = prenotazioneService;
    }

    /**
     * @brief Carica e aggiorna l'elenco delle aule nella vista preservando
     * l'eventuale selezione.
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
     * @brief Gestisce il clic sul pulsante "Salva" distinguendo tra nuovo
     * inserimento e modifica.
     *
     * Se nessuna riga della tabella è selezionata, avvia l'inserimento di una
     * nuova aula; altrimenti aggiorna i dati dell'aula selezionata.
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
     * @brief Gestisce l'inserimento di una nuova aula dal form laterale.
     *
     * @pre aulaService != null
     */
    public void onInserisciAula() {
        try {
            Aula nuova = costruisciAulaDaForm(null);
            if (nuova == null) {
                return;
            }

            this.aulaService.aggiungiAula(nuova);
            mostraInfo("Inserimento completato", "Aula inserita con successo.");
            aggiornaVistaDopoOperazione();
        } catch (ValidazioneException e) {
            mostraErrore("Dati non validi", e.getMessage());
        } catch (PersistenzaException e) {
            mostraErrore("Errore di salvataggio", e.getMessage());
        } catch (DominioException e) {
            mostraErrore("Errore", e.getMessage());
        }
    }

    /**
     * @brief Gestisce la modifica dei dati dell'aula selezionata.
     *
     * @pre aulaService != null
     */
    public void onModificaAula() {
        Aula selezionata = this.tblAule.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            mostraErrore("Nessuna selezione", "Seleziona un'aula dalla tabella.");
            return;
        }

        try {
            Aula modificata = costruisciAulaDaForm(selezionata.getCodice());
            if (modificata == null) {
                return;
            }

            this.aulaService.modificaAula(modificata);
            mostraInfo("Modifica completata", "Aula aggiornata con successo.");
            aggiornaVistaDopoOperazione();
        } catch (EntitaNonTrovataException e) {
            mostraErrore("Aula non trovata", e.getMessage());
        } catch (ValidazioneException e) {
            mostraErrore("Dati non validi", e.getMessage());
        } catch (PersistenzaException e) {
            mostraErrore("Errore di salvataggio", e.getMessage());
        } catch (DominioException e) {
            mostraErrore("Errore", e.getMessage());
        }
    }

    /**
     * @brief Gestisce il clic sul pulsante "Elimina" richiedendo conferma prima
     * di cancellare l'aula.
     *
     * Verifica preventivamente tramite PrenotazioneService la presenza di
     * prenotazioni associate all'aula e avvisa l'operatore dell'eventuale
     * rimozione a cascata.
     */
    @FXML
    public void onEliminaAula() {
        Aula selezionata = this.tblAule.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            mostraErrore("Nessuna selezione", "Seleziona prima un'aula da eliminare dalla tabella.");
            return;
        }

        String codiceNorm = Aula.normalizzaCodice(selezionata.getCodice());
        int collegate = contaPrenotazioniAssociate(codiceNorm);

        String messaggio = (collegate > 0)
                ? "L'aula " + codiceNorm + " ha " + collegate
                + " prenotazione/i associata/e che verranno eliminate a cascata.\nVuoi procedere comunque?"
                : "Vuoi eliminare definitivamente l'aula " + codiceNorm + "?";

        if (!MainController.mostraConferma(getWindow(), "Conferma eliminazione", messaggio)) {
            return;
        }

        try {
            int rimosse = this.aulaService.cancellaAula(codiceNorm);
            if (rimosse > 0) {
                mostraInfo("Eliminazione completata",
                        "Aula eliminata insieme a " + rimosse + " prenotazione/i associata/e.");
            } else {
                mostraInfo("Eliminazione completata", "Aula eliminata con successo.");
            }
            aggiornaVistaDopoOperazione();
        } catch (EntitaNonTrovataException e) {
            mostraErrore("Aula non trovata", e.getMessage());
        } catch (ValidazioneException e) {
            mostraErrore("Operazione non consentita", e.getMessage());
        } catch (PersistenzaException e) {
            mostraErrore("Errore di salvataggio", e.getMessage());
        } catch (DominioException e) {
            mostraErrore("Errore", e.getMessage());
        }
    }

    /**
     * @brief Filtra le aule visualizzate nella tabella in base ai criteri
     * inseriti nella barra di ricerca.
     *
     * @pre aulaService != null && auleOsservabili != null
     */
    @FXML
    public void onFiltraAule() {
        if (this.aulaService == null || this.auleOsservabili == null) {
            return;
        }

        String queryNome = this.txtFiltroNome.getText();
        String queryCodice = this.txtFiltroCodice.getText();
        Integer capienzaMin = null;

        String testoCapienza = (this.txtFiltroCapienzaMin.getText() != null)
                ? this.txtFiltroCapienzaMin.getText().trim() : "";
        if (!testoCapienza.isEmpty()) {
            try {
                capienzaMin = Integer.valueOf(testoCapienza);
                if (capienzaMin < 0) {
                    return;
                }
            } catch (NumberFormatException e) {
                return;
            }
        }

        List<Aula> filtrate = this.aulaService.cercaAule(queryNome, queryCodice, capienzaMin);
        this.auleOsservabili.setAll(filtrate);
    }

    /**
     * @brief Ripristina i filtri di ricerca e visualizza tutte le aule.
     *
     * @pre aulaService != null && auleOsservabili != null
     */
    @FXML
    public void onAzzeraFiltri() {
        this.txtFiltroNome.clear();
        this.txtFiltroCodice.clear();
        this.txtFiltroCapienzaMin.clear();
        this.tblAule.getSelectionModel().clearSelection();
        pulisciForm();
        caricaAule();
    }

    /**
     * @brief Annulla l'operazione corrente di inserimento o modifica,
     * deselezionando la riga e ripulendo il form.
     */
    @FXML
    public void onAnnulla() {
        this.tblAule.getSelectionModel().clearSelection();
        pulisciForm();
    }

    /**
     * @brief Legge i campi del pannello laterale e costruisce l'oggetto Aula.
     *
     * Mostra un avviso grafico e restituisce null se i campi obbligatori non
     * sono convertibili; delega invece ai servizi la validazione formale dei
     * vincoli di dominio.
     *
     * @param[in] codiceFisso Codice dell'aula se in modalità modifica, oppure
     * null se nuovo inserimento.
     * @return Istanza di Aula oppure null se la conversione degli input UI
     * fallisce.
     */
    private Aula costruisciAulaDaForm(String codiceFisso) {
        String codice;
        if (codiceFisso != null) {
            codice = codiceFisso;
        } else {
            String codiceRaw = (this.txtCodice.getText() != null) ? this.txtCodice.getText().trim() : "";
            if (codiceRaw.isEmpty()) {
                mostraErrore("Dati mancanti", "Il codice dell'aula è obbligatorio.");
                return null;
            }
            codice = Aula.normalizzaCodice(codiceRaw);
        }

        String nome = (this.txtNome.getText() != null) ? this.txtNome.getText().trim() : "";
        String edificio = (this.txtEdificio.getText() != null) ? this.txtEdificio.getText().trim() : "";

        String testoPiano = (this.txtPiano.getText() != null) ? this.txtPiano.getText().trim() : "";
        if (testoPiano.isEmpty()) {
            mostraErrore("Dati mancanti", "Il piano dell'aula è obbligatorio.");
            return null;
        }
        int piano;
        try {
            piano = Integer.parseInt(testoPiano);
        } catch (NumberFormatException e) {
            mostraErrore("Piano non valido", "Inserisci un numero intero valido per il piano (es. 0, 1, -1).");
            return null;
        }

        String testoCapienza = (this.txtCapienza.getText() != null) ? this.txtCapienza.getText().trim() : "";
        if (testoCapienza.isEmpty()) {
            mostraErrore("Dati mancanti", "La capienza dell'aula è obbligatoria.");
            return null;
        }
        int capienza;
        try {
            capienza = Integer.parseInt(testoCapienza);
        } catch (NumberFormatException e) {
            mostraErrore("Capienza non valida", "Inserisci un numero intero valido per la capienza (es. 120).");
            return null;
        }

        return new Aula(codice, nome, edificio, piano, capienza);
    }

    /**
     * @brief Popola i campi del pannello laterale con i dati dell'aula
     * selezionata in tabella.
     *
     * @param[in] aula Aula selezionata nella TableView da cui estrarre i dati.
     */
    private void popolaFormDaAula(Aula aula) {
        this.lblTitoloForm.setText("Modifica Aula");
        this.txtCodice.setText(aula.getCodice());
        this.txtCodice.setDisable(true);
        this.txtNome.setText(aula.getNome());
        this.txtEdificio.setText(aula.getEdificio());
        this.txtPiano.setText(String.valueOf(aula.getPiano()));
        this.txtCapienza.setText(String.valueOf(aula.getCapienza()));
        this.btnElimina.setDisable(false);
    }

    /**
     * @brief Ripulisce tutti i campi del modulo laterale riportandolo allo
     * stato di nuovo inserimento.
     */
    private void pulisciForm() {
        this.lblTitoloForm.setText("Nuova Aula");
        this.txtCodice.clear();
        this.txtCodice.setDisable(false);
        this.txtNome.clear();
        this.txtEdificio.clear();
        this.txtPiano.clear();
        this.txtCapienza.clear();
        this.btnElimina.setDisable(true);
    }

    /**
     * @brief Aggiorna la tabella, rimuove la selezione e ripulisce il form dopo
     * un'operazione riuscita.
     */
    private void aggiornaVistaDopoOperazione() {
        this.tblAule.getSelectionModel().clearSelection();
        pulisciForm();
        onFiltraAule();
    }

    /**
     * @brief Conta le prenotazioni associate al codice aula specificato.
     *
     * @param[in] codiceNorm Codice normalizzato dell'aula.
     * @return Numero di prenotazioni associate all'aula.
     */
    private int contaPrenotazioniAssociate(String codiceNorm) {
        if (this.prenotazioneService == null) {
            return 0;
        }
        int conteggio = 0;
        List<Prenotazione> filtrate = this.prenotazioneService.getPrenotazioniFiltrate(null, codiceNorm, null);
        for (Prenotazione p : filtrate) {
            if (p.getCodiceAula().equalsIgnoreCase(codiceNorm)) {
                conteggio++;
            }
        }
        return conteggio;
    }

    /**
     * @brief Restituisce la finestra padre della vista corrente per ancorare le
     * finestre di dialogo.
     *
     * @return Istanza di Window associata alla scena oppure null se non ancora
     * collegata.
     */
    private Window getWindow() {
        return (this.tblAule != null && this.tblAule.getScene() != null)
                ? this.tblAule.getScene().getWindow()
                : null;
    }

    /**
     * @brief Visualizza una finestra di errore per l'operatore.
     *
     * @param[in] titolo Titolo della finestra di errore.
     * @param[in] messaggio Descrizione del problema riscontrato.
     */
    private void mostraErrore(String titolo, String messaggio) {
        MainController.mostraErrore(getWindow(), titolo, messaggio);
    }

    /**
     * @brief Visualizza una finestra informativa per confermare l'esito
     * positivo di un'operazione.
     *
     * @param[in] titolo Titolo della finestra informativa.
     * @param[in] messaggio Testo di conferma dell'operazione eseguita.
     */
    private void mostraInfo(String titolo, String messaggio) {
        MainController.mostraInfo(getWindow(), titolo, messaggio);
    }
}
