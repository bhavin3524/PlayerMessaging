package io.playercomm;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Player models a participant in the message exchange.
 * <p>
 * Responsibilities:
 * - Maintain an inbound message queue (for same-process mode).
 * - Maintain a thread-safe "sent" counter and assign sequence numbers.
 * - Send messages to another Player (same-process).
 * - Receive messages (blocking) from its inbound queue.
 * - Produce replies that concatenate the received message content with
 * the sender's current send counter (exactly once per send).
 * - Provide a helper to act as a socket-based responder (for separate-process mode).
 */
public class Player {
    private final String name;
    private final BlockingQueue<Message> inboundQueue = new LinkedBlockingQueue<>();
    private final AtomicInteger sentCounter = new AtomicInteger(0);

    public Player(String name) {
        this.name = name;
    }

    /**
     * Socket responder helper for the separate-process server.
     * Reads text lines and sends a reply by concatenating the received line
     * with this player's send counter (local to this connection).
     */
    public static void handleSocketResponder(Socket clientSocket, String playerName) throws IOException {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
             BufferedWriter out = new BufferedWriter(new OutputStreamWriter(clientSocket.getOutputStream()))) {

            String line;
            int localSent = 0;
            while ((line = in.readLine()) != null) {
                System.out.println(playerName + " (server) received: " + line);
                // craft reply
                localSent++;
                String reply = line + " | reply-from-" + playerName + "#" + localSent;
                out.write(reply);
                out.newLine();
                out.flush();
                System.out.println(playerName + " (server) sent: " + reply);
            }
        }
    }

    /**
     * Send a message (same-process) with the provided payload to another player.
     * Increments the sender's send counter once and uses the same value as the
     * Message.sequence.
     */
    public void sendTo(Player other, String payload) throws InterruptedException {
        int seq = sentCounter.incrementAndGet();
        Message m = new Message(seq, payload);
        other.inboundQueue.put(m);
        System.out.println(name + " -> sent: " + m);
    }

    /**
     * Receive the next message (blocking) from this player's inbound queue.
     */
    public Message receiveBlocking() throws InterruptedException {
        Message m = inboundQueue.take();
        System.out.println(name + " -> received: " + m);
        return m;
    }

    /**
     * Reply (same-process) to the given message by sending a new message to 'other'.
     * The reply payload equals the received payload concatenated with the current
     * sender counter (exactly one increment), ensuring the appended counter equals
     * the reply's sequence number.
     */
    public void replyTo(Player other, Message received) throws InterruptedException {
        int seq = sentCounter.incrementAndGet();
        String replyPayload = received.getPayload() + " | reply-from-" + name + "#" + seq;
        Message reply = new Message(seq, replyPayload);
        other.inboundQueue.put(reply);
        System.out.println(name + " -> replied: " + reply);
    }

    @Override
    public String toString() {
        return "Player{" +
                "name='" + name + '\'' +
                ", sentCounter=" + sentCounter.get() +
                '}';
    }
}