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

async function getDati() {
    const endpoint = `${API_URI}/admin`;

    try {
        let response = await fetch(endpoint);

        if (!response.ok)
            throw new Error(`Risposta GET "${endpoint}" con errore: ${response.status} ${response.statusText}`);

        return await response.json();
    } catch(error) {
        onError(`Impossibile eseguire la richiesta GET "${endpoint}"`, error);
    }
}

// Effettua la chiamata GET "/utenti/{cf}" e restituisce l'utente dal JSON.
async function getUtente(cf) {
    const endpoint = `${API_URI}/utenti/${cf}`;

    try {
        let response = await fetch(endpoint);

        if (!response.ok)
            throw new Error(`Risposta GET "${endpoint}" con errore: ${response.status} ${response.statusText}`);

        return await response.json();
    } catch(error) {
        onError(`Impossibile eseguire la richiesta GET "${endpoint}"`, error);
    }  
}

// Effettua la chiamata POST "/utenti".
async function postUtente(utente) {
    const endpoint = `${API_URI}/utenti`;

    try {
        const response = await fetch(endpoint, {
            method: "POST",
            headers: {
              "Content-Type": "application/json",
            },
            body: JSON.stringify(utente)
          });
    
          if (!response.ok)
            throw new Error(`Risposta POST "${endpoint}" con errore: ${response.status} ${response.statusText}`);
    
          //serve un return??
    } catch(error) {
        onError(`Impossibile eseguire la richiesta POST "${endpoint}"`, error);
    }  
}