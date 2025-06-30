# Progetto Sistemi Distribuiti 2024-2025 - Tre Hacker Realizzano Eroicamente Assembly Disperatamente

## Descrizione
Il progetto consiste nella progettazione e sviluppo di un’applicazione distribuita
per la creazione e gestione della “Carta Cultura Giovani”.
Tra le funzionalità offerte ci sono:
- la registrazione di un utente
- usufruire di un saldo pari a 500 euro creando dei buoni
- possibilità di eliminare o modificare i buoni creati ma non ancora consumati
- la visualizzazioni dei buoni creati
- (per l'admin) visualizzare lo stato globale del sistema


## Componenti del gruppo

* Federico Molena (914320) <f.molena@campus.unimib.it>
* Elia Raffaele Addamo (909556) <e.raffaeleaddamo@campus.unimib.it>
* Matteo Migliaccio (909414) <m.migliaccio4@campus.unimib.it>

## Compilazione ed esecuzione

Sia il server Web sia il database sono applicazioni Java gestire con Maven. All'interno delle rispettive cartelle si può trovare il file `pom.xml` in cui è presenta la configurazione di Maven per il progetto. Si presuppone l'utilizzo della macchina virtuale di laboratorio, per cui nel `pom.xml` è specificato l'uso di Java 21.

Il server Web e il database sono dei progetti Java che utilizano Maven per gestire le dipendenze, la compilazione e l'esecuzione.

### Client Web

Per avviare il client Web è possibile utilizzare l'estensione "Live Preview" su Visual Studio Code, come mostrato durante il laboratorio. Tale estensione espone un server locale con i file contenuti nella cartella `client-web`. Una volta avviato il database e il server-web è possibile aprire il file `index.html` facendo tasto destro su di esso o sfruttare la funzionalità su Visual Studio Code. E' consigliato aprire i file con `chrome` una volta avviati il database e il server-web per non perdere la funzionalità data dall'uso delle alert javascript.

### Server Web

Il server Web utilizza Jetty e Jersey. Si può avviare eseguendo `mvn jetty:run` all'interno della cartella `server-web`. Espone le API REST all'indirizzo `localhost` alla porta `8080`.

### Database

Il database è una semplice applicazione Java. Si possono utilizzare i seguenti comandi Maven:

* `mvn clean`: per ripulire la cartella dai file temporanei,
* `mvn compile`: per compilare l'applicazione,
* `mvn exec:java`: per avviare l'applicazione (presuppone che la classe principale sia `Main.java`). Si pone in ascolto all'indirizzo `localhost` alla porta `3030`.

Nel database viene caricato un file contente degli utenti iniziali e dei buoni corrispettivi a quegli utenti, il file `data.txt` deve trovarsi della cartella `database`. La struttura dei dati è specificata all'interno del file `data.txt`. 

## Utilizzo

1. **Avvio**
   - Avviare prima il database (`mvn compile` per compilare e poi `mvn exec:java` nella cartella `database`).
   - Avviare il server web (`mvn jetty:run` nella cartella `server-web`).
   - Avviare il client web tramite `Live preview` oppure `chrome` dal file `index.html` e `admin.html` per la visione globale del sistema.

2. **Registrazione e Login**
   - Registrare un nuovo utente compilando il form nella home page.
   - Effettuare il login inserendo il codice fiscale.

3. **Profilo**
   - L'utente può consulatare i suoi dati e il saldo nella pagina del proprio profilo
   - Dal profilo utente è possibile creare nuovi buoni scegliendo importo e tipo.

3. **Gestione Buoni**
   - È possibile visualizzare la lista dei propri buoni, modificarli, consumarli o eliminarli.
   - si possono consulare i dati singoli dei buoni

4. **Vista Admin**
   - Accedendo come amministratore si può visualizzare lo stato globale: numero utenti, somme dei contributi, numero di buoni generati e consumati, ecc.

E' possibile trovare gli esempi delle schermate nei file `index.png` `utente1.png` `utente2.png` `buoni.png` `buono1.png` `buono2.png` `admin.png` presenti nella cartella `screenshots`.

## Note Tecniche

- Tutte le comunicazioni tra client e server avvengono tramite chiamate HTTP/REST con dati in formato JSON.
- Il server comunica con il database tramite socket TCP, utilizzando un protocollo testuale descritto in `TCP.md`.

## Esempio di Flusso

1. L’utente si registra e viene aggiunto nel database.
2. L’utente effettua il login e accede al proprio profilo.
3. L’utente crea un buono: il server aggiorna il saldo e salva il buono nel database.
4. L’utente consuma o elimina un buono: il server aggiorna lo stato e il saldo.
5. L’amministratore può monitorare lo stato globale tramite la vista dedicata.



Per ulteriori dettagli sulle API REST e sul protocollo TCP, consultare i file `REST.md` e `TCP.md` nella root del progetto.