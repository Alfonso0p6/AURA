package it.unisa.diem.aura.controller;

import it.unisa.diem.aura.model.Aula;
import it.unisa.diem.aura.service.AulaService;
import it.unisa.diem.aura.service.PrenotazioneService;
import javafx.collections.ObservableList;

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
public class AuleController {

    private MainController mainController;           ///< Riferimento al controller principale per il coordinamento tra schede.
    private AulaService aulaService;                 ///< Servizio applicativo per la gestione e la ricerca delle aule.
    private PrenotazioneService prenotazioneService; ///< Servizio applicativo interrogato per verificare le prenotazioni associate.
    private ObservableList<Aula> auleOsservabili;    ///< Lista osservabile collegata alla TableView della vista Aule.

    /**
     * @brief Imposta il riferimento al controller principale dell'applicazione.
     *
     * @pre mainController != null
     * @param[in] mainController Istanza di MainController che coordina le schede della finestra.
     */
    public void setMainController(MainController mainController) { ... }

    /**
     * @brief Carica l'elenco completo delle aule dal servizio e aggiorna la TableView.
     *
     * @post auleOsservabili contiene tutte le aule presenti nell'archivio.
     */
    public void caricaAule() { ... }

    /**
     * @brief Gestisce l'evento di inserimento di una nuova aula dal form laterale.
     *
     * Legge i valori dai campi di input, costruisce l'oggetto Aula, invoca
     * AulaService.aggiungiAula() e traduce eventuali DominioException in
     * messaggi di errore visivi per l'operatore.
     */
    public void onInserisciAula() { ... }

    /**
     * @brief Gestisce l'evento di modifica dei dati dell'aula selezionata.
     *
     * Acquisisce i campi aggiornati dal pannello dettagli, invoca
     * AulaService.modificaAula() e aggiorna la tabella o mostra un avviso
     * in caso di errore di validazione, entità non trovata o errore di I/O.
     */
    public void onModificaAula() { ... }

    /**
     * @brief Gestisce l'evento di eliminazione dell'aula selezionata nella tabella.
     *
     * Verifica preventivamente tramite PrenotazioneService.getPrenotazioniFiltrate()
     * la presenza di prenotazioni collegate; se presenti, richiede conferma
     * esplicita dell'eliminazione a cascata tramite finestra di dialogo prima di
     * invocare AulaService.cancellaAula().
     */
    public void onEliminaAula() { ... }

    /**
     * @brief Filtra le aule visualizzate nella tabella in base ai criteri inseriti nella barra di ricerca.
     *
     * Legge nome, codice e capienza minima dai campi filtro e aggiorna
     * auleOsservabili con i risultati restituiti da AulaService.cercaAule().
     */
    public void onFiltraAule() { ... }

    /**
     * @brief Ripulisce tutti i campi della barra dei filtri e ripristina l'elenco completo delle aule.
     */
    public void onAzzeraFiltri() { ... }

    /**
     * @brief Avvia la ricerca delle aule disponibili in una data e fascia oraria specificate.
     *
     * Interroga PrenotazioneService per individuare le aule libere e consente
     * all'operatore di avviare rapidamente una prenotazione passando i parametri
     * a MainController.avviaPrenotazioneDaDisponibilita().
     */
    public void onCercaDisponibilita() { ... }
}
