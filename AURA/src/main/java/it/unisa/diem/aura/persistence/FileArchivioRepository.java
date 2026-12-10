package it.unisa.diem.aura.persistence;

import it.unisa.diem.aura.exceptions.PersistenzaException;
import it.unisa.diem.aura.exceptions.ValidazioneException;
import it.unisa.diem.aura.model.ArchivioDati;
import it.unisa.diem.aura.model.Aula;
import it.unisa.diem.aura.model.Docente;
import it.unisa.diem.aura.model.Prenotazione;
import it.unisa.diem.aura.model.TipoAttivita;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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
        this.directoryArchivio = Objects.requireNonNull(directoryArchivio, "La directory dell'archivio non può essere nulla.");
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
     * @throws PersistenzaException Se i file sono parziali, corrotti, illeggibili o violano i vincoli di integrità.
     */
    @Override
    public ArchivioDati caricaArchivio() throws PersistenzaException {
        Path fileAule = directoryArchivio.resolve(FILE_AULE);
        Path fileDocenti = directoryArchivio.resolve(FILE_DOCENTI);
        Path filePrenotazioni = directoryArchivio.resolve(FILE_PRENOTAZIONI);

        boolean esisteAule = Files.exists(fileAule);
        boolean esisteDocenti = Files.exists(fileDocenti);
        boolean esistePrenotazioni = Files.exists(filePrenotazioni);

        int presenti = (esisteAule ? 1 : 0) + (esisteDocenti ? 1 : 0) + (esistePrenotazioni ? 1 : 0);
        if (presenti == 0) {
            return new ArchivioDati();
        }
        if (presenti < 3) {
            throw new PersistenzaException(
                    "Archivio incompleto: devono essere presenti tutti e tre i file ("
                            + FILE_AULE + ", " + FILE_DOCENTI + ", " + FILE_PRENOTAZIONI + ")."
            );
        }

        ArchivioDati archivio = new ArchivioDati();
        archivio.getAule().clear();
        archivio.getDocenti().clear();

        // 1. Caricamento aule.csv: codice;nome;edificio;piano;capienza
        try (BufferedReader reader = Files.newBufferedReader(fileAule, StandardCharsets.UTF_8)) {
            String riga;
            int numRiga = 0;
            while ((riga = reader.readLine()) != null) {
                numRiga++;
                if (numRiga == 1 && riga.startsWith("codice;")) {
                    continue;
                }
                if (riga.trim().isEmpty()) {
                    continue;
                }
                String[] campi = riga.split(";", -1);
                if (campi.length != 5) {
                    throw new PersistenzaException("Numero di colonne non valido in " + FILE_AULE + " alla riga " + numRiga);
                }

                String codiceRaw = campi[0].trim();
                if (codiceRaw.isEmpty()) {
                    throw new PersistenzaException("Codice aula mancante in " + FILE_AULE + " alla riga " + numRiga);
                }
                String codice = Aula.normalizzaCodice(codiceRaw);
                if (archivio.getAule().containsKey(codice)) {
                    throw new PersistenzaException("Codice aula duplicato in " + FILE_AULE + ": " + codice);
                }

                String nome = campi[1].trim();
                String edificio = campi[2].trim();
                int piano;
                int capienza;
                try {
                    piano = Integer.parseInt(campi[3].trim());
                    capienza = Integer.parseInt(campi[4].trim());
                } catch (NumberFormatException e) {
                    throw new PersistenzaException("Piano o capienza non numerici in " + FILE_AULE + " alla riga " + numRiga, e);
                }

                try {
                    archivio.getAule().put(codice, new Aula(codiceRaw, nome, edificio, piano, capienza));
                } catch (ValidazioneException e) {
                    throw new PersistenzaException("Dati aula non validi in " + FILE_AULE + " alla riga " + numRiga, e);
                }
            }
        } catch (PersistenzaException e) {
            throw e;
        } catch (IOException e) {
            throw new PersistenzaException("Errore di lettura su " + FILE_AULE, e);
        }

        // 2. Caricamento docenti.csv: email;cognome;nome
        try (BufferedReader reader = Files.newBufferedReader(fileDocenti, StandardCharsets.UTF_8)) {
            String riga;
            int numRiga = 0;
            while ((riga = reader.readLine()) != null) {
                numRiga++;
                if (numRiga == 1 && riga.startsWith("email;")) {
                    continue;
                }
                if (riga.trim().isEmpty()) {
                    continue;
                }
                String[] campi = riga.split(";", -1);
                if (campi.length != 3) {
                    throw new PersistenzaException("Numero di colonne non valido in " + FILE_DOCENTI + " alla riga " + numRiga);
                }

                String email = Docente.normalizzaEmail(campi[0].trim());
                if (archivio.getDocenti().containsKey(email)) {
                    throw new PersistenzaException("E-mail docente duplicata in " + FILE_DOCENTI + ": " + email);
                }

                String cognome = campi[1].trim();
                String nome = campi[2].trim();
                archivio.getDocenti().put(email, new Docente(nome, cognome, email));
            }
        } catch (PersistenzaException e) {
            throw e;
        } catch (IOException e) {
            throw new PersistenzaException("Errore di lettura su " + FILE_DOCENTI, e);
        }

        // 3. Caricamento prenotazioni.csv: id;idSerie;codiceAula;emailDocente;tipoAttivita;denominazione;data;oraInizio;oraFine
        List<Prenotazione> prenotazioni = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(filePrenotazioni, StandardCharsets.UTF_8)) {
            String riga;
            int numRiga = 0;
            while ((riga = reader.readLine()) != null) {
                numRiga++;
                if (numRiga == 1 && riga.startsWith("id;")) {
                    continue;
                }
                if (riga.trim().isEmpty()) {
                    continue;
                }
                String[] campi = riga.split(";", -1);
                if (campi.length != 9) {
                    throw new PersistenzaException("Numero di colonne non valido in " + FILE_PRENOTAZIONI + " alla riga " + numRiga);
                }

                String id = campi[0].trim();
                String idSerie = campi[1].trim().isEmpty() ? null : campi[1].trim();
                String codiceAula = Aula.normalizzaCodice(campi[2].trim());
                String emailDocente = Docente.normalizzaEmail(campi[3].trim());

                Aula aula = archivio.getAule().get(codiceAula);
                if (aula == null) {
                    throw new PersistenzaException("Riferimento ad aula inesistente (" + codiceAula + ") alla riga " + numRiga);
                }

                Docente docente = archivio.getDocenti().get(emailDocente);
                if (docente == null) {
                    throw new PersistenzaException("Riferimento a docente inesistente (" + emailDocente + ") alla riga " + numRiga);
                }

                TipoAttivita tipoAttivita;
                try {
                    tipoAttivita = TipoAttivita.valueOf(campi[4].trim().toUpperCase());
                } catch (IllegalArgumentException e) {
                    throw new PersistenzaException("Tipo attività non valido alla riga " + numRiga, e);
                }

                String denominazione = campi[5].trim();

                LocalDate data;
                LocalTime oraInizio;
                LocalTime oraFine;
                try {
                    data = LocalDate.parse(campi[6].trim());
                    oraInizio = LocalTime.parse(campi[7].trim());
                    oraFine = LocalTime.parse(campi[8].trim());
                } catch (RuntimeException e) {
                    throw new PersistenzaException("Formato data/ora non valido alla riga " + numRiga, e);
                }

                prenotazioni.add(new Prenotazione(
                        id,
                        idSerie,
                        aula,
                        docente,
                        tipoAttivita,
                        denominazione,
                        data,
                        oraInizio,
                        oraFine
                ));
            }
        } catch (PersistenzaException e) {
            throw e;
        } catch (IOException e) {
            throw new PersistenzaException("Errore di lettura su " + FILE_PRENOTAZIONI, e);
        }

        archivio.aggiungiPrenotazioni(prenotazioni);
        return archivio;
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
    public void salvaArchivio(ArchivioDati archivio)throws PersistenzaException {
        Objects.requireNonNull(archivio, "L'archivio da salvare non può essere nullo.");

        Path targetAule = directoryArchivio.resolve(FILE_AULE);
        Path targetDocenti = directoryArchivio.resolve(FILE_DOCENTI);
        Path targetPrenotazioni = directoryArchivio.resolve(FILE_PRENOTAZIONI);

        List<Path> temporanei = new ArrayList<>();

        try {
            Files.createDirectories(directoryArchivio);

            Path tempAule = Files.createTempFile(directoryArchivio, FILE_AULE + ".", ".tmp");
            temporanei.add(tempAule);
            try (BufferedWriter writer = Files.newBufferedWriter(tempAule, StandardCharsets.UTF_8)) {
                writer.write("codice;nome;edificio;piano;capienza");
                writer.newLine();
                for (Aula aula : archivio.getAule().values()) {
                    writer.write(pulisciCampo(aula.getCodice())
                            + ";" + pulisciCampo(aula.getNome())
                            + ";" + pulisciCampo(aula.getEdificio())
                            + ";" + aula.getPiano()
                            + ";" + aula.getCapienza());
                    writer.newLine();
                }
            }

            Path tempDocenti = Files.createTempFile(directoryArchivio, FILE_DOCENTI + ".", ".tmp");
            temporanei.add(tempDocenti);
            try (BufferedWriter writer = Files.newBufferedWriter(tempDocenti, StandardCharsets.UTF_8)) {
                writer.write("email;cognome;nome");
                writer.newLine();
                for (Docente docente : archivio.getDocenti().values()) {
                    writer.write(pulisciCampo(docente.getEmail())
                            + ";" + pulisciCampo(docente.getCognome())
                            + ";" + pulisciCampo(docente.getNome()));
                    writer.newLine();
                }
            }

            Path tempPrenotazioni = Files.createTempFile(directoryArchivio, FILE_PRENOTAZIONI + ".", ".tmp");
            temporanei.add(tempPrenotazioni);
            try (BufferedWriter writer = Files.newBufferedWriter(tempPrenotazioni, StandardCharsets.UTF_8)) {
                writer.write("id;idSerie;codiceAula;emailDocente;tipoAttivita;denominazione;data;oraInizio;oraFine");
                writer.newLine();
                for (Prenotazione p : archivio.getPrenotazioni()) {
                    String idSerie = (p.getIdSerie() != null) ? p.getIdSerie() : "";
                    writer.write(pulisciCampo(p.getId())
                            + ";" + pulisciCampo(idSerie)
                            + ";" + pulisciCampo(p.getCodiceAula())
                            + ";" + pulisciCampo(p.getEmailDocente())
                            + ";" + pulisciCampo(p.getTipoAttivita().name())
                            + ";" + pulisciCampo(p.getDenominazione())
                            + ";" + p.getData()
                            + ";" + p.getOraInizio()
                            + ";" + p.getOraFine());
                    writer.newLine();
                }
            }

            sostituisciAtomicamente(tempAule, targetAule);
            temporanei.remove(tempAule);

            sostituisciAtomicamente(tempDocenti, targetDocenti);
            temporanei.remove(tempDocenti);

            sostituisciAtomicamente(tempPrenotazioni, targetPrenotazioni);
            temporanei.remove(tempPrenotazioni);
        } catch (IOException e) {
            throw new PersistenzaException("Errore durante il salvataggio CSV dell'archivio in " + directoryArchivio, e);
        } finally {
            for (Path temp : temporanei) {
                try {
                    Files.deleteIfExists(temp);
                } catch (IOException ignored) {
                }
            }
        }
    }

    /**
     * @brief Sposta un file temporaneo sul percorso di destinazione in modo atomico quando supportato.
     *
     * Tenta prima la sostituzione atomica tramite {@link StandardCopyOption#ATOMIC_MOVE}; se il
     * filesystem non lo supporta, ripiega su una sostituzione standard con sovrascrittura.
     *
     * @pre sorgente != null && destinazione != null
     * @param[in] sorgente Percorso del file temporaneo già scritto e chiuso.
     * @param[in] destinazione Percorso del file CSV definitivo da sostituire.
     * @throws IOException Se l'operazione di spostamento fallisce.
     */
    private void sostituisciAtomicamente(Path sorgente, Path destinazione) throws IOException {
        try {
            Files.move(
                    sorgente,
                    destinazione,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
            );
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(sorgente, destinazione, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /**
     * @brief Pulisce un campo testuale per evitare che contenga punti e virgola o andate a capo.
     *
     * @param[in] valore Stringa da scrivere nel file CSV.
     * @return Stringa ripulita (mai nulla).
     */
    private String pulisciCampo(String valore) {
        if (valore == null) {
            return "";
        }
        return valore.replace(";", ",").replace("\r", " ").replace("\n", " ").trim();
    }
}