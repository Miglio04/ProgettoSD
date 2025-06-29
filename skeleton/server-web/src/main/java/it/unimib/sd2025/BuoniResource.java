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


    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response postBuono(@PathParam("cf") String cf, Buono buono){
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            
            buono.setIsConsumato(false);
            buono.setDataCreazione(LocalDate.now());
            buono.setDataConsumo(null);
            buono.setCFProprietario(cf);
            if(!buono.setTipo(buono.getTipo()))
                return Response.status(Response.Status.BAD_REQUEST).build();

            // aggiorno disponibilità
            synchronized (disponibilita) {
                double disp = disponibilita.get(cf);
                if(disp < buono.getImporto()){
                    return Response.status(Response.Status.BAD_REQUEST).build();
                }
                disponibilita.put(cf, disp - buono.getImporto());
                // genero l'id del buono e aggiorno la variabile globale
                buono.setId(lastId + 1);
                lastId++;
            }

            // aggiorno utente nel DB
            out.println("GET utente-" + cf);
            Utente u = jsonb.fromJson(in.readLine(), Utente.class);
            u.setSaldoDisponibile(u.getSaldoDisponibile() - buono.getImporto());
            u.setSaldoConvertitoInBuoni(u.getSaldoConvertitoInBuoni() + buono.getImporto());

            // inserisco il buono nel DB
            out.println("POST buono-" + buono.getId() + jsonb.toJson(buono));
            out.println("GET buoni-" + cf);
            List<Integer> list = jsonb.fromJson(in.readLine(), new ArrayList<String>(){}.getClass().getGenericSuperclass());
            list.add(buono.getId());
            out.println("POST buoni-" + cf + jsonb.toJson(list));

            URI uri = URI.create("/utenti/" + cf + "/buoni/" + buono.getId());
            return Response.ok(uri).build();
        }catch(Exception e){
            e.printStackTrace();
        }
        return Response.status(Response.Status.BAD_REQUEST).build();
    }

    // TODO: PUT utenti/{cf}/buoni/{idBuono}
    @PUT
    @Path("/utenti/{cf}/buoni/{idBuono}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response putBuono(@PathParam("cf") String cf, @PathParam("idBuono") int idBuono){
        return Response.status(Response.Status.BAD_REQUEST).build();
    }

    @DELETE
    @Path("/utenti/{cf}/buoni/{idBuono}")
    public Response deleteBuono(@PathParam("cf") String cf, @PathParam("idBuono") int idBuono){
         try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                out.println("GET buono-" + idBuono);
                //TODO: se il buono non esiste, restituisci 404

                Buono b = jsonb.fromJson(in.readLine(), Buono.class);
                ArrayList<Integer> buoni = jsonb.fromJson(in.readLine(), new ArrayList<String>(){}.getClass().getGenericSuperclass());
                if(b.isConsumato())
                    return Response.status(Response.Status.BAD_REQUEST).build();
                if(!b.getCFProprietario().equals(cf))
                    return Response.status(Response.Status.BAD_REQUEST).build();

                buoni.remove(buoni.indexOf(idBuono));
                Utente u = jsonb.fromJson(in.readLine(), Utente.class);
                u.setSaldoDisponibile(u.getSaldoDisponibile() + b.getImporto());
                u.setSaldoConvertitoInBuoni(u.getSaldoConvertitoInBuoni() - b.getImporto());

                // aggiorno il buono nel DB
                out.println("POST buono-" + idBuono + jsonb.toJson(b));
                synchronized(disponibilita){
                    double disp = disponibilita.get(cf);
                    disponibilita.put(cf, disp + b.getImporto());
                }
            }catch(Exception e){
                e.printStackTrace();
            }
        return Response.status(Response.Status.BAD_REQUEST).build();
    }

    @GET
    @Path("/utenti/{cf}/buoni/{idBuono}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getBuono(@PathParam("cf") String cf, @PathParam("idBuono") int idBuono){
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                out.println("GET buono-" + idBuono);
                String buonoJson = in.readLine();
                // TODO: se il buono non esiste, restituisci 404

                Buono buono = jsonb.fromJson(buonoJson, Buono.class);
                if(buono.getCFProprietario().equals(cf))
                    return Response.ok(buonoJson).build();
            }catch(Exception e){
                e.printStackTrace();
            }
        return Response.status(Response.Status.BAD_REQUEST).build();
    }


}