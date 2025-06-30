package it.unimib.sd2025;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.URI;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import jakarta.json.JsonObject;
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
    //TODO: inizializza disponibilità utenti all'avvio
    public static final ConcurrentHashMap<String, Double> disponibilita = new ConcurrentHashMap();
    
    // l'ultimo id che è stato usato per un buono
    private static final AtomicInteger lastId = new AtomicInteger();
    
    private final String host = "localhost";
    private final int port = 3030;
    private static final Jsonb jsonb = JsonbBuilder.create();

    // restituisce la lista dei buoni dell'utente
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getBuoni(@PathParam("cf") String cf){
        synchronized(UtentiResource.locks.get(cf)){
            try{
                List<Buono> listaBuoni = BuoniResource.retrieveListaBuoni(cf);
                if(listaBuoni == null){
                    return Response.status(Response.Status.NOT_FOUND).build();
                }
                //Dubbio: il client vuole solo gli id dei buoni o gli interi oggetti?
                return Response.ok(listaBuoni).build();
            }catch(Exception e){
                e.printStackTrace();
            }
        }
        return Response.status(Response.Status.BAD_REQUEST).build();
    }

    // creazione nuovo buono
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response postBuono(@PathParam("cf") String cf, JsonObject json){
        System.out.println("POST Buono: " + cf);
        synchronized(UtentiResource.locks.get(cf)){   
            System.out.println("Lock acquisito per l'utente: " + cf);
            try {
                Buono buono = new Buono();
                buono.setIsConsumato(false);
                buono.setDataCreazione(LocalDate.now());
                buono.setDataConsumo(null);
                buono.setCFProprietario(cf);
                    buono.setId(lastId.incrementAndGet());
                
                if(!buono.setImporto(Double.parseDouble(json.getString("importo"))))
                    return Response.status(Response.Status.BAD_REQUEST).build();
                if(!buono.setTipo(json.getString("tipo"))){
                    return Response.status(Response.Status.BAD_REQUEST).build();
                }
                if(!buono.setTipo(buono.getTipo())){
                    System.out.println("Tipo non valido");
                    return Response.status(Response.Status.BAD_REQUEST).build();
                }

                Utente u = UtentiResource.retrieveUtente(cf);
                if(u == null){
                    System.out.println("Utente non trovato");
                    return Response.status(Response.Status.NOT_FOUND).build();
                }

                // aggiorno disponibilità e assegno id al buono
                double disp = disponibilita.get(cf);
                if(disp < buono.getImporto()){
                    System.out.println("Disponibilità non sufficiente per il buono");
                    return Response.status(Response.Status.BAD_REQUEST).build();
                }
                disponibilita.put(cf, disp - buono.getImporto());
                // genero l'id del buono e aggiorno la variabile globale

                // aggiorno utente nel DB
                u.setSaldoDisponibile(u.getSaldoDisponibile() - buono.getImporto());
                u.setSaldoConvertitoInBuoni(u.getSaldoConvertitoInBuoni() + buono.getImporto());
                if(!UtentiResource.updateUtente(u)){
                    return Response.status(Response.Status.BAD_REQUEST).build();
                }

                // inserisco il buono nel DB e nella lista dei buoni
                if(!insertBuono(buono))
                    return Response.status(Response.Status.BAD_REQUEST).build();
                List<Buono> listaBuoni = retrieveListaBuoni(cf);
                if(listaBuoni == null)
                    listaBuoni = new ArrayList<>();
                listaBuoni.add(buono);
                if(!updateListaBuoni(listaBuoni, cf)){
                    return Response.status(Response.Status.BAD_REQUEST).build();
                }

                URI uri = URI.create("/utenti/" + cf + "/buoni/" + buono.getId());
                System.out.println("Buono creato con successo: " + uri);
                return Response.ok(uri).build();
            }catch(Exception e){
                e.printStackTrace();
            }
        }
        System.out.println("Qualcosa è andato storto durante la creazione del buono");
        return Response.status(Response.Status.BAD_REQUEST).build();
    }

    // TODO: PUT utenti/{cf}/buoni/{idBuono}
    /*
    @PUT
    @Path("{idBuono}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response putBuono(@PathParam("cf") String cf, @PathParam("idBuono") int idBuono){
        return Response.status(Response.Status.BAD_REQUEST).build();
    }
*/
    // TODO: PUT utenti/{cf}/buoni/{idBuono}

    @PUT
    @Path("{idBuono}/consuma")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response consumaBuono(@PathParam("cf") String cf, @PathParam("idBuono") int idBuono){
        synchronized(UtentiResource.locks.get(cf)){
            try {
                // prendo il buono dal DB
                Buono b = retrieveBuono(cf, idBuono);
                if(b == null){
                    System.out.println("Buono non trovato");
                    return Response.status(Response.Status.NOT_FOUND).build();
                }

                // verifico la validità del buono
                if(b.getIsConsumato())
                    return Response.status(Response.Status.BAD_REQUEST).build();
                if(!b.getCFProprietario().equals(cf))
                    return Response.status(Response.Status.BAD_REQUEST).build();

                // consumo il buono
                b.setIsConsumato(true);
                b.setDataConsumo(LocalDate.now());

                // aggiorno il buono nel DB
                if(!updateBuono(b)){
                    return Response.status(Response.Status.BAD_REQUEST).build();
                }

                // aggiorno la disponibilità dell'utente
                Utente u = UtentiResource.retrieveUtente(cf);
                if(u == null){
                    System.out.println("Utente non trovato");
                    return Response.status(Response.Status.NOT_FOUND).build();
                }
                u.setSaldoConvertitoInBuoni(u.getSaldoConvertitoInBuoni() - b.getImporto());
                u.setSaldoUtilizzato(u.getSaldoUtilizzato() + b.getImporto());
                if(!UtentiResource.updateUtente(u))
                    return Response.status(Response.Status.BAD_REQUEST).build();
                System.out.println("Buono consumato con successo");
                return Response.ok(b).build();
            }catch(Exception e){
                e.printStackTrace();
            }
        }
        System.out.println("Errore durante il consumo del buono");
        return Response.status(Response.Status.BAD_REQUEST).build();
    }

    @PUT
    @Path("{idBuono}/cambiaTipo")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response cambiaTipoBuono(@PathParam("cf") String cf, @PathParam("idBuono") int idBuono, JsonObject json){
        synchronized(UtentiResource.locks.get(cf)){
            try (Socket socket = new Socket(host, port);
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                    
                    // prendo il buono dal DB
                    Buono b = retrieveBuono(cf, idBuono);
                    if(b == null){
                        System.out.println("Buono non trovato");
                        return Response.status(Response.Status.NOT_FOUND).build();
                    }

                    // verifico la validità del buono
                    if(b.getIsConsumato())
                        return Response.status(Response.Status.BAD_REQUEST).build();
                    if(!b.getCFProprietario().equals(cf))
                        return Response.status(Response.Status.BAD_REQUEST).build();

                    // cambio il tipo del buono
                    String nuovoTipo = json.getString("tipo");
                    if(!b.setTipo(nuovoTipo)){
                        System.out.println("Tipo non valido");
                        return Response.status(Response.Status.BAD_REQUEST).build();
                    }

                    // aggiorno il buono nel DB
                    if(!updateBuono(b)){
                        return Response.status(Response.Status.BAD_REQUEST).build();
                    }

                    System.out.println("Tipo del buono cambiato con successo");
                    return Response.ok(b).build();
                }catch(Exception e){
                    e.printStackTrace();
                }
        }
        System.out.println("Errore durante il cambio del tipo del buono");
        return Response.status(Response.Status.BAD_REQUEST).build();
    }

    
    @DELETE
    @Path("{idBuono}")
    public Response deleteBuono(@PathParam("cf") String cf, @PathParam("idBuono") int idBuono){
        
        synchronized(UtentiResource.locks.get(cf)){
             try (Socket socket = new Socket(host, port);
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                    
                    // prendo il buono dal DB
                    Buono b = retrieveBuono(cf, idBuono);
                    if(b == null){
                        System.out.println("Buono non trovato");
                        return Response.status(Response.Status.NOT_FOUND).build();
                    }

                    // prendo la lista dei buoni dell'utente
                    List<Buono> listaBuoni = retrieveListaBuoni(cf);
                    if(listaBuoni == null){
                        System.out.println("Lista buoni non trovata");
                        return Response.status(Response.Status.NOT_FOUND).build();
                    }
                    
                    // verifico la validità del buono e lo rimuovo dalla lista
                    if(b.getIsConsumato())
                        return Response.status(Response.Status.BAD_REQUEST).build();
                    if(!b.getCFProprietario().equals(cf))
                        return Response.status(Response.Status.BAD_REQUEST).build();
                    listaBuoni.remove(b);
                    if(!updateListaBuoni(listaBuoni, cf)){
                        return Response.status(Response.Status.BAD_REQUEST).build();
                    }

                    // aggiorno il saldo dell'utente
                    Utente u = UtentiResource.retrieveUtente(cf);
                    if(u == null){
                        System.out.println("Utente non trovato");
                        return Response.status(Response.Status.NOT_FOUND).build();
                    }
                    u.setSaldoDisponibile(u.getSaldoDisponibile() + b.getImporto());
                    u.setSaldoConvertitoInBuoni(u.getSaldoConvertitoInBuoni() - b.getImporto());
                    if(!UtentiResource.updateUtente(u))
                        return Response.status(Response.Status.BAD_REQUEST).build();                

                    // cancello il buono dal DB
                    if(!deleteBuono(b.getId())){
                        return Response.status(Response.Status.BAD_REQUEST).build();
                    }

                    // aggiorno la disponibilità condivisa
                    double disp = disponibilita.get(cf);
                    disponibilita.put(cf, disp + b.getImporto());
                    System.out.println("Buono cancellato con successo");
                    return Response.ok().build();
                }catch(Exception e){
                    e.printStackTrace();
                }
        }
        System.out.println("Errore durante la cancellazione del buono");
        return Response.status(Response.Status.BAD_REQUEST).build();
    }

    @GET
    @Path("{idBuono}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getBuono(@PathParam("cf") String cf, @PathParam("idBuono") int idBuono){
        synchronized(UtentiResource.locks.get(cf)){
            try (Socket socket = new Socket(host, port);
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                    Buono buono = retrieveBuono(cf, idBuono);
                    if(buono == null){
                        return Response.status(Response.Status.NOT_FOUND).build();
                    }

                    if(buono.getCFProprietario().equals(cf)){
                        return Response.ok(buono).build();
                    }
                    return Response.status(Response.Status.NOT_FOUND).build();
                }catch(Exception e){
                    e.printStackTrace();
                }
        }
        return Response.status(Response.Status.BAD_REQUEST).build();
    }

    // inserisce una nuova lista dei buoni nel DB
    protected static boolean insertListaBuoni(List<Buono> lista, String cf){
        try (Socket socket = new Socket("localhost", 3030);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            if(lista == null || cf == null)
                return false;
            ArrayList<Integer> ids = new ArrayList<>();
            for(Buono b : lista){
                ids.add(b.getId());
            }
            out.println("POST buoni-" + cf + " " + jsonb.toJson(ids));
            String response = in.readLine();
            return response.equals("Value added successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // recupera la lista dei buoni dal DB
    protected static List<Buono> retrieveListaBuoni(String cfUtente){
        try (Socket socket = new Socket("localhost", 3030);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            if(cfUtente == null)
                return null;
            out.println("GET buoni-" + cfUtente);
            String response = in.readLine();
            if(response.equals("Invalid command. Usage: get <key>") || response.equals("null")){
                return null;
            }
            List<Integer> ids = jsonb.fromJson(response, new ArrayList<Integer>(){}.getClass().getGenericSuperclass());
            List<Buono> listaBuoni = new ArrayList<>();
            for(Integer id : ids){
                Buono buono = retrieveBuono(cfUtente, id);
                if(buono != null)
                    listaBuoni.add(buono);
            }
            return listaBuoni;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    // aggiorna la lista dei buoni nel DB
    protected static boolean updateListaBuoni(List<Buono> lista, String cfUtente){
        try (Socket socket = new Socket("localhost", 3030);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            if(lista == null || cfUtente == null)
                return false;
            ArrayList<Integer> ids = new ArrayList<>();
            for(Buono b : lista){
                ids.add(b.getId());
            }
            out.println("PUT buoni-" + cfUtente + " " + jsonb.toJson(ids));
            String response = in.readLine();
            return response.equals("Value modified successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // cancella la lista dei buoni dal DB
    protected static boolean deleteListaBuoni(String cfUtente){

        try (Socket socket = new Socket("localhost", 3030);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            if(cfUtente == null)
                return false;
            out.println("DELETE buoni-" + cfUtente);
            String response = in.readLine();
            return response.equals("Value deleted successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // inserisce un nuovo buono nel DB
    protected static boolean insertBuono(Buono b){
        try (Socket socket = new Socket("localhost", 3030);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            if(b == null)
                return false;
            out.println("POST buono-" + b.getId() + " " + jsonb.toJson(b));
            String response = in.readLine();
            return response.equals("Value added successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // recupera un buono dal DB
    protected static Buono retrieveBuono(String CF, int idBuono){
        try (Socket socket = new Socket("localhost", 3030);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            if(CF == null)
                return null;
            out.println("GET buono-" + idBuono);
            String response = in.readLine();
            if(response.equals("Invalid command. Usage: get <key>") || response.equals("null")){
                return null;
            }
            Buono b = jsonb.fromJson(response, Buono.class);
            if(b.getCFProprietario() == null || !b.getCFProprietario().equals(CF)){
                System.out.println("Buono non trovato o non appartiene all'utente");
                return null;
            }
            return b;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // aggiorna un buono esistente nel DB
    protected static boolean updateBuono(Buono b){
        try (Socket socket = new Socket("localhost", 3030);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            if(b == null)
                return false;
            out.println("PUT buono-" + b.getId() + " " + jsonb.toJson(b));
            String response = in.readLine();
            return response.equals("Value modified successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    protected static boolean deleteBuono(int idBuono){
        try (Socket socket = new Socket("localhost", 3030);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            if(idBuono < 0)
                return false;
            out.println("DELETE buono-" + idBuono);
            String response = in.readLine();
            return response.equals("Value deleted successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

}
