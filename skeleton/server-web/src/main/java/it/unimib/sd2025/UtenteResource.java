package it.unimib.sd2025;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;

import jakarta.json.bind.Jsonb;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Rappresenta la risorsa "utenti" in "http://localhost:8080/utenti".
 */
@Path("utenti/{cf}")
public class UtenteResource {
    private final String host = "localhost";
    private final int port = 3030;
    private final Jsonb jsonb = jakarta.json.bind.JsonbBuilder.create();

    //GET "/utenti/{CF}"
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getUtente(@PathParam("cf") String cf) {
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            Utente u = UtentiResource.retrieveUtente(cf);
            if (u == null) {
                return Response.status(Response.Status.NOT_FOUND).build();
            }
            return Response.ok(u).build();
        }catch(Exception e){
            e.printStackTrace();
        }
        return Response.status(Response.Status.BAD_REQUEST).build();

    }

    // TODO: sposta in BuoniResource
    @Path("listaBuoni")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getBuoni(@PathParam("cf") String cf){
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                List<Buono> listaBuoni = BuoniResource.retrieveListaBuoni(cf);
                if(listaBuoni == null){
                    return Response.status(Response.Status.NOT_FOUND).build();
                }
                //Dubbio: il client vuole solo gli id dei buoni o gli interi oggetti?
                return Response.ok(listaBuoni).build();
            }catch(Exception e){
                e.printStackTrace();
            }
        return Response.status(Response.Status.BAD_REQUEST).build();
    }
    
}