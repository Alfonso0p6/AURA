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
 * trasversali tra schede (es. prenotazione rapida da ricerca disponibilità).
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
    @FXML
    private void handleSelezioneScheda(ActionEvent event) {
        if (event == null) {
            return;
        }
        
        Object sorgente = event.getSource();
        if (sorgente == this.btnPrenotazioni) {
            attivaScheda(this.btnPrenotazioni, this.prenotazione);
        } else if (sorgente == this.btnAule) {
            attivaScheda(this.btnAule, this.aula);
        } else if (sorgente == this.btnDocenti) {
            attivaScheda(this.btnDocenti, this.docente);
        }
        onCambioScheda();
    }
    
    
    /**
     * @brief Aggiorna la visibilità delle sotto-viste.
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