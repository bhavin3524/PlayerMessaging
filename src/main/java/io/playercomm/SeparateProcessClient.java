package io.playercomm;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;

/**
 * SeparateProcessClient models the initiator when running in a different JVM process.
 * <p>
 * Responsibilities:
 * - Connect to the server (responder) over TCP.
 * - Send 10 messages and receive 10 replies.
 * - Close the connection gracefully after completion.
 */
public class SeparateProcessClient {
    private final String host;
    private final Integer port;
    private final String playerName;

    public SeparateProcessClient(String host, int port, String playerName) {
        this.host = host;
        this.port = port;
        this.playerName = playerName;
    }

    public void runExchange() throws IOException {
        try (Socket socket = new Socket(host, port);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()))) {

            System.out.println(playerName + " connected to " + host + ":" + port);

            int target = 10;
            for (int i = 1; i <= target; i++) {
                String payload = "hello-" + i + "-from-" + playerName;
                out.write(payload);
                out.newLine();
                out.flush();
                System.out.println(playerName + " sent: " + payload);

                String reply = in.readLine();
                if (reply == null) {
                    System.err.println(playerName + " unexpected end of stream while waiting for reply.");
                    break;
                }
                System.out.println(playerName + " received reply: " + reply);
            }

            System.out.println("Initiator (separate) finished exchanges.");
        }
    }
}