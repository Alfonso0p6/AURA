package it.unisa.diem.aura.model;

/**
 * @enum TipoAttivita
 * @brief Rappresenta la tipologia di attività associata a una prenotazione.
 *
 * Enumera le categorie predefinite di attività che possono essere associate
 * alle prenotazioni all'interno dell'applicazione.
 */
public enum TipoAttivita {

    LEZIONE,     ///< Attività didattica frontale (Lezione).
    ESAME,       ///< Prova d'esame o verifica del profitto.
    RICEVIMENTO, ///< Ricevimento studenti o attività di tutoraggio.
    SEMINARIO,   ///< Seminario o evento formativo/scientifico.
    RIUNIONE,    ///< Riunione istituzionale, di dipartimento o gruppo.
    LABORATORIO, ///< Attività pratica o esercitazione in laboratorio.
    ALTRO        ///< Altra tipologia di attività non compresa nelle precedenti.

}
