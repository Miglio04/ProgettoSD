// Effettua la chiamata GET "/utenti/{cf}/buoni" e restituisce l'elenco dei buoni.
async function getBuoni(cf) {
    const endpoint = `${API_URI}/utenti/${cf}/buoni`;

    try {
        let response = await fetch(endpoint);

        if (!response.ok)
            throw new Error(`Risposta GET "${endpoint}" con errore: ${response.status} ${response.statusText}`);

        return await response.json();
    } catch(error) {
        throw new Error(`Impossibile eseguire la richiesta POST "${endpoint}": ${error}`);
    } 
}

// Effettua la chiamata GET "/utenti/{cf}/buoni/{id}" e restituisce il buono.
async function getBuono(cf, id) {
    const endpoint = `${API_URI}/utenti/${cf}/buoni/${id}`;

    try {
        let response = await fetch(endpoint);

        if (!response.ok)
            throw new Error(`Risposta GET "${endpoint}" con errore: ${response.status} ${response.statusText}`);

        return await response.json();
    } catch(error) {
        throw new Error(`Impossibile eseguire la richiesta POST "${endpoint}": ${error}`);
    } 
}

// Effettua la chiamata POST "/utenti/{cf}/buoni".
async function postBuono(cf, buono) {
    const endpoint = `${API_URI}/utenti/${cf}/buoni`;

    try {
        const response = await fetch(endpoint, {
            method: "POST",
            headers: {
              "Content-Type": "application/json",
            },
            body: JSON.stringify(buono)
          });
    
          if (!response.ok)
            throw new Error(`Risposta POST "${endpoint}" con errore: ${response.status} ${response.statusText}`);
    
    } catch(error) {
        onError(`Impossibile eseguire la richiesta POST "${endpoint}"`, error);
    }  
}

// Effetua la chiamata PUT "/utenti/{cf}/buoni/{id}/consuma" per consumare un buono.
async function consumaBuono(cf, id) {
    const endpoint = `${API_URI}/utenti/${cf}/buoni/${id}/consuma`;

    try {
        const response = await fetch(endpoint, {
            method: "PUT",
            headers: {
              "Content-Type": "application/json",
            }
          });
    
          if (!response.ok)
            throw new Error(`Risposta PUT "${endpoint}" con errore: ${response.status} ${response.statusText}`);

    } catch(error) {
        throw new Error(`Impossibile eseguire la richiesta POST "${endpoint}": ${error}`);
    }  
}

// Effettua la chiamata PUT "/utenti/{cf}/buoni/{id}/tipo" per modificare il tipo di un buono.
async function putBuono(cf, id, valore) {
    const endpoint = `${API_URI}/utenti/${cf}/buoni/${id}/tipo`;

    try {
        const response = await fetch(endpoint, {
            method: "PUT",
            headers: {
              "Content-Type": "application/json",
            },
            body: JSON.stringify(valore)
          });
    
          if (!response.ok)
            throw new Error(`Risposta PUT "${endpoint}" con errore: ${response.status} ${response.statusText}`);

    } catch(error) {
        throw new Error(`Impossibile eseguire la richiesta POST "${endpoint}": ${error}`);
    }  
}

// Effettua la chiamata DELETE "/utenti/{cf}/buoni/{id}" per eliminare un buono.
async function deleteBuono(cf, id) {
    const endpoint = `${API_URI}/utenti/${cf}/buoni/${id}`;

    try {
        let response = await fetch(endpoint, {method: "DELETE"});

        if (!response.ok)
            throw new Error(`Risposta DELETE "${endpoint}" con errore: ${response.status} ${response.statusText}`);
    } catch(error) {
        throw new Error(`Impossibile eseguire la richiesta POST "${endpoint}": ${error}`);
    }   
}
