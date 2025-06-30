// Effettua la chiamata GET "/admin" e restituisce i dati globali.
async function getDati() {
    const endpoint = `${API_URI}/admin`;

    try {
        let response = await fetch(endpoint);

        if (!response.ok)
            throw new Error(`Risposta GET "${endpoint}" con errore: ${response.status} ${response.statusText}`);

        return await response.json();
    } catch(error) {
        throw new Error(`Impossibile eseguire la richiesta POST "${endpoint}": ${error}`);
    }
}

// Effettua la chiamata GET "/utenti/{cf}" e restituisce l'utente.
async function getUtente(cf) {
    const endpoint = `${API_URI}/utenti/${cf}`;

    try {
        let response = await fetch(endpoint);

        if (!response.ok)
            throw new Error(`Risposta GET "${endpoint}" con errore: ${response.status} ${response.statusText}`);

        return await response.json();
    } catch(error) {
        throw new Error(`Impossibile eseguire la richiesta POST "${endpoint}": ${error}`);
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
    
    } catch(error) {
        throw new Error(`Impossibile eseguire la richiesta POST "${endpoint}": ${error}`);
    }  
}