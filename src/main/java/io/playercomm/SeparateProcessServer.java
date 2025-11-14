package io.playercomm;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * SeparateProcessServer models the responder when running in a different JVM process.
 *
 * Responsibilities:
 * - Accept one inbound TCP connection.
 * - Delegate to Player.handleSocketResponder to process incoming lines and send replies.
 * - Exit after the client disconnects.
 */
public class SeparateProcessServer {

    private final Integer port;
    private final String playerName;

    public SeparateProcessServer(Integer port, String playerName) {
        this.port = port;
        this.playerName = playerName;
    }

    public void start() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println(playerName + " listening on port " + port);
            Socket client = serverSocket.accept();
            System.out.println("Client connected: " + client.getRemoteSocketAddress());
            Player.handleSocketResponder(client, playerName);
        }
    }
}