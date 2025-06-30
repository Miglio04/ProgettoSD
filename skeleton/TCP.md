# Progetto Sistemi Distribuiti 2024-2025 - TCP
## 1. Panoramica del protocollo utilizzato

- **Tipo:** Testuale
- **Porta Utilizzate:**  3030

Il protocollo implementato è un protocollo testuale che consente la comunicazione tra client e server attraverso socket TCP. Utilizza una sintassi semplice e intuitiva per l'invio di comandi e la ricezione di risposte, anch'esse testuali, contenenti il risultato dell'operazione.

## 2. Struttura dei Messaggi

- **Encoding:** UTF-8
- **Fine linea:** LF
- **Delimitatori Messaggio:** Underscore (`_`)

**Esempio:**
```
POST_buono-1_{"id":1,"importo":12.0,"tipo":"cinema","isConsumato":false,"dataCreazione":"2023-10-01","dataConsumo":null,"CFProprietario":"ABCDEF11A11A111A"}
```

#### Comandi

| Comando | Parametri           | Descrizione                                | Esempio          |
|---------|---------------------|--------------------------------------------|------------------|
| POST    | chiave, valore      | Imposta il valore alla chiave              | `POST key1 val1` |
| GET     | chiave              | Restituice il valore associato alla chiave | `GET key1`       |
| PUT     | chiave, valore      | Modifica il valore associato alla chiave   | `PUT key1 val2`  |
| DELETE  | chiave              | Rimuove la chiave e il valore associato    | `DELETE key1`    |
| KEYS    |                     | Restituisce tutte le chiavi                | `KEYS`           |
| NAME    |                     | Restituisce il nome del database           | `NAME`           |


## 3. Gestione degli Errori
  - Risposte di errore:
    - Nel caso in cui un comando non sia riconosciuto: "Unknown command: " + command.
    - Nel caso in cui un comando non abbia i parametri corretti: 0.
    - Nel caso di errori interni al database viene sollevata un'eccezione.
  - Esempi di messaggi di errore
    - `Unknown command: POST_utente-ABCDEF11A11A111A_{"codiceFiscale":"ABCDEF11A11A111A","cognome":"Rossi","email":"

## 4. Scambio di Esempio

```
Client: POST_utente-ABCDEF11A11A111A_{"codiceFiscale":"ABCDEF11A11A111A","cognome":"Rossi","email":"mario.rossi@gmail.com","nome":"Mario","saldoConvertitoInBuoni":123.0,"saldoDisponibile":377.0,"saldoUtilizzato":0.0}
Server: 1
Client: GET_utente-ABCDEF11A11A111A
Server: {"codiceFiscale":"ABCDEF11A11A111A","cognome":"Rossi","email":"mario.rossi@gmail.com","nome":"Mario","saldoConvertitoInBuoni":123.0,"saldoDisponibile":377.0,"saldoUtilizzato":0.0}
```