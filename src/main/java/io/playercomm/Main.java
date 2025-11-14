package io.playercomm;

import java.text.MessageFormat;
import java.util.ResourceBundle;

/**

 * Responsibilities:
 * - Read the optional first CLI argument to select a mode:
 *   same | separate-server | separate-client.
 * - Print a short banner for the chosen mode using the ResourceBundle.
 * - Delegate to the appropriate runner:
 *   - SameProcessRunner for one-JVM (in-memory) exchange.
 *   - SeparateProcessServer or SeparateProcessClient for TCP exchange.

 * Defaults:
 * - The resource bundle base name is defined by AppConstants.MESSAGE.
 */
public class Main {

    private static final ResourceBundle messages = ResourceBundle.getBundle(AppConstants.MESSAGE);

    public static void main(String[] args) throws Exception {
        String mode = (args != null && args.length > 0) ? args[0] : AppConstants.SAME;

        switch (mode) {
            case AppConstants.SAME -> runSameMode();
            case AppConstants.SEPARATE_SERVER -> runServerMode();
            case AppConstants.SEPARATE_CLIENT -> runClientMode();
            default -> printUnknownMode(mode);
        }
    }

    /**
     * Run both players in a single JVM using in-memory queues.
     */
    private static void runSameMode() throws Exception {
        printMessage(AppConstants.SAME_MODE);
        SameProcessRunner.run();
    }

    /**
     * Start the responder as a TCP server and handle a single client session.
     */
    private static void runServerMode() throws Exception {
        printMessage(AppConstants.SEPARATE_SERVER_MODE);
        SeparateProcessServer server = new SeparateProcessServer(AppConstants.PORT, AppConstants.PLAYER_RESPONDER);
        server.start();
    }

    /**
     * Start the initiator as a TCP client and perform a 10-message round trip.
     */
    private static void runClientMode() throws Exception {
        printMessage(AppConstants.SEPARATE_CLIENT_MODE);
        SeparateProcessClient client = new SeparateProcessClient(AppConstants.HOST, AppConstants.PORT, AppConstants.PLAYER_INITIATOR);
        client.runExchange();
    }

    /**
     * Print a helpful usage line for unknown modes.
     */
    private static void printUnknownMode(String mode) {
        String msg = MessageFormat.format(messages.getString(AppConstants.UNKNOWN_MODE), mode);
        System.out.println(msg);
    }

    private static void printMessage(String key) {
        System.out.println(messages.getString(key));
    }
}