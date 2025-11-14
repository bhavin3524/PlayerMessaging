package io.playercomm;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * SameProcessRunner orchestrates two Player instances within a single JVM.
 * <p>
 * Responsibilities:
 * - Create 'initiator' and 'responder' players.
 * - Start responder loop to receive and reply to messages.
 * - Initiator sends 10 messages, each awaited with a corresponding reply.
 * - Gracefully stop both threads upon completion or timeout.
 */
public class SameProcessRunner {

    public static void run() throws Exception {
        Player initiator = new Player(AppConstants.PLAYER_INITIATOR);
        Player responder = new Player(AppConstants.PLAYER_RESPONDER);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch completionLatch = new CountDownLatch(1);

        try {
            executor.submit(() -> {
                try {
                    while (!Thread.currentThread().isInterrupted()) {
                        Message received = responder.receiveBlocking();
                        responder.replyTo(initiator, received);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });

            executor.submit(() -> {
                try {
                    final int target = 10;
                    for (int i = 1; i <= target; i++) {
                        String payload = "hello-" + i + "-from-initiator";
                        initiator.sendTo(responder, payload);
                        Message reply = initiator.receiveBlocking();
                        System.out.println("Initiator got reply: " + reply.getPayload());
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    completionLatch.countDown();
                }
            });

            if (!completionLatch.await(30, TimeUnit.SECONDS)) {
                System.err.println("Timeout: Initiator did not complete within 30 seconds");
            }

        } finally {
            executor.shutdownNow();
            if (!executor.awaitTermination(2, TimeUnit.SECONDS)) {
                System.err.println("Executor did not terminate gracefully");
            }
            System.out.println("Same-process run complete.");
        }
    }
}