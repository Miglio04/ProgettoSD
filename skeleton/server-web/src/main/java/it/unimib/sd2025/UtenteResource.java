package it.unimib.sd2025;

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
        System.out.println("get utente" + cf);
        synchronized(UtentiResource.locks.get(cf)) { // sincronizza l'accesso all'utente
            System.out.println("Lock acquisito per l'utente: " + cf);
            try {
                Utente u = UtentiResource.retrieveUtente(cf);
                if (u == null) {
                    return Response.status(Response.Status.NOT_FOUND).build();
                }
                return Response.ok(u).build();
            }catch(Exception e){
                e.printStackTrace();
            }
        }
        return Response.status(Response.Status.BAD_REQUEST).build();

    }

}
