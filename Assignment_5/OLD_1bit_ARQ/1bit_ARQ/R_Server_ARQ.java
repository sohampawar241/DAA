import java.io.*;
import java.net.*;

public class R_Server_ARQ {

    public static void main(String[] args) {

        final int PORT = 5000;

        try {

            System.out.println("=================================");
            System.out.println("        1-BIT ARQ SERVER");
            System.out.println("=================================");

            // Create TCP ServerSocket
            ServerSocket serverSocket = new ServerSocket(PORT);

            System.out.println(
                    "Server is listening on port " + PORT + "..."
            );

            System.out.println(
                    "Waiting for client connection..."
            );

            // Accept client connection
            Socket socket = serverSocket.accept();

            System.out.println(
                    "Client connected: " +
                    socket.getInetAddress()
            );

            // Receive messages from client
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(
                            socket.getInputStream()
                    )
            );

            // Send messages to client
            PrintWriter out = new PrintWriter(
                    socket.getOutputStream(),
                    true
            );

            // Initially expecting sequence bit 0
            int expectedBit = 0;

            while (true) {

                // Receive frame
                String message = in.readLine();

                // Client disconnected
                if (message == null) {
                    break;
                }

                // End communication
                if (message.equals("END")) {

                    System.out.println(
                            "\nAll frames received."
                    );

                    break;
                }

                System.out.println(
                        "\n---------------------------------"
                );

                System.out.println(
                        "Received: " + message
                );

                /*
                 * Expected format:
                 *
                 * ARQ:FRAME:frameNumber:sequenceBit
                 *
                 * Example:
                 * ARQ:FRAME:1:0
                 */

                String[] parts = message.split(":");

                if (parts.length == 4 &&
                        parts[0].equals("ARQ") &&
                        parts[1].equals("FRAME")) {

                    int frameNumber =
                            Integer.parseInt(parts[2]);

                    int sequenceBit =
                            Integer.parseInt(parts[3]);

                    System.out.println(
                            "Frame Number = " + frameNumber
                    );

                    System.out.println(
                            "Sequence Bit = " + sequenceBit
                    );

                    /*
                     * Check if received sequence bit
                     * is the expected bit.
                     */

                    if (sequenceBit == expectedBit) {

                        System.out.println(
                                "Correct frame received."
                        );

                        // Create ACK
                        String ackMessage =
                                "ARQ:ACK:" + sequenceBit;

                        // Send ACK
                        out.println(ackMessage);

                        System.out.println(
                                "Sending ACK: " +
                                ackMessage
                        );

                        /*
                         * Toggle expected bit
                         *
                         * 0 -> 1
                         * 1 -> 0
                         */

                        expectedBit = 1 - expectedBit;

                    } else {

                        /*
                         * Duplicate frame received.
                         *
                         * Send ACK again.
                         */

                        System.out.println(
                                "Duplicate frame received."
                        );

                        String ackMessage =
                                "ARQ:ACK:" + sequenceBit;

                        out.println(ackMessage);

                        System.out.println(
                                "Re-sending ACK: " +
                                ackMessage
                        );
                    }
                }

                System.out.println(
                        "---------------------------------"
                );
            }

            socket.close();
            serverSocket.close();

        } catch (Exception e) {

            System.out.println(
                    "Server Error: " +
                    e.getMessage()
            );
        }
    }
}