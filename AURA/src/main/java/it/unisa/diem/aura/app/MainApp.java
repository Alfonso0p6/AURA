/** 
 * @mainpage Documentazione AURA
 * 
 * *AURA* è un'applicazione desktop sviluppata per la gestione delle aule,
 * dei docenti e delle relative prenotazioni presso il DIEM (Università degli Studi di Salerno).
 *
 * @section features Funzionalità principali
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
import java.io.InputStream;
import javafx.scene.image.Image;

/**
 * @class MainApp
 * @brief Punto di ingresso principale dell'applicazione desktop JavaFX A.U.R.A.
 *
 * Coordina il ciclo di vita dell'applicazione (start e stop): verifica l'unicità
 * dell'istanza tramite SingleInstanceGuard, carica l'archivio iniziale mediante
 * ArchivioRepository, istanzia i servizi applicativi e inizializza l'interfaccia grafica.
 */
public class MainApp extends Application {

    private SingleInstanceGuard singleInstanceGuard; ///< Guardia per garantire l'esecuzione di una singola istanza.
    private ArchivioRepository repo;                 ///< Repository per il caricamento e la persistenza dell'archivio.
    private ArchivioDati archivio;                   ///< Istanza condivisa dell'archivio dati in memoria.
    private MainController mainController;           ///< Controller coordinatore della vista principale a schede.

    private static final String MAIN_VIEW_FXML = "/it/unisa/diem/aura/view/mainView.fxml";
    private static final String APP_ICON = "/it/unisa/diem/aura/icons/icon.png";
    private static final String APP_TITLE = "A.U.R.A - Aula University Reservation Application";
    /**
     * @brief Inizializza e avvia il palco principale dell'applicazione JavaFX.
     *
     * @pre primaryStage != null
     * @param[in] primaryStage Finestra principale fornita dal runtime JavaFX.
     */
    @Override
    public void start(Stage primaryStage) {
        if(primaryStage == null){
            throw new IllegalArgumentException("Lo stage principale non può essere nullo!");
        }
        
        try{
            InstanceLockManager lockManager= new InstanceLockManager(AppPaths.getLockFilePath());
            this.singleInstanceGuard = new SingleInstanceGuard(lockManager);
            this.singleInstanceGuard.verificaEAcquisisci();
            
            this.repo= new FileArchivioRepository(AppPaths.getArchivioDirectory());
            this.archivio=this.repo.caricaArchivio();
            
            ValidatoreDominio validatore=new ValidatoreDominio();
            GestoreConflitti gestoreConflitti= new GestoreConflitti();
            
            AulaService aulaService=new AulaService(this.repo, this.archivio, validatore);
            DocenteService docenteService= new DocenteService(this.repo,this.archivio,validatore);
            PrenotazioneService prenotazioneService= new PrenotazioneService(this.repo,this.archivio,
            validatore, gestoreConflitti);
            
            FXMLLoader loader= new FXMLLoader(getClass().getResource(MAIN_VIEW_FXML));
            Parent root=loader.load();
            
            this.mainController=loader.getController();
            this.mainController.getAulaController().setServices(aulaService, prenotazioneService);
            this.mainController.getDocenteController().setServices(docenteService, prenotazioneService);
            this.mainController.getPrenotazioneController().setServices(prenotazioneService, aulaService, docenteService);
            this.mainController.inizializzaSchede();

            Scene scene = new Scene(root);
            try (InputStream iconStream = getClass().getResourceAsStream(APP_ICON)) {
                if (iconStream != null) {
                    primaryStage.getIcons().add(new Image(iconStream));
                }
            }
            primaryStage.setTitle(APP_TITLE);
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (PersistenzaException e) {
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