package it.unimib.sd2025;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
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
    
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response postUtente(Utente u){
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                
            if(!checkUtente(u)){
                System.out.println(u);
                return Response.status(Response.Status.BAD_REQUEST).build();
            }

            // TODO: invece di controllare manualmente, il DB dovrebbe darmi errore se provo a inserire chiavi che già esistono
            /*List<String> utenti = CFUtenti();
            if(utenti.contains(u.getCF()))
                return Response.status(Response.Status.BAD_REQUEST).build();
                */
                
            // inserisci l'utente nel DB
            out.println("POST utente-" + u.getCodiceFiscale() + " " + jsonb.toJson(u));
            String ackPost = in.readLine();
            if(ackPost.equals("Key already exists")){
                System.out.println("Utente già esistente: " + u.getCodiceFiscale());
                return Response.status(Response.Status.BAD_REQUEST).build();
            }

            // inserisci la lista dei buoni dell'utente nel DB(vuota)
            List buoni = new ArrayList<Integer>();
            out.println("POST buoni-" + u.getCodiceFiscale() + " " + jsonb.toJson(buoni));
            String ackBuoni = in.readLine();
            if(ackBuoni.equals("Key already exists")){;
                return Response.status(Response.Status.BAD_REQUEST).build();
            }

            // crea la disponibilità
            synchronized(BuoniResource.disponibilita){
                BuoniResource.disponibilita.put(u.getCodiceFiscale(), u.getSaldoDisponibile());
            }

            URI uri = URI.create("utenti/" + u.getCodiceFiscale());
            return Response.created(uri).build();
        }
        catch(Exception e){
            e.printStackTrace();
        }
        System.out.println("Errore durante la creazione dell'utente: " + u.getCodiceFiscale());
        return Response.status(Response.Status.BAD_REQUEST).build();
    }

    // controlla che l'utente sia valido
    private boolean checkUtente(Utente u){
        if(u.getCodiceFiscale() == null)
            return false;
        if(u.getNome() == null){
            System.out.println("Nome non valido");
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

    // restituisce i codici fiscali di tutti gli utenti nel DB
    // probabilmente da togliere
    private List<String> CFUtenti(){
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                out.println("KEYS");
                String keysToParse = in.readLine();

                // rimuovo le parentesi quadre e separo le diverse chiavi
                String[] keysParsed = keysToParse.substring(1, -1).split(",");

                // seleziono solo le chiavi degli utenti
                List utenti = new ArrayList<String>();
                for(int i = 0; i < keysParsed.length; i++){
                    String[] typeId = keysParsed[i].split("-");
                    if(typeId.length == 2){
                        if(typeId[0].equals("Utente")){
                            utenti.add(typeId[1]);
                        }
                    }
                }
                return utenti;
        }catch(Exception e){
            e.printStackTrace();
        }
        return null;
    }
}