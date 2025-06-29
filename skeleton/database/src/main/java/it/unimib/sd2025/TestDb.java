package it.unimib.sd2025;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class TestDb {
    public static void main(String[] args) {
        String host = "localhost";
        int port = 3030;
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            // Test setValue
            System.out.println("Test: setValue k1=v1");
            out.println("POST k1 v1");
            System.out.println("Response: " + in.readLine());

            // Test getValue
            System.out.println("Test: getValue k1");
            out.println("GET k1");
            System.out.println("Response: " + in.readLine());

            // Test modifyValue
            System.out.println("Test: modifyValue k1=v2");
            out.println("PUT k1 v2");
            System.out.println("Response: " + in.readLine());

            // Test getKeys
            System.out.println("Test: getKeys");
            out.println("KEYS");
            System.out.println("Response: " + in.readLine());

            // Test delete
            System.out.println("Test: delete k1");
            out.println("DELETE k1");
            System.out.println("Response: " + in.readLine());

            // Test getValue for deleted key
            System.out.println("Test: getValue k1 (should fail)");
            out.println("GET k1");
            System.out.println("Response: " + in.readLine());

            // Close connection
            out.println(".");
            System.out.println("Connection closed: " + in.readLine());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}