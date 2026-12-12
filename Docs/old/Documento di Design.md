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

* **Model:**  Rappresenta lo stato e le entità fondamentali del dominio universitario, incapsulando i vincoli strutturali e di normalizzazione sugli identificativi (codice aula in maiuscolo, e-mail docente in minuscolo) e la logica di confronto temporale.  
* **View:** È costituita esclusivamente da file dichiarativi FXML e fogli di stile CSS, suddivisi nella finestra principale a schede (Aule, Docenti, Prenotazioni) e nelle finestre di dialogo per la conferma o la segnalazione di errore. La view è completamente priva di logica applicativa.   
* **Controller:** Media tra la view e i servizi applicativi. Intercetta gli eventi dell’operatore della segreteria, invoca i metodi dei servizi, aggiorna le ObservableList collegate alle TableView e traduce le eccezioni di dominio in feedback visivi immediati sui controlli dell’interfaccia.  
* **Exceptions:** Definisce la gerarchia delle eccezioni di dominio e persistenza.  
* **Service:** Scompone la logica applicativa in servizi specializzati per ciascuna area funzionale, affiancati da componenti trasversali dedicati alla validazione e al rilevamento delle sovrapposizioni orarie.  
* **Persistence:** Astrae il salvataggio e il caricamento su file locale tramite l'interfaccia ArchivioRepository e la sua implementazione FileArchivioRepository, risolve i percorsi di sistema tramite AppPaths e gestisce il blocco esclusivo contro l'avvio di istanze concorrenti sullo stesso archivio tramite InstanceLockManager.  
* **App:** Contiene la classe MainApp (punto di ingresso JavaFX) e la guardia di avvio (SingleInstanceGuard), che coordina la sequenza di avvio: acquisisce il lock sull'istanza, carica l'archivio iniziale da file, istanzia i servizi e collega i controller alla vista principale.

## 1.2 Struttura dei Package, coesione accoppiamento e dipendenze

| Package | Coesione | Accoppiamento | Dipendenze |
| :---- | :---- | :---- | :---- |
| **Model** | Funzionale | Nullo | Nessuna |
| **View** | Funzionale | Nullo | Nessuna |
| **Controller** | Funzionale  | Per Dati | view, service, model |
| **Exceptions** | Logica | Nullo | Nessuna |
| **Service** | Funzionale | Per Dati  | persistence, model, exceptions |
| **Persistence** | Funzionale | Per Dati | model, exceptions |
| **App** | Procedurale  | Di Controllo | model, exceptions, controller, view, persistence, service |

## 

## 1.3 Diagramma dei package

![DiagrammaDeiPackage](imgs/DiagrammaDeiPackage.svg)

# 2.Diagrammi delle classi

## Package View

**Nota:** Il package View non ha un diagramma delle classi in quanto contiene solo file FXML e CSS, senza logica applicativa  
**Ruolo:** Rappresenta il componente View del pattern MVC. Contiene esclusivamente le definizioni dichiarative dell'interfaccia utente in formato FXML (MainView.fxml, AuleView.fxml, DocentiView.fxml, PrenotazioniView.fxml).  
**Coesione:** Funzionale. Separa nettamente la struttura grafica e il layout dall'implementazione del comportamento dell’applicazione in Java, facilitando modifiche estetiche senza impattare la logica applicativa.  
**Accoppiamento:** Nullo. È collegato esclusivamente con controller tramite l'attributo fx:controller. Non possiede alcuna dipendenza diretta verso model, service, persistence o app.

## Diagramma delle classi del package Model
![DiagrammaModel](imgs/DiagrammaModel.svg)

* **Ruolo:** Definisce le entità fondamentali del dominio applicativo, le relative associazioni e il contenitore aggregato dei dati gestiti in memoria. Incapsula lo stato delle entità, le regole di normalizzazione/sovrapposizione e i criteri di ordinamento (Comparable su Docente e Prenotazione), privilegiando la composizione  (ArchivioDati) rispetto all'ereditarietà  
* **Coesione:** Funzionale. Ciascuna classe raggruppa gli attributi di un elemento del dominio applicativo e le operazioni che manipolano tali dati.  
* **Accoppiamento:** Nullo verso gli altri package funzionali (totalmente indipendente rispetto a UI e persistenza) ed elevato riutilizzo da parte di controller, service e persistence.

## Diagramma delle classi del package Controller

![DiagrammaController](imgs/DiagrammaController.svg)

* **Ruolo:** Gestisce la logica di presentazione intercettando gli input dell'utente dalla view, invocando i servizi applicativi e aggiornando i componenti grafici. Il package è scomposto in un coordinatore principale (MainController) e tre sub-controller dedicati alle singole schede operative (AulaController, DocenteController, PrenotazioneController).  
* **Coesione:** Funzionale a livello di package. Coordina esclusivamente l'interazione uomo-macchina. Internamente, ciascun controller presenta coesione comunicazionale in quanto i suoi gestori (on...) operano sullo stesso insieme di controlli grafici della rispettiva schermata.   
* **Accoppiamento:** Per dati verso service (tramite associazioni dirette con AulaService, DocenteService e PrenotazioneService) e model (scambia solo i parametri e gli oggetti strettamente necessari), accoppiamento bidirezionale con view e nessun accoppiamento con persistence.

## Diagramma delle classi del package Exceptions

![DiagrammaExceptions](imgs/DiagrammaExceptions.svg)  

**Ruolo:** Definisce la gerarchia di eccezioni unchecked personalizzate per segnalare e propagare in modo controllato gli errori di dominio o di accesso ai dati.

**Coesione:** Logica, Gli elementi sono raggruppati perché appartengono alla stessa categoria concettuale (la gestione degli errori), pur essendo destinati a essere sollevati in contesti operativi eterogenei (validazione dell'input, conflitti temporali o errori di I/O su file). 

**Accoppiamento:** Nullo (estende esclusivamente le classi standard RuntimeExceptions di Java) , è referenziato da persistence e service per il lancio delle eccezioni e da app (oltre che dai controller per il feedback visivo) per l'intercettazione.

## Diagramma delle classi del package Persistence

![DiagrammaPersistence](imgs/DiagrammaPersistence.svg)

**Ruolo:** Gestisce la memorizzazione permanente di ArchivioDati su file system e impedisce l'avvio simultaneo di più istanze dell'applicazione. Espone l'interfaccia ArchivioRepository, implementata da FileArchivioRepository tramite la gestione di tre file dedicati, risolve i percorsi di sistema tramite la classe di utilità AppPaths, e garantisce l'accesso esclusivo all'archivio attraverso InstanceLockManager.  
**Coesione:** Funzionale. Tutti i componenti del package collaborano al perseguimento di un unico compito ben definito: garantire l'affidabilità, l'atomicità e l'accesso esclusivo ai dati persistiti su disco.   
**Accoppiamento:** Per dati; dipende unicamente da model e da exception, nascondendo i dettagli tecnici dietro l'interfaccia pubblica ArchivioRepository.

## Diagramma delle classi del package Service

![DiagrammaService](imgs/DiagrammaService.svg)

**Ruolo:** Costituisce il livello di logica applicativa (*Service Layer*). Coordina i casi d'uso principali tramite AulaService, DocenteService e PrenotazioneService, delegando i controlli formali e temporali a ValidatoreDominio e il rilevamento delle sovrapposizioni a GestoreConflitti. Gestisce inoltre la sincronizzazione tra lo stato in memoria (ArchivioDati) e la persistenza (ArchivioRepository), occupandosi delle eventuali compensazioni in caso di errore.

**Coesione:** Funzionale: ogni classe del package assolve a un preciso compito di dominio (es. validazione centralizzata in ValidatoreDominio, controllo delle sovrapposizioni in GestoreConflitti, gestione delle singole entità nei rispettivi service).

**Accoppiamento:** Per dati; dipende da model, persistence ed exceptions. Interagisce esclusivamente con l'interfaccia ArchivioRepository anziché con l'implementazione concreta su file.

## Diagramma delle classi del package App

![DiagrammaApp](imgs/DiagrammaApp.svg) 

**Ruolo:** Punto di ingresso dell'applicazione JavaFX. Gestisce l'esecuzione del programma (start/stop), delega a SingleInstanceGuard la verifica di singola istanza, coordina il caricamento iniziale dell'archivio (ArchivioRepository e ArchivioDati) e inizializza il controller principale (MainController). 

**Coesione:** Procedurale. Le operazioni di avvio devono essere eseguite secondo una sequenza ordinata: verifica e acquisizione del lock, caricamento dell'archivio, istanziazione dei componenti applicativi e avvio della vista principale; internamente, SingleInstanceGuard presenta invece coesione funzionale, essendo dedicata esclusivamente al controllo dell'univocità dell'istanza. 

**Accoppiamento:** Di controllo verso gli altri package, poiché istanzia e coordina i componenti del sistema all'avvio. MainApp è associata direttamente a SingleInstanceGuard, ArchivioRepository, ArchivioDati e MainController mentre nessun modulo dipende da app.

# Principi applicati:

## I 5 punti SOLID:

* **Single Responsibility Principle (SRP):** Assegna a ogni classe un compito unico e circoscritto (ValidatoreDominio per i vincoli formali e di dominio, GestoreConflitti per le sovrapposizioni orarie e InstanceLockManager per il lock di processo).   
* **Open/Closed Principle (OCP):** Rende il sistema aperto alle estensioni ma chiuso alle modifiche: è possibile introdurre nuove tipologie di errore estendendo DominioException oppure nuove strategie di memorizzazione implementando ArchivioRepository (ad esempio per passare da file a database) senza dover modificare il codice esistente dei servizi applicativi e dei controller.   
* **Liskov Substitution Principle (LSP):** Permette di usare le classi derivate al posto dei rispettivi supertipi senza alterare il comportamento del programma: FileArchivioRepository è intercambiabile con l'interfaccia ArchivioRepository , così come tutte le eccezioni specifiche.  
* **Interface Segregation Principle (ISP):** Mantiene le interfacce minimali e mirate, come ArchivioRepository, che espone ai servizi esclusivamente le operazioni caricaArchivio() e salvaArchivio() nascondendo i dettagli tecnici di I/O.   
* **Dependency Inversion Principle (DIP):** Fa dipendere i moduli di alto livello (AulaService, DocenteService, PrenotazioneService) dall'astrazione ArchivioRepository anziché dall'implementazione concreta FileArchivioRepository 

## Altri principi applicati:

* **Separation of Concerns:** Disaccoppia l'interfaccia grafica (view, controller), la logica applicativa (service), il dominio (model) e la memorizzazione (persistence) tramite il pattern MVC a strati, facilitando i test JUnit senza dipendenze da JavaFX.   
* **Principio di Robustezza:** Protegge l'integrità dei dati tramite lock esclusivo tra processi, ripristino dello stato in memoria in caso di errore di persistenza, validazione preventiva prima di ogni scrittura e blocco immediato all'avvio in caso di istanza già attiva.  
    
* **KISS (Keep It Simple, Stupid) :** Mantiene la progettazione lineare e priva di sovrastrutture inutili, suddividendo la gestione dell'interfaccia nei sub-controller di scheda (AulaController, DocenteController, PrenotazioneController) e gestendo le serie ricorrenti tramite un semplice identificativo condiviso (idSerie) sulle singole occorrenze anziché introdurre meccanismi complessi.   
* **DRY (Don't Repeat Yourself):** Evita la duplicazione definendo i criteri di ordinamento una sola volta nelle classi Docente e Prenotazione tramite Comparable.   
* **YAGNI (You Aren't Going to Need It):** Limita l'architettura alle sole astrazioni e funzionalità effettivamente richieste dalla specifica, evitando complessità speculative: ad esempio, Aula non implementa Comparable poiché non è prescritto alcun ordinamento naturale per le aule, e la persistenza resta confinata su file locale senza predisporre infrastrutture superflue.   
* **Information Hiding e Incapsulamento:** Protegge gli invarianti delle entità di dominio con attributi privati e confina i meccanismi di basso livello (FileChannel, FileLock, scritturaAtomica) in membri privati, esponendo solo metodi pubblici controllati. 

# 3\. Diagrammi di sequenza

## Inserimento di una Prenotazione Ricorrente

![InserimentoPrenotazioneRicorrente](imgs/InserimentoPrenotazioneRicorrente.svg)

L'interazione ha inizio quando l'operatore clicca il pulsante “salva”, avviando l'inserimento tramite onInserisciPrenotazione su PrenotazioniController, che delega a inserisciPrenotazioneRicorrente la gestione della serie settimanale. Il servizio recupera preliminarmente le prenotazioni esistenti tramite ArchivioDati.getPrenotazioni() (listaPrenotazioni), istanzia una lista di supporto (listaTemporanea : List\<Prenotazione\>) ed esegue un ciclo (per ogni settimana fino a dataFineSerie) per generare tutte le occorrenze. Per ciascuna di esse, ValidatoreDominio.validaPrenotazione(occorrenza) verifica i vincoli formali e verificaConflitti controlla l'assenza di sovrapposizioni orarie su aula e docente.

Il primo blocco alternativo (alt) gestisce l'esito dei controlli:

* Nel ramo \[validazione superata e nessun conflitto\], il servizio inserisce in memoria l'intera serie tramite aggiungiPrenotazioni(listaTemporanea) e avvia il salvataggio su disco invocando salvaArchivio(archivio). Un secondo blocco alternativo (alt) innestato gestisce l'esito della persistenza:  
  * Nel ramo \[salvataggio riuscito\], il servizio restituisce l'identificativo idSerie al controller, che notifica la conferma dell'inserimento all'utente tramite PrenotazioniView.  
  * Nel ramo \[PersistenzaException\], se l'I/O fallisce, il servizio esegue il rollback in memoria invocando rimuoviPrenotazioni(listaTemporanea) e propaga l'eccezione a ritroso fino a PrenotazioniController, che mostra un messaggio di errore di I/O sulla vista mantenendo integro lo stato dell'archivio.  
* Nel ramo \[DominioException\], se anche una sola occorrenza viola i vincoli o genera un conflitto, il flusso si interrompe sollevando una DominioException verso il controller, che mostra un messaggio di errore di validazione/conflitto all'utente tramite PrenotazioniView senza alterare né la memoria né il disco.

## Cancellazione di un’aula con Eliminazione a Cascata

![CancellazioneAule](imgs/CancellazioneAule.svg)

L'interazione ha inizio quando l'operatore seleziona un'aula dalla tabella e clicca il pulsante “Elimina” su AuleView, avviando la procedura tramite onEliminaAula() su AuleController. Per verificare preventivamente l'impatto dell'eliminazione ed evitare prenotazioni orfane, il controller interroga getPrenotazioniFiltrate(aula, null) ottenendo la lista delle prenotazioni associate. Se tale lista non è vuota, il blocco opzionale (opt) attiva il flusso di conferma: il controller richiede alla vista di mostrare il dialogo di conferma per l'eliminazione a cascata e raccoglie l'esito tramite confermaUtente.

Il blocco alternativo (alt) gestisce i possibili esiti:

* Nel ramo **\[confermaUtente \== false\]**, se l'operatore sceglie di annullare l'eliminazione a cascata, il controller interrompe immediatamente il flusso mostrando il messaggio di operazione annullata, senza modificare né la memoria né il disco.  
* Nel ramo **\[prenotazioniAssociate vuota \|\| confermaUtente \== true\]**, il controller delega l'operazione a cancellaAula(codice). Il servizio rimuove in memoria prima l'aula tramite rimuoviAula(codice) (ottenendo aulaRimossa) e poi le relative prenotazioni tramite rimuoviPrenotazioniDiAula(codice) (ottenendo prenotazioniRimosse), infine invoca il salvataggio su disco tramite salvaArchivio(archivio). 

Infine, un ulteriore blocco alternativo gestisce la persistenza: se il salvataggio riesce (**\[salvataggio riuscito\]**), AulaService restituisce il conteggio delle prenotazioni cancellate al controller, che notifica la conferma della cancellazione all'operatore tramite la vista; se invece l'I/O fallisce (**\[PersistenzaException\]**), l'eccezione viene propagata a ritroso, ripristinando l’aula e le prenotazioni, fino ai controller e alla vista, che mostrano un messaggio di errore di I/O.

## Modifica delle Occorrenze Future di una Serie Ricorrente

![ModificaOccorrenzeFuture](imgs/ModificaOccorrenzeFuture.svg)

L'interazione inizia quando l'operatore conferma la modifica su PrenotazioniView, attivando onModificaPrenotazione() su PrenotazioneController, che delega a modificaPrenotazioniFutureSerie(pModificata, dataFineNuova) su PrenotazioneService. Il servizio recupera le prenotazioni tramite getPrenotazioni(), isola quelle non interessate (prenotazioniRimanenti) e istanzia nuoveOccorrenze. Nel ciclo settimanale (da pModificata.getData() a dataFineNuova), ciascuna occorrenza viene validata da ValidatoreDominio.validaPrenotazione(), verificata per sovrapposizioni da GestoreConflitti.verificaConflitti() e aggiunta alla lista temporanea  
.

Il primo blocco alternativo (alt) gestisce l'esito dei controlli:

* \[validazione superata e nessun conflitto\]: il servizio sostituisce in memoria le vecchie occorrenze con le nuove (rimuoviPrenotazioni e aggiungiPrenotazioni su ArchivioDati) e salva su disco tramite ArchivioRepository.salvaArchivio(). Un blocco alt innestato gestisce la persistenza: se il salvataggio riesce (\[salvataggio riuscito\]), la conferma risale fino all'operatore; in caso di PersistenzaException, viene eseguito il rollback in memoria (rimuovendo nuoveOccorrenze e ripristinando vecchieOccorrenze) e l'errore di I/O viene segnalato sulla vista.  
* \[DominioException\]: se anche una sola occorrenza non è valida o genera conflitti, l'eccezione viene propagata a controller e vista per mostrare un messaggio di errore senza alterare memoria o disco

# 4\. Design dell’interfaccia utente

L'interfaccia grafica dell'applicazione desktop JavaFX A.U.R.A. (Aula University Reservation Application) ha un'impostazione visiva uniforme e modulare che rispecchia la suddivisione del sistema in tre aree operative principali, tutte raccolte e coordinate all'interno del contenitore principale MainView.fxml . Nella parte superiore della finestra è collocata l'intestazione generale, divisa tra la barra di navigazione a tre schede (Prenotazioni, Aule e Docenti) posizionata in alto a sinistra e la denominazione per esteso dell'applicazione ("*A.U.R.A \- Aula University Reservation Application*") posta sulla destra. Al di sotto di questa fascia superiore, l'intero spazio di lavoro adotta la medesima struttura a due colonne affiancate: la colonna di sinistra è dedicata alla consultazione, al filtraggio e all'esplorazione dei dati tramite una barra di ricerca nella parte alta e una TableView centrale che, quando l'archivio non contiene elementi o i filtri non producono corrispondenze, espone al centro la dicitura "*Nessun contenuto nella tabella*", mentre la colonna di destra ospita il pannello laterale di gestione ("*Dettagli/ Nuova ...*"), dove i campi di compilazione o modifica sono disposti verticalmente sotto la rispettiva etichetta descrittiva e i pulsanti *Salva* ed *Elimina* sono collocati affiancati nell'angolo inferiore destro. 
(I campi obbligatori di ogni scheda saranno successivamente contrassegnati da un asterisco).

![InterfacciaAule](imgs/InterfacciaAule.jpeg)

Nella scheda dedicata alla gestione delle aule (AuleView.fxml), la sezione di sinistra si apre con una barra di filtraggio articolata su tre campi di testo allineati orizzontalmente (*"Nome aula.."*, *"Codice.."* e *"Capienza min."*), seguiti sulla stessa riga dai due pulsanti *Cerca* e *Azzera Filtri* per lanciare la ricerca o ripulire i criteri impostati. Immediatamente sotto si estende la tabella delle aule, suddivisa in cinque colonne etichettate come *Codice*, *Nome*, *Edificio, Piano e Capienza*, pronte a mostrare le aule censite oppure il messaggio centrato *"Nessun contenuto nella tabella"*.

Sul lato destro, il pannello intestato *"Dettagli/ Nuova Aula"* presenta una serie di cinque campi di input testuali, sottostanti la propria etichetta (Codice, Nome, Edificio, Piano e Capienza), così da permettere tanto l'inserimento di una nuova aula quanto la consultazione e l'aggiornamento dei dati di un'aula già presente e selezionata nella tabella, con i pulsanti Salva ed Elimina ancorati in basso a destra.  

![InterfacciaDocenti](imgs/InterfacciaDocenti.jpeg)

Nella scheda riservata ai docenti (DocentiView.fxml), la barra dei filtri in alto a sinistra presenta un campo di ricerca testuale *"Cerca docente per cognome o e-mail..."*, seguito sulla destra dai pulsanti *Cerca* e *Azzera Filtri*. La tabella sottostante espone le colonne *Cognome*, *Nome* ed *E-mail*, mostrando al centro la dicitura *"Nessun contenuto nella tabella"* quando l'elenco è vuoto.

Il pannello laterale destro, intestato *"Dettagli/ Nuovo Docente"*, include i controlli per *E-mail*, *Nome* e *Cognome*, così da permettere tanto l'inserimento di un nuovo docente quanto la consultazione e l'aggiornamento dei dati di un docente già presente e selezionato nella tabella, con i pulsanti *Salva* ed *Elimina* affiancati in basso a destra.

![InterfacciaPrenotazioni](imgs/InterfacciaPrenotazioni.jpeg)

Nella scheda riservata alle prenotazioni (PrenotazioniView.fxml), la barra dei filtri in alto a sinistra riunisce tre campi: *"Cerca prenotazione...", "Filtra per aula..."* e *"Filtra per docente...",* seguiti sulla destra dal pulsante *Azzera Filtri*. La tabella sottostante espone le colonne *Data, Orario, Aula, Docente, Attività e Serie*, mostrando al centro la dicitura *"Nessun contenuto nella tabella"* quando l'elenco è vuoto.

Il pannello laterale destro, intestato "*Dettagli / Nuova Prenotazione*" è strutturato per guidare l'operatore nella verifica preventiva delle disponibilità e nella compilazione dei dati: nella parte superiore include i controlli per *Data, Ora Inizio e Ora Fine*, seguiti dai campi affiancati *Capienza Min.* e *Aula* con un riquadro sottostante dedicato alla visualizzazione e selezione dinamica delle aule disponibili nella fascia oraria e con i requisiti anagrafici impostati. Proseguono verticalmente i controlli per *Docente, Tipo Attività, Denominazione*, la casella *Ricorrenza Settimanale* e *Data Fine Serie*, con i pulsanti *Salva* ed *Elimina* affiancati in basso a destra.

Completano l'architettura della vista le finestre di dialogo modali gestite dai controller per conferme operative (come la cancellazione a cascata o la scelta sull'ambito delle serie ricorrenti) e segnalazioni di validazione, conflitto orario o errori di I/O.
