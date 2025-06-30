package it.unimib.sd2025;

import java.util.List;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("admin")
public class AdminResource{
    // restituisce le informazioni sullo stato globale del sistema:
    // numero di utenti registrati, contributi(suddivisi in convertiti, disponibili e consumati) e numero buoni
    
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public JsonObject getDatiGlobali(){
        System.out.println("Inizio admin");
        int numeroUtenti = 0;
        double sommaContributoDisponibile = 0;
        double sommaContributoConvertito = 0;
        double sommaContributoUtilizzato = 0;
        int numeroBuoniConsumati = 0;
        int numeroBuoniAttivi = 0;

        List<String> cfUtenti = UtentiResource.CFUtenti();
        System.out.println("Utenti trovati: " + cfUtenti);
                
        for(String cf : cfUtenti){
            synchronized(UtentiResource.locks.get(cf)){
                Utente u = UtentiResource.retrieveUtente(cf);
                if(u != null){
                    numeroUtenti++;
                    sommaContributoDisponibile += u.getSaldoDisponibile();
                    sommaContributoConvertito += u.getSaldoConvertitoInBuoni();
                    sommaContributoUtilizzato += u.getSaldoUtilizzato();

                    // ottengo i buoni dell'utente
                    List<Buono> buoni = BuoniResource.retrieveListaBuoni(cf);
                    for(Buono b : buoni){
                        if(b.getIsConsumato()){
                            numeroBuoniConsumati++;
                        }else{
                            numeroBuoniAttivi++;
                        }
                    }
                }
            }    
        }

        JsonObject statistiche = Json.createObjectBuilder()
        .add("numeroUtenti", numeroUtenti)
        .add("sommaContributoDisponibile", sommaContributoDisponibile)
        .add("sommaContributoConvertito", sommaContributoConvertito)
        .add("sommaContributoUtilizzato", sommaContributoUtilizzato)
        .add("numeroBuoniConsumati", numeroBuoniConsumati)
        .add("numeroBuoniAttivi", numeroBuoniAttivi)
        .build();
        return statistiche;
    }
}