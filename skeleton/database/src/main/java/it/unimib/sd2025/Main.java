package it.unimib.sd2025;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Classe principale in cui parte il database.
 */
public class Main {
    /**
     * Porta di ascolto.
     */
    public static final int PORT = 3030;
    private static Database database;

    /**
     * Nome del file di inizializzazione del database.
     */
    private static final String DB_INIT_FILE = "data.txt";

    /**
     * Avvia il database e l'ascolto di nuove connessioni.
     */
    public static void startServer() throws IOException {
        var server = new ServerSocket(PORT);

        database = new Database("mydb");
        loadData(database);

        System.out.println("Database listening at localhost:" + PORT);

        try {
            while (true)
                new Handler(server.accept()).start();
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            server.close();
        }
    }

    /**
     * Handler di una connessione del client.
     */
    private static class Handler extends Thread {
        private Socket client;

        public Handler(Socket client) {
            this.client = client;
        }
        
        public void run() {
            try {
                var out = new PrintWriter(client.getOutputStream(), true);
                var in = new BufferedReader(new InputStreamReader(client.getInputStream()));

                String inputLine;

                while ((inputLine = in.readLine()) != null) {

                    DBHandler handler = new DBHandler(inputLine, database);

                    if (".".equals(inputLine)) {
                        out.println("bye");
                        break;
                    }

                    String response = handler.processInput();
                    out.println(response);
                    System.out.println(response);
                    //out.println(inputLine);
                }

                in.close();
                out.close();
                client.close();
            } catch (IOException e) {
                System.err.println(e);
            }
        }
    }

    /**
     * Metodo principale di avvio del database.
     *
     * @param args argomenti passati a riga di comando.
     *
     * @throws IOException
     */
    public static void main(String[] args) throws IOException {
        startServer();
    }

    /**
     * Carica i dati nel database dal file di inizializzazione.
     * 
     * @param database il database da popolare
     */
    private static void loadData(Database database) {
        File dataFile = new File(DB_INIT_FILE);
        
        System.out.println("Cercando file di inizializzazione in: " + dataFile.getAbsolutePath());
        
        if (!dataFile.exists()) {
            System.out.println("File di inizializzazione non trovato. Database vuoto.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(dataFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                
                String[] parts = line.split("\t", 2);
                if (parts.length == 2) {
                    String command = "POST_" + parts[0].trim() + "_" + parts[1].trim();
                    DBHandler handler = new DBHandler(command, database);
                    handler.processInput();
                }
            }
            System.out.println("Database inizializzato da file: " + dataFile.getAbsolutePath());
        } catch (IOException e) {
            System.out.println("Errore nella lettura del file: " + e.getMessage());
        }
    }

}

