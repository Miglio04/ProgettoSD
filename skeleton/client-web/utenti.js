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

}

// Effettua la chiamata GET "/utenti/{id}" e restituisce l'utente dal JSON.
async function getUtente() {
    
}

// Effettua la chiamata POST "/utenti" e restituisce l'ID dell'utente creato(CF?).
async function postUtente() {
    
}