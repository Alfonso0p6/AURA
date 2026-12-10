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
        this.nome = (nome == null) ? null : nome.trim();
        this.cognome = (cognome == null) ? null : cognome.trim();
        this.email = normalizzaEmail(email);
    }
    /**
     * @brief Normalizza l'indirizzo e-mail rimuovendo gli spazi superflui e convertendolo in minuscolo.
     *
     * @param[in] email Indirizzo e-mail grezzo.
     * @return L'indirizzo e-mail normalizzato.
     */
    public static String normalizzaEmail(String email) {
        if (email == null) {
            return null;
        }
        return email.trim().toLowerCase();
    }

    /**
     * @brief Restituisce il nome del docente.
     * @return Il nome del docente.
     */
    public String getNome(){
        return this.nome;
    }

    /**
     * @brief Imposta o aggiorna il nome del docente.
     * @pre nome != null && !nome.trim().isEmpty()
     * @param[in] nome Nuovo nome del docente.
     */
    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Il nome del docente non può essere nullo o vuoto.");
        }
        this.nome = nome.trim();
    }

    /**
     * @brief Restituisce il cognome del docente.
     * @return Il cognome del docente.
     */
    public String getCognome() {
        return this.cognome;
    }

    /**
     * @brief Imposta o aggiorna il cognome del docente.
     * @pre cognome != null && !cognome.trim().isEmpty()
     * @param[in] cognome Nuovo cognome del docente.
     */
    public void setCognome(String cognome){
        if (cognome == null || cognome.trim().isEmpty()) {
            throw new IllegalArgumentException("Il cognome del docente non può essere nullo o vuoto.");
        }
        this.cognome = cognome.trim();
    }

    /**
     * @brief Restituisce l'indirizzo e-mail del docente.
     * @return L'e-mail del docente.
     */
    public String getEmail(){
        return this.email;
    }

/**
     * @brief Comparatore per l'ordinamento naturale dei docenti.
     *
     * L'ordinamento viene effettuato in base al cognome in ordine alfabetico;
     * in caso di omonimia, il confronto avviene sul nome e, a parità di entrambi,
     * sull'indirizzo e-mail istituzionale.
     *
     * @pre other != null
     * @param[in] other Il docente da confrontare con l'istanza corrente.
     * @return Un valore negativo se questo docente precede l'altro, zero se uguali, positivo altrimenti.
     */
    @Override
    public int compareTo(Docente other) {
        int cmpCognome = this.cognome.compareToIgnoreCase(other.cognome);
        if (cmpCognome != 0) {
            return cmpCognome;
        }

        int cmpNome = this.nome.compareToIgnoreCase(other.nome);
        if (cmpNome != 0) {
            return cmpNome;
        }

        return this.email.compareToIgnoreCase(other.email);
    }

    /**
     * @brief Verifica l'uguaglianza tra due docenti in base al loro identificativo univoco (e-mail).
     * @param[in] o Oggetto da confrontare.
     * @return true se i docenti corrispondono, false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Docente other = (Docente) o;
        return Objects.equals(this.email, other.email);
    }

    /**
     * @brief Restituisce il codice hash del docente basato sull'e-mail.
     * @return Valore hash dell'oggetto.
     */
    @Override
    public int hashCode() {
        return Objects.hashCode(email);
    }

    /**
     * @brief Restituisce una rappresentazione testuale del docente.
     * @return Stringa formattata con dati anagrafici e di contatto.
     */
    @Override
    public String toString() {
        return cognome + " " + nome + " (" + email + ")";
    }
}
