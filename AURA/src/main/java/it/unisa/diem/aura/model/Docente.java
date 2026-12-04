package it.unisa.diem.aura.model;

import java.util.Objects;

/**
 * @class Docente
 * @brief Modella un docente universitario gestito dall'applicazione.
 *
 * Incapsula lo stato di un docente (nome, cognome e indirizzo e-mail)
 * garantendo che l'indirizzo di posta elettronica sia sempre normalizzato
 * in caratteri minuscoli e privo di spazi superflui.
 *
 * @invariant nome != null && !nome.isBlank()
 * @invariant cognome != null && !cognome.isBlank()
 * @invariant email != null && !email.isBlank()
 */
public class Docente {
    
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
        if (nome == null || nome.isBlank()) {
            throw new ValidazioneException("Il nome del docente non può essere vuoto");
        }
        if (cognome == null || cognome.isBlank()) {
            throw new ValidazioneException("Il cognome del docente non può essere vuoto");
        }
        if (email == null || email.isBlank()) {
            throw new ValidazioneException("L'e-mail del docente non può essere vuota");
        }
        
        this.nome = nome.trim();
        this.cognome = cognome;
        this.email = email;
    }
    /**
     * @brief Normalizza l'indirizzo e-mail rimuovendo gli spazi superflui e convertendolo in minuscolo.
     *
     * @param[in] email Indirizzo e-mail grezzo.
     * @return L'indirizzo e-mail normalizzato.
     */
    public static String normalizzaEmail(String email) {
        if (email == null) {
            return "";
        }
        return email.trim().toLowerCase();
    }

    /**
     * @brief Restituisce il nome del docente.
     * @return Il nome del docente.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Imposta o aggiorna il nome del docente.
     * @pre nome != null && !nome.isBlank()
     * @param[in] nome Nuovo nome del docente.
     */
    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new ValidazioneException("Il nome non può essere vuoto o nullo.");
        }
        this.nome = nome.trim();
    }

    /**
     * @brief Restituisce il cognome del docente.
     * @return Il cognome del docente.
     */
    public String getCognome() {
        return cognome;
    }

    /**
     * @brief Imposta o aggiorna il cognome del docente.
     * @pre cognome != null && !cognome.isBlank()
     * @param[in] cognome Nuovo cognome del docente.
     */
    public void setCognome(String cognome) {
        if (cognome == null || cognome.isBlank()) {
            throw new ValidazioneException("Il cognome non può essere vuoto o nullo.");
        }
        this.cognome = cognome.trim();
    }

    /**
     * @brief Restituisce l'indirizzo e-mail del docente.
     * @return L'e-mail del docente.
     */
    public String getEmail() {
        return email;
    }
}
