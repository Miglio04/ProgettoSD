# Progetto Sistemi Distribuiti 2024-2025 - Tre Hacker Realizzano Eroicamente Assembly Disperatamente

## Descrizione
"nome" consiste nella progettazione e sviluppo di un’applicazione distribuita
per la creazione e gestione della “Carta Cultura Giovani”.


## Componenti del gruppo

* Federico Molena (914320) <f.molena@campus.unimib.it>
* Elia Raffaele Addamo (909556) <e.raffaeleaddamo@campus.unimib.it>
* Matteo Migliaccio (909414) <m.migliaccio4@campus.unimib.it>

## Compilazione ed esecuzione

Sia il server Web sia il database sono applicazioni Java gestire con Maven. All'interno delle rispettive cartelle si può trovare il file `pom.xml` in cui è presenta la configurazione di Maven per il progetto. Si presuppone l'utilizzo della macchina virtuale di laboratorio, per cui nel `pom.xml` è specificato l'uso di Java 21.

Il server Web e il database sono dei progetti Java che utilizano Maven per gestire le dipendenze, la compilazione e l'esecuzione.

### Client Web

Per avviare il client Web è necessario utilizzare l'estensione "Live Preview" su Visual Studio Code, come mostrato durante il laboratorio. Tale estensione espone un server locale con i file contenuti nella cartella `client-web`.

### Server Web

Il server Web utilizza Jetty e Jersey. Si può avviare eseguendo `mvn jetty:run` all'interno della cartella `server-web`. Espone le API REST all'indirizzo `localhost` alla porta `8080`.

### Database

Il database è una semplice applicazione Java. Si possono utilizzare i seguenti comandi Maven:

* `mvn clean`: per ripulire la cartella dai file temporanei,
* `mvn compile`: per compilare l'applicazione,
* `mvn exec:java`: per avviare l'applicazione (presuppone che la classe principale sia `Main.java`). Si pone in ascolto all'indirizzo `localhost` alla porta `3030`.

## Utilizzo

1. **Avvio**
   - Avviare prima il database (`mvn exec:java` nella cartella `database`).
   - Avviare il server web (`mvn jetty:run` nella cartella `server-web`).
   - Avviare il client web tramite "Live Preview" su `client-web`.

2. **Registrazione e Login**
   - Registrare un nuovo utente compilando il form nella home page.
   - Effettuare il login inserendo il codice fiscale.

3. **Gestione Buoni**
   - È possibile visualizzare la lista dei propri buoni, modificarli, consumarli o eliminarli.
   - Dal profilo utente è possibile creare nuovi buoni scegliendo importo e tipo.

4. **Vista Admin**
   - Accedendo come amministratore si può visualizzare lo stato globale: numero utenti, somme dei contributi, numero di buoni generati e consumati, ecc.

## Note Tecniche

- Tutte le comunicazioni tra client e server avvengono tramite chiamate HTTP/REST con dati in formato JSON.
- Il server comunica con il database tramite socket TCP, utilizzando un protocollo testuale descritto in `TCP.md`.

## Esempio di Flusso

1. L’utente si registra e viene creato nel database.
2. L’utente effettua il login e accede al proprio profilo.
3. L’utente crea un buono: il server aggiorna il saldo e salva il buono nel database.
4. L’utente consuma o elimina un buono: il server aggiorna lo stato e il saldo.
5. L’amministratore può monitorare lo stato globale tramite la vista dedicata.



Per ulteriori dettagli sulle API REST e sul protocollo TCP, consultare i file `REST.md` e `TCP.md` nella root del progetto.