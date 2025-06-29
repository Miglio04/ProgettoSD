package it.unimib.sd2025;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.URI;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;

import jakarta.json.Json;
import jakarta.json.JsonBuilderFactory;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/utenti/{cf}/buoni")
public class BuoniResource{

    // la mappa tiene traccia della disponibilità di ogni utente
    public static final HashMap<String, Double> disponibilita = new HashMap<String, Double>();
    
    // l'ultimo id che è stato usato per un buono
    public static Integer lastId = 0;

    private final String host = "localhost";
    private final int port = 3030;
    Jsonb jsonb = JsonbBuilder.create();

    // creazione nuovo buono
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response postBuono(@PathParam("cf") String cf, Buono buono){
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            System.out.println("Creo buono per CF: " + cf);

            buono.setIsConsumato(false);
            buono.setDataCreazione(LocalDate.now());
            buono.setDataConsumo(null);
            buono.setCFProprietario(cf);
            if(!buono.setTipo(buono.getTipo())){
                System.out.println("Tipo non valido");
                return Response.status(Response.Status.BAD_REQUEST).build();
            }

            out.println("GET utente-" + cf);
            String utenteJson = in.readLine();
            if(utenteJson.equals("null")){
                System.out.println("Utente non trovato");
                return Response.status(Response.Status.NOT_FOUND).build();
            }

            // aggiorno disponibilità
            synchronized (disponibilita) {
                double disp = disponibilita.get(cf);
                if(disp < buono.getImporto()){
                    System.out.println("disponibilità non sufficiente per il buono");
                    return Response.status(Response.Status.BAD_REQUEST).build();
                }
                disponibilita.put(cf, disp - buono.getImporto());
                // genero l'id del buono e aggiorno la variabile globale
                buono.setId(lastId + 1);
                lastId++;
            }

            // aggiorno utente nel DB
            Utente u = jsonb.fromJson(utenteJson, Utente.class);
            u.setSaldoDisponibile(u.getSaldoDisponibile() - buono.getImporto());
            u.setSaldoConvertitoInBuoni(u.getSaldoConvertitoInBuoni() + buono.getImporto());
            out.println("PUT utente-" + cf + " " + jsonb.toJson(u));
            String okPostUtente = in.readLine();
            if(!okPostUtente.equals("Value modified successfully.")){
                System.out.println("Errore durante l'aggiornamento dell'utente nel DB");
                return Response.status(Response.Status.BAD_REQUEST).build();
            }

            // inserisco il buono nel DB
            out.println("POST buono-" + buono.getId() + " " + jsonb.toJson(buono));
            String okPost = in.readLine();
            if(!okPost.equals("Value added successfully.")){
                System.out.println("Errore durante l'inserimento del buono nel DB");
                return Response.status(Response.Status.BAD_REQUEST).build();
            }
            out.println("GET buoni-" + cf);
            String buoniJson = in.readLine();
            if(buoniJson.equals("Invalid command. Usage: get <key>")){
                System.out.println("Errore durante il recupero della lista di buoni dell'utente");
                return Response.status(Response.Status.BAD_REQUEST).build();
            }
            List<Integer> list = jsonb.fromJson(buoniJson, new ArrayList<String>(){}.getClass().getGenericSuperclass());
            list.add(buono.getId());
            out.println("PUT buoni-" + cf + " " + jsonb.toJson(list));
            String okPostBuoni = in.readLine();
            System.out.println("okPostBuoni: " + okPostBuoni);
            if(!okPostBuoni.equals("Value modified successfully.")){
                System.out.println("Errore durante l'inserimento del buono nella lista di buoni dell'utente");
                return Response.status(Response.Status.BAD_REQUEST).build();
            }

            URI uri = URI.create("/utenti/" + cf + "/buoni/" + buono.getId());
            return Response.ok(uri).build();
        }catch(Exception e){
            e.printStackTrace();
        }
        System.out.println("Qualcosa è andato storto durante la creazione del buono");
        return Response.status(Response.Status.BAD_REQUEST).build();
    }

    // TODO: PUT utenti/{cf}/buoni/{idBuono}
    @PUT
    @Path("{idBuono}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response putBuono(@PathParam("cf") String cf, @PathParam("idBuono") int idBuono){
        return Response.status(Response.Status.BAD_REQUEST).build();
    }

    @DELETE
    @Path("{idBuono}")
    public Response deleteBuono(@PathParam("cf") String cf, @PathParam("idBuono") int idBuono){
         try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                System.out.println("Cancello buono");
                out.println("GET buono-" + idBuono);
                String buonoJson = in.readLine();
                if(buonoJson.equals("null")){
                    return Response.status(Response.Status.NOT_FOUND).build();
                }
                Buono b = jsonb.fromJson(buonoJson, Buono.class);
                out.println("GET buoni-" + cf);
                System.out.println("Suca1");
                String buoniListJson = in.readLine();
                if(buoniListJson.equals("null")){
                    return Response.status(Response.Status.BAD_REQUEST).build();
                }
                ArrayList<Integer> buoni = jsonb.fromJson(in.readLine(), new ArrayList<String>(){}.getClass().getGenericSuperclass());
                if(b.getIsConsumato())
                    return Response.status(Response.Status.BAD_REQUEST).build();
                if(!b.getCFProprietario().equals(cf))
                    return Response.status(Response.Status.BAD_REQUEST).build();

                buoni.remove(buoni.indexOf(idBuono));
                out.println("GET utente-" + cf);
                String utenteJson = in.readLine();
                if(utenteJson.equals("null")){
                    System.out.println("Utente non trovato");
                    return Response.status(Response.Status.NOT_FOUND).build();
                }
                Utente u = jsonb.fromJson(utenteJson, Utente.class);
                u.setSaldoDisponibile(u.getSaldoDisponibile() + b.getImporto());
                u.setSaldoConvertitoInBuoni(u.getSaldoConvertitoInBuoni() - b.getImporto());

                // aggiorno l'utente nel DB
                out.println("PUT utente-" + cf + " " + jsonb.toJson(b));
                String okPostUtente = in.readLine();
                if(!okPostUtente.equals("Value modified successfully.")){
                    System.out.println("Errore durante l'aggiornamento dell'utente nel DB");
                    return Response.status(Response.Status.BAD_REQUEST).build();
                }

                // aggiorno la lista di buoni dell'utente
                out.println("PUT buoni-" + cf + " " + jsonb.toJson(buoni));
                String okPostBuoni = in.readLine();
                if(!okPostBuoni.equals("Value modified successfully.")){
                    System.out.println("Errore durante l'aggiornamento della lista di buoni dell'utente nel DB");
                    return Response.status(Response.Status.BAD_REQUEST).build();
                }

                System.out.println("Richiedo cancellazione al DB");
                // cancello il buono dal DB
                out.println("DELETE buono-" + idBuono);
                String okDelete = in.readLine();
                if(!okDelete.equals("Value deleted successfully.")){
                    System.out.println("Errore durante la cancellazione del buono dal DB");
                    return Response.status(Response.Status.BAD_REQUEST).build();
                }

                synchronized(disponibilita){
                    double disp = disponibilita.get(cf);
                    disponibilita.put(cf, disp + b.getImporto());
                }
                System.out.println("Buono cancellato");
                return Response.ok().build();
            }catch(Exception e){
                e.printStackTrace();
            }
        return Response.status(Response.Status.BAD_REQUEST).build();
    }

    @GET
    @Path("{idBuono}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getBuono(@PathParam("cf") String cf, @PathParam("idBuono") int idBuono){
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                out.println("GET buono-" + idBuono);
                String buonoJson = in.readLine();
                if(buonoJson.equals("null")){
                    return Response.status(Response.Status.NOT_FOUND).build();
                }
                Buono buono = jsonb.fromJson(buonoJson, Buono.class);
                if(buono.getCFProprietario().equals(cf))
                    return Response.ok(buonoJson).build();
                return Response.status(Response.Status.NOT_FOUND).build();
            }catch(Exception e){
                e.printStackTrace();
            }
        return Response.status(Response.Status.BAD_REQUEST).build();
    }


}