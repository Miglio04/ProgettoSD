// Funzione di utilità utile per stampare errori sulla console e come alert.
function onError(msg, error) {
    const out = `${msg}: ${error}`;
    console.error(out);
    alert(out);
}

// Effettua la chiamata GET "/utenti/{cf}/buoni" e restituisce l'elenco dei buoni.
async function getBuoni(cf) {
    const endpoint = `${API_URI}/utenti/${cf}/buoni`;

    try {
        let response = await fetch(endpoint);

        if (!response.ok)
            throw new Error(`Risposta GET "${endpoint}" con errore: ${response.status} ${response.statusText}`);

        return await response.json();
    } catch(error) {
        onError(`Impossibile eseguire la richiesta GET "${endpoint}"`, error);
    } 
}

// Effettua la chiamata GET "/utenti/{cf}/buoni/{id}" e restituisce il buono dal JSON.
async function getBuono(cf, id) {
    const endpoint = `${API_URI}/utenti/${cf}/buoni/${id}`;

    try {
        let response = await fetch(endpoint);

        if (!response.ok)
            throw new Error(`Risposta GET "${endpoint}" con errore: ${response.status} ${response.statusText}`);

        return await response.json();
    } catch(error) {
        onError(`Impossibile eseguire la richiesta GET "${endpoint}"`, error);
    } 
}

// Effettua la chiamata POST "/utenti/{cf}/buoni" e restituisce l'ID del buono creato.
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
    
          //serve un return??
    } catch(error) {
        onError(`Impossibile eseguire la richiesta POST "${endpoint}"`, error);
    }  
}

// 
async function consumaBuono(cf, id) {
    const endpoint = `${API_URI}/utenti/${cf}/buoni/${id}/consuma`;

    try {
        const response = await fetch(endpoint, {
            method: "PUT",
            headers: {
              "Content-Type": "application/json",
            }
            // body vuoto o boolean?
          });
    
          if (!response.ok)
            throw new Error(`Risposta PUT "${endpoint}" con errore: ${response.status} ${response.statusText}`);

    } catch(error) {
        onError(`Impossibile eseguire la richiesta PUT "${endpoint}"`, error);
        //throw error; Re-throw per permettere al chiamante di gestire l'errore
        //forse usare questo per l'esterno
    }  
}

// 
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
        onError(`Impossibile eseguire la richiesta PUT "${endpoint}"`, error);
        //throw error; Re-throw per permettere al chiamante di gestire l'errore
        //forse usare questo per l'esterno
    }  
}

//
async function deleteBuono(cf, id) {
    const endpoint = `${API_URI}/utenti/${cf}/buoni/${id}`;

    try {
        let response = await fetch(endpoint, {method: "DELETE"});

        if (!response.ok)
            throw new Error(`Risposta DELETE "${endpoint}" con errore: ${response.status} ${response.statusText}`);
    } catch(error) {
        onError(`Impossibile eseguire la richiesta DELETE "${endpoint}"`, error);
    }   
}
