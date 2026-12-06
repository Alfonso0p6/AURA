package it.unisa.diem.aura.controller;
import it.unisa.diem.aura.service.DocenteService;
import javafx.collections.ObservableList;
import it.unisa.diem.aura.model.Docente;
/**
 * @class DocenteController
 * @brief Gestisce la logica di presentazione e l'interazione utente per la scheda Docenti.
 *
 * Intercetta gli eventi dell'operatore della segreteria (es. ricerca, inserimento, modifica e cancellazione),
 * invoca i metodi di business di DocenteService e
 * aggiorna i componenti grafici associati alla tabella.
 */

public class DocenteController {

    private DocenteService docenteService;                  ///< Servizio di logica applicativa per i docenti
    private ObservableList<Docente> docentiOsservabili;     ///< Lista osservabile per il binding

    /**
     * @brief Carica l'elenco dei docenti dal service e aggiorna la vista.
     */
    public void caricaDocenti() {}

    /**
     * @brief Gestisce l'inserimento di un nuovo docente.
     * @throws ValidazioneException se i dati inseriti non rispettano i vincoli.
     */
    public void onInserisciDocente() {}

    /**
     * @brief Gestisce la modifica dei dati di un docente esistente.
     * @pre Un docente deve essere selezionato.
     */
    public void onModificaDocente() {}

    /**
     * @brief Gestisce l'eliminazione del docente selezionato.
     * @pre Un docente deve essere selezionato.
     */
    public void onEliminaDocente() {}

    /**
     * @brief Filtra l'elenco dei docenti in base ai parametri di ricerca immessi.
     */
    public void onFiltraDocenti() {}

    /**
     * @brief Pulisce i filtri di ricerca e ripristina la visualizzazione completa.
     */
    public void onAzzeraFiltri() {}
}
