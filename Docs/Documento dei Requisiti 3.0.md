# **Documento di Specifica dei Requisiti**

## Indice

- [1. Descrizione dell'applicazione](#1-descrizione-dellapplicazione)
- [2. Specifica dei requisiti](#2-specifica-dei-requisiti)
  - [2.1 Business Flow — BF](#21-business-flow--bf)
  - [2.2 Funzionalità individuali — FI](#22-funzionalità-individuali--fi)
  - [2.3 Esigenze di dati e informazioni — ED](#23-esigenze-di-dati-e-informazioni--ed)
  - [2.4 Requisiti dell'interfaccia utente — IU](#24-requisiti-dellinterfaccia-utente--iu)
- [3. Requisiti non funzionali — NF](#3-requisiti-non-funzionali--nf)
- [4. Casi d'uso — UC](#4-casi-duso--uc)
- [5. Diagramma dei casi d'uso](#5-diagramma-dei-casi-duso)
- [6. Matrice di tracciabilità dei requisiti](#6-matrice-di-tracciabilità-dei-requisiti)

## **1\. DESCRIZIONE DELL’APPLICAZIONE**

### **1.1 SCOPO DELL'APPLICAZIONE**

L'applicazione desktop consente all'**Operatore della Segreteria** di censire e aggiornare l'anagrafica delle aule e dei docenti di un dipartimento universitario, verificare in tempo reale la disponibilità degli spazi in determinate fasce orarie, pianificare e modificare prenotazioni singole o ricorrenti su base settimanale, consultare il registro cronologico filtrato per aula o docente ed effettuare cancellazioni mirate o in blocco. I dati sono conservati in un archivio locale su file, caricato all'avvio dell'applicazione e aggiornato in modo affidabile dopo ogni operazione confermata.

### **1.2 FUNZIONALITÀ PRINCIPALI**

L'applicazione offre le seguenti macro-funzionalità tramite interfaccia grafica desktop (GUI JavaFX):

* **Gestione Anagrafica Aule:** Inserimento, modifica, cancellazione (con eventuale rimozione a cascata delle prenotazioni collegate), visualizzazione completa e ricerca filtrata (per nome, codice identificativo o capienza minima) delle aule del dipartimento.  
* **Gestione Anagrafica Docenti:** Inserimento, modifica, cancellazione (con eventuale rimozione a cascata delle prenotazioni intestate), visualizzazione ordinata per cognome e nome e ricerca filtrata (per nome, cognome o e-mail istituzionale) dei docenti.  
* **Ricerca Disponibilità:** Individuazione rapida delle aule libere in una determinata data e fascia oraria (combinabile con i filtri anagrafici sulle aule) e avvio rapido della prenotazione.  
* **Gestione Prenotazioni (Singole e Ricorrenti):** Pianificazione e modifica di eventi (*Lezione*, *Esame*, *Ricevimento*, *Seminario*, *Riunione*, *Laboratorio*, *Altro*) singoli o a ricorrenza settimanale fino a una data di termine inclusiva, con verifica in tempo reale e controllo automatico delle sovrapposizioni orarie su aula e docente.  
* **Consultazione e Cancellazione Prenotazioni:** Visualizzazione tabellare cronologica delle prenotazioni con filtri combinabili per attività, aula e/o docente, e possibilità di annullare una prenotazione singola, una singola occorrenza oppure tutte le occorrenze future di una serie ricorrente.  
* **Persistenza Locale e Integrità:** Salvataggio e caricamento automatico dell'intero archivio (aule, docenti, prenotazioni e metadati delle serie ricorrenti) su file locali e blocco contro l’avvio di altre istanze dell’applicazione.

### **1.3 ATTORI COINVOLTI**

* **Operatore della Segreteria:** È l'unico attore umano che interagisce con l'interfaccia grafica desktop (GUI) per censire e aggiornare le anagrafiche di aule e docenti, verificare la disponibilità degli spazi e pianificare, modificare o cancellare le prenotazioni singole e ricorrenti.

---

## **2\. SPECIFICA DEI REQUISITI**

I requisiti sono valutati in base a due criteri e categorizzati nelle dimensioni funzionali, informative, di interfaccia e di dominio:

**Business Value – Valore per l'organizzazione**

Indica quanto il requisito è importante per il funzionamento del sistema:

* **ALTO:** Requisito indispensabile; se non soddisfatto, il sistema non è utilizzabile.  
* **MEDIO:** Importante per qualità ed efficienza, ma non bloccante se omesso (eventuale omissione da motivare).  
* **BASSO:** Desiderabile, da soddisfare solo se non richiede sforzi elevati.

**Rischio Tecnico – Complessità realizzativa**

Indica quanto è complesso o rischioso per gli sviluppatori realizzare il requisito:

* **ALTO:** Elevata complessità algoritmica o architetturale (es. gestione conflitti complessi).  
* **MEDIO:** Realizzabile con tecniche standard, ma richiede particolare attenzione nella gestione dei casi limite.  
* **BASSO:** Piena fiducia nella capacità di realizzarlo con componenti e tecnologie standard.

---

### **2.1 BUSINESS FLOW — BF**

* ### **BF-01 — Gestione anagrafica delle aule**

  All'avvio dell'applicazione, il sistema carica l'archivio da file locale. L'Operatore della Segreteria apre la scheda *Aule*. Il sistema mostra l'elenco completo delle aule nella tabella e consente di inserire una nuova aula, modificare i dati descrittivi di un'aula esistente, cancellare un'aula e applicare filtri di ricerca. Prima di confermare una cancellazione, il sistema verifica la presenza di prenotazioni associate, informa l'Operatore della Segreteria del numero totale di occorrenze che saranno eliminate e richiede conferma esplicita.  
  **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **MEDIO**

* ### **BF-02 — Gestione anagrafica dei docenti**

  L'Operatore della Segreteria apre la scheda *Docenti*. Il sistema mostra l'elenco ordinato alfabeticamente per cognome e nome nella tabella e consente l'inserimento di nuovi docenti, la modifica di nome e cognome, la cancellazione di profili e la ricerca filtrata per nome, cognome o e-mail istituzionale. Prima di confermare la cancellazione di un docente con prenotazioni associate, il sistema informa l'Operatore della Segreteria del numero totale di occorrenze che saranno eliminate e richiede conferma esplicita.  
  **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **BASSO**

* ### **BF-03 — Ricerca disponibilità e inserimento prenotazione (singola o ricorrente)**

  L'Operatore della Segreteria indica data, ora iniziale e ora finale (ed eventualmente filtri anagrafici sulle aule) per individuare le aule libere. Può quindi registrare una prenotazione singola oppure una serie settimanale fino a una data di termine. Il sistema valida i dati temporali e anagrafici e verifica l'assenza di conflitti sia sull'aula sia sul docente. In caso di esito positivo, salva l'operazione nell'archivio locale, in caso contrario rifiuta la registrazione segnalando il motivo.  
  **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **MEDIO**

* ### **BF-04 — Consultazione cronologica, ricerca filtrata, modifica e cancellazione prenotazioni (singola o ricorrente)**

  L'Operatore della Segreteria consulta le prenotazioni nella tabella ordinata cronologicamente e può filtrare i risultati per attività, aula e/o docente. Può modificare i dati di una prenotazione singola oppure, selezionando un'occorrenza ricorrente, scegliere se aggiornare solo l'occorrenza selezionata oppure l'occorrenza selezionata e tutte le occorrenze successive della serie (con verifica di assenza di conflitti). Analogamente, può cancellare una prenotazione singola futura oppure, selezionando un'occorrenza ricorrente, scegliere se eliminare solo l'occorrenza selezionata oppure l'occorrenza selezionata e tutte le occorrenze successive della medesima serie.  
  **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **MEDIO**

---

### **2.2 FUNZIONALITÀ INDIVIDUALI — FI**

#### **Area 1: Gestione Aule**

* ### **FI-1.1 — Inserimento nuova aula**

  * **Descrizione:** Il sistema deve consentire di inserire una nuova aula indicando codice identificativo, nome, edificio, piano e capienza. Il sistema deve rifiutare codici già presenti in archivio nonché campi obbligatori mancanti o non validi.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **MEDIO**  
  * **Casi d’uso correlati:** `UC-01`

* ### **FI-1.2 — Modifica dati aula**

  * **Descrizione:** Il sistema deve consentire di modificare nome, edificio, piano e capienza di un'aula esistente. Il codice identificativo resta invariato e deve essere presentato in sola lettura. I dati modificati devono essere validati prima del salvataggio.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **MEDIO**  
  * **Casi d’uso correlati:** `UC-02`

* ### **FI-1.3 — Cancellazione aula**

  * **Descrizione:** Il sistema deve consentire la cancellazione di un'aula esistente previa conferma. Se all'aula sono associate prenotazioni, il sistema deve indicare il numero totale di occorrenze che saranno eliminate (comprese quelle appartenenti a serie ricorrenti) e chiedere conferma esplicita della cancellazione a cascata dell'aula e delle occorrenze associate. Se l'Operatore della Segreteria annulla, nessun dato deve essere modificato.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **MEDIO**  
  * **Casi d’uso correlati:** `UC-03`

* ### **FI-1.4 — Visualizzazione lista completa aule**

  * **Descrizione:** Il sistema deve visualizzare tutte le aule registrate nella tabella, mostrando codice identificativo, nome, edificio, piano e capienza. Se non sono presenti aule in archivio, deve mostrare la tabella vuota accompagnata da un messaggio informativo.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **BASSO**  
  * **Casi d’uso correlati:** `UC-04`

* ### **FI-1.5 — Ricerca aula**

  * **Descrizione:** Il sistema deve consentire di filtrare le aule nella tabella per nome, codice identificativo e capienza minima.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **BASSO**  
  * **Casi d’uso correlati:** `UC-05`

---

#### **Area 2: Gestione Docenti**

* ### **FI-2.1 — Inserimento nuovo docente**

  * **Descrizione:** Il sistema deve permettere l’inserimento di un nuovo docente registrando nome, cognome ed e-mail istituzionale univoca. Il sistema deve rifiutare un'e-mail già presente in archivio nonché campi obbligatori mancanti o non validi.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **MEDIO**  
  * **Casi d’uso correlati:** `UC-06`

* ### **FI-2.2 — Modifica dati docente**

  * **Descrizione:** Il sistema deve permettere di modificare nome e cognome di un docente esistente. L’e-mail resta invariata e deve essere presentata in sola lettura. I dati modificati devono essere validati prima del salvataggio.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **BASSO**  
  * **Casi d’uso correlati:** `UC-07`

* ### **FI-2.3 — Cancellazione docente**

  * **Descrizione:** Il sistema deve permettere di cancellare un docente esistente dall’elenco previa conferma. Se al docente sono intestate prenotazioni, il sistema deve indicare il numero totale di occorrenze che saranno eliminate (comprese quelle appartenenti a serie ricorrenti) e chiedere conferma esplicita della cancellazione a cascata del docente e delle occorrenze associate. Se l'Operatore della Segreteria annulla, nessun dato deve essere modificato.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **MEDIO**  
  * **Casi d’uso correlati:** `UC-08`

* ### **FI-2.4 — Visualizzazione lista docenti ordinata**

  * **Descrizione:** Il sistema deve visualizzare tutti i docenti nella tabella mostrando nome, cognome ed e-mail istituzionale, ordinati alfabeticamente per cognome e, a parità di cognome, per nome. A parità di cognome e nome, l'ordinamento avviene tramite e-mail.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **BASSO**  
  * **Casi d’uso correlati:** `UC-09`

* ### **FI-2.5 — Ricerca docente**

  * **Descrizione:** Il sistema deve consentire la ricerca per nome, cognome (anche combinati) o e-mail senza distinguere tra maiuscole e minuscole.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **BASSO**  
  * **Casi d’uso correlati:** `UC-10`

---

#### **Area 3: Gestione Prenotazioni e Disponibilità**

* ### **FI-3.1 — Ricerca aule disponibili per data e fascia oraria**

  * **Descrizione:** Il sistema deve mostrare nella tabella le aule che non risultano occupate nella data e nell'intervallo orario indicati 
  (e in tutte le occorrenze settimanali fino alla data di termine, qualora sia attiva la ricorrenza), applicando eventuali filtri opzionali su codice e capienza minima.
  La data deve essere corrente o futura; se è corrente, l'ora iniziale deve essere uguale o successiva all'ora corrente al momento della ricerca, e l'ora di fine deve essere strettamente successiva all'ora iniziale nella stessa data. Se nessuna aula risulta disponibile, il sistema deve mostrare la tabella vuota con un messaggio informativo.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **MEDIO**  
  * **Casi d’uso correlati:** `UC-11`

* ### **FI-3.2 — Inserimento prenotazione singola**

  * **Descrizione:** Il sistema deve consentire di creare una prenotazione indicando aula, docente, tipo di attività, denominazione, data, ora di inizio e ora di fine. Il sistema deve verificare l'esistenza dei riferimenti, la validità dei dati, la data non passata, l'ora di inizio non trascorsa e l'assenza di conflitti su aula e docente prima di registrare la prenotazione. L'identificativo della prenotazione è generato automaticamente e non è modificabile.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **MEDIO**  
  * **Casi d’uso correlati:** `UC-12`

* ### **FI-3.3 — Inserimento prenotazione ricorrente settimanale**

  * **Descrizione:** Il sistema deve consentire di creare una serie settimanale indicando i dati della prenotazione, la data iniziale e la data finale inclusiva. Le occorrenze sono generate ogni sette giorni a partire dalla data iniziale fino a quando la data generata ≤ data finale. Ogni occorrenza deve superare le validazioni e i controlli di conflitto. Gli identificativi della serie e delle occorrenze sono assegnati automaticamente.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **ALTO**  
  * **Casi d’uso correlati:** `UC-13`

* ### **FI-3.4 — Prevenzione sovrapposizione prenotazioni**

  * **Descrizione:** Il sistema non deve consentire prenotazioni temporalmente sovrapposte che coinvolgano la stessa aula oppure lo stesso docente. Il controllo deve essere eseguito in tempo reale come feedback visivo e confermato al salvataggio sia per inserimenti singoli e ricorrenti sia per le operazioni di modifica di prenotazioni singole o ricorrenti.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **ALTO**  
  * **Casi d’uso correlati:** `UC-12`, `UC-13`, `UC-17`, `UC-18`

* ### **FI-3.5 — Visualizzazione prenotazioni ordinate cronologicamente**

  * **Descrizione:** Il sistema deve visualizzare le prenotazioni nella tabella ordinate per data e ora di inizio crescenti, mostrando almeno aula, docente, tipo di attività, denominazione, data, ora iniziale e ora finale. Se non esistono prenotazioni registrate o corrispondenti ai filtri, deve essere mostrato un messaggio informativo.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **BASSO**  
  * **Casi d’uso correlati:** `UC-14`

* ### **FI-3.6 — Filtro prenotazioni per aula**

  * **Descrizione:** Il sistema deve consentire di filtrare la tabella delle prenotazioni visualizzando esclusivamente quelle associate all'aula cercata.
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **BASSO**  
  * **Casi d’uso correlati:** `UC-14`

* ### **FI-3.7 — Filtro prenotazioni per docente**

  * **Descrizione:** Il sistema deve consentire di filtrare la tabella delle prenotazioni visualizzando esclusivamente quelle associate al docente cercato.
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **BASSO**  
  * **Casi d’uso correlati:** `UC-14`

* ### **FI-3.8 — Cancellazione prenotazione singola**

  * **Descrizione:** Il sistema deve consentire la cancellazione di una prenotazione singola oppure della sola occorrenza selezionata di una serie ricorrente purché non sia già in corso o conclusa, senza modificare le altre occorrenze. Prima della cancellazione deve chiedere conferma esplicita.
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **MEDIO**  
  * **Casi d’uso correlati:** `UC-15`

* ### **FI-3.9 — Cancellazione prenotazioni future di una serie ricorrente**

  * **Descrizione:** Per una prenotazione appartenente a una serie ricorrente, il sistema deve consentire di cancellare l'occorrenza selezionata, purché non sia in corso o conclusa, e tutte le occorrenze successive della stessa serie. Le occorrenze precedenti devono rimanere inalterate. Prima della cancellazione deve mostrare il numero di occorrenze interessate e chiedere conferma.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **MEDIO**  
  * **Casi d’uso correlati:** `UC-16`

* ### **FI-3.10 — Modifica prenotazione singola (o singola occorrenza)**

  * **Descrizione:** Il sistema deve consentire di modificare i dati di una prenotazione singola esistente oppure della sola occorrenza selezionata di una serie ricorrente (lasciando inalterate le restanti occorrenze), permettendo l'aggiornamento di aula, docente, tipo di attività, denominazione, data, ora di inizio e ora di fine. Le prenotazioni già concluse non possono essere modificate; per una prenotazione già iniziata nella giornata odierna ma non ancora terminata è consentita la modifica dei soli parametri non temporali. Il sistema deve inoltre confermare l'assenza di conflitti orari su aula e docente. L'identificativo della prenotazione resta immutabile; se l'occorrenza apparteneva a una serie ricorrente, viene rimossa dalla serie.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **MEDIO**  
  * **Casi d’uso correlati:** `UC-17`

* ### **FI-3.11 — Modifica prenotazioni future di una serie ricorrente**

  * **Descrizione:** Per una prenotazione appartenente a una serie ricorrente, il sistema deve consentire di modificare l'occorrenza selezionata e tutte le occorrenze successive della stessa serie, preservando inalterate le eventuali occorrenze precedenti. L'Operatore della Segreteria può aggiornare aula, docente, tipo di attività, denominazione, data (intesa come nuova data iniziale della porzione modificata), ora di inizio, ora di fine ed eventualmente la data di termine inclusiva della serie. Le occorrenze già concluse non sono modificabili; per un'occorrenza già iniziata ma non ancora terminata è consentito mantenere invariati i parametri temporali modificando solo quelli non temporali sulle occorrenze non concluse. Ogni occorrenza risultante deve superare i controlli di conflitto.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **ALTO**  
  * **Casi d’uso correlati:** `UC-18`

* ### **FI-3.12 — Filtro prenotazioni per attività**

  * **Descrizione:** Il sistema deve consentire di filtrare la tabella delle prenotazioni visualizzando esclusivamente contenenti la denominazione o tipologia di attività cercata.
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **BASSO**  
  * **Casi d’uso correlati:** `UC-14`

---

### **2.3 ESIGENZE DI DATI E INFORMAZIONI — ED**

* ### **ED-1.1 — Dati anagrafica docente**

  * **Descrizione:** Ogni docente deve avere nome, cognome ed e-mail istituzionale. L'e-mail normalizzata (rimozione degli spazi iniziali/finali e conversione in minuscolo) è la chiave identificativa univoca del docente. L'e-mail non è modificabile dopo la creazione.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **BASSO**

* ### **ED-1.2 — Dati anagrafica aula**

  * **Descrizione:** Ogni aula deve avere codice identificativo, nome, edificio, piano e capienza intera strettamente positiva. Il codice normalizzato (rimozione degli spazi iniziali/finali e conversione in maiuscolo) è la chiave identificativa univoca dell'aula e non è modificabile dopo la creazione.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **BASSO**

* ### **ED-1.3 — Dati prenotazione**

  * **Descrizione:** Ogni prenotazione/occorrenza deve avere un identificativo univoco, il codice dell'aula, l'e-mail del docente, il tipo e la denominazione dell'attività, la data, l'ora di inizio e l'ora di fine. Le occorrenze appartenenti a una serie ricorrente devono inoltre riferirsi a un `identificativo di serie` non nullo; una prenotazione singola ha `identificativo di serie = null`. L'identificativo della prenotazione è assegnato automaticamente e non è modificabile dopo la creazione.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **MEDIO**

* ### **ED-1.4 — Integrità e coerenza dell'archivio persistente**

  * **Descrizione:** L'archivio persistente deve contenere in modo coerente aule, docenti, prenotazioni e serie ricorrenti, garantendo l'integrità referenziale tra prenotazioni, aule e docenti. Un file mancante al primo avvio determina la creazione di un archivio vuoto iniziale; un file presente ma malformato, incompatibile o con riferimenti non risolvibili non deve essere sovrascritto automaticamente e deve causare il rifiuto del caricamento (`IU-1.6`).  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **MEDIO**

---

### **2.4 REQUISITI DELL’INTERFACCIA UTENTE — IU**

* ### **IU-1.1 — Finestra principale e navigazione**

  * **Categoria:** Struttura  
  * **Descrizione:** La GUI deve essere organizzata in tre schede principali: *Aule*, *Docenti* e *Prenotazioni*. Ciascuna scheda presenta la tabella degli elementi, i filtri e il pannello di inserimento, consultazione dettagli, modifica e cancellazione. Deve essere possibile passare da una scheda all'altra senza perdere dati già confermati.   
  * **Priorità:** Business Value: **MEDIO** \| Rischio Tecnico: **MEDIO**

* ### **IU-1.2 — Viste tabellari strutturate**

  * **Categoria:** Visualizzazione  
  * **Descrizione:** Gli elenchi di aule, docenti e prenotazioni devono essere rappresentati tramite tabelle ordinate e messaggi informativi quando la vista risulta vuota.  
  * **Priorità:** Business Value: **MEDIO** \| Rischio Tecnico: **BASSO**

* ### **IU-1.3 — Ricerca filtrata**

  * **Categoria:** Ricerca  
  * **Descrizione:** L’interfaccia grafica deve mettere a disposizione barre di ricerca e selettori dedicati sopra la tabella in ciascuna scheda: filtraggio anagrafico per nome, codice o capienza minima nella scheda *Aule*; ricerca per nome, cognome o e-mail nella scheda *Docenti*; filtraggio per attività, aula e/o docente nella scheda *Prenotazioni*. Deve essere sempre distinguibile un filtro attivo da uno non impostato e deve essere possibile azzerare i filtri per tornare all'elenco completo.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **MEDIO**

* ### **IU-1.4 — Validazione e segnalazione errori**

  * **Categoria:** Feedback  
  * **Descrizione:** Gli errori di validazione e i conflitti (sia in fase di inserimento sia in fase di modifica) devono essere comunicati con messaggi comprensibili che identifichino il campo o la condizione non valida. Dopo un errore di validazione, i valori già inseriti negli altri campi devono essere conservati.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **BASSO**

* ### **IU-1.5 — Conferme per operazioni distruttive**

  * **Categoria:** Sicurezza d'uso  
  * **Descrizione:** Prima di cancellare un'aula, un docente o una prenotazione, la GUI deve mostrare una finestra di dialogo di conferma. Le cancellazioni con effetti su prenotazioni associate devono indicare esplicitamente l'effetto a cascata e il numero esatto di occorrenze coinvolte. L'annullamento deve lasciare invariato l'archivio.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **BASSO**

* ### **IU-1.6 — Avvio con archivio non leggibile o incoerente**

  * **Categoria:** Gestione anomalie  
  * **Descrizione:** Se l'archivio esistente su disco è malformato, incompleto o non compatibile con la versione supportata, l'applicazione deve mostrare un messaggio di errore comprensibile indicante il nome del file coinvolto e la causa dell'errore, preservare i file e impedire l'accesso alla normale modalità operativa.

  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **BASSO**

* ### **IU-1.7 — Gestione istanza già attiva**

  * **Categoria:** Concorrenza locale  
  * **Descrizione:** Se un'altra istanza dell'applicazione sta già utilizzando lo stesso archivio locale, la nuova istanza deve interrompere l'avvio mostrando un messaggio informativo, evitando di caricare e sovrascrivere successivamente una copia obsoleta dell'archivio.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **BASSO**

## **3\. REQUISITI NON FUNZIONALI — NF**

* ### **NF-01 — Applicazione desktop con interfaccia grafica**

  * **Categoria:** Vincolo Architetturale  
  * **Descrizione:** Il sistema deve essere realizzato come applicazione desktop locale dotata di GUI JavaFX.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **BASSO**

* ### **NF-02 — Salvataggio dell’archivio su file locale**

  * **Categoria:** Vincolo sui Dati  
  * **Descrizione:** L’intero archivio (aule, docenti, prenotazioni e serie ricorrenti) deve essere letto e salvato localmente su file. Il percorso deve essere risolto in una directory dati dell'utente appropriata al sistema operativo, senza dipendere da percorsi assoluti.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **MEDIO**

* ### **NF-03 — Divieto di sovrapposizioni orarie**

  * **Categoria:** Vincolo di Integrità  
  * **Descrizione:** In nessun caso l’archivio può contenere due prenotazioni nella stessa data con fasce orarie sovrapposte che coinvolgano la stessa aula o lo stesso docente. La regola deve essere applicata uniformemente a inserimenti e modifiche, sia singoli sia ricorrenti.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **MEDIO**

* ### **NF-04 — Integrità e affidabilità della scrittura su file**

  * **Categoria:** Affidabilità  
  * **Descrizione:** Una modifica è considerata confermata solo dopo il completamento del salvataggio. In caso di errore di I/O, il sistema deve segnalare il problema e mantenere lo stato precedente sia in memoria sia su disco.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **MEDIO**

* ### **NF-05 — Usabilità e rapidità d’uso**

  * **Categoria:** Usabilità  
  * **Descrizione:** Le operazioni principali devono essere eseguibili tramite controlli GUI dotati di etichette testuali esplicite e messaggi comprensibili, senza richiedere la consultazione di un manuale tecnico. Devono essere oggettivamente riconoscibili:  
    * **Campi obbligatori:** contrassegnati in modo uniforme tramite asterisco (`*`) nell'etichetta, distinguendoli dai campi facoltativi;  
    * **Campi in sola lettura:** visivamente differenziati (tramite stile non editabile) dai campi modificabili durante l'aggiornamento di un'anagrafica o di una prenotazione;  
    * **Errori di validazione e conflitti:** segnalati tramite finestre di dialogo e accompagnati da un messaggio che identifichi il campo, il vincolo violato o la risorsa in conflitto;  
    * **Azioni distruttive:** distinte dalle azioni ordinarie mediante colore differente (es. rosso), separazione fisica dal pulsante di salvataggio e conferma modale esplicita prima dell'esecuzione.  
  * **Priorità:** Business Value: **MEDIO** \| Rischio Tecnico: **BASSO**

* ### **NF-06 — Tempi di risposta su ricerche e controllo conflitti**

  * **Categoria:** Prestazioni  
  * **Descrizione:** Su un archivio di riferimento contenente fino a 500 prenotazioni, le operazioni di ordinamento, filtraggio e verifica dei conflitti orari devono completarsi in meno di 2 secondi.  
  * **Priorità:** Business Value: **MEDIO** \| Rischio Tecnico: **BASSO**

* ### **NF-07 — Portabilità Desktop**

  * **Categoria:** Portabilità  
  * **Descrizione:** L’applicazione deve poter essere compilata ed eseguita sui principali sistemi operativi desktop (Windows, macOS, Linux) supportati dalle versioni Java e JavaFX adottate, senza dover modificare il codice sorgente.  
  * **Priorità:** Business Value: **MEDIO** \| Rischio Tecnico: **BASSO**

* ### **NF-08 — Build e test automatizzati**

  * **Categoria:** Vincolo Strumenti  
  * **Descrizione:** Il progetto deve essere compilabile tramite Maven e deve includere una suite di test unitari e di integrazione eseguibile automaticamente tramite Maven e JUnit.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **BASSO**

* ### **NF-09 — Singola istanza per archivio**

  * **Categoria:** Integrità Concorrenza Locale  
  * **Descrizione:** Il sistema deve impedire l'esecuzione simultanea di più istanze dell'applicazione sullo stesso archivio: finché un'istanza è attiva su un file di dati, non deve essere possibile aprirne una seconda.  
  * **Priorità:** Business Value: **ALTO** \| Rischio Tecnico: **MEDIO**

---

## **4\. CASI D’USO — UC**

### **4.1 DIAGRAMMI DEI CASI D'USO (INDICAZIONI STRUTTURALI UML)**

Nel diagramma UML dei casi d'uso (articolato nelle tre aree funzionali *Gestione Aule*, *Gestione Docenti* e *Gestione Prenotazioni*), l'attore **Operatore della Segreteria** interagisce con tutti i casi d'uso da `UC-01` a `UC-18` (associato direttamente ai casi d'uso base `UC-01`–`UC-12`, `UC-14`, `UC-15` e `UC-17`). Si evidenziano inoltre le seguenti relazioni strutturali:

* **Estensione (`<<extend>>`):**  
  * `UC-13` (*Inserimento prenotazione ricorrente*) estende `UC-12` (*Inserimento prenotazione singola*) attivando l'opzione di ricorrenza settimanale e la relativa data di termine.  
  * `UC-16` (*Cancellazione prenotazione ricorrente*) estende `UC-15` (*Cancellazione prenotazione singola*) scegliendo di eliminare l'occorrenza selezionata e tutte le occorrenze future della serie.  
  * `UC-18` (*Modifica prenotazione ricorrente*) estende `UC-17` (*Modifica prenotazione singola*) scegliendo di estendere la modifica all'occorrenza selezionata e a tutte le occorrenze future della serie.

---

### **4.2 DESCRIZIONE DEI SINGOLI CASI D’USO** 

### **UC-01 Inserimento nuova aula**

* **Attore:** Operatore della Segreteria  
* **Pre-condizioni:** L’applicazione è avviata nella scheda *Aule* e l'archivio è stato caricato correttamente.  
* **Post-condizioni:** La nuova aula è registrata in archivio, visualizzata nell'elenco e salvata su file locale.  
* **Flusso principale:**  
  1. L’Operatore della Segreteria avvia l'inserimento di una nuova aula predisponendo un modulo vuoto.  
  2. L’Operatore della Segreteria inserisce codice identificativo univoco, nome, edificio, piano e capienza dell'aula.  
  3. L’Operatore della Segreteria conferma l'operazione.  
  4. Il sistema normalizza il codice identificativo (rimozione spazi esterni e conversione in maiuscolo) e verifica la sua univocità e la validità dei campi (`FI-1.1`, `ED-1.2`).  
  5. Il sistema registra l’aula in archivio, persiste i dati sul file locale (`NF-04`) e aggiorna l'elenco visualizzato (`UC-04`).  
* **Flussi alternativi:**  
  * **4b.** Se il codice identificativo normalizzato è già presente in archivio o uno o più campi obbligatori sono mancanti o non validi, il sistema mostra un messaggio di errore (`IU-1.4`) e impedisce il salvataggio.  
  * **5b.** In caso di errore di scrittura su file, il sistema mantiene lo stato precedente e segnala l'errore senza confermare l'inserimento.

### **UC-02 Modifica dati aula**

* **Attore:** Operatore della Segreteria  
* **Pre-condizioni:** L’applicazione è avviata nella scheda *Aule* ed esiste almeno un’aula registrata in archivio.  
* **Post-condizioni:** I dati aggiornati dell’aula sono salvati in archivio e sul file locale; il codice identificativo resta invariato.  
* **Flusso principale:**  
  1. L’Operatore della Segreteria seleziona un’aula dall'elenco; il sistema mostra i dati correnti dell'aula predisponendoli per la modifica e mantenendo il codice identificativo in sola lettura (`FI-1.2`, `NF-05`).  
  2. L’Operatore della Segreteria modifica uno o più campi consentiti (nome, edificio, piano, capienza) e conferma l'operazione.  
  3. Il sistema valida i campi modificati (`FI-1.2`, `ED-1.2`).  
  4. Il sistema aggiorna l’aula in archivio, persiste le modifiche sul file locale (`NF-04`) e aggiorna l'elenco visualizzato.  
* **Flussi alternativi:**  
  * **3b.** Se i dati modificati non rispettano i vincoli di validazione, il sistema mostra un messaggio di errore (`IU-1.4`) e non salva le modifiche.  
  * **4b.** In caso di errore di persistenza su file, il sistema mantiene lo stato precedente e segnala l'errore.

### **UC-03 Cancellazione aula**

* **Attore:** Operatore della Segreteria  
* **Pre-condizioni:** L’applicazione è avviata nella scheda *Aule* ed esiste almeno un’aula registrata in archivio.  
* **Post-condizioni:** L’aula selezionata (ed eventuali prenotazioni ad essa associate) è eliminata dall’archivio e dal file locale.  
* **Flusso principale:**  
  1. L’Operatore della Segreteria seleziona un’aula dall'elenco e avvia l'operazione di eliminazione.  
  2. Il sistema verifica che l’aula non abbia prenotazioni associate in archivio.  
  3. Il sistema mostra una finestra di dialogo chiedendo conferma della cancellazione (`IU-1.5`).  
  4. Alla conferma dell'Operatore della Segreteria, il sistema rimuove l’aula dall’archivio, salva il file locale (`NF-04`) e aggiorna l'elenco visualizzato.  
* **Flussi alternativi:**  
  * **2b.** Se l’aula risulta associata a una o più prenotazioni, il sistema avvisa l'Operatore della Segreteria indicando il numero totale di occorrenze che saranno eliminate (comprese quelle appartenenti a serie ricorrenti) e chiede esplicita conferma della cancellazione a cascata dell'aula e delle occorrenze associate (`FI-1.3`); in caso di conferma procede alla rimozione completa.  
  * **3b.** Se l’Operatore della Segreteria annulla l’operazione nella finestra di conferma, l’aula e le eventuali prenotazioni restano invariate in archivio.  
  * **4b.** In caso di errore di persistenza su file, nessuna eliminazione viene confermata.

### **UC-04 Visualizzazione lista completa aule**

* **Attore:** Operatore della Segreteria  
* **Pre-condizioni:** L’applicazione è avviata.  
* **Post-condizioni:** Tutte le aule presenti in archivio sono visualizzate nella tabella.  
* **Flusso principale:**  
  1. L’Operatore della Segreteria accede alla scheda *Aule*.  
  2. Il sistema recupera tutte le aule caricate dal file di archivio e le visualizza nella tabella mostrando codice identificativo, nome, edificio, piano e capienza (`FI-1.4`, `IU-1.2`).  
* **Flussi alternativi:**  
  * **2b.** Se non sono presenti aule in archivio, il sistema mostra la tabella vuota accompagnata da un messaggio informativo.

### **UC-05 Ricerca aula**

* **Attore:** Operatore della Segreteria  
* **Pre-condizioni:** L’applicazione è avviata nella scheda *Aule*.  
* **Post-condizioni:** La tabella mostra le aule corrispondenti ai criteri di ricerca impostati.  
* **Flusso principale:**  
  1. L’Operatore della Segreteria imposta uno o più criteri di filtraggio per nome, per codice identificativo e/o per capienza minima richiesta.  
  2. Il sistema valida i criteri e filtra l’elenco nella tabella in tempo reale combinando i filtri attivi (`FI-1.5`), mostrando solo le aule che soddisfano tutti i criteri impostati.  
* **Flussi alternativi:**  
  * **1b.** Se l'Operatore della Segreteria svuota o azzera i campi di filtro, il sistema ripristina la visualizzazione dell'elenco completo delle aule (`UC-04`).  
  * **2b.** Se tutti i criteri impostati sono validi ma nessuna aula soddisfa i filtri, il sistema mostra la tabella vuota accompagnata da un messaggio informativo.  
  * **2c.** Se il valore inserito nel filtro di capienza minima non è un numero intero strettamente positivo, il sistema ignora il campo non valido e non applica il filtro finché il valore non viene corretto o svuotato.

### **UC-06 Inserimento nuovo docente**

* **Attore:** Operatore della Segreteria  
* **Pre-condizioni:** L’applicazione è avviata nella scheda *Docenti* e l'archivio è stato caricato correttamente.  
* **Post-condizioni:** Il nuovo docente è registrato in archivio, visualizzato nell'elenco ordinato e salvato su file locale.  
* **Flusso principale:**  
  1. L’Operatore della Segreteria avvia l'inserimento di un nuovo docente predisponendo un modulo vuoto.  
  2. L’Operatore della Segreteria inserisce e-mail istituzionale univoca, nome e cognome del docente.  
  3. L’Operatore della Segreteria conferma l'operazione.  
  4. Il sistema normalizza l'e-mail (rimozione spazi esterni e conversione in minuscolo), verifica la sua univocità e la validità dei campi (`FI-2.1`, `ED-1.1`).  
  5. Il sistema salva il docente in archivio, aggiorna il file locale (`NF-04`) e aggiorna l'elenco mantenendo l'ordinamento alfabetico per cognome, nome ed e-mail (`FI-2.4`).  
* **Flussi alternativi:**  
  * **4b.** Se l’e-mail istituzionale normalizzata esiste già in archivio, ha un formato sintattico non valido o i campi obbligatori sono mancanti o non validi, il sistema mostra un messaggio di errore (`IU-1.4`) e non consente l’inserimento.  
  * **5b.** In caso di errore di persistenza su file, il sistema mantiene lo stato precedente e segnala l'errore.

### **UC-07 Modifica dati docente**

* **Attore:** Operatore della Segreteria  
* **Pre-condizioni:** L’applicazione è avviata nella scheda *Docenti* ed esiste almeno un docente registrato in archivio.  
* **Post-condizioni:** I dati aggiornati del docente sono salvati in archivio e sul file locale; l'e-mail istituzionale resta invariata.  
* **Flusso principale:**  
  1. L’Operatore della Segreteria seleziona un docente dall'elenco; il sistema mostra i dati correnti predisponendoli per la modifica e mantenendo l'e-mail istituzionale in sola lettura (`FI-2.2`, `NF-05`).  
  2. L’Operatore della Segreteria aggiorna il nome e/o il cognome del docente e conferma l'operazione.  
  3. Il sistema valida i dati modificati verificando che nome e cognome non siano vuoti (`FI-2.2`, `ED-1.1`), aggiorna il profilo in archivio, salva le modifiche sul file locale (`NF-04`) e aggiorna l'elenco mantenendo l'ordinamento per cognome, nome ed e-mail (`FI-2.4`).  
* **Flussi alternativi:**  
  * **3b.** Se i dati inseriti non sono validi, il sistema mostra un messaggio di errore (`IU-1.4`) e annulla la modifica.  
  * **3c.** In caso di errore di persistenza su file, il sistema mantiene lo stato precedente e segnala l'errore.

### **UC-08 Cancellazione docente**

* **Attore:** Operatore della Segreteria  
* **Pre-condizioni:** L’applicazione è avviata nella scheda *Docenti* ed esiste almeno un docente registrato in archivio.  
* **Post-condizioni:** Il docente selezionato (ed eventuali prenotazioni a lui intestate) è eliminato dall’archivio e dal file locale.  
* **Flusso principale:**  
  1. L’Operatore della Segreteria seleziona un docente dall'elenco e avvia l'operazione di eliminazione.  
  2. Il sistema verifica che il docente non abbia prenotazioni associate in archivio.  
  3. Il sistema mostra una finestra di dialogo chiedendo conferma della cancellazione (`IU-1.5`).  
  4. Alla conferma dell'Operatore della Segreteria, il sistema rimuove il docente dall’archivio, salva il file locale (`NF-04`) e aggiorna l'elenco visualizzato.  
* **Flussi alternativi:**  
  * **2b.** Se al docente risultano intestate una o più prenotazioni, il sistema avvisa l'Operatore della Segreteria indicando il numero totale di occorrenze che saranno eliminate (comprese quelle appartenenti a serie ricorrenti) e chiede conferma esplicita della cancellazione a cascata del docente e delle occorrenze associate (`FI-2.3`); in caso di conferma procede alla rimozione completa.  
  * **3b.** Se l’Operatore della Segreteria annulla l’operazione, il docente e le eventuali prenotazioni rimangono invariati in archivio.  
  * **4b.** In caso di errore di persistenza su file, nessuna eliminazione viene confermata.

### **UC-09 Visualizzazione lista ordinata docenti**

* **Attore:** Operatore della Segreteria  
* **Pre-condizioni:** L’applicazione è avviata.  
* **Post-condizioni:** L’elenco completo dei docenti è visualizzato nella tabella ordinato per cognome, nome ed e-mail.  
* **Flusso principale:**  
  1. L’Operatore della Segreteria accede alla scheda *Docenti*.  
  2. Il sistema recupera tutti i docenti dall'archivio e li visualizza nella tabella mostrando nome, cognome ed e-mail istituzionale, ordinati alfabeticamente per cognome, a parità di cognome per nome e, a parità di cognome e nome, per e-mail (`FI-2.4`, `IU-1.2`).  
* **Flussi alternativi:**  
  * **2b.** Se non sono presenti docenti in archivio, il sistema mostra la tabella vuota accompagnata da un messaggio informativo.

### **UC-10 Ricerca docente**

* **Attore:** Operatore della Segreteria  
* **Pre-condizioni:** L’applicazione è avviata nella scheda *Docenti*.  
* **Post-condizioni:** La tabella mostra i docenti filtrati mantenendo l'ordinamento alfabetico.  
* **Flusso principale:**  
  1. L’Operatore della Segreteria imposta uno o più criteri di filtraggio per nome, cognome e/o per e-mail istituzionale.  
  2. Il sistema filtra l'elenco in tempo reale senza distinguere tra maiuscole e minuscole, combinando i filtri attivi (`FI-2.5`), e mostra nella tabella i docenti corrispondenti ordinati per cognome, nome ed e-mail (`FI-2.4`).
* **Flussi alternativi:**  
  * **1b.** Se i criteri di filtraggio vengono svuotati o azzerati, il sistema ripristina la lista completa ordinata (`UC-09`).  
  * **2b.** Se nessun docente corrisponde ai criteri inseriti, il sistema mostra la tabella vuota con un messaggio informativo.

### **UC-11 Ricerca aule disponibili**

* **Attore:** Operatore della Segreteria  
* **Pre-condizioni:** L’applicazione è avviata nella scheda *Prenotazioni* ed esiste almeno un'aula registrata in archivio.  
* **Post-condizioni:** Viene visualizzato l'elenco delle aule libere nella data e fascia oraria specificate (filtrato secondo gli eventuali criteri anagrafici impostati).  
* **Flusso principale:**  
  1. L’Operatore della Segreteria imposta i criteri temporali di disponibilità (data, ora di inizio, ora di fine) ed eventualmente i filtri anagrafici opzionali sull'aula (Capienza Min., Aula per codice o nome).  
  2. Il sistema verifica la validità temporale dell'intervallo inserito (data corrente o futura, ora di inizio uguale o successiva all'ora corrente al momento della ricerca se la data è odierna, ora di fine strettamente successiva all'ora di inizio nella stessa data secondo `FI-3.1`) e la validità degli eventuali filtri anagrafici (FI-1.5).  
  3. Il sistema analizza tutte le prenotazioni registrate in archivio ed esclude le aule che presentano sovrapposizioni orarie nella data e fascia oraria indicate, applicando anche gli eventuali filtri anagrafici impostati (FI-3.1, NF-03).
  4. Il sistema visualizza l'elenco delle sole aule disponibili, consentendo all'Operatore della Segreteria di selezionarne una per avviare rapidamente la compilazione di una nuova prenotazione (`UC-12` / `UC-13`).
* **Flussi alternativi:**  
  * **2b.** Se la data è passata, l'ora di inizio nella giornata odierna è già trascorsa, l’orario di fine è precedente o uguale all’orario di inizio, il sistema mostra un messaggio di errore di validazione (`IU-1.4`) e non mostra risultati.  
  * **4b.** Se nessuna aula risulta disponibile nella fascia oraria richiesta, il sistema mostra l'elenco vuoto accompagnato da un messaggio informativo.

### **UC-12 Inserimento prenotazione singola**

* **Attore:** Operatore della Segreteria  
* **Pre-condizioni:** L’applicazione è avviata nella scheda *Prenotazioni* ed esistono almeno un'aula e un docente registrati in archivio.  
* **Post-condizioni:** La nuova prenotazione singola è registrata in archivio, visualizzata nell'elenco e salvata su file locale.  
* **Flusso principale:**  
  1. L’Operatore della Segreteria avvia l'inserimento di una nuova prenotazione predisponendo un modulo vuoto.  
  2. L’Operatore della Segreteria seleziona l'aula, il docente responsabile, il tipo di attività dall'elenco predefinito, inserisce la denominazione dell'attività, imposta data, ora di inizio e ora di fine e lascia disattivata l'opzione di ricorrenza settimanale.  
  3. Il sistema verifica in tempo reale l'assenza di conflitti fornendo feedback visivo immediato (`FI-3.4`).  
  4. L’Operatore della Segreteria conferma l'operazione.  
  5. Il sistema verifica l'esistenza dei riferimenti, la validità dei dati (inclusa la data non passata e l'ora di inizio non trascorsa rispetto al momento della conferma secondo `FI-3.2`), conferma l'assenza di sovrapposizioni su aula e docente (`NF-03`), assegna automaticamente l'identificativo univoco non modificabile (`FI-3.2`, `ED-1.3`), registra la prenotazione in archivio, salva il file locale (`NF-04`) e aggiorna l'elenco visualizzato.  
* **Flussi alternativi:**  
  * **3b / 5b.** Se la data o l'ora di inizio risultano passate, l’orario di fine è precedente o uguale all’orario di inizio, i campi obbligatori sono incompleti o i riferimenti non esistono, oppure l'aula selezionata è già occupata o il docente responsabile è già impegnato nella stessa fascia oraria, il sistema segnala il problema identificando il campo non valido o la risorsa in conflitto (`IU-1.4`) e impedisce il salvataggio.  
  * **5c.** In caso di errore di persistenza su file, l'operazione non viene confermata e l'archivio resta invariato.

### **UC-13 Inserimento prenotazione ricorrente**

* **Attore:** Operatore della Segreteria  
* **Pre-condizioni:** L’applicazione è avviata nella scheda *Prenotazioni* ed esistono almeno un'aula e un docente registrati in archivio.  
* **Post-condizioni:** La serie e tutte le sue occorrenze settimanali sono registrate  in archivio, visualizzate nell'elenco e salvate su file locale.  
* **Flusso principale:**  
  1. L’Operatore della Segreteria compila i dati della prenotazione come descritto in `UC-12` (aula, docente, tipo e denominazione attività, data di inizio, ora di inizio e ora di fine).  
  2. L’Operatore della Segreteria attiva l'opzione di ricorrenza settimanale e specifica la data di termine inclusiva della serie; il sistema fornisce feedback visivo immediato su eventuali conflitti rilevati (`FI-3.4`).  
  3. L’Operatore della Segreteria conferma l'operazione.  
  4. Il sistema verifica che la data di termine sia ≥ alla data di inizio, genera le occorrenze ogni sette giorni a partire dalla data iniziale fino a quando la data generata ≤ data finale (`FI-3.3`) e controlla la validità temporale e l'assenza di sovrapposizioni su aula e docente (`NF-03`) per ogni singola occorrenza generata.  
  5. Il sistema assegna automaticamente gli identificativi univoci a serie e occorrenze (`FI-3.3`, `ED-1.3`), salva tutte le prenotazioni della serie in archivio (`FI-3.3`), aggiorna il file locale (`NF-04`) e aggiorna l'elenco visualizzato.  
* **Flussi alternativi:**  
  * **4b.** Se la data iniziale o l'ora iniziale odierna sono passate, l’orario di fine precede o coincide con l’orario di inizio, oppure la data di termine è precedente alla data di inizio, il sistema mostra un messaggio di errore (`IU-1.4`) e blocca il salvataggio.  
  * **4c.** Se viene rilevata una sovrapposizione oraria (su aula o docente) anche su una sola delle occorrenze della serie, il sistema annulla l'intera operazione senza effettuare salvataggi parziali (`FI-3.3`) e segnala la data e la risorsa del conflitto rilevato (`IU-1.4`).  
  * **5b.** In caso di errore di persistenza su file, nessuna occorrenza viene confermata.

### **UC-14 Visualizzazione e filtraggio prenotazioni**

* **Attore:** Operatore della Segreteria  
* **Pre-condizioni:** L’applicazione è avviata e l'archivio è stato caricato correttamente.  
* **Post-condizioni:** L’elenco delle prenotazioni è visualizzato nella tabella ordinato cronologicamente in modo deterministico e filtrato secondo i criteri scelti.  
* **Flusso principale:**  
  1. L’Operatore della Segreteria accede alla scheda *Prenotazioni*.  
  2. Il sistema visualizza tutte le prenotazioni registrate nella tabella, mostrando aula, docente, tipo di attività, denominazione, data, ora iniziale e ora finale, ordinate cronologicamente per data e ora di inizio crescenti e, a parità, per codice aula e identificativo prenotazione (`FI-3.5`, `IU-1.2`).  
  3. L’Operatore della Segreteria imposta facoltativamente il filtro per attività, aula e/o il filtro per docente.  
  4. Il sistema aggiorna in tempo reale la tabella combinando i filtri attivi (`FI-3.6`, `FI-3.7`, `IU-1.3`) e mostrando solo le prenotazioni corrispondenti, mantenendo l'ordinamento cronologico.  
* **Flussi alternativi:**  
  * **3b.** Se l'Operatore della Segreteria azzera i filtri, il sistema ripristina la visualizzazione cronologica completa delle prenotazioni.  
  * **4b.** Se non esistono prenotazioni in archivio o nessuna corrisponde ai filtri applicati, il sistema mostra la tabella vuota con un messaggio informativo (`FI-3.5`).

### **UC-15 Cancellazione prenotazione singola**

* **Attore:** Operatore della Segreteria  
* **Pre-condizioni:** L’applicazione è avviata nella scheda *Prenotazioni* ed esiste almeno una prenotazione futura in archivio.  
* **Post-condizioni:** La prenotazione singola (oppure la sola occorrenza selezionata di una serie ricorrente) è eliminata dall'archivio e dal file locale, lasciando invariate le eventuali altre occorrenze.  
* **Flusso principale:**  
  1. L’Operatore della Segreteria seleziona una prenotazione dall'elenco e avvia l'operazione di eliminazione.  
  2. Il sistema verifica se la prenotazione è singola oppure appartiene a una serie ricorrente (`FI-3.8`):  
     * Se è una **prenotazione singola**, il sistema chiede conferma esplicita della cancellazione (`IU-1.5`).  
     * Se appartiene a una **serie ricorrente**, l'Operatore della Segreteria sceglie l'opzione di cancellare *solo l'occorrenza selezionata* (lasciando inalterate le altre occorrenze della serie) e conferma esplicita l'operazione (`FI-3.8`, `IU-1.5`).  
  3. Alla conferma dell'Operatore della Segreteria, il sistema rimuove la prenotazione (o la singola occorrenza) dall'archivio, salva il file locale (`NF-04`) e aggiorna l'elenco visualizzato.  
* **Flussi alternativi:**  
  * **1b.** Se la prenotazione selezionata risulta in corso il sistema ne impedisce la cancellazione mostrando un messaggio di errore.
  * **2b.** Se l’Operatore della Segreteria annulla l’operazione nella finestra di dialogo, nessuna prenotazione viene eliminata dall'archivio.  
  * **3b.** In caso di errore di persistenza su file, lo stato precedente viene mantenuto in memoria e su disco e l'errore viene segnalato.

### **UC-16 Cancellazione prenotazione ricorrente**

* **Attore:** Operatore della Segreteria  
* **Pre-condizioni:** L’applicazione è avviata nella scheda *Prenotazioni* ed esiste almeno una prenotazione appartenente a una serie ricorrente in archivio.  
* **Post-condizioni:** L'occorrenza selezionata e tutte le occorrenze successive della serie ricorrente sono eliminate dall'archivio e dal file locale, preservando le eventuali occorrenze precedenti.  
* **Flusso principale:**  
  1. L’Operatore della Segreteria seleziona un'occorrenza futura di una serie ricorrente dall'elenco e avvia l'operazione di eliminazione.  
  2. Il sistema rileva che la prenotazione appartiene a una serie ricorrente e chiede all'Operatore della Segreteria di scegliere se cancellare *solo l'occorrenza selezionata* (`UC-15`) oppure *l'occorrenza selezionata e tutte le occorrenze successive della serie*.  
  3. Alla scelta di eliminare la porzione futura, il sistema calcola e mostra il numero esatto di occorrenze interessate (dall'occorrenza selezionata in poi, escluse le eventuali occorrenze precedenti) e richiede conferma esplicita (`FI-3.9`, `IU-1.5`).  
  4. Alla conferma dell'Operatore della Segreteria, il sistema rimuove l'occorrenza selezionata e tutte le occorrenze successive dalla serie, salva il file locale (`NF-04`) e aggiorna l'elenco visualizzato.  
* **Flussi alternativi:**  
  * **2b ** Se l’Operatore della Segreteria annulla la finestra di dialogo, nessuna prenotazione viene eliminata dall'archivio.
  * **4b.** In caso di errore di persistenza su file, nessuna cancellazione parziale viene applicata e l'archivio resta invariato.
  * **3b ** Se l'occorrenza selezionata è già in corso il sistema annulla l'eliminazione e mostra un messaggio di errore. (`FI-3.9`, `IU-1.4`)  

### **UC-17 Modifica prenotazione singola**

* **Attore:** Operatore della Segreteria  
* **Pre-condizioni:** L’applicazione è avviata nella scheda *Prenotazioni* ed esiste almeno una prenotazione non ancora conclusa registrata in archivio.  
* **Post-condizioni:** I dati aggiornati della prenotazione singola (o della sola occorrenza selezionata, ora rimossa dalla serie con `identificativo di serie = null` e lasciando inalterate le restanti occorrenze) sono salvati in archivio e sul file locale; l'identificativo della prenotazione resta invariato.  
* **Flusso principale:**  
  1. L’Operatore della Segreteria seleziona una prenotazione non ancora conclusa dall'elenco; il sistema mostra i dati correnti predisponendoli per la modifica (mantenendo in sola lettura i campi temporali qualora l'evento sia già iniziato nella giornata odierna ma non ancora terminato secondo `FI-3.10` e `NF-05`).  
  2. L’Operatore della Segreteria modifica uno o più campi consentiti (aula, docente responsabile, tipo di attività, denominazione, e, se l'evento non è ancora iniziato, data, ora di inizio, ora di fine).  
  3. Il sistema verifica in tempo reale l'assenza di conflitti orari (escludendo dal confronto la prenotazione stessa) e fornisce feedback visivo immediato (`FI-3.4`).  
  4. L’Operatore della Segreteria conferma l'operazione (se la prenotazione appartiene a una serie ricorrente, sceglie l'opzione di applicare la modifica *alla sola occorrenza selezionata*).  
  5. Il sistema valida i dati modificati (`FI-3.10`), conferma l'assenza di sovrapposizioni su aula e docente (`NF-03`), aggiorna la prenotazione in archivio mantenendo immutabile il suo identificativo univoco (`FI-3.10`, `ED-1.3`), se apparteneva a una serie la rimuove dalla serie impostando il relativo `identificativo di serie` a `null`, salva il file locale (`NF-04`) e aggiorna l'elenco visualizzato.  
* **Flussi alternativi:**  
  * **1b.** Se la prenotazione selezionata risulta già conclusa, il sistema ne impedisce la modifica (`FI-3.10`).  
  * **3b / 5b.** Se i dati modificati non rispettano i vincoli temporali o di validazione, oppure causano una sovrapposizione oraria su aula o docente, il sistema segnala il problema identificando il campo non valido o la risorsa in conflitto (`IU-1.4`) e impedisce il salvataggio.  
  * **4b.** Se l’Operatore della Segreteria annulla nella finestra di scelta della portata della modifica, nessuna variazione viene applicata.  
  * **5c.** In caso di errore di persistenza su file, il sistema mantiene lo stato precedente e segnala l'errore.

### **UC-18 Modifica prenotazione ricorrente**

* **Attore:** Operatore della Segreteria  
* **Pre-condizioni:** L’applicazione è avviata nella scheda *Prenotazioni* ed esiste almeno una prenotazione non ancora conclusa appartenente a una serie ricorrente in archivio.  
* **Post-condizioni:** L'occorrenza selezionata e tutte le occorrenze successive della serie sono aggiornate in archivio e sul file locale secondo i nuovi parametri, preservando inalterate le eventuali occorrenze precedenti.  
* **Flusso principale:**  
  1. L’Operatore della Segreteria seleziona un'occorrenza non ancora conclusa di una serie ricorrente dall'elenco; il sistema mostra i dati correnti predisponendoli per la modifica (qualora l'occorrenza sia già iniziata nella giornata odierna ma non ancora terminata, i parametri temporali restano invariati in sola lettura e la modifica dei parametri non temporali si applica alle occorrenze non concluse secondo `FI-3.11` e `NF-05`). L'Operatore modifica uno o più parametri consentiti (aula, docente responsabile, tipo di attività, denominazione e, se l'occorrenza non è ancora iniziata, data iniziale, ora di inizio, ora di fine ed eventualmente data di termine inclusiva della serie).  
  2. Il sistema verifica in tempo reale l'assenza di conflitti orari fornendo feedback visivo immediato (`FI-3.4`).  
  3. L’Operatore della Segreteria conferma l'operazione.  
  4. Il sistema rileva che la prenotazione appartiene a una serie ricorrente e chiede all'Operatore della Segreteria di scegliere se applicare la modifica *alla sola occorrenza selezionata* (`UC-17`) oppure *all'occorrenza selezionata e a tutte le occorrenze successive della serie*.  
  5. Alla scelta di aggiornare l'occorrenza selezionata e le successive, il sistema calcola l'insieme delle occorrenze settimanali a partire dalla data iniziale impostata fino alla data di termine inclusiva (`FI-3.11`), verificando per ciascuna la validità temporale e l'assenza di sovrapposizioni su aula e docente (`NF-03`, escludendo le occorrenze della serie oggetto di aggiornamento).  
  6. Il sistema aggiorna le occorrenze interessate (conservando gli identificativi univoci delle occorrenze esistenti riutilizzate in ordine cronologico, assegnando nuovi identificativi a eventuali occorrenze aggiuntive ed eliminando eventuali occorrenze eccedenti senza riutilizzarne gli identificativi per `ED-1.3` e `FI-3.11`), salva il file locale (`NF-04`) e aggiorna l'elenco visualizzato.  
* **Flussi alternativi:**  
  * **1b.** Se l'occorrenza selezionata risulta già conclusa, il sistema ne impedisce la modifica (`FI-3.11`).  
  * **4b.** Se l’Operatore della Segreteria annulla la finestra di dialogo, nessuna modifica viene applicata.  
  * **5b.** Se la data di termine è precedente alla data iniziale impostata, l'orario di fine non è successivo all'inizio o una delle occorrenze risultanti ricade nel passato (`FI-3.11`), il sistema mostra un messaggio di errore (`IU-1.4`) e blocca il salvataggio.  
  * **5c.** Se viene rilevata una sovrapposizione oraria (su aula o docente) anche su una sola delle occorrenze coinvolte, il sistema annulla l'intera operazione senza effettuare salvataggi parziali (`FI-3.11`) e segnala la data e la risorsa del conflitto rilevato (`IU-1.4`).  
  * **6b.** In caso di errore di persistenza su file, nessuna modifica parziale viene confermata.


## **5\. DIAGRAMMA DEI CASI D'USO**

![gestioneAule](imgs/gestioneAule.svg)
![gestioneDocenti](imgs/gestioneDocenti.svg)
![gestionePrenotazioni](imgs/gestionePrenotazioni.svg)


## **6\. MATRICE DI TRACCIABILITÀ DEI REQUISITI**

*(La matrice collega i requisiti funzionali, di dati, di interfaccia e non funzionali ai Business Flow, ai Casi d'Uso e alla pianificazione di Design e Testing)*

| ID Requisito | Categoria | Descrizione Sintetica | Business Flow Correlati | ID Caso d'Uso (UC) | Modulo/Classe (Design) | Casi di Test |
| :---: | :---: | :---- | :---: | :---: | :---: | :---: |
| **FI-1.1** | *AULA* | Inserimento nuova aula | BF-01 | UC-01 |Aula, ArchivioDati, ValidatoreDominio, AulaService, AulaController, AuleView.fxml  |AulaTest, ArchivioDatiTest, ValidatoreDominioTest, AulaServiceTest, IntegrazioneSistemaTest  |
| **FI-1.2** | *AULA* | Modifica dati aula | BF-01 | UC-02 |Aula, ArchivioDati, ValidatoreDominio, AulaService, AulaController, AuleView.fxml  |AulaTest, ArchivioDatiTest, ValidatoreDominioTest, AulaServiceTest |
| **FI-1.3** | *AULA* | Cancellazione aula | BF-01 | UC-03 |ArchivioDati, AulaService, PrenotazioneService, AulaController, AuleView.fxml  |ArchivioDatiTest, AulaServiceTest, PrenotazioneServiceTest, IntegrazioneSistemaTest  |
| **FI-1.4** | *AULA* | Visualizzazione lista completa aule | BF-01 | UC-04 | Aula, ArchivioDati, AulaService, AulaController, AuleView.fxml  |AulaTest, ArchivioDatiTest, AulaServiceTest, IntegrazioneSistemaTest  |
| **FI-1.5** | *AULA* | Ricerca aula | BF-01 | UC-05 |Aula, AulaService, AulaController, AuleView.fxml |AulaTest, AulaServiceTest  |
| **FI-2.1** | *DOCENTE* | Inserimento nuovo docente | BF-02 | UC-06 |Docente, ArchivioDati, ValidatoreDominio, DocenteService, DocenteController, DocentiView.fxml  |DocenteTest, ArchivioDatiTest, ValidatoreDominioTest, DocenteServiceTest, IntegrazioneSistemaTest  |
| **FI-2.2** | *DOCENTE* | Modifica dati docente | BF-02 | UC-07 |Docente, ArchivioDati, ValidatoreDominio, DocenteService, DocenteController, DocentiView.fxml  |DocenteTest, ArchivioDatiTest, ValidatoreDominioTest, DocenteServiceTest  |
| **FI-2.3** | *DOCENTE* | Cancellazione docente | BF-02 | UC-08 |ArchivioDati, DocenteService, PrenotazioneService, DocenteController, DocentiView.fxml  |ArchivioDatiTest, DocenteServiceTest, PrenotazioneServiceTest |
| **FI-2.4** | *DOCENTE* | Visualizzazione lista docenti ordinata | BF-02 | UC-09 |Docente, DocenteService, DocenteController, DocentiView.fxml  |DocenteTest, DocenteServiceTest, IntegrazioneSistemaTest |
| **FI-2.5** | *DOCENTE* | Ricerca docente | BF-02 | UC-10 |Docente, DocenteService, DocenteController, DocentiView.fxml  |DocenteTest, DocenteServiceTest |
| **FI-3.1** | *PRENOTAZIONE* | Ricerca aule disponibili per data e fascia oraria | BF-03 | UC-11 |Prenotazione, GestoreConflitti, ValidatoreDominio, PrenotazioneService, PrenotazioneController, Aula, PrenotazioniView.fxml  |PrenotazioneTest, GestoreConflittiTest, ValidatoreDominioTest, PrenotazioneServiceTest |
| **FI-3.2** | *PRENOTAZIONE* | Inserimento prenotazione singola | BF-03 | UC-12 |Prenotazione, TipoAttivita, ArchivioDati, ValidatoreDominio, GestoreConflitti, PrenotazioneService, PrenotazioneController, AulaService, DocenteService, PrenotazioniView.fxml  |PrenotazioneTest, ArchivioDatiTest, ValidatoreDominioTest, GestoreConflittiTest, PrenotazioneServiceTest, IntegrazioneSistemaTest |
| **FI-3.3** | *PRENOTAZIONE* | Inserimento prenotazione ricorrente settimanale | BF-03 | UC-13 |Prenotazione, ArchivioDati, ValidatoreDominio, GestoreConflitti, PrenotazioneService, PrenotazioneController, TipoAttivita, AulaService, DocenteService, PrenotazioniView.fxml  |PrenotazioneTest, ArchivioDatiTest, ValidatoreDominioTest, GestoreConflittiTest, PrenotazioneServiceTest, IntegrazioneSistemaTest  |
| **FI-3.4** | *PRENOTAZIONE* | Prevenzione sovrapposizione prenotazioni | BF-03, BF-04 | UC-12, UC-13, UC-17, UC-18 |Prenotazione, GestoreConflitti, ConflittoPrenotazioneException, PrenotazioneService, PrenotazioneController  |PrenotazioneTest, GestoreConflittiTest, PrenotazioneServiceTest, IntegrazioneSistemaTest |
| **FI-3.5** | *PRENOTAZIONE* | Visualizzazione prenotazioni ordinate cronologicamente | BF-04 | UC-14 |Prenotazione, PrenotazioneService, PrenotazioneController, PrenotazioniView.fxml  |PrenotazioneTest, PrenotazioneServiceTest, IntegrazioneSistemaTest  |
| **FI-3.6** | *PRENOTAZIONE* | Filtro prenotazioni per aula | BF-04 | UC-14 |PrenotazioneService, PrenotazioneController, PrenotazioniView.fxml |PrenotazioneServiceTest, IntegrazioneSistemaTest  |
| **FI-3.7** | *PRENOTAZIONE* | Filtro prenotazioni per docente | BF-04 | UC-14 |PrenotazioneService, PrenotazioneController, PrenotazioniView.fxml |PrenotazioneServiceTest, IntegrazioneSistemaTest  |
| **FI-3.8** | *PRENOTAZIONE* | Cancellazione prenotazione singola | BF-04 | UC-15 |ArchivioDati, PrenotazioneService, PrenotazioneController, Prenotazione, PrenotazioniView.fxml |PrenotazioneTest, ArchivioDatiTest, PrenotazioneServiceTest |
| **FI-3.9** | *PRENOTAZIONE* | Cancellazione prenotazioni future di una serie ricorrente | BF-04 | UC-16 |Prenotazione, ArchivioDati, PrenotazioneService, PrenotazioneController, PrenotazioniView.fxml  |PrenotazioneTest, ArchivioDatiTest, PrenotazioneServiceTest, IntegrazioneSistemaTest  |
| **FI-3.10** | *PRENOTAZIONE* | Modifica prenotazione singola (o singola occorrenza) | BF-04 | UC-17 |Prenotazione, ArchivioDati, ValidatoreDominio, GestoreConflitti, PrenotazioneService, PrenotazioneController, AulaService, DocenteService, PrenotazioniView.fxml  |PrenotazioneTest, ArchivioDatiTest, ValidatoreDominioTest, GestoreConflittiTest, PrenotazioneServiceTest  |
| **FI-3.11** | *PRENOTAZIONE* | Modifica prenotazioni future di una serie ricorrente | BF-04 | UC-18 |Prenotazione, ArchivioDati, ValidatoreDominio, GestoreConflitti, PrenotazioneService, PrenotazioneController, AulaService, DocenteService, PrenotazioniView.fxml  |PrenotazioneTest, ArchivioDatiTest, ValidatoreDominioTest, GestoreConflittiTest, PrenotazioneServiceTest  |
| **FI-3.12** | *PRENOTAZIONE* | Filtro prenotazioni per attività | BF-04 | UC-14 |PrenotazioneService, PrenotazioneController,  PrenotazioniView.fxml  |PrenotazioneServiceTest, IntegrazioneSistemaTest  |
| **ED-1.1** | *DATI DOCENTE* | Dati anagrafica docente | BF-02, BF-03, BF-04 | UC-06, UC-07, UC-08, UC-09, UC-10, UC-12, UC-13, UC-14, UC-17, UC-18 |Docente, ValidatoreDominio  |DocenteTest, ValidatoreDominioTest  |
| **ED-1.2** | *DATI AULA* | Dati anagrafica aula | BF-01, BF-03, BF-04 | UC-01, UC-02, UC-03, UC-04, UC-05, UC-11, UC-12, UC-13, UC-14, UC-17, UC-18 |Aula, ValidatoreDominio  |AulaTest, ValidatoreDominioTest  |
| **ED-1.3** | *DATI PRENOTAZIONE* | Dati prenotazione e occorrenze | BF-03, BF-04 | UC-11, UC-12, UC-13, UC-14, UC-15, UC-16, UC-17, UC-18 |Prenotazione, TipoAttivita, ValidatoreDominio  |PrenotazioneTest, ValidatoreDominioTest  |
| **ED-1.4** | *ARCHIVIO* | Integrità e coerenza dell'archivio persistente | Tutti | Avvio applicazione | ArchivioDati, ArchivioRepository, FileArchivioRepository, PersistenzaException |ArchivioDatiTest, FileArchivioRepositoryTest, IntegrazioneSistemaTest  |
| **IU-1.1** | *STRUTTURA UI* | Finestra principale e navigazione | BF-01, BF-02, BF-03, BF-04 | UC-01..UC-18 |MainApp, MainController, AulaController, DocenteController, PrenotazioneController, MainView.fxml  |Test manuale UI  |
| **IU-1.2** | *VISUALIZZAZIONE* | Viste tabellari strutturate | BF-01, BF-02, BF-03, BF-04 | UC-04, UC-05, UC-09, UC-10, UC-11, UC-14 |AulaController, DocenteController, PrenotazioneController, AuleView.fxml, DocentiView.fxml, PrenotazioniView.fxml  |Test manuale UI  |
| **IU-1.3** | *RICERCA UI* | Ricerca filtrata e azzeramento filtri | BF-01, BF-02, BF-03, BF-04 | UC-05, UC-10, UC-11, UC-14 |AulaController, DocenteController, PrenotazioneController, AuleView.fxml, DocentiView.fxml, PrenotazioniView.fxml  |AulaServiceTest, DocenteServiceTest, PrenotazioneServiceTest, Test manuale UI  |
| **IU-1.4** | *FEEDBACK UI* | Validazione e segnalazione errori | BF-01, BF-02, BF-03, BF-04 | UC-01, UC-02, UC-05, UC-06, UC-07, UC-11, UC-12, UC-13, UC-17, UC-18 |DominioException, ValidazioneException, ConflittoPrenotazioneException, MainController, AulaController, DocenteController, PrenotazioneController  |ValidatoreDominioTest, GestoreConflittiTest, AulaServiceTest, DocenteServiceTest, PrenotazioneServiceTest, Test manuale UI |
| **IU-1.5** | *CONFERME UI* | Conferme per operazioni distruttive | BF-01, BF-02, BF-04 | UC-03, UC-08, UC-15, UC-16 |MainController, AulaController, DocenteController, PrenotazioneController  |Test manuale UI |
| **IU-1.6** | *ANOMALIE AVVIO* | Avvio con archivio non leggibile o incoerente | Tutti | Avvio applicazione |MainApp, FileArchivioRepository, PersistenzaException  |FileArchivioRepositoryTest, IntegrazioneSistemaTest, Test manuale UI  |
| **IU-1.7** | *CONCORRENZA UI* | Gestione istanza già attiva | Tutti | Avvio applicazione |MainApp, SingleInstanceGuard, InstanceLockManager, PersistenzaException  |InstanceLockManagerTest, SingleInstanceGuardTest, IntegrazioneSistemaTest, Test manuale UI  |
| **NF-01** | *ARCHITETTURA* | Applicazione desktop locale con GUI JavaFX | Tutti | UC-01..UC-18 |MainApp, package view, package controller  |Test manuale UI (applicazione desktop JavaFX)  |
| **NF-02** | *PERSISTENZA* | Salvataggio dell’archivio su file locale | BF-01, BF-02, BF-03, BF-04 | Avvio applicazione, UC-01, UC-02, UC-03, UC-06, UC-07, UC-08, UC-12, UC-13, UC-15, UC-16, UC-17, UC-18 |AppPaths, ArchivioRepository, FileArchivioRepository  |AppPathsTest,  IntegrazioneSistemaTest, FileArchivioRepositoryTest  |
| **NF-03** | *INTEGRITÀ* | Divieto di sovrapposizioni orarie | BF-03, BF-04 | UC-11, UC-12, UC-13, UC-17, UC-18 |Prenotazione, GestoreConflitti, PrenotazioneService |PrenotazioneTest, GestoreConflittiTest, PrenotazioneServiceTest, IntegrazioneSistemaTest  |
| **NF-04** | *AFFIDABILITÀ* | Scrittura e integrità su file | BF-01, BF-02, BF-03, BF-04 | UC-01, UC-02, UC-03, UC-06, UC-07, UC-08, UC-12, UC-13, UC-15, UC-16, UC-17, UC-18 |FileArchivioRepository, ArchivioDati, AulaService, DocenteService, PrenotazioneService, PersistenzaException |FileArchivioRepositoryTest, ArchivioDatiTest, AulaServiceTest, DocenteServiceTest, PrenotazioneServiceTest, IntegrazioneSistemaTest |
| **NF-05** | *USABILITÀ* | Usabilità e rapidità d’uso | Tutti | UC-01..UC-18 |AuleView.fxml, DocentiView.fxml, PrenotazioniView.fxml, MainController, AulaController, DocenteController, PrenotazioneController  |Test manuale UI |
| **NF-06** | *PRESTAZIONI* | Tempi di risposta su ricerche e controllo conflitti | BF-01, BF-02, BF-03, BF-04 | Avvio applicazione, UC-04, UC-05, UC-09, UC-10, UC-11, UC-12, UC-13, UC-14, UC-17, UC-18 |ArchivioDati, GestoreConflitti, AulaService, DocenteService, PrenotazioneService  |ArchivioDatiTest, GestoreConflittiTest, AulaServiceTest, DocenteServiceTest, PrenotazioneServiceTest, FileArchivioRepositoryTest |
| **NF-07** | *PORTABILITÀ* | Portabilità Desktop (Windows, macOS, Linux) | Tutti | UC-01..UC-18 |AppPaths, MainApp  |AppPathsTest, IntegrazioneSistemaTest  |
| **NF-08** | *BUILD E TEST* | Compilazione Maven e test automatizzati JUnit | Tutti | UC-01..UC-18 |Tutti i package  | Tutti i test JUnit |
| **NF-09** | *INTEGRITÀ* | Singola istanza per archivio | Tutti | Avvio applicazione |MainApp, SingleInstanceGuard, InstanceLockManager, AppPaths  |InstanceLockManagerTest, SingleInstanceGuardTest, AppPathsTest, IntegrazioneSistemaTest |