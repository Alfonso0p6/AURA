## File: C:\Users\anton\Documents\Gruppo9IngegneriaDelSoftware\AURA\src\main\java\it\unisa\diem\aura\app\MainApp.java\
\\\java
/** 
 * @mainpage Documentazione AURA
 * 
 * *AURA* Ã¨ un'applicazione desktop sviluppata per la gestione delle aule,
 * dei docenti e delle relative prenotazioni presso il DIEM (UniversitÃ  degli Studi di Salerno).
 *
 * @section features FunzionalitÃ  principali
 * - Gestione anagrafica di aule e docenti
 * - Pianificazione e controllo automatico dei conflitti di prenotazione
 * - Persistenza locale dei dati su archivio
 */

package it.unisa.diem.aura.app;

import it.unisa.diem.aura.controller.MainController;
import it.unisa.diem.aura.exceptions.PersistenzaException;
import it.unisa.diem.aura.model.ArchivioDati;
import it.unisa.diem.aura.persistence.AppPaths;
import it.unisa.diem.aura.persistence.ArchivioRepository;
import it.unisa.diem.aura.persistence.FileArchivioRepository;
import it.unisa.diem.aura.persistence.InstanceLockManager;
import it.unisa.diem.aura.service.AulaService;
import it.unisa.diem.aura.service.DocenteService;
import it.unisa.diem.aura.service.GestoreConflitti;
import it.unisa.diem.aura.service.PrenotazioneService;
import it.unisa.diem.aura.service.ValidatoreDominio;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

/**
 * @class MainApp
 * @brief Punto di ingresso principale dell'applicazione desktop JavaFX A.U.R.A.
 *
 * Coordina il ciclo di vita dell'applicazione (start e stop): verifica l'unicitÃ 
 * dell'istanza tramite SingleInstanceGuard, carica l'archivio iniziale mediante
 * ArchivioRepository, istanzia i servizi applicativi e inizializza l'interfaccia grafica.
 */
public class MainApp extends Application {

    private SingleInstanceGuard singleInstanceGuard; ///< Guardia per garantire l'esecuzione di una singola istanza.
    private ArchivioRepository repo;                 ///< Repository per il caricamento e la persistenza dell'archivio.
    private ArchivioDati archivio;                   ///< Istanza condivisa dell'archivio dati in memoria.
    private MainController mainController;           ///< Controller coordinatore della vista principale a schede.

    private static final String MAIN_VIEW_FXML="it/unisa/diem/aura/view/mainView.fxml";
    private static final String APP_TITLE="A.U.R.A - Aula University Reservation Application";
    /**
     * @brief Inizializza e avvia il palco principale dell'applicazione JavaFX.
     *
     * @pre primaryStage != null
     * @param[in] primaryStage Finestra principale fornita dal runtime JavaFX.
     */
    @Override
    public void start(Stage primaryStage) {
        if(primaryStage == null){
            throw new IllegalArgumentException("Lo stage principale non puÃ² essere nullo!");
        }
        
        try{
            InstanceLockManager lockManager= new InstanceLockManager(AppPaths.getLockFilePath());
            this.singleInstanceGuard = new SingleInstanceGuard(lockManager);
            this.singleInstanceGuard.verificaEAcquisisci();
            
            this.repo= new FileArchivioRepository(AppPaths.getArchivioDirectory());
            this.archivio=this.repo.caricaArchivio();
            this.archivio=this.repo.caricaArchivio();
            
            ValidatoreDominio validatore=new ValidatoreDominio();
            GestoreConflitti gestoreConflitti= new GestoreConflitti();
            
            AulaService aulaService=new AulaService(this.archivio, this.repo, validatore);
            DocenteService docenteService= new DocenteService(this.archivio,this.repo,validatore);
            PrenotazioneService prenotazioneService= new PrenotazioneService(this.archivio,this.repo,
            validatore, gestoreConflitti);
            
            FXMLLoader loader= new FXMLLoader(getClass().getResource(MAIN_VIEW_FXML));
            Parent root=loader.load();
            
            this.mainController=loader.getController();
            this.mainController.getAulaController().setServices(aulaService, prenotazioneService);
            this.mainController.getDocenteController().setServices(docenteService, prenotazioneService);
            this.mainController.getPrenotazioneController().setServices(prenotazioneService, aulaService, docenteService);
            this.mainController.inizializzaSchede();
            
            Scene scene=new Scene(root);
            primaryStage.setTitle(APP_TITLE);
            primaryStage.setScene(scene);
            primaryStage.show();
        }catch(PersistenzaException e){
            mostraErroreAvvio("Errore di avvio", e.getMessage());
            Platform.exit();
        } catch(Exception e){
            mostraErroreAvvio("Errore imprevisto", "Impossibile avviare l'applicazione: "+e.getMessage());
            Platform.exit();
        }
    }

    /**
     * @brief Esegue le operazioni di pulizia alla chiusura dell'applicazione.
     *
     * Rilascia il lock esclusivo acquisito all'avvio tramite SingleInstanceGuard.
     */
    @Override
    public void stop() {
        if(this.singleInstanceGuard != null){
            this.singleInstanceGuard.rilascia();
        }
    }

    /**
     * @brief Punto di ingresso standard della JVM.
     *
     * @param[in] args Argomenti passati da riga di comando.
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * @brief Visualizza una finestra di dialogo modale per errori bloccanti in fase di avvio.
     *
     * @pre titolo != null && messaggio != null
     * @param[in] titolo    Titolo della finestra di segnalazione errore.
     * @param[in] messaggio Descrizione dettagliata del problema riscontrato.
     */
    private void mostraErroreAvvio(String titolo, String messaggio) {  
        Alert alert= new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }
}
\\\\

## File: C:\Users\anton\Documents\Gruppo9IngegneriaDelSoftware\AURA\src\main\java\it\unisa\diem\aura\app\SingleInstanceGuard.java\
\\\java
package it.unisa.diem.aura.app;

import it.unisa.diem.aura.exceptions.PersistenzaException;
import it.unisa.diem.aura.persistence.InstanceLockManager;

/**
 * @class SingleInstanceGuard
 * @brief Guardia di avvio per garantire l'esecuzione di una singola istanza applicativa.
 *
 * Incapsula la verifica preventiva all'avvio tramite InstanceLockManager,
 * impedendo l'esecuzione parallela di piÃ¹ processi sullo stesso archivio utente.
 */
public class SingleInstanceGuard {

    private final InstanceLockManager lockManager; ///< Gestore sottostante del file di lock.

    /**
     * @brief Costruttore parametrico di SingleInstanceGuard.
     *
     * @pre lockManager != null
     *
     * @param[in] lockManager Istanza di InstanceLockManager da utilizzare per il controllo.
     */
    public SingleInstanceGuard(InstanceLockManager lockManager) { 
        if(lockManager == null){
            throw new IllegalArgumentException("il gestore del lock non puÃ² essere nullo!");
        }
        this.lockManager = lockManager;
    }

    /**
     * @brief Verifica l'assenza di altre istanze attive e acquisisce il lock esclusivo.
     *
     * @throws PersistenzaException Se un'altra istanza dell'applicazione Ã¨ giÃ  in esecuzione
     * o se non Ã¨ possibile acquisire il lock.
     */
    public void verificaEAcquisisci() {
        boolean acquisito= this.lockManager.acquisisciLock();
        if(!acquisito){
            throw new PersistenzaException( "Un'altra istanza di A.U.R.A. Ã¨ giÃ  in esecuzione sullo stesso archivio.");
        }
    }

    /**
     * @brief Rilascia il lock di istanza singola al termine dell'esecuzione.
     */
    public void rilascia() {
        this.lockManager.rilasciaLock();
    }
}
\\\\

## File: C:\Users\anton\Documents\Gruppo9IngegneriaDelSoftware\AURA\src\main\java\it\unisa\diem\aura\controller\AulaController.java\
\\\java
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
 * la conferma di eliminazione e la verifica della disponibilitÃ  oraria.
 *
 * @see MainController
 * @see AulaService
 * @see PrenotazioneService
 */
public class AulaController {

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
    public void setMainController(MainController mainController) { }

    /**
     * @brief Carica l'elenco completo delle aule dal servizio e aggiorna la TableView.
     *
     * @post auleOsservabili contiene tutte le aule presenti nell'archivio.
     */
    public void caricaAule() { }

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
     * in caso di errore di validazione, entitÃ  non trovata o errore di I/O.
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
\\\\

## File: C:\Users\anton\Documents\Gruppo9IngegneriaDelSoftware\AURA\src\main\java\it\unisa\diem\aura\controller\DocenteController.java\
\\\java
package it.unisa.diem.aura.controller;

import it.unisa.diem.aura.model.Docente;
import it.unisa.diem.aura.service.DocenteService;
import it.unisa.diem.aura.service.PrenotazioneService;
import javafx.collections.ObservableList;

/**
 * @class DocenteController
 * @brief Gestisce la logica di presentazione e l'interazione utente per la scheda Docenti.
 *
 * Intercetta gli eventi dell'operatore della segreteria (ricerca, inserimento, modifica e cancellazione),
 * invoca i metodi di business di DocenteService, interroga PrenotazioneService per il conteggio
 * delle dipendenze a cascata e aggiorna i componenti grafici associati alla tabella.
 */
public class DocenteController {

    private MainController mainController;               ///< Riferimento al controller principale per il coordinamento tra schede.
    private DocenteService docenteService;               ///< Servizio di logica applicativa per i docenti.
    private PrenotazioneService prenotazioneService;     ///< Servizio interrogato per verificare le prenotazioni intestate al docente.
    private ObservableList<Docente> docentiOsservabili;  ///< Lista osservabile per il binding della TableView.

    /**
     * @brief Inizializza la vista e configura i binding JavaFX sui campi di input e ricerca.
     */
    public void initialize() { }

    /**
     * @brief Imposta il riferimento al controller principale dell'applicazione.
     *
     * @pre mainController != null
     * @param[in] mainController Istanza di MainController che coordina le schede della finestra.
     */
    public void setMainController(MainController mainController) { }

    /**
     * @brief Imposta il riferimento al servizio prenotazioni per il controllo delle dipendenze a cascata.
     *
     * @pre prenotazioneService != null
     * @param[in] prenotazioneService Servizio applicativo delle prenotazioni.
     */
    public void setPrenotazioneService(PrenotazioneService prenotazioneService) { }

    /**
     * @brief Carica l'elenco dei docenti dal service e aggiorna la vista.
     */
    public void caricaDocenti() { }

    /**
     * @brief Gestisce l'inserimento di un nuovo docente.
     */
    public void onInserisciDocente() { }

    /**
     * @brief Gestisce la modifica dei dati di un docente esistente.
     * @pre Un docente deve essere selezionato.
     */
    public void onModificaDocente() { }

    /**
     * @brief Gestisce l'eliminazione del docente selezionato, richiedendo conferma a cascata se ha prenotazioni associate.
     * @pre Un docente deve essere selezionato.
     */
    public void onEliminaDocente() { }

    /**
     * @brief Filtra l'elenco dei docenti in base ai parametri di ricerca immessi.
     */
    public void onFiltraDocenti() { }

    /**
     * @brief Pulisce i filtri di ricerca e ripristina la visualizzazione completa.
     */
    public void onAzzeraFiltri() { }
}
\\\\

## File: C:\Users\anton\Documents\Gruppo9IngegneriaDelSoftware\AURA\src\main\java\it\unisa\diem\aura\controller\MainController.java\
\\\java
package it.unisa.diem.aura.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;

/**
 * @class MainController
 * @brief Controller coordinatore della finestra principale a schede dell'applicazione.
 *
 * Orchestra l'interazione tra le tre aree funzionali (Aule, Docenti, Prenotazioni)
 * delegando le operazioni ai rispettivi sub-controller e gestendo i flussi
 * trasversali tra schede (es. prenotazione rapida da ricerca disponibilitÃ ).
 */
public class MainController {
    
    private static final String STYLE_TAB_ACTIVE = "tab-button-active";
    
    @FXML
    private Button btnPrenotazioni; ///< Pulsante di navigazione verso la scheda Prenotazioni.
    
    @FXML
    private Button btnAule; ///< Pulsante di navigazione verso la scheda Aule.
    
    @FXML
    private Button btnDocenti; ///< Pulsante di navigazione verso la scheda Docenti.
    
    @FXML
    private Parent prenotazione; ///< Nodo radice della sotto-vista Prenotazioni.
    
    @FXML
    private Parent aula; ///< Nodo radice della sotto-vista Aule.
    
    @FXML
    private Parent docente; ///< Nodo radice della sotto-vista Docenti.
    
    @FXML
    private AulaController aulaController;                 ///< Sub-controller dedicato alla scheda Aule.
    
    @FXML
    private DocenteController docenteController;           ///< Sub-controller dedicato alla scheda Docenti.
    
    @FXML
    private PrenotazioneController prenotazioneController; ///< Sub-controller dedicato alla scheda Prenotazioni.

    
    /**
     * @brief Restituisce il sub-controller della scheda aule.
     * @return istanza di AulaController.
     */
    public AulaController getAulaController(){
        return this.aulaController;
    }
    
    /**
     * @brief Restituisce il sub-controller della scheda docenti.
     * @return istanza di DocenteController.
     */
    public DocenteController getDocenteController(){
        return this.docenteController;
    }
    
    /**
     * @brief Restituisce il sub-controller della scheda prenotazioni.
     * @return istanza di PrenotazioneController.
     */
    public PrenotazioneController getPrenotazioneController(){
        return this.prenotazioneController;
    }
    
    /**
     * @brief Inizializza i sub-controller delle singole schede e ne configura i collegamenti.
     *
     * @post auleController != null && docenteController != null && prenotazioneController != null
     */
    public void inizializzaSchede() {
        if(this.aulaController == null || this.docenteController == null || this.prenotazioneController == null){
                throw new IllegalStateException("I sub-controller FXML non sono stati inseriti correttamente!");
        }
        
        this.aulaController.setMainController(this);
        this.docenteController.setMainController(this);
        this.prenotazioneController.setMainController(this);
        
        attivaScheda(this.btnPrenotazioni, this.prenotazione);
        onCambioScheda();
    }

    /**
     * @brief Gestisce l'evento di cambio scheda nella vista principale.
     *
     * Sincronizza e aggiorna i dati visualizzati nella scheda appena selezionata.
     */
    @FXML
    public void onCambioScheda() {
        if(this.prenotazione != null && this.prenotazione.isVisible() && this.prenotazioneController != null){
            this.prenotazioneController.caricaPrenotazioni();
        }else if (this.aula != null && this.aula.isVisible() && this.aulaController != null){
            this.aulaController.caricaAule();
        } else if (this.docente != null && this.docente.isVisible() && this.docenteController != null){
            this.docenteController.caricaDocenti();
        }
    }

    /**
     * @brief Intercetta il clic sui pulsanti della barra superiore e attiva la scheda corrispondente.
     * 
     * @param[in] event l'evento generato dall'interazione con un pulsante di navigazione.
     */
    private void handleSelezioneScheda(ActionEvent event){
        if(event == null){
            return;
        }
        
        Object sorgente=event.getSource();
        if(sorgente == this.btnPrenotazioni){
            attivaScheda(this.btnPrenotazioni, this.prenotazione);
        }else if(sorgente == this.btnAule){
            attivaScheda(this.btnAule, this.aula);
        } else if(sorgente == this.btnDocenti){
            attivaScheda(this.btnDocenti,this.docente);
        }
        onCambioScheda();
    }
    
    
    /**
     * @brief Aggiorna la visibilitÃ  delle sotto-viste.
     * 
     * @param[in] pulsanteAttivo    Pulsante corrispondente alla scheda selezionata.
     * @param[in] vistaAttiva       Nodo radice della sotto-vista da rendere visibile.
     */
    private void attivaScheda(Button pulsanteAttivo, Parent vistaAttiva){
        if(this.prenotazione != null){
            this.prenotazione.setVisible(vistaAttiva == this.prenotazione);
        }
        if(this.aula != null){
            this.aula.setVisible(vistaAttiva == this.aula);
        }
        if(this.docente != null){
            this.docente.setVisible(vistaAttiva == this.docente);
        }
        
        aggiornaStilePulsante(this.btnPrenotazioni, pulsanteAttivo == this.btnPrenotazioni);
        aggiornaStilePulsante(this.btnAule, pulsanteAttivo == this.btnAule);
        aggiornaStilePulsante(this.btnDocenti, pulsanteAttivo == this.btnDocenti);
    }
    
    /**
     * @brief Aggiunge o rimuove la classe CSS di evidenziazione su un pulsante di navigazione.
     * 
     * @param[in] pulsante  Pulsante della barra superiore da aggiornare.
     * @param[in] attivo    true se il pulsante corrisponde alla scheda attiva, false altrimenti.
     */
    private void aggiornaStilePulsante(Button pulsante, boolean attivo){
        if(pulsante == null){
            return;
        }
        pulsante.getStyleClass().remove(STYLE_TAB_ACTIVE);
        if (attivo){
            pulsante.getStyleClass().add(STYLE_TAB_ACTIVE);
        }
    }
}
\\\\

## File: C:\Users\anton\Documents\Gruppo9IngegneriaDelSoftware\AURA\src\main\java\it\unisa\diem\aura\controller\PrenotazioneController.java\
\\\java
package it.unisa.diem.aura.controller;

import it.unisa.diem.aura.model.Prenotazione;
import it.unisa.diem.aura.service.AulaService;
import it.unisa.diem.aura.service.DocenteService;
import it.unisa.diem.aura.service.PrenotazioneService;
import javafx.collections.ObservableList;

/**
 * @class PrenotazioneController
 * @brief Controller della vista dedicata alla gestione delle prenotazioni.
 *
 * Media tra l'interfaccia grafica (PrenotazioniView.fxml) e lo strato dei servizi applicativi,
 * gestendo i binding in tempo reale sui campi del form e le operazioni di inserimento,
 * modifica, cancellazione e filtro per prenotazioni singole e ricorrenti.
 */
public class PrenotazioneController {

    private MainController mainController;                       ///< Riferimento al controller principale per il coordinamento tra schede.
    private PrenotazioneService prenotazioneService;             ///< Servizio applicativo per la gestione delle prenotazioni.
    private AulaService aulaService;                             ///< Servizio applicativo per il recupero delle aule disponibili.
    private DocenteService docenteService;                       ///< Servizio applicativo per il recupero dei docenti registrati.
    private ObservableList<Prenotazione> prenotazioniOsservabili; ///< Lista osservabile delle prenotazioni visualizzate nella TableView.

    /**
     * @brief Inizializza la vista e configura i binding JavaFX per la verifica in tempo reale dei vincoli e dei conflitti.
     */
    public void initialize() { }

    /**
     * @brief Imposta il riferimento al controller principale dell'applicazione.
     *
     * @pre mainController != null
     * @param[in] mainController Istanza di MainController che coordina le schede della finestra.
     */
    public void setMainController(MainController mainController) { }

    /**
     * @brief Carica e aggiorna l'elenco delle prenotazioni nella vista.
     *
     * @pre prenotazioneService != null && prenotazioniOsservabili != null
     */
    public void caricaPrenotazioni() { }

    /**
     * @brief Gestisce l'inserimento di una nuova prenotazione singola o ricorrente.
     *
     * @pre prenotazioneService != null
     */
    public void onInserisciPrenotazione() { }

    /**
     * @brief Gestisce la modifica della sola occorrenza selezionata di una prenotazione.
     *
     * @pre prenotazioneService != null
     */
    public void onModificaPrenotazioneSingola() { }

    /**
     * @brief Gestisce la modifica dell'occorrenza selezionata e di tutte le occorrenze future della serie.
     *
     * @pre prenotazioneService != null
     */
    public void onModificaPrenotazioniFuture() { }

    /**
     * @brief Gestisce la cancellazione di una prenotazione singola o della sola occorrenza selezionata.
     *
     * @pre prenotazioneService != null
     */
    public void onEliminaPrenotazioneSingola() { }

    /**
     * @brief Gestisce la cancellazione dell'occorrenza selezionata e di tutte le occorrenze future della serie.
     *
     * @pre prenotazioneService != null
     */
    public void onEliminaPrenotazioniFuture() { }

    /**
     * @brief Filtra le prenotazioni visualizzate in base ai criteri selezionati.
     *
     * @pre prenotazioneService != null && prenotazioniOsservabili != null
     */
    public void onFiltraPrenotazioni() { }

    /**
     * @brief Ripristina i filtri di ricerca e visualizza tutte le prenotazioni.
     *
     * @pre prenotazioneService != null && prenotazioniOsservabili != null
     */
    public void onAzzeraFiltri() { }
}
\\\\

## File: C:\Users\anton\Documents\Gruppo9IngegneriaDelSoftware\AURA\src\main\java\it\unisa\diem\aura\exceptions\ConflittoPrenotazioneException.java\
\\\java
package it.unisa.diem.aura.exceptions;
/**
 * @class ConflittoPrenotazioneException
 * @brief Eccezione sollevata in caso di sovrapposizione temporale tra prenotazioni.
 * 
 * Estende DominioException per segnalare che l'inserimento o la modifica di una prenotazione
 * genera un conflitto di orario su un'aula giÃ  occupata nella medesima fascia temporale.
 * 
 */
public class ConflittoPrenotazioneException extends DominioException {
    /**
     * @brief Costruttore dell'eccezione ConflittoPrenotazioneException.
     * 
     * Inizializza una nuova istanza dell'eccezione propagando alla superclasse DominioException
     * il messaggio descrittivo del conflitto rilevato.
     * 
     * @pre message != null && !message.trim().isEmpty()
     * @post getMessage().equals(message)
     * 
     * @param[in] message Messaggio che specifica i dettagli del conflitto.
     */
    public ConflittoPrenotazioneException(String message){
        super(message);
    }
}
\\\\

## File: C:\Users\anton\Documents\Gruppo9IngegneriaDelSoftware\AURA\src\main\java\it\unisa\diem\aura\exceptions\DominioException.java\
\\\java
package it.unisa.diem.aura.exceptions;

/**
 * @class DominioException
 * @brief Eccezione base non controllata per gli errori della logica di dominio.
 * 
 * Funge da radice della gerarchia delle eccezioni applicative, raggruppando errori di validazione,
 * conflitti di prenotazione, entitÃ  non trovate e problemi di persistenza.
 */
public class DominioException extends RuntimeException{
    /**
     * @brief Costruttore di DominioException con messaggio descrittivo.
     * 
     * @pre message != null && !message.trim().isEmpty()
     * @post getMessage().equals(message)
     * 
     * @param[in] message Messaggio descrittivo dell'errore verificatosi.
     */
    public DominioException(String message){ 
        super(message);
    }
    
    /**
     * @brief Costruttore di DominioException con messaggio descrittivo e causa originale.
     * 
     * @pre message!=null && !message.trim().isEmpty()
     * @post getMessage().equals(message) && getCause() == cause
     * 
     * @param[in] message   Descrizione dell'errore di dominio verificatosi.
     * @param[in] cause     Eccezione originale che ha provocato il fallimento.
     */
    public DominioException(String message, Throwable cause){
        super(message, cause);
    }
}
\\\\

## File: C:\Users\anton\Documents\Gruppo9IngegneriaDelSoftware\AURA\src\main\java\it\unisa\diem\aura\exceptions\EntitaNonTrovataException.java\
\\\java
package it.unisa.diem.aura.exceptions;

/**
 * @class EntitaNonTrovataException
 * @brief Eccezione unchecked sollevata quando un'entitÃ  ricercata non esiste in archivio.
 *
 * Estende DominioException per segnalare l'assenza di un'aula, un docente o una
 * prenotazione individuati tramite il rispettivo identificativo univoco.
 */
public class EntitaNonTrovataException extends DominioException {

    /**
     * @brief Costruttore con messaggio descrittivo dell'entitÃ  mancante.
     *
     * @pre message != null && !message.trim().isEmpty()
     * @post getMessage().equals(message)
     *
     * @param[in] message Descrizione dell'entitÃ  non trovata e del relativo identificativo.
     */
    public EntitaNonTrovataException(String message) {
        super(message);
    }
}
\\\\

## File: C:\Users\anton\Documents\Gruppo9IngegneriaDelSoftware\AURA\src\main\java\it\unisa\diem\aura\exceptions\PersistenzaException.java\
\\\java
package it.unisa.diem.aura.exceptions;

/**
 * @class PersistenzaException
 * @brief Eccezione unchecked sollevata in caso di errori durante le operazioni di persistenza o I/O.
 *
 * Estende DominioException per segnalare fallimenti nella lettura, scrittura,
 * deserializzazione o acquisizione del lock esclusivo sui file dell'archivio locale.
 */
public class PersistenzaException extends DominioException {

    /**
     * @brief Costruttore con messaggio descrittivo dell'errore.
     *
     * @pre message != null && !message.trim().isEmpty()
     * @post getMessage().equals(message)
     *
     * @param[in] message Descrizione dettagliata dell'errore di persistenza.
     */
    public PersistenzaException(String message) {
        super(message);
    }

    /**
     * @brief Costruttore con messaggio descrittivo ed eccezione originaria.
     *
     * @pre message != null && !message.trim().isEmpty()
     * @post getMessage().equals(message)
     * @post getCause() == cause
     *
     * @param[in] message Descrizione dettagliata dell'errore di persistenza.
     * @param[in] cause   Eccezione sottostante che ha provocato il fallimento di I/O.
     */
    public PersistenzaException(String message, Throwable cause) {
        super(message,cause);
    }
}
\\\\

## File: C:\Users\anton\Documents\Gruppo9IngegneriaDelSoftware\AURA\src\main\java\it\unisa\diem\aura\exceptions\ValidazioneException.java\
\\\java
package it.unisa.diem.aura.exceptions;

/**
 * @class ValidazioneException
 * @brief Eccezione unchecked sollevata quando un'entitÃ  o un input viola i vincoli formali o di dominio.
 *
 * Estende DominioException. Viene lanciata dai componenti di validazione e dai servizi applicativi
 * in presenza di campi obbligatori mancanti, formati errati, valori numerici
 * fuori intervallo o identificativi duplicati.
 *
 * @see DominioException
 * @see it.unisa.diem.aura.service.ValidatoreDominio
 */
public class ValidazioneException extends DominioException {

    /**
     * @brief Costruisce una nuova ValidazioneException con il messaggio di errore specificato.
     *
     * @pre message != null && !message.trim().isEmpty()
     * 
     * @param[in] message Descrizione dettagliata del vincolo di validazione violato, 
     *                    destinata al feedback visivo verso l'operatore.
     */
    public ValidazioneException(String message) {
        super(message);
    }
}
\\\\

## File: C:\Users\anton\Documents\Gruppo9IngegneriaDelSoftware\AURA\src\main\java\it\unisa\diem\aura\model\ArchivioDati.java\
\\\java
package it.unisa.diem.aura.model;

import it.unisa.diem.aura.exceptions.DominioException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @class ArchivioDati
 * @brief Contenitore aggregato dei dati dell'applicazione gestiti in memoria.
 *
 * Incapsula le collezioni di aule, docenti e prenotazioni del dominio universitario.
 * Espone i metodi di accesso, manipolazione e compensazione (rollback) delle collezioni
 * oltre ai controlli di integritÃ  sui dati.
 *
 * @invariant aule != null
 * @invariant docenti != null
 * @invariant prenotazioni != null
 */
public class ArchivioDati {

    private Map<String, Aula> aule;             ///< Mappa delle aule censite, indicizzata per codice univoco normalizzato.
    private Map<String, Docente> docenti;       ///< Mappa dei docenti censiti, indicizzata per indirizzo e-mail normalizzato.
    private List<Prenotazione> prenotazioni;    ///< Lista delle prenotazioni registrate nell'archivio.

    /**
     * @brief Costruttore di default di ArchivioDati.
     *
     * Inizializza un nuovo archivio vuoto istanziando le collezioni interne
     * per aule, docenti e prenotazioni.
     *
     * @post getAule() != null && getAule().isEmpty()
     * @post getDocenti() != null && getDocenti().isEmpty()
     * @post getPrenotazioni() != null && getPrenotazioni().isEmpty()
     */
    public ArchivioDati() {
        this.aule = new HashMap<>();
        this.docenti = new HashMap<>();
        this.prenotazioni = new ArrayList<>();
    }

    /**
     * @brief Restituisce la mappa delle aule censite in archivio.
     * @return Mappa associativa tra codice aula normalizzato e oggetto Aula.
     */
    public Map<String, Aula> getAule() {
        return this.aule;
    }

    /**
     * @brief Restituisce la mappa dei docenti censiti in archivio.
     * @return Mappa associativa tra e-mail normalizzata e oggetto Docente.
     */
    public Map<String, Docente> getDocenti() {
        return this.docenti;
    }

    /**
     * @brief Restituisce la lista delle prenotazioni registrate in archivio.
     * @return Lista contenente gli oggetti Prenotazione.
     */
    public List<Prenotazione> getPrenotazioni() {
        return this.prenotazioni;
    }

    /**
     * @brief Sostituisce l'intera collezione delle prenotazioni in archivio.
     *
     * @pre prenotazioni != null
     * @post getPrenotazioni() == prenotazioni
     *
     * @param[in] prenotazioni Nuova lista di prenotazioni da associare all'archivio.
     */
    public void setPrenotazioni(List<Prenotazione> prenotazioni) {
        this.prenotazioni = prenotazioni;
    }

    /**
     * @brief Aggiunge un'aula alla mappa dell'archivio.
     *
     * @pre aula != null
     *
     * @param[in] aula Oggetto Aula da inserire in archivio.
     */
    public void aggiungiAula(Aula aula) {
        this.aule.put(aula.getCodice(), aula);
    }

    /**
     * @brief Rimuove un'aula dall'archivio tramite il suo codice identificativo.
     *
     * @pre codice != null && !codice.trim().isEmpty()
     *
     * @param[in] codice Codice identificativo dell'aula da rimuovere.
     * @return L'oggetto Aula rimosso, oppure null se non presente.
     */
    public Aula rimuoviAula(String codice) {
        return this.aule.remove(codice);
    }

    /**
     * @brief Aggiunge un docente alla mappa dell'archivio.
     *
     * @pre docente != null
     *
     * @param[in] docente Oggetto Docente da inserire in archivio.
     */
    public void aggiungiDocente(Docente docente) {
        this.docenti.put(docente.getEmail(), docente);
    }

    /**
     * @brief Rimuove un docente dall'archivio tramite il suo indirizzo e-mail.
     *
     * @pre email != null && !email.trim().isEmpty()
     *
     * @param[in] email Indirizzo e-mail del docente da rimuovere.
     * @return L'oggetto Docente rimosso, oppure null se non presente.
     */
    public Docente rimuoviDocente(String email) {
        return this.docenti.remove(email);
    }

    /**
     * @brief Aggiunge una lista di prenotazioni all'archivio.
     *
     * Utilizzato sia per l'inserimento di nuove serie sia per ripristinare
     * prenotazioni precedentemente rimosse in caso di errore di persistenza.
     *
     * @pre nuovePrenotazioni != null
     *
     * @param[in] nuovePrenotazioni Lista delle prenotazioni da aggiungere.
     */
    public void aggiungiPrenotazioni(List<Prenotazione> nuovePrenotazioni) { 
        this.prenotazioni.addAll(nuovePrenotazioni);
    }

    /**
     * @brief Rimuove dall'archivio tutte le prenotazioni contenute nella lista fornita.
     *
     * Utilizzato sia durante la modifica di una serie sia come azione compensativa
     * per annullare in memoria un inserimento non andato a buon fine su disco.
     *
     * @pre daRimuovere != null
     *
     * @param[in] daRimuovere Lista delle prenotazioni da eliminare dall'archivio.
     */
    public void rimuoviPrenotazioni(List<Prenotazione> daRimuovere) { 
        this.prenotazioni.removeAll(daRimuovere);
    }

    /**
     * @brief Rimuove e restituisce tutte le prenotazioni associate a una specifica aula.
     *
     * Utilizzato durante la cancellazione a cascata di un'aula; le prenotazioni
     * restituite possono essere reintegrate in caso di fallimento del salvataggio.
     *
     * @pre codiceAula != null && !codiceAula.trim().isEmpty()
     *
     * @param[in] codiceAula Codice identificativo dell'aula di cui rimuovere le prenotazioni.
     * @return Lista delle prenotazioni rimosse dall'archivio.
     */
    public List<Prenotazione> rimuoviPrenotazioniDiAula(String codiceAula) {
        List<Prenotazione> rimosse = new ArrayList<>();

        for (Prenotazione p : this.prenotazioni) {
            if (p.getAula().getCodice().equals(codiceAula)) {
                rimosse.add(p);
            }
        }
        this.prenotazioni.removeAll(rimosse);
        return rimosse;
    }

    /**
     * @brief Rimuove e restituisce tutte le prenotazioni intestate a uno specifico docente.
     *
     * Utilizzato durante la cancellazione a cascata di un docente; le prenotazioni
     * restituite possono essere reintegrate in caso di fallimento del salvataggio.
     *
     * @pre emailDocente != null && !emailDocente.trim().isEmpty()
     * @param[in] emailDocente Indirizzo e-mail del docente di cui rimuovere le prenotazioni.
     * @return Lista delle prenotazioni rimosse dall'archivio.
     */
    public List<Prenotazione> rimuoviPrenotazioniDiDocente(String emailDocente) {
        List<Prenotazione> rimosse = new ArrayList<>();

        for (Prenotazione p : this.prenotazioni) {
            if (p.getDocente().getEmail().equals(emailDocente)) {
                rimosse.add(p);
            }
        }
        this.prenotazioni.removeAll(rimosse);
        return rimosse;
    }

    /**
     * @brief Verifica la coerenza e l'integritÃ  dei dati contenuti nell'archivio.
     *
     * Controlla che tutte le prenotazioni facciano riferimento ad aule e docenti
     * effettivamente presenti nelle rispettive mappe dell'archivio.
     *
     * @throws DominioException Se vengono rilevate incongruenze o riferimenti orfani.
     */
    public void verificaIntegrita() throws DominioException { 
        for (Prenotazione p : this.prenotazioni) {
            String codiceAula = p.getAula().getCodice();
            if (!this.aule.containsKey(codiceAula)) {
                throw new DominioException("Aula non presente in archivio: " + codiceAula);
            }

            String emailDocente = p.getDocente().getEmail();
            if (!this.docenti.containsKey(emailDocente)) {
                throw new DominioException("Docente non presente in archivio: " + emailDocente);
            }
        }
    }

    /**
     * @brief Verifica l'uguaglianza logica tra due istanze di ArchivioDati.
     *
     * @param[in] o Oggetto da confrontare.
     * @return true se aule, docenti e prenotazioni coincidono, false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ArchivioDati that = (ArchivioDati) o;
        return Objects.equals(this.aule, that.aule)
                && Objects.equals(this.docenti, that.docenti)
                && Objects.equals(this.prenotazioni, that.prenotazioni);
    }

    /**
     * @brief Calcola il codice hash dell'archivio coerentemente con equals().
     * @return Valore hash calcolato sulle collezioni interne.
     */
    @Override
    public int hashCode() {
        return Objects.hash(this.aule, this.docenti, this.prenotazioni);
    }
}
\\\\

## File: C:\Users\anton\Documents\Gruppo9IngegneriaDelSoftware\AURA\src\main\java\it\unisa\diem\aura\model\Aula.java\
\\\java
package it.unisa.diem.aura.model;

import it.unisa.diem.aura.exceptions.ValidazioneException;
import it.unisa.diem.aura.service.ValidatoreDominio;
import java.util.Objects;

/**
 * @class Aula
 * @brief Modella un'aula universitaria gestita dall'applicazione.
 *
 * Incapsula lo stato di un'aula (codice univoco, nome, edificio, piano e capienza)
 * garantendo che il codice identificativo sia sempre normalizzato in caratteri
 * maiuscoli e privo di spazi superflui.
 *
 * @invariant codice != null && !codice.trim().isEmpty() && codice.equals(codice.trim().toUpperCase())
 * @invariant nome != null && !nome.trim().isEmpty()
 * @invariant edificio != null && !edificio.trim().isEmpty()
 * @invariant capienza > 0
 */
public class Aula {

    private String codice;   ///< Codice identificativo univoco dell'aula (normalizzato in maiuscolo).
    private String nome;     ///< Denominazione descrittiva dell'aula.
    private String edificio; ///< Edificio o plesso universitario in cui Ã¨ ubicata l'aula.
    private int piano;       ///< Numero del piano dell'edificio (puÃ² essere negativo per seminterrati).
    private int capienza;    ///< Numero massimo di posti disponibili nell'aula (strettamente positivo).

    /**
     * @brief Costruttore parametrico dell'entitÃ  Aula.
     *
     * Inizializza una nuova istanza di Aula applicando la normalizzazione
     * al codice identificativo fornito.
     *
     * @pre codice != null && !codice.trim().isEmpty()
     * @pre nome != null && !nome.trim().isEmpty()
     * @pre edificio != null && !edificio.trim().isEmpty()
     * @pre capienza > 0
     * @post getCodice().equals(normalizzaCodice(codice))
     *
     * @param[in] codice   Codice identificativo univoco dell'aula.
     * @param[in] nome     Nome o denominazione dell'aula.
     * @param[in] edificio Edificio in cui si trova l'aula.
     * @param[in] piano    Piano dell'edificio in cui si trova l'aula.
     * @param[in] capienza Capienza massima in numero di posti (deve essere > 0).
     *   
     * @throws ValidazioneException se uno o piÃ¹ vincoli di dominio non sono rispettati.
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza)throws ValidazioneException { 
        this.codice = (codice == null) ? null : codice.trim().toUpperCase();
        this.nome = (nome == null) ? null : nome.trim();
        this.edificio = (edificio == null) ? null : edificio.trim();
        this.piano = piano;
        this.capienza = capienza;
     }
    
    /**
     * @brief Normalizza il codice identificativo di un'aula.
     *
     * Rimuove gli eventuali spazi iniziali e finali e converte tutti i caratteri
     * in maiuscolo per garantire confronti coerenti e case-insensitive.
     * 
     * @pre codice != null && !codice.trim().isEmpty()
     * 
     * @param[in] codice Stringa rappresentante il codice da normalizzare.
     * @return Il codice normalizzato in maiuscolo senza spazi ai bordi.
     */
    public static String normalizzaCodice(String codice){ 
        if (codice == null || codice.trim().isEmpty()) {
            throw new IllegalArgumentException("Il codice da normalizzare non puÃ² essere nullo o vuoto.");
        }
        return codice.trim().toUpperCase();
    }

    /**
     * @brief Restituisce il codice identificativo univoco dell'aula.
     * @return Codice normalizzato in maiuscolo dell'aula.
     */
    public String getCodice() { 
        return this.codice;
    }

    /**
     * @brief Restituisce il nome dell'aula.
     * @return Nome dell'aula.
     */
    public String getNome() {
        return this.nome;
    }

    /**
     * @brief Aggiorna il nome dell'aula.
     * @pre nome != null && !nome.trim().isEmpty()
     * @param[in] nome Nuovo nome da assegnare all'aula.
     */
    public void setNome(String nome) { 
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Il nome dell'aula non puÃ² essere nullo o vuoto.");
        }
        this.nome = nome;
    }

    /**
     * @brief Restituisce l'edificio in cui Ã¨ situata l'aula.
     * @return Denominazione dell'edificio.
     */
    public String getEdificio() { 
        return this.edificio;
    }

    /**
     * @brief Aggiorna l'edificio in cui Ã¨ situata l'aula.
     * @pre edificio != null && !edificio.trim().isEmpty()
     * @param[in] edificio Nuovo edificio da assegnare all'aula.
     */
    public void setEdificio(String edificio) {
        this.edificio = edificio.trim();
    }

    /**
     * @brief Restituisce il piano dell'edificio in cui si trova l'aula.
     * @return Numero del piano.
     */
    public int getPiano() { 
        return this.piano;
    }

    /**
     * @brief Aggiorna il piano dell'edificio in cui si trova l'aula.
     * @param[in] piano Nuovo numero di piano.
     */
    public void setPiano(int piano) {
        this.piano = piano;
    }

    /**
     * @brief Restituisce la capienza massima dell'aula.
     * @return Numero massimo di posti disponibili.
     */
    public int getCapienza() { 
        return this.capienza;
    }

    /**
     * @brief Aggiorna la capienza massima dell'aula.
     * @pre capienza > 0
     * @param[in] capienza Nuova capienza massima (strettamente positiva).
     */
    public void setCapienza(int capienza) { 
        this.capienza = capienza;
    }

    /**
     * @brief Verifica l'uguaglianza logica tra due oggetti Aula.
     *
     * Due istanze di Aula sono considerate uguali se e solo se appartengono
     * alla stessa classe e possiedono lo stesso codice identificativo normalizzato.
     *
     * @param[in] o Oggetto da confrontare con l'istanza corrente.
     * @return true se gli oggetti rappresentano la stessa aula (stesso codice), false altrimenti.
     */
    @Override
    public boolean equals(Object o) { 
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Aula aula = (Aula) o;
        return Objects.equals(this.codice, aula.codice);
    }

    /**
     * @brief Calcola il codice hash dell'aula coerentemente con equals().
     * @return Valore hash calcolato a partire dal codice identificativo dell'aula.
     */
    @Override
    public int hashCode() { 
        return Objects.hashCode(codice);
    }

    /**
     * @brief Restituisce una rappresentazione testuale sintetica dell'aula.
     * @return Stringa descrittiva contenente codice, nome ed edificio dell'aula.
     */
    @Override
    public String toString() { 
        return codice + " - " + nome + " (" + edificio + ", piano " + piano + ", capienza " + capienza + ")";
    }
}
\\\\

## File: C:\Users\anton\Documents\Gruppo9IngegneriaDelSoftware\AURA\src\main\java\it\unisa\diem\aura\model\Docente.java\
\\\java
package it.unisa.diem.aura.model;

import it.unisa.diem.aura.exceptions.ValidazioneException; 
import it.unisa.diem.aura.service.ValidatoreDominio;
import java.util.Objects;

/**
 * @class Docente
 * @brief Modella un docente universitario gestito dall'applicazione.
 *
 * Incapsula lo stato di un docente (nome, cognome e indirizzo e-mail)
 * garantendo che l'indirizzo di posta elettronica sia sempre normalizzato
 * in caratteri minuscoli e privo di spazi superflui.
 *
 * @invariant nome != null && !nome.trim().isEmpty()
 * @invariant cognome != null && !cognome.trim().isEmpty()
 * @invariant email != null && !email.trim().isEmpty()
 */
public class Docente implements Comparable<Docente>{
    
    private String nome; ///< Nome del docente
    private String cognome; ///< Cognome
    private String email;   ///< Identificativo univoco (email istituzionale)
    
    /**
    * @brief Costruttore parametrico
    * 
    * Inizializza un nuovo oggetto della classe docente 
    *
    *@param[in] nome    Nome del docente.
    *@param[in] cognome Cognome del docente.
    *@param[in] email   Indirizzo e-mail istituzionale del docente.
    *@throws ValidazioneException se i parametri non rispettano le precondizioni.
    *
    */
    public Docente(String nome, String cognome, String email){
        new ValidatoreDominio().validaDocente(this); //anto dopo che hai implementato il costruttore cancella questo commento ma non la riga che ho scritto
    }
    /**
     * @brief Normalizza l'indirizzo e-mail rimuovendo gli spazi superflui e convertendolo in minuscolo.
     *
     * @param[in] email Indirizzo e-mail grezzo.
     * @return L'indirizzo e-mail normalizzato.
     */
    public static String normalizzaEmail(String email) {
        return null;
    }

    /**
     * @brief Restituisce il nome del docente.
     * @return Il nome del docente.
     */
    public String getNome(){
        return null;
    }

    /**
     * @brief Imposta o aggiorna il nome del docente.
     * @pre nome != null && !nome.trim().isEmpty()
     * @param[in] nome Nuovo nome del docente.
     */
    public void setNome(String nome) {}

    /**
     * @brief Restituisce il cognome del docente.
     * @return Il cognome del docente.
     */
    public String getCognome() {
        return null;
    }

    /**
     * @brief Imposta o aggiorna il cognome del docente.
     * @pre cognome != null && !cognome.trim().isEmpty()
     * @param[in] cognome Nuovo cognome del docente.
     */
    public void setCognome(String cognome){}

    /**
     * @brief Restituisce l'indirizzo e-mail del docente.
     * @return L'e-mail del docente.
     */
    public String getEmail(){
        return null;
    }

/**
     * @brief Comparatore per l'ordinamento naturale dei docenti.
     *
     * L'ordinamento viene effettuato in base al cognome in ordine alfabetico;
     * in caso di omonimia, il confronto avviene sul nome e, a paritÃ  di entrambi,
     * sull'indirizzo e-mail istituzionale.
     *
     * @pre other != null
     * @param[in] other Il docente da confrontare con l'istanza corrente.
     * @return Un valore negativo se questo docente precede l'altro, zero se uguali, positivo altrimenti.
     */
    @Override
    public int compareTo(Docente other) {
        return 0;
    }

    /**
     * @brief Verifica l'uguaglianza tra due docenti in base al loro identificativo univoco (e-mail).
     * @param[in] o Oggetto da confrontare.
     * @return true se i docenti corrispondono, false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        return false;
    }

    /**
     * @brief Restituisce il codice hash del docente basato sull'e-mail.
     * @return Valore hash dell'oggetto.
     */
    @Override
    public int hashCode() {
        return 0;
    }

    /**
     * @brief Restituisce una rappresentazione testuale del docente.
     * @return Stringa formattata con dati anagrafici e di contatto.
     */
    @Override
    public String toString() {
        return null;
    }
}
\\\\

## File: C:\Users\anton\Documents\Gruppo9IngegneriaDelSoftware\AURA\src\main\java\it\unisa\diem\aura\model\Prenotazione.java\
\\\java
package it.unisa.diem.aura.model;

import it.unisa.diem.aura.exceptions.ValidazioneException; 
import it.unisa.diem.aura.service.ValidatoreDominio;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;

/**
 * @class Prenotazione
 * @brief Rappresenta una prenotazione di un'aula per una specifica attivitÃ .
 *
 * Incapsula lo stato di una prenotazione (identificativo, eventuale serie ricorrente,
 * aula, docente, tipologia di attivitÃ , denominazione, data e fascia oraria) e
 * fornisce le operazioni per verificare lo stato temporale e le sovrapposizioni
 * con altri impegni.
 *
 * @invariant id != null && !id.trim().isEmpty()
 * @invariant idSerie == null || !idSerie.trim().isEmpty()
 * @invariant aula != null
 * @invariant docente != null
 * @invariant tipoAttivita != null
 * @invariant denominazione != null && !denominazione.trim().isEmpty()
 * @invariant data != null
 * @invariant oraInizio != null && oraFine != null && oraInizio.isBefore(oraFine)
 */
public class Prenotazione implements Comparable<Prenotazione>{
    private String id;                 ///< Identificativo univoco della prenotazione.
    private String idSerie;            ///< Identificativo della serie ricorrente (null se prenotazione singola).
    private Aula aula;                 ///< Aula universitaria oggetto della prenotazione.
    private Docente docente;           ///< Docente titolare dell'attivitÃ  prenotata.
    private TipoAttivita tipoAttivita; ///< Tipologia di attivitÃ  prevista (es. LEZIONE, ESAME).
    private String denominazione;      ///< Denominazione o descrizione sintetica dell'attivitÃ .
    private LocalDate data;            ///< Data in cui si svolge la prenotazione.
    private LocalTime oraInizio;       ///< Orario di inizio dell'occupazione dell'aula.
    private LocalTime oraFine;         ///< Orario di fine dell'occupazione dell'aula.
    
    /**
     * @brief Costruttore dell'entitÃ  Prenotazione.
     *
     * Inizializza una nuova istanza di Prenotazione associandola a un'aula,
     * a un docente e a uno specifico intervallo temporale.
     * 
     * @param[in] id Identificativo univoco della prenotazione.
     * @param[in] idSerie Identificativo della serie ricorrente, oppure null se
     *                    la prenotazione Ã¨ singola.
     * @param[in] aula L'aula oggetto della prenotazione.
     * @param[in] docente Il docente titolare della prenotazione.
     * @param[in] tipoAttivita La tipologia di attivitÃ  prevista.
     * @param[in] denominazione Il nome o la descrizione dell'attivitÃ .
     * @param[in] data La data in cui si svolge la prenotazione.
     * @param[in] oraInizio L'orario di inizio dell'occupazione.
     * @param[in] oraFine L'orario di fine dell'occupazione.
     * @pre
     * id != null && !id.trim().isEmpty()
     * @pre
     * aula != null && docente != null && tipoAttivita != null
     * @pre
     * denominazione != null && !denominazione.trim().isEmpty()
     * @pre
     * data != null && oraInizio != null && oraFine != null && oraInizio.isBefore(oraFine)
     * @post
     * Viene creata una prenotazione con tutti gli attributi inizializzati ai
     * rispettivi valori passati come parametro.
     */
    public Prenotazione(String id, String idSerie, Aula aula, Docente docente,
                        TipoAttivita tipoAttivita, String denominazione,
                        LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        this.id = id;
        this.idSerie = idSerie;
        this.aula = aula;
        this.docente = docente;
        this.tipoAttivita = tipoAttivita;
        this.denominazione = denominazione;
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
    }
    
    /**
     * @brief Restituisce l'id univoco della prenotazione.
     * @return La stringa identificativa della prenotazione.
     */
    public String getId() {
        return this.id;
    }

    /**
     * @brief Restituisce l'id della serie ricorrente a cui appartiene
     * la prenotazione.
     * @return L'identificativo della serie, oppure null se la prenotazione Ã¨ singola.
     */
    public String getIdSerie() {
        return this.idSerie;
    }
    
    /**
     * @brief Imposta l'identificativo della serie ricorrente associata alla
     * prenotazione.
     * @param[in] idSerie Il nuovo identificativo di serie, oppure null per
     * rendere la prenotazione singola.
     * @post
     * L'attributo idSerie Ã¨ aggiornato al valore specificato (vedi #isRicorrente e #isSingola)
     */
    public void setIdSerie(String idSerie) {
        this.idSerie = idSerie;
    }
    
    /**
     * @brief Restituisce l'aula associata alla prenotazione.
     * @return L'oggetto Aula prenotato.
     */
    public Aula getAula() {
        return this.aula;
    }
    
    /**
     * @brief Modifica l'aula associata alla prenotazione.
     * @param[in] aula La nuova aula da associare.
     * @pre
     * aula != null
     * @post
     * L'aula della prenotazione corrisponde al parametro aula.
     */
    public void setAula(Aula aula) {
        this.aula = aula;
    }
    
    /**
     * @brief Restituisce il docente titolare della prenotazione.
     * @return L'oggetto Docente associato.
     */
    public Docente getDocente() {
        return this.docente;
    }

    /**
     * @brief Modifica il docente titolare della prenotazione.
     * @param[in] docente Il nuovo docente da associare.
     * @pre
     * docente != null
     * @post
     * Il docente della prenotazione corrisponde al parametro docente.
     */
    public void setDocente(Docente docente) {
        this.docente = docente;
    }
    
    /**
     * @brief Restituisce il codice identificativo dell'aula prenotata.
     * @return Il codice dell'aula associata
     */
    public String getCodiceAula() {
        return this.aula.getCodice();
    }

    /**
     * @brief Restituisce l'indirizzo e-mail del docente titolare della prenotazione.
     * @return L'e-mail del docente associato
     */
    public String getEmailDocente() {
        return this.docente.getEmail();
    }

    /**
     * @brief Restituisce la tipologia di attivitÃ  della prenotazione.
     * @return Il valore dell'enumerazione TipoAttivita associato.
     */
    public TipoAttivita getTipoAttivita() {
        return this.tipoAttivita;
    }
    
    /**
     * @brief Modifica la tipologia di attivitÃ  della prenotazione.
     * @param[in] tipoAttivita La nuova tipologia di attivitÃ .
     * @pre
     * tipoAttivita != null
     * @post
     * La tipologia di attivitÃ  corrisponde al parametro tipoAttivita.
     */
    public void setTipoAttivita(TipoAttivita tipoAttivita) {
        this.tipoAttivita = tipoAttivita;
    }

    /**
     * @brief Restituisce la denominazione dell'attivitÃ  prenotata.
     * @return La stringa contenente la denominazione dell'attivitÃ .
     */
    public String getDenominazione() {
        return this.denominazione;
    }

    /**
     * @brief Modifica la denominazione dell'attivitÃ  prenotata.
     * @param[in] denominazione La nuova denominazione dell'attivitÃ .
     * @pre
     * denominazione != null && !denominazione.trim().isEmpty()
     * @post
     * La denominazione della prenotazione corrisponde al parametro denominazione.
     */
    public void setDenominazione(String denominazione) {
        this.denominazione = denominazione;
    }

    /**
     * @brief Restituisce la data della prenotazione.
     * @return L'oggetto LocalDate relativo al giorno prenotato.
     */
    public LocalDate getData() {
        return this.data;
    }

    /**
     * @brief Modifica la data della prenotazione.
     * @param[in] data La nuova data della prenotazione.
     * @pre
     * data != null
     * @post
     * La data della prenotazione corrisponde al parametro data.
     */
    public void setData(LocalDate data) {
        this.data = data;
    }
    
    /**
     * @brief Restituisce l'orario di inizio della prenotazione.
     * @return L'oggetto LocalTime corrispondente all'inizio dell'occupazione.
     */
    public LocalTime getOraInizio() {
        return this.oraInizio;
    }

    /**
     * @brief Modifica l'orario di inizio della prenotazione.
     * @param[in] oraInizio Il nuovo orario di inizio.
     * @pre
     * oraInizio != null && oraInizio.isBefore(oraFine)
     * @post
     * L'orario di inizio corrisponde al parametro oraInizio.
     */
    public void setOraInizio(LocalTime oraInizio) {
        this.oraInizio = oraInizio;
    }
    
    /**
     * @brief Restituisce l'orario di fine della prenotazione.
     * @return L'oggetto LocalTime corrispondente al termine dell'occupazione.
     */
    public LocalTime getOraFine() {
        return this.oraFine;
    }

    /**
     * @brief Modifica l'orario di fine della prenotazione.
     * @param[in] oraFine Il nuovo orario di fine.
     * @pre
     * oraFine != null && oraInizio.isBefore(oraFine)
     * @post
     * L'orario di fine corrisponde al parametro oraFine.
     */
    public void setOraFine(LocalTime oraFine) {
        this.oraFine = oraFine;
    }

    /**
     * @brief Verifica se la prenotazione fa parte di una serie ricorrente.
     * @return true se idSerie non Ã¨ nullo (e non vuoto), false altrimenti.
     */
    public boolean isRicorrente() {
        if (this.idSerie != null && !this.idSerie.trim().isEmpty()) {
            return true;
        } else {
            return false;
        }
    }
    
    /**
     * @brief Verifica se la prenotazione Ã¨ un evento singolo non ricorrente.
     * @return true se la prenotazione non appartiene ad alcuna serie (vedi #isRicorrente), false altrimenti.
     */
    public boolean isSingola() {
        return !isRicorrente();
    }

    /**
     * @brief Verifica se la prenotazione Ã¨ attualmente in corso rispetto all'istante temporale specificato.
     * @param[in] adesso Data e ora rispetto a cui verificare lo stato.
     * @pre
     * adesso != null
     * @return true se adesso ricade nella data della prenotazione e nella fascia [oraInizio, oraFine), false altrimenti.
     */
    public boolean isInCorso(LocalDateTime adesso) {
        LocalDateTime inizio = this.data.atTime(this.oraInizio);
        LocalDateTime fine = this.data.atTime(this.oraFine);

        return !adesso.isBefore(inizio) && adesso.isBefore(fine);
    }
    
    /**
     * @brief Verifica se la prenotazione Ã¨ giÃ  terminata rispetto all'istante temporale specificato.
     * @param[in] adesso Data e ora rispetto a cui verificare la conclusione.
     * @pre
     * adesso != null
     * @return true se l'istante di fine (data + oraFine) Ã¨ precedente o uguale ad adesso, false altrimenti.
     */
    public boolean isConclusa(LocalDateTime adesso) {
        LocalDateTime fine = this.data.atTime(this.oraFine);
        return !adesso.isBefore(fine);
    }

    /**
     * @brief Verifica se questa prenotazione si sovrappone temporalmente a un'altra prenotazione.
     * @param[in] altra L'altra prenotazione con cui verificare la sovrapposizione.
     * @pre
     * altra != null
     * @return true se le due prenotazioni si svolgono nella stessa data e le rispettive fasce orarie
     * si intersecano (vedi #sovrappone), false altrimenti.
     */
    public boolean siSovrapponeA(Prenotazione altra) {
        return this.sovrappone(altra.data, altra.oraInizio, altra.oraFine);
    }
    
    /**
     * @brief Verifica se la prenotazione si sovrappone all'intervallo
     * temporale specificato.
     * @param[in] data La data da confrontare.
     * @param[in] inizio L'orario di inizio dell'intervallo da verificare.
     * @param[in] fine L'orario di fine dell'intervallo da verificare.
     * @pre
     * data != null && inizio != null && fine != null && inizio.isBefore(fine)
     * @return true se la data coincide con quella della prenotazione e gli
     * intervalli [oraInizio, oraFine) e [inizio, fine) si sovrappongono, false altrimenti.
     */
    public boolean sovrappone(LocalDate data, LocalTime inizio, LocalTime fine) {
        return this.data.equals(data)
                && this.oraInizio.isBefore(fine)
                && this.oraFine.isAfter(inizio);
    }

/**
     * @brief Confronta questa prenotazione con un'altra secondo l'ordine cronologico deterministico.
     *
     * L'ordinamento avviene per data e ora di inizio crescenti e, a paritÃ ,
     * per codice identificativo dell'aula e identificativo univoco della prenotazione.
     *
     * @pre altra != null
     * @param[in] altra La prenotazione da confrontare.
     * @return Un intero negativo, zero o positivo se questa prenotazione Ã¨
     * rispettivamente precedente, contemporanea o successiva ad altra.
     */
    @Override
    public int compareTo(Prenotazione altra) {
        int cmp = this.data.compareTo(altra.data);
        if (cmp != 0) {
            return cmp;
        }
        cmp = this.oraInizio.compareTo(altra.oraInizio);
        if (cmp != 0) {
            return cmp;
        }
        cmp = this.aula.getCodice().compareTo(altra.aula.getCodice());
        if (cmp != 0) {
            return cmp;
        }
        return this.id.compareTo(altra.id);
    }

    /**
     * @brief Verifica l'uguaglianza tra questa prenotazione e un altro oggetto
     * sulla base dell'identificativo univoco id.
     * @param[in] o L'oggetto da confrontare con la prenotazione corrente.
     * @return true se o Ã¨ un'istanza di Prenotazione con lo stesso id,
     * false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Prenotazione)) {
            return false;
        }
        Prenotazione that = (Prenotazione) o;
        return Objects.equals(this.id, that.id);
    }

    /**
     * @brief Restituisce il codice hash della prenotazione, coerente con #equals.
     * @return Il valore hash calcolato a partire dall'identificativo id.
     */
    @Override
    public int hashCode() {
        return Objects.hashCode(this.id);
    }

    /**
     * @brief Restituisce una rappresentazione testuale della prenotazione.
     * @return Una stringa contenente i principali dettagli della
     * prenotazione (data, fascia oraria, aula, docente e attivitÃ ).
     */
    @Override
    public String toString() {
        return String.format("%s [%s - %s] | Aula: %s | Docente: %s | AttivitÃ : %s (%s)",
                data,
                oraInizio,
                oraFine,
                aula.getCodice(),
                docente,
                denominazione,
                tipoAttivita);
    }
}
\\\\

## File: C:\Users\anton\Documents\Gruppo9IngegneriaDelSoftware\AURA\src\main\java\it\unisa\diem\aura\model\TipoAttivita.java\
\\\java
package it.unisa.diem.aura.model;

/**
 * @enum TipoAttivita
 * @brief Rappresenta la tipologia di attivitÃ  associata a una prenotazione.
 *
 * Enumera le categorie predefinite di attivitÃ  che possono essere associate
 * alle prenotazioni all'interno dell'applicazione.
 */
public enum TipoAttivita {

    LEZIONE,     ///< AttivitÃ  didattica frontale (Lezione).
    ESAME,       ///< Prova d'esame o verifica del profitto.
    RICEVIMENTO, ///< Ricevimento studenti o attivitÃ  di tutoraggio.
    SEMINARIO,   ///< Seminario o evento formativo/scientifico.
    RIUNIONE,    ///< Riunione istituzionale, di dipartimento o gruppo.
    LABORATORIO, ///< AttivitÃ  pratica o esercitazione in laboratorio.
    ALTRO        ///< Altra tipologia di attivitÃ  non compresa nelle precedenti.

}
\\\\

## File: C:\Users\anton\Documents\Gruppo9IngegneriaDelSoftware\AURA\src\main\java\it\unisa\diem\aura\persistence\AppPaths.java\
\\\java
package it.unisa.diem.aura.persistence;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

/**
 * @class AppPaths
 * @brief Utility per la risoluzione portabile dei percorsi del file system dell'applicazione.
 *
 * Determina la directory dati dedicata all'utente in base al sistema operativo
 * (Windows, macOS, Linux) senza dipendere da percorsi assoluti cablati, fornendo
 * i percorsi standardizzati per la directory dell'archivio CSV e il file di lock.
 */
public final class AppPaths {
    
    private static final String APP_DIR_NAME_UPPER="AURA";
    private static final String APP_DIR_NAME_LOWER="aura";
    private static final String ARCHIVIO_DIR_NAME="archivio";
    private static final String LOCK_FILE_NAME="aura.lock";

    /**
     * @brief Costruttore privato per impedire l'istanziazione della classe utility.
     */
    private AppPaths() { }

    /**
     * @brief Restituisce il percorso della directory principale dei dati utente dell'applicazione.
     *
     * Risolve il percorso appropriato in base al sistema operativo corrente
     * (es. %APPDATA%/AURA su Windows, ~/Library/Application Support/AURA su macOS,
     * ~/.local/share/aura su Linux).
     *
     * @post \result != null
     * @return Percorso della directory dati dell'applicazione.
     */
    public static Path getAppDataDirectory() {
        String osName=System.getProperty("os.name","").toLowerCase(Locale.ROOT);
        String userHome=System.getProperty("user.home",".");
        
        if(osName.contains("win")){
            String appData=System.getenv("APPDATA");
            if(appData!=null && !appData.trim().isEmpty()){
                return Paths.get(appData, APP_DIR_NAME_UPPER);
            }
            return Paths.get(userHome,"AppData","Roaming",APP_DIR_NAME_UPPER);
        }
        
        if (osName.contains("mac")){
            return Paths.get(userHome,"Library","Application Support",APP_DIR_NAME_UPPER);
        }
        
        String xdgDataHome=System.getenv("XDG_DATA_HOME");
        if(xdgDataHome != null && !xdgDataHome.trim().isEmpty()){
            return Paths.get(xdgDataHome,APP_DIR_NAME_LOWER);
        }
        return Paths.get(userHome, ".local","share",APP_DIR_NAME_LOWER);
    }

    /**
     * @brief Restituisce il percorso della directory contenente i file CSV dell'archivio.
     *
     * @post \result != null
     * @return Percorso della directory dell'archivio CSV.
     */
    public static Path getArchivioDirectory() {
        return getAppDataDirectory().resolve(ARCHIVIO_DIR_NAME);
    }

    /**
     * @brief Restituisce il percorso del file di lock utilizzato per garantire la singola istanza.
     *
     * @post \result != null
     * @return Percorso del file di lock su disco.
     */
    public static Path getLockFilePath() {
        return getAppDataDirectory().resolve(LOCK_FILE_NAME);
    }
}
\\\\

## File: C:\Users\anton\Documents\Gruppo9IngegneriaDelSoftware\AURA\src\main\java\it\unisa\diem\aura\persistence\ArchivioRepository.java\
\\\java
package it.unisa.diem.aura.persistence;

import it.unisa.diem.aura.exceptions.PersistenzaException;
import it.unisa.diem.aura.model.ArchivioDati;

/**
 * @interface ArchivioRepository
 * @brief Definisce le operazioni base per il salvataggio e il caricamento dell'archivio dati.
 *
 * Astrae il supporto di memorizzazione utilizzato (ad esempio file locale),
 * permettendo ai servizi di gestire i dati senza dipendere dai dettagli
 * tecnici di lettura e scrittura.
 */
public interface ArchivioRepository {

    /**
     * @brief Carica l'intero archivio dati dal supporto di memorizzazione.
     *
     * @post \result != null
     *
     * @return Istanza di ArchivioDati ricostruita dai dati salvati.
     * @throws PersistenzaException Se si verifica un errore di lettura o parsing dei dati.
     */
    ArchivioDati caricaArchivio();

    /**
     * @brief Salva in modo permanente lo stato corrente dell'archivio dati.
     *
     * @pre archivio != null
     *
     * @param[in] archivio Istanza di ArchivioDati da persistire.
     * @throws PersistenzaException Se si verifica un errore durante la scrittura dei dati.
     */
    void salvaArchivio(ArchivioDati archivio);
}
\\\\

## File: C:\Users\anton\Documents\Gruppo9IngegneriaDelSoftware\AURA\src\main\java\it\unisa\diem\aura\persistence\FileArchivioRepository.java\
\\\java
package it.unisa.diem.aura.persistence;

import it.unisa.diem.aura.exceptions.PersistenzaException;
import it.unisa.diem.aura.model.ArchivioDati;
import java.nio.file.Path;

/**
 * @class FileArchivioRepository
 * @brief Implementazione di ArchivioRepository basata su file CSV locali.
 *
 * Gestisce il salvataggio e il caricamento dell'archivio su tre file CSV distinti
 * (aule.csv, docenti.csv, prenotazioni.csv) all'interno della directory dati utente.
 *
 * @invariant directoryArchivio != null
 */
public class FileArchivioRepository implements ArchivioRepository {

    public static final String FILE_AULE = "aule.csv";                 ///< Nome del file CSV delle aule.
    public static final String FILE_DOCENTI = "docenti.csv";           ///< Nome del file CSV dei docenti.
    public static final String FILE_PRENOTAZIONI = "prenotazioni.csv"; ///< Nome del file CSV delle prenotazioni.

    private final Path directoryArchivio; ///< Percorso della directory contenente i file CSV di archivio.

    /**
     * @brief Costruttore parametrico di FileArchivioRepository.
     *
     * @pre directoryArchivio != null
     *
     * @param[in] directoryArchivio Percorso della directory su disco in cui persistire i file CSV.
     */
    public FileArchivioRepository(Path directoryArchivio) {
        this.directoryArchivio = directoryArchivio;
    }

    /**
     * @brief Carica e deserializza l'archivio dai tre file CSV configurati.
     *
     * Se nessun file esiste ancora al primo avvio, restituisce un nuovo ArchivioDati vuoto.
     * Se esiste solo un sottoinsieme dei file o se vengono rilevate anomalie sintattiche
     * o referenziali, solleva PersistenzaException preservando i file originali.
     *
     * @post \result != null
     *
     * @return Istanza di ArchivioDati caricata da disco.
     * @throws PersistenzaException Se i file sono parziali, corrotti, illeggibili o violano i vincoli di integritÃ .
     */
    @Override
    public ArchivioDati caricaArchivio() {
        return null;
    }

    /**
     * @brief Serializza e salva l'archivio sui tre file CSV mediante scrittura atomica.
     *
     * Scrive preventivamente tutti i dataset su file temporanei nella medesima directory
     * e li sostituisce atomicamente sui file definitivi solo dopo il completamento
     * di tutte le scritture.
     *
     * @pre archivio != null
     *
     * @param[in] archivio Istanza di ArchivioDati da serializzare e salvare su disco.
     * @throws PersistenzaException Se la scrittura sui file temporanei o la rinomina atomica falliscono.
     */
    @Override
    public void salvaArchivio(ArchivioDati archivio) {  }
}
\\\\

## File: C:\Users\anton\Documents\Gruppo9IngegneriaDelSoftware\AURA\src\main\java\it\unisa\diem\aura\persistence\InstanceLockManager.java\
\\\java
package it.unisa.diem.aura.persistence;

import it.unisa.diem.aura.exceptions.PersistenzaException;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * @class InstanceLockManager
 * @brief Gestore del blocco esclusivo per impedire l'avvio di istanze concorrenti.
 *
 * Utilizza le primitive NIO di Java (FileChannel e FileLock) su un file di lock
 * dedicato per assicurare che un solo processo alla volta acceda all'archivio locale.
 *
 * @invariant lockFilePath != null
 */
public class InstanceLockManager {

    private final Path lockFilePath; ///< Percorso del file su disco utilizzato per il lock tra processi.
    private FileChannel channel;     ///< Canale NIO aperto sul file di lock.
    private FileLock lock;           ///< Riferimento al lock esclusivo acquisito dal processo corrente.

    /**
     * @brief Costruttore parametrico di InstanceLockManager.
     *
     * @pre lockFilePath != null
     *
     * @param[in] lockFilePath Percorso del file di lock da presidiare.
     */
    public InstanceLockManager(Path lockFilePath) { 
        if(lockFilePath == null){
            throw new IllegalArgumentException("il percorso del file di lock non puÃ² essere nullo.");
        }
        this.lockFilePath = lockFilePath;
    }

    /**
     * @brief Tenta di acquisire il lock esclusivo non bloccante per l'istanza corrente.
     *
     * @return true se il lock Ã¨ stato acquisito con successo, false se un'altra istanza Ã¨ giÃ  attiva.
     * @throws PersistenzaException Se si verifica un errore di I/O nell'apertura o nel blocco del file.
     */
    public boolean acquisisciLock() { 
        if(this.lock != null && this.lock.isValid()){
            return true;
        }
        
        try{
            Path parentDir=this.lockFilePath.getParent();
            if(parentDir!=null){
                Files.createDirectories(parentDir);
            }
            
            this.channel=FileChannel.open(this.lockFilePath, StandardOpenOption.CREATE,
                    StandardOpenOption.READ,StandardOpenOption.WRITE);
        
            this.lock=this.channel.tryLock();
            
            if(this.lock == null){
                chiudiCanale();
                return false;
            }
            
            return true;
        } catch(OverlappingFileLockException e){
            chiudiCanale();
            return false;
        } catch (IOException e){
            chiudiCanale();
            throw new PersistenzaException("Errore di I/O durante l'acquisizione del lock: "+ e.getMessage(), e);
        }
    }

    /**
     * @brief Rilascia il lock esclusivo e chiude il canale file associato.
     *
     * @post lock == null && (channel == null || !channel.isOpen())
     */
    public void rilasciaLock() {
        try{
            if(this.lock != null && this.lock.isValid()){
                this.lock.release();
            }
        } catch (IOException e){
        } finally {
            this.lock=null;
            chiudiCanale();
        }
    }
    
    /**
     * @brief Metodo di supporto per la chiusura del FileChannel in sicurezza
     */
    private void chiudiCanale(){
        try{
            if(this.channel != null && this.channel.isOpen()){
                this.channel.close();
            }
        } catch (IOException e){
        }finally{
            this.channel=null;
        }
    }
}
\\\\

## File: C:\Users\anton\Documents\Gruppo9IngegneriaDelSoftware\AURA\src\main\java\it\unisa\diem\aura\service\AulaService.java\
\\\java
package it.unisa.diem.aura.service;

import it.unisa.diem.aura.exceptions.EntitaNonTrovataException;
import it.unisa.diem.aura.exceptions.PersistenzaException;
import it.unisa.diem.aura.exceptions.ValidazioneException;
import it.unisa.diem.aura.model.ArchivioDati;
import it.unisa.diem.aura.model.Aula;
import it.unisa.diem.aura.persistence.ArchivioRepository;
import java.util.List;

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

    private ArchivioRepository repo;      ///< Astrazione per la persistenza dell'archivio su supporto permanente.
    private ArchivioDati archivio;        ///< Contenitore in memoria dello stato corrente dell'applicazione.
    private ValidatoreDominio validatore; ///< Componente responsabile della validazione formale delle aule.

    /**
     * @brief Costruttore del servizio di gestione aule.
     *
     * @pre repo != null && archivio != null && validatore != null
     * @param[in] repo       Repository utilizzato per salvare le modifiche su file.
     * @param[in] archivio   Archivio dati caricato in memoria.
     * @param[in] validatore Validatore dei vincoli di dominio.
     */
    public AulaService(ArchivioRepository repo, ArchivioDati archivio, ValidatoreDominio validatore) { }

    /**
     * @brief Inserisce una nuova aula nell'archivio dopo averne verificato validitÃ  e unicitÃ .
     *
     * Valida l'oggetto tramite ValidatoreDominio, verifica che non esista giÃ 
     * un'aula con lo stesso codice normalizzato ed esegue l'inserimento e il
     * salvataggio su disco in modo transazionale.
     *
     * @pre aula != null
     * @post L'aula Ã¨ presente in archivio.getAule() e l'archivio Ã¨ persistito tramite repo.
     *
     * @param[in] aula Nuova aula da registrare nel sistema.
     * @throws ValidazioneException Se i dati dell'aula non sono validi o il codice Ã¨ giÃ  presente.
     * @throws PersistenzaException Se si verifica un errore di I/O durante il salvataggio (con rollback in memoria).
     */
    public void aggiungiAula(Aula aula) { }

    /**
     * @brief Aggiorna i dati di un'aula giÃ  esistente nell'archivio.
     *
     * Verifica la validitÃ  dei nuovi attributi e l'esistenza dell'aula identificata
     * dal codice normalizzato, quindi applica l'aggiornamento in transazione
     * preservando il riferimento per le prenotazioni giÃ  associate.
     *
     * @pre aula != null
     * @post I dati dell'aula corrispondente in archivio sono aggiornati e salvati su disco.
     *
     * @param[in] aula Istanza di Aula contenente il codice esistente e i nuovi valori degli attributi.
     * @throws ValidazioneException      Se i nuovi dati dell'aula violano i vincoli formali.
     * @throws EntitaNonTrovataException Se non esiste alcuna aula con il codice specificato.
     * @throws PersistenzaException      Se il salvataggio su disco fallisce (con rollback in memoria).
     */
    public void modificaAula(Aula aula) { }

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
        return 0;
    }

    /**
     * @brief Ricerca le aule che soddisfano contemporaneamente i criteri di filtro impostati.
     *
     * I parametri null o vuoti vengono ignorati; i filtri testuali su nome e codice
     * vengono valutati in modalitÃ  case-insensitive come sottostringa.
     *
     * @param[in] nome        Sottostringa da ricercare nel nome dell'aula (opzionale, puÃ² essere null o vuoto).
     * @param[in] codice      Sottostringa da ricercare nel codice dell'aula (opzionale, puÃ² essere null o vuoto).
     * @param[in] capienzaMin Soglia minima di capienza richiesta (opzionale, puÃ² essere null).
     * @return Lista delle aule che soddisfano tutti i criteri specificati (eventualmente vuota).
     */
    public List<Aula> cercaAule(String nome, String codice, Integer capienzaMin) { 
        return null;
    }

    /**
     * @brief Restituisce tutte le aule attualmente registrate nell'archivio.
     * @return Lista contenente tutte le istanze di Aula presenti in memoria.
     */
    public List<Aula> getTutteAule() {
        return null;
    }
}
\\\\

## File: C:\Users\anton\Documents\Gruppo9IngegneriaDelSoftware\AURA\src\main\java\it\unisa\diem\aura\service\DocenteService.java\
\\\java
package it.unisa.diem.aura.service;

import it.unisa.diem.aura.model.Docente;
import it.unisa.diem.aura.model.ArchivioDati;
import it.unisa.diem.aura.persistence.ArchivioRepository;
import java.util.List;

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
    public DocenteService(ArchivioRepository repo, ArchivioDati archivio, ValidatoreDominio validatore) {}

    /**
     * @brief Aggiunge un nuovo docente all'archivio dopo aver validato i dati.
     * 
     * @pre docente != null
     * @post L'archivio contiene il nuovo docente.
     * 
     * @param[in] docente Il docente da aggiungere.
     * @throws ValidazioneException se il docente viola i vincoli formali o di unicitÃ .
     * @throws PersistenzaException in caso di errori durante il salvataggio su disco.
     */
    public void aggiungiDocente(Docente docente) {}

    /**
     * @brief Aggiorna i dati di un docente esistente.
     * 
     * @pre docente != null
     * @param[in] docente Il docente con i dati aggiornati.
     * @throws EntitaNonTrovataException se il docente non Ã¨ presente nell'archivio.
     * @throws ValidazioneException se i nuovi dati non sono validi.
     * @throws PersistenzaException in caso di errori di I/O.
     */
    public void modificaDocente(Docente docente) {}

    /**
     * @brief Cancella un docente dall'archivio in base alla sua e-mail.
     * 
     * @pre email != null && !email.trim().isEmpty()
     * @param[in] email L'e-mail del docente da cancellare.
     * @return Il numero di elementi correlati eventualmente rimossi (es. prenotazioni associate).
     * @throws EntitaNonTrovataException se il docente non viene trovato.
     * @throws PersistenzaException in caso di errori di I/O.
     */
    public int cancellaDocente(String email) {
        return 0;
    }

    /**
     * @brief Ricerca i docenti in base a una stringa di query (cognome o e-mail).
     * 
     * @param[in] query Stringa di ricerca immessa dall'utente.
     * @return Una lista di docenti che soddisfano i criteri di ricerca.
     */
    public List<Docente> cercaDocenti(String query) {
        return null;
    }

    /**
     * @brief Restituisce l'elenco completo di tutti i docenti ordinati naturalmente.
     * 
     * @return Lista di tutti i docenti ordinati per cognome e nome.
     */
    public List<Docente> getTuttiDocentiOrdinati() {
        return null;
    }
}
\\\\

## File: C:\Users\anton\Documents\Gruppo9IngegneriaDelSoftware\AURA\src\main\java\it\unisa\diem\aura\service\GestoreConflitti.java\
\\\java
package it.unisa.diem.aura.service;

import it.unisa.diem.aura.exceptions.ConflittoPrenotazioneException;
import it.unisa.diem.aura.model.Aula;
import it.unisa.diem.aura.model.Prenotazione;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * @class GestoreConflitti
 * @brief Componente dedicato al rilevamento delle sovrapposizioni orarie tra prenotazioni.
 * 
 * Isola la logica di controllo dei conflitti temporali, operando esclusivamente sulle collezioni passate in ingresso.
 * Utilizza i metodi di confronto temporale (siSovrapponeA, sovrappone) e gli identificativi esposti da Prenotazione
 * (getCodiceAula, getEmailDocente).
 */
public class GestoreConflitti {
    /**
     * @brief Verifica l'assenza di conflitti orari per una prenotazione da salvare.
     *
     * Confronta la prenotazione proposta con quelle giÃ  presenti nella collezione, controllando che non esistano
     * sovrapposizioni temporali nÃ© sulla stessa aula nÃ© per lo stesso docente. Permette di escludere dal controllo
     * una specifica prenotazione tramite il suo identificativo.
     *
     * @pre prenotazioni != null
     * @pre nuova != null
     *
     * @param[in] prenotazioni  Collezione delle prenotazioni esistenti da esaminare.
     * @param[in] nuova         Prenotazione da inserire o modificare da sottoporre a verifica.
     * @param[in] idDaEscludere Identificativo della prenotazione da ignorare nel confronto (opzionale, puÃ² essere null).
     * @throws ConflittoPrenotazioneException Se viene rilevata una sovrapposizione oraria sulla medesima aula o per il medesimo docente.
     */
    public void verificaConflitti(List<Prenotazione> prenotazioni, Prenotazione nuova, String idDaEscludere) throws ConflittoPrenotazioneException {
        for (Prenotazione esistente : prenotazioni) {
            if (idDaEscludere != null && esistente.getId().equals(idDaEscludere)) {
                continue;
            }

            if (esistente.siSovrapponeA(nuova)) {
                if (esistente.getCodiceAula().equals(nuova.getCodiceAula())) {
                    throw new ConflittoPrenotazioneException(
                            "Conflitto aula: l'aula " + nuova.getCodiceAula() + " Ã¨ giÃ  occupata nella fascia oraria richiesta.");
                }
                if (esistente.getEmailDocente().equals(nuova.getEmailDocente())) {
                    throw new ConflittoPrenotazioneException(
                            "Conflitto docente: il docente " + nuova.getEmailDocente() + " ha giÃ  un'attivitÃ  nella fascia oraria richiesta.");
                }
            }
        }
    }
    
    /**
     * @brief Verifica se un'aula Ã¨ libera in una specifica data e fascia oraria
     * 
     * Interroga le prenotazioni esistenti relative all'aula indicata mediante il metodo sovrappone(),
     * consentendo di valutare la disponibilitÃ  senza dover istanziare una prenotazione fittizia.
     * 
     * @pre prenotazioni != null
     * @pre aula != null
     * @pre data != null
     * @pre inizio != null && fine != null && inizio.isBefore(fine)
     * 
     * @param[in] prenotazioni      Collezione delle prenotazioni esistenti da esaminare.
     * @param[in] aula              Aula di cui verificare le disponabilitÃ .
     * @param[in] data              Data per cui effettuare la verifica.
     * @param[in] inizio            Orario di inizio dell'intervallo richiesto.
     * @param[in] fine              Orario di fine dell'intervallo richiesto.
     * @return true se l'aula non presenta alcuna occupazione sovrapposta nell'intervallo
     * specificato, false altrimenti.
     */
    public boolean isAulaDisponibile(List<Prenotazione> prenotazioni, Aula aula, LocalDate data, LocalTime inizio, LocalTime fine){
        for (Prenotazione esistente : prenotazioni) {
            if (esistente.getCodiceAula().equals(aula.getCodice()) && esistente.sovrappone(data, inizio, fine)) {
                return false;
            }
        }
        return true;
    }
}
\\\\

## File: C:\Users\anton\Documents\Gruppo9IngegneriaDelSoftware\AURA\src\main\java\it\unisa\diem\aura\service\PrenotazioneService.java\
\\\java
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
import java.util.UUID;

/**
 * @class PrenotazioneService
 * @brief Servizio applicativo per la gestione delle prenotazioni e della disponibilitÃ  delle aule.
 *
 * Coordina le operazioni di inserimento, modifica, cancellazione, filtro e ricerca di disponibilitÃ 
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
     * @throws ConflittoPrenotazioneException Se l'aula risulta giÃ  occupata
     * nella fascia oraria richiesta.
     * @throws PersistenzaException Se si verifica un errore di I/O durante il
     * salvataggio su file.
     */
    public void inserisciPrenotazioneSingola(Prenotazione p)
            throws ValidazioneException, ConflittoPrenotazioneException, PersistenzaException {
        validatore.validaPrenotazione(p);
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
     * attivitÃ² e fascia oraria.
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
        if (dataFineSerie == null || dataFineSerie.isBefore(base.getData())) {
            throw new ValidazioneException("La data di fine serie non puÃ² essere precedente alla data iniziale.");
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
     * @param[in] data Data per cui verificare la disponibilitÃ 
     * @param[in] inizio Orario di inizio dell'intervallo richiesto.
     * @param[in] fine Orario di fine dell'intervallo richiesto.
     * @param[in] nome Filtro parziale sul nome dell'aula (opzionale, puÃ² essere
     * null o vuoto)
     * @param[in] codice Filtro parziale sul codice dell'aula (opzionale, puÃ²
     * essere null o vuoto)
     * @param[in] capienzaMin Filtro sulla capienza minima richiesta (opzionale,
     * puÃ² essere null o vuoto)
     * @return Lista delle aule libere che soddisfano i criteri specificati.
     * @throws ValidazioneException Se i parametri temporali o i criteri di
     * filtro non sono validi.
     */
    public List<Aula> cercaAuleDisponibili(LocalDate data, LocalTime inizio, LocalTime fine, String nome, String codice, Integer capienzaMin)
            throws ValidazioneException {
        if (data == null || inizio == null || fine == null || !inizio.isBefore(fine)) {
            throw new ValidazioneException("Intervallo temporale non valido per la ricerca.");
        }
        if (capienzaMin != null && capienzaMin < 0) {
            throw new ValidazioneException("La capienza minima non puÃ² essere negativa.");
        }

        String filtroNome = (nome != null && !nome.trim().isEmpty()) ? nome.trim().toLowerCase(Locale.ROOT) : null;
        String filtroCodice = (codice != null && !codice.trim().isEmpty()) ? codice.trim().toUpperCase(Locale.ROOT) : null;

        List<Aula> disponibili = new ArrayList<>();

        for (Aula aula : archivio.getAule().values()) {
            if (filtroNome != null && !aula.getNome().toLowerCase(Locale.ROOT).contains(filtroNome)) {
                continue;
            }
            if (filtroCodice != null && !aula.getCodice().toUpperCase(Locale.ROOT).contains(filtroCodice)) {
                continue;
            }
            if (capienzaMin != null && aula.getCapienza() < capienzaMin) {
                continue;
            }
            if (gestoreConflitti.isAulaDisponibile(archivio.getPrenotazioni(), aula, data, inizio, fine)) {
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
     * modalitÃ  case-insensitive come sottostringa. Se tutti i parametri sono
     * null o vuoti, restituisce tutte le prenotazioni ordinate
     * cronologicamente.
     *
     * @param[in] testoQuery Sottostringa da cercare nella denominazione o nel
     * tipo di attivitÃ  (opzionale).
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
     * Individua la prenotazione in archivio, verifica che non sia giÃ  in corso
     * o conclusa e procede alla sua rimozione in memoria.
     * @param[in] id != null && !id.trim().isEmpty()
     * @throws EntitaNonTrovataException Se non esiste alcuna prenotazione con
     * l'identificativo specificato.
     * @throws ValidazioneException Se la prenotazione Ã¨ in corso o giÃ  conclusa
     * e non puÃ² essere eliminata.
     * @throws PersistenzaException Se si verifica un errore di I/O durante il
     * salvataggio su file.
     */
    public void cancellaPrenotazioneSingola(String id)
            throws EntitaNonTrovataException, ValidazioneException, PersistenzaException {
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
            throw new ValidazioneException("Non Ã¨ possibile cancellare una prenotazione giÃ  in corso o conclusa.");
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
     * serie o Ã¨ giÃ  in corso/conclusa.
     * @throws PersistenzaException Se si verifica un errore di I/O durante il
     * salvataggio su file.
     */
    public int cancellaPrenotazioniFutureSerie(String idPrenotazione)
            throws EntitaNonTrovataException, ValidazioneException, PersistenzaException {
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
            throw new ValidazioneException("Non Ã¨ possibile cancellare un'occorrenza giÃ  in corso o conclusa.");
        }

        String idSerie = riferimento.getIdSerie();
        LocalDate dataPartenza = riferimento.getData();
        List<Prenotazione> daRimuovere = new ArrayList<>();

        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (idSerie.equals(p.getIdSerie()) && !p.getData().isBefore(dataPartenza)) {
                if (p.isInCorso(adesso) || p.isConclusa(adesso)) {
                    throw new ValidazioneException("Una delle occorrenze da eliminare Ã¨ giÃ  in corso o conclusa.");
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
     * @throws ValidazioneException Se i nuovi dati non sono validi o l'evento Ã¨
     * in corso/concluso.
     * @throws ConflittoPrenotazioneException Se i nuovi parametri temporali
     * causano un conflitto d'orario.
     * @throws PersistenzaException Se si verifica un errore di I/O durante il
     * salvataggio su file.
     */
    public void modificaPrenotazioneSingola(Prenotazione p)
            throws EntitaNonTrovataException, ValidazioneException, ConflittoPrenotazioneException, PersistenzaException {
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
        if (esistente.isInCorso(adesso) || esistente.isConclusa(adesso)) {
            throw new ValidazioneException("Non Ã¨ possibile modificare una prenotazione giÃ  in corso o conclusa.");
        }

        validatore.validaPrenotazione(p);
        gestoreConflitti.verificaConflitti(archivio.getPrenotazioni(), p, p.getId());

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
     * non sono validi.
     * @throws ConflittoPrenotazioneException Se almeno una nuova occorrenza
     * genera conflitti orari.
     * @throws PersistenzaException Se si verifica un errore di I/O durante il
     * salvataggio su file.
     */
    public void modificaPrenotazioniFutureSerie(Prenotazione pModificata, LocalDate dataFineNuova)
            throws EntitaNonTrovataException, ValidazioneException, ConflittoPrenotazioneException, PersistenzaException {
        if (dataFineNuova == null || dataFineNuova.isBefore(pModificata.getData())) {
            throw new ValidazioneException("La nuova data di fine serie non puÃ² essere precedente alla data di partenza.");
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
        if (riferimento.isInCorso(adesso) || riferimento.isConclusa(adesso)) {
            throw new ValidazioneException("Non Ã¨ possibile modificare un'occorrenza giÃ  in corso o conclusa.");
        }

        String idSerie = riferimento.getIdSerie();
        LocalDate dataTaglio = riferimento.getData();

        List<Prenotazione> vecchieFuture = new ArrayList<>();
        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (idSerie.equals(p.getIdSerie()) && !p.getData().isBefore(dataTaglio)) {
                if (p.isInCorso(adesso) || p.isConclusa(adesso)) {
                    throw new ValidazioneException("Una delle occorrenze da modificare Ã¨ giÃ  in corso o conclusa.");
                }
                vecchieFuture.add(p);
            }
        }

        List<Prenotazione> prenotazioniResidue = new ArrayList<>(archivio.getPrenotazioni());
        prenotazioniResidue.removeAll(vecchieFuture);

        List<Prenotazione> nuoveFuture = new ArrayList<>();
        LocalDate dataCorrente = pModificata.getData();

        while (!dataCorrente.isAfter(dataFineNuova)) {
            Prenotazione nuovaOcc = new Prenotazione(
                    UUID.randomUUID().toString(),
                    idSerie,
                    pModificata.getAula(),
                    pModificata.getDocente(),
                    pModificata.getTipoAttivita(),
                    pModificata.getDenominazione(),
                    dataCorrente,
                    pModificata.getOraInizio(),
                    pModificata.getOraFine()
            );
            validatore.validaPrenotazione(nuovaOcc);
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

}
\\\\

## File: C:\Users\anton\Documents\Gruppo9IngegneriaDelSoftware\AURA\src\main\java\it\unisa\diem\aura\service\ValidatoreDominio.java\
\\\java
package it.unisa.diem.aura.service;

import it.unisa.diem.aura.exceptions.ValidazioneException;
import it.unisa.diem.aura.model.Aula;
import it.unisa.diem.aura.model.Docente;
import it.unisa.diem.aura.model.Prenotazione;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.regex.Pattern;

/**
 * @class ValidatoreDominio
 * @brief Centralizza le regole di validazione sintattica e semantica sulle
 * entitÃ  del sistema.
 *
 * Garantisce che nessun oggetto Aula, Docente o Prenotazione in stato
 * incoerente possa essere inserito o aggiornato nell'archivio dati.
 */
public class ValidatoreDominio {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final Clock clock; ///< Sorgente temporale utilizzata per i controlli rispetto alla data/ora corrente.

    /**
     * @brief Costruttore di default che utilizza il clock di sistema.
     */
    public ValidatoreDominio() {
        this.clock = null;
    }

    /**
     * @brief Costruttore parametrico con sorgente temporale iniettabile per
     * test deterministici.
     *
     * @pre clock != null
     * @param[in] clock Sorgente temporale da utilizzare per i vincoli su data e
     * ora corrente.
     */
    public ValidatoreDominio(Clock clock) {
        this.clock = clock;
    }
    /* funzione per gestire il clock in caso sia uguale a NULL */ 
    
    private Clock effectiveClock() {
    if (clock != null) {
        return clock;
    } else {
        return Clock.systemDefaultZone();
    }
    }

    /**
     * @brief Verifica i vincoli formali e di dominio di un'istanza di Aula.
     *
     * Controlla che il riferimento all'aula sia presente, che il codice sia
     * valorizzato, non composto da soli spazi e giÃ  normalizzato in maiuscolo
     * senza spazi superflui, che nome ed edificio siano valorizzati e non
     * composti da soli spazi e che la capienza sia strettamente maggiore di
     * zero.
     *
     * @param[in] aula L'istanza di Aula da sottoporre a validazione.
     * @throws ValidazioneException Se il riferimento all'aula manca oppure uno
     * o piÃ¹ attributi violano gli invarianti di dominio.
     */
    public void validaAula(Aula aula) throws ValidazioneException {
        if (aula == null) {
            throw new ValidazioneException("L'aula non puÃ² essere nulla.");
        }

        String codice = aula.getCodice();
        if (codice == null || codice.trim().isEmpty()) {
            throw new ValidazioneException("Il codice dell'aula Ã¨ obbligatorio.");
        }
        if (!codice.equals(codice.trim()) || !codice.equals(codice.toUpperCase())) {
            throw new ValidazioneException(
                    "Il codice dell'aula deve essere giÃ  normalizzato in maiuscolo senza spazi superflui."
            );
        }

        String nome = aula.getNome();
        if (nome == null || nome.trim().isEmpty()) {
            throw new ValidazioneException("Il nome dell'aula Ã¨ obbligatorio.");
        }

        String edificio = aula.getEdificio();
        if (edificio == null || edificio.trim().isEmpty()) {
            throw new ValidazioneException("L'edificio dell'aula Ã¨ obbligatorio.");
        }

        if (aula.getCapienza() <= 0) {
            throw new ValidazioneException("La capienza dell'aula deve essere strettamente maggiore di zero.");
        }
    }

    /**
     * @brief Verifica i vincoli formali e di dominio di un'istanza di Docente.
     *
     * Controlla che il riferimento al docente sia presente, che nome, cognome
     * ed email istituzionale siano valorizzati e non composti da soli spazi e
     * che l'email rispetti il formato previsto dal dominio.
     *
     * @param[in] docente L'istanza di Docente da sottoporre a validazione.
     * @throws ValidazioneException Se il riferimento al docente manca oppure
     * uno o piÃ¹ attributi violano gli invarianti di dominio.
     */
    public void validaDocente(Docente docente) throws ValidazioneException {
        if (docente == null) {
            throw new ValidazioneException("Il docente non puÃ² essere nullo.");
        }

        String nome = docente.getNome();
        if (nome == null || nome.trim().isEmpty()) {
            throw new ValidazioneException("Il nome del docente Ã¨ obbligatorio.");
        }

        String cognome = docente.getCognome();
        if (cognome == null || cognome.trim().isEmpty()) {
            throw new ValidazioneException("Il cognome del docente Ã¨ obbligatorio.");
        }

        String email = docente.getEmail();
        if (email == null || email.trim().isEmpty()) {
            throw new ValidazioneException("L'e-mail istituzionale del docente Ã¨ obbligatoria.");
        }

        String emailTrimmed = email.trim();
        if (!email.equals(emailTrimmed) || !EMAIL_PATTERN.matcher(emailTrimmed).matches()) {
            throw new ValidazioneException("L'indirizzo e-mail del docente non ha un formato valido.");
        }
    }

    /**
     * @brief Verifica i vincoli formali e di dominio di un'istanza di
     * Prenotazione.
     *
     * Controlla che il riferimento alla prenotazione sia presente, che i
     * riferimenti ad aula e docente siano valorizzati e validi, che data e
     * fasce orarie siano definite e coerenti (ora di inizio strettamente
     * precedente all'ora di fine) e che eventuali campi obbligatori rispettino
     * i vincoli previsti. Esclude i controlli di conflitto o sovrapposizione
     * rispetto alle prenotazioni giÃ  persistite.
     *
     * @param[in] prenotazione L'istanza di Prenotazione da sottoporre a
     * validazione.
     * @throws ValidazioneException Se il riferimento alla prenotazione manca
     * oppure uno o piÃ¹ attributi violano gli invarianti di dominio.
     */
    public void validaPrenotazione(Prenotazione prenotazione) throws ValidazioneException {
        if (prenotazione == null) {
            throw new ValidazioneException("La prenotazione non puÃ² essere nulla.");
        }

        String id = prenotazione.getId();
        if (id == null || id.trim().isEmpty()) {
            throw new ValidazioneException("L'identificativo della prenotazione Ã¨ obbligatorio.");
        }

        String idSerie = prenotazione.getIdSerie();
        if (idSerie != null && idSerie.trim().isEmpty()) {
            throw new ValidazioneException("L'identificativo di serie non puÃ² essere composto da soli spazi.");
        }

        validaAula(prenotazione.getAula());
        validaDocente(prenotazione.getDocente());

        if (prenotazione.getTipoAttivita() == null) {
            throw new ValidazioneException("Il tipo di attivitÃ  Ã¨ obbligatorio.");
        }

        String denominazione = prenotazione.getDenominazione();
        if (denominazione == null || denominazione.trim().isEmpty()) {
            throw new ValidazioneException("La denominazione dell'attivitÃ  Ã¨ obbligatoria.");
        }

        LocalDate data = prenotazione.getData();
        LocalTime oraInizio = prenotazione.getOraInizio();
        LocalTime oraFine = prenotazione.getOraFine();

        if (data == null) {
            throw new ValidazioneException("La data della prenotazione Ã¨ obbligatoria.");
        }
        if (oraInizio == null) {
            throw new ValidazioneException("L'ora di inizio Ã¨ obbligatoria.");
        }
        if (oraFine == null) {
            throw new ValidazioneException("L'ora di fine Ã¨ obbligatoria.");
        }
        if (!oraInizio.isBefore(oraFine)) {
            throw new ValidazioneException("L'ora di inizio deve essere precedente all'ora di fine.");
        }

        Clock clk = effectiveClock();
        LocalDate oggi = LocalDate.now(clk);
        LocalDateTime adesso = LocalDateTime.now(clk);

        if (data.isBefore(oggi)) {
            throw new ValidazioneException("La data della prenotazione non puÃ² essere nel passato.");
        }
        if (data.isEqual(oggi) && LocalDateTime.of(data, oraInizio).isBefore(adesso)) {
            throw new ValidazioneException("L'ora di inizio non puÃ² essere giÃ  trascorsa.");
        }
    }
}
\\\\

