package it.unisa.diem.aura.model;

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
    private String edificio; ///< Edificio o plesso universitario in cui è ubicata l'aula.
    private int piano;       ///< Numero del piano dell'edificio (può essere negativo per seminterrati).
    private int capienza;    ///< Numero massimo di posti disponibili nell'aula (strettamente positivo).

    /**
     * @brief Costruttore parametrico dell'entità Aula.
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
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza) { 
        if (codice == null || codice.trim().isEmpty()) {
            throw new IllegalArgumentException("Il codice dell'aula non può essere nullo o vuoto.");
        }
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Il nome dell'aula non può essere nullo o vuoto.");
        }
        if (edificio == null || edificio.trim().isEmpty()) {
            throw new IllegalArgumentException("L'edificio dell'aula non può essere nullo o vuoto.");
        }
        if (capienza <= 0) {
            throw new IllegalArgumentException("La capienza dell'aula deve essere strettamente maggiore di zero.");
        }

        this.codice = normalizzaCodice(codice);
        this.nome = nome.trim();
        this.edificio = edificio.trim();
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
    public static String normalizzaCodice(String codice) { 
        if (codice == null || codice.trim().isEmpty()) {
            throw new IllegalArgumentException("Il codice da normalizzare non può essere nullo o vuoto.");
        }
        return codice.trim().toUpperCase();
    }

    /**
     * @brief Restituisce il codice identificativo univoco dell'aula.
     * @return Codice normalizzato in maiuscolo dell'aula.
     */
    public String getCodice() { 
        return codice;
    }

    /**
     * @brief Restituisce il nome dell'aula.
     * @return Nome dell'aula.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Aggiorna il nome dell'aula.
     * @pre nome != null && !nome.trim().isEmpty()
     * @param[in] nome Nuovo nome da assegnare all'aula.
     */
    public void setNome(String nome) { 
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Il nome dell'aula non può essere nullo o vuoto.");
        }
        this.nome = nome;
    }

    /**
     * @brief Restituisce l'edificio in cui è situata l'aula.
     * @return Denominazione dell'edificio.
     */
    public String getEdificio() { 
        return edificio;
    }

    /**
     * @brief Aggiorna l'edificio in cui è situata l'aula.
     * @pre edificio != null && !edificio.trim().isEmpty()
     * @param[in] edificio Nuovo edificio da assegnare all'aula.
     */
    public void setEdificio(String edificio) {
        if (edificio == null || edificio.trim().isEmpty()) {
            throw new IllegalArgumentException("L'edificio dell'aula non può essere nullo o vuoto.");
        }
        this.edificio = edificio.trim();
    }

    /**
     * @brief Restituisce il piano dell'edificio in cui si trova l'aula.
     * @return Numero del piano.
     */
    public int getPiano() { 
        return piano;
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
        return capienza;
    }

    /**
     * @brief Aggiorna la capienza massima dell'aula.
     * @pre capienza > 0
     * @param[in] capienza Nuova capienza massima (strettamente positiva).
     */
    public void setCapienza(int capienza) { 
        if (capienza <= 0) {
            throw new IllegalArgumentException("La capienza dell'aula deve essere strettamente maggiore di zero.");
        }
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
        return Objects.equals(codice, aula.codice);
    }

    /**
     * @brief Calcola il codice hash dell'aula coerentemente con equals().
     * @return Valore hash calcolato a partire dal codice identificativo dell'aula.
     */
    @Override
    public int hashCode() { 
        return Objects.hash(codice);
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
