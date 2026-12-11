package it.unisa.diem.aura.controller;

import it.unisa.diem.aura.exceptions.DominioException;
import it.unisa.diem.aura.exceptions.PersistenzaException;
import it.unisa.diem.aura.model.Docente;
import it.unisa.diem.aura.service.DocenteService;
import it.unisa.diem.aura.service.PrenotazioneService;
import java.lang.reflect.Method;
import java.util.Objects;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.stage.Window;

/**
 * @class DocenteController
 * @brief Gestisce la logica di presentazione e l'interazione utente per la
 * scheda Docenti.
 *
 * Intercetta gli eventi dell'operatore della segreteria (ricerca, inserimento,
 * modifica e cancellazione), invoca i metodi di business di DocenteService,
 * interroga PrenotazioneService per il conteggio delle dipendenze a cascata e
 * aggiorna i componenti grafici associati alla tabella.
 */
public class DocenteController {

    private static final String PLACEHOLDER_VUOTO = "Nessun contenuto nella tabella";

    @FXML
    private TextField txtCercaDocente;
    @FXML
    private Button btnAzzeraFiltri;
    @FXML
    private TableView<Docente> tblDocenti;
    @FXML
    private TableColumn<Docente, String> colCognome;
    @FXML
    private TableColumn<Docente, String> colNome;
    @FXML
    private TableColumn<Docente, String> colEmail;
    @FXML
    private Label lblTitoloForm;
    @FXML
    private TextField txtCognome;
    @FXML
    private TextField txtNome;
    @FXML
    private TextField txtEmail;
    @FXML
    private Button btnSalva;
    @FXML
    private Button btnAnnulla;
    @FXML
    private Button btnElimina;

    private MainController mainController;
    ///< Riferimento al controller principale per il coordinamento tra schede.
    private DocenteService docenteService;
    ///< Servizio di logica applicativa per i docenti.
    private PrenotazioneService prenotazioneService;
    ///< Servizio interrogato per verificare le prenotazioni intestate al docente.
    private ObservableList<Docente> docentiOsservabili;

    ///< Lista osservabile per il binding della TableView.

    /**
     * @brief Inizializza la vista e configura i binding JavaFX sui campi di input e ricerca.
     */
    @FXML
    public void initialize() {
        docentiOsservabili = FXCollections.observableArrayList();

        colCognome.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCognome()));
        colNome.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNome()));
        colEmail.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEmail()));

        tblDocenti.setPlaceholder(new Label(PLACEHOLDER_VUOTO));
        tblDocenti.setItems(docentiOsservabili);

        if (txtCercaDocente != null) {
            txtCercaDocente.textProperty().addListener((obs, oldVal, newVal) -> caricaDocenti());
        }

        tblDocenti.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                caricaDocenteNelForm(newVal);
            } else {
                impostaModalitaNuovoDocente();
            }
        });

        impostaModalitaNuovoDocente();
        caricaDocenti();
    }

    /**
     * @brief Imposta il riferimento al controller principale dell'applicazione.
     *
     * @pre mainController != null
     * @param[in] mainController Istanza di MainController che coordina le
     * schede della finestra.
     */
    public void setMainController(MainController mainController) {
        this.mainController = Objects.requireNonNull(mainController, "MainController non può essere nullo.");
    }

    /**
     * @brief Imposta il servizio applicativo dei docenti.
     *
     * @pre docenteService != null
     * @param[in] docenteService Servizio di logica applicativa per i docenti.
     * @param[in] prenotazioneService Servizio applicativo delle prenotazioni.
     */
    public void setServices(DocenteService docenteService, PrenotazioneService prenotazioneService) {
        this.docenteService = Objects.requireNonNull(docenteService, "DocenteService non può essere nullo.");
        this.prenotazioneService = Objects.requireNonNull(prenotazioneService, "PrenotazioneService non può essere nullo.");
        caricaDocenti();
    }

    /**
     * @brief Carica l'elenco dei docenti dal service e aggiorna la vista.
     */
    public void caricaDocenti() {
        if (docenteService == null || docentiOsservabili == null) {
            return;
        }
        String filtro = testo(txtCercaDocente);
        docentiOsservabili.setAll(
                filtro.isEmpty()
                ? docenteService.getTuttiDocentiOrdinati()
                : docenteService.cercaDocenti(filtro)
        );

        if (tblDocenti != null) {
            tblDocenti.refresh();
        }
    }

    /**
     * @brief Gestisce l'inserimento di un nuovo docente.
     */
    public void onInserisciDocente() {
        if (!verificaServizio()) {
            return;
        }
        try {
            Docente nuovo = new Docente(testo(txtNome), testo(txtCognome), Docente.normalizzaEmail(testo(txtEmail)));
            docenteService.aggiungiDocente(nuovo);
            caricaDocenti();
            impostaModalitaNuovoDocente();
            tblDocenti.getSelectionModel().clearSelection();
            notificaAggiornamentoDati();
            mostraAvviso(Alert.AlertType.INFORMATION, "Inserimento completato", "Docente inserito con successo.");
        } catch (PersistenzaException e) {
            mostraAvviso(Alert.AlertType.ERROR, "Errore di persistenza", e.getMessage());
        } catch (DominioException e) {
            mostraAvviso(Alert.AlertType.ERROR, "Errore di validazione", e.getMessage());
        }
    }

    /**
     * @brief Gestisce la modifica dei dati di un docente esistente.
     * @pre Un docente deve essere selezionato.
     */
    public void onModificaDocente() {
        if (!verificaServizio()) {
            return;
        }
        Docente selezionato = tblDocenti.getSelectionModel().getSelectedItem();
        if (selezionato == null) {
            mostraAvviso(Alert.AlertType.WARNING, "Nessuna selezione", "Seleziona un docente da modificare.");
            return;
        }
        try {
            Docente aggiornato = new Docente(testo(txtNome), testo(txtCognome), selezionato.getEmail());
            docenteService.modificaDocente(aggiornato);
            caricaDocenti();
            impostaModalitaNuovoDocente();
            tblDocenti.getSelectionModel().clearSelection();
            notificaAggiornamentoDati();
            mostraAvviso(Alert.AlertType.INFORMATION, "Modifica completata", "Docente aggiornato con successo.");
        } catch (PersistenzaException e) {
            mostraAvviso(Alert.AlertType.ERROR, "Errore di persistenza", e.getMessage());
        } catch (DominioException e) {
            mostraAvviso(Alert.AlertType.ERROR, "Errore di validazione", e.getMessage());
        }
    }

    /**
     * @brief Gestisce l'eliminazione del docente selezionato, richiedendo
     * conferma a cascata se ha prenotazioni associate.
     * @pre Un docente deve essere selezionato.
     */
    public void onEliminaDocente() {
        if (!verificaServizio()) {
            return;
        }
        Docente selezionato = tblDocenti.getSelectionModel().getSelectedItem();
        if (selezionato == null) {
            mostraAvviso(Alert.AlertType.WARNING, "Nessuna selezione", "Seleziona un docente da eliminare.");
            return;
        }

        int collegate = (prenotazioneService != null)
                ? prenotazioneService.getPrenotazioniFiltrate(null, null, selezionato.getEmail()).size()
                : 0;
        String messaggio = (collegate > 0)
                ? "Eliminando il docente " + selezionato + " verranno rimosse a cascata "
                + collegate + " prenotazione/i associata/e.\nConfermare?"
                : "Confermi l'eliminazione del docente " + selezionato + "?";

        if (!MainController.mostraConferma(getWindow(), "Conferma eliminazione", messaggio)) {
            return;
        }

        try {
            int rimosse = docenteService.cancellaDocente(selezionato.getEmail());
            caricaDocenti();
            impostaModalitaNuovoDocente();
            tblDocenti.getSelectionModel().clearSelection();
            notificaAggiornamentoDati();
            if (rimosse > 0) {
                mostraAvviso(
                        Alert.AlertType.INFORMATION,
                        "Eliminazione completata",
                        "Docente eliminato insieme a " + rimosse + " prenotazione/i associata/e."
                );
            } else {
                mostraAvviso(
                        Alert.AlertType.INFORMATION,
                        "Eliminazione completata",
                        "Docente eliminato con successo."
                );
            }
        } catch (PersistenzaException e) {
            mostraAvviso(Alert.AlertType.ERROR, "Errore di persistenza", e.getMessage());
        } catch (DominioException e) {
            mostraAvviso(Alert.AlertType.ERROR, "Operazione non consentita", e.getMessage());
        }
    }

    /**
     * @brief Filtra l'elenco dei docenti in base ai parametri di ricerca
     * immessi.
     */
    public void onFiltraDocenti() {
        caricaDocenti();
    }

    /**
     * @brief Pulisce i filtri di ricerca e ripristina la visualizzazione
     * completa.
     */
    public void onAzzeraFiltri() {
        if (txtCercaDocente != null) {
            txtCercaDocente.clear();
        }
        caricaDocenti();
    }

    /**
     * @brief Reagisce alla digitazione nella casella di ricerca filtrando i
     * docenti.
     *
     * @param[in] event Evento di tastiera generato dal campo di ricerca.
     */
    @FXML
    private void onFiltraDocenti(KeyEvent event) {
        onFiltraDocenti();
    }

    /**
     * @brief Reagisce all'attivazione del pulsante di ricerca filtrando i
     * docenti.
     *
     * @param[in] event Evento d'azione generato dal controllo FXML.
     */
    @FXML
    private void onFiltraDocenti(ActionEvent event) {
        onFiltraDocenti();
    }

    /**
     * @brief Reagisce al click sul pulsante di azzeramento filtri.
     *
     * @param[in] event Evento d'azione generato dal controllo FXML.
     */
    @FXML
    private void onAzzeraFiltri(ActionEvent event) {
        onAzzeraFiltri();
    }

    /**
     * @brief Salva un nuovo docente o aggiorna quello attualmente selezionato
     * in tabella.
     *
     * @param[in] event Evento d'azione generato dal pulsante di salvataggio.
     */
    @FXML
    private void onSalvaDocente(ActionEvent event) {
        if (tblDocenti.getSelectionModel().getSelectedItem() != null) {
            onModificaDocente();
        } else {
            onInserisciDocente();
        }
    }

    /**
     * @brief Annulla la selezione corrente e riporta il form in modalità nuovo
     * docente.
     *
     * @param[in] event Evento d'azione generato dal pulsante annulla.
     */
    @FXML
    private void onAnnulla(ActionEvent event) {
        tblDocenti.getSelectionModel().clearSelection();
        impostaModalitaNuovoDocente();
    }

    /**
     * @brief Reagisce al click sul pulsante di eliminazione del docente
     * selezionato.
     *
     * @param[in] event Evento d'azione generato dal pulsante elimina.
     */
    @FXML
    private void onEliminaDocente(ActionEvent event) {
        onEliminaDocente();
    }

    /**
     * @brief Popola i campi del form con i dati del docente selezionato e
     * blocca l'e-mail.
     *
     * @pre docente != null
     * @param[in] docente Docente selezionato nella tabella.
     */
    private void caricaDocenteNelForm(Docente docente) {
        if (lblTitoloForm != null) {
            lblTitoloForm.setText("Modifica Docente");
        }
        if (txtCognome != null) {
            txtCognome.setText(docente.getCognome());
        }
        if (txtNome != null) {
            txtNome.setText(docente.getNome());
        }
        if (txtEmail != null) {
            txtEmail.setText(docente.getEmail());
            txtEmail.setEditable(false);
            txtEmail.setDisable(true);
        }
        if (btnElimina != null) {
            btnElimina.setDisable(false);
        }
    }

    /**
     * @brief Ripristina il form per l'inserimento di un nuovo docente
     * abilitando il campo e-mail.
     */
    private void impostaModalitaNuovoDocente() {
        if (lblTitoloForm != null) {
            lblTitoloForm.setText("Nuovo Docente");
        }
        if (txtCognome != null) {
            txtCognome.clear();
        }
        if (txtNome != null) {
            txtNome.clear();
        }
        if (txtEmail != null) {
            txtEmail.clear();
            txtEmail.setEditable(true);
            txtEmail.setDisable(false);
        }
        if (btnElimina != null) {
            btnElimina.setDisable(true);
        }
    }

    /**
     * @brief Notifica il controller principale affinché aggiorni le viste
     * collegate se necessario.
     */
    private void notificaAggiornamentoDati() {
        if (mainController == null) {
            return;
        }
        String[] candidati = {"aggiornaSchede", "aggiornaViste", "aggiornaPrenotazioni", "ricaricaDati"};
        for (String nomeMetodo : candidati) {
            try {
                Method m = mainController.getClass().getMethod(nomeMetodo);
                m.invoke(mainController);
                return;
            } catch (ReflectiveOperationException ignored) {
            }
        }
    }

    /**
     * @brief Verifica che {@link DocenteService} sia stato inizializzato prima
     * di operare.
     *
     * @return true se il servizio è disponibile, false altrimenti.
     */
    private boolean verificaServizio() {
        if (docenteService == null) {
            mostraAvviso(Alert.AlertType.ERROR, "Errore", "Servizio docenti non disponibile.");
            return false;
        }
        return true;
    }

    /**
     * @brief Restituisce il testo ripulito dagli spazi esterni di un
     * {@link TextField}.
     *
     * @param[in] campo Campo di testo da leggere (può essere nullo).
     * @return Testo trimmato oppure stringa vuota se il campo o il suo testo
     * sono nulli.
     */
    private String testo(TextField campo) {
        return (campo != null && campo.getText() != null) ? campo.getText().trim() : "";
    }

    /**
     * @brief Restituisce la finestra padre della vista corrente per ancorare le
     * finestre di dialogo.
     *
     * @return Istanza di Window associata alla scena oppure null se non ancora
     * collegata.
     */
    private Window getWindow() {
        return (this.tblDocenti != null && this.tblDocenti.getScene() != null)
                ? this.tblDocenti.getScene().getWindow()
                : null;
    }

    /**
     * @brief Mostra una finestra di dialogo modale stilizzata all'utente.
     *
     * @pre tipo != null
     * @param[in] tipo Livello dell'avviso JavaFX.
     * @param[in] titolo Titolo della finestra di dialogo.
     * @param[in] messaggio Testo descrittivo da mostrare all'utente.
     */
    private void mostraAvviso(Alert.AlertType tipo, String titolo, String messaggio) {
        if (tipo == Alert.AlertType.ERROR || tipo == Alert.AlertType.WARNING) {
            MainController.mostraErrore(getWindow(), titolo, messaggio);
        } else {
            MainController.mostraInfo(getWindow(), titolo, messaggio);
        }
    }
}
