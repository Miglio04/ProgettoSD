// Prefisso per l'API endpoint.
const API_URI = "http://localhost:8080";

// Funzione di utilità utile per stampare errori sulla console e come alert.
function onError(msg, error) {
    const out = `${msg}: ${error}`;
    console.error(out);
    alert(out);
}

// Effettua la chiamata GET "/utenti/{CF}/buoni" e restituisce l'elenco dei buoni.
async function getBuoni() {

}

// Effettua la chiamata GET "/utenti/{CF}/buoni/{id}" e restituisce il buono dal JSON.
async function getBuono() {
    
}

// Effettua la chiamata POST "/utenti/{CF}/buoni" e restituisce l'ID del buono creato.
async function postBuono() {
    
}

// 
async function putBuono() {

}

//
async function deleteBuono() {

}

// forse unire con put
async function consumaBuono() {

}

//valutare il resto delle funzioni