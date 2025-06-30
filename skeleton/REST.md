# Progetto Sistemi Distribuiti 2024-2025 - API REST

Documentare qui l'API REST progettata. Di seguito è presente un esempio.

**Attenzione**: l'unica rappresentazione ammessa è in formato JSON. Pertanto vengono assunti gli header `Content-Type: application/json` e `Accept: application/json`.

## `/contacts`

Ogni risorsa ha la sua sezione dedicata con i metodi ammessi. In questo caso si riferisce alla risorsa `/contacts`.

### GET

**Descrizione**: breve descrizione di cosa fa il metodo applicato alla risorsa. In questo caso restituisce l'elenco dei contatti presenti.

**Parametri**: elenco dei parametri. In questo caso non sono previsti. Se la risorsa fosse stata `/contacts/{id}` allora andava specificato cosa deve essere `{id}`.

**Header**: solo gli header importanti. In questo caso nessuno oltre a quelli già impostati automaticamente dal client. Si può evitare di specificare gli hader riguardanti la rappresentazione dei dati (JSON).

**Body richiesta**: cosa ci deve essere nel body della richiesta (se previsto). In questo caso nulla perché non è previsto.

**Risposta**: cosa viene restituito in caso di successo. In questo caso una lista con ogni elemento un contatto con i seguenti campi: `id` (intero), `name` (stringa) e `number` (stringa).

**Codici di stato restituiti**: elenco dei codici di stato restituiti in caso di successo e di fallimento. In questo caso restituisce sempre `200 OK`. Viene dato per assunto che in caso di problemi lato server si restituisce `500 Internal Server Error`, non è necessario specificarlo ogni volta.

### POST

**Descrizione**: aggiunge un contatto alla rubrica telefonica.

**Parametri**: nessuno.

**Header**: nessuno.

**Body richiesta**: singolo contatto con i campi `name` e `number`.

**Risposta**: body vuoto e la risorsa creata è indicata nell'header `Location`.

**Codici di stato restituiti**:

* 201 Created: successo.
* 400 Bad Request: c'è un errore del client (JSON, campo mancante o altro).


## `/utenti`

### POST

**Descrizione**: Aggiunge un nuovo utente al sistema. L'utente viene inizializzato con un saldo disponibile predefinito (500). Il saldo convertito in buoni e il saldo utilizzato sono importati a 0. Viene creata la lista dei buoni dell'utente.

**Parametri**: Nessuno.

**Header**: Nessuno.

**Body richiesta**: Un oggetto JSON che rappresenta l'utente da aggiungere con i seguenti campi:
- `codiceFiscale` (stringa): Codice fiscale dell'utente.
- `nome` (stringa): Nome dell'utente.
- `cognome` (stringa): Cognome dell'utente.
- `email` (stringa): Email dell'utente.

**Nota**: Gli altri campi dell'utente (saldoConvertitoInBuoni, saldoDisponibile, saldoUtilizzato), vengono impostati automaticamente dal server.

**Risposta**: 
- Header `Location`: Indica la posizione della risorsa appena creata.
- Body vuoto.

**Codici di stato restituiti**:
- `201 Created`: L'utente è stato creato con successo.
- `400 Bad Request`: La richiesta è errata (ad esempio, JSON malformato o campi mancanti).

## `/utenti/{cf}/buoni`
{cf} è il codice fiscale che identifica il proprietario dei buoni

### GET

**Descrizione**: Restituisce la lista dei buoni associati a un utente identificato dal codice fiscale.

**Parametri**: 
- `cf` (stringa, path parameter): Codice fiscale dell'utente di cui si vogliono ottenere i buoni.

**Header**: Nessuno.

**Body richiesta**: Nessuno.

**Risposta**: 
Una lista di oggetti JSON, ciascuno rappresentante un buono con i seguenti campi:
- `id` (intero): Identificativo del buono.
- `CFProprietario` (stringa): Codice fiscale del proprietario del buono.
- `dataCreazione` (stringa): Data di creazione del buono.
- `dataConsumo` (stringa o `null`): Data di consumo del buono, se consumato.
- `importo` (double): Importo del buono.
- `isConsumato` (booleano): Stato del buono (consumato o meno).
- `tipo` (stringa): Tipo del buono (ad esempio, "cinema", "musica").

**Codici di stato restituiti**:
- `200 OK`: La lista dei buoni è stata restituita con successo.
- `404 Not Found`: Non esiste alcun buono associato al codice fiscale fornito.
- `400 Bad Request`: La richiesta è errata (ad esempio, codice fiscale non valido).

### POST

**Descrizione**: Crea un nuovo buono associato all'utente identificato dal codice fiscale. Il buono viene aggiunto alla lista dei buoni dell'utente e i saldi dell'utente vengono aggiornati (saldo disponibile, saldo convertito in buoni).

**Parametri**: 
- `cf` (stringa, path parameter): Codice fiscale dell'utente a cui il buono deve essere associato.

**Header**: Nessuno.

**Body richiesta**: Un oggetto JSON che rappresenta il buono da creare con i seguenti campi:
- `importo` (float): Importo del buono.
- `tipo` (stringa): Tipo del buono (ad esempio, "cinema", "musica").

**Nota**: Gli altri campi del buono, come `id`, `CFProprietario`, `dataCreazione`, e `isConsumato`, vengono impostati automaticamente dal server.

**Risposta**: 
- Header `Location`: Indica la posizione della risorsa appena creata.
- Body: Un URI che rappresenta il buono appena creato.

**Codici di stato restituiti**:
- `200 OK`: Il buono è stato creato con successo.
- `400 Bad Request`: La richiesta è errata (ad esempio, tipo non valido, saldo insufficiente, o errore nell'aggiornamento del database).
- `404 Not Found`: L'utente con il codice fiscale fornito non è stato trovato.


## `/utenti/{cf}/buoni/{idBuono}/consuma`

### PUT

**Descrizione**: Consuma un buono associato all'utente identificato dal codice fiscale e dall'identificativo del buono. Il buono viene marcato come consumato e la disponibilità dell'utente viene aggiornata.

**Parametri**: 
- `cf` (stringa, path parameter): Codice fiscale dell'utente proprietario del buono.
- `idBuono` (intero, path parameter): Identificativo del buono da consumare.

**Header**: Nessuno.

**Body richiesta**: Nessuno.

**Risposta**: 
Un oggetto JSON che rappresenta il buono consumato con i seguenti campi:
- `id` (intero): Identificativo del buono.
- `CFProprietario` (stringa): Codice fiscale del proprietario del buono.
- `dataCreazione` (stringa): Data di creazione del buono.
- `dataConsumo` (stringa): Data di consumo del buono.
- `importo` (float): Importo del buono.
- `isConsumato` (booleano): Stato del buono (consumato).
- `tipo` (stringa): Tipo del buono (ad esempio, "cinema", "musica").

**Codici di stato restituiti**:
- `200 OK`: Il buono è stato consumato con successo.
- `400 Bad Request`: La richiesta è errata (ad esempio, buono già consumato, buono non valido, o errore nell'aggiornamento del database).
- `404 Not Found`: L'utente o il buono con gli identificativi forniti non è stato trovato.


## `/utenti/{cf}/buoni/{idBuono}/tipo`

### PUT

**Descrizione**: Modifica il tipo di un buono associato all'utente identificato dal codice fiscale e dall'identificativo del buono. Il nuovo tipo deve essere valido e il buono non deve essere già consumato.

**Parametri**: 
- `cf` (stringa, path parameter): Codice fiscale dell'utente proprietario del buono.
- `idBuono` (intero, path parameter): Identificativo del buono di cui si vuole modificare il tipo.

**Header**: Nessuno.

**Body richiesta**: Un oggetto JSON con il seguente campo:
- `tipo` (stringa): Nuovo tipo del buono (ad esempio, "cinema", "musica").

**Risposta**: 
Un oggetto JSON che rappresenta il buono aggiornato con i seguenti campi:
- `id` (intero): Identificativo del buono.
- `CFProprietario` (stringa): Codice fiscale del proprietario del buono.
- `dataCreazione` (stringa): Data di creazione del buono.
- `dataConsumo` (stringa): Data di consumo del buono, se consumato.
- `importo` (double): Importo del buono.
- `isConsumato` (booleano): Stato del buono (consumato o meno).
- `tipo` (stringa): Tipo aggiornato del buono.

**Codici di stato restituiti**:
- `200 OK`: Il tipo del buono è stato modificato con successo.
- `400 Bad Request`: La richiesta è errata (ad esempio, buono già consumato, tipo non valido, o errore nell'aggiornamento del database).
- `404 Not Found`: L'utente o il buono con gli identificativi forniti non è stato trovato.

## `/utenti/{cf}/buoni/{idBuono}`

### GET

**Descrizione**: Restituisce i dettagli di un buono associato all'utente identificato dal codice fiscale e dall'identificativo del buono.

**Parametri**: 
- `cf` (stringa, path parameter): Codice fiscale dell'utente proprietario del buono.
- `idBuono` (intero, path parameter): Identificativo del buono da recuperare.

**Header**: Nessuno.

**Body richiesta**: Nessuno.

**Risposta**: 
Un oggetto JSON che rappresenta il buono con i seguenti campi:
- `id` (intero): Identificativo del buono.
- `CFProprietario` (stringa): Codice fiscale del proprietario del buono.
- `dataCreazione` (stringa): Data di creazione del buono.
- `dataConsumo` (stringa): Data di consumo del buono, se consumato.
- `importo` (double): Importo del buono.
- `isConsumato` (booleano): Stato del buono (consumato o meno).
- `tipo` (stringa): Tipo del buono (ad esempio, "cinema", "musica").

**Codici di stato restituiti**:
- `200 OK`: Il buono è stato trovato e restituito con successo.
- `404 Not Found`: L'utente o il buono con gli identificativi forniti non è stato trovato.
- `400 Bad Request`: La richiesta è errata (ad esempio, codice fiscale non valido).

### DELETE

**Descrizione**: Elimina un buono associato all'utente identificato dal codice fiscale e dall'identificativo del buono. Il buono deve essere valido e non consumato. L'eliminazione aggiorna il saldo dell'utente e rimuove il buono dal database.

**Parametri**: 
- `cf` (stringa, path parameter): Codice fiscale dell'utente proprietario del buono.
- `idBuono` (intero, path parameter): Identificativo del buono da eliminare.

**Header**: Nessuno.

**Body richiesta**: Nessuno.

**Risposta**: Nessun contenuto nel body.

**Codici di stato restituiti**:
- `200 OK`: Il buono è stato eliminato con successo.
- `400 Bad Request`: La richiesta è errata (ad esempio, buono già consumato, errore nell'aggiornamento del database, o buono non valido).
- `404 Not Found`: L'utente o il buono con gli identificativi forniti non è stato trovato.

## `/admin`

### GET

**Descrizione**: Restituisce dati globali relativi agli utenti e ai buoni presenti nel sistema. Include informazioni sul numero di utenti, sulla quantità e distribuzione dei contributi e sul numero di buoni divisi per stato (consumati e attivi).

**Parametri**: Nessuno.

**Header**: Nessuno.

**Body richiesta**: Nessuno.

**Risposta**: 
Un oggetto JSON con i seguenti campi:
- `numeroUtenti` (intero): Numero totale di utenti nel sistema.
- `sommaContributoDisponibile` (double): Somma totale dei contributi disponibili degli utenti.
- `sommaContributoConvertito` (double): Somma totale dei contributi convertiti in buoni dagli utenti.
- `sommaContributoUtilizzato` (double): Somma totale dei contributi utilizzati dagli utenti.
- `numeroBuoniConsumati` (double): Numero totale di buoni consumati.
- `numeroBuoniAttivi` (intero): Numero totale di buoni attivi.

**Codici di stato restituiti**:
- `200 OK`: I dati globali sono stati calcolati e restituiti con successo.