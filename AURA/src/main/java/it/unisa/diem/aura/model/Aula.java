package it.unisa.diem.aura.model;

/**
 * @class Aula
 * @brief Modella un'aula universitaria gestita dall'applicazione.
 *
 * Incapsula lo stato di un'aula (codice univoco, nome, edificio, piano e capienza)
 * garantendo che il codice identificativo sia sempre normalizzato in caratteri
 * maiuscoli e privo di spazi superflui.
 *
 * @invariant codice != null && !codice.isBlank() && codice.equals(codice.trim().toUpperCase())
 * @invariant nome != null && !nome.isBlank()
 * @invariant edificio != null && !edificio.isBlank()
 * @invariant capienza > 0
 */
public class Aula {

    private String codice;   ///< Codice identificativo univoco dell'aula (normalizzato in maiuscolo).
    private String nome;     ///< Denominazione descrittiva dell'aula.
    private String edificio; ///< Edificio o plesso universitario in cui è ubicata l'aula.
    private int piano;       ///< Numero del piano dell'edificio (può essere negativo per seminterrati).
    private int capienza;    ///< Numero massimo di posti disponibili nell'aula (strettamente positivo).

    /**
     * @brief Costruttore parametrico dell'entità Aula.
     *
     * Inizializza una nuova istanza di Aula applicando la normalizzazione
     * al codice identificativo fornito.
     *
     * @pre codice != null && !codice.isBlank()
     * @pre nome != null && !nome.isBlank()
     * @pre edificio != null && !edificio.isBlank()
     * @pre capienza > 0
     * @post getCodice().equals(normalizzaCodice(codice))
     *
     * @param[in] codice   Codice identificativo univoco dell'aula.
     * @param[in] nome     Nome o denominazione dell'aula.
     * @param[in] edificio Edificio in cui si trova l'aula.
     * @param[in] piano    Piano dell'edificio in cui si trova l'aula.
     * @param[in] capienza Capienza massima in numero di posti (deve essere > 0).
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza) { ... }

}