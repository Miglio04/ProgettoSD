package it.unimib.sd2025;

public class Prova{
    public static void main(String args[]){
        String host = "localhost";
        int port = 3030;
/*
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                System.out.println("Test: setValue k1=v1, k2=v2");
                out.println("POST k1 v1");
                out.println("POST k2 v2");
                System.out.println("Response: " + in.readLine());
                System.out.println("Response: " + in.readLine());
                out.println("KEYS");
                System.out.println("Response: " + in.readLine());
             }
        catch(Exception e){
            e.printStackTrace();
        }
        
       Utente u = new Utente("AAA", "Giovanni", "Gallo", "giovanniGallo@gmail.com", 20.0, 15.0, 10.0);
       String utenteJson = "{\"nome\":\"" +  u.getNome() +
            "\",\"cognome\":\"" + u.getCognome() +
            "\",\"saldoDisponibile\":" + u.getSaldoDisponibile() +
            ",\"saldoUtilizzato\":" + u.getSaldoUtilizzato() + 
            ",\"saldoConvertitoInBuoni\":" + u.getSaldoConvertitoInBuoni() + "}";
        System.out.println(utenteJson);
        */
    }
}