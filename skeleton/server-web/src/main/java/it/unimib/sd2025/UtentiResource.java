package it.unimib.sd2025;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Rappresenta la risorsa "utenti" in "http://localhost:8080/utenti".
 */
@Path("utenti")
public class UtentiResource {
    private static final String host = "localhost";
    private static final int port = 3030;
    private static final Jsonb jsonb = JsonbBuilder.create();

    protected static final ConcurrentHashMap<String, Object> locks = new ConcurrentHashMap();

    static{
        // inizializza i lock per gli utenti
        List<String> cfUtenti = CFUtenti();
        System.out.println("Lock inizializzati: " + cfUtenti);
        if(cfUtenti != null){
            for(String cf : cfUtenti){
                locks.put(cf, new Object());
            }
        }
    }
    
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response postUtente(Utente u){
        try{ 
            u.setSaldoDisponibile(500);
            u.setSaldoConvertitoInBuoni(0);
            u.setSaldoUtilizzato(0);

            if(!checkUtente(u)){
                System.out.println("Utente non valido: " + u.getCodiceFiscale());
                return Response.status(Response.Status.BAD_REQUEST).build();
            }

            // inserisci l'utente nel DB
            if(!insertUtente(u)){
                System.out.println("Errore nella richiesta di inserimento dell'utente " + u.getCodiceFiscale());
                return Response.status(Response.Status.BAD_REQUEST).build();
            }

            locks.put(u.getCodiceFiscale(), new Object());

            // inserisci la lista dei buoni dell'utente nel DB(vuota)
            List buoni = new ArrayList<Integer>();
            if(!BuoniResource.insertListaBuoni(buoni, u.getCodiceFiscale())){
                System.out.println("Errore nell'inserimento della lista dei buoni dell'utente " + u.getCodiceFiscale());
                return Response.status(Response.Status.BAD_REQUEST).build();
            }

            URI uri = URI.create("utenti/" + u.getCodiceFiscale());
            System.out.println("Utente creato: " + u.getCodiceFiscale());
            return Response.created(uri).build();
        }

        catch(Exception e){
            e.printStackTrace();
        }
        System.out.println("Errore durante la creazione dell'utente: " + u.getCodiceFiscale());
        return Response.status(Response.Status.BAD_REQUEST).build();
    }

    // controlla che l'utente sia valido
    protected static boolean checkUtente(Utente u){
        if(u.getCodiceFiscale() == null)
            return false;
        if(u.getNome() == null){
           return false;
        }
        if(u.getCognome() == null)
            return false;
        if(u.getEmail() == null)
            return false;
        if(u.getSaldoDisponibile() < 0)
            return false;
        if(u.getSaldoUtilizzato() < 0)
            return false;
        if(u.getSaldoConvertitoInBuoni() < 0)
            return false;
        return true;
    }

    // ottiene l'utente dal DB
    protected static Utente retrieveUtente(String cf){
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            out.println("GET_utente-" + cf);
            String response = in.readLine();
            if(response == null || response.equals("Invalid command. Usage: get <key>")){
                return null;
            }
            Utente u = jsonb.fromJson(response, Utente.class);
            return u;
        } catch(Exception e){
            e.printStackTrace();
        }
        return null;
    }

    // inserisce un nuovo utente nel DB
    protected static boolean insertUtente(Utente u){
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            if(u.getCodiceFiscale() == null)
                return false;
            out.println("POST_utente-" + u.getCodiceFiscale() + "_" + jsonb.toJson(u));
            String postAck = in.readLine();
            return postAck.equals("1");
            }catch(Exception e){
                e.printStackTrace();
            }
        return false;
    }

    // modifica un utente presente nel DB
    protected static boolean updateUtente(Utente u){
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            
            // controlla che l'utente sia presente nel DB
            if(u.getCodiceFiscale() == null)
                return false;
            Utente old = retrieveUtente(u.getCodiceFiscale());
            if(old == null)
                return false;

            // aggiorna l'utente nel DB
            out.println("PUT_utente-" + u.getCodiceFiscale() + "_" + jsonb.toJson(u));
            String putAck = in.readLine();
            return putAck.equals("1");
            }catch(Exception e){
                e.printStackTrace();
            }
            return false;
    }

    // restituisce i codici fiscali di tutti gli utenti nel DB
    private static List<String> CFUtenti(){
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                out.println("KEYS");
                String keysToParse = in.readLine();

                // rimuovo le parentesi quadre e separo le diverse chiavi
                String[] keysParsed = keysToParse.substring(1, keysToParse.length() - 1).split(",");

                // seleziono solo le chiavi degli utenti
                List utenti = new ArrayList<String>();
                for(int i = 0; i < keysParsed.length; i++){
                    String[] typeId = keysParsed[i].split("-");
                    if(typeId.length == 2){
                        if(typeId[0].equals("utente")){
                            utenti.add(typeId[1]);
                        }
                    }
                }
                System.out.println(utenti);
                return utenti;
        }catch(Exception e){
            e.printStackTrace();
        }
        return null;
    }

    // restituisce le informazioni sullo stato globale del sistema:
    // numero di utenti registrati, contributi(suddivisi in convertiti, disponibili e consumati) e numero buoni
    @Path("admin")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public JsonObject getDatiGlobali(){
        int numeroUtenti = 0;
        double sommaContributoDisponibile = 0;
        double sommaContributoConvertito = 0;
        double sommaContributoUtilizzato = 0;
        int numeroBuoniConsumati = 0;
        int numeroBuoniAttivi = 0;

        List<String> cfUtenti = CFUtenti();
        System.out.println("Utenti trovati: " + cfUtenti);
                
        for(String cf : cfUtenti){
            synchronized(locks.get(cf)){
                Utente u = retrieveUtente(cf);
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