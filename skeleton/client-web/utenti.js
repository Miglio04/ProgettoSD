// Prefisso per l'API endpoint.
const API_URI = "http://localhost:8080";

// Funzione di utilità utile per stampare errori sulla console e come alert.
function onError(msg, error) {
    const out = `${msg}: ${error}`;
    console.error(out);
    alert(out);
}

// Effettua la chiamata GET "/utenti" e restituisce l'elenco degli utenti.
async function getUtenti() {
    const endpoint = `${API_URI}/utenti`;

    try {
        let response = await fetch(endpoint);

        if (!response.ok)
            throw new Error(`Risposta GET "${endpoint}" con errore: ${response.status} ${response.statusText}`);

        return await response.json();
    } catch(error) {
        onError(`Impossibile eseguire la richiesta GET "${endpoint}"`, error);
    } 
}

// Effettua la chiamata GET "/utenti/{id}" e restituisce l'utente dal JSON.
async function getUtente() {
    const endpoint = `${API_URI}/utenti/${id}`;

    try {
        let response = await fetch(endpoint);

        if (!response.ok)
            throw new Error(`Risposta GET "${endpoint}" con errore: ${response.status} ${response.statusText}`);

        return await response.json();
    } catch(error) {
        onError(`Impossibile eseguire la richiesta GET "${endpoint}"`, error);
    }  
}

// Effettua la chiamata POST "/utenti" e restituisce l'ID dell'utente creato(CF?).
async function postUtente(utente) {
    const endpoint = `${API_URI}/utenti`;

    try {
        const response = await fetch(endpoint, {
            method: "POST",
            headers: {
              "Content-Type": "application/json",
            },
            body: JSON.stringify(keyboard)
          });
    
          if (!response.ok)
            throw new Error(`Risposta POST "${endpoint}" con errore: ${response.status} ${response.statusText}`);
    
          //serve un return??
    } catch(error) {
        onError(`Impossibile eseguire la richiesta POST "${endpoint}"`, error);
    }  
}