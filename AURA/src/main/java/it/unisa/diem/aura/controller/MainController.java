package it.unisa.diem.aura.controller;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * @class MainController
 * @brief Controller coordinatore della finestra principale a schede dell'applicazione.
 *
 * Orchestra l'interazione tra le tre aree funzionali (Aule, Docenti, Prenotazioni)
 * delegando le operazioni ai rispettivi sub-controller e gestendo i flussi
 * trasversali tra schede (es. prenotazione rapida da ricerca disponibilità).
 */
public class MainController {

    private AuleController auleController;                 ///< Sub-controller dedicato alla scheda Aule.
    private DocenteController docenteController;           ///< Sub-controller dedicato alla scheda Docenti.
    private PrenotazioneController prenotazioneController; ///< Sub-controller dedicato alla scheda Prenotazioni.

    /**
     * @brief Inizializza i sub-controller delle singole schede e ne configura i collegamenti.
     *
     * @post auleController != null && docentiController != null && prenotazioniController != null
     */
    public void inizializzaSchede() {  }

    /**
     * @brief Gestisce l'evento di cambio scheda nella vista principale.
     *
     * Sincronizza e aggiorna i dati visualizzati nella scheda appena selezionata.
     */
    public void onCambioScheda() {  }

    /**
     * @brief Avvia una nuova prenotazione precompilata a partire da una ricerca disponibilità (UC-11).
     *
     * Seleziona la scheda Prenotazioni e popola automaticamente i campi del modulo
     * di inserimento con l'aula, la data e la fascia oraria individuate.
     *
     * @pre codiceAula != null && !codiceAula.trim().isEmpty()
     * @pre data != null
     * @pre oraInizio != null && oraFine != null && oraInizio.isBefore(oraFine)
     *
     * @param[in] codiceAula Codice identificativo dell'aula disponibile selezionata.
     * @param[in] data       Data della prenotazione da creare.
     * @param[in] oraInizio  Orario di inizio della fascia disponibile.
     * @param[in] oraFine    Orario di fine della fascia disponibile.
     */
    public void avviaPrenotazioneDaDisponibilita(String codiceAula, LocalDate data, LocalTime oraInizio, LocalTime oraFine) {  }
}