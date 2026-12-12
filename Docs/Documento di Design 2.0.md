# DOCUMENTO DI DESIGN

## Indice

* [1. Architettura del sistema](#1-architettura-del-sistema)
  * [1.2 Struttura dei Package, coesione accoppiamento e dipendenze](#12-struttura-dei-package-coesione-accoppiamento-e-dipendenze)
  * [1.3 Diagramma dei package](#13-diagramma-dei-package)
* [2. Diagrammi delle classi](#2diagrammi-delle-classi)
  * [Package View](#package-view)
  * [Diagramma delle classi del package Model](#diagramma-delle-classi-del-package-model)
  * [Diagramma delle classi del package Controller](#diagramma-delle-classi-del-package-controller)
  * [Diagramma delle classi del package Exceptions](#diagramma-delle-classi-del-package-exceptions)
  * [Diagramma delle classi del package Persistence](#diagramma-delle-classi-del-package-persistence)
  * [Diagramma delle classi del package Service](#diagramma-delle-classi-del-package-service)
  * [Diagramma delle classi del package App](#diagramma-delle-classi-del-package-app)
* [Principi applicati](#principi-applicati)
  * [I 5 punti SOLID](#i-5-punti-solid)
  * [Altri principi applicati](#altri-principi-applicati)
* [3. Diagrammi di sequenza](#3-diagrammi-di-sequenza)
  * [Inserimento di una Prenotazione Ricorrente](#inserimento-di-una-prenotazione-ricorrente)
  * [Cancellazione di un’aula con Eliminazione a Cascata](#cancellazione-di-unaula-con-eliminazione-a-cascata)
  * [Modifica delle Occorrenze Future di una Serie Ricorrente](#modifica-delle-occorrenze-future-di-una-serie-ricorrente)
* [4. Design dell’interfaccia utente](#4-design-dellinterfaccia-utente)


# 1\. Architettura del sistema

Coerentemente con i requisiti funzionali e non funzionali dell'applicazione desktop, il sistema adotta il pattern architetturale Model-View-Controller (MVC) esteso con un modulo di Service e un modulo di Persistence. Il sistema è sviluppato in Java con interfaccia grafica JavaFX (NF-01), build automatizzata tramite Maven e test unitari/di integrazione con JUnit (NF-08).  
Questa struttura risponde direttamente al principio di Separazione delle Preoccupazioni, disaccoppiando l'interfaccia grafica dalle regole di dominio e dai meccanismi di memorizzazione. L'isolamento della logica di dominio da JavaFX consente di eseguire i test unitari e di integrazione automatizzati tramite JUnit su tutte le classi non GUI.

* **Model:** Rappresenta lo stato e le entità fondamentali del dominio universitario, incapsulando la normalizzazione sintattica degli identificativi (codice aula in maiuscolo, e-mail docente in minuscolo), i controlli di integrità referenziale dell'archivio (ArchivioDati) e la logica di confronto temporale.  
* **View:** È costituita esclusivamente da file dichiarativi FXML e fogli di stile CSS, suddivisi nella finestra principale a schede (Prenotazioni, Aule, Docenti) e nelle finestre di dialogo per la conferma o la segnalazione di errore. La view è completamente priva di logica applicativa.   
* **Controller:** Media tra la view e i servizi applicativi. Intercetta gli eventi dell’operatore della segreteria, invoca i metodi dei servizi, aggiorna le ObservableList collegate alle TableView e alle ListView e traduce le eccezioni di dominio e persistenza in finestre di dialogo (Alert) per il feedback all'operatore.  
* **Exceptions:** Definisce la gerarchia delle eccezioni di dominio e persistenza.  
* **Service:** Scompone la logica applicativa in servizi specializzati per ciascuna area funzionale, affiancati da componenti trasversali dedicati alla validazione (ValidatoreDominio) e al rilevamento delle sovrapposizioni orarie (GestoreConflitti).  
* **Persistence:** Astrae il salvataggio e il caricamento su file locale tramite l'interfaccia ArchivioRepository e la sua implementazione FileArchivioRepository (basata su tre file CSV), risolve i percorsi di sistema tramite AppPaths e gestisce il blocco esclusivo contro l'avvio di istanze concorrenti sullo stesso archivio tramite InstanceLockManager.  
* **App:** Contiene la classe MainApp (punto di ingresso JavaFX) e la guardia di avvio (SingleInstanceGuard), che coordina la sequenza di avvio: acquisisce il lock sull'istanza, carica l'archivio iniziale da file, istanzia i servizi e collega i controller alla vista principale.

## 1.2 Struttura dei Package, coesione accoppiamento e dipendenze

| Package | Coesione | Accoppiamento | Dipendenze |
| :---- | :---- | :---- | :---- |
| **Model** | Funzionale | Nullo | Nessuna |
| **View** | Funzionale | Nullo | Nessuna |
| **Controller** | Funzionale  | Per Dati | view, service, model, exceptions |
| **Exceptions** | Logica | Nullo | Nessuna |
| **Service** | Funzionale | Per Dati  | persistence, model, exceptions |
| **Persistence** | Funzionale | Per Dati | model, exceptions |
| **App** | Procedurale  | Di Controllo | model, exceptions, controller, view, persistence, service |

## 

## 1.3 Diagramma dei package

![DiagrammaDeiPackage](imgs/DiagrammaDeiPackage.svg)

# 2.Diagrammi delle classi

## Package View

**Nota:** Il package View non ha un diagramma delle classi in quanto contiene solo file FXML e CSS, senza logica applicativa.  
**Ruolo:** Rappresenta il componente View del pattern MVC. Contiene esclusivamente le definizioni dichiarative dell'interfaccia utente in formato FXML (mainView.fxml, auleView.fxml, docentiView.fxml, prenotazioniView.fxml) e il relativo foglio di stile (style.css).  
**Coesione:** Funzionale. Separa nettamente la struttura grafica e il layout dall'implementazione del comportamento dell’applicazione in Java, facilitando modifiche estetiche senza impattare la logica applicativa.  
**Accoppiamento:** Nullo. È collegato esclusivamente con controller tramite l'attributo fx:controller. Non possiede alcuna dipendenza diretta verso model, service, persistence o app.

## Diagramma delle classi del package Model
![DiagrammaModel](imgs/DiagrammaModel.svg)

* **Ruolo:** Definisce le entità fondamentali del dominio applicativo, le relative associazioni e il contenitore aggregato dei dati gestiti in memoria. Incapsula lo stato delle entità, le regole di normalizzazione sintattica (delegando i controlli formali di dominio a ValidatoreDominio), la verifica di integrità referenziale (ArchivioDati.verificaIntegrita()), il rilevamento delle sovrapposizioni e i criteri di ordinamento (Comparable su Docente e Prenotazione), privilegiando la composizione (ArchivioDati) rispetto all'ereditarietà.  
* **Coesione:** Funzionale. Ciascuna classe raggruppa gli attributi di un elemento del dominio applicativo e le operazioni che manipolano tali dati.  
* **Accoppiamento:** Nullo verso gli altri package restando totalmente indipendente rispetto a UI e persistenza, con elevato riutilizzo da parte di controller, service e persistence.

## Diagramma delle classi del package Controller

![DiagrammaController](imgs/DiagrammaController.svg)

* **Ruolo:** Gestisce la logica di presentazione intercettando gli input dell'utente dalla view, invocando i servizi applicativi e aggiornando i componenti grafici. Il package è scomposto in un coordinatore principale (MainController, che all'avvio attiva la scheda Prenotazioni) e tre sub-controller dedicati alle singole schede operative (AulaController, DocenteController, PrenotazioneController).  
* **Coesione:** Funzionale a livello di package. Coordina esclusivamente l'interazione uomo-macchina. Internamente, ciascun controller presenta coesione comunicazionale in quanto i suoi gestori (on...) operano sullo stesso insieme di controlli grafici della rispettiva schermata.   
* **Accoppiamento:** Per dati verso service — AulaController e DocenteController sono associati anche a PrenotazioneService per il conteggio delle prenotazioni collegate prima delle eliminazioni a cascata, mentre PrenotazioneController è associato anche ad AulaService e DocenteService per risolvere i riferimenti testuali inseriti nel form — verso model e verso exceptions; accoppiamento bidirezionale con view e nessun accoppiamento con persistence.

## Diagramma delle classi del package Exceptions

![DiagrammaExceptions](imgs/DiagrammaExceptions.svg)  

**Ruolo:** Definisce la gerarchia di eccezioni unchecked personalizzate per segnalare e propagare in modo controllato gli errori di dominio o di accesso ai dati (DominioException, da cui ereditano ValidazioneException, ConflittoPrenotazioneException, EntitaNonTrovataException e PersistenzaException).

**Coesione:** Logica. Gli elementi sono raggruppati perché appartengono alla stessa categoria concettuale (la gestione degli errori), pur essendo destinati a essere sollevati in contesti operativi eterogenei (validazione dell'input, conflitti temporali o errori di I/O su file). 

**Accoppiamento:** Nullo (estende esclusivamente la classe standard RuntimeException di Java), è referenziato da persistence e service per il lancio delle eccezioni e da app e controller per l'intercettazione.

## Diagramma delle classi del package Persistence

![DiagrammaPersistence](imgs/DiagrammaPersistence.svg)

**Ruolo:** Gestisce la memorizzazione permanente di ArchivioDati su file system e impedisce l'avvio simultaneo di più istanze dell'applicazione. Espone l'interfaccia ArchivioRepository, implementata da FileArchivioRepository tramite la gestione di tre file CSV dedicati (aule.csv, docenti.csv, prenotazioni.csv con codifica UTF-8), risolve i percorsi di sistema tramite la classe di utilità AppPaths (%APPDATA%/AURA su Windows, ~/Library/Application Support/AURA su macOS, ~/.local/share/aura su Linux) e garantisce l'accesso esclusivo all'archivio attraverso InstanceLockManager (FileChannel e FileLock su aura.lock).  
**Coesione:** Funzionale. Tutti i componenti del package collaborano al perseguimento di un unico compito ben definito: garantire l'affidabilità, l'atomicità e l'accesso esclusivo ai dati persistiti su disco.   
**Accoppiamento:** Per dati; dipende unicamente da model e da exceptions, nascondendo i dettagli tecnici dietro l'interfaccia pubblica ArchivioRepository.

## Diagramma delle classi del package Service

![DiagrammaService](imgs/DiagrammaService.svg)

**Ruolo:** Costituisce il livello di logica applicativa (*Service Layer*). Coordina i casi d'uso principali tramite AulaService, DocenteService e PrenotazioneService, delegando i controlli formali e temporali a ValidatoreDominio e il rilevamento delle sovrapposizioni a GestoreConflitti. Entrambi PrenotazioneService e ValidatoreDominio incapsulano un riferimento a java.time.Clock. Gestisce inoltre la sincronizzazione tra lo stato in memoria (ArchivioDati) e la persistenza (ArchivioRepository), occupandosi delle situazioni di errore.

**Coesione:** Funzionale: ogni classe del package assolve a un preciso compito di dominio (validazione centralizzata in ValidatoreDominio, controllo delle sovrapposizioni in GestoreConflitti, gestione delle singole entità nei rispettivi service).

**Accoppiamento:** Per dati; dipende da model, persistence ed exceptions. Interagisce esclusivamente con l'interfaccia ArchivioRepository.

## Diagramma delle classi del package App

![DiagrammaApp](imgs/DiagrammaApp.svg) 

**Ruolo:** Punto di ingresso dell'applicazione JavaFX. Gestisce l'esecuzione del programma (start/stop), delega a SingleInstanceGuard la verifica di singola istanza, coordina il caricamento iniziale dell'archivio (ArchivioRepository e ArchivioDati) e inizializza il controller principale (MainController). 

**Coesione:** Procedurale. Le operazioni di avvio devono essere eseguite secondo una sequenza ordinata: verifica e acquisizione del lock, caricamento dell'archivio, istanziazione dei componenti applicativi e avvio della vista principale; internamente, SingleInstanceGuard presenta invece coesione funzionale, essendo dedicata esclusivamente al controllo dell'univocità dell'istanza. 

**Accoppiamento:** Di controllo verso gli altri package, poiché istanzia e coordina i componenti del sistema all'avvio. MainApp è associata direttamente a SingleInstanceGuard, ArchivioRepository, ArchivioDati e MainController mentre nessun modulo dipende da app.

# Principi applicati:

## I 5 punti SOLID:

* **Single Responsibility Principle (SRP):** Assegna a ogni classe un compito unico e circoscritto (ValidatoreDominio per i vincoli formali e di dominio, GestoreConflitti per le sovrapposizioni orarie e InstanceLockManager per il lock di processo).   
* **Open/Closed Principle (OCP):** Rende il sistema aperto alle estensioni ma chiuso alle modifiche: è possibile introdurre nuove tipologie di errore estendendo DominioException oppure nuove strategie di memorizzazione implementando ArchivioRepository (ad esempio per passare da file a database) senza dover modificare il codice esistente dei servizi applicativi e dei controller.   
* **Liskov Substitution Principle (LSP):** Permette di usare le classi derivate al posto dei rispettivi supertipi senza alterare il comportamento del programma: FileArchivioRepository è intercambiabile con l'interfaccia ArchivioRepository, così come tutte le eccezioni specifiche.  
* **Interface Segregation Principle (ISP):** Mantiene le interfacce minimali e mirate, come ArchivioRepository, che espone ai servizi esclusivamente le operazioni caricaArchivio() e salvaArchivio() nascondendo i dettagli tecnici di I/O.   
* **Dependency Inversion Principle (DIP):** Fa dipendere i moduli di alto livello (AulaService, DocenteService, PrenotazioneService) dall'astrazione ArchivioRepository anziché dall'implementazione concreta FileArchivioRepository, e disaccoppia PrenotazioneService e ValidatoreDominio dall'orologio di sistema mediante l'utilizzo di java.time.Clock. 

## Altri principi applicati:

* **Separation of Concerns:** Disaccoppia l'interfaccia grafica (view, controller), la logica applicativa (service), il dominio (model) e la memorizzazione (persistence) tramite il pattern MVC a strati, facilitando i test JUnit senza dipendenze da JavaFX.   
* **Principio di Robustezza:** Protegge l'integrità dei dati tramite lock esclusivo tra processi, ripristino dello stato in memoria in caso di errore di persistenza, validazione preventiva prima di ogni scrittura e blocco immediato all'avvio in caso di istanza già attiva.  
    
* **KISS (Keep It Simple, Stupid):** Mantiene la progettazione lineare e priva di sovrastrutture inutili, suddividendo la gestione dell'interfaccia nei sub-controller di scheda (AulaController, DocenteController, PrenotazioneController) e gestendo le serie ricorrenti tramite un semplice identificativo condiviso (idSerie) sulle singole occorrenze anziché introdurre meccanismi complessi.   
* **DRY (Don't Repeat Yourself):** Evita la duplicazione definendo i criteri di ordinamento una sola volta nelle classi Docente e Prenotazione tramite Comparable.   
* **YAGNI (You Aren't Going to Need It):** Limita l'architettura alle sole astrazioni e funzionalità effettivamente richieste dalla specifica, evitando complessità speculative: ad esempio, Aula non implementa Comparable poiché non è prescritto alcun ordinamento naturale per le aule (l'ordinamento alfabetico per codice è applicato in AulaService), e la persistenza resta confinata su file locale senza predisporre infrastrutture superflue.   
* **Information Hiding e Incapsulamento:** Protegge gli invarianti delle entità di dominio con attributi privati e confina i meccanismi di basso livello (FileChannel, FileLock, sostituisciAtomicamente, pulisciCampo) in membri privati, esponendo solo metodi pubblici controllati. 

# 3\. Diagrammi di sequenza

## Inserimento di una Prenotazione Ricorrente

![InserimentoPrenotazioneRicorrente](imgs/InserimentoPrenotazioneRicorrente.svg)

L'interazione ha inizio quando l'operatore clicca il pulsante “Salva”, avviando l'inserimento tramite onSalvaPrenotazione() e onInserisciPrenotazione() su PrenotazioneController, che costruisce l'oggetto base (costruisciPrenotazioneDaForm) e delega a inserisciPrenotazioneRicorrente(nuova, dataFineSerie) la gestione della serie settimanale. Il servizio valida preliminarmente aula, docente, esistenza dei riferimenti in archivio (verificaRiferimentiInArchivio) e validità di dataFineSerie, genera un idSerie univoco, istanzia una lista di supporto (occorrenze : List\<Prenotazione\>) ed esegue un ciclo (per ogni settimana fino a dataFineSerie) per generare tutte le occorrenze. Per ciascuna di esse, ValidatoreDominio.validaPrenotazione(occorrenza) verifica i vincoli formali e GestoreConflitti.verificaConflitti(archivio.getPrenotazioni(), occorrenza, null) controlla l'assenza di sovrapposizioni orarie su aula e docente.

Il primo blocco alternativo (alt) gestisce l'esito dei controlli:

* Nel ramo \[validazione superata e nessun conflitto\], il servizio inserisce in memoria l'intera serie tramite archivio.aggiungiPrenotazioni(occorrenze) e avvia il salvataggio su disco invocando repo.salvaArchivio(archivio). Un secondo blocco alternativo (alt) innestato gestisce l'esito della persistenza:  
  * Nel ramo \[salvataggio riuscito\], il servizio restituisce l'identificativo idSerie al controller, che notifica la conferma dell'inserimento all'utente tramite una finestra informativa (mostraInfo) e aggiorna la vista (aggiornaVistaDopoOperazione).  
  * Nel ramo \[PersistenzaException\], se l'I/O fallisce, il servizio esegue il rollback in memoria invocando archivio.rimuoviPrenotazioni(occorrenze) e propaga l'eccezione a ritroso fino a PrenotazioneController, che mostra un messaggio di errore di I/O mantenendo integro lo stato dell'archivio.  
* Nel ramo \[DominioException\], se anche una sola occorrenza viola i vincoli o genera un conflitto, il flusso si interrompe sollevando una DominioException verso il controller, che mostra un messaggio di errore di validazione/conflitto all'utente tramite PrenotazioneController (mostraErrore) senza alterare né la memoria né il disco.

## Cancellazione di un’aula con Eliminazione a Cascata

![CancellazioneAule](imgs/CancellazioneAule.svg)

L'interazione ha inizio quando l'operatore seleziona un'aula dalla tabella e clicca il pulsante “Elimina” su auleView, avviando la procedura tramite onEliminaAula() su AulaController. Per verificare preventivamente l'impatto dell'eliminazione ed evitare prenotazioni orfane, il controller normalizza il codice aula e invoca contaPrenotazioniAssociate(codiceNorm), che interroga prenotazioneService.getPrenotazioniFiltrate(null, codiceNorm, null) ottenendo il conteggio delle prenotazioni associate. Il controller richiede quindi alla vista di mostrare una finestra di dialogo di conferma (Alert.AlertType.CONFIRMATION) — segnalando l'effetto a cascata qualora collegate > 0 — e raccoglie l'esito scelto dall'operatore.

Il blocco alternativo (alt) gestisce i possibili esiti:

* Nel ramo **\[esito != ButtonType.OK\]**, se l'operatore sceglie di annullare l'eliminazione, il controller interrompe immediatamente il flusso (return) senza mostrare ulteriori popup e senza modificare né la memoria né il disco.  
* Nel ramo **\[esito == ButtonType.OK\]**, il controller delega l'operazione a aulaService.cancellaAula(codiceNorm). Il servizio rimuove in memoria prima l'aula tramite archivio.rimuoviAula(codiceNormalizzato) (ottenendo rimossa) e poi le relative prenotazioni tramite archivio.rimuoviPrenotazioniDiAula(codiceNormalizzato) (ottenendo prenotazioniRimosse), infine invoca il salvataggio su disco tramite repo.salvaArchivio(archivio). 

Infine, un ulteriore blocco alternativo gestisce la persistenza: se il salvataggio riesce (**\[salvataggio riuscito\]**), AulaService restituisce il conteggio delle prenotazioni cancellate al controller, che notifica la conferma della cancellazione all'operatore tramite mostraInfo e aggiorna la vista (aggiornaVistaDopoOperazione); se invece l'I/O fallisce (**\[PersistenzaException\]**), il servizio ripristina in memoria sia l'aula (aggiungiAula) sia le prenotazioni (aggiungiPrenotazioni) e propaga l'eccezione al controller, che mostra un messaggio di errore di I/O.

## Modifica delle Occorrenze Future di una Serie Ricorrente

![ModificaOccorrenzeFuture](imgs/ModificaOccorrenzeFuture.svg)

L'interazione inizia quando l'operatore conferma la modifica su prenotazioniView, attivando onSalvaPrenotazione() e onModificaPrenotazione() su PrenotazioneController. Rilevato che la prenotazione appartiene a una serie ricorrente, il controller chiede l'ambito della modifica (chiediAmbitoSerie); alla scelta di aggiornare "Questa e le future" (scelta == 2), costruisce pModificata e delega a modificaPrenotazioniFutureSerie(pModificata, dataFineNuova) su PrenotazioneService. Il servizio verifica che l'occorrenza di riferimento non sia già conclusa e, qualora sia già in corso (riferimento.isInCorso(adesso)), controlla che data e orari non siano stati alterati. Successivamente recupera le prenotazioni tramite archivio.getPrenotazioni(), isola in vecchieFuture le occorrenze della serie da dataTaglio in poi (verificando che nessuna sia conclusa e ordinandole cronologicamente), ricava le prenotazioni non interessate (prenotazioniResidue) e istanzia nuoveFuture. Nel ciclo settimanale (da pModificata.getData() a dataFineNuova), il servizio riutilizza in ordine cronologico gli id delle occorrenze in vecchieFuture (generando un nuovo UUID solo per eventuali occorrenze aggiuntive); ciascuna occorrenza viene validata da ValidatoreDominio.validaPrenotazione() (oppure validaPrenotazioneInCorso() se in corso), verificata per sovrapposizioni rispetto a prenotazioniResidue da GestoreConflitti.verificaConflitti(prenotazioniResidue, nuovaOcc, null) e aggiunta a nuoveFuture.

Il primo blocco alternativo (alt) gestisce l'esito dei controlli:

* \[validazione superata e nessun conflitto\]: il servizio sostituisce in memoria le vecchie occorrenze con le nuove (archivio.rimuoviPrenotazioni(vecchieFuture) e archivio.aggiungiPrenotazioni(nuoveFuture)) e salva su disco tramite repo.salvaArchivio(archivio). Un blocco alt innestato gestisce la persistenza: se il salvataggio riesce (\[salvataggio riuscito\]), la conferma risale fino all'operatore; in caso di PersistenzaException, viene eseguito il rollback in memoria (rimuovendo nuoveFuture e ripristinando vecchieFuture) e l'errore di I/O viene segnalato sulla vista.  
* \[DominioException\]: se anche una sola occorrenza non è valida, altera i tempi di un evento in corso o genera conflitti, l'eccezione viene propagata a controller e vista per mostrare un messaggio di errore senza alterare memoria o disco.

# 4\. Design dell’interfaccia utente

L'interfaccia grafica dell'applicazione desktop JavaFX A.U.R.A. (Aula University Reservation Application) ha un'impostazione visiva uniforme e modulare che rispecchia la suddivisione del sistema in tre aree operative principali, tutte raccolte e coordinate all'interno del contenitore principale mainView.fxml. Nella parte superiore della finestra è collocata l'intestazione generale, divisa tra la barra di navigazione a tre schede (Prenotazioni — attiva all'avvio —, Aule e Docenti) posizionata in alto a sinistra e la denominazione per esteso dell'applicazione ("*A.U.R.A \- Aula University Reservation Application*") posta sulla destra. Al di sotto di questa fascia superiore, l'intero spazio di lavoro adotta la medesima struttura a due colonne affiancate: la colonna di sinistra è dedicata alla consultazione, al filtraggio in tempo reale e all'esplorazione dei dati tramite una barra di ricerca nella parte alta e una TableView centrale che, quando l'archivio non contiene elementi o i filtri non producono corrispondenze, espone al centro la dicitura "*Nessun contenuto nella tabella*", mentre la colonna di destra ospita il pannello laterale di gestione, dove i campi di compilazione o modifica (contrassegnati da asterisco `*` se obbligatori) sono disposti verticalmente sotto la rispettiva etichetta descrittiva e tre pulsanti sono collocati nell'angolo inferiore: *Salva* e *Annulla* affiancati superiormente, ed *Elimina* sottostante.

![InterfacciaAule](imgs/InterfacciaAule.jpeg)

Nella scheda dedicata alla gestione delle aule (auleView.fxml), la sezione di sinistra si apre con una barra di filtraggio articolata su tre campi di testo allineati orizzontalmente (*"Filtra per codice..."*, *"Filtra per nome..."* e *"Capienza min..."*) con aggiornamento immediato alla digitazione, seguiti sulla stessa riga dal pulsante *Azzera Filtri* per ripulire i criteri impostati. Immediatamente sotto si estende la tabella delle aule, suddivisa in cinque colonne etichettate come *Codice*, *Nome*, *Edificio*, *Piano* e *Capienza*, pronte a mostrare le aule censite (ordinate alfabeticamente per codice) oppure il messaggio centrato *"Nessun contenuto nella tabella"*.

Sul lato destro, il pannello la cui intestazione cambia dinamicamente tra *"Nuova Aula"* e *"Modifica Aula"* presenta cinque campi di input testuali, sottostanti la propria etichetta (*Codice \** (disabilitato in modifica), *Nome \**, *Edificio \**, e i campi affiancati *Piano \** e *Capienza \**), così da permettere tanto l'inserimento di una nuova aula quanto la consultazione e l'aggiornamento dei dati di un'aula già presente e selezionata nella tabella, con i pulsanti *Salva*, *Annulla* ed *Elimina* ancorati in basso.  

![InterfacciaDocenti](imgs/InterfacciaDocenti.jpeg)

Nella scheda riservata ai docenti (docentiView.fxml), la barra dei filtri in alto a sinistra presenta un campo di ricerca testuale *"Cerca per nome, cognome o e-mail..."* con filtraggio in tempo reale, seguito sulla destra dal pulsante *Azzera Filtri*. La tabella sottostante espone le colonne *Cognome*, *Nome* ed *E-mail*, mostrando al centro la dicitura *"Nessun contenuto nella tabella"* quando l'elenco è vuoto.

Il pannello laterale destro, intestato dinamicamente *"Nuovo Docente"* o *"Modifica Docente"*, include i controlli per *Cognome \**, *Nome \** ed *E-mail \** (disabilitato in modifica), così da permettere tanto l'inserimento di un nuovo docente quanto la consultazione e l'aggiornamento dei dati di un docente già presente e selezionato nella tabella, con i pulsanti *Salva*, *Annulla* ed *Elimina* collocati in basso.

![InterfacciaPrenotazioni](imgs/InterfacciaPrenotazioni.jpeg)

Nella scheda riservata alle prenotazioni (prenotazioniView.fxml), la barra dei filtri in alto a sinistra riunisce tre campi con filtraggio in tempo reale: *"Filtra per attività..."*, *"Filtra per aula..."* e *"Filtra per docente..."*, seguiti sulla destra dal pulsante *Azzera Filtri*. La tabella sottostante espone le cinque colonne *Data*, *Orario*, *Aula*, *Docente* e *Attività*, mostrando al centro la dicitura *"Nessun contenuto nella tabella"* quando l'elenco è vuoto.

Il pannello laterale destro, la cui intestazione cambia dinamicamente tra *"Nuova Prenotazione"* e *"Modifica Prenotazione"*, è strutturato per guidare l'operatore nella verifica preventiva delle disponibilità e nella compilazione dei dati: nella parte superiore include i controlli per *Data \**, *Ora Inizio \** e *Ora Fine \**, seguiti dai campi affiancati *Capienza Min.* e *Aula \** con una ListView sottostante dedicata alla visualizzazione e selezione dinamica delle aule disponibili nella fascia oraria (e nelle eventuali occorrenze settimanali) e con i requisiti anagrafici impostati. Proseguono verticalmente i controlli per *Docente \**, *Tipo Attività \** (ComboBox), *Denominazione*, la casella *Ricorrenza Settimanale* (disabilitata in fase di modifica) e *Data Fine Serie*, con i pulsanti *Salva*, *Annulla* ed *Elimina* collocati in basso.

Completano l'architettura della vista le finestre di dialogo gestite dai controller per conferme operative (come la cancellazione a cascata o la scelta sull'ambito delle serie ricorrenti) e segnalazioni di validazione, conflitto orario o errori di I/O.